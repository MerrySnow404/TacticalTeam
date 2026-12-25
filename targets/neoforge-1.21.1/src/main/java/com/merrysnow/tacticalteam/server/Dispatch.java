package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.net.TeamWire;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class Dispatch {
    private static final Set<String> MOVEMENT_ACTIONS = Set.of("go", "hold", "regroup", "guard", "cancel_move");
    private static final Set<String> MARKER_ACTIONS = Set.of("mark", "unmark");
    private static final Set<String> SIGNAL_ACTIONS = Set.of("assign", "ready", "unready", "cancel", "pulse");
    private static final int SNAPSHOT_INTERVAL = 10;
    private static final int RATE_WINDOW = 20;
    private static final int RATE_LIMIT = 12;

    private static final Map<UUID, Feedback> FEEDBACK = new HashMap<>();
    private static final Map<UUID, Window> WINDOWS = new HashMap<>();
    private static MinecraftServer boundServer;
    private static long sequence;

    private Dispatch() {
    }

    public static void handle(ServerPlayer player, String action, UUID target, String value) {
        if (player == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        if (!server.isSameThread()) {
            server.execute(() -> handle(player, action, target, value));
            return;
        }
        bindServer(server);
        if (server.getPlayerList().getPlayer(player.getUUID()) != player) {
            return;
        }
        if ("wheel_open".equals(action)) {
            TeamData.get(server).stats().wheel(player, server.getTickCount());
            return;
        }
        if ("cease".equals(action) || "cease_all".equals(action)) {
            String result = player.isSpectator() ? "spectator" : GunnerDuty.apply(player, action, target, value);
            Feedback feedback = new Feedback(action, result, ++sequence);
            FEEDBACK.put(player.getUUID(), feedback);
            push(player, feedback);
            return;
        }
        if (Downed.isDown(server, player.getUUID()) && !"refresh".equals(action)) {
            Feedback rejected = new Feedback(label(action), "downed", ++sequence);
            FEEDBACK.put(player.getUUID(), rejected);
            push(player, rejected);
            return;
        }

        Window window = WINDOWS.computeIfAbsent(player.getUUID(), id -> new Window(server.getTickCount()));
        if (!window.take(server.getTickCount())) {
            if (window.markNotified()) {
                Feedback rejected = new Feedback(label(action), "rate_limited", ++sequence);
                FEEDBACK.put(player.getUUID(), rejected);
                push(player, rejected);
            }
            return;
        }
        if (SpectatorPolicy.rejects(player.isSpectator(), action)) {
            Feedback rejected = new Feedback(label(action), "spectator", ++sequence);
            FEEDBACK.put(player.getUUID(), rejected);
            push(player, rejected);
            return;
        }

        if ("tablet_open".equals(action)) {
            FieldTraining.open(player);
            refresh(player);
            return;
        }
        String result;
        if ("refresh".equals(action)) {
            result = "ok";
        } else if ("crew_role".equals(action) || "engage".equals(action)) {
            result = GunnerDuty.apply(player, action, target, value);
        } else if ("rescue".equals(action)) {
            result = Aid.apply(player, target);
        } else if ("support".equals(action)) {
            result = Progress.apply(player, value, null);
        } else if ("chatter".equals(action)) {
            result = chatter(player);
        } else if (action != null && MARKER_ACTIONS.contains(action)) {
            result = Markers.apply(player, action, target, value);
        } else if (action != null && SIGNAL_ACTIONS.contains(action)) {
            result = Signals.apply(player, action, target, value);
        } else if ("survey".equals(action) || "survey_stop".equals(action)) {
            result = "survey".equals(action) && ReconDrone.camera(player) != null ? "already_active" : Survey.apply(player, action);
        } else if (action != null && MOVEMENT_ACTIONS.contains(action)) {
            long now = server.overworld().getGameTime();
            if (window.coolingDown(action, now)) {
                result = "guard_cooldown";
            } else if ("go".equals(action) && (ReconDrone.camera(player) != null || surveyActive(player, server))) {
                result = "survey_active";
            } else {
                result = Orders.apply(player, action, target, value);
                window.record(action, result, now);
            }
            if (!"ok".equals(result)) Comms.report(player, com.merrysnow.tacticalteam.core.RadioCue.FAILED);
        } else {
            result = RosterActions.apply(player, action, target, value);
        }
        if ("ok".equals(result)) {
            ActionStats.completed(player, action, value);
            FieldTraining.completed(player, action, target);
        }
        Feedback feedback = new Feedback(label(action), result == null ? "error" : result, ++sequence);
        FEEDBACK.put(player.getUUID(), feedback);
        push(player, feedback);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        bindServer(server);
        Downed.tick(server);
        Aid.tick(server);
        Orders.tick(server);
        GunnerDuty.tick(server);
        Survey.tick(server);
        Markers.tick(server);
        Signals.tick(server);
        Comms.tick(server);
        Progress.tick(server);
        TeamData.get(server).stats().tick(server);
        if (server.getTickCount() % SNAPSHOT_INTERVAL != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            push(player, FEEDBACK.get(player.getUUID()));
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (event == null || event.getEntity() == null || event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getNewDamage() > 0.0F)) {
            return;
        }
        CombatWatch.damage(event.getEntity(), event.getSource().getEntity());
        Aid.onHelperDamaged(event.getEntity());
        TeamData.get(event.getEntity().getServer()).stats().damage(event.getEntity(), event.getSource(), event.getNewDamage());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FEEDBACK.remove(player.getUUID());
            WINDOWS.remove(player.getUUID());
            FieldTraining.logout(player.getUUID());
            TeamData.get(player.serverLevel().getServer()).stats().logout(player.getUUID());
            GunnerDuty.invalidate(player);
            Aid.onLogout(player);
        }
    }

    @SubscribeEvent
    public static void onReload(net.neoforged.neoforge.event.OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) GunnerDuty.retireAll();
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        clear();
    }

    static void refresh(ServerPlayer player) {
        push(player, FEEDBACK.get(player.getUUID()));
    }

    private static void push(ServerPlayer player, Feedback feedback) {
        CompoundTag snapshot = Snapshot.build(player);
        if (snapshot == null) {
            return;
        }
        CompoundTag packet = snapshot.copy();
        Window window = WINDOWS.get(player.getUUID());
        if (window != null && window.coolingDown("guard", packet.getLong("now"))) {
            packet.putLong("guardUntil", window.guardUntil);
        }
        if (window != null && window.count >= RATE_LIMIT) {
            int left = window.start + RATE_WINDOW - player.serverLevel().getServer().getTickCount();
            if (left > 0) packet.putLong("commandUntil", packet.getLong("now") + left);
        }
        Markers.describe(player, packet);
        Survey.describe(player, packet);
        Signals.describe(player, packet);
        Aid.describe(player, packet);
        Comms.describe(player, packet);
        FieldTraining.describe(player, packet);
        TeamData.get(player.serverLevel().getServer()).stats().describe(player.getUUID(), packet);
        if (feedback != null) {
            packet.putString("result", feedback.result());
            packet.putString("action", feedback.action());
            packet.putLong("seq", feedback.seq());
        }
        TeamWire.push(player, packet);
    }

    private static void bindServer(MinecraftServer server) {
        if (boundServer != server) {
            FEEDBACK.clear();
            WINDOWS.clear();
            Markers.clear();
            Survey.clear();
            Signals.clear();
            Aid.clear();
            Comms.clear();
            Progress.clear();
            GunnerDuty.clear();
            sequence = 0L;
            boundServer = server;
        }
    }

    private static void clear() {
        boundServer = null;
        FieldTraining.clear();
        sequence = 0L;
        FEEDBACK.clear();
        WINDOWS.clear();
        Markers.clear();
        Survey.clear();
        Signals.clear();
        Aid.clear();
        Comms.clear();
        Progress.clear();
        GunnerDuty.clear();
    }

    private static boolean surveyActive(ServerPlayer player, MinecraftServer server) {
        CompoundTag probe = new CompoundTag();
        Survey.describe(player, probe);
        return probe.getLong("surveyUntil") > server.overworld().getGameTime();
    }

    private static String chatter(ServerPlayer player) {
        Comms.say(player.getServer(), player.getUUID(), "chatter", null);
        return "ok";
    }

    private static String label(String action) {
        return action == null ? "" : action;
    }

    private record Feedback(String action, String result, long seq) {
    }

    static final class Window {
        private long guardUntil;
        private int start;
        private int count;
        private boolean notified;

        Window(int start) {
            this.start = start;
        }

        void record(String action, String result, long now) {
            if ("guard".equals(action) && "ok".equals(result)) guardUntil = now + 10L;
        }

        boolean coolingDown(String action, long now) {
            return "guard".equals(action) && now < guardUntil;
        }

        boolean take(int tick) {
            if (tick < this.start || tick - this.start >= RATE_WINDOW) {
                this.start = tick;
                this.count = 0;
                this.notified = false;
            }
            if (this.count >= RATE_LIMIT) {
                return false;
            }
            this.count++;
            return true;
        }

        private boolean markNotified() {
            if (this.notified) {
                return false;
            }
            this.notified = true;
            return true;
        }
    }
}

final class SpectatorPolicy {
    private SpectatorPolicy() {
    }

    static boolean rejects(boolean spectator, String action) {
        return spectator && !"refresh".equals(action);
    }
}
