package com.merrysnow.tacticalteam.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class RescueClaimRulesTest {
    @Test
    void nullHelperHasNoExistingResult() {
        assertNull(RescueClaimRules.existingResult(null, UUID.randomUUID()));
        assertNull(RescueClaimRules.existingResult(null, null));
    }

    @Test
    void sameHelperUuidInDistinctInstancesIsIdempotentOk() {
        UUID helper = UUID.randomUUID();
        UUID requester = UUID.fromString(helper.toString());

        assertEquals("ok", RescueClaimRules.existingResult(helper, requester));
    }

    @Test
    void differentRequesterIsBusy() {
        UUID helper = UUID.randomUUID();
        UUID requester = UUID.randomUUID();

        assertEquals("busy", RescueClaimRules.existingResult(helper, requester));
    }
}
