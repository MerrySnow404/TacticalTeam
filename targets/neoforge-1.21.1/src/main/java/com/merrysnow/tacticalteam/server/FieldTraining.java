package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class FieldTraining {
    private record Line(String key, String speaker) {}
    private static final Map<UUID, Line> pending = new HashMap<>();

    private FieldTraining() {}

    @SubscribeEvent public static void earned(AdvancementEvent.AdvancementEarnEvent event) {
        var id = event.getAdvancement().id();
        if (!id.getNamespace().equals(TacticalTeamNeoForge121.MOD_ID)
                || !(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;
        switch (id.getPath()) {
            case "field/root" -> {
                if (TeamData.get(player.getServer()).roster().team(player.getUUID()) == null)
                    pending.putIfAbsent(player.getUUID(), new Line("start", ""));
            }
            case "field/drone" -> pending.put(player.getUUID(), new Line("drone", ""));
        }
    }

    static void open(ServerPlayer player) {
        if (!player.isHolding(TacticalTeamNeoForge121.TABLET.get()) || !player.isAlive()) return;
        if (award(player, "open")) {
            var team = TeamData.get(player.getServer()).roster().team(player.getUUID());
            pending.put(player.getUUID(), new Line(team == null ? "open" : "map", ""));
        }
    }

    static void completed(ServerPlayer player, String action, UUID target) {
        String step = switch (action) {
            case "create", "accept" -> "team";
            case "bind", "mark", "pulse", "support" -> action;
            default -> null;
        };
        if (step == null || !award(player, step)) return;
        String speaker = "";
        if (step.equals("bind") && target != null) {
            var maid = player.serverLevel().getEntity(target);
            if (maid != null) speaker = maid.getName().getString();
        }
        pending.put(player.getUUID(), new Line(step, speaker));
    }

    static boolean award(ServerPlayer player, String step) {
        if (player.isSpectator()) return false;
        var id = ResourceLocation.fromNamespaceAndPath(TacticalTeamNeoForge121.MOD_ID, "field/" + step);
        var task = player.serverLevel().getServer().getAdvancements().get(id);
        return task != null && player.getAdvancements().award(task, "done");
    }

    static void arrived(ServerPlayer owner, String name) {
        if (award(owner, "arrive")) pending.put(owner.getUUID(), new Line("arrive", name));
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
