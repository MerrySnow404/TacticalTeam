package com.merrysnow.tacticalteam.client;

import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.layout.Position;
import com.sighs.apricityui.layout.Size;
import java.text.BreakIterator;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import net.minecraft.Util;
import net.minecraft.client.resources.language.I18n;

final class TabletHints {
    private String last = "";
    private long since;
    private Position cursor;
    private Element box;

    void move(double x, double y) { cursor = new Position(x, y); }

    void hide() {
        if (box != null) box.setClassName("hidden");
        box = null;
        last = "";
    }

    void update(Document doc) {
        if (cursor == null) return;
        Position point = doc.guiToDocumentPosition(cursor);
        var hit = doc.hitTest(point);
        String id = hit == null ? "" : hit.getAttribute("data-tip");
        if (id == null) id = "";
        if (!last.equals(id)) {
            hide();
            last = id;
            since = Util.getMillis();
        }
        if (id.isEmpty() || Util.getMillis() - since < 500) return;
        if (box == null) {
            box = doc.getElementById("tabletHint");
            String text = id.startsWith("level") ? I18n.get("tt.hover.level", id.substring(5)) : FieldManual.text("tt.hover." + id);
            box.setClassName("");
            box.setTextContent(balance(text, s -> Size.measureText(box, s)));
        }
        var view = doc.getViewportSize();
        String position = anchor(point.x, view.width(), 14, "left", "right")
                + anchor(point.y, view.height(), 18, "top", "bottom");
        if (!position.equals(box.getAttribute("style"))) box.setAttribute("style", position);
    }

    private static String anchor(double at, double span, int gap, String near, String far) {
        return (at < span / 2 ? near : far) + ":" + Math.round(Math.min(at, span - at) + gap) + "px;";
    }

    static String balance(String text, ToDoubleFunction<String> measure) {
        if (text.codePoints().noneMatch(Character::isIdeographic)) return text;
        text = text.replaceAll("(?<=\\d) (?=[秒次格米名点枚颗份个级])", "\u00a0");
        // Leave a little slack inside the 358px content box for fractional glyph advances.
        int limit = 354;
        var breaks = BreakIterator.getLineInstance(Locale.CHINESE);
        breaks.setText(text);
        var result = new StringBuilder();
        int start = 0;
        while (start < text.length()) {
            double remaining = measure.applyAsDouble(text.substring(start));
            if (remaining <= limit) break;
            double target = remaining / Math.ceil(remaining / limit);
            int best = start;
            double score = Double.MAX_VALUE;
            for (int end = breaks.following(start); end != BreakIterator.DONE; end = breaks.next()) {
                String line = text.substring(start, end).stripTrailing();
                double width = measure.applyAsDouble(line);
                if (width > limit) break;
                double cost = Math.abs(width - target);
                if (!line.isEmpty() && "。，；：！？".indexOf(line.charAt(line.length() - 1)) >= 0) cost -= 28;
                if (cost < score) {
                    score = cost;
                    best = end;
                }
            }
            if (best == start) break;
            result.append(text.substring(start, best).stripTrailing()).append('\n');
            start = best;
        }
        return result.append(text, start, text.length()).toString();
    }
}
