package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.server.LimitlessVehicle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.ywzj.vehicle.vehicle.weapon.VehicleCannon", remap = false)
public abstract class LimitlessGunMixin implements LimitlessVehicle.Gun {
    @Unique private Object tacticalteam$unit;
    @Unique private LimitlessVehicle.GunData tacticalteam$data;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void tacticalteam$capture(@Coerce Object vehicle, @Coerce Object unit, int index,
            @Coerce Object data, String saveId, CallbackInfo ci) {
        if (index == 0 && data instanceof LimitlessVehicle.GunData view) {
            tacticalteam$unit = unit;
            tacticalteam$data = view;
        }
    }
    @Override public String tacticalteam$id(LimitlessVehicle.Station station) {
        return getClass() == LimitlessGunMixin.class && tacticalteam$unit == station && tacticalteam$data != null
                ? tacticalteam$data.tacticalteam$weaponId() : "";
    }
}
