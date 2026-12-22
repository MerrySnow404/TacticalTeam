package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.client.DroneView;
import com.merrysnow.tacticalteam.server.ReconDrone;
import com.merrysnow.tacticalteam.net.TeamWire;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class SurveyCameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setRotation(float yaw, float pitch, float roll);
    @Shadow protected abstract void setPosition(Vec3 position);

    @Inject(
            method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
            at = @At("RETURN"))
    private void tacticalteam$surveyCamera(
            BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo callback) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel clientLevel = minecraft.level;
        Entity player = minecraft.player;
        if (clientLevel == null || player == null || entity != player) return;
        ReconDrone drone = DroneView.camera();
        if (drone != null) {
            this.detached = true;
            setRotation(player.getViewYRot(partialTick), player.getViewXRot(partialTick), 0);
            setPosition(drone.getEyePosition(partialTick));
            return;
        }
        if (detached) return;
        CompoundTag snapshot = TeamWire.state();
        long until = snapshot.getLong("surveyUntil");
        if (until <= 0L || until <= clientLevel.getGameTime()) {
            return;
        }
        String dimension = snapshot.getString("surveyDimension");
        if (!clientLevel.dimension().location().toString().equals(dimension)) {
            return;
        }
        double height = snapshot.getDouble("surveyHeight");
        if (!Double.isFinite(height) || height <= 0.0) {
            return;
        }
        Vec3 eye = player.getEyePosition(partialTick);
        BlockPos eyeBlock = BlockPos.containing(eye);
        if (!clientLevel.isLoaded(eyeBlock)) {
            return;
        }
        Vec3 target = eye.add(0.0, height, 0.0);
        if (!clientLevel.isLoaded(BlockPos.containing(target))) {
            return;
        }
        HitResult hit = clientLevel.clip(new ClipContext(eye, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double y = target.y;
        if (hit.getType() != HitResult.Type.MISS) {
            y = Math.max(eye.y, hit.getLocation().y - 0.01);
        }
        setPosition(new Vec3(eye.x, y, eye.z));
    }
}
