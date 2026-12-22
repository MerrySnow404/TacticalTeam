package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.server.ReconDrone;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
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
    private DroneSensor() {}

    @SubscribeEvent public static void reload(RegisterShadersEvent event) { release(); }
    static boolean active() { return chain != null; }
    static void release() {
        if (chain != null) chain.close();
        chain = null;
        failed = false;
    }

    @SubscribeEvent
    public static void apply(RenderLevelStageEvent event) {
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
