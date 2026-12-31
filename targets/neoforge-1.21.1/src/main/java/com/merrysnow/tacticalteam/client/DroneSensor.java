package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.server.ReconDrone;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

@EventBusSubscriber(modid = "tacticalteam", value = Dist.CLIENT)
public final class DroneSensor {
    private static PostChain chain;
    private static int width, height;
    private static boolean failed;
    private static ByteBufferBuilder storage;
    private static BufferBuilder heat;
    private static boolean capturing;
    private DroneSensor() {}

    @SubscribeEvent public static void reload(RegisterShadersEvent event) { release(); }
    static boolean active() { return chain != null; }
    static void release() {
        if (chain != null) chain.close();
        chain = null;
        capturing = false;
        heat = null;
        if (storage != null) storage.close();
        storage = null;
        failed = false;
    }

    public static VertexConsumer capture(VertexConsumer original, LivingEntity entity) {
        if (!capturing || entity.isInvisible() || !entity.isAlive() || entity.isSpectator()) return original;
        if (heat == null) {
            if (storage == null) storage = new ByteBufferBuilder(65536);
            heat = new BufferBuilder(storage, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        }
        return VertexMultiConsumer.create(original, heat);
    }

    private static void drawHeat(RenderLevelStageEvent event) {
        var mask = chain.getTempTarget("heat");
        RenderSystem.depthMask(true);
        mask.clear(Minecraft.ON_OSX);
        if (heat == null) return;
        var mesh = heat.build();
        heat = null;
        if (mesh == null) return;
        mask.bindWrite(true);
        RenderSystem.enableDepthTest();
        var buffer = DefaultVertexFormat.POSITION.getImmediateDrawVertexBuffer();
        buffer.bind();
        try {
            buffer.upload(mesh);
            buffer.drawWithShader(event.getModelViewMatrix(), event.getProjectionMatrix(), GameRenderer.getPositionShader());
        } finally {
            VertexBuffer.unbind();
        }
    }

    @SubscribeEvent
    public static void apply(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) capturing = DroneView.thermal();
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) capturing = false;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || failed) return;
        ReconDrone drone = DroneView.camera();
        if (drone == null) return;
        Minecraft mc = Minecraft.getInstance();
        var target = mc.getMainRenderTarget();
        try {
            if (chain == null) {
                chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), target,
                        ResourceLocation.fromNamespaceAndPath("tacticalteam", "shaders/post/feed.json"));
                width = 0;
            }
            if (width != target.width || height != target.height) {
                width = target.width;
                height = target.height;
                chain.resize(width, height);
            }
            float weak = Math.max(0, drone.distanceTo(mc.player) / drone.kit().range() - 0.78F);
            chain.setUniform("Noise", drone.alert() < 0 ? 1.0F : weak * 2.0F);
            chain.setUniform("Sensor", DroneView.mode);
            RenderSystem.disableBlend();
            if (DroneView.thermal()) drawHeat(event);
            chain.process(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        } catch (Exception e) {
            release();
            failed = true;
            LogUtils.getLogger().error("Cannot render drone sensor", e);
        } finally {
            target.bindWrite(true);
            RenderSystem.enableDepthTest();
        }
    }
}
