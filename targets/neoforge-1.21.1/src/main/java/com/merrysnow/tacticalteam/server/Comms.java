package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.core.Roster;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class Comms {
    private static final Object LOCK = new Object();
    private static final Map<UUID, Channel> TEAMS = new LinkedHashMap<>();
    private static final Map<String, Integer> PRIORITIES = Map.of(
            "down", 3,
            "rescue", 3,
            "failed", 3,
            "confirm", 2,
            "arrived", 2,
            "chatter", 1);
    private static final int DEDUPE_TICKS = 100;
    private static final int LIFETIME_TICKS = 100;
    private static final int CHATTER_INTERVAL = 1200;
    private static final int MAX_ENTRIES = 8;
    private static final int MAX_TEXT = 48;
    private static MinecraftServer boundServer;

    private Comms() {
    }

    public static void say(MinecraftServer server, UUID actor, String category, String text) {
        if (server == null || actor == null) {
            return;
        }
        if (!server.isSameThread()) {
            server.execute(() -> say(server, actor, category, text));
            return;
        }
        String type = category(category);
        if (type.isEmpty()) {
            return;
        }
        String message = "chatter".equals(type) ? "" : clean(text);
        if (message.isEmpty()) {
            message = "tt.comm." + type;
        }

        synchronized (LOCK) {
            bind(server);
            long now = now(server);
            UUID teamId = team(TeamData.get(server).roster(), actor);
            if (teamId == null) {
                return;
            }
            Channel channel = TEAMS.computeIfAbsent(teamId, ignored -> new Channel());
            channel.prune(now);
            String key = type + ":" + message;
            Long until = channel.recent.get(key);
            if (until != null && now < until) {
                channel.suppressed++;
                return;
            }
            channel.recent.put(key, now + DEDUPE_TICKS);
            channel.entries.add(new Line(actor, type, message, now + LIFETIME_TICKS, PRIORITIES.get(type),
                    ++channel.seq));
            channel.trim();
        }
    }

    public static void describe(ServerPlayer viewer, CompoundTag root) {
        if (viewer == null || root == null) {
            return;
        }
        MinecraftServer server = viewer.getServer();
        if (server == null) {
            return;
        }
        synchronized (LOCK) {
            bind(server);
            long now = now(server);
            ListTag rows = new ListTag();
            Roster.Team team = TeamData.get(server).roster().team(viewer.getUUID());
            Channel channel = team == null ? null : TEAMS.get(team.id());
            if (channel != null) {
                channel.prune(now);
                root.putLong("commSuppressed", channel.suppressed);
                List<Line> visible = new ArrayList<>(channel.entries);
                visible.sort((left, right) -> {
                    int byPriority = Integer.compare(right.priority(), left.priority());
                    return byPriority != 0 ? byPriority : Long.compare(right.seq(), left.seq());
                });
                for (int index = 0; index < visible.size() && index < MAX_ENTRIES; index++) {
                    Line line = visible.get(index);
                    CompoundTag row = new CompoundTag();
                    row.putString("category", line.category());
                    row.putString("text", line.text());
                    row.putLong("until", line.until());
                    row.putInt("priority", line.priority());
                    row.putString("actor", line.actor().toString());
                    row.putLong("seq", line.seq());
                    rows.add(row);
                }
            }
            root.put("comm", rows);
        }
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        synchronized (LOCK) {
            bind(server);
            long now = now(server);
            Roster roster = TeamData.get(server).roster();
            Set<UUID> living = new HashSet<>();
            for (Roster.Team team : roster.teams()) {
                living.add(team.id());
            }
            Iterator<Map.Entry<UUID, Channel>> entries = TEAMS.entrySet().iterator();
            while (entries.hasNext()) {
                Map.Entry<UUID, Channel> entry = entries.next();
                if (!living.contains(entry.getKey())) {
                    entries.remove();
                    continue;
                }
                entry.getValue().prune(now);
            }
            int tick = server.getTickCount();
            for (Roster.Team team : roster.teams()) {
                if (Math.floorMod(tick, CHATTER_INTERVAL) != Math.floorMod(team.id().hashCode(), CHATTER_INTERVAL)) {
                    continue;
                }
                chatter(server, team, now);
            }
        }
    }

    private static void chatter(MinecraftServer server, Roster.Team team, long now) {
        if (team.maids().isEmpty()) {
            return;
        }
        ServerPlayer leader = server.getPlayerList().getPlayer(team.leader());
        ServerPlayer actor = leader;
        if (actor != null) {
            if (actor.isShiftKeyDown()) {
                return;
            }
        } else {
            for (UUID id : team.players()) {
                actor = server.getPlayerList().getPlayer(id);
                if (actor != null) {
                    break;
                }
            }
        }
        if (actor == null) {
            return;
        }
        Channel channel = TEAMS.get(team.id());
        if (channel != null) {
            channel.prune(now);
            if (!channel.entries.isEmpty()) {
                return;
            }
        }
        say(server, actor.getUUID(), "chatter", null);
    }

    public static void clear() {
        synchronized (LOCK) {
            TEAMS.clear();
            boundServer = null;
        }
    }

    private static String category(String raw) {
        if (raw == null) {
            return "";
        }
        String normalized = raw.strip().toLowerCase(Locale.ROOT);
        return PRIORITIES.containsKey(normalized) ? normalized : "";
    }

    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.strip();
        StringBuilder out = new StringBuilder(Math.min(trimmed.length(), MAX_TEXT));
        for (int index = 0; index < trimmed.length(); ) {
            int code = trimmed.codePointAt(index);
            int width = Character.charCount(code);
            if (out.length() + width > MAX_TEXT) {
                break;
            }
            if (!Character.isISOControl(code) && code != 0x00A7) {
                out.appendCodePoint(code);
            }
            index += width;
        }
        return out.toString();
    }

    private static UUID team(Roster roster, UUID actor) {
        Roster.Team direct = roster.team(actor);
        if (direct != null) {
            return direct.id();
        }
        for (Roster.Team team : roster.teams()) {
            for (Roster.Maid maid : team.maids()) {
                if (maid.id().equals(actor)) {
                    return team.id();
                }
            }
        }
        return null;
    }

    private static void bind(MinecraftServer server) {
        if (boundServer != server) {
            TEAMS.clear();
            boundServer = server;
        }
    }

    private static long now(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    private record Line(UUID actor, String category, String text, long until, int priority, long seq) {
    }

    private static final class Channel {
        private final List<Line> entries = new ArrayList<>();
        private final Map<String, Long> recent = new HashMap<>();
        private long seq;
        private long suppressed;

        private void prune(long now) {
            this.entries.removeIf(line -> line.until() <= now);
            this.recent.entrySet().removeIf(entry -> entry.getValue() <= now);
        }

        private void trim() {
            while (this.entries.size() > MAX_ENTRIES) {
                Line worst = this.entries.get(0);
                for (Line line : this.entries) {
                    if (line.priority() < worst.priority()
                            || (line.priority() == worst.priority() && line.seq() < worst.seq())) {
                        worst = line;
                    }
                }
                this.entries.remove(worst);
            }
        }
    }
}
