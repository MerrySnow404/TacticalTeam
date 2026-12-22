package com.merrysnow.tacticalteam.server;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class RescueLogoutRulesTest {
    @Test
    void leavingTargetInvolves() {
        UUID leaving = UUID.randomUUID();
        assertTrue(RescueLogoutRules.involves(leaving, leaving, UUID.randomUUID(), UUID.randomUUID()));
    }

    @Test
    void leavingHelperInvolves() {
        UUID leaving = UUID.randomUUID();
        assertTrue(RescueLogoutRules.involves(leaving, UUID.randomUUID(), leaving, UUID.randomUUID()));
    }

    @Test
    void leavingOwnerInvolves() {
        UUID leaving = UUID.randomUUID();
        assertTrue(RescueLogoutRules.involves(leaving, UUID.randomUUID(), UUID.randomUUID(), leaving));
    }

    @Test
    void leavingWithEqualDistinctRoleInstancesInvolves() {
        UUID leaving = UUID.randomUUID();
        assertTrue(RescueLogoutRules.involves(leaving, UUID.fromString(leaving.toString()),
                UUID.randomUUID(), UUID.randomUUID()));
        assertTrue(RescueLogoutRules.involves(leaving, UUID.randomUUID(),
                UUID.fromString(leaving.toString()), UUID.randomUUID()));
        assertTrue(RescueLogoutRules.involves(leaving, UUID.randomUUID(),
                UUID.randomUUID(), UUID.fromString(leaving.toString())));
    }

    @Test
    void unrelatedLeavingDoesNotInvolve() {
        UUID leaving = UUID.randomUUID();
        assertFalse(RescueLogoutRules.involves(leaving, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()));
    }

    @Test
    void nullLeavingDoesNotInvolve() {
        UUID other = UUID.randomUUID();
        assertFalse(RescueLogoutRules.involves(null, other, other, other));
        assertFalse(RescueLogoutRules.involves(null, null, null, null));
    }

    @Test
    void nullOwnerIsAllowed() {
        UUID leaving = UUID.randomUUID();
        assertTrue(RescueLogoutRules.involves(leaving, leaving, UUID.randomUUID(), null));
        assertTrue(RescueLogoutRules.involves(leaving, UUID.randomUUID(), leaving, null));
        assertFalse(RescueLogoutRules.involves(leaving, UUID.randomUUID(), UUID.randomUUID(), null));
    }
}
