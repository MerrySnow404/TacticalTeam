package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.server.LimitlessVehicle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {"org.ywzj.vehicle.entity.vehicle.FixedWingVehicle",
        "org.ywzj.vehicle.entity.vehicle.RotaryWingVehicle"}, remap = false)
public abstract class LimitlessAircraftMixin implements LimitlessVehicle.Aircraft {}
