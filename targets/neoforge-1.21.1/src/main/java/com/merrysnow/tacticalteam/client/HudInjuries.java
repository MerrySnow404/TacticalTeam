package com.merrysnow.tacticalteam.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

final class HudInjuries {
    private final Map<String, Float> health = new HashMap<>();
    private final Map<String, Long> until = new HashMap<>();
    private String team = "";

    void reset() {
        team = "";
        health.clear();
        until.clear();
    }

    Set<String> update(CompoundTag state) {
        String current = state.getString("team");
        if (!team.equals(current)) {
            reset();
            team = current;
        }
        long now = state.getLong("now");
        until.values().removeIf(end -> end <= now);
        var seen = new HashSet<String>();
        for (Tag tag : state.getList("maids", Tag.TAG_COMPOUND)) {
            var maid = (CompoundTag) tag;
            if (!maid.getBoolean("online") || !maid.getBoolean("same")) continue;
            String id = maid.getString("id");
            seen.add(id);
            float hp = maid.getFloat("hp"), max = maid.getFloat("max");
            Float previous = health.put(id, hp);
            if (hp <= 0 || hp >= max) until.remove(id);
            else if (previous != null && hp < previous) until.put(id, now + 60);
        }
        health.keySet().retainAll(seen);
        until.keySet().retainAll(seen);
        for (Tag tag : state.getList("down", Tag.TAG_COMPOUND)) until.remove(((CompoundTag)tag).getString("id"));
        return Set.copyOf(until.keySet());
    }
}
