package com.merrysnow.tacticalteam.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.client.ClientState;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class DownedPoseMixin {
    @Inject(method = "setupRotations", at = @At("HEAD"), cancellable = true)
    private void tacticalteam$downedPose(LivingEntity entity, PoseStack pose, float age, float bodyYaw,
                                        float partialTick, float scale, CallbackInfo callback) {
        if (!(entity instanceof Player || entity instanceof EntityMaid) || !entity.isAlive()
                || entity.isSpectator() || entity.isPassenger() || entity.hasPose(Pose.SLEEPING)
                || RenderSystem.getVertexSorting() == VertexSorting.ORTHOGRAPHIC_Z
                || !ClientState.isDown(entity.getStringUUID(), entity.level().getGameTime())) return;

        // Center vanilla's sleeping rotation on the casualty, not a bed or the model's feet.
        pose.mulPose(Axis.YP.rotationDegrees(bodyYaw));
        pose.translate(entity.getBbHeight() * 0.5F / scale, 0.275F, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
        pose.mulPose(Axis.YP.rotationDegrees(270.0F));
        callback.cancel();
    }
}
