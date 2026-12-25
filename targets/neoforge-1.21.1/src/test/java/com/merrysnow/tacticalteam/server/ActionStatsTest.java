package com.merrysnow.tacticalteam.server;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static com.merrysnow.tacticalteam.core.ActionStat.*;
import static org.junit.jupiter.api.Assertions.*;

class ActionStatsTest {
    private final TeamData data = new TeamData();
    private final ActionStats stats = data.stats();
    private final UUID player = UUID.randomUUID(), maid = UUID.randomUUID(), peer = UUID.randomUUID();
    private final UUID team = UUID.randomUUID(), victim = UUID.randomUUID();

    private CompoundTag read(UUID id) {
        CompoundTag packet = new CompoundTag();
        stats.describe(id, packet);
        return packet.getCompound("operations");
    }

    @Test void personalTotalsAreSavedAndSnapshotIsIndependent() {
        stats.record(player, WHEEL_OPEN, 2);
        stats.record(player, WHEEL_OPEN, 3);
        var sent = read(player);
        assertEquals(5, sent.getLong("WHEEL_OPEN"));
        sent.remove("WHEEL_OPEN");
        stats.logout(player);
        assertTrue(read(peer).isEmpty());
        assertEquals(5, data.save(new CompoundTag(), null).getCompound("extra").getCompound("operations")
                .getCompound(player.toString()).getLong("WHEEL_OPEN"));
    }

    @Test void retiredCountersStayInOldSavesButAreNotSent() {
        stats.record(player, BIND, 3);
        var stored = data.extra().getCompound("operations").getCompound(player.toString());
        stored.putLong("INVITE", 2);
        stored.putLong("ACCEPT", 1);
        var snapshot = read(player);
        assertEquals(1, snapshot.size());
        assertEquals(3, snapshot.getLong("BIND"));
        assertEquals(2, stored.getLong("INVITE"));
        assertEquals(1, stored.getLong("ACCEPT"));
    }

    @Test void pairsRequireDistinctAttackersSameSquadAndTargetInsideWindow() {
        stats.pair(team, victim, player, player, 0);
        stats.pair(team, victim, player, player, 1);
        stats.pair(team, UUID.randomUUID(), peer, peer, 2);
        stats.pair(UUID.randomUUID(), victim, peer, peer, 3);
        stats.pair(team, victim, maid, player, 102);
        assertTrue(read(player).isEmpty());
        stats.pair(team, victim, player, player, 202);
        stats.pair(team, victim, peer, peer, 203);
        assertEquals(1, read(player).getLong("CO_ATTACK"));
        assertTrue(read(peer).isEmpty());
        stats.pair(team, victim, maid, player, 204);
        assertEquals(2, read(player).getLong("CO_ATTACK"));
        assertEquals(1, read(peer).getLong("CO_ATTACK"));
    }
}
