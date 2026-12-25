package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.core.ActionStat;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.core.RadioCue;
import com.merrysnow.tacticalteam.core.RescueTimer;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class Aid {
    private static final String OK = "ok";
    private static final int RESCUE_TICKS = 60;
    private static final double RESCUE_RANGE_SQR = 6.25D;
    private static final double ASSIGN_RANGE_SQR = 576.0D;
    private static final Map<UUID, Rescue> RESCUES = new HashMap<>();
    private static final Map<UUID, Long> DOWN_SEEN = new HashMap<>();
    private static final Map<UUID, Long> RESCUE_STARTED = new HashMap<>();

    private Aid() {
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        long now = server.overworld().getGameTime();
        TeamData data = TeamData.get(server);
        Roster roster = data.roster();
        Set<UUID> teams = new HashSet<>();
        for (Roster.Team team : roster.teams()) {
            teams.add(team.id());
        }
        Iterator<Map.Entry<UUID, Rescue>> entries = RESCUES.entrySet().iterator();
        while (entries.hasNext()) {
            Rescue rescue = entries.next().getValue();
            if (!teams.contains(rescue.team)) {
                release(server, rescue);
                entries.remove();
            }
        }
        for (Roster.Team team : roster.teams()) {
            stepTeam(server, data, roster, team, now);
        }
    }

    public static void clear() {
        RESCUES.clear();
        DOWN_SEEN.clear();
        RESCUE_STARTED.clear();
    }

    public static boolean busy(MinecraftServer server, UUID id) {
        if (server == null || id == null) {
            return false;
        }
        if (Downed.isDown(server, id)) {
            return true;
        }
        for (Rescue rescue : RESCUES.values()) {
            if (rescue.helper.equals(id)) {
                return true;
            }
        }
        return false;
    }

    public static String apply(ServerPlayer player, UUID target) {
        if (player == null) {
            return "invalid_actor";
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return "invalid_server";
        }
        if (player.isSpectator()) {
            return "spectator";
        }
        Roster roster = TeamData.get(server).roster();
        Roster.Team team = roster.team(player.getUUID());
        if (team == null) {
            return "not_in_team";
        }
        if (Downed.isDown(server, player.getUUID())) {
            return "downed";
        }
        if (!player.isAlive()) {
            return "not_alive";
        }
        if (target == null) {
            cancel(player.getUUID());
            return OK;
        }
        if (target.equals(player.getUUID()) || !teamMember(team, target)) {
            return "invalid_target";
        }
        if (!Downed.isDown(server, target)
                || RescueTimer.expired(server.overworld().getGameTime(), Downed.until(server, target))) {
            return "not_down";
        }
        Entity entity = findEntity(server, target);
        if (!(entity instanceof LivingEntity) || entity.isRemoved()) {
            return "not_loaded";
        }
        if (!entity.level().dimension().equals(player.level().dimension())) {
            return "wrong_dimension";
        }

        Rescue existing = RESCUES.get(target);
        String existingResult = RescueClaimRules.existingResult(
                existing == null ? null : existing.helper, player.getUUID());
        if (existingResult != null) {
            return existingResult;
        }
        if (player.distanceToSqr(entity) > RESCUE_RANGE_SQR) {
            return "too_far";
        }
        cancel(player.getUUID());
        RESCUES.put(target, new Rescue(team.id(), target, player.getUUID(), null, true));
        return OK;
    }

    public static void describe(ServerPlayer viewer, CompoundTag root) {
        if (viewer == null || root == null) {
            return;
        }
        ListTag rows = new ListTag();
        MinecraftServer server = viewer.getServer();
        if (server != null) {
            Roster.Team team = TeamData.get(server).roster().team(viewer.getUUID());
            if (team != null) {
                for (UUID id : team.players()) {
                    addRow(server, rows, id);
                }
                for (Roster.Maid maid : team.maids()) {
                    addRow(server, rows, maid.id());
                }
            }
        }
        root.put("down", rows);
    }

    private static void stepTeam(MinecraftServer server, TeamData data, Roster roster, Roster.Team team, long now) {
        Set<UUID> assigned = new HashSet<>();
        for (Rescue rescue : RESCUES.values()) {
            if (rescue.team.equals(team.id())) {
                assigned.add(rescue.helper);
            }
        }
        Set<UUID> targets = targets(team);
        for (UUID target : targets) {
            long until = Downed.until(server, target);
            if (!Downed.isDown(server, target) || RescueTimer.expired(now, until)) {
                DOWN_SEEN.remove(target);
                RESCUE_STARTED.remove(target);
                continue;
            }
            Long seen = DOWN_SEEN.get(target);
            if (seen == null || seen.longValue() != until) {
                DOWN_SEEN.put(target, until);
                Comms.report(server, target, RadioCue.DOWN, target);
            }
        }

        Iterator<Map.Entry<UUID, Rescue>> entries = RESCUES.entrySet().iterator();
        while (entries.hasNext()) {
            Rescue rescue = entries.next().getValue();
            if (!rescue.team.equals(team.id())) {
                continue;
            }
            if (!advance(server, data, roster, team, rescue, now)) {
                release(server, rescue);
                entries.remove();
                assigned.remove(rescue.helper);
            }
        }

        for (UUID target : targets) {
            if (RESCUES.containsKey(target) || !Downed.isDown(server, target)
                    || RescueTimer.expired(now, Downed.until(server, target))) {
                continue;
            }
            Entity entity = findEntity(server, target);
            if (!(entity instanceof LivingEntity) || entity.isRemoved()) {
                continue;
            }
            EntityMaid maid = nearest(server, team, entity, assigned);
            if (maid == null) {
                continue;
            }
            Roster.Maid ref = findMaid(team, maid.getUUID());
            if (ref == null) {
                continue;
            }
            RESCUES.put(target, new Rescue(team.id(), target, maid.getUUID(), ref.owner(), false));
            if (maid.distanceToSqr(entity) > RESCUE_RANGE_SQR) Comms.report(server, maid.getUUID(), RadioCue.COMING, target);
            assigned.add(maid.getUUID());
        }
    }

    private static boolean advance(MinecraftServer server, TeamData data, Roster roster, Roster.Team team,
            Rescue rescue, long now) {
        long until = Downed.until(server, rescue.target);
        if (!teamMember(team, rescue.target) || !Downed.isDown(server, rescue.target)
                || RescueTimer.expired(now, until)) {
            return false;
        }
        Entity target = findEntity(server, rescue.target);
        if (!(target instanceof LivingEntity living) || target.isRemoved()) {
            return false;
        }
        Entity helper = findEntity(server, rescue.helper);
        if (helper == null || helper.isRemoved()
                || !helper.level().dimension().equals(target.level().dimension())) {
            return false;
        }
        double distanceSqr = helper.distanceToSqr(target);
        if (RescueRangeRules.interrupted(rescue.playerHelper, rescue.progress, distanceSqr)) {
            return false;
        }
        if (rescue.playerHelper) {
            if (!(helper instanceof ServerPlayer player) || player.isSpectator() || !player.isAlive()
                    || Downed.isDown(server, rescue.helper) || !inTeam(roster, player, team)) {
                return false;
            }
        } else {
            if (!(helper instanceof EntityMaid maid) || !maid.isAlive()
                    || Downed.isDown(server, rescue.helper)) {
                return false;
            }
            Roster.Maid ref = findMaid(team, rescue.helper);
            if (ref == null || !ref.owner().equals(rescue.owner)
                    || !rescue.owner.equals(maid.isTame() ? maid.getOwnerUUID() : null)
                    || !team.players().contains(ref.owner())) {
                return false;
            }
            ServerPlayer owner = server.getPlayerList().getPlayer(rescue.owner);
            if (owner == null || owner.isRemoved() || maid.level() != owner.level()) {
                return false;
            }
            String status = maid.distanceToSqr(target) <= RESCUE_RANGE_SQR
                    ? Movement.step(maid, owner, maid.position(), false, false)
                    : Movement.step(maid, owner, target.position(), false, false);
            if ("invalid".equals(status) || "no_owner".equals(status) || "dimension".equals(status)
                    || "rest".equals(status) || "leashed".equals(status)) {
                return false;
            }
            if (("passenger".equals(status) || "aboard".equals(status)) && distanceSqr > RESCUE_RANGE_SQR) {
                return false;
            }
        }

        rescue.progress = RescueTimer.advance(rescue.progress, distanceSqr <= RESCUE_RANGE_SQR);
        if (rescue.progress > 0) {
            Long started = RESCUE_STARTED.get(rescue.target);
            if (started == null || started.longValue() != until) {
                RESCUE_STARTED.put(rescue.target, until);
                Comms.report(server, rescue.helper, RadioCue.RESCUE, rescue.target);
            }
        }
        if (rescue.progress < RESCUE_TICKS) {
            return true;
        }
        if (Downed.revive(living)) {
            Comms.report(server, rescue.helper, RadioCue.SAVED, rescue.target);
            roster.award(team.leader(), 2);
            if (helper instanceof ServerPlayer rescuer) {
                ActionStats.count(rescuer, living instanceof ServerPlayer ? ActionStat.SAVED_PLAYER : ActionStat.SAVED_MAID);
                FieldTraining.award(rescuer, "rescue");
            } else data.stats().record(rescue.owner, ActionStat.MAID_SAVE, 1);
            data.setDirty();
            if (helper instanceof LivingEntity helperLiving) {
                celebrate(helperLiving, living);
            }
        }
        return false;
    }

    private static void celebrate(LivingEntity helper, LivingEntity living) {
        cheer(helper);
        cheer(living);
    }

    private static void cheer(LivingEntity entity) {
        entity.swing(InteractionHand.MAIN_HAND, true);
        if (entity.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, entity.getX(),
                    entity.getY() + entity.getBbHeight() * 0.65D, entity.getZ(),
                    6, 0.22D, 0.16D, 0.22D, 0.0D);
        }
    }

    private static EntityMaid nearest(MinecraftServer server, Roster.Team team, Entity target, Set<UUID> assigned) {
        EntityMaid best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Roster.Maid ref : team.maids()) {
            if (assigned.contains(ref.id())) {
                continue;
            }
            EntityMaid maid = findMaid(server, ref.id());
            if (maid == null || maid.isRemoved() || !maid.isAlive()
                    || Downed.isDown(server, ref.id())) {
                continue;
            }
            if (!maid.level().dimension().equals(target.level().dimension())) {
                continue;
            }
            if (maid.isMaidInSittingPose() || maid.isSleeping() || maid.isLeashed()) {
                continue;
            }
            UUID ownerId = maid.isTame() ? maid.getOwnerUUID() : null;
            if (ownerId == null || !ownerId.equals(ref.owner()) || !team.players().contains(ref.owner())) {
                continue;
            }
            ServerPlayer owner = server.getPlayerList().getPlayer(ref.owner());
            if (owner == null || owner.isRemoved() || maid.level() != owner.level()) {
                continue;
            }
            double distance = maid.distanceToSqr(target);
            if (distance > ASSIGN_RANGE_SQR) {
                continue;
            }
            if (distance < bestDistance
                    || (distance == bestDistance && compare(maid, best) < 0)) {
                best = maid;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static void addRow(MinecraftServer server, ListTag rows, UUID id) {
        if (!Downed.isDown(server, id)) {
            return;
        }
        Rescue rescue = RESCUES.get(id);
        CompoundTag row = new CompoundTag();
        row.putString("id", id.toString());
        row.putString("helper", rescue == null ? "" : rescue.helper.toString());
        row.putLong("until", Downed.until(server, id));
        row.putInt("progress", rescue == null ? 0 : rescue.progress);
        rows.add(row);
    }

    public static void onLogout(ServerPlayer player) {
        if (player == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        Iterator<Map.Entry<UUID, Rescue>> entries = RESCUES.entrySet().iterator();
        while (entries.hasNext()) {
            Rescue rescue = entries.next().getValue();
            if (RescueLogoutRules.involves(player.getUUID(), rescue.target, rescue.helper, rescue.owner)) {
                release(server, rescue);
                entries.remove();
            }
        }
    }

    public static void onHelperDamaged(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        MinecraftServer server = entity.getServer();
        if (server == null) {
            return;
        }
        UUID helperId = entity.getUUID();
        Iterator<Map.Entry<UUID, Rescue>> entries = RESCUES.entrySet().iterator();
        while (entries.hasNext()) {
            Rescue rescue = entries.next().getValue();
            if (rescue.helper.equals(helperId)) {
                release(server, rescue);
                entries.remove();
            }
        }
    }

    private static void cancel(UUID helper) {
        RESCUES.values().removeIf(rescue -> rescue.playerHelper && rescue.helper.equals(helper));
    }

    private static void release(MinecraftServer server, Rescue rescue) {
        if (rescue.progress > 0 && Downed.isDown(server, rescue.target)) {
            RESCUE_STARTED.remove(rescue.target);
            Comms.report(server, rescue.helper, RadioCue.INTERRUPTED, rescue.target);
        }
        if (rescue.playerHelper) {
            return;
        }
        EntityMaid maid = findMaid(server, rescue.helper);
        if (maid != null) {
            Movement.release(maid);
        }
    }

    private static Set<UUID> targets(Roster.Team team) {
        Set<UUID> ids = new LinkedHashSet<>(team.players());
        for (Roster.Maid maid : team.maids()) {
            ids.add(maid.id());
        }
        return ids;
    }

    private static boolean teamMember(Roster.Team team, UUID id) {
        if (id == null) {
            return false;
        }
        if (team.players().contains(id)) {
            return true;
        }
        return findMaid(team, id) != null;
    }

    private static boolean inTeam(Roster roster, ServerPlayer player, Roster.Team team) {
        Roster.Team current = roster.team(player.getUUID());
        return current != null && current.id().equals(team.id());
    }

    private static Roster.Maid findMaid(Roster.Team team, UUID id) {
        for (Roster.Maid maid : team.maids()) {
            if (maid.id().equals(id)) {
                return maid;
            }
        }
        return null;
    }

    private static EntityMaid findMaid(MinecraftServer server, UUID id) {
        return findEntity(server, id) instanceof EntityMaid maid ? maid : null;
    }

    private static Entity findEntity(MinecraftServer server, UUID id) {
        if (server == null || id == null) {
            return null;
        }
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(id);
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }

    private static int compare(EntityMaid maid, EntityMaid other) {
        return other == null ? -1 : maid.getUUID().compareTo(other.getUUID());
    }

    private static final class Rescue {
        private final UUID team;
        private final UUID target;
        private final UUID helper;
        private final UUID owner;
        private final boolean playerHelper;
        private int progress;

        private Rescue(UUID team, UUID target, UUID helper, UUID owner, boolean playerHelper) {
            this.team = team;
            this.target = target;
            this.helper = helper;
            this.owner = owner;
            this.playerHelper = playerHelper;
        }
    }
}

final class RescueClaimRules {
    private RescueClaimRules() {
    }

    static String existingResult(UUID helper, UUID requester) {
        if (helper == null) {
            return null;
        }
        return helper.equals(requester) ? "ok" : "busy";
    }
}

final class RescueLogoutRules {
    private RescueLogoutRules() {
    }

    static boolean involves(UUID leaving, UUID target, UUID helper, UUID owner) {
        if (leaving == null) {
            return false;
        }
        return leaving.equals(target) || leaving.equals(helper) || leaving.equals(owner);
    }
}

final class RescueRangeRules {
    private static final double RESCUE_RANGE_SQR = 6.25D;
    private static final double MAID_APPROACH_RANGE_SQR = 576.0D;

    private RescueRangeRules() {
    }

    static boolean interrupted(boolean playerHelper, int progress, double distanceSqr) {
        if (!Double.isFinite(distanceSqr) || distanceSqr < 0.0D) {
            return true;
        }
        if (playerHelper) {
            return distanceSqr > RESCUE_RANGE_SQR;
        }
        if (progress <= 0) {
            return distanceSqr > MAID_APPROACH_RANGE_SQR;
        }
        return distanceSqr > RESCUE_RANGE_SQR;
    }
}
