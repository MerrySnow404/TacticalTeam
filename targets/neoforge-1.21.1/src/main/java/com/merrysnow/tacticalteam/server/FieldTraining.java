package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class FieldTraining {
    private record Line(String key, String speaker) {}
    private static final Map<UUID, Line> pending = new HashMap<>();

    private FieldTraining() {}

    static void open(ServerPlayer player) {
        if (!player.isHolding(TacticalTeamNeoForge121.TABLET.get()) || !player.isAlive()) return;
        ActionStats.count(player, com.merrysnow.tacticalteam.core.ActionStat.TABLET_OPEN);
        if (award(player, "open") && TeamData.get(player.getServer()).roster().team(player.getUUID()) == null) {
            pending.put(player.getUUID(), new Line("open", ""));
        }
    }

    static void completed(ServerPlayer player, String action, UUID target) {
        switch (action) {
            case "create", "accept" -> award(player, "team");
            case "mark", "pulse", "support" -> award(player, action);
            case "bind" -> {
                if (!award(player, "bind") || target == null) return;
                var maid = player.serverLevel().getEntity(target);
                if (maid != null) pending.put(player.getUUID(), new Line("bind", maid.getName().getString()));
            }
        }
    }

    static boolean award(ServerPlayer player, String step) {
        if (player.isSpectator()) return false;
        var id = ResourceLocation.fromNamespaceAndPath(TacticalTeamNeoForge121.MOD_ID, "field/" + step);
        var task = player.serverLevel().getServer().getAdvancements().get(id);
        return task != null && player.getAdvancements().award(task, "done");
    }

    static void describe(ServerPlayer player, CompoundTag packet) {
        Line line = pending.remove(player.getUUID());
        if (line == null || player.isSpectator()) return;
        packet.putString("lesson", line.key());
        packet.putString("speaker", line.speaker());
    }

    static void logout(UUID player) { pending.remove(player); }
    static void clear() { pending.clear(); }
}
