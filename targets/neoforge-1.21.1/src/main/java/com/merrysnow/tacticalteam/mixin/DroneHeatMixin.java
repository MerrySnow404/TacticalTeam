package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.client.DroneView;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class DroneHeatMixin {
    @Inject(method = "getRenderType", at = @At("RETURN"), cancellable = true)
    private void tacticalteam$heat(LivingEntity entity, boolean visible, boolean translucent, boolean glowing,
                                   CallbackInfoReturnable<RenderType> result) {
        if (visible && result.getReturnValue() != null && DroneView.thermal() && !entity.isInvisible() && entity.isAlive()) {
            result.setReturnValue(RenderType.entityTranslucentEmissive(
                    ResourceLocation.fromNamespaceAndPath("tacticalteam", "textures/entity/drone_heat.png")));
        }
    }
}
