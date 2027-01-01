package com.merrysnow.tacticalteam.client;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class ClientState {
    private static volatile CompoundTag latest = new CompoundTag();

    private ClientState() {
    }

    public static void accept(CompoundTag snapshot) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.isSameThread()) {
            minecraft.execute(() -> accept(snapshot.copy()));
            return;
        }
        latest = snapshot.copy();
        radio(snapshot);
        if (snapshot.contains("lesson")) FieldDialogue.show(snapshot);
    }

    public static CompoundTag state() {
        return latest.copy();
    }

    public static boolean isDown(String id, long now) {
        return isDown(latest, id, now);
    }

    static boolean isDown(CompoundTag snapshot, String id, long now) {
        if (!(snapshot.get("down") instanceof ListTag down)) return false;
        for (Tag tag : down) {
            if (tag instanceof CompoundTag row && id.equals(row.getString("id"))) {
                return row.getLong("until") > now;
            }
        }
        return false;
    }

    public static void radio(CompoundTag packet) {
        SquadRadio.accept(packet);
    }

    public static void clear() {
        SquadRadio.clear();
        latest = new CompoundTag();
    }
}
