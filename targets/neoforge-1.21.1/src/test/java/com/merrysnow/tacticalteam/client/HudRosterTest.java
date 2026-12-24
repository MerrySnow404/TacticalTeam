package com.merrysnow.tacticalteam.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class HudRosterTest {
    private final CompoundTag state = new CompoundTag();
    private final ListTag players = new ListTag();
    private final ListTag maids = new ListTag();
    private final ListTag down = new ListTag();

    HudRosterTest() {
        state.putString("self", "self");
        state.putLong("now", 100);
        state.put("players", players);
        state.put("maids", maids);
        state.put("down", down);
        add(players, "self");
    }

    private CompoundTag add(ListTag group, String id) {
        var member = new CompoundTag();
        member.putString("id", id);
        member.putBoolean("same", true);
        member.putBoolean("online", true);
        group.add(member);
        return member;
    }

    private HudRoster compact() {
        return HudRoster.from(state, new Vec3(100, 50, -200), true, true, java.util.Set.of());
    }

    @Test
    void routineMaidsDoNotOccupyTheHudButActiveCrewStillHasDetails() {
        add(maids, "one").putString("status", "hold");
        var maid = add(maids, "two");
        maid.putString("status", "follow");
        assertTrue(compact().alerts().isEmpty());
        assertTrue(compact().members().isEmpty());
        assertTrue(HudRoster.from(state, Vec3.ZERO, false, true, java.util.Set.of()).members().isEmpty());
        maid.putString("duty", "armed");
        assertEquals(1, HudRoster.from(state, Vec3.ZERO, false, true, java.util.Set.of()).members().size());
    }

    @Test
    void damageIsTransientAndDoesNotReplayAfterRecoveryOrDimensionChange() {
        var tracker = new HudInjuries();
        var maid = add(maids, "one");
        maid.putFloat("max", 20);
        maid.putFloat("hp", 18);
        assertTrue(tracker.update(state).isEmpty());
        maid.putFloat("hp", 12);
        assertEquals("受伤 · 12 HP", HudRoster.from(state, Vec3.ZERO, false, true, tracker.update(state)).alerts().getFirst().detail());
        state.putLong("now", 159);
        assertTrue(tracker.update(state).contains("one"));
        state.putLong("now", 160);
        assertTrue(tracker.update(state).isEmpty());
        maid.putFloat("hp", 10);
        assertTrue(tracker.update(state).contains("one"));
        add(down, "one");
        assertTrue(tracker.update(state).isEmpty());
        down.clear();
        maid.putBoolean("same", false);
        assertTrue(tracker.update(state).isEmpty());
        maid.putBoolean("same", true);
        maid.putFloat("hp", 5);
        assertTrue(tracker.update(state).isEmpty());
    }

    @Test
    void onlyOnlineTeammatesHaveRowsAndOnlyLocalDimensionHasDistance() {
        var other = add(players, "other");
        other.putDouble("x", 103);
        other.putDouble("y", 54);
        other.putDouble("z", -188);
        add(players, "away").putBoolean("same", false);
        add(players, "absent").putBoolean("online", false);
        var rows = compact().members();
        assertEquals(2, rows.size());
        assertEquals("13 m", rows.getFirst().detail());
        assertEquals("不同维度", rows.getLast().detail());
    }

    @Test
    void downTakesPriorityAndClearsOnRecovery() {
        add(maids, "one").putString("status", "stuck");
        var maid = add(maids, "two");
        maid.putString("status", "stuck");
        var casualty = add(down, "two");
        casualty.putLong("until", 201);
        assertEquals(2, compact().alerts().size());
        assertEquals("+ 等待救援 · 6s", compact().alerts().getFirst().detail());
        casualty.putString("helper", "self");
        casualty.putInt("progress", 30);
        assertEquals("+ 救援 50% · 6s", compact().alerts().getFirst().detail());
        down.clear();
        maid.putString("status", "follow");
        assertEquals(1, compact().alerts().size());
        assertEquals("! 受阻", compact().alerts().getFirst().detail());
    }

    @Test
    void downedPlayerNeverDuplicatedAndSelfStillGetsRescueTimer() {
        add(players, "other");
        add(down, "other");
        add(down, "self");
        assertTrue(compact().members().isEmpty());
        assertEquals(2, compact().alerts().size());
    }
}
