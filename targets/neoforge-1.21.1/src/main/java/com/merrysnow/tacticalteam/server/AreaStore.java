package com.merrysnow.tacticalteam.server;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

final class AreaStore {
    static final String PREFIX = "areas.";

    private AreaStore() {
    }

    static String areaKey(String dimension, int x, int z) {
        return dimension + "/" + Math.floorDiv(x, 64) + "/" + Math.floorDiv(z, 64);
    }

    static boolean recordArea(CompoundTag extra, UUID team, String area, long now) {
        String key = PREFIX + team;
        CompoundTag areas = extra.getCompound(key);
        if (areas.contains(area)) return false;
        areas.putLong(area, now);
        extra.put(key, areas);
        return true;
    }
}
