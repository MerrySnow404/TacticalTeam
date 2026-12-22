package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.server.LimitlessVehicle;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "org.ywzj.vehicle.vehicle.pojo.AimContext", remap = false)
public abstract class LimitlessRayMixin implements LimitlessVehicle.Ray {
    @Shadow public Vec3 from;
    @Shadow public Vec2 direction;
    @Override public Vec3 tacticalteam$from() { return from; }
    @Override public Vec3 tacticalteam$direction() { return direction == null ? null : Vec3.directionFromRotation(direction); }
}
