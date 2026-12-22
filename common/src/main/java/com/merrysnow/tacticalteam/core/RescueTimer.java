package com.merrysnow.tacticalteam.core;

/**
 * Shared arithmetic for the rescue session.
 *
 * <p>Progress is measured in server ticks. A rescue takes 60 ticks (3 seconds)
 * of uninterrupted presence within 2.5 blocks; leaving the range discards the
 * progress instead of pausing it. Deadlines are absolute server game times so
 * that a reconnect cannot refresh the remaining downed or anti-loop window.
 */
public final class RescueTimer {

    private static final int RESCUE_TICKS = 60;
    private static final double RESTORED_FRACTION = 0.3;

    private RescueTimer() {
    }

    /**
     * Advances rescue progress by one tick.
     *
     * <p>Any progress outside the required range is discarded. A non-negative
     * progress is incremented and capped at 60; a negative progress is treated
     * as zero and counts the current tick.
     *
     * @return the new progress in {@code [0, 60]}
     */
    public static int advance(int progress, boolean inRange) {
        if (!inRange) {
            return 0;
        }
        if (progress < 0) {
            progress = 0;
        }
        if (progress >= RESCUE_TICKS) {
            return RESCUE_TICKS;
        }
        return progress + 1;
    }

    /**
     * Returns whether an absolute deadline has been reached.
     *
     * <p>A non-positive deadline means there is no record, so it is never
     * expired. Otherwise {@code now >= until} is required.
     */
    public static boolean expired(long now, long until) {
        return until > 0L && now >= until;
    }

    /**
     * Returns the health restored by a completed rescue: 30% of the maximum
     * health. A non-positive or non-finite maximum restores nothing.
     */
    public static double restored(double max) {
        if (!Double.isFinite(max) || max <= 0.0) {
            return 0.0;
        }
        return max * RESTORED_FRACTION;
    }
}
