package com.merrysnow.tacticalteam.client;

import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.layout.Position;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

final class TabletHints {
    private String last = "";
    private long since;

    private Position cursor;

    void move(double x, double y) { cursor = new Position(x, y); }

    void draw(GuiGraphics g, Document doc) {
        if (cursor == null) return;
        int x = (int)cursor.x, y = (int)cursor.y;
        var hit = doc.hitTest(doc.guiToDocumentPosition(cursor));
        String id = hit == null ? "" : hit.getAttribute("data-tip");
        if (id == null) id = "";
        if (!last.equals(id)) {
            last = id;
            since = Util.getMillis();
        }
        if (id.isEmpty() || Util.getMillis() - since < 500) return;
        String text = id.startsWith("level") ? I18n.get("tt.hover.level", id.substring(5)) : FieldManual.text("tt.hover." + id);
        var font = Minecraft.getInstance().font;
        int width = Math.max(20, Math.min(184, g.guiWidth() - 24));
        var lines = font.split(Component.literal(text), width);
        int w = lines.stream().mapToInt(font::width).max().orElse(0) + 14;
        int h = 10 + lines.size() * (font.lineHeight + 2);
        int left = Math.max(2, Math.min(x + 9, g.guiWidth() - w - 2));
        int top = y + 12 + h > g.guiHeight() ? Math.max(2, y - h - 6) : y + 12;
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.fill(left, top, left + w, top + h, 0xf5091721);
        g.fill(left, top, left + 2, top + h, 0xffffc342);
        g.fill(left + 2, top, left + w, top + 1, 0xff567589);
        int lineY = top + 6;
        for (var line : lines) {
            g.drawString(font, line, left + 8, lineY, 0xffe2f4ff, false);
            lineY += font.lineHeight + 2;
        }
        g.pose().popPose();
    }
}
