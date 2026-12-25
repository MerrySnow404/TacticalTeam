package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.core.RadioCue;
import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.core.Formation;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class Orders {
    private static final Object LOCK = new Object();
    private static final Map<MinecraftServer, ServerState> STATES = new WeakHashMap<>();
    private static final int TICK_INTERVAL = 5;
    private static final int STALL_TICKS = 300;
    private static final double ARRIVE_SQR = 4.0D;
    private static final double PROGRESS_STEP = 0.5D;
    private static final double PICK_DISTANCE = 48.0D;
    private static final String OK = "ok";

    private Orders() {
    }

    public static String apply(ServerPlayer actor, String action, UUID target, String scope) {
        if (actor == null) {
            return "invalid_actor";
        }
        String normalizedAction = action == null ? null : action.toLowerCase(Locale.ROOT);
        String normalizedScope = scope == null ? null : scope.toLowerCase(Locale.ROOT);
        if (normalizedAction == null || !isAction(normalizedAction)) {
            return "invalid_action";
        }
        if (normalizedScope == null || !isScope(normalizedScope)) {
            return "invalid_scope";
        }
        if ("cancel_move".equals(normalizedAction) && !"one".equals(normalizedScope)) return "invalid_scope";
        if ("one".equals(normalizedScope) && target == null) {
            return "invalid_target";
        }
        MinecraftServer server = actor.serverLevel().getServer();
        if (server == null) {
            return "invalid_server";
        }

        synchronized (LOCK) {
            TeamData data = TeamData.get(server);
            Roster roster = data.roster();
            Roster.Team team = roster.team(actor.getUUID());
            if (team == null) {
                return "not_in_team";
            }
            // A loaded maid can change owner between the five-tick movement updates.
            for (Roster.Maid ref : team.maids()) {
                if ("one".equals(normalizedScope) && !ref.id().equals(target)) continue;
                EntityMaid maid = findMaid(server, ref.id());
                if (maid != null && RosterActions.reconcile(maid)) team = roster.team(actor.getUUID());
            }
            boolean guardAction = "guard".equals(normalizedAction);
            boolean movement = !guardAction;
            List<UUID> selected = roster.select(actor.getUUID(), normalizedScope, target, movement);
            if (selected.isEmpty()) {
                Roster.Maid ref = target == null ? null : findMaid(team, target);
                if ("one".equals(normalizedScope) && ref == null) {
                    return "not_bound";
                }
                if (guardAction && ref != null && !ref.owner().equals(actor.getUUID())) {
                    return "not_owner";
                }
                return "not_permitted";
            }

            ServerPlayer leader = server.getPlayerList().getPlayer(team.leader());
            if ("regroup".equals(normalizedAction) && leader == null) {
                return "leader_offline";
            }
            Vec3 goal = "go".equals(normalizedAction) ? pickGoal(actor) : null;
            if ("go".equals(normalizedAction) && goal == null) {
                return "invalid_target";
            }

            ServerState state = STATES.computeIfAbsent(server, ignored -> new ServerState(data));
            ResourceKey<Level> dimension = actor.level().dimension();
            boolean answered = false;
            ArrivalBatch batch = new ArrivalBatch(selected.size());
            for (int selectedIndex = 0; selectedIndex < selected.size(); selectedIndex++) {
                UUID maidId = selected.get(selectedIndex);
                Roster.Maid ref = findMaid(team, maidId);
                if (ref == null) {
                    continue;
                }
                EntityMaid maid = findMaid(server, maidId);
                OrderKey key = new OrderKey(team.id(), maidId, ref.owner());
                switch (normalizedAction) {
                    case "go" -> applyGo(state, key, actor, maid, goal, dimension);
                    case "hold" -> applyHold(state, key, actor, maid);
                    case "regroup" -> {
                        Vec3 regroupGoal = regroupGoal(leader.position(), leader.getYRot(), team.formation(),
                                selectedIndex, selected.size());
                        applyRegroup(state, key, actor, maid, regroupGoal, leader.level().dimension());
                        Order regroup = state.orders.get(key);
                        regroup.slot = selectedIndex;
                        regroup.count = selected.size();
                    }
                    case "cancel_move" -> {
                        Order current = state.orders.get(key);
                        if (current == null || !current.moving()) return "no_movement";
                        if (maid == null || !maid.isAlive()) return "maid_not_found";
                        if (Aid.busy(server, maidId)) return "busy";
                        Movement.cancelPath(maid);
                        applyHold(state, key, actor, maid);
                        current.status = "cancelled";
                    }
                    case "guard" -> applyGuard(state, key, actor);
                    default -> {
                    }
                }
                Order applied = state.orders.get(key);
                if (movement && applied != null) applied.batch = batch;
                if (!answered && maid != null && maid.level() == actor.level() && maid.isAlive()
                        && !maid.isSleeping() && !Downed.isDown(server, maidId)) {
                    Comms.report(server, maidId, switch (normalizedAction) {
                        case "go" -> RadioCue.MOVING;
                        case "regroup" -> RadioCue.REGROUP;
                        case "hold" -> RadioCue.HOLD;
                        case "cancel_move" -> RadioCue.CANCEL_MOVE;
                        case "guard" -> applied != null && applied.guard ? RadioCue.GUARD_ON : RadioCue.GUARD_OFF;
                        default -> RadioCue.CONFIRM;
                    }, maidId);
                    answered = true;
                }
            }
            state.saveAnchors();
            return OK;
        }
    }

    private static void writeGoal(Order order, CompoundTag tag) {
        tag.putDouble("x", order.goal.x);
        tag.putDouble("y", order.goal.y);
        tag.putDouble("z", order.goal.z);
        tag.putString("dimension", order.dimension.location().toString());
    }

    @SubscribeEvent
    public static void onMaidRemoved(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof EntityMaid maid)
                || maid.getRemovalReason() != Entity.RemovalReason.KILLED) return;
        synchronized (LOCK) {
            ServerState state = STATES.get(level.getServer());
            if (state != null) {
                state.remove(maid.getUUID());
                state.followStatus.remove(maid.getUUID());
                state.saveAnchors();
            }
        }
    }

    public static void tick(MinecraftServer server) {
        if (server == null) return;
        synchronized (LOCK) {
            if (server.getTickCount() % TICK_INTERVAL != 0) {
                ServerState state = STATES.get(server);
                if (state != null) maintainHolds(server, state);
                return;
            }
            TeamData data = TeamData.get(server);
            Roster roster = data.roster();
            ServerState state = STATES.computeIfAbsent(server, ignored -> new ServerState(data));
            purge(state, server, roster);
            for (Roster.Team team : roster.teams()) {
                stepTeam(server, data, roster, state, team);
            }
            pruneFollow(state, roster, server);
            state.saveAnchors();
        }
    }

    static boolean following(MinecraftServer server, UUID maid) {
        ServerState state = STATES.get(server);
        Order order = state == null ? null : state.find(maid);
        return order == null || order.action == null;
    }

    static boolean guarding(MinecraftServer server, UUID team, UUID owner, UUID maid) {
        ServerState state = STATES.get(server);
        Order order = state == null ? null : state.orders.get(new OrderKey(team, maid, owner));
        return order != null && order.guard;
    }

    public static void describe(MinecraftServer server, UUID maid, CompoundTag row) {
        if (server == null || maid == null || row == null) {
            return;
        }
        synchronized (LOCK) {
            ServerState state = STATES.get(server);
            Order order = state == null ? null : state.find(maid);
            String action = "follow";
            String status = null;
            boolean guard = false;
            if (order != null) {
                guard = order.guard;
                if (order.action != null) {
                    action = order.action;
                    status = order.status;
                    if (order.goal != null && order.dimension != null) {
                        CompoundTag goal = new CompoundTag();
                        writeGoal(order, goal);
                        row.put("goal", goal);
                    }
                }
            }
            if (status == null) {
                String follow = state == null ? null : state.followStatus.get(maid);
                status = follow == null ? "follow" : follow;
            }
            row.putString("order", action);
            row.putString("status", status);
            row.putBoolean("guard", guard);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        synchronized (LOCK) {
            ServerState state = STATES.remove(event.getServer());
            if (state == null) {
                return;
            }
            for (Order order : state.orders.values()) {
                EntityMaid maid = findMaid(event.getServer(), order.key.maid());
                if (maid != null) {
                    Movement.release(maid);
                }
            }
            state.orders.clear();
            state.followStatus.clear();
        }
    }

    private static void stepTeam(MinecraftServer server, TeamData data, Roster roster, ServerState state, Roster.Team team) {
        ServerPlayer leader = server.getPlayerList().getPlayer(team.leader());
        float yaw = leader == null ? 0.0F : leader.getYRot();
        String formation = team.formation() == null ? "fan" : team.formation();
        for (Roster.Maid ref : team.maids()) {
            Order order = state.find(ref.id());
            EntityMaid maid = findMaid(server, ref.id());
            if (maid == null) {
                suspend(state, ref.id(), order);
                continue;
            }
            if (maid.isRemoved() || !maid.isAlive()) {
                state.remove(ref.id());
                state.followStatus.remove(ref.id());
                continue;
            }
            if ("arrived".equals(state.followStatus.get(ref.id()))) {
                state.followStatus.remove(ref.id());
            }
            if (RosterActions.reconcile(maid)) {
                state.remove(ref.id());
                state.followStatus.remove(ref.id());
                Movement.release(maid);
                continue;
            }
            if (Aid.busy(server, ref.id())) {
                continue;
            }
            ServerPlayer owner = server.getPlayerList().getPlayer(ref.owner());
            if (owner == null) {
                suspend(state, ref.id(), order);
                continue;
            }
            if (!maid.level().dimension().equals(owner.level().dimension())) {
                suspend(state, ref.id(), order);
                continue;
            }
            boolean guard = order != null && order.guard;
            if (order != null && "regroup".equals(order.action)) {
                if (leader == null || leader.level() != maid.level()) {
                    suspend(state, ref.id(), order);
                    continue;
                }
                if (!maid.level().dimension().equals(order.dimension)) {
                    order.dimension = leader.level().dimension();
                    order.goal = regroupGoal(leader.position(), yaw, formation, order.slot, order.count);
                    order.bestDistance = maid.position().distanceTo(order.goal);
                    order.stalledTicks = 0;
                }
            }
            if (order != null && "go".equals(order.action)) {
                ServerPlayer issuer = server.getPlayerList().getPlayer(order.issuer);
                GoState next = goState(issuer != null, issuer != null && issuer.level() == maid.level(),
                        maid.level().dimension().equals(order.dimension));
                if (next == GoState.RECOVER) {
                    recoverOrder(server, data, state, maid, owner, order);
                    continue;
                }
                if (next == GoState.SUSPEND) {
                    suspend(state, ref.id(), order);
                    continue;
                }
                order.clearPrevious();
            }
            if (order != null && order.goal != null && (!maid.level().dimension().equals(order.dimension)
                    || !maid.level().hasChunkAt(BlockPos.containing(order.goal)))) {
                suspend(state, ref.id(), order);
                continue;
            }
            if (order != null && "regroup".equals(order.action)) {
                stepRegroup(server, data, state, maid, owner, order);
            } else if (order != null && "go".equals(order.action)) {
                stepGo(server, data, roster, maid, owner, order);
            } else if (order != null && "hold".equals(order.action)) {
                stepHold(maid, owner, order);
            } else {
                stepFollow(state, maid, owner, ref, team, yaw, guard, order);
            }
        }
    }

    private static void stepGo(MinecraftServer server, TeamData data, Roster roster, EntityMaid maid, ServerPlayer owner, Order order) {
        double distanceSqr = maid.position().distanceToSqr(order.goal);
        boolean changed = false;
        if (distanceSqr <= ARRIVE_SQR) {
            order.action = "hold";
            order.status = "arrived";
            order.anchorPending = false;
            order.stalledTicks = 0;
            roster.award(order.key.owner(), 1);
            FieldTraining.award(owner, "arrive");
            data.stats().record(owner.getUUID(), com.merrysnow.tacticalteam.core.ActionStat.ARRIVE, 1);
            data.setDirty();
            order.batch.arrive(server, maid.getUUID(), false);
            changed = true;
        } else {
            double distance = Math.sqrt(distanceSqr);
            if (distance < order.bestDistance - PROGRESS_STEP) {
                order.bestDistance = distance;
                order.stalledTicks = 0;
            } else {
                order.stalledTicks += TICK_INTERVAL;
                if (order.stalledTicks >= STALL_TICKS) {
                    order.action = "hold";
                    order.goal = maid.position();
                    order.status = "failed";
                    order.anchorPending = false;
                    Comms.report(server, order.key.maid(), RadioCue.BLOCKED, order.key.maid());
                    changed = true;
                }
            }
        }
        String status = Movement.step(maid, owner, order.goal, false, order.guard);
        if (!"arrived".equals(order.status) && !"failed".equals(order.status)) {
            order.status = status == null ? "moving" : status;
        }
        if (changed) {
            pushState(owner);
            ServerPlayer issuer = server.getPlayerList().getPlayer(order.issuer);
            if (issuer != null && !issuer.getUUID().equals(owner.getUUID())) {
                pushState(issuer);
            }
        }
    }

    private static void stepRegroup(MinecraftServer server, TeamData data, ServerState state, EntityMaid maid,
            ServerPlayer owner, Order order) {
        double distanceSqr = maid.position().distanceToSqr(order.goal);
        UUID notifyIssuer = order.issuer;
        if (distanceSqr <= ARRIVE_SQR) {
            boolean guard = order.guard;
            UUID maidId = order.key.maid();
            order.clearPrevious();
            order.action = null;
            order.goal = null;
            order.dimension = null;
            order.anchorPending = false;
            order.stalledTicks = 0;
            order.status = "follow";
            order.movement = false;
            if (guard) {
                order.issuer = order.key.owner();
            } else {
                state.remove(maidId);
            }
            state.followStatus.put(maidId, "arrived");
            data.stats().record(owner.getUUID(), com.merrysnow.tacticalteam.core.ActionStat.RALLY_ARRIVE, 1);
            Movement.step(maid, owner, null, true, guard);
            data.setDirty();
            order.batch.arrive(server, maid.getUUID(), true);
            pushState(owner);
            ServerPlayer issuer = notifyIssuer == null ? null : server.getPlayerList().getPlayer(notifyIssuer);
            if (issuer != null && !issuer.getUUID().equals(owner.getUUID())) {
                pushState(issuer);
            }
            return;
        }
        double distance = Math.sqrt(distanceSqr);
        if (distance < order.bestDistance - PROGRESS_STEP) {
            order.bestDistance = distance;
            order.stalledTicks = 0;
        } else {
            order.stalledTicks += TICK_INTERVAL;
            if (order.stalledTicks >= STALL_TICKS) {
                recoverOrder(server, data, state, maid, owner, order);
                return;
            }
        }
        Movement.step(maid, owner, order.goal, false, order.guard);
        order.status = "moving";
    }

    private static void recoverOrder(MinecraftServer server, TeamData data, ServerState state, EntityMaid maid,
            ServerPlayer owner, Order order) {
        UUID failedIssuer = order.issuer;
        UUID maidId = order.key.maid();
        state.followStatus.remove(maidId);
        if (order.hasPrevious() && (order.previous.dimension() == null || maid.level().dimension().equals(order.previous.dimension()))
                && !data.roster().select(order.previous.issuer(), "one", maidId, order.previous.movement()).isEmpty()) {
            order.restorePrevious();
            resumeRecovered(maid, owner, order);
        } else {
            order.clearPrevious();
            if (order.guard) {
                order.action = null;
                order.goal = null;
                order.dimension = null;
                order.issuer = order.key.owner();
                order.movement = false;
            } else {
                state.remove(maidId);
            }
            Movement.step(maid, owner, null, true, order.guard);
        }
        data.setDirty();
        Comms.report(server, order.key.maid(), RadioCue.FAILED, order.key.maid());
        pushState(owner);
        ServerPlayer issuer = failedIssuer == null ? null : server.getPlayerList().getPlayer(failedIssuer);
        if (issuer != null && !issuer.getUUID().equals(owner.getUUID())) {
            pushState(issuer);
        }
    }

    private static void resumeRecovered(EntityMaid maid, ServerPlayer owner, Order order) {
        if (order.action == null) {
            Movement.step(maid, owner, null, true, order.guard);
            return;
        }
        if ((order.dimension != null && !maid.level().dimension().equals(order.dimension))
                || (order.goal != null && !maid.level().hasChunkAt(BlockPos.containing(order.goal)))) {
            order.status = "suspended";
            Movement.cancelPath(maid);
            return;
        }
        if ("go".equals(order.action) || "hold".equals(order.action)) {
            Movement.step(maid, owner, order.goal, false, order.guard);
            return;
        }
        Movement.release(maid);
    }

    private static void maintainHolds(MinecraftServer server, ServerState state) {
        for (Order order : state.orders.values()) {
            if (!"hold".equals(order.action) || order.goal == null) continue;
            ServerPlayer owner = server.getPlayerList().getPlayer(order.key.owner());
            if (owner == null || !owner.level().dimension().equals(order.dimension)
                    || !owner.level().hasChunkAt(BlockPos.containing(order.goal))) continue;
            Roster.Team team = state.data.roster().team(owner.getUUID());
            if (team == null || !team.id().equals(order.key.team()) || findMaid(team, order.key.maid()) == null) continue;
            Entity loaded = owner.serverLevel().getEntity(order.key.maid());
            if (loaded instanceof EntityMaid maid && maid.isAlive() && maid.isTame()
                    && order.key.owner().equals(maid.getOwnerUUID()) && !Aid.busy(server, order.key.maid())) {
                stepHold(maid, owner, order);
            }
        }
    }

    private static void stepHold(EntityMaid maid, ServerPlayer owner, Order order) {
        if (order.goal == null || order.anchorPending) {
            order.dimension = maid.level().dimension();
            order.goal = maid.position();
            order.anchorPending = false;
        }
        String status = Movement.step(maid, owner, order.goal, false, order.guard);
        boolean settled = "hold".equals(status) || "arrived".equals(status);
        if (!"failed".equals(order.status) && !(settled && "arrived".equals(order.status))) {
            order.status = status;
        }
    }

    static Vec3 followGoal(Roster.Team team, Roster.Maid ref, Vec3 owner, float yaw) {
        int index = 0;
        int count = 0;
        for (Roster.Maid candidate : team.maids()) {
            if (!candidate.owner().equals(ref.owner())) {
                continue;
            }
            if (candidate.id().equals(ref.id())) {
                index = count;
            }
            count++;
        }
        return regroupGoal(owner, yaw, team.formation() == null ? "fan" : team.formation(), index, count);
    }

    private static void stepFollow(ServerState state, EntityMaid maid, ServerPlayer owner, Roster.Maid ref,
            Roster.Team team, float yaw, boolean guard, Order order) {
        UUID maidId = ref.id();
        Vec3 goal = followGoal(team, ref, owner.position(), yaw);
        String status = Movement.step(maid, owner, goal, true, guard);
        if (status != null) {
            state.followStatus.put(maidId, status);
            if (order != null) {
                order.status = status;
            }
        }
    }

    enum GoState { MOVE, SUSPEND, RECOVER }

    static GoState goState(boolean issuerOnline, boolean issuerWithMaid, boolean goalInMaidDimension) {
        if (!issuerOnline) return GoState.SUSPEND;
        if (goalInMaidDimension) return GoState.MOVE;
        // A point in another world cannot be retargeted like a regroup slot.
        return issuerWithMaid ? GoState.RECOVER : GoState.SUSPEND;
    }

    private static void applyGo(ServerState state, OrderKey key, ServerPlayer actor, EntityMaid maid, Vec3 goal,
            ResourceKey<Level> dimension) {
        Order previous = state.orders.get(key);
        boolean deferred = maid == null || !dimension.equals(maid.level().dimension());
        if (deferred && previous != null && "hold".equals(previous.action)) previous.capturePrevious();
        Order order = ensure(state, key, actor, true);
        if (!deferred) order.clearPrevious();
        order.action = "go";
        order.goal = goal;
        order.dimension = dimension;
        order.anchorPending = false;
        order.stalledTicks = 0;
        order.status = deferred ? "suspended" : "moving";
        order.bestDistance = deferred ? Double.MAX_VALUE : maid.position().distanceTo(goal);
    }

    private static void applyHold(ServerState state, OrderKey key, ServerPlayer actor, EntityMaid maid) {
        Order order = ensure(state, key, actor, true);
        order.clearPrevious();
        order.action = "hold";
        order.dimension = maid == null ? null : maid.level().dimension();
        order.stalledTicks = 0;
        order.status = "holding";
        order.bestDistance = Double.MAX_VALUE;
        if (maid == null) {
            order.goal = null;
            order.anchorPending = true;
        } else {
            order.goal = maid.position();
            order.anchorPending = false;
        }
    }

    static Vec3 regroupGoal(Vec3 center, float yaw, String formation, int index, int count) {
        Formation.Offset offset = Formation.offset(formation, index, count, yaw);
        return center.add(offset.x(), 0.0D, offset.z());
    }

    private static void applyRegroup(ServerState state, OrderKey key, ServerPlayer actor, EntityMaid maid, Vec3 goal,
            ResourceKey<Level> dimension) {
        Order order = state.orders.get(key);
        if (order == null) {
            order = new Order(key);
            state.orders.put(key, order);
            order.previousCaptured = true;
        } else if (!order.previousCaptured) {
            order.capturePrevious();
        }
        order.action = "regroup";
        order.goal = goal;
        order.dimension = dimension;
        order.anchorPending = false;
        order.stalledTicks = 0;
        order.status = "moving";
        order.issuer = actor.getUUID();
        order.movement = true;
        order.bestDistance = maid == null ? Double.MAX_VALUE : Math.sqrt(maid.position().distanceToSqr(goal));
    }

    private static void applyGuard(ServerState state, OrderKey key, ServerPlayer actor) {
        Order order = state.orders.get(key);
        if (order == null) order = ensure(state, key, actor, false);
        order.guard = !order.guard;
        GunnerDuty.guard(actor, key.maid(), order.guard);
        if (!order.guard && order.action == null) {
            state.orders.remove(key);
        }
    }

    private static Order ensure(ServerState state, OrderKey key, ServerPlayer actor, boolean movement) {
        Order order = state.orders.computeIfAbsent(key, Order::new);
        order.issuer = actor.getUUID();
        order.movement = movement;
        return order;
    }

    static void rosterChanged(MinecraftServer server, TeamData data) {
        synchronized (LOCK) {
            ServerState state = STATES.computeIfAbsent(server, ignored -> new ServerState(data));
            purge(state, server, data.roster());
            pruneFollow(state, data.roster(), server);
            state.saveAnchors();
        }
    }

    private static void purge(ServerState state, MinecraftServer server, Roster roster) {
        Iterator<Map.Entry<OrderKey, Order>> iterator = state.orders.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            Order order = entry.getValue();
            Roster.Team team = findTeam(roster, order.key.team());
            Roster.Maid ref = team == null ? null : findMaid(team, order.key.maid());
            boolean bound = ref != null && ref.owner().equals(order.key.owner());
            UUID id = order.key.maid();
            if (bound && !roster.select(order.issuer, "one", id, order.movement).isEmpty()) continue;
            state.followStatus.remove(id);
            EntityMaid maid = findMaid(server, id);
            if (bound && order.guard) {
                // Leadership changes revoke movement, not the owner's independent guard.
                Order guard = new Order(order.key);
                guard.issuer = ref.owner();
                guard.guard = true;
                entry.setValue(guard);
            } else {
                iterator.remove();
            }
            if (maid != null) {
                if (bound) Movement.cancelPath(maid);
                else Movement.release(maid);
            }
        }
    }

    private static Vec3 pickGoal(ServerPlayer actor) {
        ServerLevel level = actor.serverLevel();
        BlockHitResult blockHit = Markers.blockRay(level, actor.getEyePosition(), actor.getLookAngle(), PICK_DISTANCE);
        if (blockHit == null) return null;
        BlockPos stand = blockHit.getBlockPos().relative(blockHit.getDirection());
        BlockPos above = stand.above();
        BlockPos floorPos = stand.below();
        if (!level.getWorldBorder().isWithinBounds(stand) || !level.hasChunkAt(stand) || !level.hasChunkAt(above)
                || !level.hasChunkAt(floorPos)) {
            return null;
        }
        BlockState floor = level.getBlockState(floorPos);
        BlockState at = level.getBlockState(stand);
        BlockState head = level.getBlockState(above);
        if (floor.liquid() || at.liquid() || head.liquid()) {
            return null;
        }
        if (!floor.isFaceSturdy(level, floorPos, Direction.UP)) {
            return null;
        }
        if (!at.getCollisionShape(level, stand).isEmpty() || !head.getCollisionShape(level, above).isEmpty()) {
            return null;
        }
        return new Vec3(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D);
    }

    private static void pushState(ServerPlayer player) {
        Dispatch.refresh(player);
    }

    private static void markSuspended(ServerState state, UUID maidId) {
        state.followStatus.put(maidId, "suspended");
    }

    private static void suspend(ServerState state, UUID maidId, Order order) {
        markSuspended(state, maidId);
        if (order != null && order.action != null) {
            order.status = "suspended";
        }
    }

    private static void pruneFollow(ServerState state, Roster roster, MinecraftServer server) {
        if (state.followStatus.isEmpty()) {
            return;
        }
        Set<UUID> valid = new HashSet<>();
        for (Roster.Team team : roster.teams()) {
            for (Roster.Maid maid : team.maids()) {
                valid.add(maid.id());
            }
        }
        state.followStatus.keySet().removeIf(id -> {
            if (valid.contains(id)) return false;
            Movement.release(findMaid(server, id));
            return true;
        });
    }

    private static boolean isAction(String action) {
        return "go".equals(action) || "hold".equals(action) || "regroup".equals(action)
                || "guard".equals(action) || "cancel_move".equals(action);
    }

    private static boolean isScope(String scope) {
        return "all".equals(scope) || "one".equals(scope) || "dawn".equals(scope) || "dusk".equals(scope);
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

    private record OrderKey(UUID team, UUID maid, UUID owner) {
    }

    private static final class ArrivalBatch {
        final UUID id = UUID.randomUUID();
        final int size;
        int arrived;

        ArrivalBatch(int size) { this.size = size; }

        void arrive(MinecraftServer server, UUID actor, boolean regroup) {
            arrived++;
            if (size > 1 && arrived == size) {
                Comms.report(server, actor, regroup ? RadioCue.GROUP_REJOINED : RadioCue.GROUP_ARRIVED, id);
            } else if (arrived == 1) {
                Comms.report(server, actor, regroup ? RadioCue.REJOINED : RadioCue.ARRIVED, id);
            }
        }
    }

    private static final class Order {
        private final OrderKey key;
        private UUID issuer;
        private String action;
        private Vec3 goal;
        private ResourceKey<Level> dimension;
        private boolean anchorPending;
        private boolean guard;
        private boolean movement;
        private String status = "follow";
        private double bestDistance = Double.MAX_VALUE;
        private int stalledTicks;
        private ArrivalBatch batch = new ArrivalBatch(1);
        private PreviousState previous;
        private boolean previousCaptured;
        private int slot;
        private int count;

        private Order(OrderKey key) {
            this.key = key;
        }

        private boolean hasPrevious() {
            return this.previousCaptured && this.previous != null;
        }

        private boolean moving() {
            return "go".equals(action) || "regroup".equals(action);
        }

        private void capturePrevious() {
            this.previous = new PreviousState(this.action, this.goal, this.dimension, this.anchorPending,
                    this.movement, this.status, this.issuer, this.bestDistance, this.stalledTicks);
            this.previousCaptured = true;
        }

        private void clearPrevious() {
            this.previous = null;
            this.previousCaptured = false;
        }

        private void restorePrevious() {
            PreviousState saved = this.previous;
            if (saved == null) {
                return;
            }
            this.action = saved.action();
            this.goal = saved.goal();
            this.dimension = saved.dimension();
            this.anchorPending = saved.anchorPending();
            this.movement = saved.movement();
            this.status = saved.status();
            this.issuer = saved.issuer();
            this.bestDistance = saved.bestDistance();
            this.stalledTicks = saved.stalledTicks();
            clearPrevious();
        }

    }

    private record PreviousState(String action, Vec3 goal, ResourceKey<Level> dimension, boolean anchorPending,
            boolean movement, String status, UUID issuer, double bestDistance, int stalledTicks) {
    }

    private static final class ServerState {
        private final Map<OrderKey, Order> orders = new HashMap<>();
        private final Map<UUID, String> followStatus = new HashMap<>();
        private final TeamData data;

        private ServerState(TeamData data) {
            this.data = data;
            CompoundTag anchors = data.extra().getCompound("anchors");
            for (Roster.Team team : data.roster().teams()) {
                for (Roster.Maid maid : team.maids()) {
                    CompoundTag tag = anchors.getCompound(maid.id().toString());
                    if (!tag.hasUUID("team") || !tag.hasUUID("owner") || !tag.hasUUID("issuer")
                            || !team.id().equals(tag.getUUID("team")) || !maid.owner().equals(tag.getUUID("owner"))) continue;
                    ResourceLocation dim = ResourceLocation.tryParse(tag.getString("dimension"));
                    UUID issuer = tag.getUUID("issuer");
                    if (dim == null || data.roster().select(issuer, "one", maid.id(), true).isEmpty()) continue;
                    Order order = new Order(new OrderKey(team.id(), maid.id(), maid.owner()));
                    order.goal = new Vec3(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"));
                    if (!Double.isFinite(order.goal.lengthSqr())) continue;
                    order.dimension = ResourceKey.create(Registries.DIMENSION, dim);
                    order.issuer = issuer;
                    order.action = "hold";
                    order.status = "holding";
                    order.movement = true;
                    order.guard = tag.getBoolean("guard");
                    orders.put(order.key, order);
                }
            }
        }

        private void saveAnchors() {
            CompoundTag anchors = new CompoundTag();
            for (Order order : orders.values()) {
                if (!"hold".equals(order.action) || order.goal == null || order.dimension == null) continue;
                CompoundTag tag = new CompoundTag();
                tag.putUUID("team", order.key.team());
                tag.putUUID("owner", order.key.owner());
                tag.putUUID("issuer", order.issuer);
                tag.putBoolean("guard", order.guard);
                writeGoal(order, tag);
                anchors.put(order.key.maid().toString(), tag);
            }
            if (!anchors.equals(data.extra().getCompound("anchors"))) {
                data.extra().put("anchors", anchors);
                data.setDirty();
            }
        }

        private Order find(UUID maid) {
            for (Order order : this.orders.values()) {
                if (order.key.maid().equals(maid)) {
                    return order;
                }
            }
            return null;
        }

        private void remove(UUID maid) {
            this.orders.values().removeIf(order -> order.key.maid().equals(maid));
        }
    }
}
