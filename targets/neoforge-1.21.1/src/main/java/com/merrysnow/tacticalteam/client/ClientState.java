package com.merrysnow.tacticalteam.client;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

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

    public static void radio(CompoundTag packet) {
        SquadRadio.accept(packet);
    }

    public static void clear() {
        SquadRadio.clear();
        latest = new CompoundTag();
    }
}
