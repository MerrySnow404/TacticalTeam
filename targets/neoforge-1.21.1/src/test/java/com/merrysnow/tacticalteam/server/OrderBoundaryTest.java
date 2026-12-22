package com.merrysnow.tacticalteam.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.merrysnow.tacticalteam.core.Roster;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class OrderBoundaryTest {
    @Test
    void guardCooldownOnlyFollowsASuccessfulGuard() {
        Dispatch.Window actor = new Dispatch.Window(50);
        actor.record("guard", "not_owner", 50);
        actor.record("go", "ok", 50);
        assertFalse(actor.coolingDown("guard", 50));
        actor.record("guard", "ok", 51);
        assertTrue(actor.coolingDown("guard", 51));
        for (String name : List.of("go", "hold", "regroup", "cancel_move")) {
            assertFalse(actor.coolingDown(name, 52));
        }
        assertFalse(new Dispatch.Window(52).coolingDown("guard", 52));
        actor.record("guard", "guard_cooldown", 60);
        assertTrue(actor.coolingDown("guard", 60));
        assertFalse(actor.coolingDown("guard", 61));
    }

    @Test
    void requestWindowResetDoesNotCancelGuardCooldown() {
        Dispatch.Window actor = new Dispatch.Window(100);
        for (int i = 0; i < 12; i++) assertTrue(actor.take(119));
        actor.record("guard", "ok", 119);
        assertFalse(actor.take(119));
        assertTrue(actor.take(120));
        assertTrue(actor.coolingDown("guard", 120));
        assertFalse(actor.coolingDown("guard", 129));
    }

    @Test
    void returningIssuerNeverReusesForeignCoordinates() {
        assertEquals(Orders.GoState.SUSPEND, Orders.goState(true, false, false));
        assertEquals(Orders.GoState.RECOVER, Orders.goState(true, true, false));
        assertEquals(Orders.GoState.MOVE, Orders.goState(true, true, true));
        assertEquals(Orders.GoState.SUSPEND, Orders.goState(false, false, true));
        assertEquals(Orders.GoState.SUSPEND, Orders.goState(false, false, false));
    }

    @Test
    void interleavedOwnersHaveIndependentFollowSlotsInEveryFormation() {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        var a1 = new Roster.Maid(UUID.randomUUID(), a, "dawn");
        var b1 = new Roster.Maid(UUID.randomUUID(), b, "dusk");
        var a2 = new Roster.Maid(UUID.randomUUID(), a, "dusk");
        var b2 = new Roster.Maid(UUID.randomUUID(), b, "dawn");
        Roster roster = new Roster();
        assertTrue(roster.restore(new Roster.Team(UUID.randomUUID(), a, List.of(a, b),
                List.of(a1, b1, a2, b2), "fan", 0)));
        Vec3 origin = new Vec3(20, 65, -30);
        for (String formation : List.of("row", "column", "fan")) {
            assertEquals("ok", roster.formation(a, formation));
            var team = roster.team(b);
            for (float yaw : new float[]{0, 90, -135}) {
                assertEquals(Orders.regroupGoal(origin, yaw, formation, 0, 2), Orders.followGoal(team, b1, origin, yaw));
                assertEquals(Orders.regroupGoal(origin, yaw, formation, 1, 2), Orders.followGoal(team, b2, origin, yaw));
                assertEquals(Orders.regroupGoal(Vec3.ZERO, yaw, formation, 1, 2), Orders.followGoal(team, a2, Vec3.ZERO, yaw));
            }
        }
    }

    @Test
    void transferAndOwnershipChangeDoNotGrantOldIssuerControl() {
        UUID leader = UUID.randomUUID(), member = UUID.randomUUID(), owner = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        Roster roster = new Roster();
        assertTrue(roster.restore(new Roster.Team(UUID.randomUUID(), leader, List.of(leader, member, owner),
                List.of(new Roster.Maid(id, owner, "dawn")), "fan", 0)));
        assertEquals("ok", roster.manage(leader, "transfer", member));
        assertTrue(roster.select(leader, "one", id, true).isEmpty());
        assertEquals(List.of(id), roster.select(member, "one", id, true));
        assertTrue(roster.reconcile(id, leader));
        assertTrue(roster.select(member, "one", id, true).isEmpty());
        assertTrue(roster.select(owner, "one", id, false).isEmpty());
        assertEquals("ok", roster.bind(leader, id, leader, true));
        assertEquals("ok", roster.manage(leader, "leave", null));
        assertTrue(roster.select(member, "one", id, true).isEmpty());
    }

    @Test
    void movementPrivilegeDoesNotConferGuardOnAnotherOwnersMaid() {
        UUID leader = UUID.randomUUID(), member = UUID.randomUUID();
        UUID first = UUID.randomUUID(), second = UUID.randomUUID();
        Roster roster = new Roster();
        var maids = List.of(new Roster.Maid(first, leader, "dawn"), new Roster.Maid(second, member, "dawn"));
        assertTrue(roster.restore(new Roster.Team(UUID.randomUUID(), leader, List.of(leader, member), maids, "fan", 0)));
        assertEquals(List.of(second), roster.select(leader, "one", second, true));
        assertTrue(roster.select(leader, "one", second, false).isEmpty());
        assertTrue(roster.select(member, "one", first, false).isEmpty());
        for (String scope : List.of("all", "dawn")) {
            assertEquals(List.of(first), roster.select(leader, scope, null, false));
            assertEquals(List.of(second), roster.select(member, scope, null, false));
        }
    }
}
