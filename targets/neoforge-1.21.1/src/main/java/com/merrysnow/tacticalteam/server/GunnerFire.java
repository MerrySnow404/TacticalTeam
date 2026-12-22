package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class GunnerFire {
    private GunnerFire() {}

    static boolean step(EntityMaid maid, LimitlessVehicle.Station station, LimitlessVehicle.Gun gun) {
        if (!gun.tacticalteam$ready() || !(maid.level() instanceof ServerLevel level)
                || !(maid.getTask() instanceof com.github.tartaricacid.touhoulittlemaid.api.task.IAttackTask)) return false;
        LivingEntity target = maid.getTarget();
        if (target == null) target = maid.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
        if (!(target instanceof Enemy) || target instanceof EntityMaid || !target.isAlive() || target.level() != level
                || target.isAlliedTo(maid) || !maid.canAttack(target) || target.isPassengerOfSameVehicle(maid)
                || maid.distanceToSqr(target) > 64 * 64) return false;
        Vec3 center = target.getBoundingBox().getCenter();
        if (!loaded(level, new AABB(maid.getEyePosition(), center).inflate(1)) || !maid.hasLineOfSight(target)) return false;
        station.tacticalteam$aim(center);
        var rays = station.tacticalteam$rays();
        if (rays.size() != 1 || !(rays.getFirst() instanceof LimitlessVehicle.Ray ray)) return false;
        Vec3 from = ray.tacticalteam$from(), direction = ray.tacticalteam$direction();
        if (from == null || direction == null || !(from.distanceToSqr(center) < 70 * 70)) return false;
        Vec3 end = from.add(direction.scale(from.distanceTo(center) + 1));
        if (target.getBoundingBox().clip(from, end).isEmpty() || !clear(level, maid, from, end, target)) return false;
        int before = gun.tacticalteam$ammo();
        station.tacticalteam$shoot(rays, maid);
        return gun.tacticalteam$ammo() < before;
    }

    private static boolean loaded(ServerLevel level, AABB area) {
        for (int x = (int)Math.floor(area.minX) >> 4; x <= ((int)Math.floor(area.maxX) >> 4); x++) {
            for (int z = (int)Math.floor(area.minZ) >> 4; z <= ((int)Math.floor(area.maxZ) >> 4); z++) {
                if (level.getChunkSource().getChunkNow(x, z) == null) return false;
            }
        }
        return true;
    }

    private static boolean clear(ServerLevel level, EntityMaid maid, Vec3 from, Vec3 to, LivingEntity target) {
        AABB area = new AABB(from, to).inflate(1);
        if (!loaded(level, area)) return false;
        if (level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, maid))
                .getType() != HitResult.Type.MISS) return false;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (entity == maid || entity == target || entity.isSpectator() || !entity.isAlive()) continue;
            AABB bounds = entity.getBoundingBox().inflate(0.35);
            if (bounds.contains(from) || bounds.clip(from, to).isPresent()) return false;
        }
        return true;
    }
}
