package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.core.ActionStat;
import com.merrysnow.tacticalteam.core.RadioCue;
import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class ReconDrone extends Entity {
    private static final Map<ServerPlayer, ReconDrone> FLIGHTS = new HashMap<>();
    private static final EntityDataAccessor<Integer> PILOT = SynchedEntityData.defineId(ReconDrone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SECONDS = SynchedEntityData.defineId(ReconDrone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> KIT = SynchedEntityData.defineId(ReconDrone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ALERT = SynchedEntityData.defineId(ReconDrone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WAIT = SynchedEntityData.defineId(ReconDrone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<CompoundTag> CONTACTS = SynchedEntityData.defineId(ReconDrone.class, EntityDataSerializers.COMPOUND_TAG);
    private final DroneSystems systems = new DroneSystems();
    private final ArrayDeque<Vec3> trail = new ArrayDeque<>();
    private int zoom;
    private ItemStack controller;

    public DroneKit kit() { return new DroneKit(entityData.get(KIT)); }
    public int alert() { return entityData.get(ALERT); }
    public int waitTicks() { return entityData.get(WAIT); }
    public int[] contacts() { return entityData.get(CONTACTS).getIntArray("ids"); }
    void contacts(int[] ids) {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("ids", ids);
        entityData.set(CONTACTS, tag);
    }
    void telemetry(int alert, int wait) {
        entityData.set(ALERT, alert);
        entityData.set(WAIT, wait);
    }
    void spent() {
        pilot.getCooldowns().addCooldown(TacticalTeamNeoForge121.DRONE_KIT.get(), kit().cooldown(400));
        pilot.displayClientMessage(Component.translatable("drone.tacticalteam.spent"), true);
        discard();
    }
    private ServerPlayer pilot;
    private int keys, lastInput, returnTicks;
    private float health = 6;
    private Vec3 target;
    private int steps;

    public ReconDrone(EntityType<? extends ReconDrone> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder data) {
        data.define(PILOT, -1);
        data.define(SECONDS, DroneFlight.BATTERY / 20);
        data.define(KIT, 0);
        data.define(ALERT, 0);
        data.define(WAIT, 0);
        data.define(CONTACTS, new CompoundTag());
    }

    // Flights live only for the current session. The kit stays in the player's inventory.
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean canUsePortal(boolean passenger) { return false; }
    @Override public boolean isPickable() { return true; }
    @Override public boolean isAttackable() { return true; }
    public int seconds() { return entityData.get(SECONDS); }
    public boolean controlledBy(Player player) {
        return !isRemoved() && seconds() > 0 && entityData.get(PILOT) == player.getId()
                && player.level() == level() && player.getMainHandItem().is(TacticalTeamNeoForge121.DRONE_KIT.get());
    }

    public static final class Kit extends Item {
        public Kit() { super(new Properties().stacksTo(1)); }

        @Override public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
            ItemStack kit = user.getItemInHand(hand);
            if (hand != InteractionHand.MAIN_HAND || (user.isSecondaryUseActive()
                    && user.getOffhandItem().is(TacticalTeamNeoForge121.TABLET.get()))) {
                return InteractionResultHolder.pass(kit);
            }
            if (user instanceof ServerPlayer player && !launch(player)) return InteractionResultHolder.fail(kit);
            return InteractionResultHolder.sidedSuccess(kit, level.isClientSide);
        }
    }

    private static boolean available(ServerPlayer player) {
        return player.isAlive() && !player.isRemoved() && !player.isSpectator() && !player.isPassenger()
                && !player.isSleeping() && !Downed.isDown(player.serverLevel().getServer(), player.getUUID());
    }

    private static boolean launch(ServerPlayer player) {
        if (!available(player) || FLIGHTS.containsKey(player) || player.getCooldowns().isOnCooldown(TacticalTeamNeoForge121.DRONE_KIT.get())) return false;
        ServerLevel level = player.serverLevel();
        ReconDrone drone = new ReconDrone(TacticalTeamNeoForge121.DRONE.get(), level);
        Vec3 start = player.getEyePosition().add(0, -drone.getEyeHeight(), 0);
        Vec3 offset = Vec3.directionFromRotation(0, player.getYRot()).scale(1.25);
        drone.setPos(start);
        AABB path = drone.getBoundingBox().expandTowards(offset);
        if (!drone.inBounds(path) || !level.noCollision(drone, path)) {
            player.displayClientMessage(Component.translatable("drone.tacticalteam.blocked"), true);
            return false;
        }
        drone.moveTo(start.add(offset), player.getYRot(), 0);
        if (DroneSystems.jammed(level, player.blockPosition())) {
            player.displayClientMessage(Component.translatable("drone.tacticalteam.jammed"), true);
            return false;
        }
        drone.pilot = player;
        drone.controller = player.getMainHandItem();
        drone.entityData.set(KIT, DroneKit.read(drone.controller).bits());
        drone.entityData.set(SECONDS, drone.kit().duration() / 20);
        drone.entityData.set(PILOT, player.getId());
        if (!level.addFreshEntity(drone)) return false;
        FLIGHTS.put(player, drone);
        Comms.report(player, RadioCue.LAUNCH);
        ActionStats.count(player, ActionStat.LAUNCH);
        FieldTraining.award(player, "flight");
        Survey.apply(player, "survey_stop");
        drone.playSound(SoundEvents.TRIDENT_RETURN, 0.5F, 1.7F);
        return true;
    }

    static ReconDrone camera(ServerPlayer player) {
        ReconDrone drone = FLIGHTS.get(player);
        return drone != null && drone.controlledBy(player) && available(player)
                && drone.controller == player.getMainHandItem()
                && drone.distanceToSqr(player) <= drone.kit().range() * drone.kit().range() ? drone : null;
    }

    public static void control(ServerPlayer player, int id, int input) {
        if (id == DroneKit.CONFIGURE) {
            if (!FLIGHTS.containsKey(player) && player.getMainHandItem().is(TacticalTeamNeoForge121.DRONE_KIT.get()) && available(player)) {
                DroneKit.read(player.getMainHandItem()).configure(player, input);
            }
            return;
        }
        ReconDrone drone = camera(player);
        if (drone == null || drone.getId() != id) return;
        if (input == DroneFlight.RECALL) {
            drone.recall();
        } else if (input == DroneKit.FIRE) {
            drone.systems.activate(drone, player);
        } else if (input >= DroneKit.ZOOM && input <= DroneKit.ZOOM + drone.kit().zoomSteps()) {
            drone.zoom = input - DroneKit.ZOOM;
        } else if (input >= 0 && input < DroneFlight.RECALL) {
            drone.keys = input;
            drone.lastInput = drone.tickCount;
        }
    }

    @SubscribeEvent
    public static void checkLink(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ReconDrone drone = FLIGHTS.get(player);
        if (drone == null) return;
        if (player.level() != drone.level() || !available(player) || player.distanceToSqr(drone) > 96 * 96
                || !player.serverLevel().isPositionEntityTicking(drone.blockPosition())) {
            drone.finish(false);
        } else if (camera(player) == null) {
            drone.recall();
        }
    }

    @SubscribeEvent
    public static void leave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ReconDrone drone = FLIGHTS.remove(player);
            if (drone != null) drone.discard();
        } else if (event.getEntity() instanceof ReconDrone drone && drone.pilot != null) {
            FLIGHTS.remove(drone.pilot, drone);
        }
    }

    void recall() {
        if (seconds() == 0) return;
        entityData.set(SECONDS, 0);
        Comms.report(pilot, RadioCue.RETURNING);
        pilot.displayClientMessage(Component.translatable("drone.tacticalteam.return"), true);
    }

    private void finish(boolean recovered) {
        if (isRemoved()) return;
        if (pilot != null) {
            Comms.report(pilot, recovered ? RadioCue.HOME : RadioCue.OFFLINE);
            ActionStats.count(pilot, recovered ? ActionStat.RECOVERED : ActionStat.LOST);
            pilot.getCooldowns().addCooldown(TacticalTeamNeoForge121.DRONE_KIT.get(), kit().cooldown(recovered ? 40 + tickCount / 6 : 600));
            pilot.displayClientMessage(Component.translatable(recovered ? "drone.tacticalteam.home" : "drone.tacticalteam.lost"), true);
        }
        if (!recovered && level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SMOKE, getX(), getEyeY(), getZ(), 10, 0.15, 0.1, 0.15, 0.03);
            playSound(SoundEvents.ITEM_BREAK, 0.7F, 1);
        }
        discard();
    }

    @Override public boolean hurt(DamageSource source, float damage) {
        if (isInvulnerableTo(source) || isRemoved() || damage <= 0) return false;
        if (!level().isClientSide && (health -= damage) <= 0) finish(false);
        return true;
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (steps > 0) setPos(position().lerp(target, 1.0 / steps--));
            return;
        }
        if (isRemoved()) return;
        if (pilot == null || pilot.level() != level() || isInWaterOrBubble()) {
            finish(false);
            return;
        }
        DroneKit kit = kit();
        if (seconds() > 0 && tickCount == kit.duration() - 200) Comms.report(pilot, RadioCue.BATTERY);
        if (seconds() > 0 && (tickCount >= kit.duration() || tickCount - lastInput > 60 || camera(pilot) == null)) recall();
        if (seconds() > 0) {
            ActionStats.count(pilot, ActionStat.FLIGHT_TIME);
            systems.tick(this, pilot, zoom);
        }
        if (isRemoved()) return;
        if (seconds() == 0) {
            returnHome();
            return;
        }
        entityData.set(SECONDS, (kit.duration() - tickCount + 19) / 20);
        setYRot(pilot.getYRot());
        if (tickCount - lastInput > 8) return;
        Vec3 before = position();
        fly(DroneFlight.motion(keys, getYRot()).scale(kit.speed() / DroneFlight.SPEED));
        if (!position().equals(before)) {
            trail.push(before);
            ActionStats.add(pilot, ActionStat.FLIGHT_DISTANCE, Math.round(position().distanceTo(before) * ActionStat.Unit.DISTANCE.scale));
        }
    }

    private void returnHome() {
        if (++returnTicks > kit().duration() / 3 + 150) {
            finish(false);
            return;
        }
        // Reversing each short step also retraces turns around walls, without pathfinding or chunk tickets.
        for (int i = 0; i < 3; i++) {
            Vec3 home = pilot.getEyePosition().add(0, -getEyeHeight(), 0);
            if (position().distanceToSqr(home) < 2.25) {
                finish(true);
                return;
            }
            Vec3 next = trail.isEmpty() ? home : trail.peek();
            Vec3 delta = next.subtract(position());
            double speed = kit().speed();
            fly(delta.length() > speed ? delta.normalize().scale(speed) : delta);
            if (position().distanceToSqr(next) < 0.0001) trail.poll();
        }
    }

    private boolean inBounds(AABB box) {
        return box.minY >= level().getMinBuildHeight() && box.maxY <= level().getMaxBuildHeight()
                && level().getWorldBorder().isWithinBounds(box) && level().hasChunksAt(
                net.minecraft.core.BlockPos.containing(box.minX, box.minY, box.minZ),
                net.minecraft.core.BlockPos.containing(box.maxX, box.maxY, box.maxZ));
    }

    private void fly(Vec3 delta) {
        if (delta.lengthSqr() > 0 && inBounds(getBoundingBox().expandTowards(delta))) move(MoverType.SELF, delta);
    }

    @Override public void lerpTo(double x, double y, double z, float yaw, float pitch, int increments) {
        target = new Vec3(x, y, z);
        steps = 2;
        setYRot(yaw);
    }
}
