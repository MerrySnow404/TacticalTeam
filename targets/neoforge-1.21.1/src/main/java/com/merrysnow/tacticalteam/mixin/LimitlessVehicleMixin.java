package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.server.BoatAccess;
import com.merrysnow.tacticalteam.server.LimitlessVehicle;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.ywzj.vehicle.entity.vehicle.AbstractVehicle", remap = false)
public abstract class LimitlessVehicleMixin implements LimitlessVehicle {
    @Shadow public List<?> seats;
    @Shadow public boolean uav;
    @Shadow public boolean remote;
    @Shadow protected boolean dataInitialized;
    @Shadow public abstract boolean isDestroyed();
    @Shadow public abstract net.minecraft.resources.ResourceLocation getVehicleId();
    @Shadow public abstract boolean changeSeat(LivingEntity passenger, int index);

    @Override public String tacticalteam$model() { return String.valueOf(getVehicleId()); }
    @Override public boolean tacticalteam$move(LivingEntity passenger, int index) {
        return index > 0 && index < seats.size() && passenger.getVehicle() == (Object) this && changeSeat(passenger, index);
    }

    @org.spongepowered.asm.mixin.injection.Inject(method = "changeSeat", at = @At("HEAD"))
    private void tacticalteam$handoff(LivingEntity rider, int index,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci) {
        if (rider instanceof net.minecraft.server.level.ServerPlayer player) {
            if (player.getControlledVehicle() == (Object) this && index > 0 && index < seats.size()
                    && seats.get(index) instanceof LimitlessVehicle.Seat seat && seat.tacticalteam$occupant() == -1) {
                com.merrysnow.tacticalteam.server.GunnerDuty.invalidate(player);
            }
            com.merrysnow.tacticalteam.server.GunnerDuty.requestSeat(player, (Entity) (Object) this, index);
        }
    }

    @Override public List<?> tacticalteam$seats() { return seats; }
    @Override public boolean tacticalteam$usable() {
        return dataInitialized && !uav && !remote && !isDestroyed() && seats != null && !seats.isEmpty();
    }

    // The first findFirst resolves a player's door; the second assigns an empty seat.
    @Redirect(method = "onEnterVehicle", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;findFirst()Ljava/util/Optional;", ordinal = 1))
    private Optional<?> tacticalteam$selectPassenger(Stream<?> free, LivingEntity rider) {
        if (BoatAccess.permitted(rider, (Entity) (Object) this)) {
            Object station = com.merrysnow.tacticalteam.server.GunnerDuty.boardingSeat(rider, (Entity) (Object) this);
            return free.filter(seat -> station != null ? seat == station : LimitlessVehicle.freePassenger(seat)).findFirst();
        }
        return free.findFirst();
    }
}
