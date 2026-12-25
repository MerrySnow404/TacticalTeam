package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.core.ActionStat;
import com.merrysnow.tacticalteam.core.RadioCue;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class DroneSystems {
    private static final Map<ServerLevel, Map<BlockPos, Long>> OFFLINE = new WeakHashMap<>();
    private final Map<UUID, Integer> observed = new HashMap<>();
    private int jamTicks;
    private int exposure;
    private int nextUse;

    static boolean jammed(ServerLevel level, BlockPos pos) {
        return transmitters(level, pos, 16).findAny().isPresent();
    }

    private static java.util.stream.Stream<BlockPos> transmitters(ServerLevel level, BlockPos pos, int range) {
        var disabled = OFFLINE.computeIfAbsent(level, key -> new HashMap<>());
        disabled.values().removeIf(until -> until <= level.getGameTime());
        return level.getPoiManager().getInRange(type -> type.is(PoiTypes.LIGHTNING_ROD), pos, range, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos).filter(at -> !disabled.containsKey(at) && level.hasChunkAt(at)
                        && level.getBlockState(at.below()).is(Blocks.REDSTONE_BLOCK));
    }

    private static boolean visible(ReconDrone drone, LivingEntity target) {
        return !target.isInvisible() && target.isAlive() && !target.isSpectator()
                && Markers.visible((ServerLevel) drone.level(), drone.getEyePosition(), target.getBoundingBox().getCenter());
    }

    void tick(ReconDrone drone, ServerPlayer pilot, int zoom) {
        int now = drone.tickCount;
        if (now % 5 != 0) return;
        ServerLevel level = pilot.serverLevel();
        DroneKit kit = drone.kit();
        if (jammed(level, drone.blockPosition()) || jammed(level, pilot.blockPosition())) {
            if (jamTicks == 0) Comms.report(pilot, RadioCue.JAMMED);
            jamTicks += 5;
            drone.telemetry(-jamTicks, 0);
            if (jamTicks >= 60) drone.recall();
            return;
        }
        jamTicks = 0;
        observed.values().removeIf(until -> until <= now);
        Vec3 look = pilot.getViewVector(1);
        int radius = kit.scanRange();
        double cone = Math.cos(Math.toRadians(20.0 / (1 << zoom)));
        boolean heard = false;
        var nearby = level.getEntitiesOfClass(Mob.class, drone.getBoundingBox().inflate(radius), mob -> mob instanceof Enemy
                && mob.distanceToSqr(drone) <= radius * radius && !mob.isInvisible() && mob.isAlive());
        nearby.sort(Comparator.comparingDouble(drone::distanceToSqr));
        var newContacts = new java.util.ArrayList<Mob>();
        int rays = 0;
        for (Mob mob : nearby) {
            boolean close = mob.distanceToSqr(drone) < kit.noise() * kit.noise();
            boolean centered = mob.getBoundingBox().getCenter().subtract(drone.getEyePosition()).normalize().dot(look) >= cone;
            if (!close && !centered) continue;
            if (++rays > 16) break;
            if (!visible(drone, mob)) continue;
            if (close) {
                heard = true;
                mob.getLookControl().setLookAt(drone, 45, 45);
            }
            if (centered && !observed.containsKey(mob.getUUID()) && observed.size() < 16) {
                observed.put(mob.getUUID(), now + 1200);
                ActionStats.count(pilot, ActionStat.CONTACT);
                Markers.discover(pilot, mob);
                newContacts.add(mob);
            }
        }
        if (!newContacts.isEmpty()) {
            var team = TeamData.get(level.getServer()).roster().team(pilot.getUUID());
            if (team != null) CombatWatch.contacts(Comms.channel(level.getServer(), team), pilot, drone,
                    newContacts, java.util.Set.of(), level.getGameTime(), RadioCue.RECON);
        }
        if (exposure < 100 && heard && exposure >= 88) Comms.report(pilot, RadioCue.EXPOSED);
        exposure = Math.clamp(exposure + (heard ? 12 : -8), 0, 100);
        if (exposure == 100 && now % 20 == 0) {
            drone.hurt(level.damageSources().generic(), 2);
            drone.playSound(SoundEvents.ARROW_HIT, 0.7F, 1.3F);
        }
        var ids = observed.keySet().stream().map(level::getEntity).filter(java.util.Objects::nonNull)
                .filter(entity -> entity.isAlive() && !entity.isInvisible()).mapToInt(net.minecraft.world.entity.Entity::getId).toArray();
        drone.contacts(ids);
        drone.telemetry(exposure, Math.max(0, nextUse - now));
    }

    boolean jammed() { return jamTicks > 0; }

    void activate(ReconDrone drone, ServerPlayer pilot) {
        if (nextUse > drone.tickCount) return;
        var module = drone.kit().module();
        if (module == DroneKit.Module.RECON || jammed() && module != DroneKit.Module.EMP) return;
        if (module == DroneKit.Module.MEDIC) drone.telemetry(drone.alert(), 20);
        ServerLevel level = pilot.serverLevel();
        Vec3 pos = drone.position();
        nextUse = drone.tickCount + 20;
        switch (module) {
            case LURE -> {
                drone.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.8F, 1.5F);
                for (Mob mob : level.getEntitiesOfClass(Mob.class, drone.getBoundingBox().inflate(16),
                        m -> m instanceof Enemy && m.getTarget() == null && m.distanceToSqr(drone) <= 256)) {
                    mob.getLookControl().setLookAt(drone, 60, 60);
                    mob.getNavigation().moveTo(pos.x, mob.getY(), pos.z, 1.05);
                }
                nextUse = drone.tickCount + 100;
                return;
            }
            case MEDIC -> {
                var team = TeamData.get(level.getServer()).roster().team(pilot.getUUID());
                if (team == null) return;
                var target = level.getEntitiesOfClass(LivingEntity.class, drone.getBoundingBox().inflate(5),
                        e -> (team.players().contains(e.getUUID()) || e instanceof EntityMaid maid && team.maids().stream()
                                .anyMatch(m -> m.id().equals(maid.getUUID()) && m.owner().equals(maid.getOwnerUUID())))
                                && e.distanceToSqr(drone) <= 25 && Downed.isDown(level.getServer(), e.getUUID()) && visible(drone, e))
                        .stream().min(Comparator.comparingDouble(drone::distanceToSqr));
                if (target.isEmpty() || !Downed.revive(target.get())) return;
                Comms.report(level.getServer(), pilot.getUUID(), RadioCue.SAVED, target.get().getUUID());
                level.sendParticles(ParticleTypes.HEART, pos.x, pos.y, pos.z, 7, 0.4, 0.3, 0.4, 0);
            }
            case EMP -> {
                var rods = transmitters(level, drone.blockPosition(), 20).toList();
                for (var at : rods) OFFLINE.get(level).put(at, level.getGameTime() + 600);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 65, 2, 2, 2, 0.25);
                drone.playSound(SoundEvents.BEACON_DEACTIVATE, 1.5F, 1);
            }
            case BLAST, FLASH -> {
                boolean blast = module == DroneKit.Module.BLAST;
                level.sendParticles(blast ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.FLASH, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
                drone.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1, blast ? 1 : 1.8F);
                int radius = blast ? 5 : 8;
                for (Mob mob : level.getEntitiesOfClass(Mob.class, drone.getBoundingBox().inflate(radius),
                        m -> m instanceof Enemy && m.distanceToSqr(drone) <= radius * radius && visible(drone, m))) {
                    if (blast) mob.hurt(level.damageSources().explosion(drone, pilot), 24 - 4 * mob.distanceTo(drone));
                    else {
                        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 6));
                        mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 6));
                        mob.setTarget(null);
                    }
                }
            }
            default -> { return; }
        }
        if (module == DroneKit.Module.MEDIC) ActionStats.count(pilot, ActionStat.MEDIC);
        drone.spent();
    }
}
