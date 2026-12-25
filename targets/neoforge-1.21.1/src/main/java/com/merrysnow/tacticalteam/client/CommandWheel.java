package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.net.TeamWire;
import java.util.UUID;
import com.sighs.apricityui.screen.ApricityScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.sighs.apricityui.element.Canvas;
import com.sighs.apricityui.canvas.CanvasRenderingContext2D;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.layout.Position;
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
public final class CommandWheel extends ApricityScreen {
    private static final String CATEGORY = "key.categories.tacticalteam";
    static final KeyMapping WHEEL = new KeyMapping("key.tacticalteam.wheel", GLFW.GLFW_KEY_G, CATEGORY);
    static final KeyMapping MARK = new KeyMapping("key.tacticalteam.mark", GLFW.GLFW_KEY_V, CATEGORY);
    static final KeyMapping READY = new KeyMapping("key.tacticalteam.ready", GLFW.GLFW_KEY_B, CATEGORY);
    private static final String[] ACTIONS = {"go", "guard", "regroup", "hold"};
    static String scope = "all";
    static UUID selected;
    private int index = -1;
    private Canvas dial;
    private int lastStyle = -1;
    private int lastCount = -1;
    private boolean lastCooldown;
    private long opened, selectedAt;
    private int lastFrame = -1, lastGuard = -1;

    public CommandWheel() {
        super("screens/tacticalteam/command_wheel.html");
        setPauseGame(false);
        setShowDefaultBackground(false);
    }

    static final KeyMapping CEASE = new KeyMapping("key.tacticalteam.cease", GLFW.GLFW_KEY_RIGHT_BRACKET, CATEGORY);

    static void cease() {
        if (TeamWire.state().getBoolean("crewEnabled") && !vehicleBinding(Minecraft.getInstance(), CEASE)) {
            TeamWire.send("cease_all", null, "");
        }
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(WHEEL);
        event.register(MARK);
        event.register(READY);
        event.register(CEASE);
    }

    @SubscribeEvent
    public static void tablet(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (!event.getLevel().isClientSide() || !event.getItemStack().is(TacticalTeamNeoForge121.TABLET.get())) return;
        Minecraft mc = Minecraft.getInstance();
        if (event.getEntity() != mc.player || mc.screen != null) return;
        event.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
        event.setCanceled(true);
        TabletInHand.use(mc, event.getHand());
    }

    @SubscribeEvent
    public static void tabletTip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        if (event.getItemStack().is(TacticalTeamNeoForge121.TABLET.get())) {
            var lines = event.getToolTip();
            lines.add(Component.translatable("tt.item.tablet").withStyle(net.minecraft.ChatFormatting.AQUA));
            lines.add(Component.translatable("tt.tablet.tip", Minecraft.getInstance().options.keyUse.getTranslatedKeyMessage())
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
            lines.add(Component.literal(FieldManual.text("tt.item.book")).withStyle(net.minecraft.ChatFormatting.GOLD));
        }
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
        if (WHEEL.consumeClick() && !vehicleBinding(mc, WHEEL)) {
            CommandWheel wheel = new CommandWheel();
            mc.setScreen(wheel);
            if (mc.screen == wheel) TeamWire.send("wheel_open", null, "");
        }
    }

    private static boolean vehicleBinding(Minecraft mc, KeyMapping action) {
        if (!(mc.player.getVehicle() instanceof com.merrysnow.tacticalteam.server.LimitlessVehicle)) return false;
        for (KeyMapping key : mc.options.keyMappings) {
            if (key.getName().startsWith("key.ywzj_vehicle.") && key.getKey().equals(action.getKey())
                    && key.getKeyModifier() == action.getKeyModifier()) return true;
        }
        return false;
    }

    @Override
    public void mouseMoved(double x, double y) {
        Document doc = getLinkedDocument();
        if (doc == null || doc.isDisposed()) return;
        Position point = doc.guiToDocumentPosition(new Position(x, y));
        double dx = point.x - 480, dy = point.y - 270;
        index = dx * dx + dy * dy < 50 * 50 ? -1 : sector(dx, dy);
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
        Document doc = getLinkedDocument();
        if (doc != null && !doc.isDisposed() && doc.getElementById("dial") instanceof Canvas canvas) {
            int count = 0, style = index + 1;
            for (int i = 0; i < ACTIONS.length; i++) {
                int n = eligible(i);
                if (i == (index < 0 ? 2 : index)) count = n;
                if (n > 0) style |= 8 << i;
            }
            boolean changed = dial != canvas || style != lastStyle;
            long now = System.nanoTime();
            if (dial != canvas) opened = now;
            if (changed) selectedAt = now;
            int frame = (int)Math.min(9, (now-opened)/16_666_667L) * 10 + (int)Math.min(6, (now-selectedAt)/16_666_667L);
            int guard = (int)Math.clamp(TeamWire.state().getLong("guardUntil") - minecraft.level.getGameTime(),0,10);
            if (changed || frame != lastFrame || guard != lastGuard) {
                dial = canvas;
                lastStyle = style;
                lastGuard = guard;
                lastFrame = frame;
                drawWheel(doc, style, frame / 10 / 9.0, frame % 10 / 6.0);
            }
            boolean cooling = index == 1 && guardCoolingDown();
            if (changed || count != lastCount || cooling != lastCooldown || (index>=0 && count==0 && minecraft.player.tickCount%5==0)) {
                lastCount = count;
                lastCooldown = cooling;
                updateText(doc, count, cooling);
            }
        }
        super.render(g, mouseX, mouseY, partial);
    }

    private void updateText(Document doc, int count, boolean cooling) {
        boolean cancel = index < 0 || count == 0;
        doc.getElementById("center").setTextContent(index < 0 ? "—" : Component.translatable("tt."+ACTIONS[index]).getString());
        doc.getElementById("count").setTextContent("×  " + count);
        doc.getElementById("scope").setTextContent(Component.translatable("tt."+scope).getString()+"  /  "+count);
        String hint = Component.translatable(cancel ? "tt.cancel" : "tt.confirm").getString();
        boolean chinese = minecraft.getLanguageManager().getSelected().startsWith("zh_");
        if (cooling) hint = chinese ? "守护切换冷却中" : "Guard is cooling down";
        else if (index >= 0 && count == 0) {
            var data = TeamWire.state();
            if (data.getLong("commandUntil") > data.getLong("now")) hint = chinese ? "指令冷却中" : "Command on cooldown";
            else if (index == 0 && data.getLong("surveyUntil") > data.getLong("now")) hint = chinese ? "请先结束伴飞观察" : "End survey first";
            else hint = chinese ? "当前无可指挥对象" : "No eligible units";
        }
        doc.getElementById("hint").setTextContent(hint);
    }

    private void drawWheel(Document doc, int style, double open, double focus) {
        CanvasRenderingContext2D c = dial.getContext("2d");
        c.clearRect(0, 0, 400, 400);
        c.beginPath();
        c.arc(200, 200, 47, 0, Math.TAU);
        c.setFillStyle("#081722e8");
        c.fill();
        c.setLineWidth(1.5);
        c.setStrokeStyle("#9ee5ffba");
        c.stroke();
        c.save();
        c.translate(200,200);
        for (int tick=0; tick<96; tick++) {
            c.setFillStyle(tick%12==0 ? "#ffcf68" : "#d3f5ffa8");
            c.fillRect(-1,189,tick%12==0 ? 3 : 1,tick%12==0 ? 9 : 4);
            if (tick%2==0) c.fillRect(0,51,1,3);
            c.rotate(Math.TAU/96);
        }
        c.restore();
        for (int i = 0; i < ACTIONS.length; i++) {
            boolean enabled = (style & (8 << i)) != 0;
            boolean hot = i == index && enabled;
            var label = doc.getElementById(ACTIONS[i]);
            label.setClassName(!enabled ? "slot disabled" : hot ? "slot hot" : "slot");
            label.setTextContent(Component.translatable("tt."+ACTIONS[i]).getString());
            double a = (i-1)*Math.PI/2;
            c.beginPath();
            double radius = 171 - 24 * Math.pow(1-open,3) + (hot ? 8*focus : 0);
            c.arc(200, 200, radius, a-.748, a+.748);
            c.arc(200, 200, 58, a+.68, a-.68, true);
            c.closePath();
            var gradient = c.createLinearGradient(200,200,200+radius*Math.cos(a),200+radius*Math.sin(a));
            gradient.addColorStop(0,"#091b29f0");
            gradient.addColorStop(1,hot ? "#b37205ef" : enabled ? "#14364cd9" : "#12212eb5");
            c.setFillStyle(gradient);
            c.fill();
            c.beginPath();
            c.arc(200,200,radius+5,a-.748,a+.748);
            c.setLineWidth(i == index ? 4 : 1.5);
            c.setStrokeStyle(i == index ? (enabled ? "#ffcb40" : "#ff8058") : "#b6d9ea");
            c.stroke();
            if (i==1 && lastGuard>0) {
                c.beginPath();
                c.arc(200,200,162,-.74,-.74+1.48*lastGuard/10);
                c.setLineWidth(3);
                c.setStrokeStyle("#ff8562");
                c.stroke();
            }
            c.save();
            c.translate(200+119*Math.cos(a), 184+119*Math.sin(a));
            c.setLineWidth(3);
            c.setStrokeStyle(hot ? "#ffda75" : enabled ? "#91e3ff" : "#9fbbcb");
            switch (i) {
                case 0 -> { line(c,-14,0,0,-12,14,0); line(c,-14,11,0,-1,14,11); }
                case 1 -> line(c,0,-14,14,-9,11,6,0,15,-11,6,-14,-9,0,-14);
                case 2 -> { line(c,-17,-9,-8,0,-17,9); line(c,17,-9,8,0,17,9); line(c,0,-12,0,12); }
                case 3 -> { line(c,-6,-12,-6,12); line(c,6,-12,6,12); }
            }
            c.restore();
        }
    }

    private static void line(CanvasRenderingContext2D c, int... points) {
        c.beginPath();
        c.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i+=2) c.lineTo(points[i], points[i+1]);
        c.stroke();
    }
}
