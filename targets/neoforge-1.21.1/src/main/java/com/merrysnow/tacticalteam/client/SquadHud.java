package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.net.TeamWire;
import com.mojang.logging.LogUtils;
import com.sighs.apricityui.ApricityUI;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "tacticalteam", value = Dist.CLIENT)
public final class SquadHud {
    private static Document document;
    private static String previous = "";
    private static long lastFeedbackSeq = -1L;
    private static long feedbackUntil;
    private static String feedbackText = "";
    private static int retry;

    private SquadHud() {}

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        CompoundTag state = TeamWire.state();
        if (mc.player == null || mc.screen != null || mc.options.hideGui || state.getString("team").isEmpty()
                || HudOptions.MODE.value().equals("hidden")) {
            remove();
            return;
        }
        if (retry > 0) { retry--; return; }
        if (document == null || document.isDisposed()) {
            try {
                document = ApricityUI.createDocument("overlays/squad_hud.html");
            } catch (RuntimeException e) {
                LogUtils.getLogger().warn("Squad HUD resource unavailable", e);
                retry = 600;
                return;
            }
            previous = "";
        } else if (mc.player.tickCount % 5 != 0) return;
        if (document == null || document.isDisposed()) return;
        Element hud = document.getElementById("hud");
        if (hud == null) return;
        hud.setAttribute("class", HudOptions.SIDE.value()+" "+HudOptions.SIZE.value());
        var players = state.getList("players", Tag.TAG_COMPOUND);
        var maids = state.getList("maids", Tag.TAG_COMPOUND);
        boolean cn = mc.getLanguageManager().getSelected().startsWith("zh_");
        long feedbackSeq = state.getLong("seq");
        if (feedbackSeq > lastFeedbackSeq) {
            lastFeedbackSeq = feedbackSeq;
            String result = state.getString("result");
            feedbackText = result.isEmpty() || result.equals("ok") ? "" : CommandFeedback.rejection(state.getString("action"), result);
            feedbackUntil = mc.player.tickCount + 100L;
        }
        Element notice = document.getElementById("notice");
        if (notice != null) {
            String message = mc.player.tickCount < feedbackUntil ? feedbackText : "";
            if (message.isEmpty()) message = recentEvent(state, cn);
            var vehicle = mc.player.getVehicle();
            if (message.isEmpty() && com.merrysnow.tacticalteam.server.BoatAccess.supports(vehicle)) {
                int waiting = 0;
                for (Tag entry : maids) {
                    CompoundTag maid = (CompoundTag) entry;
                    if (maid.getBoolean("same") && state.getString("self").equals(maid.getString("owner"))
                            && "wait_seat".equals(maid.getString("status"))) waiting++;
                }
                if (waiting > 0) {
                    boolean boat = com.merrysnow.tacticalteam.server.BoatAccess.isBoat(vehicle);
                    message = cn ? (boat ? "船只已满 · " : "乘客座已满 · ") + waiting + " 名女仆等候"
                            : (boat ? "Boat full · " : "Passenger seats full · ") + waiting + " waiting";
                }
            }
            notice.setTextContent(message);
        }
        var down = state.getList("down", Tag.TAG_COMPOUND);
        var messages = state.getList("comm", Tag.TAG_COMPOUND);
        StringBuilder rows = new StringBuilder();
        int others = 0, shown = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (var list : java.util.List.of(players, maids)) for (Tag entry : list) {
                CompoundTag member = (CompoundTag) entry;
                String id = member.getString("id");
                CompoundTag casualty = null;
                for (Tag d : down) if (id.equals(((CompoundTag)d).getString("id"))) casualty = (CompoundTag)d;
                if ((pass == 0) != (casualty != null)) continue;
                if (casualty == null && (id.equals(state.getString("self")) || HudOptions.MODE.value().equals("compact"))) continue;
                if (shown++ >= 6) { others++; continue; }
                String status = member.getBoolean("online") ? member.getString("status") : "offline";
                if (status.isEmpty()) status = "online";
                String text = switch (status) {
                    case "cancelled" -> cn ? "已取消移动" : "Movement cancelled";
                    case "on_vehicle" -> cn ? "已乘坐" : "Aboard";
                    case "to_vehicle" -> cn ? "前往载具" : "Boarding";
                    case "wait_landing" -> cn ? "等待着陆" : "Awaiting landing";
                    case "no_passenger_seat" -> cn ? "无乘客座" : "No passenger seat";
                    case "disembark" -> cn ? "已离开载具" : "Disembarked";
                    default -> I18n.exists("tt.status."+status) ? I18n.get("tt.status."+status) : status;
                };
                if (!member.getString("duty").isEmpty()) text = I18n.get("tt.crew." + member.getString("duty"));
                if (casualty != null) text = "+ "+casualty.getInt("progress")*100/60+"% · "+Math.max(0,(casualty.getLong("until")-state.getLong("now")+19)/20)+"s";
                rows.append("<div class='member'><span class='name'>").append(escape(member.getString("name")))
                    .append("</span><span class='").append(casualty == null ? "state" : "urgent").append("'>").append(escape(text)).append("</span></div>");
            }
        }
        if (others > 0) rows.append("<div>+ ").append(others).append("</div>");
        if (!messages.isEmpty() && HudOptions.SUBTITLES.value().equals("on")) {
            String line = caption(messages.getCompound(0));
            if (!line.isEmpty()) rows.append("<div class='urgent'>").append(escape(line)).append("</div>");
        }
        document.getElementById("team").setTextContent((cn ? "归队" : "TEAM")+" / LV."+Integer.bitCount(state.getInt("badges")));
        document.getElementById("count").setTextContent(players.size()+(cn ? " 人 · " : "P / ")+maids.size()+(cn ? " 女仆" : "M"));
        if (!previous.contentEquals(rows)) {
            previous = rows.toString();
            document.getElementById("rows").setInnerHTML(previous);
        }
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
        document = null;
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        remove();
        retry = 0;
        lastFeedbackSeq = -1L;
        feedbackUntil = 0L;
        feedbackText = "";
        ClientState.clear();
    }
}
