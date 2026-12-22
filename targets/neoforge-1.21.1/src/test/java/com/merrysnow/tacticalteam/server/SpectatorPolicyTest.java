package com.merrysnow.tacticalteam.server;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SpectatorPolicyTest {
    @Test
    void spectatorIsRejectedForFormationAndDisband() {
        assertTrue(SpectatorPolicy.rejects(true, "formation"));
        assertTrue(SpectatorPolicy.rejects(true, "disband"));
    }

    @Test
    void spectatorIsRejectedForMovementActions() {
        assertTrue(SpectatorPolicy.rejects(true, "go"));
        assertTrue(SpectatorPolicy.rejects(true, "hold"));
        assertTrue(SpectatorPolicy.rejects(true, "regroup"));
        assertTrue(SpectatorPolicy.rejects(true, "guard"));
        assertTrue(SpectatorPolicy.rejects(true, "cancel_move"));
        assertTrue(SpectatorPolicy.rejects(true, "unready"));
    }

    @Test
    void spectatorIsRejectedForMarkers() {
        assertTrue(SpectatorPolicy.rejects(true, "mark"));
        assertTrue(SpectatorPolicy.rejects(true, "unmark"));
    }

    @Test
    void spectatorIsRejectedForSupportRescueAndSync() {
        assertTrue(SpectatorPolicy.rejects(true, "support"));
        assertTrue(SpectatorPolicy.rejects(true, "rescue"));
        assertTrue(SpectatorPolicy.rejects(true, "sync"));
    }

    @Test
    void spectatorIsRejectedForUnknownActionAndNull() {
        assertTrue(SpectatorPolicy.rejects(true, "unknown"));
        assertTrue(SpectatorPolicy.rejects(true, ""));
        assertTrue(SpectatorPolicy.rejects(true, null));
    }

    @Test
    void spectatorIsAllowedRefresh() {
        assertFalse(SpectatorPolicy.rejects(true, "refresh"));
    }

    @Test
    void nonSpectatorIsAllowedEveryAction() {
        assertFalse(SpectatorPolicy.rejects(false, "formation"));
        assertFalse(SpectatorPolicy.rejects(false, "disband"));
        assertFalse(SpectatorPolicy.rejects(false, "go"));
        assertFalse(SpectatorPolicy.rejects(false, "hold"));
        assertFalse(SpectatorPolicy.rejects(false, "regroup"));
        assertFalse(SpectatorPolicy.rejects(false, "guard"));
        assertFalse(SpectatorPolicy.rejects(false, "mark"));
        assertFalse(SpectatorPolicy.rejects(false, "unmark"));
        assertFalse(SpectatorPolicy.rejects(false, "support"));
        assertFalse(SpectatorPolicy.rejects(false, "rescue"));
        assertFalse(SpectatorPolicy.rejects(false, "sync"));
        assertFalse(SpectatorPolicy.rejects(false, "refresh"));
        assertFalse(SpectatorPolicy.rejects(false, "unknown"));
        assertFalse(SpectatorPolicy.rejects(false, null));
    }
}
