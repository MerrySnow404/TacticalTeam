package com.merrysnow.tacticalteam.client;

record TabletPose(float x, float y, float depth, float tilt, float yaw, float roll) {
    static final float HALF_HEIGHT = 9f / 32;
    static final int RAISE_MS = 460;

    static float lift(long elapsed) {
        float t = Math.clamp(elapsed / (float) RAISE_MS, 0, 1);
        return t * t * (3 - 2 * t);
    }

    static float lowered(float pitch) {
        float turn = Math.clamp((pitch - 4.5f) / 45f, 0, 1);
        return (1 + (float) Math.cos(Math.PI * turn)) * .5f;
    }

    static float markerOpacity(float pitch) {
        return Math.clamp((lowered(pitch) - .55f) / .4f, 0, 1);
    }

    // Width is one model unit. The final projection fits the same 16:9 viewport as the GUI.
    static TabletPose of(float projectionX, float projectionY, int side, float pitch, float equip, float swing, float lift) {
        float fit = Math.max(projectionX * .5f, projectionY * HALF_HEIGHT);
        float lowered = lowered(pitch);
        float idle = 1 - lift;
        float spread = side == 0 ? .63f : .36f;
        float depth = fit * (1 + idle * (1 / spread - 1));
        float arc = (float) Math.sin(Math.PI * Math.sqrt(swing));
        float x = side * .49f * depth / projectionX;
        float y = (.08f - .98f * lowered - 1.55f * equip + .10f * arc) * depth / projectionY;
        return new TabletPose(x * idle, y * idle, depth + .22f * arc * idle,
                (16 * arc - 85 * lowered) * idle, -side * 14 * idle, -side * 6 * idle);
    }
}
