package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.core.Roster;
import com.merrysnow.tacticalteam.core.RadioCue;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Signals {
    private static final Object LOCK = new Object();
    private static final Map<MinecraftServer, Map<UUID, Session>> STATES = new WeakHashMap<>();
    private static final String PREFIX = "signals.";
    private static final int MAX_SLOTS = 3;
    private static final int COOLDOWN_TICKS = 200;
    private static final int VALIDATE_INTERVAL = 10;

    private Signals() {
    }

    public static String apply(ServerPlayer player, String action, UUID target, String value) {
        if (player == null) {
            return "invalid_actor";
        }
        if (action == null) {
            return "invalid_action";
        }
        MinecraftServer server = player.serverLevel().getServer();
        if (server == null) {
            return "invalid_server";
        }
        String normalized = action.toLowerCase(Locale.ROOT);
        synchronized (LOCK) {
            TeamData data = TeamData.get(server);
            Roster roster = data.roster();
            Roster.Team team = roster.team(player.getUUID());
            if (team == null) {
                return "not_in_team";
            }
            if (player.isSpectator()) {
                return "spectator";
            }
            long now = server.overworld().getGameTime();
            Session current = session(server, team.id());
            if (current != null) {
                update(server, roster, team, current, Markers.points(server, team.id()), now);
            }
            if ("assign".equals(normalized)) return assign(server, team, player, target);
            if ("pulse".equals(normalized) && now < storedTag(data, team.id()).getLong("syncUntil")) {
                return "cooldown";
            }
            if (current == null || !current.active()) return "not_ready";
            if (value != null && !value.isEmpty() && !current.id.toString().equals(value)) return "stale_session";
            UUID actor = player.getUUID();
            List<Slot> changes = current.slots.values().stream().filter(slot -> slot.authorized(actor)
                    && (target == null || slot.marker.equals(target)) && !slot.lost
                    && slot.confirmed != normalized.equals("ready")).toList();
            String result = switch (normalized) {
                case "ready", "unready" -> current.ready(actor, target, "ready".equals(normalized));
                case "cancel" -> current.cancel(actor, team.leader(), target);
                case "pulse" -> pulse(server, data, roster, team, player);
                default -> "invalid_action";
            };
            if ("ok".equals(result)) {
                if (normalized.equals("pulse")) Comms.report(player, RadioCue.PULSE);
                else if (normalized.equals("cancel")) Comms.report(player, RadioCue.CANCEL);
                else if (!changes.isEmpty()) {
                    boolean all = current.slots.values().stream().allMatch(s -> s.confirmed && !s.lost);
                    for (Slot slot : changes) {
                        Comms.report(server, slot.member, all ? RadioCue.ALL_READY : slot.confirmed ? RadioCue.READY : RadioCue.UNREADY, slot.marker);
                        if (all) break;
                    }
                }
            }
            return result;
        }
    }

    public static void describe(ServerPlayer player, CompoundTag root) {
        if (player == null || root == null) {
            return;
        }
        MinecraftServer server = player.serverLevel().getServer();
        if (server == null) {
            return;
        }

        ListTag signals = new ListTag();
        long pulseAt = 0L;
        long syncUntil = 0L;
        ListTag lastPulse = new ListTag();
        synchronized (LOCK) {
            TeamData data = TeamData.get(server);
            Roster roster = data.roster();
            Roster.Team team = roster.team(player.getUUID());
            if (team != null) {
                long now = server.overworld().getGameTime();
                List<Markers.Point> points = Markers.points(server, team.id());
                Session session = session(server, team.id());
                if (session != null) {
                    update(server, roster, team, session, points, now);
                    root.putString("signalId", session.id.toString());
                    root.putString("signalPhase", session.phase);
                    root.putLong("prepareUntil", session.active() ? session.until : 0L);
                    root.putInt("signalExecutions", "fired".equals(session.phase) ? 1 : 0);
                    root.putBoolean("allMineReady", session.allReady(player.getUUID()));
                    for (Slot slot : session.slots.values()) {
                        CompoundTag row = new CompoundTag();
                        row.putBoolean("mine", slot.authorized(player.getUUID()));
                        row.putString("id", slot.marker.toString());
                        row.putString("member", slot.member.toString());
                        row.putString("status", slot.lost ? "lost" : slot.confirmed ? "ready" : "wait");
                        signals.add(row);
                    }
                }
                CompoundTag stored = storedTag(data, team.id());
                root.putLong("signalVersion", stored.getLong("version"));
                pulseAt = stored.getLong("pulseAt");
                syncUntil = stored.getLong("syncUntil");
                lastPulse = stored.getList("lastPulse", Tag.TAG_COMPOUND).copy();
            }
        }
        root.put("signals", signals);
        root.putLong("pulseAt", pulseAt);
        root.putLong("syncUntil", syncUntil);
        root.put("lastPulse", lastPulse);
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        synchronized (LOCK) {
            if (server.getTickCount() % VALIDATE_INTERVAL != 0) {
                return;
            }
            TeamData data = TeamData.get(server);
            Roster roster = data.roster();
            long now = server.overworld().getGameTime();
            Map<UUID, Session> sessions = STATES.get(server);
            if (sessions != null) {
                Iterator<Map.Entry<UUID, Session>> iterator = sessions.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<UUID, Session> entry = iterator.next();
                    Roster.Team team = findTeam(roster, entry.getKey());
                    if (team == null) {
                        iterator.remove();
                        removeStored(data, entry.getKey());
                        continue;
                    }
                    if (entry.getValue().active()) {
                        update(server, roster, team, entry.getValue(), Markers.points(server, team.id()), now);
                    }
                }
                if (sessions.isEmpty()) {
                    STATES.remove(server);
                }
            }
            removeOrphans(data, roster);
        }
    }

    public static void clear() {
        synchronized (LOCK) {
            STATES.clear();
        }
    }

    private static String assign(MinecraftServer server, Roster.Team team, ServerPlayer player, UUID target) {
        if (!team.leader().equals(player.getUUID())) {
            return "not_leader";
        }
        if (target == null) {
            return "invalid_target";
        }
        long now = server.overworld().getGameTime();
        List<Markers.Point> points = Markers.points(server, team.id());
        Markers.Point point = findPoint(points, target);
        if (point == null || expired(point, now)) {
            return "invalid_marker";
        }
        Session session = session(server, team.id());
        if (session == null || !session.active()) session = new Session(now);
        if (session.slots.containsKey(target)) {
            return "already_assigned";
        }
        int limit = Math.min(MAX_SLOTS, 1 + Integer.bitCount(team.badges()));
        if (session.slots.size() >= limit) {
            return "slots_full";
        }
        ResourceKey<Level> dimension = dimension(point.dimension());
        if (dimension == null) {
            return "invalid_marker";
        }
        Member member = chooseMember(server, team, session, dimension);
        if (member == null) {
            return "no_member";
        }
        session.add(target, member.id(), member.maid(), member.owner());
        Comms.report(server, member.id(), RadioCue.ASSIGNED, target);
        STATES.computeIfAbsent(server, ignored -> new HashMap<>()).put(team.id(), session);
        return "ok";
    }

    private static void update(MinecraftServer server, Roster roster, Roster.Team team, Session session,
            List<Markers.Point> points, long now) {
        if (session.expire(now)) {
            Comms.report(server, team.leader(), RadioCue.TIMEOUT, session.id);
            for (UUID id : team.players()) {
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                if (player != null) player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        player.clientInformation().language().startsWith("zh_") ? "同步准备超时" : "Signal preparation expired"));
            }
        }
        for (Slot slot : session.slots.values()) refresh(server, roster, team, slot, points, now);
    }

    private static String pulse(MinecraftServer server, TeamData data, Roster roster, Roster.Team team,
            ServerPlayer player) {
        if (!team.leader().equals(player.getUUID())) {
            return "not_leader";
        }
        long now = server.overworld().getGameTime();
        CompoundTag stored = storedTag(data, team.id());
        if (now < stored.getLong("syncUntil")) {
            return "cooldown";
        }
        Session session = session(server, team.id());
        if (session == null || session.slots.isEmpty()) {
            return "not_ready";
        }

        List<Markers.Point> points = Markers.points(server, team.id());
        List<Slot> ready = new ArrayList<>();
        for (Slot slot : session.slots.values()) {
            refresh(server, roster, team, slot, points, now);
            if (!slot.lost && slot.confirmed) {
                ready.add(slot);
            }
        }
        if (ready.isEmpty()) {
            return "not_ready";
        }

        ListTag lastPulse = new ListTag();
        for (Slot slot : ready) {
            Markers.Point point = findPoint(points, slot.marker);
            if (point == null || point.pos() == null) {
                continue;
            }
            ResourceKey<Level> dimension = dimension(point.dimension());
            ServerLevel level = dimension == null ? null : server.getLevel(dimension);
            if (level == null) {
                continue;
            }
            Vec3 pos = point.pos();
            for (UUID id : team.players()) {
                ServerPlayer member = server.getPlayerList().getPlayer(id);
                if (member != null && member.level() == level) {
                    level.sendParticles(member, ParticleTypes.FLASH, true,
                            pos.x, pos.y, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }
            CompoundTag entry = new CompoundTag();
            entry.putString("id", slot.marker.toString());
            entry.putLong("tick", now);
            lastPulse.add(entry);
        }
        if (lastPulse.isEmpty()) {
            return "not_ready";
        }

        CompoundTag updated = stored.copy();
        updated.putLong("pulseAt", now);
        updated.putLong("syncUntil", now + COOLDOWN_TICKS);
        updated.put("lastPulse", lastPulse);
        updated.putLong("version", stored.getLong("version") + 1L);
        session.finish("fired");
        data.extra().put(PREFIX + team.id(), updated);
        roster.award(player.getUUID(), 4);
        data.setDirty();
        return "ok";
    }

    private static Member chooseMember(MinecraftServer server, Roster.Team team, Session session,
            ResourceKey<Level> dimension) {
        for (UUID id : team.players()) {
            if (team.leader().equals(id) || session.used(id)) continue;
            ServerPlayer online = server.getPlayerList().getPlayer(id);
            if (online != null && online.isAlive() && !online.isSpectator() && !Downed.isDown(server, id)
                    && online.level().dimension().equals(dimension)) {
                return new Member(id, false, id);
            }
        }
        for (Roster.Maid ref : team.maids()) {
            if (session.used(ref.id())) {
                continue;
            }
            EntityMaid maid = findMaid(server, ref.id());
            if (maid == null || maid.isRemoved() || !maid.isAlive() || !maid.isTame()) {
                continue;
            }
            if (!ref.owner().equals(maid.getOwnerUUID())) {
                continue;
            }
            if (!team.players().contains(ref.owner())) {
                continue;
            }
            ServerPlayer owner = server.getPlayerList().getPlayer(ref.owner());
            if (owner == null || owner.isSpectator() || !owner.isAlive() || owner.level() != maid.level()
                    || Downed.isDown(server, ref.owner()) || Downed.isDown(server, ref.id())) {
                continue;
            }
            if (!maid.level().dimension().equals(dimension)) {
                continue;
            }
            return new Member(ref.id(), true, ref.owner());
        }
        ServerPlayer leader = server.getPlayerList().getPlayer(team.leader());
        if (leader != null && !session.used(team.leader()) && leader.level().dimension().equals(dimension)) {
            return new Member(team.leader(), false, team.leader());
        }
        return null;
    }

    private static void refresh(MinecraftServer server, Roster roster, Roster.Team team, Slot slot,
            List<Markers.Point> points, long now) {
        if (!slot.lost && !valid(server, roster, team, slot, points, now)) {
            slot.confirmed = false;
            slot.lost = true;
            Comms.report(server, team.leader(), RadioCue.SYNC_LOST, slot.marker);
        }
    }

    private static boolean valid(MinecraftServer server, Roster roster, Roster.Team team, Slot slot,
            List<Markers.Point> points, long now) {
        Markers.Point point = findPoint(points, slot.marker);
        if (point == null || expired(point, now) || point.pos() == null) {
            return false;
        }
        ResourceKey<Level> dimension = dimension(point.dimension());
        if (dimension == null) {
            return false;
        }
        ServerLevel level = server.getLevel(dimension);
        if (level == null) {
            return false;
        }
        Vec3 pos = point.pos();
        if (!level.hasChunkAt(BlockPos.containing(pos.x, pos.y, pos.z))) {
            return false;
        }
        if (slot.maid) {
            EntityMaid maid = findMaid(server, slot.member);
            if (maid == null || maid.isRemoved() || !maid.isAlive() || !maid.isTame()) {
                return false;
            }
            if (!slot.owner.equals(maid.getOwnerUUID())) {
                return false;
            }
            if (!maid.level().dimension().equals(dimension)) {
                return false;
            }
            Roster.Maid ref = findMaid(team, slot.member);
            if (ref == null || !ref.owner().equals(slot.owner)) {
                return false;
            }
            ServerPlayer owner = server.getPlayerList().getPlayer(slot.owner);
            if (owner == null || owner.isSpectator() || !owner.isAlive() || owner.level() != level
                    || Downed.isDown(server, slot.owner) || Downed.isDown(server, slot.member)) {
                return false;
            }
            Roster.Team ownerTeam = roster.team(slot.owner);
            if (ownerTeam == null || !ownerTeam.id().equals(team.id())) {
                return false;
            }
        } else {
            ServerPlayer member = server.getPlayerList().getPlayer(slot.member);
            if (member == null || !member.isAlive() || member.isSpectator() || Downed.isDown(server, slot.member)) {
                return false;
            }
            Roster.Team current = roster.team(slot.member);
            if (current == null || !current.id().equals(team.id())) {
                return false;
            }
            if (!member.level().dimension().equals(dimension)) {
                return false;
            }
        }
        return true;
    }

    private static boolean expired(Markers.Point point, long now) {
        return point.until() > 0L && now >= point.until();
    }

    private static ResourceKey<Level> dimension(String value) {
        if (value == null) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(value);
        return id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
    }

    private static CompoundTag storedTag(TeamData data, UUID teamId) {
        return data.extra().getCompound(PREFIX + teamId);
    }

    private static void removeStored(TeamData data, UUID teamId) {
        String key = PREFIX + teamId;
        if (data.extra().contains(key)) {
            data.extra().remove(key);
            data.setDirty();
        }
    }

    private static void removeOrphans(TeamData data, Roster roster) {
        boolean changed = false;
        for (String key : new ArrayList<>(data.extra().getAllKeys())) {
            if (!key.startsWith(PREFIX)) {
                continue;
            }
            UUID teamId;
            try {
                teamId = UUID.fromString(key.substring(PREFIX.length()));
            } catch (IllegalArgumentException exception) {
                continue;
            }
            if (findTeam(roster, teamId) == null) {
                data.extra().remove(key);
                changed = true;
            }
        }
        if (changed) {
            data.setDirty();
        }
    }

    private static Session session(MinecraftServer server, UUID teamId) {
        Map<UUID, Session> sessions = STATES.get(server);
        return sessions == null ? null : sessions.get(teamId);
    }

    private static Markers.Point findPoint(List<Markers.Point> points, UUID id) {
        if (points == null || id == null) {
            return null;
        }
        for (Markers.Point point : points) {
            if (point != null && id.equals(point.id())) {
                return point;
            }
        }
        return null;
    }

    private static Roster.Team findTeam(Roster roster, UUID teamId) {
        if (teamId == null) {
            return null;
        }
        for (Roster.Team team : roster.teams()) {
            if (team.id().equals(teamId)) {
                return team;
            }
        }
        return null;
    }

    private static Roster.Maid findMaid(Roster.Team team, UUID maidId) {
        if (team == null || maidId == null) {
            return null;
        }
        for (Roster.Maid maid : team.maids()) {
            if (maid.id().equals(maidId)) {
                return maid;
            }
        }
        return null;
    }

    private static EntityMaid findMaid(MinecraftServer server, UUID maidId) {
        if (server == null || maidId == null) {
            return null;
        }
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(maidId);
            if (entity instanceof EntityMaid maid) {
                return maid;
            }
        }
        return null;
    }

    private record Member(UUID id, boolean maid, UUID owner) {
    }

    private static final class Slot {
        private final UUID marker;
        private final UUID member;
        private final boolean maid;
        private final UUID owner;
        private boolean confirmed;
        private boolean lost;

        private Slot(UUID marker, UUID member, boolean maid, UUID owner) {
            this.marker = marker;
            this.member = member;
            this.maid = maid;
            this.owner = owner;
        }

        private boolean authorized(UUID player) {
            return this.maid ? this.owner.equals(player) : this.member.equals(player);
        }
    }

    static final class Session {
        final UUID id = UUID.randomUUID();
        final long until;
        private String phase = "preparing";
        private final Map<UUID, Slot> slots = new LinkedHashMap<>();

        Session(long now) {
            until = now + 600L;
        }

        boolean active() {
            return "preparing".equals(phase);
        }

        void finish(String result) {
            slots.clear();
            phase = result;
        }

        boolean expire(long now) {
            if (!active() || now < until) return false;
            finish("expired");
            return true;
        }

        void add(UUID target, UUID member, boolean maid, UUID owner) {
            slots.put(target, new Slot(target, member, maid, owner));
        }

        boolean allReady(UUID actor) {
            boolean any = false;
            for (Slot slot : slots.values()) {
                if (slot.lost || !slot.authorized(actor)) continue;
                if (!slot.confirmed) return false;
                any = true;
            }
            return any;
        }

        String ready(UUID actor, UUID target, boolean confirmed) {
            if (!active()) return "not_ready";
            if (target != null && !slots.containsKey(target)) return "invalid_target";
            boolean changed = false;
            boolean lost = false;
            for (Slot slot : slots.values()) {
                if (target != null && !slot.marker.equals(target)) continue;
                if (!slot.authorized(actor)) continue;
                if (slot.lost) {
                    lost = true;
                    continue;
                }
                slot.confirmed = confirmed;
                changed = true;
            }
            return changed ? "ok" : lost ? "lost" : "not_permitted";
        }

        String cancel(UUID actor, UUID leader, UUID target) {
            if (!active()) return "not_ready";
            if (target == null) {
                if (!leader.equals(actor)) return "not_leader";
            } else {
                Slot slot = slots.get(target);
                if (slot == null) return "invalid_target";
                if (!leader.equals(actor) && !slot.authorized(actor)) return "not_permitted";
                slots.remove(target);
            }
            if (target == null || slots.isEmpty()) finish("cancelled");
            return "ok";
        }

        private boolean used(UUID member) {
            for (Slot slot : this.slots.values()) {
                if (slot.member.equals(member)) {
                    return true;
                }
            }
            return false;
        }
    }
}
