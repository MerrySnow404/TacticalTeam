package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class Snapshot {
    private static final int MAX_PLAYERS = 4;
    private static final int MAX_MAIDS_PER_PLAYER = 3;
    private static final int MAX_CANDIDATES = 32;
    private static final double NEARBY_RANGE_SQR = 64.0D;

    private Snapshot() {
    }

    public static CompoundTag build(ServerPlayer viewer) {
        CompoundTag root = new CompoundTag();
        if (viewer == null) {
            return root;
        }
        MinecraftServer server = viewer.serverLevel().getServer();
        if (server == null) {
            return root;
        }

        Roster roster = TeamData.get(server).roster();
        long now = server.overworld().getGameTime();
        Roster.Team team = roster.team(viewer.getUUID());
        Roster.Invite invite = roster.invitation(viewer.getUUID(), now);

        root.putLong("now", now);
        root.putBoolean("crewEnabled", GunnerDuty.enabled());
        root.putString("self", viewer.getUUID().toString());
        root.putString("team", team == null ? "" : team.id().toString());
        root.putString("leader", team == null ? "" : team.leader().toString());
        root.putString("invite", invite == null ? "" : invite.team().toString());
        root.putLong("until", invite == null ? 0L : invite.until());
        root.putInt("badges", team == null ? 0 : team.badges());
        root.putString("formation", team == null || team.formation() == null ? "" : team.formation());

        ListTag players = new ListTag();
        ListTag maids = new ListTag();
        ListTag nearby = new ListTag();
        ListTag candidates = new ListTag();
        if (team != null) {
            for (UUID id : team.players()) {
                players.add(playerRow(server, viewer, id));
            }

            Set<UUID> bound = new HashSet<>();
            int owned = 0;
            for (Roster.Maid maid : team.maids()) {
                bound.add(maid.id());
                if (maid.owner().equals(viewer.getUUID())) {
                    owned++;
                }
            }
            for (Roster.Maid maid : team.maids()) {
                CompoundTag row = maidRow(server, viewer, maid.id());
                row.putString("owner", maid.owner().toString());
                row.putString("group", maid.group() == null ? "" : maid.group());
                Orders.describe(server, maid.id(), row);
                GunnerDuty.describe(viewer, team, maid, row);
                maids.add(row);
            }

            if (owned < MAX_MAIDS_PER_PLAYER) {
                nearby.addAll(nearbyRows(server, viewer, bound));
            }
            if (team.leader().equals(viewer.getUUID()) && team.players().size() < MAX_PLAYERS) {
                candidates.addAll(candidateRows(server, viewer, roster));
            }
        }
        root.put("players", players);
        root.put("maids", maids);
        root.put("nearby", nearby);
        root.put("candidates", candidates);
        Progress.describe(viewer, root);
        return root;
    }

    private static CompoundTag playerRow(MinecraftServer server, ServerPlayer viewer, UUID id) {
        CompoundTag row = new CompoundTag();
        row.putString("id", id.toString());
        ServerPlayer online = server.getPlayerList().getPlayer(id);
        if (online == null) {
            row.putString("name", shortId(id));
            row.putBoolean("online", false);
            row.putBoolean("same", false);
            row.putFloat("hp", 0.0F);
            row.putFloat("max", 0.0F);
            return row;
        }
        row.putString("name", online.getName().getString());
        row.putBoolean("online", true);
        boolean same = online.level() == viewer.level();
        row.putBoolean("same", same);
        row.putFloat("hp", online.getHealth());
        row.putFloat("max", online.getMaxHealth());
        if (same) {
            putPosition(row, online.getX(), online.getY(), online.getZ());
        }
        return row;
    }

    private static CompoundTag maidRow(MinecraftServer server, ServerPlayer viewer, UUID id) {
        CompoundTag row = new CompoundTag();
        row.putString("id", id.toString());
        EntityMaid maid = findMaid(server, id);
        if (maid == null || maid.isRemoved()) {
            row.putString("name", shortId(id));
            row.putBoolean("online", false);
            row.putBoolean("same", false);
            row.putFloat("hp", 0.0F);
            row.putFloat("max", 0.0F);
            return row;
        }
        row.putString("name", maid.getName().getString());
        row.putBoolean("online", true);
        boolean same = maid.level() == viewer.level();
        row.putBoolean("same", same);
        row.putFloat("hp", maid.getHealth());
        row.putFloat("max", maid.getMaxHealth());
        if (same) {
            putPosition(row, maid.getX(), maid.getY(), maid.getZ());
        }
        return row;
    }

    private static List<CompoundTag> nearbyRows(MinecraftServer server, ServerPlayer viewer, Set<UUID> bound) {
        List<CompoundTag> rows = new ArrayList<>();
        List<EntityMaid> found = viewer.level().getEntitiesOfClass(EntityMaid.class,
                viewer.getBoundingBox().inflate(8.0D),
                maid -> maid.isAlive() && maid.isTame()
                        && viewer.getUUID().equals(maid.getOwnerUUID())
                        && maid.distanceToSqr(viewer) <= NEARBY_RANGE_SQR);
        found.sort(Comparator.comparingDouble((EntityMaid maid) -> maid.distanceToSqr(viewer))
                .thenComparing(EntityMaid::getUUID));
        for (EntityMaid maid : found) {
            if (bound.contains(maid.getUUID())) {
                continue;
            }
            CompoundTag row = maidRow(server, viewer, maid.getUUID());
            row.putString("owner", viewer.getUUID().toString());
            row.putString("group", "");
            rows.add(row);
        }
        return rows;
    }

    private static List<CompoundTag> candidateRows(MinecraftServer server, ServerPlayer viewer, Roster roster) {
        List<ServerPlayer> pool = new ArrayList<>();
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (other != viewer && roster.team(other.getUUID()) == null) {
                pool.add(other);
            }
        }
        pool.sort(Comparator.comparing((ServerPlayer other) -> other.getName().getString(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(ServerPlayer::getUUID));
        List<CompoundTag> rows = new ArrayList<>();
        for (int i = 0; i < pool.size() && rows.size() < MAX_CANDIDATES; i++) {
            rows.add(candidateRow(viewer, pool.get(i)));
        }
        return rows;
    }

    private static CompoundTag candidateRow(ServerPlayer viewer, ServerPlayer candidate) {
        CompoundTag row = new CompoundTag();
        row.putString("id", candidate.getUUID().toString());
        row.putString("name", candidate.getName().getString());
        row.putBoolean("online", true);
        row.putBoolean("same", candidate.level() == viewer.level());
        row.putFloat("hp", candidate.getHealth());
        row.putFloat("max", candidate.getMaxHealth());
        return row;
    }

    private static EntityMaid findMaid(MinecraftServer server, UUID id) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntity(id) instanceof EntityMaid maid) {
                return maid;
            }
        }
        return null;
    }

    private static void putPosition(CompoundTag row, double x, double y, double z) {
        row.putDouble("x", x);
        row.putDouble("y", y);
        row.putDouble("z", z);
    }

    private static String shortId(UUID id) {
        return id.toString().substring(0, 8);
    }
}
