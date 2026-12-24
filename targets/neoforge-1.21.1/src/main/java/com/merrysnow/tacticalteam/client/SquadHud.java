package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.net.TeamWire;
import com.merrysnow.tacticalteam.server.BoatAccess;
import com.mojang.logging.LogUtils;
import com.sighs.apricityui.ApricityUI;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "tacticalteam", value = Dist.CLIENT)
public final class SquadHud {
    private static Document document;
    private static WaypointHud waypoints;
    private static String previous = "";
    private static long lastFeedbackSeq = -1L;
    private static long feedbackUntil;
    private static int retry;
    private static final HudInjuries injuries = new HudInjuries();
    private static boolean held;
    private static long captionUntil;
    private static int captionAlpha = -1;

    private SquadHud() {}

    @SubscribeEvent
    public static void beforeHud(RenderGuiEvent.Pre event) {
        if (waypoints == null || document.isDisposed()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.screen != null || mc.options.hideGui || TabletInHand.raising() || DroneView.camera() != null) {
            remove();
            return;
        }
        var state = TeamWire.state();
        if (held != TabletInHand.visible()) {
            held = TabletInHand.visible();
            document.getElementById("hud").setClassName(hudStyle());
        }
        float remaining = captionUntil - mc.level.getGameTime() - event.getPartialTick().getGameTimeDeltaPartialTick(false);
        int alpha = Math.clamp(Math.round(remaining * 10), 0, 100);
        if (alpha != captionAlpha) {
            document.getElementById("subtitles").setInlineStyleProperty("opacity", Float.toString(alpha / 100f));
            captionAlpha = alpha;
        }
        waypoints.update(mc, state);
    }

    private static String hudStyle() {
        return HudOptions.SIDE.value()+" "+HudOptions.SIZE.value()+" "+HudOptions.MODE.value()+(held ? " reading" : "");
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        CompoundTag state = TeamWire.state();
        if (state.getLong("seq") > lastFeedbackSeq) {
            lastFeedbackSeq = state.getLong("seq");
            feedbackUntil = state.getLong("now") + 100L;
        }
        if (mc.player == null || mc.screen != null || DroneView.camera() != null || TabletInHand.raising() || mc.options.hideGui || state.getString("team").isEmpty()
                || HudOptions.MODE.value().equals("hidden")) {
            remove();
            return;
        }
        if (retry > 0) { retry--; return; }
        if (document == null || document.isDisposed()) {
            try {
                document = ApricityUI.createDocument("overlays/squad_hud.html");
                if (document != null) waypoints = new WaypointHud(document);
            } catch (RuntimeException e) {
                LogUtils.getLogger().warn("Squad HUD resource unavailable", e);
                retry = 600;
                return;
            }
            previous = "";
            held = false;
            captionAlpha = -1;
        } else if (mc.player.tickCount % 5 != 0) return;
        if (document == null || document.isDisposed()) return;
        Element hud = document.getElementById("hud");
        if (hud == null) return;
        String style = hudStyle();
        if (!style.equals(hud.getAttribute("class"))) hud.setClassName(style);
        boolean cn = mc.getLanguageManager().getSelected().startsWith("zh_");
        boolean compact = HudOptions.MODE.value().equals("compact");
        HudRoster roster = HudRoster.from(state, mc.player.position(), compact, cn, injuries.update(state));
        StringBuilder rows = new StringBuilder();
        appendGroup(rows, roster.alerts(), "alerts");
        appendGroup(rows, roster.members(), "members");
        if (!previous.contentEquals(rows)) {
            previous = rows.toString();
            document.getElementById("rows").setInnerHTML(previous);
        }
        updateText("notice", notice(mc, state, cn));
        var messages = state.getList("comm", Tag.TAG_COMPOUND);
        var message = messages.isEmpty() ? null : messages.getCompound(0);
        captionUntil = message == null ? 0 : message.getLong("until") - (message.getInt("priority") < 3 ? 40 : 0);
        String line = HudOptions.SUBTITLES.value().equals("on") && state.getLong("now") < captionUntil ? caption(message) : "";
        updateText("caption", line);
        String sender = line.isEmpty() ? "" : callsign(state, message);
        updateText("sender", sender);
        if (!line.isEmpty()) updateText("wave", (mc.player.tickCount/5)%2==0 ? "▂▅▇▃▆▂" : "▅▂▄▇▃▅");
        Element radio = document.getElementById("radio");
        String styleRadio = line.isEmpty() ? "quiet" : message.getInt("priority") >= 3 ? "urgent" : "live";
        if (!styleRadio.equals(radio.getAttribute("class"))) radio.setClassName(styleRadio);
    }

    static String callsign(CompoundTag state, CompoundTag message) {
        String id = message.getString("actor");
        for (String key : List.of("players", "maids")) for (Tag item : state.getList(key, Tag.TAG_COMPOUND)) {
            var unit = (CompoundTag)item;
            if (id.isEmpty() || !id.equals(unit.getString("id"))) continue;
            String group = unit.getString("group");
            return unit.getString("name") + (group.isEmpty() ? "" : "  /  " + I18n.get("tt."+group));
        }
        return "SQUAD  /  COMMS";
    }

    private static void updateText(String id, String text) {
        Element element = document.getElementById(id);
        if (text.equals(element.getTextContent())) return;
        element.setTextContent(text);
        element.setInlineStyleProperty("display", text.isEmpty() ? "none" : "block");
    }

    private static void appendGroup(StringBuilder html, List<HudRoster.Row> rows, String style) {
        if (rows.isEmpty()) return;
        html.append("<div class='").append(style).append("'>");
        int shown = Math.min(rows.size(), 6);
        boolean expanded = style.equals("members") && HudOptions.MODE.value().equals("full");
        int index = 0;
        for (HudRoster.Row row : rows.subList(0, shown)) {
            var unit = row.member();
            String detail = row.detail().isEmpty() ? status(unit) : row.detail();
            html.append("<div class='member'>");
            if (expanded) html.append("<span class='number'>0").append(++index).append("</span>");
            html.append("<span class='name'>").append(escape(unit.getString("name")))
                    .append("</span><span class='state'>").append(escape(detail)).append("</span></div>");
            if (expanded && unit.getFloat("max")>0) {
                int n = TabletVisuals.segments(unit.getFloat("hp"),unit.getFloat("max"));
                html.append("<div class='meter'>").append((n<=3 ? "<div class='low'></div>" : "<div class='on'></div>").repeat(n))
                        .append("<div></div>".repeat(10-n)).append("</div>");
            }
        }
        if (rows.size() > shown) html.append("<div class='member'>+ ").append(rows.size() - shown).append("</div>");
        html.append("</div>");
    }

    static String status(CompoundTag member) {
        boolean cn = Minecraft.getInstance().getLanguageManager().getSelected().startsWith("zh_");
        if (!member.getBoolean("online")) return I18n.get("tt.status.offline");
        if (!member.getString("duty").isEmpty()) return I18n.get("tt.crew." + member.getString("duty"));
        String status = member.getString("status");
        return switch (status) {
            case "" -> I18n.get("tt.status.online");
            case "cancelled" -> cn ? "已取消移动" : "Movement cancelled";
            case "on_vehicle" -> cn ? "已乘坐" : "Aboard";
            case "to_vehicle" -> cn ? "前往载具" : "Boarding";
            case "wait_landing" -> cn ? "等待着陆" : "Awaiting landing";
            case "no_passenger_seat" -> cn ? "无乘客座" : "No passenger seat";
            case "disembark" -> cn ? "已离开载具" : "Disembarked";
            default -> I18n.exists("tt.status."+status) ? I18n.get("tt.status."+status) : status;
        };
    }

    private static String notice(Minecraft mc, CompoundTag state, boolean cn) {
        String result = state.getString("result");
        if (state.getLong("now") < feedbackUntil && !result.isEmpty() && !result.equals("ok")) {
            return CommandFeedback.rejection(state.getString("action"), result);
        }
        String event = recentEvent(state, cn);
        if (!event.isEmpty()) return event;
        var vehicle = mc.player.getVehicle();
        if (!BoatAccess.supports(vehicle)) return "";
        int waiting = 0;
        for (Tag entry : state.getList("maids", Tag.TAG_COMPOUND)) {
            CompoundTag maid = (CompoundTag) entry;
            if (maid.getBoolean("same") && state.getString("self").equals(maid.getString("owner"))
                    && "wait_seat".equals(maid.getString("status"))) waiting++;
        }
        if (waiting == 0) return "";
        boolean boat = BoatAccess.isBoat(vehicle);
        return cn ? (boat ? "船只已满 · " : "乘客座已满 · ") + waiting + " 名女仆等候"
                : (boat ? "Boat full · " : "Passenger seats full · ") + waiting + " waiting";
    }

    private static String recentEvent(CompoundTag state, boolean cn) {
        long now = state.getLong("now");
        long pulse = state.getLong("pulseAt");
        long expiry = state.getLong("expiredAt");
        if (pulse > 0 && pulse >= expiry && now >= pulse && now - pulse < 100) {
            int points = state.getList("lastPulse", Tag.TAG_COMPOUND).size();
            if (points > 0) return cn ? "同步完成 · " + points + " 个点位" : "Pulse sent · " + points + (points == 1 ? " point" : " points");
        }
        if (expiry > 0 && now >= expiry && now - expiry < 100) {
            int count = state.getInt("expired");
            return cn ? count + " 个标记已过期" : count + (count == 1 ? " waypoint expired" : " waypoints expired");
        }
        return "";
    }

    private static String escape(String s) { return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;"); }

    static String caption(CompoundTag line) {
        String key = "tt.comm." + line.getString("category");
        String text = line.getString("text");
        if (!text.isBlank() && !text.equals(key)) return text;
        String variant = key + "." + HudOptions.TONE.value();
        if (I18n.exists(variant)) return I18n.get(variant);
        return I18n.exists(key) ? I18n.get(key) : "";
    }

    private static void remove() {
        if (document != null && !document.isDisposed()) document.remove();
        waypoints = null;
        document = null;
        held = false;
        captionAlpha = -1;
        captionUntil = 0;
        injuries.reset();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        remove();
        retry = 0;
        lastFeedbackSeq = -1L;
        feedbackUntil = 0L;
        ClientState.clear();
    }
}
