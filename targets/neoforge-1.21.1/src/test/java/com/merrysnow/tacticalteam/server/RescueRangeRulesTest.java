package com.merrysnow.tacticalteam.server;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RescueRangeRulesTest {
    @Test
    void playerHelperOnlyContinuesWithinTightRange() {
        assertFalse(RescueRangeRules.interrupted(true, 0, 0.0));
        assertFalse(RescueRangeRules.interrupted(true, 0, 6.25));
        assertTrue(RescueRangeRules.interrupted(true, 0, 6.2500001));
        assertTrue(RescueRangeRules.interrupted(true, 0, 100.0));
    }

    @Test
    void activeMaidProgressOnlyContinuesWithinTightRange() {
        assertFalse(RescueRangeRules.interrupted(false, 1, 0.0));
        assertFalse(RescueRangeRules.interrupted(false, 1, 6.25));
        assertTrue(RescueRangeRules.interrupted(false, 1, 6.2500001));
        assertTrue(RescueRangeRules.interrupted(false, 100, 100.0));
    }

    @Test
    void idleMaidAllowsUpToWideRangeInclusive() {
        assertFalse(RescueRangeRules.interrupted(false, 0, 0.0));
        assertFalse(RescueRangeRules.interrupted(false, 0, 6.25));
        assertFalse(RescueRangeRules.interrupted(false, 0, 576.0));
        assertTrue(RescueRangeRules.interrupted(false, 0, 576.0000001));
        assertTrue(RescueRangeRules.interrupted(false, 0, 577.0));
    }

    @Test
    void negativeDistanceInterrupts() {
        assertTrue(RescueRangeRules.interrupted(true, 0, -0.0000001));
        assertTrue(RescueRangeRules.interrupted(false, 1, -1.0));
        assertTrue(RescueRangeRules.interrupted(false, 0, -1.0));
    }

    @Test
    void nonFiniteDistanceInterrupts() {
        for (boolean playerHelper : new boolean[] {true, false}) {
            for (int progress : new int[] {0, 1}) {
                assertTrue(RescueRangeRules.interrupted(playerHelper, progress, Double.NaN));
                assertTrue(RescueRangeRules.interrupted(playerHelper, progress, Double.POSITIVE_INFINITY));
                assertTrue(RescueRangeRules.interrupted(playerHelper, progress, Double.NEGATIVE_INFINITY));
            }
        }
    }
}
