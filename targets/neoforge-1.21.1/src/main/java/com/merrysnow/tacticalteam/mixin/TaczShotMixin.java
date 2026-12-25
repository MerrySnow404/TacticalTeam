package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.server.CombatWatch;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.tacz.guns.api.event.common.GunFirePostEvent", remap = false)
abstract class TaczShotMixin {
    @Inject(method = "<init>(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/neoforged/fml/LogicalSide;)V",
            at = @At("RETURN"), require = 0)
    private void tacticalteam$shot(LivingEntity shooter, ItemStack gun, LogicalSide side, CallbackInfo ci) {
        if (side == LogicalSide.SERVER) CombatWatch.fired(shooter);
    }
}
