package com.merrysnow.tacticalteam.core;

import java.util.Locale;

public enum RadioCue {
    CONFIRM(2), MOVING(2), HOLD(2), REGROUP(2), CANCEL_MOVE(2), GUARD_ON(2), GUARD_OFF(2),
    ARRIVED(2), REJOINED(2), GROUP_ARRIVED(2), GROUP_REJOINED(2), FAILED(3), BLOCKED(3),
    CONTACT(3), ENGAGING(3), LOST(2), CLEAR(2), HIT(4), HELP(4),
    DOWN(5), COMING(3), RESCUE(3), INTERRUPTED(4), SAVED(4),
    ASSIGNED(2), READY(2), ALL_READY(2), UNREADY(2), CANCEL(2), PULSE(3), SYNC_LOST(3), TIMEOUT(2),
    LAUNCH(1), RECON(3), JAMMED(3), EXPOSED(3), BATTERY(2), RETURNING(1), HOME(1), OFFLINE(3),
    ABOARD(1), DISEMBARK(1), STANDBY(2), ARMED(2), FIRING(3), EMPTY(4), CEASE(3), YIELDING(2),
    CHATTER(0), REPLY(0);

    public final int priority;
    public final String id;

    RadioCue(int priority) {
        this.priority = priority;
        id = name().toLowerCase(Locale.ROOT);
    }

    public String channel() {
        return switch (this) {
            case CONTACT, LOST, CLEAR -> "intel";
            case ENGAGING, HIT, HELP -> "combat";
            case DOWN, COMING, RESCUE, INTERRUPTED, SAVED -> "aid";
            case LAUNCH, RECON, JAMMED, EXPOSED, BATTERY, RETURNING, HOME, OFFLINE -> "drone";
            case ABOARD, DISEMBARK, STANDBY, ARMED, FIRING, EMPTY, CEASE, YIELDING -> "crew";
            case CHATTER, REPLY -> "chat";
            default -> "orders";
        };
    }

    public static RadioCue find(String id) {
        for (RadioCue cue : values()) if (cue.id.equals(id)) return cue;
        return null;
    }

    public static int sector(double dx, double dz, double rotation, int divisions) {
        double bearing = Math.toDegrees(Math.atan2(dx, -dz)) - rotation;
        return Math.floorMod((int) Math.round(bearing * divisions / 360), divisions);
    }
}
