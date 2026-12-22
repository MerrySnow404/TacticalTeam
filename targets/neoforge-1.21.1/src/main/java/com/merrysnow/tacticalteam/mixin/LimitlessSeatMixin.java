package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.server.LimitlessVehicle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.ywzj.vehicle.entity.vehicle.AbstractVehicle$Seat", remap = false)
public abstract class LimitlessSeatMixin implements LimitlessVehicle.Seat {
    @Shadow @Final public Integer seatIndex;
    @Shadow public Integer passengerId;
    @Unique private LimitlessVehicle.Part tacticalteam$part;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void tacticalteam$capturePart(Integer index, @Coerce Object part, CallbackInfo ci) {
        if (part instanceof LimitlessVehicle.Part view) tacticalteam$part = view;
    }

    @Override public LimitlessVehicle.Part tacticalteam$part() { return tacticalteam$part; }
    @Override public int tacticalteam$occupant() { return passengerId == null ? -2 : passengerId; }
    @Override public boolean tacticalteam$passengerSeat() {
        return seatIndex != null && seatIndex > 0 && tacticalteam$part != null && tacticalteam$part.tacticalteam$ordinary();
    }
}
