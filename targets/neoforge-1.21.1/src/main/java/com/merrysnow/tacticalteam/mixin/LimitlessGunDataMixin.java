package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.server.LimitlessVehicle;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "org.ywzj.vehicle.custom.weapon.data.BaseVehicleWeaponData", remap = false)
public abstract class LimitlessGunDataMixin implements LimitlessVehicle.GunData {
    @Shadow public abstract ResourceLocation getWeaponId();
    @Override public String tacticalteam$weaponId() { return String.valueOf(getWeaponId()); }
}
