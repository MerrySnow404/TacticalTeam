package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.server.LimitlessVehicle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "org.ywzj.vehicle.vehicle.part.PartUnit", remap = false)
public abstract class LimitlessPartMixin implements LimitlessVehicle.Part {
    @Shadow public abstract boolean isSeat();
    @Shadow public abstract String getId();
    @Shadow public abstract net.minecraft.world.entity.LivingEntity getOwner();

    @Override public String tacticalteam$partId() { return getId(); }
    @Override public boolean tacticalteam$valid() { return isSeat() && !isDetached() && !isDestroyed(); }
    @Override public net.minecraft.world.entity.LivingEntity tacticalteam$operator() { return getOwner(); }
    @Shadow public abstract boolean isDetached();
    @Shadow public abstract boolean isDestroyed();

    @Override public boolean tacticalteam$ordinary() {
        // Generic seats use PartUnit itself. Never opt in weapon or unknown operator subclasses.
        return getClass() == LimitlessPartMixin.class && isSeat() && !isDetached() && !isDestroyed();
    }
}
