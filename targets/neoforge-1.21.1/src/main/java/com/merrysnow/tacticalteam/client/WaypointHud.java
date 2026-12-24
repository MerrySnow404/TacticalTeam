package com.merrysnow.tacticalteam.client;

import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.joml.Vector3f;

final class WaypointHud {
    private final Document document;
    private final List<Element> markers = new ArrayList<>();
    private final HashSet<Integer> occupied = new HashSet<>();
    private final HashSet<String> urgent = new HashSet<>();
    private int visible;
    private int opacity = 100;
    private long lastRemaining;

    WaypointHud(Document document) {
        this.document = document;
    }

    void update(Minecraft mc, CompoundTag state) {
        if (mc.level == null || mc.screen != null || mc.options.hideGui) return;
        long remaining = Math.max(0, state.getLong("surveyUntil") - mc.level.getGameTime());
        if (remaining != lastRemaining) {
            Element survey = document.getElementById("survey");
            if (remaining == 0 || lastRemaining == 0) survey.setInlineStyleProperty("display", remaining > 0 ? "block" : "none");
            if (remaining > 0) {
                boolean cn = mc.getLanguageManager().getSelected().startsWith("zh_");
                String label = (cn ? "伴飞观察  " : "SURVEY  ") + (remaining+19)/20 + " s  /  +"
                        + Math.round(state.getDouble("surveyHeight")) + " m";
                document.getElementById("readout").setTextContent(label);
                document.getElementById("timer").setInlineStyleProperty("width", Math.min(remaining,400)/4.0 + "%");
            }
            lastRemaining = remaining;
        }
        int nextOpacity = Math.round(TabletInHand.markerOpacity() * 100);
        if (opacity != nextOpacity) {
            opacity = nextOpacity;
            document.getElementById("points").setInlineStyleProperty("opacity", Float.toString(opacity / 100f));
        }
        boolean enabled = opacity > 0 && HudOptions.MARKERS.value().equals("on");
        if (enabled) {
            int capacity = state.getList("players", Tag.TAG_COMPOUND).size() + state.getList("maids", Tag.TAG_COMPOUND).size()
                    + state.getList("marks", Tag.TAG_COMPOUND).size();
            if (capacity > markers.size()) {
                // Apricity 1.3.2 initializes parsed children for layout, unlike detached createElement nodes.
                Element layer = document.getElementById("points");
                layer.setInnerHTML("<div class='marker' style='display:none'>-</div>".repeat(capacity));
                markers.clear();
                markers.addAll(layer.querySelectorAll(".marker"));
                visible = 0;
            }
        }
        int count = enabled ? Math.min(markers.size(), project(mc, state)) : 0;
        for (int i = count; i < visible; i++) markers.get(i).setInlineStyleProperty("display", "none");
        visible = count;
    }

    private int project(Minecraft mc, CompoundTag state) {
        var camera = mc.gameRenderer.getMainCamera();
        var eye = camera.getPosition();
        // Project in the overlay's fixed design space, not Minecraft GUI pixels.
        int cx = 480, cy = 270;
        double aspect = (double) mc.getWindow().getWidth() / Math.max(1, mc.getWindow().getHeight());
        double focal = Math.max(cy, cx / aspect) / Math.tan(Math.toRadians(mc.options.fov().get()) / 2);
        occupied.clear();
        urgent.clear();
        int count = 0;
        int focusIndex = -1;
        double closest = 52;
        for (Tag entry : state.getList("down", Tag.TAG_COMPOUND)) urgent.add(((CompoundTag)entry).getString("id"));
        for (String group : List.of("players", "maids", "marks")) {
            for (Tag entry : state.getList(group, Tag.TAG_COMPOUND)) {
                var point = (CompoundTag)entry;
                String id = point.getString("id");
                if (!point.getBoolean("same") || id.equals(state.getString("self")) || "suspended".equals(point.getString("state"))) continue;
                boolean mark = group.equals("marks"), down = urgent.contains(id) || "down".equals(point.getString("kind"));
                var delta = new Vector3f((float)(point.getDouble("x")-eye.x), (float)(point.getDouble("y")-eye.y+(mark ? 0.4 : 2.1)), (float)(point.getDouble("z")-eye.z));
                int distance = Math.round(delta.length());
                camera.rotation().transformInverse(delta);
                double x = delta.x, y = -delta.y;
                if (delta.z >= 0 && Math.abs(x)+Math.abs(y)<0.01) y = 1;
                double edge = Math.min((cx-42)/Math.max(.001,Math.abs(x)), (cy-56)/Math.max(.001,Math.abs(y)));
                double scale = delta.z >= 0 ? edge : Math.min(edge, focal/-delta.z);
                int px = cx+(int)(x*scale), py = cy+(int)(y*scale);
                boolean outside = scale == edge;
                double aim = Math.hypot(px - cx, py - cy);
                boolean focus = !mark && !down && !outside && aim <= closest;
                if (!occupied.add((py/24)*10000+px/76) && !down && !focus && !mark) continue;
                String kind = point.getString("kind");
                String glyph = down ? "+" : !mark ? "◇" : switch (kind) {
                    case "resource" -> "▣";
                    case "partner" -> "◈";
                    case "place" -> "⚑";
                    default -> "▽";
                };
                if (outside) glyph = Math.abs(x)>Math.abs(y) ? (x>0 ? "▶" : "◀") : (y>0 ? "▼" : "▲");
                if (focus) {
                    String name = point.getString("name");
                    if (name.codePointCount(0, name.length()) > 8) name = name.substring(0, name.offsetByCodePoints(0, 8)) + "…";
                    if (focusIndex == -1) focusIndex = count++;
                    closest = aim;
                    String hp = point.getFloat("max") > 0 && point.getFloat("hp") < point.getFloat("max")
                            ? "  " + Math.round(point.getFloat("hp")) + " HP" : "";
                    show(focusIndex, px, Math.min(cy - 26, py - 22), 196, "marker focus", name + " · " + distance + "m" + hp);
                } else if (mark || down) {
                    String style = down ? "down" : switch (kind) {
                        case "resource" -> "resource";
                        case "partner" -> "ally";
                        case "entity" -> "enemy";
                        default -> "mark";
                    };
                    show(count++, px, py, 74, "marker " + style, glyph + " " + distance + "m");
                } else {
                    show(count++, px, py, 18, "marker dot", glyph);
                }
            }
        }
        return count;
    }

    private void show(int index, int x, int y, int width, String style, String caption) {
        if (index >= markers.size()) return;
        Element marker = markers.get(index);
        if (!style.equals(marker.getAttribute("class"))) marker.setClassName(style);
        if (!caption.equals(marker.getTextContent())) marker.setTextContent(caption);
        String position = "left:"+(x-width/2)+"px;top:"+(y-10)+"px";
        if (index >= visible || !position.equals(marker.getAttribute("style"))) marker.setAttribute("style", position);
    }
}
