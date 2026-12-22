package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.net.TeamWire;
import java.util.HashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.joml.Vector3f;

@EventBusSubscriber(modid = "tacticalteam", value = Dist.CLIENT)
public final class WaypointHud {
    private WaypointHud() {}

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null || mc.options.hideGui
                || HudOptions.MODE.value().equals("hidden")) return;
        var state = TeamWire.state();
        var gui = event.getGuiGraphics();
        long remaining = state.getLong("surveyUntil") - mc.level.getGameTime();
        if (remaining > 0) {
            boolean cn = mc.getLanguageManager().getSelected().startsWith("zh_");
            String label = (cn ? "伴飞观察  " : "SURVEY  ") + (remaining+19)/20 + " s  /  +"
                    + Math.round(state.getDouble("surveyHeight")) + " m";
            int center = gui.guiWidth()/2;
            int half = mc.font.width(label)/2+6;
            gui.fill(center-half, 6, center+half, 23, 0xe0111d33);
            gui.fill(center-half, 22, center-half+(int)(2*half*Math.min(remaining,400)/400), 23, 0xff85ffcf);
            gui.drawCenteredString(mc.font, label, center, 10, 0xff85ffcf);
        }
        if (HudOptions.MARKERS.value().equals("off")) return;
        var camera = mc.gameRenderer.getMainCamera();
        var eye = camera.getPosition();
        int cx = gui.guiWidth()/2, cy = gui.guiHeight()/2;
        double focal = cy / Math.tan(Math.toRadians(mc.options.fov().get()) / 2);
        var occupied = new HashSet<Integer>();
        var urgent = new HashSet<String>();
        for (Tag entry : state.getList("down", Tag.TAG_COMPOUND)) urgent.add(((CompoundTag)entry).getString("id"));
        for (String group : new String[]{"players", "maids", "marks"}) {
            for (Tag entry : state.getList(group, Tag.TAG_COMPOUND)) {
                var point = (CompoundTag)entry;
                String id = point.getString("id");
                if (!point.getBoolean("same") || id.equals(state.getString("self")) || "suspended".equals(point.getString("state"))) continue;
                boolean down = urgent.contains(id), mark = group.equals("marks");
                var delta = new Vector3f((float)(point.getDouble("x")-eye.x), (float)(point.getDouble("y")-eye.y+(mark ? 0.4 : 2.1)), (float)(point.getDouble("z")-eye.z));
                int distance = Math.round(delta.length());
                camera.rotation().transformInverse(delta);
                double x = delta.x, y = -delta.y;
                if (delta.z >= 0 && Math.abs(x)+Math.abs(y)<0.01) y = 1;
                double edge = Math.min((cx-28)/Math.max(.001,Math.abs(x)), (cy-29)/Math.max(.001,Math.abs(y)));
                double scale = delta.z >= 0 ? edge : Math.min(edge, focal/-delta.z);
                int px = cx+(int)(x*scale), py = cy+(int)(y*scale);
                if (!down && !occupied.add((py/13)*10000+px/36)) continue;
                String glyph = down ? "+" : mark ? "◆" : "◇";
                if (scale == edge) glyph = Math.abs(x)>Math.abs(y) ? (x>0 ? ">" : "<") : (y>0 ? "v" : "^");
                String caption = glyph+" "+distance+"m";
                int half = mc.font.width(caption)/2;
                gui.fill(px-half-3,py-6,px+half+4,py+6,0xb00b162a);
                gui.drawCenteredString(mc.font,caption,px,py-4,down ? 0xffff9773 : mark ? 0xffffd694 : 0xff85ffcf);
            }
        }
    }
}
