package com.merrysnow.tacticalteam.core;

/**
 * Computes formation slot offsets relative to the leader.
 *
 * <p>Offsets are in world blocks on the XZ plane. Minecraft yaw 0 faces +Z and
 * yaw 90 faces -X; index 0 is the first slot and slots are assigned in ascending
 * index order.
 */
public final class Formation {

    public record Offset(double x, double z) {
    }

    private static final double SPACING = 2.5;
    private static final double BACK = 3.0;
    private static final double FAN_STEP = 2.0;

    private Formation() {
    }

    /**
     * Returns the offset of a slot from the leader.
     *
     * <p>{@code row} is a lateral row centered on the leader 3 blocks back,
     * {@code column} recedes straight back, and {@code fan} places slot 0
     * straight back with the rest alternating left and right, each layer
     * stepping 2 blocks outward and 2 blocks farther back.
     *
     * @throws IllegalArgumentException if the formation is unknown, {@code count}
     *         is not positive, {@code index} is outside {@code [0, count)}, or
     *         {@code yaw} is not finite
     */
    public static Offset offset(String formation, int index, int count, float yaw) {
        if (formation == null) {
            throw new IllegalArgumentException("formation");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("count");
        }
        if (index < 0 || index >= count) {
            throw new IllegalArgumentException("index");
        }
        if (!Float.isFinite(yaw)) {
            throw new IllegalArgumentException("yaw");
        }
        double angle = Math.toRadians(yaw);
        double backX = Math.sin(angle);
        double backZ = -Math.cos(angle);
        double rightX = -Math.cos(angle);
        double rightZ = -Math.sin(angle);
        return switch (formation) {
            case "row" -> {
                double lateral = (index - (count - 1) / 2.0) * SPACING;
                yield new Offset(backX * BACK + rightX * lateral, backZ * BACK + rightZ * lateral);
            }
            case "column" -> {
                double depth = BACK + index * SPACING;
                yield new Offset(backX * depth, backZ * depth);
            }
            case "fan" -> fan(index, backX, backZ, rightX, rightZ);
            default -> throw new IllegalArgumentException("formation");
        };
    }

    private static Offset fan(int index, double backX, double backZ, double rightX, double rightZ) {
        if (index == 0) {
            return new Offset(backX * BACK, backZ * BACK);
        }
        int layer = (index + 1) / 2;
        int side = index % 2 == 1 ? -1 : 1;
        double depth = BACK + layer * FAN_STEP;
        double lateral = side * layer * FAN_STEP;
        return new Offset(backX * depth + rightX * lateral, backZ * depth + rightZ * lateral);
    }
}
