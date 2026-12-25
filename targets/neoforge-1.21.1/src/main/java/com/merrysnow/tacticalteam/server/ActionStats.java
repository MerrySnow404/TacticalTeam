package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.core.ActionStat;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import static com.merrysnow.tacticalteam.core.ActionStat.*;

/** Server-thread state owned by this world's TeamData. Only the counters persist. */
final class ActionStats {
    private static final String ROOT = "operations";
    private static final int PAIR_TICKS = 100;
    private final TeamData data;
    private final Map<UUID, Ride> rides = new HashMap<>();
    private final Map<Target, Hit> hits = new HashMap<>();
    private final Map<UUID, Integer> wheels = new HashMap<>();

    private record Ride(UUID team, UUID vehicle, ServerLevel level, Vec3 position) {}
    private record Target(UUID team, UUID victim) {}
    private record Hit(UUID attacker, UUID credit, long tick) {}

    ActionStats(TeamData data) { this.data = data; }

    private static CompoundTag child(CompoundTag parent, String key) {
        if (!parent.contains(key)) parent.put(key, new CompoundTag());
        return parent.getCompound(key);
    }

    private CompoundTag counters(UUID player) {
        return child(child(data.extra(), ROOT), player.toString());
    }

    private static final ActionStat[] ACTIVE = ActionStat.values();

    void describe(UUID player, CompoundTag packet) {
        var values = data.extra().getCompound(ROOT).getCompound(player.toString());
        if (values.isEmpty()) return;
        var visible = new CompoundTag();
        for (ActionStat stat : ACTIVE) {
            long value = values.getLong(stat.name());
            if (value > 0) visible.putLong(stat.name(), value);
        }
        if (!visible.isEmpty()) packet.put(ROOT, visible);
    }

    static void count(ServerPlayer player, ActionStat stat) { add(player, stat, 1); }

    static void add(ServerPlayer player, ActionStat stat, long delta) {
        if (delta > 0 && !player.isSpectator()) {
            TeamData.get(player.serverLevel().getServer()).stats().record(player.getUUID(), stat, delta);
        }
    }

    void record(UUID player, ActionStat stat, long delta) {
        if (delta <= 0) return;
        var values = counters(player);
        long old = values.getLong(stat.name());
        values.putLong(stat.name(), Math.min(old, Long.MAX_VALUE - delta) + delta);
        data.setDirty();
    }

    void wheel(ServerPlayer player, int tick) {
        // Opening the wheel must not consume a command slot or replace command feedback.
        UUID id = player.getUUID();
        if (!player.isSpectator() && player.isAlive() && !Integer.valueOf(tick).equals(wheels.put(id, tick))) {
            record(id, WHEEL_OPEN, 1);
        }
    }

    static void completed(ServerPlayer player, String action, String value) {
        ActionStat stat = switch (action) {
            case "bind" -> BIND;
            case "go" -> GO;
            case "guard" -> GUARD;
            case "regroup" -> REGROUP;
            case "hold" -> HOLD;
            case "mark" -> MARK;
            case "survey" -> SURVEY;
            case "assign" -> ASSIGN;
            case "pulse" -> PULSE;
            case "support" -> switch (value.toLowerCase(Locale.ROOT)) {
                case "discover" -> DISCOVER;
                case "share_supply" -> SHARE_SUPPLY;
                case "call_boat" -> CALL_BOAT;
                default -> null;
            };
            default -> null;
        };
        if (stat != null) count(player, stat);
    }

    void logout(UUID player) {
        wheels.remove(player);
        rides.remove(player);
        hits.values().removeIf(hit -> hit.credit.equals(player));
    }

    void tick(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        if (now % 20 == 0) hits.values().removeIf(hit -> now - hit.tick > PAIR_TICKS);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            Roster.Team team = data.roster().team(id);
            if (team == null || player.isSpectator() || !player.isAlive()) {
                rides.remove(id);
                continue;
            }
            record(id, TEAM_TIME, 1);
            record(id, switch (team.formation()) {
                case "row" -> ROW_TIME;
                case "column" -> COLUMN_TIME;
                default -> FAN_TIME;
            }, 1);
            ride(player, team);
        }
    }

    private static boolean member(Roster.Team team, Entity entity) {
        UUID id = entity.getUUID();
        if (entity instanceof ServerPlayer) return team.players().contains(id);
        return entity instanceof EntityMaid maid && maid.isTame() && team.maids().stream()
                .anyMatch(ref -> ref.id().equals(id) && ref.owner().equals(maid.getOwnerUUID()));
    }

    private void ride(ServerPlayer player, Roster.Team team) {
        UUID id = player.getUUID();
        Entity vehicle = player.getRootVehicle();
        if (vehicle == player || vehicle.getPassengersAndSelf().noneMatch(other -> other != vehicle && other != player
                && other.isAlive() && !other.isSpectator() && member(team, other))) {
            rides.remove(id);
            return;
        }
        Ride ride = new Ride(team.id(), vehicle.getUUID(), player.serverLevel(), vehicle.position());
        Ride last = rides.put(id, ride);
        record(id, RIDE_TIME, 1);
        if (last == null || !last.team.equals(ride.team) || !last.vehicle.equals(ride.vehicle) || last.level != ride.level) {
            record(id, RIDE_START, 1);
            return;
        }
        double distance = last.position.distanceTo(ride.position);
        if (distance > 16) return; // Discontinuous movement, e.g. a vehicle teleport.
        record(id, RIDE_DISTANCE, Math.round(distance * Unit.DISTANCE.scale));
    }

    void damage(LivingEntity victim, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        UUID credit = attacker instanceof ServerPlayer ? attacker.getUUID()
                : attacker instanceof EntityMaid maid ? maid.getOwnerUUID() : null;
        if (credit == null || attacker.isSpectator()) return;
        Roster.Team team = data.roster().team(credit);
        if (team == null || !member(team, attacker) || member(team, victim)) return;
        boolean maid = attacker instanceof EntityMaid;
        record(credit, maid ? MAID_HIT : PLAYER_HIT, 1);
        record(credit, maid ? MAID_DAMAGE : PLAYER_DAMAGE, Math.round(amount * (double) Unit.DAMAGE.scale));
        pair(team.id(), victim.getUUID(), attacker.getUUID(), credit, victim.level().getGameTime());
    }

    void pair(UUID team, UUID victim, UUID attacker, UUID credit, long now) {
        Target target = new Target(team, victim);
        Hit previous = hits.put(target, new Hit(attacker, credit, now));
        if (previous == null || previous.attacker.equals(attacker) || now - previous.tick > PAIR_TICKS) return;
        hits.remove(target);
        record(credit, CO_ATTACK, 1);
        if (!credit.equals(previous.credit)) record(previous.credit, CO_ATTACK, 1);
    }
}
