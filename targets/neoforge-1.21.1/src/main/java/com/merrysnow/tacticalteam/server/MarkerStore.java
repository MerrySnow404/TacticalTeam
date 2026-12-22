package com.merrysnow.tacticalteam.server;

import com.merrysnow.tacticalteam.core.Roster;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

final class MarkerStore {
    static final String PREFIX = "markers.";
    static final int MAX_MARKERS = 16;
    static final int AUTO_LIMIT = 4;
    static final int REFRESH_INTERVAL = 5;
    static final long LIFETIME = 1200L;

    private static final int UNCHANGED = 0;
    private static final int CHANGED = 1;
    private static final int REMOVED = 2;

    private static final Map<UUID, TeamMarks> TEAMS = new LinkedHashMap<>();

    private MarkerStore() {
    }

    enum Kind {
        NONE, ENTITY, ITEM, BLOCK
    }

    static final class Target {
        final Kind kind;
        UUID uuid;
        BlockPos blockPos;
        String blockId;
        String resourceId;
        String dimension;
        int count;

        private Target(Kind kind) {
            this.kind = kind;
            this.blockId = "";
            this.resourceId = "";
            this.dimension = "";
        }

        static Target none() {
            return new Target(Kind.NONE);
        }

        static Target entity(UUID uuid, String dimension) {
            Target target = new Target(Kind.ENTITY);
            target.uuid = uuid;
            target.dimension = dimension == null ? "" : dimension;
            return target;
        }

        static Target item(UUID uuid, String dimension, String resourceId, int count) {
            Target target = new Target(Kind.ITEM);
            target.uuid = uuid;
            target.dimension = dimension == null ? "" : dimension;
            target.resourceId = resourceId == null ? "" : resourceId;
            target.count = count;
            return target;
        }

        static Target block(BlockPos blockPos, String blockId, String resourceId, String dimension) {
            Target target = new Target(Kind.BLOCK);
            target.blockPos = blockPos;
            target.blockId = blockId == null ? "" : blockId;
            target.resourceId = resourceId == null ? "" : resourceId;
            target.dimension = dimension == null ? "" : dimension;
            return target;
        }
    }

    static final class TeamMarks {
        final Map<UUID, Markers.Point> points = new LinkedHashMap<>();
        final Map<UUID, Target> targets = new LinkedHashMap<>();
        final Set<UUID> auto = new LinkedHashSet<>();
    }

    static TeamMarks get(MinecraftServer server, TeamData data, UUID teamId, long now) {
        TeamMarks marks = TEAMS.get(teamId);
        if (marks != null) {
            return marks;
        }
        LoadResult loaded = load(data, teamId, now);
        marks = loaded.marks();
        boolean changed = loaded.changed();
        TEAMS.put(teamId, marks);
        changed |= refresh(server, marks, now);
        if (changed) {
            save(data, teamId, marks);
        }
        return marks;
    }

    static boolean refresh(MinecraftServer server, TeamMarks marks, long now) {
        boolean changed = false;
        for (UUID id : new ArrayList<>(marks.points.keySet())) {
            Markers.Point point = marks.points.get(id);
            if (point == null) {
                continue;
            }
            if (point.until() <= now) {
                remove(marks, id);
                changed = true;
                continue;
            }
            Target target = marks.targets.get(id);
            if (target == null) {
                target = Target.none();
                marks.targets.put(id, target);
                changed = true;
            }
            if (target.kind != Kind.NONE && target.dimension.isEmpty()) {
                target.dimension = point.dimension();
                changed = true;
            }
            int result = refreshTarget(server, marks, point, target);
            if (result == REMOVED) {
                remove(marks, id);
                changed = true;
            } else if (result == CHANGED) {
                changed = true;
            }
        }
        if (marks.targets.keySet().retainAll(marks.points.keySet())) {
            changed = true;
        }
        if (marks.auto.retainAll(marks.points.keySet())) {
            changed = true;
        }
        return changed;
    }

    static boolean available(MinecraftServer server, Markers.Point point, Target target, long now) {
        if (server == null || point == null || point.until() <= now) {
            return false;
        }
        if (target == null || target.kind == Kind.NONE) {
            ServerLevel level = level(server, point.dimension());
            return level != null && validPoint(level, point.pos())
                    && level.hasChunkAt(BlockPos.containing(point.pos()));
        }
        ServerLevel level = level(server, target.dimension);
        if (level == null) {
            return false;
        }
        return switch (target.kind) {
            case ENTITY -> {
                Entity entity = target.uuid == null ? null : level.getEntity(target.uuid);
                yield entity != null && !entity.isRemoved() && entity.isAlive() && !entity.isSpectator()
                        && validPoint(level, entity.getBoundingBox().getCenter());
            }
            case ITEM -> {
                Entity entity = target.uuid == null ? null : level.getEntity(target.uuid);
                yield entity instanceof ItemEntity item && !item.isRemoved() && item.isAlive()
                        && !item.getItem().isEmpty() && validPoint(level, item.getBoundingBox().getCenter());
            }
            case BLOCK -> {
                if (target.blockPos == null || !validBlock(level, target.blockPos)
                        || !level.hasChunkAt(target.blockPos)) {
                    yield false;
                }
                BlockState state = level.getBlockState(target.blockPos);
                yield !state.isAir() && blockId(state).equals(target.blockId);
            }
            default -> false;
        };
    }

    private static boolean destroyed(Entity entity) {
        Entity.RemovalReason reason = entity.getRemovalReason();
        return reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED;
    }

    static void removeUuid(MinecraftServer server, TeamData data, UUID uuid, long now) {
        if (uuid == null) {
            return;
        }
        Set<UUID> teamIds = new LinkedHashSet<>(TEAMS.keySet());
        for (String key : new ArrayList<>(data.extra().getAllKeys())) {
            if (!key.startsWith(PREFIX)) {
                continue;
            }
            try {
                UUID teamId = UUID.fromString(key.substring(PREFIX.length()));
                teamIds.add(teamId);
            } catch (IllegalArgumentException exception) {
                continue;
            }
        }
        for (UUID teamId : teamIds) {
            TeamMarks marks = get(server, data, teamId, now);
            boolean changed = false;
            for (UUID markerId : new ArrayList<>(marks.points.keySet())) {
                Target target = marks.targets.get(markerId);
                if (target != null && uuid.equals(target.uuid)) {
                    remove(marks, markerId);
                    changed = true;
                }
            }
            if (changed) {
                save(data, teamId, marks);
            }
        }
    }

    static void save(TeamData data, UUID teamId, TeamMarks marks) {
        String key = PREFIX + teamId;
        if (marks.points.isEmpty()) {
            if (data.extra().contains(key)) {
                data.extra().remove(key);
                data.setDirty();
            }
            return;
        }
        data.extra().put(key, write(marks));
        data.setDirty();
    }

    static void purgeOrphans(TeamData data, Roster roster) {
        Set<UUID> living = new HashSet<>();
        for (Roster.Team team : roster.teams()) {
            living.add(team.id());
        }
        boolean changed = false;
        for (String key : new ArrayList<>(data.extra().getAllKeys())) {
            if (!key.startsWith(PREFIX)) {
                continue;
            }
            UUID teamId = null;
            try {
                teamId = UUID.fromString(key.substring(PREFIX.length()));
            } catch (IllegalArgumentException exception) {
                teamId = null;
            }
            if (teamId == null || !living.contains(teamId)) {
                data.extra().remove(key);
                changed = true;
            }
        }
        if (changed) {
            data.setDirty();
        }
        TEAMS.keySet().removeIf(id -> !living.contains(id));
    }

    static void clear() {
        TEAMS.clear();
    }

    static String dimension(ServerLevel level) {
        return level.dimension().location().toString();
    }

    static ServerLevel level(MinecraftServer server, String dimension) {
        if (server == null || dimension == null || dimension.isEmpty()) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(dimension);
        if (id == null) {
            return null;
        }
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
    }

    static boolean validPoint(ServerLevel level, Vec3 pos) {
        if (level == null || pos == null || !Double.isFinite(pos.x) || !Double.isFinite(pos.y)
                || !Double.isFinite(pos.z)) {
            return false;
        }
        if (pos.y < level.getMinBuildHeight() || pos.y >= level.getMaxBuildHeight()) {
            return false;
        }
        BlockPos block = BlockPos.containing(pos);
        return level.isInWorldBounds(block) && level.getWorldBorder().isWithinBounds(pos);
    }

    static boolean validBlock(ServerLevel level, BlockPos pos) {
        return level != null && pos != null && level.isInWorldBounds(pos)
                && level.getWorldBorder().isWithinBounds(pos);
    }

    static String blockId(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    static String itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static int refreshTarget(MinecraftServer server, TeamMarks marks, Markers.Point point, Target target) {
        return switch (target.kind) {
            case NONE -> refreshNone(server, point);
            case ENTITY -> refreshEntity(server, marks, point, target);
            case ITEM -> refreshItem(server, marks, point, target);
            case BLOCK -> refreshBlock(server, point, target);
        };
    }

    private static int refreshNone(MinecraftServer server, Markers.Point point) {
        ServerLevel level = level(server, point.dimension());
        if (level == null || !validPoint(level, point.pos())) {
            return REMOVED;
        }
        return UNCHANGED;
    }

    private static int refreshEntity(MinecraftServer server, TeamMarks marks, Markers.Point point, Target target) {
        ServerLevel level = level(server, target.dimension);
        if (level == null) {
            return REMOVED;
        }
        Entity entity = target.uuid == null ? null : level.getEntity(target.uuid);
        if (!validPoint(level, point.pos())) {
            return REMOVED;
        }
        if (entity == null) {
            return UNCHANGED;
        }
        if (entity.isRemoved()) {
            return destroyed(entity) ? REMOVED : UNCHANGED;
        }
        if (!entity.isAlive()) {
            return REMOVED;
        }
        if (entity.isSpectator()) {
            return UNCHANGED;
        }
        Vec3 pos = entity.getBoundingBox().getCenter();
        if (!validPoint(level, pos)) {
            return REMOVED;
        }
        if (!point.pos().equals(pos)) {
            marks.points.put(point.id(), move(point, pos, point.dimension()));
            return CHANGED;
        }
        return UNCHANGED;
    }

    private static int refreshItem(MinecraftServer server, TeamMarks marks, Markers.Point point, Target target) {
        ServerLevel level = level(server, target.dimension);
        if (level == null) {
            return REMOVED;
        }
        Entity entity = target.uuid == null ? null : level.getEntity(target.uuid);
        if (!validPoint(level, point.pos())) {
            return REMOVED;
        }
        if (entity == null) {
            return UNCHANGED;
        }
        if (entity.isRemoved()) {
            return destroyed(entity) ? REMOVED : UNCHANGED;
        }
        if (!(entity instanceof ItemEntity item) || item.getItem().isEmpty()) {
            return REMOVED;
        }
        if (!item.isAlive()) {
            return REMOVED;
        }
        Vec3 pos = item.getBoundingBox().getCenter();
        if (!validPoint(level, pos)) {
            return REMOVED;
        }
        ItemStack stack = item.getItem();
        String resourceId = itemId(stack);
        int count = stack.getCount();
        boolean changed = false;
        if (!resourceId.equals(target.resourceId)) {
            target.resourceId = resourceId;
            changed = true;
        }
        if (target.count != count) {
            target.count = count;
            changed = true;
        }
        if (!point.pos().equals(pos)) {
            marks.points.put(point.id(), move(point, pos, point.dimension()));
            changed = true;
        }
        return changed ? CHANGED : UNCHANGED;
    }

    private static int refreshBlock(MinecraftServer server, Markers.Point point, Target target) {
        ServerLevel level = level(server, target.dimension);
        if (level == null || target.blockPos == null || !validBlock(level, target.blockPos)
                || !validPoint(level, point.pos())) {
            return REMOVED;
        }
        if (!level.hasChunkAt(target.blockPos)) {
            return UNCHANGED;
        }
        BlockState state = level.getBlockState(target.blockPos);
        if (state.isAir() || !blockId(state).equals(target.blockId)) {
            return REMOVED;
        }
        return UNCHANGED;
    }

    private static Markers.Point move(Markers.Point point, Vec3 pos, String dimension) {
        return new Markers.Point(point.id(), point.author(), dimension, pos, point.kind(), point.name(), point.until());
    }

    private static void remove(TeamMarks marks, UUID id) {
        marks.points.remove(id);
        marks.targets.remove(id);
        marks.auto.remove(id);
    }

    private static CompoundTag write(TeamMarks marks) {
        ListTag rows = new ListTag();
        for (Map.Entry<UUID, Markers.Point> entry : marks.points.entrySet()) {
            UUID id = entry.getKey();
            Markers.Point point = entry.getValue();
            Target target = marks.targets.get(id);
            if (target == null) {
                target = Target.none();
            }
            CompoundTag row = new CompoundTag();
            row.putUUID("id", point.id());
            row.putUUID("author", point.author());
            row.putString("dimension", point.dimension());
            row.putDouble("x", point.pos().x);
            row.putDouble("y", point.pos().y);
            row.putDouble("z", point.pos().z);
            row.putString("kind", point.kind());
            row.putString("name", point.name());
            row.putLong("until", point.until());
            row.putString("target", target.kind.name().toLowerCase(Locale.ROOT));
            row.putString("targetDimension", target.dimension);
            row.putString("blockId", target.blockId);
            row.putString("resourceId", target.resourceId);
            row.putInt("count", target.count);
            if (target.uuid != null) {
                row.putUUID("targetUuid", target.uuid);
            }
            if (target.blockPos != null) {
                row.putInt("blockX", target.blockPos.getX());
                row.putInt("blockY", target.blockPos.getY());
                row.putInt("blockZ", target.blockPos.getZ());
            }
            row.putBoolean("auto", marks.auto.contains(id));
            rows.add(row);
        }
        CompoundTag root = new CompoundTag();
        root.put("marks", rows);
        return root;
    }

    private static LoadResult load(TeamData data, UUID teamId, long now) {
        TeamMarks marks = new TeamMarks();
        String key = PREFIX + teamId;
        if (!data.extra().contains(key, Tag.TAG_COMPOUND)) {
            return new LoadResult(marks, false);
        }
        CompoundTag root = data.extra().getCompound(key);
        ListTag rows = root.getList("marks", Tag.TAG_COMPOUND);
        boolean changed = false;
        for (int i = 0; i < rows.size(); i++) {
            CompoundTag row = rows.getCompound(i);
            try {
                if (!row.hasUUID("id") || !row.hasUUID("author")) {
                    changed = true;
                    continue;
                }
                UUID id = row.getUUID("id");
                if (marks.points.containsKey(id) || row.getLong("until") <= now) {
                    changed = true;
                    continue;
                }
                Vec3 pos = new Vec3(row.getDouble("x"), row.getDouble("y"), row.getDouble("z"));
                String dimension = row.getString("dimension");
                Target target = readTarget(row, dimension);
                if (target == null || duplicateTarget(marks, target)) {
                    changed = true;
                    continue;
                }
                Markers.Point point = new Markers.Point(
                        id,
                        row.getUUID("author"),
                        dimension,
                        pos,
                        row.getString("kind"),
                        row.getString("name"),
                        row.getLong("until"));
                marks.points.put(id, point);
                marks.targets.put(id, target);
                if (row.getBoolean("auto")) {
                    marks.auto.add(id);
                }
            } catch (RuntimeException exception) {
                changed = true;
            }
        }
        return new LoadResult(marks, changed);
    }

    private static boolean duplicateTarget(TeamMarks marks, Target target) {
        for (Target existing : marks.targets.values()) {
            if (target.uuid != null && target.uuid.equals(existing.uuid)) {
                return true;
            }
            if (target.kind == Kind.BLOCK && existing.kind == Kind.BLOCK
                    && target.dimension.equals(existing.dimension)
                    && target.blockPos != null && target.blockPos.equals(existing.blockPos)) {
                return true;
            }
        }
        return false;
    }

    private static Target readTarget(CompoundTag row, String pointDimension) {
        String type = row.getString("target").toLowerCase(Locale.ROOT);
        return switch (type) {
            case "entity" -> {
                if (!row.hasUUID("targetUuid")) {
                    yield null;
                }
                String dimension = dimension(row.getString("targetDimension"), pointDimension);
                yield Target.entity(row.getUUID("targetUuid"), dimension);
            }
            case "item" -> {
                if (!row.hasUUID("targetUuid")) {
                    yield null;
                }
                String dimension = dimension(row.getString("targetDimension"), pointDimension);
                yield Target.item(row.getUUID("targetUuid"), dimension, row.getString("resourceId"),
                        row.getInt("count"));
            }
            case "block" -> {
                if (!row.contains("blockX", Tag.TAG_INT) || !row.contains("blockY", Tag.TAG_INT)
                        || !row.contains("blockZ", Tag.TAG_INT) || row.getString("blockId").isEmpty()) {
                    yield null;
                }
                BlockPos blockPos = new BlockPos(row.getInt("blockX"), row.getInt("blockY"), row.getInt("blockZ"));
                String dimension = dimension(row.getString("targetDimension"), pointDimension);
                yield Target.block(blockPos, row.getString("blockId"), row.getString("resourceId"), dimension);
            }
            default -> Target.none();
        };
    }

    private static String dimension(String primary, String fallback) {
        return primary == null || primary.isEmpty() ? (fallback == null ? "" : fallback) : primary;
    }

    private record LoadResult(TeamMarks marks, boolean changed) {
    }
}
