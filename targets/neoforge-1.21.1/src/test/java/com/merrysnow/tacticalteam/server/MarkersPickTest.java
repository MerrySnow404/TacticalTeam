package com.merrysnow.tacticalteam.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class MarkersPickTest {
    @Test
    void downIsOnlyAViewOfTheCurrentPartnerState() {
        assertEquals("down", MarkersPickRules.entityKind(true, true));
        assertEquals("partner", MarkersPickRules.entityKind(true, false));
        assertEquals("entity", MarkersPickRules.entityKind(false, true));
        assertEquals("entity", MarkersPickRules.entityKind(false, false));
    }

    @Test
    void inBoundsTargetIsAccepted() {
        assertNull(MarkersPickRules.pickFailure(true, true, true, 16.0D));
    }

    @Test
    void loadedOutOfBoundsHitReportsOutOfBounds() {
        assertEquals("out_of_bounds", MarkersPickRules.pickFailure(true, true, false, 4.0D));
    }

    @Test
    void plainRayMissReportsNoTarget() {
        assertEquals("no_target", MarkersPickRules.pickFailure(false, false, false, 0.0D));
    }

    @Test
    void unloadedRayDoesNotReportOutOfBounds() {
        assertEquals("no_target", MarkersPickRules.pickFailure(true, false, false, 4.0D));
    }

    @Test
    void pureReachOverflowStillReportsNoTarget() {
        assertEquals("no_target", MarkersPickRules.pickFailure(true, true, true, 33.0D * 33.0D));
    }
}
