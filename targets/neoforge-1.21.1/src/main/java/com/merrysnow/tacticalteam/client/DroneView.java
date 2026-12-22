package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.net.TeamWire;
import com.merrysnow.tacticalteam.server.DroneFlight;
import com.merrysnow.tacticalteam.server.ReconDrone;
import net.minecraft.client.Minecraft;
import com.merrysnow.tacticalteam.server.DroneKit;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.Input;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.lwjgl.glfw.GLFW;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID, value = Dist.CLIENT)
public final class DroneView {
    private static ReconDrone linked;
    private static boolean released;
    private static int lastKeys;

    static final KeyMapping BENCH = new KeyMapping("key.tacticalteam.drone_bench", GLFW.GLFW_KEY_U, "key.categories.tacticalteam");
    static final KeyMapping VISION = new KeyMapping("key.tacticalteam.drone_sensor", GLFW.GLFW_KEY_N, "key.categories.tacticalteam");
    static final KeyMapping SYNC = new KeyMapping("key.tacticalteam.drone_sync", GLFW.GLFW_KEY_X, "key.categories.tacticalteam");
    static final KeyMapping DEPLOY = new KeyMapping("key.tacticalteam.drone_deploy", GLFW.GLFW_KEY_Z, "key.categories.tacticalteam");
    static int zoom, mode;
    static double fov = 70;

    private DroneView() {}

    public static boolean thermal() { return mode == 2 && camera() != null && DroneSensor.active(); }

    @SubscribeEvent public static void keys(RegisterKeyMappingsEvent event) {
        event.register(DEPLOY);
        event.register(BENCH);
        event.register(VISION);
        event.register(SYNC);
    }

    @SubscribeEvent public static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        if (event.getItemStack().is(TacticalTeamNeoForge121.DRONE_KIT.get())) {
            event.getToolTip().add(net.minecraft.network.chat.Component.translatable("drone.tacticalteam.tip",
                    DEPLOY.getTranslatedKeyMessage(), BENCH.getTranslatedKeyMessage()).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    @SubscribeEvent public static void scroll(InputEvent.MouseScrollingEvent event) {
        ReconDrone drone = camera();
        if (drone == null || Minecraft.getInstance().screen != null) return;
        event.setCanceled(true);
        zoom = Math.clamp(zoom + (int)Math.signum(event.getScrollDeltaY()), 0, drone.kit().zoomSteps());
        PacketDistributor.sendToServer(new TeamWire.Flight(drone.getId(), DroneKit.ZOOM + zoom));
    }

    @SubscribeEvent public static void lens(ViewportEvent.ComputeFov event) {
        if (camera() != null && event.usedConfiguredFov()) {
            fov = Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(event.getFOV() / 2)) / (1 << zoom)));
            event.setFOV(fov);
        }
    }

    @SubscribeEvent public static void actions(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ReconDrone drone = camera();
        while (DEPLOY.consumeClick()) {
            if (mc.screen != null || mc.player == null || mc.gameMode == null || mc.player.isSpectator()) continue;
            if (drone != null) PacketDistributor.sendToServer(new TeamWire.Flight(drone.getId(), DroneFlight.RECALL));
            else if (mc.player.getMainHandItem().is(TacticalTeamNeoForge121.DRONE_KIT.get()))
                mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
        }
        while (BENCH.consumeClick()) {
            if (mc.screen == null && drone == null && mc.player != null && !mc.player.isSpectator()
                    && mc.player.getMainHandItem().is(TacticalTeamNeoForge121.DRONE_KIT.get())) mc.setScreen(new DroneBench());
        }
        while (VISION.consumeClick()) if (drone != null && mc.screen == null) mode = (mode + 1) % (drone.kit().thermal() ? 3 : 2);
        while (SYNC.consumeClick()) if (drone != null && drone.alert() >= 0 && mc.screen == null) DroneHud.sync();
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TacticalTeamNeoForge121.DRONE.get(), DroneRenderer::new);
    }

    public static ReconDrone camera() {
        Minecraft mc = Minecraft.getInstance();
        return linked != null && mc.player != null && mc.getCameraEntity() == mc.player
                && linked.controlledBy(mc.player) ? linked : null;
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        linked = null;
        DroneHud.close();
        DroneSensor.release();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (camera() == null) {
            DroneHud.close();
            if (linked != null) DroneSensor.release();
            linked = null;
            zoom = mode = 0;
            if (mc.level == null || mc.player == null || mc.getCameraEntity() != mc.player
                    || !mc.player.getMainHandItem().is(TacticalTeamNeoForge121.DRONE_KIT.get())) return;
            for (ReconDrone drone : mc.level.getEntitiesOfClass(ReconDrone.class,
                    mc.player.getBoundingBox().inflate(DroneKit.read(mc.player.getMainHandItem()).range() + 2), d -> d.controlledBy(mc.player))) {
                linked = drone;
                released = false;
                lastKeys = -1;
                break;
            }
        }
        if (linked != null && !mc.options.keyUse.isDown()) released = true;
    }

    @SubscribeEvent
    public static void move(MovementInputUpdateEvent event) {
        ReconDrone drone = camera();
        if (drone == null) return;
        Input input = event.getInput();
        int keys = (input.up ? DroneFlight.FORWARD : 0) | (input.down ? DroneFlight.BACK : 0)
                | (input.left ? DroneFlight.LEFT : 0) | (input.right ? DroneFlight.RIGHT : 0)
                | (input.jumping ? DroneFlight.UP : 0) | (input.shiftKeyDown ? DroneFlight.DOWN : 0);
        input.up = input.down = input.left = input.right = input.jumping = input.shiftKeyDown = false;
        input.forwardImpulse = input.leftImpulse = 0;
        if (Minecraft.getInstance().screen != null) keys = 0;
        if (lastKeys != keys || event.getEntity().tickCount % 4 == 0) {
            PacketDistributor.sendToServer(new TeamWire.Flight(drone.getId(), keys));
            lastKeys = keys;
        }
    }

    @SubscribeEvent
    public static void interact(InputEvent.InteractionKeyMappingTriggered event) {
        ReconDrone drone = camera();
        if (drone == null) return;
        event.setSwingHand(false);
        event.setCanceled(true);
        if (event.isAttack()) PacketDistributor.sendToServer(new TeamWire.Flight(drone.getId(), DroneKit.FIRE));
        if (event.isUseItem() && released) {
            released = false;
            PacketDistributor.sendToServer(new TeamWire.Flight(drone.getId(), DroneFlight.RECALL));
        }
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) {
        if (camera() != null) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        DroneHud.update(mc.options.hideGui || mc.screen != null ? null : camera(),
                event.getPartialTick().getGameTimeDeltaPartialTick(false));
    }

    @SubscribeEvent
    public static void hideVanilla(RenderGuiLayerEvent.Pre event) {
        if (DroneHud.visible() && "minecraft".equals(event.getName().getNamespace())) event.setCanceled(true);
    }
}
