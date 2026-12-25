package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.core.ActionStat;
import com.merrysnow.tacticalteam.core.ActionStat.Group;
import com.sighs.apricityui.init.Document;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;

final class TabletStats {
    private Group filter = Group.ALL;

    void bind(Document doc, Runnable reset) {
        for (Group group : Group.values()) {
            doc.getElementById("tag" + group).addEventListener("click", e -> {
                if (filter == group) return;
                filter = group;
                reset.run();
            });
        }
    }

    String rows(Document doc, CompoundTag values, boolean cn) {
        for (Group group : Group.values()) {
            var tab = doc.getElementById("tag" + group);
            tab.setClassName(filter == group ? "active" : "");
            tab.setTextContent(cn ? group.cn : group.en);
        }
        var items = ActionStat.forGroup(filter);
        doc.getElementById("statTitle").setTextContent((cn ? "个人记录  /  " : "Personal  /  ") + items.size());
        doc.getElementById("category").setTextContent(cn ? "标签" : "Tag");
        doc.getElementById("metric").setTextContent(cn ? "统计项" : "Activity");
        doc.getElementById("totals").setTextContent(cn ? "累计" : "Total");
        StringBuilder html = new StringBuilder();
        for (ActionStat stat : items) {
            html.append("<div class='statRow' data-tip='").append(tipId(stat)).append("'>")
                    .append("<span class='statTag'>").append(cn ? stat.group.cn : stat.group.en)
                    .append("</span><span class='name'>").append(cn ? stat.cn : stat.en)
                    .append("</span><span class='statValues'>").append(format(stat, values.getLong(stat.name()), cn))
                    .append("</span></div>");
        }
        return html.toString();
    }

    static String tipId(ActionStat stat) {
        return "stats." + stat.name().toLowerCase(Locale.ROOT);
    }

    static String format(ActionStat stat, long raw, boolean cn) {
        int scale = stat.unit.scale;
        return switch (stat.unit) {
            case COUNT -> raw + (cn ? " 次" : "");
            case MAIDS -> raw + (cn ? " 名" : "");
            case TIME -> {
                long seconds = raw / scale;
                yield String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60);
            }
            case DISTANCE -> String.format(Locale.ROOT, "%.1f m", raw / (double) scale);
            case DAMAGE -> String.format(Locale.ROOT, "%.2f HP", raw / (double) scale);
        };
    }
}
