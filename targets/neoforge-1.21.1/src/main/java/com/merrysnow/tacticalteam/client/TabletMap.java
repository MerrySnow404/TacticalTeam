package com.merrysnow.tacticalteam.client;

import net.minecraft.nbt.CompoundTag;

record TabletMap(int grid) {
    static final int WIDTH = 488, HEIGHT = 238;
    record Pin(int x, int z, boolean edge) {
        String direction() {
            if (x <= 14 || x >= WIDTH - 14) return x < WIDTH / 2 ? "◀" : "▶";
            return z < HEIGHT / 2 ? "▲" : "▼";
        }
    }

    TabletMap next() {
        return new TabletMap(grid == 32 ? 8 : grid * 2);
    }

    Pin project(CompoundTag row, double playerX, double playerZ) {
        return project(row, playerX, playerZ, 40.0 / grid, WIDTH, HEIGHT);
    }

    static Pin project(CompoundTag row, double playerX, double playerZ, double pixelsPerBlock, int width, int height) {
        if (!row.getBoolean("same") || "suspended".equals(row.getString("state"))) return null;
        double x = (row.getDouble("x") - playerX) * pixelsPerBlock;
        double z = (row.getDouble("z") - playerZ) * pixelsPerBlock;
        double scale = Math.max(1, Math.max(Math.abs(x) / (width / 2 - 14), Math.abs(z) / (height / 2 - 12)));
        return new Pin(width / 2 + (int)Math.round(x / scale), height / 2 + (int)Math.round(z / scale), scale > 1);
    }
}
