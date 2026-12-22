package com.merrysnow.tacticalteam.server;

import net.minecraft.world.phys.Vec3;

public final class DroneFlight {
    public static final int FORWARD = 1, BACK = 2, LEFT = 4, RIGHT = 8, UP = 16, DOWN = 32, RECALL = 64;
    public static final int RANGE = 48;
    static final int BATTERY = 20 * 120;
    static final double SPEED = 0.32;

    private DroneFlight() {}

    static Vec3 motion(int keys, float yaw) {
        if (keys < 0 || keys >= RECALL || !Float.isFinite(yaw)) return Vec3.ZERO;
        double forward = axis(keys, FORWARD, BACK);
        double left = axis(keys, LEFT, RIGHT);
        double radians = Math.toRadians(yaw);
        double sin = Math.sin(radians), cos = Math.cos(radians);
        return new Vec3(left * cos - forward * sin, axis(keys, UP, DOWN), forward * cos + left * sin)
                .normalize().scale(SPEED);
    }

    private static int axis(int keys, int positive, int negative) {
        return ((keys & positive) == 0 ? 0 : 1) - ((keys & negative) == 0 ? 0 : 1);
    }
}
