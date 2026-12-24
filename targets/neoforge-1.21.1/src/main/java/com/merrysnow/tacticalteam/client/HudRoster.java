package com.merrysnow.tacticalteam.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;

record HudRoster(List<Row> alerts, List<Row> members) {
    record Row(CompoundTag member, String detail) {}

    static HudRoster from(CompoundTag state, Vec3 viewer, boolean compact, boolean cn, Set<String> injuries) {
        var down = new HashMap<String, CompoundTag>();
        for (Tag entry : state.getList("down", Tag.TAG_COMPOUND)) {
            var casualty = (CompoundTag) entry;
            down.put(casualty.getString("id"), casualty);
        }
        var alerts = new ArrayList<Row>();
        var warnings = new ArrayList<Row>();
        var members = new ArrayList<Row>();
        for (String group : List.of("players", "maids")) {
            for (Tag entry : state.getList(group, Tag.TAG_COMPOUND)) {
                var member = (CompoundTag) entry;
                String id = member.getString("id");
                CompoundTag casualty = down.get(id);
                if (casualty != null) {
                    long seconds = Math.max(0, (casualty.getLong("until") - state.getLong("now") + 19) / 20);
                    String status = casualty.getString("helper").isEmpty() ? (cn ? "等待救援" : "Down")
                            : (cn ? "救援 " : "Revive ") + casualty.getInt("progress") * 100 / 60 + "%";
                    alerts.add(new Row(member, "+ " + status + " · " + seconds + "s"));
                    continue;
                }
                if (id.equals(state.getString("self"))) continue;
                if (group.equals("players")) {
                    if (!compact) members.add(new Row(member, ""));
                    else if (member.getBoolean("online")) {
                        String distance = member.getBoolean("same")
                                ? Math.round(viewer.distanceTo(new Vec3(member.getDouble("x"), member.getDouble("y"), member.getDouble("z")))) + " m"
                                : (cn ? "不同维度" : "Other dimension");
                        members.add(new Row(member, distance));
                    }
                } else if (member.getBoolean("same") && member.getBoolean("online")) {
                    if (injuries.contains(id)) {
                        warnings.add(new Row(member, (cn ? "受伤 · " : "Hit · ") + Math.round(member.getFloat("hp")) + " HP"));
                    } else if ("stuck".equals(member.getString("status"))) {
                        warnings.add(new Row(member, cn ? "! 受阻" : "! Stuck"));
                    } else if (!compact && !member.getString("duty").isEmpty()) {
                        members.add(new Row(member, ""));
                    }
                }
            }
        }
        alerts.addAll(warnings);
        return new HudRoster(alerts, members);
    }
}
