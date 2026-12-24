package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID, value = Dist.CLIENT)
public final class TabletInHand {
    private record Raise(LocalPlayer player, InteractionHand hand, int slot, long start) {}
    private static Raise raise;
    private static TabletDashboard dashboard;

    private TabletInHand() {}

    static boolean raising() { return raise != null; }

    static void use(Minecraft mc, InteractionHand hand) {
        if (raising() || DroneView.camera() != null) return;
        if (!mc.options.getCameraType().isFirstPerson() || mc.options.hideGui || mc.getCameraEntity() != mc.player) {
            mc.setScreen(TeamBookScreen.fieldMap());
            return;
        }
        raise = new Raise(mc.player, hand, mc.player.getInventory().selected, Util.getMillis());
    }

    // Spectator mode skips RightClickItem. Keep the read-only view tied to a held tablet.
    @SubscribeEvent public static void spectatorUse(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isSpectator() || mc.screen != null
                || !mc.player.isHolding(TacticalTeamNeoForge121.TABLET.get())) return;
        event.setSwingHand(false);
        event.setCanceled(true);
        mc.setScreen(TeamBookScreen.fieldMap());
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (dashboard != null && !dashboard.inLevel(mc.level)) clear();
        if (!raising()) return;
        var player = mc.player;
        if (player != raise.player || mc.screen != null || !player.isAlive() || player.isSpectator()
                || mc.getCameraEntity() != player || !mc.options.getCameraType().isFirstPerson() || mc.options.hideGui
                || DroneView.camera() != null || !player.getItemInHand(raise.hand).is(TacticalTeamNeoForge121.TABLET.get())
                || (raise.hand == InteractionHand.MAIN_HAND && player.getInventory().selected != raise.slot)) {
            raise = null;
        } else if (Util.getMillis() - raise.start >= TabletPose.RAISE_MS) {
            raise = null;
            mc.setScreen(TeamBookScreen.fieldMap());
        }
    }

    @SubscribeEvent public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) { clear(); }
    @SubscribeEvent public static void reload(RegisterShadersEvent event) { clear(); }

    private static void clear() {
        raise = null;
        if (dashboard != null) dashboard.close();
        dashboard = null;
    }

    private static boolean visible;
    private static float markerOpacity = 1;

    static boolean visible() { return visible; }
    static float markerOpacity() { return markerOpacity; }

    @SubscribeEvent public static void beginFrame(RenderFrameEvent.Pre event) {
        visible = false;
        markerOpacity = 1;
    }

    @SubscribeEvent public static void render(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.getCameraEntity() != player || DroneView.camera() != null) return;
        boolean main = event.getHand() == InteractionHand.MAIN_HAND;
        if (!event.getItemStack().is(TacticalTeamNeoForge121.TABLET.get())) {
            if (main && event.getItemStack().isEmpty() && player.getOffhandItem().is(TacticalTeamNeoForge121.TABLET.get()))
                event.setCanceled(true);
            return;
        }
        event.setCanceled(true);
        if (mc.screen instanceof TeamBookScreen || (raising() && event.getHand() != raise.hand)) return;
        visible = true;
        markerOpacity = TabletPose.markerOpacity(event.getInterpolatedPitch());
        boolean both = (main ? player.getOffhandItem() : player.getMainHandItem()).isEmpty();
        int side = both ? 0 : main == (player.getMainArm() == HumanoidArm.RIGHT) ? 1 : -1;
        float lift = raising() ? TabletPose.lift(Util.getMillis() - raise.start) : 0;
        var projection = RenderSystem.getProjectionMatrix();
        var pose = TabletPose.of(projection.m00(), projection.m11(), side, event.getInterpolatedPitch(),
                raising() ? 0 : event.getEquipProgress(), event.getSwingProgress(), lift);
        PoseStack stack = event.getPoseStack();
        stack.pushPose();
        try {
            stack.translate(pose.x(), pose.y(), -pose.depth());
            stack.mulPose(Axis.YP.rotationDegrees(pose.yaw()));
            stack.mulPose(Axis.XP.rotationDegrees(pose.tilt()));
            stack.mulPose(Axis.ZP.rotationDegrees(pose.roll()));
            if (!player.isInvisible() && mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer) {
                if (side >= 0) grip(event, renderer, player, 1, pose.tilt());
                if (side <= 0) grip(event, renderer, player, -1, pose.tilt());
            }
            if (dashboard == null) dashboard = new TabletDashboard(mc);
            dashboard.update(mc);
            var buffer = event.getMultiBufferSource().getBuffer(RenderType.text(TabletDashboard.ID));
            var matrix = stack.last().pose();
            float h = TabletPose.HALF_HEIGHT;
            buffer.addVertex(matrix, -.5f, -h, 0).setColor(-1).setUv(0, 1).setLight(LightTexture.FULL_BRIGHT);
            buffer.addVertex(matrix, .5f, -h, 0).setColor(-1).setUv(1, 1).setLight(LightTexture.FULL_BRIGHT);
            buffer.addVertex(matrix, .5f, h, 0).setColor(-1).setUv(1, 0).setLight(LightTexture.FULL_BRIGHT);
            buffer.addVertex(matrix, -.5f, h, 0).setColor(-1).setUv(0, 0).setLight(LightTexture.FULL_BRIGHT);
        } finally {
            stack.popPose();
        }
    }

    private static void grip(RenderHandEvent event, PlayerRenderer renderer, LocalPlayer player, int side, float tilt) {
        var stack = event.getPoseStack();
        stack.pushPose();
        stack.translate(.542f * side, -.104f, -.066f);
        stack.mulPose(Axis.XP.rotationDegrees(-Math.min(0, tilt) * .78f));
        stack.mulPose(Axis.ZP.rotationDegrees(28 * side));
        stack.mulPose(Axis.XP.rotationDegrees(-54));
        stack.scale(.72f, .72f, .72f);
        // Pivot around the hand end of the skin model, not the shoulder.
        stack.translate(side * .375f, -.75f, 0);
        if (side > 0) renderer.renderRightHand(stack, event.getMultiBufferSource(), event.getPackedLight(), player);
        else renderer.renderLeftHand(stack, event.getMultiBufferSource(), event.getPackedLight(), player);
        stack.popPose();
    }
}
