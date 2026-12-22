package com.merrysnow.tacticalteam.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.merrysnow.tacticalteam.core.Roster.Invite;
import com.merrysnow.tacticalteam.core.Roster.Maid;
import com.merrysnow.tacticalteam.core.Roster.Team;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class RosterTest {
    private static final long INVITE_TTL = 600L;

    @Test
    void createBuildsDefaultTeamAndRejectsSecondCreation() {
        Roster roster = new Roster();
        UUID leader = uuid("create-leader");

        assertNull(roster.team(leader));
        assertTrue(roster.teams().isEmpty());

        Team team = createTeam(roster, leader);

        assertEquals(leader, team.leader());
        assertEquals(List.of(leader), team.players());
        assertTrue(team.maids().isEmpty());
        assertEquals("fan", team.formation());
        assertEquals(0, team.badges());
        assertEquals(team.id(), roster.team(leader).id());
        assertEquals(1, roster.teams().size());

        assertDenied(roster.create(leader));
        assertEquals(1, roster.teams().size());
        assertEquals(team.id(), roster.team(leader).id());
    }

    @Test
    void invitationIsValidForSixHundredTicksAndExpiresAtBoundary() {
        Roster roster = new Roster();
        UUID leader = uuid("invite-leader");
        UUID expired = uuid("invite-expired");
        UUID accepted = uuid("invite-accepted");
        UUID boundary = uuid("invite-boundary");
        Team team = createTeam(roster, leader);
        long issued = 1_000L;

        assertOk(roster.invite(leader, expired, issued));
        Invite invite = roster.invitation(expired, issued);
        assertNotNull(invite);
        assertEquals(team.id(), invite.team());
        assertEquals(issued + INVITE_TTL, invite.until());
        assertNotNull(roster.invitation(expired, issued + INVITE_TTL - 1L));
        assertNull(roster.invitation(expired, issued + INVITE_TTL));
        assertDenied(roster.accept(expired, team.id(), issued + INVITE_TTL));
        assertNull(roster.team(expired));

        assertOk(roster.invite(leader, accepted, issued));
        assertOk(roster.accept(accepted, team.id(), issued + INVITE_TTL - 1L));
        assertEquals(team.id(), roster.team(accepted).id());

        assertOk(roster.invite(leader, boundary, issued));
        assertDenied(roster.accept(boundary, team.id(), issued + INVITE_TTL));
        assertNull(roster.team(boundary));
        assertEquals(2, roster.team(leader).players().size());
    }

    @Test
    void declineConsumesInvitationWithoutJoiningAndKeepsTeamUnchanged() {
        Roster roster = new Roster();
        UUID leader = uuid("decline-leader");
        UUID invitee = uuid("decline-invitee");
        Team team = createTeam(roster, leader);
        assertOk(roster.invite(leader, invitee, 100L));

        assertOk(roster.decline(invitee, 200L));
        assertNull(roster.team(invitee));
        assertNull(roster.invitation(invitee, 200L));
        assertEquals(List.of(leader), roster.team(leader).players());
        assertDenied(roster.accept(invitee, team.id(), 200L));
        assertDenied(roster.decline(invitee, 200L));
    }

    @Test
    void declineRejectsExpiredInvitationAndPreservesOtherPlayers() {
        Roster roster = new Roster();
        UUID leader = uuid("decline-expired-leader");
        UUID invitee = uuid("decline-expired-invitee");
        Team team = createTeam(roster, leader);
        assertOk(roster.invite(leader, invitee, 100L));

        assertEquals("invite_expired", roster.decline(invitee, 700L));
        assertNull(roster.invitation(invitee, 700L));
        assertNull(roster.team(invitee));
        assertEquals(List.of(leader), roster.team(leader).players());
    }

    @Test
    void acceptRejectsWrongTeamIdAndKeepsInvitation() {
        Roster roster = new Roster();
        UUID leader = uuid("wrong-team-leader");
        UUID invitee = uuid("wrong-team-invitee");
        Team team = createTeam(roster, leader);
        long now = 200L;

        assertOk(roster.invite(leader, invitee, now));
        assertDenied(roster.accept(invitee, uuid("some-other-team"), now));
        assertNull(roster.team(invitee));

        Invite invite = roster.invitation(invitee, now);
        assertNotNull(invite);
        assertEquals(team.id(), invite.team());

        assertOk(roster.accept(invitee, team.id(), now));
        assertNull(roster.invitation(invitee, now));
        assertEquals(team.id(), roster.team(invitee).id());
        assertDenied(roster.accept(invitee, team.id(), now));
    }

    @Test
    void leaderTransferRevokesPendingInvitationAndNewLeaderCanReinvite() {
        Roster roster = new Roster();
        UUID leader = uuid("transfer-leader");
        UUID successor = uuid("transfer-successor");
        UUID invitee = uuid("transfer-invitee");
        Team team = createTeam(roster, leader);
        join(roster, leader, successor, 100L);

        assertOk(roster.invite(leader, invitee, 200L));
        assertOk(roster.manage(leader, "transfer", successor));

        assertNull(roster.invitation(invitee, 250L));
        assertDenied(roster.accept(invitee, team.id(), 250L));
        assertNull(roster.team(invitee));
        assertEquals(successor, roster.team(leader).leader());
        assertEquals(2, roster.team(successor).players().size());
        assertDenied(roster.invite(leader, uuid("outsider"), 260L));

        assertOk(roster.invite(successor, invitee, 270L));
        assertOk(roster.accept(invitee, team.id(), 270L));
        assertEquals(team.id(), roster.team(invitee).id());
        assertEquals(3, roster.team(successor).players().size());

        Roster disbanded = new Roster();
        UUID disbandLeader = uuid("disband-leader");
        UUID disbandInvitee = uuid("disband-invitee");
        Team doomed = createTeam(disbanded, disbandLeader);
        assertOk(disbanded.invite(disbandLeader, disbandInvitee, 300L));
        assertOk(disbanded.manage(disbandLeader, "disband", null));
        assertNull(disbanded.invitation(disbandInvitee, 300L));
        assertDenied(disbanded.accept(disbandInvitee, doomed.id(), 300L));
        assertNull(disbanded.team(disbandInvitee));
    }

    @Test
    void fullLifecycleCoversCreateInviteBindTransferKickLeaveAndDisband() {
        Roster roster = new Roster();
        UUID leader = uuid("life-leader");
        UUID member = uuid("life-member");
        UUID third = uuid("life-third");
        UUID leaderMaid = uuid("life-leader-maid");
        UUID memberMaid = uuid("life-member-maid");
        UUID thirdMaid = uuid("life-third-maid");
        Team team = createTeam(roster, leader);

        join(roster, leader, member, 100L);
        join(roster, leader, third, 100L);
        assertEquals(Set.of(leader, member, third), Set.copyOf(roster.team(leader).players()));

        bind(roster, leader, leaderMaid, null);
        bind(roster, member, memberMaid, null);
        bind(roster, third, thirdMaid, null);
        assertEquals("dawn", maid(roster, leader, leaderMaid).group());
        assertOk(roster.group(leader, leaderMaid, "dusk"));
        assertEquals("dusk", maid(roster, leader, leaderMaid).group());
        assertOk(roster.formation(leader, "column"));
        assertEquals("column", roster.team(leader).formation());

        assertOk(roster.manage(leader, "transfer", member));
        assertEquals(member, roster.team(leader).leader());
        assertEquals(Set.of(leaderMaid, memberMaid, thirdMaid), teamMaidIds(roster, member));
        assertEquals(leader, maid(roster, member, leaderMaid).owner());
        assertEquals(member, maid(roster, member, memberMaid).owner());

        UUID late = uuid("life-late");
        assertDenied(roster.manage(leader, "disband", null));
        assertDenied(roster.manage(leader, "kick", third));
        assertDenied(roster.invite(leader, late, 200L));
        assertOk(roster.invite(member, late, 200L));
        assertNotNull(roster.invitation(late, 200L));

        assertOk(roster.manage(member, "kick", third));
        assertNull(roster.team(third));
        assertEquals(Set.of(leaderMaid, memberMaid), teamMaidIds(roster, member));

        assertOk(roster.manage(leader, "leave", null));
        assertNull(roster.team(leader));
        assertEquals(Set.of(memberMaid), teamMaidIds(roster, member));

        assertDenied(roster.manage(member, "leave", null));
        assertEquals(member, roster.team(member).leader());
        assertEquals(1, roster.team(member).players().size());

        assertOk(roster.manage(member, "disband", null));
        assertNull(roster.team(member));
        assertTrue(roster.teams().isEmpty());
        assertNull(roster.invitation(late, 200L));
        assertDenied(roster.accept(late, team.id(), 200L));
        assertTrue(roster.select(member, "all", null, true).isEmpty());
    }

    @Test
    void teamAcceptsAtMostFourPlayers() {
        Roster roster = new Roster();
        UUID leader = uuid("capacity-leader");
        UUID second = uuid("capacity-second");
        UUID third = uuid("capacity-third");
        UUID fourth = uuid("capacity-fourth");
        UUID fifth = uuid("capacity-fifth");
        Team team = createTeam(roster, leader);

        join(roster, leader, second, 10L);
        join(roster, leader, third, 10L);
        join(roster, leader, fourth, 10L);
        assertEquals(4, roster.team(leader).players().size());

        roster.invite(leader, fifth, 20L);
        assertDenied(roster.accept(fifth, team.id(), 20L));
        assertNull(roster.team(fifth));
        assertEquals(4, roster.team(leader).players().size());

        assertOk(roster.manage(leader, "kick", second));
        assertNull(roster.team(second));
        assertOk(roster.invite(leader, fifth, 30L));
        assertOk(roster.accept(fifth, team.id(), 30L));
        assertEquals(4, roster.team(leader).players().size());
        assertTrue(roster.team(leader).players().contains(fifth));
    }

    @Test
    void ownerCanBindAtMostThreeMaids() {
        Roster roster = new Roster();
        UUID leader = uuid("maid-capacity-leader");
        UUID member = uuid("maid-capacity-member");
        createTeam(roster, leader);
        join(roster, leader, member, 10L);

        UUID first = uuid("maid-capacity-1");
        UUID second = uuid("maid-capacity-2");
        UUID third = uuid("maid-capacity-3");
        UUID fourth = uuid("maid-capacity-4");

        assertOk(roster.bind(leader, first, leader, true));
        assertOk(roster.bind(leader, second, leader, true));
        assertOk(roster.bind(leader, third, leader, true));
        assertDenied(roster.bind(leader, fourth, leader, true));
        assertEquals(3, roster.team(leader).maids().size());
        assertFalse(teamMaidIds(roster, leader).contains(fourth));

        assertOk(roster.unbind(leader, first));
        assertOk(roster.bind(leader, fourth, leader, true));
        assertEquals(3, roster.team(leader).maids().size());
        assertTrue(teamMaidIds(roster, leader).contains(fourth));
        assertFalse(teamMaidIds(roster, leader).contains(first));

        for (int index = 0; index < 3; index++) {
            assertOk(roster.bind(member, uuid("member-maid-" + index), member, true));
        }
        assertEquals(6, roster.team(leader).maids().size());
    }

    @Test
    void ownershipGuardsBindUnbindAndGroup() {
        Roster roster = new Roster();
        UUID owner = uuid("owner");
        UUID other = uuid("other-owner");
        UUID maid = uuid("owned-maid");
        createTeam(roster, owner);
        join(roster, owner, other, 10L);

        assertOk(roster.bind(owner, maid, owner, true));
        assertDenied(roster.bind(owner, uuid("other-maid"), other, true));
        assertDenied(roster.bind(owner, maid, other, true));
        assertDenied(roster.bind(owner, maid, owner, false));
        assertDenied(roster.bind(owner, maid, owner, true));
        assertDenied(roster.unbind(other, maid));
        assertDenied(roster.group(other, maid, "dusk"));

        assertOk(roster.group(owner, maid, "dusk"));
        assertEquals("dusk", maid(roster, owner, maid).group());
        assertDenied(roster.group(owner, maid, "noon"));
        assertEquals("dusk", maid(roster, owner, maid).group());

        assertOk(roster.unbind(owner, maid));
        assertTrue(roster.team(owner).maids().isEmpty());
        assertDenied(roster.unbind(owner, maid));
    }

    @Test
    void reconcileRemovesMaidWhenOwnerChangesOrDisappears() {
        Roster roster = new Roster();
        UUID owner = uuid("reconcile-owner");
        UUID newOwner = uuid("reconcile-new-owner");
        UUID maid = uuid("reconcile-maid");
        UUID otherMaid = uuid("reconcile-other-maid");
        createTeam(roster, owner);
        join(roster, owner, newOwner, 10L);
        assertOk(roster.bind(owner, maid, owner, true));

        assertFalse(roster.reconcile(maid, owner));
        assertTrue(teamMaidIds(roster, owner).contains(maid));
        assertFalse(roster.reconcile(uuid("unbound-maid"), owner));

        assertTrue(roster.reconcile(maid, newOwner));
        assertFalse(teamMaidIds(roster, owner).contains(maid));
        assertFalse(roster.reconcile(maid, newOwner));

        assertOk(roster.bind(owner, otherMaid, owner, true));
        assertTrue(roster.reconcile(otherMaid, null));
        assertFalse(teamMaidIds(roster, owner).contains(otherMaid));
        assertFalse(roster.reconcile(otherMaid, owner));
    }

    @Test
    void awardGrantsEachBadgeBitOnlyOnce() {
        Roster roster = new Roster();
        UUID leader = uuid("badge-leader");
        createTeam(roster, leader);

        assertFalse(roster.award(uuid("badge-outsider"), 1));
        assertTrue(roster.award(leader, 1));
        assertEquals(1, roster.team(leader).badges());
        assertTrue(roster.award(leader, 2));
        assertEquals(3, roster.team(leader).badges());
        assertTrue(roster.award(leader, 4));
        assertEquals(7, roster.team(leader).badges());

        assertFalse(roster.award(leader, 1));
        assertFalse(roster.award(leader, 2));
        assertFalse(roster.award(leader, 4));
        assertFalse(roster.award(leader, 0));
        assertFalse(roster.award(leader, 3));
        assertFalse(roster.award(leader, 8));
        assertEquals(7, roster.team(leader).badges());
    }

    @Test
    void selectHonorsScopeMovementAndPermissions() {
        Roster roster = new Roster();
        UUID leader = uuid("select-leader");
        UUID member = uuid("select-member");
        UUID outsider = uuid("select-outsider");
        createTeam(roster, leader);
        join(roster, leader, member, 10L);

        UUID leaderDawn = uuid("select-leader-dawn");
        UUID leaderDusk = uuid("select-leader-dusk");
        UUID memberDawn = uuid("select-member-dawn");
        UUID memberDusk = uuid("select-member-dusk");
        bind(roster, leader, leaderDawn, null);
        bind(roster, leader, leaderDusk, "dusk");
        bind(roster, member, memberDawn, null);
        bind(roster, member, memberDusk, "dusk");

        Set<UUID> all = Set.of(leaderDawn, leaderDusk, memberDawn, memberDusk);
        assertSelection(all, roster.select(leader, "all", null, true));
        assertSelection(Set.of(leaderDawn, memberDawn), roster.select(leader, "dawn", null, true));
        assertSelection(Set.of(leaderDusk, memberDusk), roster.select(leader, "dusk", null, true));
        assertSelection(Set.of(leaderDawn), roster.select(leader, "one", leaderDawn, true));
        assertSelection(Set.of(memberDawn), roster.select(leader, "one", memberDawn, true));

        assertSelection(Set.of(memberDawn, memberDusk), roster.select(member, "all", null, true));
        assertSelection(Set.of(memberDawn), roster.select(member, "dawn", null, true));
        assertSelection(Set.of(memberDusk), roster.select(member, "dusk", null, true));
        assertSelection(Set.of(memberDawn), roster.select(member, "one", memberDawn, true));
        assertSelection(Set.of(), roster.select(member, "one", leaderDawn, true));
        assertSelection(Set.of(memberDawn, memberDusk), roster.select(member, "all", null, false));

        assertSelection(Set.of(), roster.select(outsider, "all", null, true));
        assertSelection(Set.of(), roster.select(outsider, "one", memberDawn, true));
        assertSelection(Set.of(), roster.select(member, "one", null, true));
        assertSelection(Set.of(), roster.select(member, "bogus", null, true));
    }

    @Test
    void restoreRoundTripsCompleteTeamsAndRejectsConflicts() {
        Roster roster = new Roster();
        UUID teamId = uuid("restore-team");
        UUID leader = uuid("restore-leader");
        UUID member = uuid("restore-member");
        UUID leaderMaid = uuid("restore-leader-maid");
        UUID memberMaid = uuid("restore-member-maid");
        Team team = new Team(
                teamId,
                leader,
                List.of(leader, member),
                List.of(new Maid(leaderMaid, leader, "dusk"), new Maid(memberMaid, member, "dawn")),
                "row",
                5);

        assertTrue(roster.restore(team));
        assertEquals(1, roster.teams().size());
        Team stored = roster.team(leader);
        assertNotNull(stored);
        assertEquals(teamId, stored.id());
        assertEquals(leader, stored.leader());
        assertEquals(Set.of(leader, member), Set.copyOf(stored.players()));
        assertEquals("row", stored.formation());
        assertEquals(5, stored.badges());
        assertEquals("dusk", maid(roster, leader, leaderMaid).group());
        assertEquals("dawn", maid(roster, member, memberMaid).group());
        assertEquals(teamId, roster.team(member).id());

        assertFalse(roster.restore(team));
        UUID intruder = uuid("restore-intruder");
        Team conflicting = new Team(
                uuid("restore-conflict"),
                intruder,
                List.of(intruder, leader),
                List.of(new Maid(uuid("restore-intruder-maid"), intruder, "dawn")),
                "fan",
                0);
        assertFalse(roster.restore(conflicting));
        assertNull(roster.team(intruder));
        assertEquals(1, roster.teams().size());
        assertEquals(2, roster.team(leader).players().size());
    }

    @Test
    void restoreAcceptsMaximumSizedTeam() {
        Roster roster = new Roster();
        List<UUID> players = List.of(
                uuid("max-player-0"),
                uuid("max-player-1"),
                uuid("max-player-2"),
                uuid("max-player-3"));
        List<Maid> maids = new ArrayList<>();
        for (UUID player : players) {
            for (int index = 0; index < 3; index++) {
                maids.add(new Maid(uuid(player + "-maid-" + index), player, index == 0 ? "dawn" : "dusk"));
            }
        }
        Team team = new Team(uuid("max-team"), players.get(0), players, maids, "column", 7);

        assertTrue(roster.restore(team));
        assertEquals(4, roster.team(players.get(0)).players().size());
        assertEquals(12, roster.team(players.get(0)).maids().size());
        assertEquals("column", roster.team(players.get(0)).formation());
        assertEquals(7, roster.team(players.get(0)).badges());
    }

    @Test
    void restoreRejectsCorruptTeamsWithoutPartialState() {
        UUID teamId = uuid("corrupt-team");
        UUID leader = uuid("corrupt-leader");
        UUID otherPlayer = uuid("corrupt-other-player");
        UUID maid = uuid("corrupt-maid");

        assertCorruptRestore(null);
        assertCorruptRestore(new Team(null, leader, List.of(leader), List.of(), "fan", 0));
        assertCorruptRestore(new Team(teamId, null, List.of(leader), List.of(), "fan", 0));
        assertCorruptRestore(new Team(teamId, leader, null, List.of(), "fan", 0));
        assertCorruptRestore(new Team(teamId, leader, List.of(leader), null, "fan", 0));
        assertCorruptRestore(new Team(teamId, leader, List.of(), List.of(), "fan", 0));
        assertCorruptRestore(new Team(teamId, uuid("corrupt-absent-leader"), List.of(leader), List.of(), "fan", 0));
        assertCorruptRestore(new Team(teamId, leader, List.of(leader, leader), List.of(), "fan", 0));
        assertCorruptRestore(new Team(
                teamId,
                leader,
                List.of(leader, uuid("corrupt-p2"), uuid("corrupt-p3"), uuid("corrupt-p4"), uuid("corrupt-p5")),
                List.of(),
                "fan",
                0));
        assertCorruptRestore(new Team(
                teamId,
                leader,
                Arrays.asList(leader, null),
                List.of(),
                "fan",
                0));
        assertCorruptRestore(new Team(
                teamId,
                leader,
                List.of(leader),
                List.of(new Maid(maid, uuid("corrupt-ghost-owner"), "dawn")),
                "fan",
                0));
        assertCorruptRestore(new Team(
                teamId,
                leader,
                List.of(leader),
                List.of(
                        new Maid(uuid("corrupt-m1"), leader, "dawn"),
                        new Maid(uuid("corrupt-m2"), leader, "dawn"),
                        new Maid(uuid("corrupt-m3"), leader, "dawn"),
                        new Maid(uuid("corrupt-m4"), leader, "dawn")),
                "fan",
                0));
        assertCorruptRestore(new Team(
                teamId,
                leader,
                List.of(leader),
                List.of(new Maid(maid, leader, "dawn"), new Maid(maid, leader, "dusk")),
                "fan",
                0));
        assertCorruptRestore(new Team(
                teamId,
                leader,
                List.of(leader),
                List.of(new Maid(null, leader, "dawn")),
                "fan",
                0));
        assertCorruptRestore(new Team(
                teamId,
                leader,
                List.of(leader),
                List.of(new Maid(maid, null, "dawn")),
                "fan",
                0));
        assertCorruptRestore(new Team(
                teamId,
                leader,
                List.of(leader),
                List.of(new Maid(maid, leader, "noon")),
                "fan",
                0));
        assertCorruptRestore(new Team(
                teamId,
                leader,
                List.of(leader),
                List.of(new Maid(maid, leader, "dawn")),
                "wedge",
                0));

        Roster roster = new Roster();
        assertTrue(roster.restore(new Team(
                teamId,
                leader,
                List.of(leader, otherPlayer),
                List.of(),
                "fan",
                0)));
        Team partial = new Team(
                uuid("corrupt-partial"),
                uuid("corrupt-partial-leader"),
                List.of(uuid("corrupt-partial-leader"), otherPlayer),
                List.of(new Maid(uuid("corrupt-partial-maid"), uuid("corrupt-partial-leader"), "dawn")),
                "fan",
                0);
        assertFalse(roster.restore(partial));
        assertNull(roster.team(uuid("corrupt-partial-leader")));
        assertEquals(1, roster.teams().size());
    }

    @Test
    void returnedSnapshotsAreImmutableAndDetachedFromRestoreInput() {
        Roster roster = new Roster();
        UUID teamId = uuid("snapshot-team");
        UUID leader = uuid("snapshot-leader");
        UUID intruder = uuid("snapshot-intruder");
        UUID maid = uuid("snapshot-maid");
        List<UUID> players = new ArrayList<>(List.of(leader));
        List<Maid> maids = new ArrayList<>(List.of(new Maid(maid, leader, "dusk")));
        Team input = new Team(teamId, leader, players, maids, "column", 2);

        assertTrue(roster.restore(input));
        players.add(intruder);
        maids.clear();

        Team stored = roster.team(leader);
        assertNotNull(stored);
        assertEquals(List.of(leader), stored.players());
        assertEquals(1, stored.maids().size());
        assertEquals(maid, stored.maids().get(0).id());
        assertThrows(UnsupportedOperationException.class, () -> stored.players().add(intruder));
        assertThrows(UnsupportedOperationException.class, () -> stored.maids().clear());

        List<Team> snapshot = roster.teams();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertOk(roster.manage(leader, "disband", null));
        assertEquals(1, snapshot.size());
        assertEquals(teamId, snapshot.get(0).id());
        assertTrue(roster.teams().isEmpty());
    }

    @Test
    void rosterCanBeRebuiltFromPersistedSnapshots() {
        Roster original = new Roster();
        UUID leader = uuid("relogin-leader");
        UUID member = uuid("relogin-member");
        UUID invitee = uuid("relogin-invitee");
        UUID leaderMaid = uuid("relogin-leader-maid");
        UUID memberMaid = uuid("relogin-member-maid");
        UUID newMaid = uuid("relogin-new-maid");
        createTeam(original, leader);
        join(original, leader, member, 100L);
        bind(original, leader, leaderMaid, "dusk");
        bind(original, member, memberMaid, null);
        assertOk(original.formation(leader, "row"));
        assertTrue(original.award(leader, 1));
        assertTrue(original.award(leader, 2));
        assertTrue(original.award(leader, 4));
        assertOk(original.invite(leader, invitee, 200L));

        Roster reloaded = new Roster();
        for (Team team : original.teams()) {
            assertTrue(reloaded.restore(team));
        }

        assertEquals(1, reloaded.teams().size());
        Team restored = reloaded.team(leader);
        assertNotNull(restored);
        assertEquals(leader, restored.leader());
        assertEquals(Set.of(leader, member), Set.copyOf(restored.players()));
        assertEquals("row", restored.formation());
        assertEquals(7, restored.badges());
        assertEquals("dusk", maid(reloaded, leader, leaderMaid).group());
        assertEquals(member, maid(reloaded, member, memberMaid).owner());
        assertNull(reloaded.invitation(invitee, 200L));
        assertDenied(reloaded.accept(invitee, restored.id(), 200L));

        assertOk(reloaded.invite(leader, invitee, 300L));
        assertOk(reloaded.accept(invitee, restored.id(), 300L));
        assertOk(reloaded.bind(leader, newMaid, leader, true));
        assertTrue(teamMaidIds(reloaded, leader).contains(newMaid));
        assertFalse(teamMaidIds(original, leader).contains(newMaid));
    }

    @Test
    void invalidInputsReturnStableRejectionsWithoutMutatingState() {
        Roster roster = new Roster();
        UUID leader = uuid("invalid-leader");
        UUID member = uuid("invalid-member");
        UUID maid = uuid("invalid-maid");
        Team team = createTeam(roster, leader);
        join(roster, leader, member, 10L);
        assertOk(roster.bind(leader, maid, leader, true));

        UUID outsider = uuid("invalid-outsider");
        UUID unknownTeam = uuid("invalid-unknown-team");
        assertDenied(roster.create(null));
        assertDenied(roster.create(member));
        assertDenied(roster.invite(null, outsider, 20L));
        assertDenied(roster.invite(leader, null, 20L));
        assertDenied(roster.invite(leader, leader, 20L));
        assertDenied(roster.invite(leader, member, 20L));
        assertDenied(roster.invite(member, outsider, 20L));
        assertDenied(roster.accept(null, team.id(), 20L));
        assertDenied(roster.accept(outsider, null, 20L));
        assertDenied(roster.accept(outsider, unknownTeam, 20L));
        assertDenied(roster.accept(leader, team.id(), 20L));
        assertDenied(roster.manage(null, "disband", null));
        assertDenied(roster.manage(leader, null, null));
        assertDenied(roster.manage(leader, "teleport", member));
        assertDenied(roster.manage(leader, "kick", leader));
        assertDenied(roster.manage(leader, "kick", outsider));
        assertDenied(roster.manage(leader, "transfer", null));
        assertDenied(roster.manage(leader, "transfer", outsider));
        assertDenied(roster.manage(leader, "leave", null));
        assertDenied(roster.manage(member, "kick", leader));
        assertDenied(roster.manage(member, "transfer", leader));
        assertDenied(roster.manage(member, "disband", null));
        assertDenied(roster.bind(null, maid, leader, true));
        assertDenied(roster.bind(leader, null, leader, true));
        assertDenied(roster.bind(leader, maid, null, true));
        assertDenied(roster.unbind(leader, null));
        assertDenied(roster.group(leader, null, "dusk"));
        assertDenied(roster.group(leader, maid, null));
        assertDenied(roster.group(leader, maid, "Noon"));
        assertDenied(roster.formation(leader, null));
        assertDenied(roster.formation(leader, "wedge"));
        assertTrue(roster.select(null, "all", null, false).isEmpty());
        assertTrue(roster.select(leader, null, null, false).isEmpty());
        assertTrue(roster.select(leader, "everyone", null, false).isEmpty());
        assertTrue(roster.select(leader, "one", null, false).isEmpty());
        assertTrue(roster.select(leader, "one", outsider, false).isEmpty());
        assertFalse(roster.award(null, 1));
        assertFalse(roster.award(leader, 0));
        assertFalse(roster.award(leader, 3));
        assertFalse(roster.award(leader, 8));
        assertFalse(roster.reconcile(null, null));
        assertFalse(roster.restore(null));
        assertNull(roster.team(null));
        assertNull(roster.invitation(null, 20L));

        assertEquals(team.id(), roster.team(leader).id());
        assertEquals(Set.of(leader, member), Set.copyOf(roster.team(leader).players()));
        assertEquals(1, roster.team(leader).maids().size());
        assertEquals(maid, roster.team(leader).maids().get(0).id());
    }

    private static Team createTeam(Roster roster, UUID leader) {
        assertOk(roster.create(leader));
        Team team = roster.team(leader);
        assertNotNull(team);
        return team;
    }

    private static void join(Roster roster, UUID leader, UUID member, long now) {
        Team team = roster.team(leader);
        assertNotNull(team);
        assertOk(roster.invite(leader, member, now));
        assertOk(roster.accept(member, team.id(), now));
    }

    private static void bind(Roster roster, UUID owner, UUID maid, String group) {
        assertOk(roster.bind(owner, maid, owner, true));
        if (group != null) {
            assertOk(roster.group(owner, maid, group));
        }
    }

    private static Maid maid(Roster roster, UUID player, UUID maidId) {
        Team team = roster.team(player);
        assertNotNull(team);
        return team.maids().stream()
                .filter(candidate -> candidate.id().equals(maidId))
                .findFirst()
                .orElseThrow(() -> new AssertionError("maid not found: " + maidId));
    }

    private static Set<UUID> teamMaidIds(Roster roster, UUID player) {
        Team team = roster.team(player);
        assertNotNull(team);
        return team.maids().stream().map(Maid::id).collect(Collectors.toSet());
    }

    private static void assertSelection(Set<UUID> expected, List<UUID> actual) {
        assertNotNull(actual);
        assertEquals(expected.size(), actual.size(), "selector returned duplicate or missing entries");
        assertEquals(expected, Set.copyOf(actual));
    }

    private static void assertCorruptRestore(Team team) {
        Roster roster = new Roster();
        assertFalse(roster.restore(team));
        assertTrue(roster.teams().isEmpty());
    }

    private static void assertOk(String result) {
        assertEquals("ok", result);
    }

    private static void assertDenied(String result) {
        assertNotNull(result, "rejection must be a stable code");
        assertNotEquals("ok", result);
        assertFalse(result.isBlank());
        assertTrue(result.matches("[a-z][a-z0-9_]*"), "unexpected rejection code: " + result);
    }

    private static UUID uuid(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }
}
