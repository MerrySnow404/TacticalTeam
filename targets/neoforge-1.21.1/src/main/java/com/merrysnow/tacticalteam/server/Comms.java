package com.merrysnow.tacticalteam.server;

import static com.merrysnow.tacticalteam.core.RadioCue.*;

import com.merrysnow.tacticalteam.core.RadioCue;
import com.merrysnow.tacticalteam.core.Roster;
import com.merrysnow.tacticalteam.net.TeamWire;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class Comms {
    private static final Map<UUID, Channel> TEAMS = new HashMap<>();
    private static MinecraftServer boundServer;
    private static final Comparator<CompoundTag> ORDER = Comparator
            .comparingInt((CompoundTag tag) -> tag.getInt("priority"))
            .thenComparingLong(tag -> tag.getLong("seq")).reversed();

    private Comms() {}

    static Roster.Team team(MinecraftServer server, UUID actor) {
        Roster roster = TeamData.get(server).roster();
        Roster.Team direct = roster.team(actor);
        if (direct != null) return direct;
        for (Roster.Team team : roster.teams()) {
            for (Roster.Maid maid : team.maids()) if (maid.id().equals(actor)) return team;
        }
        return null;
    }

    static Channel channel(MinecraftServer server, Roster.Team team) {
        if (boundServer != server) {
            clear();
            boundServer = server;
        }
        return TEAMS.computeIfAbsent(team.id(), ignored -> new Channel());
    }

    static void report(Entity actor, RadioCue cue) {
        report(actor.getServer(), actor.getUUID(), cue, actor.getUUID());
    }

    static void report(MinecraftServer server, UUID actor, RadioCue cue, UUID subject) {
        if (server == null || actor == null) return;
        Roster.Team team = team(server, actor);
        if (team != null) channel(server, team).send(server, actor, cue, subject, null, null, 0, "");
    }

    // Public integration entry point: never interpret externally supplied text as an audio resource.
    public static void say(MinecraftServer server, UUID actor, String category, String text) {
        if (server == null || actor == null || category == null) return;
        if (!server.isSameThread()) {
            server.execute(() -> say(server, actor, category, text));
            return;
        }
        RadioCue cue = RadioCue.find(category.strip().toLowerCase(java.util.Locale.ROOT));
        Roster.Team team = team(server, actor);
        if (cue == null || team == null) return;
        String message = text == null || cue == CHATTER ? "" : text.strip().replaceAll("[\\p{Cc}§]", "");
        channel(server, team).send(server, actor, cue, actor, null, null, 0,
                message.substring(0, Math.min(48, message.length())));
    }

    public static void describe(ServerPlayer viewer, CompoundTag root) {
        MinecraftServer server = viewer.serverLevel().getServer();
        Roster.Team team = TeamData.get(server).roster().team(viewer.getUUID());
        if (team == null) root.put("comm", new ListTag());
        else channel(server, team).describe(viewer, root, server.overworld().getGameTime());
    }

    public static void tick(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        var teams = TeamData.get(server).roster().teams();
        TEAMS.keySet().removeIf(id -> teams.stream().noneMatch(t -> t.id().equals(id)));
        for (Roster.Team team : teams) {
            Channel channel = channel(server, team);
            channel.joinedAt.keySet().removeIf(id -> !team.players().contains(id) || server.getPlayerList().getPlayer(id) == null);
            for (UUID id : team.players()) if (server.getPlayerList().getPlayer(id) != null) channel.joinedAt.putIfAbsent(id, now);
            channel.recent.values().removeIf(until -> until <= now);
            channel.entries.removeIf(line -> line.getLong("until") <= now);
            channel.watch.tick(server, team, channel, now);
            if (!channel.dirty) continue;
            channel.dirty = false;
            for (UUID id : team.players()) {
                ServerPlayer viewer = server.getPlayerList().getPlayer(id);
                if (viewer == null) continue;
                CompoundTag packet = new CompoundTag();
                packet.putString("radioTeam", team.id().toString());
                packet.putLong("now", now);
                channel.describe(viewer, packet, now);
                TeamWire.push(viewer, packet);
            }
        }
    }

    public static void clear() {
        TEAMS.clear();
        boundServer = null;
    }

    static final class Channel {
        final CombatWatch watch = new CombatWatch();
        final List<CompoundTag> entries = new ArrayList<>();
        final Map<String, Long> recent = new HashMap<>();
        final Map<UUID, Long> joinedAt = new HashMap<>();
        final String session = UUID.randomUUID().toString();
        long seq, suppressed;
        boolean dirty;

        boolean allow(String key, long now, int duration) {
            if (recent.getOrDefault(key, 0L) > now) {
                suppressed++;
                return false;
            }
            recent.put(key, now + duration);
            return true;
        }

        void send(MinecraftServer server, UUID actor, RadioCue cue, UUID subject, Entity observer,
                  Vec3 position, int count, String text) {
            long now = server.overworld().getGameTime();
            String dimension = observer == null ? "" : observer.level().dimension().location().toString();
            String key = cue.id + ":" + subject + ":" + text;
            int cooldown = switch (cue) {
                case HIT, HELP -> 240;
                case SAVED, INTERRUPTED, RESCUE, READY, ALL_READY, UNREADY, PULSE, CEASE, ARMED -> 1;
                case CONTACT, RECON -> 400;
                default -> 100;
            };
            if (!allow(key, now, cooldown)) return;
            if (cue == CHATTER && watch.alert(now)) return;
            CompoundTag row = new CompoundTag();
            row.putString("category", cue.id);
            row.putString("actor", actor.toString());
            row.putString("subject", subject.toString());
            row.putString("text", text.isEmpty() ? "tt.comm." + cue.id : text);
            row.putInt("priority", cue.priority);
            row.putLong("seq", ++seq);
            row.putLong("sent", now);
            row.putLong("until", now + (cue == DOWN ? 200 : 100));
            if (observer != null) row.putString("dimension", dimension);
            if (position != null) {
                row.putDouble("x", position.x);
                row.putDouble("y", position.y);
                row.putDouble("z", position.z);
                row.putInt("count", count);
            }
            if (cue == GROUP_ARRIVED || cue == GROUP_REJOINED) {
                entries.removeIf(old -> old.getString("subject").equals(subject.toString()));
            }
            if (cue == SAVED || cue == INTERRUPTED || cue == RESCUE) {
                entries.removeIf(old -> old.getString("subject").equals(subject.toString())
                        && switch (old.getString("category")) {
                            case "down" -> cue == SAVED;
                            case "coming", "rescue", "interrupted" -> true;
                            default -> false;
                        });
            }
            if (cue.priority >= 3) entries.removeIf(old -> old.getInt("priority") == 0);
            entries.add(row);
            entries.sort(ORDER);
            if (entries.size() > 24) entries.removeLast();
            dirty = true;
        }

        void describe(ServerPlayer viewer, CompoundTag root, long now) {
            ListTag rows = new ListTag();
            String dimension = viewer.level().dimension().location().toString();
            long since = joinedAt.computeIfAbsent(viewer.getUUID(), ignored -> now);
            for (CompoundTag row : entries) {
                if (row.getLong("sent") < since) continue;
                if (row.getLong("until") <= now || row.contains("dimension") && !dimension.equals(row.getString("dimension"))) continue;
                CompoundTag copy = row.copy();
                if (row.contains("count")) {
                    double dx = row.getDouble("x") - viewer.getX(), dz = row.getDouble("z") - viewer.getZ();
                    copy.putInt("distance", (int) Math.round(new Vec3(dx, row.getDouble("y") - viewer.getY(), dz).length()));
                    copy.putInt("bearing", RadioCue.sector(dx, dz, 0, 8));
                    copy.putInt("relative", RadioCue.sector(dx, dz, viewer.getYRot() + 180, 8));
                    copy.putInt("clock", RadioCue.sector(dx, dz, viewer.getYRot() + 180, 12));
                    copy.remove("x"); copy.remove("y"); copy.remove("z");
                }
                rows.add(copy);
            }
            root.put("comm", rows);
            root.putLong("commSuppressed", suppressed);
            root.putString("commSession", session);
        }
    }
}
