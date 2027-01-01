package com.merrysnow.tacticalteam.client;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

class DownedPoseTest {
    private final CompoundTag snapshot = new CompoundTag();
    private final ListTag down = new ListTag();

    private void down(String id, long until) {
        var row = new CompoundTag();
        row.putString("id", id);
        row.putLong("until", until);
        down.add(row);
        snapshot.put("down", down);
    }

    @Test
    void onlyListedCasualtiesLieDownUntilTheirOwnDeadline() {
        down("player", 110);
        down("maid", 120);
        assertTrue(ClientState.isDown(snapshot, "player", 109));
        assertFalse(ClientState.isDown(snapshot, "player", 110));
        assertTrue(ClientState.isDown(snapshot, "maid", 110));
        assertFalse(ClientState.isDown(snapshot, "other", 110));
        assertFalse(ClientState.isDown(snapshot, "maid", 121));
    }

    @Test
    void reviveOrLeavingTheTeamClearsThePoseBeforeExpiry() {
        down("maid", 120);
        assertTrue(ClientState.isDown(snapshot, "maid", 101));
        down.clear();
        assertFalse(ClientState.isDown(snapshot, "maid", 102));
        assertFalse(ClientState.isDown(new CompoundTag(), "maid", 102));
    }
}
