package com.merrysnow.tacticalteam.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RescueTimerTest {

    private static final int RESCUE_TICKS = 60;
    private static final double EPSILON = 1e-9;

    @Test
    void progressStartsAtZeroAndAccumulatesOneTickAtATime() {
        int progress = 0;
        for (int tick = 1; tick <= 30; tick++) {
            progress = RescueTimer.advance(progress, true);
            assertEquals(tick, progress);
        }
    }

    @Test
    void progressCompletesAtSixtyAndNotBefore() {
        assertEquals(59, RescueTimer.advance(58, true));
        assertEquals(60, RescueTimer.advance(59, true));
        assertFalse(RescueTimer.expired(59L, 60L));
        assertTrue(RescueTimer.expired(60L, 60L));

        int progress = 0;
        for (int tick = 1; tick < RESCUE_TICKS; tick++) {
            progress = RescueTimer.advance(progress, true);
        }
        assertEquals(59, progress);
        progress = RescueTimer.advance(progress, true);
        assertEquals(60, progress);
    }

    @Test
    void progressIsCappedAtSixty() {
        assertEquals(60, RescueTimer.advance(60, true));
        assertEquals(60, RescueTimer.advance(61, true));
        assertEquals(60, RescueTimer.advance(1_000, true));
        assertEquals(60, RescueTimer.advance(Integer.MAX_VALUE, true));
    }

    @Test
    void leavingRangeResetsProgressToZero() {
        int progress = 0;
        for (int tick = 0; tick < 45; tick++) {
            progress = RescueTimer.advance(progress, true);
        }
        assertEquals(45, progress);

        assertEquals(0, RescueTimer.advance(progress, false));
        assertEquals(0, RescueTimer.advance(0, false));
        assertEquals(0, RescueTimer.advance(60, false));
        assertEquals(0, RescueTimer.advance(Integer.MAX_VALUE, false));

        assertEquals(1, RescueTimer.advance(0, true));
    }

    @Test
    void negativeProgressIsTreatedAsZeroBeforeCounting() {
        assertEquals(1, RescueTimer.advance(-1, true));
        assertEquals(1, RescueTimer.advance(-45, true));
        assertEquals(1, RescueTimer.advance(Integer.MIN_VALUE, true));
    }

    @Test
    void deadlineIsAbsoluteAndSurvivesRelogin() {
        long downedAt = 12_000L;
        long until = downedAt + 400L;

        assertFalse(RescueTimer.expired(downedAt, until));
        assertFalse(RescueTimer.expired(downedAt + 399L, until));
        assertTrue(RescueTimer.expired(downedAt + 400L, until));

        long reloginAt = downedAt + 200L;
        assertFalse(RescueTimer.expired(reloginAt, until));
        assertEquals(until, downedAt + 400L);
        assertTrue(RescueTimer.expired(until + 5_000L, until));
    }

    @Test
    void missingDeadlineNeverExpires() {
        assertFalse(RescueTimer.expired(100L, 0L));
        assertFalse(RescueTimer.expired(100L, -1L));
        assertFalse(RescueTimer.expired(Long.MAX_VALUE, 0L));
        assertFalse(RescueTimer.expired(Long.MAX_VALUE, Long.MIN_VALUE));
    }

    @Test
    void deadlineAtStartOfServerTimeStillExpires() {
        assertFalse(RescueTimer.expired(0L, 1L));
        assertTrue(RescueTimer.expired(1L, 1L));
    }

    @Test
    void restoredHealthIsThirtyPercentOfMaximum() {
        assertEquals(6.0, RescueTimer.restored(20.0), EPSILON);
        assertEquals(0.3, RescueTimer.restored(1.0), EPSILON);
        assertEquals(0.15, RescueTimer.restored(0.5), EPSILON);
        assertEquals(307.2, RescueTimer.restored(1024.0), EPSILON);
        assertTrue(RescueTimer.restored(20.0) < 20.0);
    }

    @Test
    void restoredHealthRejectsInvalidMaximum() {
        assertEquals(0.0, RescueTimer.restored(0.0), EPSILON);
        assertEquals(0.0, RescueTimer.restored(-1.0), EPSILON);
        assertEquals(0.0, RescueTimer.restored(Double.NaN), EPSILON);
        assertEquals(0.0, RescueTimer.restored(Double.POSITIVE_INFINITY), EPSILON);
        assertEquals(0.0, RescueTimer.restored(Double.NEGATIVE_INFINITY), EPSILON);
    }
}
