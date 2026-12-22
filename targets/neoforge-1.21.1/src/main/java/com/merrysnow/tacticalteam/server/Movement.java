package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class Movement {
    private static final Map<UUID, Lease> LEASES = new ConcurrentHashMap<>();
    private static final long LEASE_TICKS = 40L;
    private static final long TELEPORT_COOLDOWN_TICKS = 200L;
    private static final long STUCK_TICKS = 40L;
    private static final double STOP_DISTANCE_SQR = 4.0D;
    private static final double FOLLOW_ARRIVAL_SQR = 1.0D;
    private static final double TELEPORT_DISTANCE_SQR = 36.0D;
    private static final double BOAT_DISTANCE_SQR = 6.25D;
    private static final double BOAT_LOSS_DISTANCE_SQR = 16.0D;
    private static final double FOLLOW_SPEED = 0.5D;
    // PathNavigation#setSpeedModifier scales MOVEMENT_SPEED directly: the 0.5 follow
    // modifier yields ~4.2 blocks/s, so the ~2.1 blocks/s sneak target uses factor 0.5.
    private static final double SNEAK_FOLLOW_FACTOR = 0.5D;
    private static final double MOVE_SPEED = 0.6D;
    private static final int SHORE_RADIUS = 4;

    private Movement() {
    }

    public static String step(EntityMaid maid, ServerPlayer owner, Vec3 goal, boolean follow, boolean guard) {
        if (maid == null || maid.isRemoved() || !(maid.level() instanceof ServerLevel level)) {
            return "invalid";
        }
        long now = level.getGameTime();
        Lease lease = LEASES.computeIfAbsent(maid.getUUID(), ignored -> new Lease(now));
        lease.expiresAt = now + LEASE_TICKS;

        if (owner == null || owner.isRemoved()) {
            setQuiet(maid, lease, false);
            halt(maid);
            return result(lease, "no_owner");
        }
        lease.ownerId = owner.getUUID();
        if (owner.level() != level) {
            setQuiet(maid, lease, false);
            halt(maid);
            return result(lease, "dimension");
        }

        if (maid.isMaidInSittingPose() || maid.isSleeping()) {
            setQuiet(maid, lease, false);
            halt(maid);
            return result(lease, "rest");
        }
        if (maid.isLeashed()) {
            setQuiet(maid, lease, false);
            halt(maid);
            return result(lease, "leashed");
        }

        Entity ownerVehicle = owner.getControlledVehicle();
        Entity ridden = maid.getVehicle();
        if (ridden != null) {
            setQuiet(maid, lease, false);
            if (ownerVehicle == ridden && BoatAccess.supports(ridden)) {
                lease.autoVehicle = ridden.getUUID();
                return result(lease, BoatAccess.isBoat(ridden) ? "aboard" : "on_vehicle");
            }
            if (lease.autoVehicle != null && lease.autoVehicle.equals(ridden.getUUID())) {
                if (!disembark(maid, owner, ridden)) return result(lease, "wait_landing");
                lease.autoVehicle = null;
                lease.navTarget = null;
                lease.stuckSince = 0L;
                if (follow) {
                    return result(lease, "disembark");
                }
            } else {
                return result(lease, "passenger");
            }
        }

        if (hasCombat(maid) && (guard || (!follow && goal != null && maid.distanceToSqr(goal) <= STOP_DISTANCE_SQR))) {
            setQuiet(maid, lease, false);
            return result(lease, "fight");
        }

        if (follow) {
            boolean sneaking = owner.isShiftKeyDown();
            setQuiet(maid, lease, sneaking);
            if (ownerVehicle != null) {
                lease.sneakSpeedApplied = false;
                String status = boardOrWait(maid, owner, ownerVehicle, lease, now);
                if (maid.getVehicle() != null) {
                    setQuiet(maid, lease, false);
                }
                return result(lease, status);
            }
            return result(lease, driveFollow(maid, owner, goal, lease, now, sneaking));
        }
        setQuiet(maid, lease, false);

        if (goal == null) {
            halt(maid);
            return result(lease, "invalid");
        }
        if (maid.distanceToSqr(goal) <= FOLLOW_ARRIVAL_SQR) {
            stay(maid, goal);
            lease.navTarget = null;
            boolean first = !lease.arrived;
            lease.arrived = true;
            return result(lease, first ? "arrived" : "hold");
        }
        lease.arrived = false;
        driveGoal(maid, goal, lease, now);
        return result(lease, maid.getNavigation().isStuck() ? "stuck" : "go");
    }

    public static void release(EntityMaid maid) {
        if (maid == null) {
            return;
        }
        Lease lease = LEASES.remove(maid.getUUID());
        if (lease == null) {
            return;
        }
        QuietFollow.update(maid, false);
        if (!(maid.level() instanceof ServerLevel)) {
            return;
        }
        restoreSpeed(maid, lease);
        halt(maid);
        Entity vehicle = maid.getVehicle();
        if (lease.autoVehicle != null && vehicle != null
                && lease.autoVehicle.equals(vehicle.getUUID())) {
            ServerPlayer owner = maid.getOwner() instanceof ServerPlayer player ? player : null;
            if (maid.isRemoved()) return;
            BoatAccess.preventReboarding(maid, vehicle);
            if (!disembark(maid, owner, vehicle)) {
                lease.expiresAt = maid.level().getGameTime() + 10;
                lease.status = "wait_landing";
                LEASES.put(maid.getUUID(), lease);
            }
        }
    }

    public static String status(EntityMaid maid) {
        if (maid == null) {
            return "invalid";
        }
        Lease lease = LEASES.get(maid.getUUID());
        return lease == null ? "idle" : lease.status;
    }

    public static boolean blocksVanillaFollow(EntityMaid maid) {
        if (maid == null || !(maid.level() instanceof ServerLevel level)) {
            return false;
        }
        Lease lease = LEASES.get(maid.getUUID());
        if (lease != null && level.getGameTime() < lease.expiresAt) return true;
        // A reloaded maid may start its follow task before the first order tick.
        var anchors = TeamData.get(level.getServer()).extra().getCompound("anchors");
        var anchor = anchors.getCompound(maid.getUUID().toString());
        return anchor.hasUUID("owner") && anchor.getUUID("owner").equals(maid.getOwnerUUID());
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Entity entity = event.getEntity();
        BoatAccess.forget(entity);
        if (entity instanceof EntityMaid maid) {
            release(maid);
            return;
        }
        if (BoatAccess.supports(entity)) {
            onBoatLeaveLevel(level, entity);
        }
    }

    private static void onBoatLeaveLevel(ServerLevel level, Entity boat) {
        Entity.RemovalReason reason = boat.getRemovalReason();
        if (reason != Entity.RemovalReason.KILLED && reason != Entity.RemovalReason.DISCARDED) {
            return;
        }
        MinecraftServer server = level.getServer();
        if (server == null) {
            return;
        }
        UUID boatId = boat.getUUID();
        List<UUID> matches = new ArrayList<>();
        for (Map.Entry<UUID, Lease> entry : LEASES.entrySet()) {
            if (boatId.equals(entry.getValue().autoVehicle)) {
                matches.add(entry.getKey());
            }
        }
        for (UUID maidId : matches) {
            Lease lease = LEASES.get(maidId);
            if (lease == null || !boatId.equals(lease.autoVehicle)) {
                continue;
            }
            if (!(level.getEntity(maidId) instanceof EntityMaid maid) || maid.isRemoved()
                    || maid.getVehicle() != null) {
                continue;
            }
            if (maid.distanceToSqr(boat) > BOAT_LOSS_DISTANCE_SQR) {
                continue;
            }
            if (!activeOwner(level, server, maid, lease) || !stillBound(server, maidId, lease)) {
                continue;
            }
            BlockPos shore = BoatAccess.isBoat(boat) ? findStandable(level, maid, boat.blockPosition(), SHORE_RADIUS) : null;
            if (shore != null) {
                setQuiet(maid, lease, false);
                maid.teleportTo(shore.getX() + 0.5D, shore.getY(), shore.getZ() + 0.5D);
                halt(maid);
            }
            lease.autoVehicle = null;
            lease.navTarget = null;
            lease.stuckSince = 0L;
            lease.status = "disembark";
        }
    }

    private static boolean activeOwner(ServerLevel level, MinecraftServer server, EntityMaid maid, Lease lease) {
        UUID ownerId = lease.ownerId != null ? lease.ownerId
                : (maid.isTame() ? maid.getOwnerUUID() : null);
        if (ownerId == null || !maid.isTame() || !ownerId.equals(maid.getOwnerUUID())) {
            return false;
        }
        ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
        return owner != null && !owner.isRemoved() && owner.level() == level;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        long now = server.overworld().getGameTime();
        List<UUID> stale = new ArrayList<>();
        for (Map.Entry<UUID, Lease> entry : LEASES.entrySet()) {
            UUID maidId = entry.getKey();
            Lease lease = entry.getValue();
            if (now >= lease.expiresAt || !stillBound(server, maidId, lease)) {
                stale.add(maidId);
            }
        }
        for (UUID maidId : stale) {
            EntityMaid maid = findLoadedMaid(server, maidId);
            if (maid != null && !maid.isRemoved()) {
                release(maid);
            } else {
                LEASES.remove(maidId);
            }
        }
    }

    private static boolean stillBound(MinecraftServer server, UUID maidId, Lease lease) {
        Roster.Team team = null;
        Roster.Maid bound = null;
        for (Roster.Team candidate : TeamData.get(server).roster().teams()) {
            for (Roster.Maid maid : candidate.maids()) {
                if (maid.id().equals(maidId)) {
                    team = candidate;
                    bound = maid;
                    break;
                }
            }
            if (bound != null) {
                break;
            }
        }
        if (bound == null) {
            return false;
        }
        if (lease.ownerId != null && !lease.ownerId.equals(bound.owner())) {
            return false;
        }
        if (!team.players().contains(bound.owner())) {
            return false;
        }
        EntityMaid maid = findLoadedMaid(server, maidId);
        if (maid != null) {
            UUID actualOwner = maid.isTame() ? maid.getOwnerUUID() : null;
            if (actualOwner == null || !actualOwner.equals(bound.owner())) {
                return false;
            }
            if (lease.ownerId != null && !lease.ownerId.equals(actualOwner)) {
                return false;
            }
        }
        return true;
    }

    private static EntityMaid findLoadedMaid(MinecraftServer server, UUID maidId) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntity(maidId) instanceof EntityMaid maid) {
                return maid;
            }
        }
        return null;
    }

    private static String driveFollow(EntityMaid maid, ServerPlayer owner, Vec3 goal, Lease lease, long now,
            boolean sneaking) {
        Vec3 target = slotTarget(goal, owner);
        double distance = maid.distanceToSqr(target);
        if (distance <= FOLLOW_ARRIVAL_SQR) {
            stay(maid, target);
            lease.stuckSince = 0L;
            return "follow";
        }
        double speed = sneaking ? FOLLOW_SPEED * SNEAK_FOLLOW_FACTOR : FOLLOW_SPEED;
        PathNavigation navigation = maid.getNavigation();
        // Arrival is measured above; stopping one block short can merge adjacent slots.
        maid.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, (float) speed, 0));
        navigation.setSpeedModifier(speed);
        lease.sneakSpeedApplied = sneaking;
        boolean repath = navigation.isDone() || !BlockPos.containing(target).equals(navigation.getTargetPos())
                || lease.navTarget == null || lease.navTarget.distanceToSqr(target) > 1.0D;
        if (repath && now - lease.lastPathTick >= 5L) {
            navigation.moveTo(target.x, target.y, target.z, 0, speed);
            lease.lastPathTick = now;
            lease.navTarget = target;
        }
        if (distance > TELEPORT_DISTANCE_SQR && (navigation.isDone() || navigation.isStuck())) {
            return teleport(maid, owner, lease, now);
        }
        lease.stuckSince = 0L;
        return "follow";
    }

    private static Vec3 slotTarget(Vec3 goal, ServerPlayer owner) {
        if (goal != null && Double.isFinite(goal.x) && Double.isFinite(goal.y) && Double.isFinite(goal.z)) {
            return goal;
        }
        return owner.position();
    }

    private static String boardOrWait(EntityMaid maid, ServerPlayer owner, Entity vehicle, Lease lease, long now) {
        String wait = BoatAccess.waitReason(vehicle, owner, maid);
        if (wait != null) {
            stay(maid, maid.position());
            lease.navTarget = null;
            lease.stuckSince = 0L;
            return wait;
        }
        Vec3 vehiclePos = vehicle instanceof LimitlessVehicle
                ? LimitlessVehicle.boardingPoint(vehicle.getBoundingBox(), maid.position()) : vehicle.position();
        if (maid.distanceToSqr(vehiclePos) <= BOAT_DISTANCE_SQR) {
            boolean boarded;
            BoatAccess.permit(maid, vehicle);
            try {
                boarded = maid.startRiding(vehicle);
            } finally {
                BoatAccess.clearPermit(maid, vehicle);
            }
            if (boarded) {
                lease.autoVehicle = vehicle.getUUID();
                lease.stuckSince = 0L;
                lease.navTarget = null;
                halt(maid);
                return BoatAccess.isBoat(vehicle) ? "aboard" : "on_vehicle";
            }
            halt(maid);
            return "wait_seat";
        }
        PathNavigation navigation = maid.getNavigation();
        maid.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(vehiclePos, (float) MOVE_SPEED, 1));
        if (!(vehicle instanceof LimitlessVehicle) && maid.distanceToSqr(vehicle) > TELEPORT_DISTANCE_SQR && navigation.isStuck()) {
            return teleport(maid, owner, lease, now);
        }
        boolean repath = navigation.isDone() || lease.navTarget == null
                || lease.navTarget.distanceToSqr(vehiclePos) > 1.0D;
        if (repath && now - lease.lastPathTick >= 10L) {
            navigation.moveTo(vehiclePos.x, vehiclePos.y, vehiclePos.z, MOVE_SPEED);
            lease.lastPathTick = now;
            lease.navTarget = vehiclePos;
        }
        lease.stuckSince = 0L;
        return BoatAccess.isBoat(vehicle) ? "to_boat" : "to_vehicle";
    }

    static boolean safeCrewExit(EntityMaid maid, Entity vehicle) {
        if (!(maid.level() instanceof ServerLevel level) || !vehicle.onGround()
                || vehicle.getDeltaMovement().horizontalDistanceSqr() > 0.01) return false;
        BlockPos exit = findStandable(level, maid, vehicle.blockPosition(), 5, vehicle);
        if (exit == null) return false;
        BoatAccess.preventReboarding(maid, vehicle);
        maid.stopRiding();
        if (maid.isPassenger()) return false;
        maid.teleportTo(exit.getX() + 0.5, exit.getY(), exit.getZ() + 0.5);
        halt(maid);
        return true;
    }

    private static boolean disembark(EntityMaid maid, ServerPlayer owner, Entity vehicle) {
        if (GunnerDuty.onStation(maid)) return safeCrewExit(maid, vehicle);
        if (BoatAccess.airborne(vehicle)) return false;
        BlockPos shore = BoatAccess.isBoat(vehicle) ? findShore(maid, owner) : null;
        maid.stopRiding();
        if (maid.isPassenger()) return false;
        if (shore != null) maid.teleportTo(shore.getX() + 0.5D, shore.getY(), shore.getZ() + 0.5D);
        halt(maid);
        return true;
    }

    private static BlockPos findShore(EntityMaid maid, ServerPlayer owner) {
        if (!(maid.level() instanceof ServerLevel level)) {
            return null;
        }
        if (owner != null && !owner.isRemoved() && owner.level() == level) {
            BlockPos nearOwner = findStandable(level, maid, owner.blockPosition(), SHORE_RADIUS);
            if (nearOwner != null) {
                return nearOwner;
            }
        }
        return findStandable(level, maid, maid.blockPosition(), SHORE_RADIUS);
    }

    private static BlockPos findStandable(ServerLevel level, EntityMaid maid, BlockPos center, int radius) {
        return findStandable(level, maid, center, radius, null);
    }

    private static BlockPos findStandable(ServerLevel level, EntityMaid maid, BlockPos center, int radius, Entity hull) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) {
                    continue;
                }
                for (int dy = -2; dy <= 2; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (hull != null && hull.getBoundingBox().inflate(maid.getBbWidth() / 2.0)
                            .contains(Vec3.atCenterOf(pos))) continue;
                    if (!isStandable(level, maid, pos)) {
                        continue;
                    }
                    double distance = maid.distanceToSqr(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private static boolean isStandable(ServerLevel level, EntityMaid maid, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)) {
            return false;
        }
        if (!level.getWorldBorder().isWithinBounds(pos)) {
            return false;
        }
        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());
        BlockState ground = level.getBlockState(pos.below());
        if (!feet.isAir() || !head.isAir()) {
            return false;
        }
        if (!feet.getFluidState().isEmpty() || !head.getFluidState().isEmpty()
                || !ground.getFluidState().isEmpty()) {
            return false;
        }
        if (!ground.isFaceSturdy(level, pos.below(), Direction.UP)) {
            return false;
        }
        if (ground.is(Blocks.MAGMA_BLOCK) || ground.is(Blocks.CACTUS)) {
            return false;
        }
        double half = Math.max(0.25D, maid.getBbWidth() * 0.5D);
        double height = Math.max(0.5D, maid.getBbHeight());
        AABB box = new AABB(
                pos.getX() + 0.5D - half, pos.getY(), pos.getZ() + 0.5D - half,
                pos.getX() + 0.5D + half, pos.getY() + height, pos.getZ() + 0.5D + half);
        if (!level.noCollision(maid, box)) {
            return false;
        }
        return hasClearLine(level, maid, pos);
    }

    private static boolean hasClearLine(ServerLevel level, EntityMaid maid, BlockPos pos) {
        Vec3 from = maid.getEyePosition();
        Vec3 to = new Vec3(pos.getX() + 0.5D,
                pos.getY() + Math.min(1.0D, maid.getBbHeight() * 0.5D),
                pos.getZ() + 0.5D);
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, maid));
        return hit.getType() == HitResult.Type.MISS;
    }

    private static String teleport(EntityMaid maid, ServerPlayer owner, Lease lease, long now) {
        if (lease.stuckSince == 0L) {
            lease.stuckSince = now;
        }
        if (now - lease.stuckSince < STUCK_TICKS || now - lease.lastTeleport < TELEPORT_COOLDOWN_TICKS) {
            return "stuck";
        }
        lease.lastTeleport = now;
        if (!maid.teleportToOwner(owner)) {
            return "stuck";
        }
        halt(maid);
        lease.stuckSince = 0L;
        lease.navTarget = null;
        return "teleported";
    }

    private static void driveGoal(EntityMaid maid, Vec3 goal, Lease lease, long now) {
        PathNavigation navigation = maid.getNavigation();
        maid.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(goal, (float) MOVE_SPEED, 1));
        BlockPos actual = navigation.getTargetPos();
        boolean repath = navigation.isDone() || actual == null || !actual.equals(BlockPos.containing(goal))
                || lease.navTarget == null || lease.navTarget.distanceToSqr(goal) > 1.0D;
        if (repath && now - lease.lastPathTick >= 5L) {
            navigation.moveTo(goal.x, goal.y, goal.z, MOVE_SPEED);
            lease.lastPathTick = now;
            lease.navTarget = goal;
        }
    }

    private static boolean hasCombat(EntityMaid maid) {
        return maid.getTarget() != null || maid.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
    }

    static void cancelPath(EntityMaid maid) {
        Lease lease = LEASES.get(maid.getUUID());
        if (lease != null) {
            lease.navTarget = null;
            lease.stuckSince = 0L;
            lease.arrived = false;
        }
        if (!hasCombat(maid)) {
            halt(maid);
        }
    }

    private static void halt(EntityMaid maid) {
        maid.getNavigation().stop();
        maid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    private static void stay(EntityMaid maid, Vec3 anchor) {
        maid.getNavigation().stop();
        maid.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(anchor, 0.0F, 2));
    }

    private static void setQuiet(EntityMaid maid, Lease lease, boolean enabled) {
        if (enabled) {
            lease.quiet = true;
            QuietFollow.update(maid, true);
            return;
        }
        lease.quiet = false;
        QuietFollow.update(maid, false);
        restoreSpeed(maid, lease);
    }

    private static void restoreSpeed(EntityMaid maid, Lease lease) {
        if (!lease.sneakSpeedApplied) {
            return;
        }
        lease.sneakSpeedApplied = false;
        maid.getNavigation().setSpeedModifier(FOLLOW_SPEED);
    }

    private static String result(Lease lease, String status) {
        lease.status = status;
        return status;
    }

    private static final class Lease {
        private long expiresAt;
        private long lastPathTick;
        private long lastTeleport;
        private long stuckSince;
        private boolean arrived;
        private boolean quiet;
        private boolean sneakSpeedApplied;
        private String status = "idle";
        private UUID ownerId;
        private UUID autoVehicle;
        private Vec3 navTarget;

        private Lease(long now) {
            this.lastTeleport = now - TELEPORT_COOLDOWN_TICKS;
        }
    }
}
