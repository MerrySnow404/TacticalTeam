package com.merrysnow.tacticalteam.server;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class SignalSessionTest {
    private final UUID leader = UUID.randomUUID();
    private final UUID member = UUID.randomUUID();
    private final UUID a = UUID.randomUUID();
    private final UUID b = UUID.randomUUID();
    private final Signals.Session session = new Signals.Session(100);

    SignalSessionTest() {
        session.add(a, member, false, member);
        session.add(b, UUID.randomUUID(), true, leader);
    }

    @Test
    void readyAndWithdrawAreIdempotent() {
        for (boolean ready : new boolean[] {true, true, false, false}) {
            assertEquals("ok", session.ready(member, a, ready));
            assertEquals(ready, session.allReady(member));
        }
        assertEquals("not_permitted", session.ready(leader, a, true));
        assertEquals("not_permitted", session.ready(member, b, true));
        assertEquals("invalid_target", session.ready(member, UUID.randomUUID(), true));
    }

    @Test
    void bulkReadySetsRatherThanInvertsMixedStates() {
        session.add(UUID.randomUUID(), UUID.randomUUID(), true, leader);
        session.ready(leader, b, true);
        assertFalse(session.allReady(leader));
        assertEquals("ok", session.ready(leader, null, true));
        assertTrue(session.allReady(leader));
        assertFalse(session.allReady(member));
    }

    @Test
    void memberCanRemoveOwnPointButCannotClearOthers() {
        session.ready(member, a, true);
        assertEquals("not_leader", session.cancel(member, leader, null));
        assertEquals("not_permitted", session.cancel(member, leader, b));
        assertEquals("ok", session.cancel(member, leader, a));
        assertFalse(session.allReady(member));
        assertTrue(session.active());
        assertEquals("invalid_target", session.ready(member, a, true));
        assertEquals("ok", session.ready(leader, b, true));
        assertEquals("ok", session.cancel(leader, leader, b));
        assertFalse(session.active());
        assertEquals("not_ready", session.ready(leader, b, true));
    }

    @Test
    void ownerMayCancelMaidAndLeaderMayClearRemainingSlots() {
        UUID c = UUID.randomUUID();
        session.add(c, UUID.randomUUID(), true, member);
        assertEquals("ok", session.cancel(member, leader, c));
        assertEquals("ok", session.cancel(leader, leader, null));
        assertFalse(session.active());
        assertFalse(session.expire(700));
    }

    @Test
    void boundaryIsExclusiveAndTimeoutOccursOnlyOnce() {
        assertFalse(session.expire(699));
        session.ready(member, a, true);
        assertTrue(session.expire(700));
        assertFalse(session.expire(701));
        assertFalse(session.allReady(member));
        assertFalse(session.active());
        assertNotEquals(session.id, new Signals.Session(700).id);
    }

    @Test
    void firedSessionCannotReuseConfirmationOrTimeout() {
        session.ready(member, a, true);
        session.finish("fired");
        assertFalse(session.active());
        assertFalse(session.allReady(member));
        assertFalse(session.expire(701));
        assertEquals("not_ready", session.ready(member, a, true));
    }
}
