package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.net.TeamWire;
import java.util.UUID;
import com.sighs.apricityui.screen.ApricityScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "tacticalteam", value = Dist.CLIENT)
public final class CommandWheel extends Screen {
    private static final String CATEGORY = "key.categories.tacticalteam";
    private static final KeyMapping WHEEL = new KeyMapping("key.tacticalteam.wheel", GLFW.GLFW_KEY_G, CATEGORY);
    private static final KeyMapping MARK = new KeyMapping("key.tacticalteam.mark", GLFW.GLFW_KEY_V, CATEGORY);
    private static final KeyMapping READY = new KeyMapping("key.tacticalteam.ready", GLFW.GLFW_KEY_B, CATEGORY);
    static final KeyMapping BOOK = new KeyMapping("key.tacticalteam.book", GLFW.GLFW_KEY_H, CATEGORY);
    private static final String[] ACTIONS = {"go", "guard", "regroup", "hold"};
    private static final int MINT = 0xff85ffcf;
    static String scope = "all";
    static UUID selected;
    private double dx, dy;
    private int index = -1;

    public CommandWheel() {
        super(Component.translatable("key.tacticalteam.wheel"));
    }

    static final KeyMapping CREW = new KeyMapping("key.tacticalteam.crew", GLFW.GLFW_KEY_LEFT_BRACKET, CATEGORY);
    static final KeyMapping CEASE = new KeyMapping("key.tacticalteam.cease", GLFW.GLFW_KEY_RIGHT_BRACKET, CATEGORY);

    static void cease() {
        if (TeamWire.state().getBoolean("crewEnabled") && !vehicleBinding(Minecraft.getInstance(), CEASE)) {
            TeamWire.send("cease_all", null, "");
        }
    }

    private static final KeyMapping HUD = new KeyMapping("key.tacticalteam.hud", GLFW.GLFW_KEY_J, CATEGORY);

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(HUD);
        event.register(WHEEL);
        event.register(MARK);
        event.register(READY);
        event.register(BOOK);
        event.register(CREW);
        event.register(CEASE);
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        TeamWire.clear();
        scope = "all";
        selected = null;
    }

    @SubscribeEvent
    public static void input(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        boolean spectator = mc.player.isSpectator();
        while (CEASE.consumeClick()) cease();
        while (CREW.consumeClick()) {
            if (mc.screen == null && !spectator && TeamWire.state().getBoolean("crewEnabled")
                    && !vehicleBinding(mc, CREW)) mc.setScreen(TeamBookScreen.crew());
        }
        if (mc.screen != null && !spectator) return;
        while (MARK.consumeClick()) if (!spectator && !vehicleBinding(mc, MARK)) TeamWire.send("mark", null, "");
        while (READY.consumeClick()) if (!spectator && !vehicleBinding(mc, READY)) {
            var state = TeamWire.state();
            TeamWire.send(state.getBoolean("allMineReady") ? "unready" : "ready", null, state.getString("signalId"));
        }
        if (spectator) {
            while (WHEEL.consumeClick()) { }
        }
        if (mc.screen != null) return;
        while (HUD.consumeClick()) {
            if (!vehicleBinding(mc, HUD)) HudOptions.MODE.next();
        }
        if (BOOK.consumeClick() && !vehicleBinding(mc, BOOK)) {
            mc.setScreen(new TeamBookScreen("screens/tacticalteam/team_book.html"));
        }
        if (WHEEL.consumeClick() && !vehicleBinding(mc, WHEEL)) mc.setScreen(new CommandWheel());
    }

    private static boolean vehicleBinding(Minecraft mc, KeyMapping action) {
        if (!(mc.player.getVehicle() instanceof com.merrysnow.tacticalteam.server.LimitlessVehicle)) return false;
        for (KeyMapping key : mc.options.keyMappings) {
            if (key.getName().startsWith("key.ywzj_vehicle.") && key.getKey().equals(action.getKey())
                    && key.getKeyModifier() == action.getKeyModifier()) return true;
        }
        return false;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void mouseMoved(double x, double y) {
        dx = (x - width / 2) / wheelScale();
        dy = (y - height / 2) / wheelScale();
        index = dx * dx + dy * dy < 22 * 22 ? -1 : sector(dx, dy);
    }

    private int wheelScale() {
        return Math.clamp(Math.min(width / 360, height / 320), 1, 4);
    }

    private static int sector(double x, double y) {
        return Math.abs(x) > Math.abs(y) ? (x > 0 ? 1 : 3) : (y > 0 ? 2 : 0);
    }

    private int eligible(int action) {
        if (minecraft.player == null || minecraft.player.isSpectator()) return 0;
        var state = TeamWire.state();
        if (state.getLong("commandUntil") > state.getLong("now")) return 0;
        if ("guard".equals(ACTIONS[action]) && guardCoolingDown()) return 0;
        String viewer = state.getString("self");
        if (viewer.isEmpty() || (action == 0 && state.getLong("surveyUntil") > state.getLong("now"))) return 0;
        for (Tag tag : state.getList("down", Tag.TAG_COMPOUND)) {
            if (viewer.equals(((net.minecraft.nbt.CompoundTag)tag).getString("id"))) return 0;
        }
        int total = 0;
        var maids = state.getList("maids", Tag.TAG_COMPOUND);
        for (int i = 0; i < maids.size(); i++) {
            var maid = maids.getCompound(i);
            if (!maid.getBoolean("same") || !maid.getBoolean("online")) continue;
            if (!viewer.equals(maid.getString("owner")) && (action == 1 || !viewer.equals(state.getString("leader")))) continue;
            if (scope.equals("all") || scope.equals(maid.getString("group")) ||
                    (scope.equals("one") && selected != null && selected.toString().equals(maid.getString("id")))) total++;
        }
        return total;
    }

    private boolean guardCoolingDown() {
        var state = TeamWire.state();
        long now = minecraft.level == null ? state.getLong("now") : minecraft.level.getGameTime();
        return state.getLong("guardUntil") > Math.max(now, state.getLong("now"));
    }

    private boolean confirm() {
        if (index >= 0 && eligible(index) > 0) TeamWire.send(ACTIONS[index], "one".equals(scope) ? selected : null, scope);
        onClose();
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        return WHEEL.matches(key, scan) ? confirm() : super.keyReleased(key, scan, modifiers);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return WHEEL.matchesMouse(button) ? confirm() : super.mouseReleased(x, y, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0x50101729);
        int scale = wheelScale();
        g.pose().pushPose();
        g.pose().translate(width / 2, height / 2, 0);
        g.pose().scale(scale, scale, 1);
        drawWheel(g, 0, 0);
        g.pose().popPose();
    }

    private void drawWheel(GuiGraphics g, int cx, int cy) {
        int[] counts = {eligible(0), eligible(1), eligible(2), eligible(3)};
        int count = counts[index < 0 ? 2 : index];
        for (int y = -78; y <= 78; y++) {
            int start = -78, last = 0;
            for (int x = -78; x <= 79; x++) {
                int r = x*x + y*y;
                int color = 0;
                if (r >= 22*22 && r <= 78*78 && Math.abs(Math.abs(x)-Math.abs(y)) > 2) {
                    int slot = sector(x,y);
                    boolean hot = slot == index;
                    if (counts[slot] == 0) color = 0xd41b2028;
                    else color = r > 75*75 ? (hot ? MINT : 0x994a6578) : (hot ? 0xf3265c57 : 0xe7121b30);
                }
                if (color != last) {
                    if (last != 0) g.fill(cx+start,cy+y,cx+x,cy+y+1,last);
                    start = x;
                    last = color;
                }
            }
        }
        int[] xs = {0, 50, 0, -50}, ys = {-50, 0, 50, 0};
        for (int i = 0; i < 4; i++) {
            int ink = counts[i] == 0 ? 0xff8994a1 : i == index ? MINT : 0xffe3eef6;
            g.drawCenteredString(font, Component.translatable("tt." + ACTIONS[i]), cx+xs[i], cy+ys[i]-4, ink);
        }
        g.drawCenteredString(font, index < 0 || count == 0 ? "×" : "0"+(index+1), cx, cy-4, MINT);
        var group = Component.translatable("tt."+scope).append("  /  "+count);
        Component hint = Component.translatable(index < 0 || count == 0 ? "tt.cancel" : "tt.confirm");
        if (index == 1 && guardCoolingDown()) {
            boolean chinese = minecraft.getLanguageManager().getSelected().startsWith("zh_");
            hint = Component.literal(chinese ? "守护切换冷却中" : "Guard is cooling down");
        }
        int half = Math.max(font.width(group),font.width(hint))/2+8;
        g.fill(cx-half,cy-112,cx+half,cy-85,0xea10192b);
        g.drawCenteredString(font, group, cx,cy-109,0xffe3eef6);
        g.drawCenteredString(font, hint, cx,cy-97,0xffffd694);
    }
}
