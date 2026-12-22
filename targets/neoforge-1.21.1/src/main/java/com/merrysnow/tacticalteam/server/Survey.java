package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.core.Roster;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class Survey {
    private static final Object LOCK = new Object();
    private static final Map<UUID, Session> ACTIVE = new HashMap<>();
    private static final String PREFIX = "survey.";
    private static final String OK = "ok";
    private static final long SURVEY_TICKS = 400L;
    private static final long COOLDOWN_TICKS = 1200L;
    private static final double MAX_HEIGHT = 12.0D;
    private static final double MIN_HEIGHT = 1.0D;
    private static final double CLEARANCE = 0.5D;
    private static final double VIEW_RANGE = 32.0D;
    private static MinecraftServer boundServer;

    private Survey() {
    }

    public static String apply(ServerPlayer player, String action) {
        if (player == null) {
            return "invalid_actor";
        }
        if (action == null) {
            return "invalid_action";
        }
        MinecraftServer server = player.serverLevel().getServer();
        if (server == null) {
            return "invalid_server";
        }
        String normalized = action.toLowerCase(Locale.ROOT);
        boolean start = "survey".equals(normalized);
        boolean stop = "survey_stop".equals(normalized);
        if (!start && !stop) {
            return "invalid_action";
        }
        synchronized (LOCK) {
            bind(server);
            TeamData data = TeamData.get(server);
            long now = now(server);
            if (stop) {
                if (ACTIVE.remove(player.getUUID()) != null) {
                    saveCooldown(data, player.getUUID(), now + COOLDOWN_TICKS);
                }
                return OK;
            }
            return start(player, server, data, now);
        }
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        synchronized (LOCK) {
            bind(server);
            if (ACTIVE.isEmpty()) {
                return;
            }
            TeamData data = TeamData.get(server);
            Roster roster = data.roster();
            long now = now(server);
            Iterator<Map.Entry<UUID, Session>> iterator = ACTIVE.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<UUID, Session> entry = iterator.next();
                UUID id = entry.getKey();
                Session session = entry.getValue();
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                boolean end = player == null || player.isRemoved();
                if (!end) {
                    Roster.Team team = roster.team(id);
                    end = team == null || !team.id().equals(session.teamId)
                            || now >= session.until
                            || player.isSpectator()
                            || !player.isAlive()
                            || player.isPassenger()
                            || Downed.isDown(server, id)
                            || !session.dimension.equals(dimension(player.serverLevel()));
                }
                if (!end) {
                    double height = viewpointHeight(player);
                    if (height < MIN_HEIGHT) {
                        end = true;
                    } else {
                        session.height = height;
                    }
                }
                if (end) {
                    iterator.remove();
                    saveCooldown(data, id, now + COOLDOWN_TICKS);
                }
            }
        }
    }

    public static void describe(ServerPlayer player, CompoundTag root) {
        if (player == null || root == null) {
            return;
        }
        long until = 0L;
        long cooldown = 0L;
        double height = 0.0D;
        String dimension = "";
        MinecraftServer server = player.serverLevel().getServer();
        if (server != null) {
            synchronized (LOCK) {
                bind(server);
                TeamData data = TeamData.get(server);
                long now = now(server);
                Session session = ACTIVE.get(player.getUUID());
                if (session != null && active(player, server, session, now)) {
                    double current = viewpointHeight(player);
                    if (current >= MIN_HEIGHT) {
                        session.height = current;
                        until = session.until;
                        height = current;
                        dimension = session.dimension;
                    }
                }
                cooldown = cooldown(data, player.getUUID());
            }
        }
        root.putLong("surveyUntil", until);
        root.putLong("surveyCooldown", cooldown);
        root.putDouble("surveyHeight", height);
        root.putString("surveyDimension", dimension);
    }

    public static void clear() {
        synchronized (LOCK) {
            ACTIVE.clear();
            boundServer = null;
        }
    }

    public static Vec3 eye(ServerPlayer player) {
        if (player == null) {
            return Vec3.ZERO;
        }
        Vec3 base = player.getEyePosition();
        MinecraftServer server = player.serverLevel().getServer();
        if (server == null) {
            return base;
        }
        synchronized (LOCK) {
            bind(server);
            Session session = ACTIVE.get(player.getUUID());
            if (session == null || !active(player, server, session, now(server))) {
                return base;
            }
            double height = viewpointHeight(player);
            if (height < MIN_HEIGHT) {
                return base;
            }
            session.height = height;
            return base.add(0.0D, height, 0.0D);
        }
    }

    public static double range(ServerPlayer player) {
        if (player == null) {
            return 0.0D;
        }
        MinecraftServer server = player.serverLevel().getServer();
        if (server == null) {
            return 0.0D;
        }
        synchronized (LOCK) {
            bind(server);
            Session session = ACTIVE.get(player.getUUID());
            if (session == null || !active(player, server, session, now(server))) {
                return 0.0D;
            }
            Vec3 base = player.getEyePosition();
            double height = viewpointHeight(player);
            if (height < MIN_HEIGHT) {
                return 0.0D;
            }
            session.height = height;
            Vec3 from = base.add(0.0D, height, 0.0D);
            Vec3 view = player.getViewVector(1.0F);
            if (view.lengthSqr() < 1.0E-6D) {
                return VIEW_RANGE;
            }
            Vec3 direction = view.normalize();
            Vec3 offset = from.subtract(base);
            double b = offset.dot(direction);
            double c = offset.lengthSqr() - VIEW_RANGE * VIEW_RANGE;
            double discriminant = b * b - c;
            if (discriminant < 0.0D) {
                return 0.0D;
            }
            double distance = -b + Math.sqrt(discriminant);
            return distance > 0.0D ? distance : 0.0D;
        }
    }

    private static String start(ServerPlayer player, MinecraftServer server, TeamData data, long now) {
        UUID id = player.getUUID();
        Roster.Team team = data.roster().team(id);
        if (team == null) {
            return "not_in_team";
        }
        if (player.isSpectator()) {
            return "spectator";
        }
        if (Downed.isDown(server, id)) {
            return "downed";
        }
        if (!player.isAlive()) {
            return "not_alive";
        }
        if (player.isPassenger()) {
            return "riding";
        }
        Session existing = ACTIVE.get(id);
        if (existing != null) {
            if (active(player, server, existing, now)) {
                return "already_active";
            }
            ACTIVE.remove(id);
        }
        if (now < cooldown(data, id)) {
            return "cooldown";
        }
        double height = viewpointHeight(player);
        if (height < MIN_HEIGHT) {
            return "blocked";
        }
        long until = now + SURVEY_TICKS;
        ACTIVE.put(id, new Session(team.id(), dimension(player.serverLevel()), until, height));
        saveCooldown(data, id, until + COOLDOWN_TICKS);
        return OK;
    }

    private static boolean active(ServerPlayer player, MinecraftServer server, Session session, long now) {
        if (server == null || session == null || now >= session.until
                || player.isRemoved() || !player.isAlive() || player.isSpectator() || player.isPassenger()) {
            return false;
        }
        if (!session.dimension.equals(dimension(player.serverLevel()))) {
            return false;
        }
        TeamData data = TeamData.get(server);
        Roster.Team team = data.roster().team(player.getUUID());
        if (team == null || !team.id().equals(session.teamId)) {
            return false;
        }
        return !Downed.isDown(server, player.getUUID());
    }

    private static double viewpointHeight(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        if (!Double.isFinite(eye.x) || !Double.isFinite(eye.y) || !Double.isFinite(eye.z)) {
            return 0.0D;
        }
        BlockPos column = BlockPos.containing(eye);
        if (!level.hasChunkAt(column)) {
            return 0.0D;
        }
        double top = Math.min(eye.y + MAX_HEIGHT, level.getMaxBuildHeight() - CLEARANCE);
        if (top - eye.y < MIN_HEIGHT) {
            return 0.0D;
        }
        Vec3 end = new Vec3(eye.x, top, eye.z);
        int minY = (int) Math.floor(eye.y);
        int maxY = (int) Math.floor(top);
        for (int y = minY; y <= maxY; y++) {
            BlockPos pos = new BlockPos(column.getX(), y, column.getZ());
            if (!level.hasChunkAt(pos)) {
                return 0.0D;
            }
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            VoxelShape shape = state.getCollisionShape(level, pos);
            if (shape.isEmpty()) {
                continue;
            }
            BlockHitResult hit = shape.clip(eye, end, pos);
            if (hit != null) {
                return clampHeight(hit.getLocation().y - eye.y - CLEARANCE);
            }
        }
        return clampHeight(top - eye.y);
    }

    private static double clampHeight(double height) {
        return Math.max(0.0D, Math.min(MAX_HEIGHT, height));
    }

    private static long cooldown(TeamData data, UUID id) {
        return data.extra().getCompound(PREFIX + id).getLong("cooldown");
    }

    private static void saveCooldown(TeamData data, UUID id, long cooldown) {
        CompoundTag entry = new CompoundTag();
        entry.putLong("cooldown", cooldown);
        data.extra().put(PREFIX + id, entry);
        data.setDirty();
    }

    private static void bind(MinecraftServer server) {
        if (boundServer != server) {
            ACTIVE.clear();
            boundServer = server;
        }
    }

    private static long now(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    private static String dimension(ServerLevel level) {
        return level.dimension().location().toString();
    }

    private static final class Session {
        private final UUID teamId;
        private final String dimension;
        private final long until;
        private double height;

        private Session(UUID teamId, String dimension, long until, double height) {
            this.teamId = teamId;
            this.dimension = dimension;
            this.until = until;
            this.height = height;
        }
    }
}
