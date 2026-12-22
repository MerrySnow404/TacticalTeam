package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class Markers {
    private static final Object LOCK = new Object();
    private static final Map<UUID, Expiry> EXPIRED = new HashMap<>();
    private static final Set<String> KINDS = Set.of("entity", "place", "resource", "partner");
    private static final int AUTO_INTERVAL = 100;
    private static final int MAX_SCAN_RAYS = 8;
    private static final int MAX_NAME_LENGTH = 64;
    private static final double NORMAL_RANGE = 48.0D;
    private static final double SPYGLASS_RANGE = 96.0D;
    private static final double DEDUPE_SQR = 16.0D;
    private static final double AUTO_RANGE = 6.0D;
    private static final double AUTO_RANGE_SQR = AUTO_RANGE * AUTO_RANGE;
    private static MinecraftServer boundServer;

    private Markers() {
    }

    public record Point(UUID id, UUID author, String dimension, Vec3 pos, String kind, String name, long until) {
    }

    public static String apply(ServerPlayer player, String action, UUID target, String value) {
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
        synchronized (LOCK) {
            bind(server);
            TeamData data = TeamData.get(server);
            Roster.Team team = data.roster().team(player.getUUID());
            if (team == null) {
                return "not_in_team";
            }
            if (player.isSpectator()) {
                return "spectator";
            }
            long now = now(server);
            MarkerStore.TeamMarks marks = marksFor(server, data, team.id(), now);
            return switch (normalized) {
                case "mark" -> mark(player, team, data, team.id(), marks, now);
                case "unmark" -> unmark(player, team, data, team.id(), marks, target);
                default -> "invalid_action";
            };
        }
    }

    public static String add(ServerPlayer player, Vec3 pos, String kind, String name) {
        return add(player, pos, kind, name, null);
    }

    private static String add(ServerPlayer player, Vec3 pos, String kind, String name, MarkerStore.Target exact) {
        if (player == null) {
            return "invalid_actor";
        }
        if (pos == null || !validPosition(pos)) {
            return "invalid_position";
        }
        String normalizedKind = kind == null ? null : kind.toLowerCase(Locale.ROOT);
        if (normalizedKind == null || !KINDS.contains(normalizedKind)) {
            return "invalid_kind";
        }
        ServerLevel level = player.serverLevel();
        MinecraftServer server = level.getServer();
        if (server == null) {
            return "invalid_server";
        }
        if (!MarkerStore.validPoint(level, pos)) {
            return "out_of_bounds";
        }
        if (!level.hasChunkAt(BlockPos.containing(pos))) {
            return "unloaded";
        }
        synchronized (LOCK) {
            bind(server);
            TeamData data = TeamData.get(server);
            Roster.Team team = data.roster().team(player.getUUID());
            if (team == null) {
                return "not_in_team";
            }
            if (player.isSpectator()) {
                return "spectator";
            }
            long now = now(server);
            MarkerStore.TeamMarks marks = marksFor(server, data, team.id(), now);
            MarkerStore.Target target = exact != null ? exact : resolveTarget(level, pos, normalizedKind);
            return addPoint(data, team.id(), marks, player.getUUID(), level, pos, normalizedKind, name, now, false,
                    target);
        }
    }

    public static List<Point> points(MinecraftServer server, UUID teamId) {
        if (server == null || teamId == null) {
            return List.of();
        }
        synchronized (LOCK) {
            bind(server);
            TeamData data = TeamData.get(server);
            long now = now(server);
            MarkerStore.purgeOrphans(data, data.roster());
            MarkerStore.TeamMarks marks = marksFor(server, data, teamId, now);
            List<Point> result = new ArrayList<>();
            for (Point point : marks.points.values()) {
                MarkerStore.Target target = marks.targets.get(point.id());
                if (MarkerStore.available(server, point, target, now)) {
                    result.add(currentPoint(server, teamId, point, target));
                }
            }
            return List.copyOf(result);
        }
    }

    private static Point currentPoint(MinecraftServer server, UUID teamId, Point point, MarkerStore.Target target) {
        if (target == null || target.kind != MarkerStore.Kind.ENTITY || target.uuid == null) return point;
        ServerLevel level = MarkerStore.level(server, target.dimension);
        Entity entity = level == null ? null : level.getEntity(target.uuid);
        if (entity == null) return point;
        UUID owner = partnerOwner(entity);
        Roster.Team team = owner == null ? null : TeamData.get(server).roster().team(owner);
        boolean partner = team != null && team.id().equals(teamId);
        String kind = MarkersPickRules.entityKind(partner, partner && Downed.isDown(server, target.uuid));
        if (kind.equals(point.kind())) return point;
        return new Point(point.id(), point.author(), point.dimension(), point.pos(), kind, point.name(), point.until());
    }

    public static void describe(ServerPlayer player, CompoundTag root) {
        if (player == null || root == null) {
            return;
        }
        MinecraftServer server = player.serverLevel().getServer();
        if (server == null) {
            return;
        }
        synchronized (LOCK) {
            bind(server);
            TeamData data = TeamData.get(server);
            long now = now(server);
            ListTag rows = new ListTag();
            Roster.Team team = data.roster().team(player.getUUID());
            MarkerStore.TeamMarks marks = team == null ? null : marksFor(server, data, team.id(), now);
            if (marks != null) {
                String viewerDimension = MarkerStore.dimension(player.serverLevel());
                for (Point point : marks.points.values()) {
                    if (point.until() <= now) {
                        continue;
                    }
                    MarkerStore.Target target = marks.targets.get(point.id());
                    boolean active = MarkerStore.available(server, point, target, now);
                    CompoundTag row = new CompoundTag();
                    row.putString("id", point.id().toString());
                    row.putString("author", point.author().toString());
                    row.putString("dimension", point.dimension());
                    row.putString("kind", currentPoint(server, team.id(), point, target).kind());
                    row.putString("name", point.name());
                    row.putDouble("x", point.pos().x);
                    row.putDouble("y", point.pos().y);
                    row.putDouble("z", point.pos().z);
                    row.putLong("until", point.until());
                    row.putBoolean("same", point.dimension().equals(viewerDimension));
                    row.putString("state", active ? "active" : "suspended");
                    row.putString("entityUuid",
                            target != null && target.uuid != null ? target.uuid.toString() : "");
                    row.putString("resourceId",
                            target != null && target.resourceId != null ? target.resourceId : "");
                    row.putInt("count", target != null ? target.count : 0);
                    rows.add(row);
                }
            }
            root.put("marks", rows);
            Expiry expiry = EXPIRED.get(player.getUUID());
            if (expiry != null) {
                root.putLong("expiredAt", expiry.at());
                root.putInt("expired", expiry.count());
                root.putString("expiredId", expiry.id().toString());
            }
        }
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        synchronized (LOCK) {
            bind(server);
            TeamData data = TeamData.get(server);
            Roster roster = data.roster();
            long now = now(server);
            MarkerStore.purgeOrphans(data, roster);
            int tick = server.getTickCount();
            boolean refresh = tick % MarkerStore.REFRESH_INTERVAL == 0;
            for (Roster.Team team : roster.teams()) {
                MarkerStore.TeamMarks marks = marksFor(server, data, team.id(), now);
                if (refresh && MarkerStore.refresh(server, marks, now)) {
                    MarkerStore.save(data, team.id(), marks);
                }
                if (Math.floorMod(tick, AUTO_INTERVAL) == Math.floorMod(team.id().hashCode(), AUTO_INTERVAL)) {
                    scan(server, data, team, team.id(), marks, now);
                }
            }
        }
    }

    public static void clear() {
        synchronized (LOCK) {
            MarkerStore.clear();
            EXPIRED.clear();
            boundServer = null;
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        MinecraftServer server = level.getServer();
        if (server == null) {
            return;
        }
        Entity entity = event.getEntity();
        Entity.RemovalReason reason = entity.getRemovalReason();
        if (reason != Entity.RemovalReason.KILLED && reason != Entity.RemovalReason.DISCARDED) {
            return;
        }
        synchronized (LOCK) {
            bind(server);
            TeamData data = TeamData.get(server);
            MarkerStore.removeUuid(server, data, entity.getUUID(), now(server));
        }
    }

    private static String mark(ServerPlayer player, Roster.Team team, TeamData data, UUID teamId,
            MarkerStore.TeamMarks marks, long now) {
        PickResult result = pick(player, team);
        if (result.error() != null) {
            return result.error();
        }
        Pick pick = result.pick();
        if (pick == null) {
            return "no_target";
        }
        return addPoint(data, teamId, marks, player.getUUID(), player.serverLevel(), pick.pos(), pick.kind(),
                pick.name(), now, false, pick.target());
    }

    private static String unmark(ServerPlayer player, Roster.Team team, TeamData data, UUID teamId,
            MarkerStore.TeamMarks marks, UUID target) {
        if (target == null) {
            return "invalid_target";
        }
        Point point = marks.points.get(target);
        if (point == null) {
            return "unknown_mark";
        }
        if (!point.author().equals(player.getUUID()) && !team.leader().equals(player.getUUID())) {
            return "not_permitted";
        }
        removeMarker(marks, target);
        MarkerStore.save(data, teamId, marks);
        return "ok";
    }

    private static String addPoint(TeamData data, UUID teamId, MarkerStore.TeamMarks marks, UUID author,
            ServerLevel level, Vec3 pos, String kind, String name, long now, boolean auto,
            MarkerStore.Target target) {
        MarkerStore.Target actual = target == null ? MarkerStore.Target.none() : target;
        String dimension = MarkerStore.dimension(level);
        if (actual.kind != MarkerStore.Kind.NONE) {
            if (actual.dimension == null || actual.dimension.isEmpty()) {
                actual.dimension = dimension;
            }
            if (!dimension.equals(actual.dimension)) {
                return "invalid_target";
            }
        }
        if (actual.kind == MarkerStore.Kind.ENTITY || actual.kind == MarkerStore.Kind.ITEM) {
            Entity entity = actual.uuid == null ? null : level.getEntity(actual.uuid);
            if (entity == null || entity.isRemoved() || !entity.isAlive() || entity.isSpectator()) {
                return "invalid_target";
            }
            if (actual.kind == MarkerStore.Kind.ITEM) {
                if (!(entity instanceof ItemEntity item) || item.getItem().isEmpty()) {
                    return "invalid_target";
                }
                ItemStack stack = item.getItem();
                actual.resourceId = MarkerStore.itemId(stack);
                actual.count = stack.getCount();
            }
            Vec3 center = entity.getBoundingBox().getCenter();
            if (!MarkerStore.validPoint(level, center)) {
                return "out_of_bounds";
            }
            pos = center;
        } else if (actual.kind == MarkerStore.Kind.BLOCK) {
            if (actual.blockPos == null || !MarkerStore.validBlock(level, actual.blockPos)) {
                return "out_of_bounds";
            }
            if (!level.hasChunkAt(actual.blockPos)) {
                return "unloaded";
            }
            BlockState state = level.getBlockState(actual.blockPos);
            if (state.isAir() || !MarkerStore.blockId(state).equals(actual.blockId)) {
                return "invalid_target";
            }
            if (!MarkerStore.validPoint(level, pos)) {
                pos = Vec3.atCenterOf(actual.blockPos);
            }
            if (!MarkerStore.validPoint(level, pos)) {
                return "out_of_bounds";
            }
        } else if (!MarkerStore.validPoint(level, pos)) {
            return "out_of_bounds";
        }
        if (marks.points.size() >= MarkerStore.MAX_MARKERS) {
            return "mark_limit";
        }
        if (actual.uuid != null) {
            for (MarkerStore.Target existing : marks.targets.values()) {
                if (actual.uuid.equals(existing.uuid)) {
                    return "duplicate";
                }
            }
        }
        if (actual.kind == MarkerStore.Kind.BLOCK) {
            for (MarkerStore.Target existing : marks.targets.values()) {
                if (existing.kind == MarkerStore.Kind.BLOCK && dimension.equals(existing.dimension)
                        && existing.blockPos != null && actual.blockPos.equals(existing.blockPos)) {
                    return "duplicate";
                }
            }
        }
        for (Point point : marks.points.values()) {
            if ("partner".equals(kind) && actual.uuid != null) continue;
            if (point.dimension().equals(dimension) && point.kind().equals(kind)
                    && point.pos().distanceToSqr(pos) <= DEDUPE_SQR) {
                return "duplicate";
            }
        }
        UUID id = UUID.randomUUID();
        marks.points.put(id, new Point(id, author, dimension, pos, kind, cleanName(name), now + MarkerStore.LIFETIME));
        marks.targets.put(id, actual);
        if (auto) {
            marks.auto.add(id);
        }
        MarkerStore.save(data, teamId, marks);
        return "ok";
    }

    private static MarkerStore.TeamMarks marksFor(MinecraftServer server, TeamData data, UUID teamId, long now) {
        MarkerStore.TeamMarks marks = MarkerStore.get(server, data, teamId, now);
        if (purgeExpired(marks, now)) {
            MarkerStore.save(data, teamId, marks);
        }
        return marks;
    }

    private static boolean purgeExpired(MarkerStore.TeamMarks marks, long now) {
        boolean changed = false;
        for (UUID id : new ArrayList<>(marks.points.keySet())) {
            Point point = marks.points.get(id);
            if (point == null) {
                continue;
            }
            if (point.until() > now) {
                continue;
            }
            removeMarker(marks, id);
            noteExpired(point);
            changed = true;
        }
        return changed;
    }

    private static void removeMarker(MarkerStore.TeamMarks marks, UUID id) {
        marks.points.remove(id);
        marks.targets.remove(id);
        marks.auto.remove(id);
    }

    private static void noteExpired(Point point) {
        Expiry previous = EXPIRED.get(point.author());
        long at = point.until();
        if (previous == null || previous.at() < at) {
            EXPIRED.put(point.author(), new Expiry(at, 1, point.id()));
        } else if (previous.at() == at) {
            EXPIRED.put(point.author(), new Expiry(at, previous.count() + 1, point.id()));
        }
    }

    private static void scan(MinecraftServer server, TeamData data, Roster.Team team, UUID teamId,
            MarkerStore.TeamMarks marks, long now) {
        if (marks.auto.size() >= MarkerStore.AUTO_LIMIT) {
            return;
        }
        int rays = 0;
        for (Roster.Maid ref : team.maids()) {
            if (marks.auto.size() >= MarkerStore.AUTO_LIMIT) {
                return;
            }
            if (!team.players().contains(ref.owner())) {
                continue;
            }
            ServerPlayer owner = server.getPlayerList().getPlayer(ref.owner());
            if (owner == null || owner.isRemoved()) {
                continue;
            }
            ServerLevel level = owner.serverLevel();
            if (!(level.getEntity(ref.id()) instanceof EntityMaid maid) || maid.isRemoved()
                    || !maid.isAlive() || !maid.isTame() || !ref.owner().equals(maid.getOwnerUUID())) {
                continue;
            }
            if (!level.hasChunkAt(maid.blockPosition())) {
                continue;
            }
            Vec3 eye = maid.getEyePosition();
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class,
                    maid.getBoundingBox().inflate(AUTO_RANGE),
                    item -> item.isAlive() && !item.isRemoved() && !item.getItem().isEmpty()
                            && item.distanceToSqr(maid) <= AUTO_RANGE_SQR);
            drops.sort(Comparator.comparingDouble((ItemEntity item) -> item.distanceToSqr(maid))
                    .thenComparing(ItemEntity::getUUID));
            for (ItemEntity item : drops) {
                if (marks.auto.size() >= MarkerStore.AUTO_LIMIT
                        || marks.points.size() >= MarkerStore.MAX_MARKERS) {
                    return;
                }
                if (!item.isAlive() || item.isRemoved() || item.getItem().isEmpty()) {
                    continue;
                }
                if (!level.hasChunkAt(item.blockPosition())) {
                    continue;
                }
                Vec3 at = item.getBoundingBox().getCenter();
                if (!MarkerStore.validPoint(level, at) || !MarkerStore.validBlock(level, item.blockPosition())) {
                    continue;
                }
                if (rays >= MAX_SCAN_RAYS) {
                    return;
                }
                rays++;
                if (!visible(level, eye, at)) {
                    continue;
                }
                ItemStack stack = item.getItem();
                MarkerStore.Target target = itemTarget(item, MarkerStore.dimension(level));
                String result = addPoint(data, teamId, marks, ref.owner(), level, at, "resource",
                        stack.getHoverName().getString(), now, true, target);
                if ("mark_limit".equals(result)) {
                    return;
                }
            }
        }
    }

    private static MarkerStore.Target itemTarget(ItemEntity item, String dimension) {
        ItemStack stack = item.getItem();
        return MarkerStore.Target.item(item.getUUID(), dimension, MarkerStore.itemId(stack), stack.getCount());
    }

    private static MarkerStore.Target blockTarget(ServerLevel level, BlockPos pos, BlockState state, boolean resource) {
        String blockId = MarkerStore.blockId(state);
        return MarkerStore.Target.block(pos, blockId, resource ? blockId : "", MarkerStore.dimension(level));
    }

    private static MarkerStore.Target resolveTarget(ServerLevel level, Vec3 pos, String kind) {
        String dimension = MarkerStore.dimension(level);
        Entity entity = entityAt(level, pos);
        if (entity != null) {
            if (entity instanceof ItemEntity item) {
                return itemTarget(item, dimension);
            }
            return MarkerStore.Target.entity(entity.getUUID(), dimension);
        }
        BlockPos base = BlockPos.containing(pos);
        BlockState state = level.getBlockState(base);
        BlockPos blockPos = null;
        if (!state.isAir()) {
            blockPos = base;
        } else if (pos.y == Math.floor(pos.y) && pos.y > level.getMinBuildHeight()) {
            BlockPos below = base.below();
            if (level.hasChunkAt(below)) {
                BlockState belowState = level.getBlockState(below);
                if (!belowState.isAir()) {
                    blockPos = below;
                    state = belowState;
                }
            }
        }
        if (blockPos != null && MarkerStore.validBlock(level, blockPos)) {
            return blockTarget(level, blockPos, state, "resource".equals(kind));
        }
        return MarkerStore.Target.none();
    }

    private static Entity entityAt(ServerLevel level, Vec3 pos) {
        AABB area = new AABB(pos, pos).inflate(1.0D);
        Entity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : level.getEntities((Entity) null, area,
                candidate -> candidate.isAlive() && !candidate.isRemoved() && !candidate.isSpectator()
                        && level.hasChunkAt(candidate.blockPosition())
                        && candidate.getBoundingBox().inflate(0.3D).contains(pos))) {
            double distance = entity.getBoundingBox().getCenter().distanceToSqr(pos);
            if (distance < bestDistance || (distance == bestDistance && best != null
                    && entity.getUUID().compareTo(best.getUUID()) < 0)) {
                best = entity;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static PickResult pick(ServerPlayer player, Roster.Team team) {
        ServerLevel level = player.serverLevel();
        ReconDrone drone = ReconDrone.camera(player);
        Vec3 eye = drone == null ? Survey.eye(player) : drone.getEyePosition();
        Vec3 playerEye = drone == null ? player.getEyePosition() : eye;
        Vec3 view = player.getViewVector(1.0F);
        if (view.lengthSqr() < 1.0E-6D) {
            return miss();
        }
        Vec3 direction = view.normalize();
        if (drone != null && drone.alert() < 0) return miss();
        double surveyRange = drone == null ? Survey.range(player) : drone.kit().scanRange();
        double range = surveyRange > 0.0D ? surveyRange : (usingSpyglass(player) ? SPYGLASS_RANGE : NORMAL_RANGE);
        double limit = loadedLimit(level, eye, direction, range);
        if (limit <= 0.0D) {
            return miss();
        }
        Vec3 end = eye.add(direction.scale(limit));
        Entity found = null;
        double best = Double.MAX_VALUE;
        AABB area = new AABB(eye, end).inflate(1.0D);
        for (Entity entity : level.getEntities(player, area, candidate -> candidate.isAlive() && !candidate.isRemoved()
                && !candidate.isSpectator() && candidate != player && candidate != drone && candidate.isPickable()
                && level.hasChunkAt(candidate.blockPosition()))) {
            Optional<Vec3> hit = entity.getBoundingBox().inflate(0.3D).clip(eye, end);
            if (hit.isEmpty()) {
                continue;
            }
            double distanceSqr = hit.get().distanceToSqr(eye);
            if (distanceSqr > limit * limit || distanceSqr >= best) {
                continue;
            }
            if (blocked(level, eye, direction, distanceSqr)) {
                continue;
            }
            found = entity;
            best = distanceSqr;
        }
        if (found != null) {
            Vec3 pos = found.getBoundingBox().getCenter();
            String failure = pickFailure(level, pos, playerEye, drone);
            if (failure != null) {
                return new PickResult(null, failure);
            }
            return new PickResult(entityPick(level, team, found, pos), null);
        }
        BlockHitResult block = blockRay(level, eye, direction, limit);
        if (block == null) {
            return miss();
        }
        BlockPos blockPos = block.getBlockPos();
        if (!MarkerStore.validBlock(level, blockPos)) {
            return new PickResult(null, MarkersPickRules.pickFailure(true, level.hasChunkAt(blockPos), false, 0.0D));
        }
        Vec3 pos = block.getLocation();
        if (!MarkerStore.validPoint(level, pos)) {
            pos = Vec3.atCenterOf(blockPos);
        }
        String failure = pickFailure(level, pos, playerEye, drone);
        if (failure != null) {
            return new PickResult(null, failure);
        }
        return new PickResult(blockPick(level, blockPos, pos), null);
    }

    private static Pick blockPick(ServerLevel level, BlockPos blockPos, Vec3 pos) {
        BlockState state = level.getBlockState(blockPos);
        boolean resource = isResource(state);
        return new Pick(pos, resource ? "resource" : "place", state.getBlock().getName().getString(),
                blockTarget(level, blockPos, state, resource));
    }

    private static Pick entityPick(ServerLevel level, Roster.Team team, Entity entity, Vec3 pos) {
        String dimension = MarkerStore.dimension(level);
        if (entity instanceof ItemEntity item) {
            return new Pick(pos, "resource", item.getItem().getHoverName().getString(), itemTarget(item, dimension));
        }
        return new Pick(pos, kind(entity, team), entity.getName().getString(),
                MarkerStore.Target.entity(entity.getUUID(), dimension));
    }

    static String discover(ServerPlayer player, Entity entity) {
        ServerLevel level = player.serverLevel();
        if (entity.level() != level || !level.hasChunkAt(entity.blockPosition())) return "unloaded";
        Roster.Team team = TeamData.get(level.getServer()).roster().team(player.getUUID());
        if (team == null) return "not_in_team";
        return addDiscovery(player, entityPick(level, team, entity, entity.getBoundingBox().getCenter()));
    }

    static String discover(ServerPlayer player, BlockHitResult hit) {
        ServerLevel level = player.serverLevel();
        if (!level.hasChunkAt(hit.getBlockPos())) return "unloaded";
        return addDiscovery(player, blockPick(level, hit.getBlockPos(), hit.getLocation()));
    }

    private static String addDiscovery(ServerPlayer player, Pick pick) {
        return add(player, pick.pos(), pick.kind(), pick.name(), pick.target());
    }

    private static PickResult miss() {
        return new PickResult(null, MarkersPickRules.pickFailure(false, false, false, 0.0D));
    }

    private static String pickFailure(ServerLevel level, Vec3 pos, Vec3 playerEye, ReconDrone drone) {
        boolean loaded = pos != null && validPosition(pos) && level.hasChunkAt(BlockPos.containing(pos));
        boolean valid = loaded && MarkerStore.validPoint(level, pos);
        double distanceSqr = pos == null || playerEye == null ? Double.POSITIVE_INFINITY
                : pos.distanceToSqr(playerEye);
        if (drone != null && valid) return distanceSqr <= drone.kit().scanRange() * drone.kit().scanRange() ? null : "no_target";
        return MarkersPickRules.pickFailure(true, loaded, valid, distanceSqr);
    }

    static boolean visible(ServerLevel level, Vec3 eye, Vec3 target) {
        Vec3 delta = target.subtract(eye);
        double distance = delta.length();
        if (distance < 1.0E-4D) {
            return true;
        }
        Vec3 direction = delta.scale(1.0D / distance);
        if (loadedLimit(level, eye, direction, distance) < distance - 0.05D) {
            return false;
        }
        BlockHitResult hit = blockRay(level, eye, direction, distance);
        return hit == null || hit.getLocation().distanceToSqr(eye) >= distance * distance - 0.01D;
    }

    private static boolean blocked(ServerLevel level, Vec3 eye, Vec3 direction, double distanceSqr) {
        BlockHitResult hit = blockRay(level, eye, direction, Math.sqrt(distanceSqr));
        return hit != null && hit.getLocation().distanceToSqr(eye) < distanceSqr - 0.01D;
    }

    static BlockHitResult blockRay(ServerLevel level, Vec3 eye, Vec3 direction, double limit) {
        if (limit <= 0.0D) {
            return null;
        }
        Vec3 end = eye.add(direction.scale(limit));
        int x = (int) Math.floor(eye.x);
        int y = (int) Math.floor(eye.y);
        int z = (int) Math.floor(eye.z);
        int stepX = direction.x > 0.0D ? 1 : (direction.x < 0.0D ? -1 : 0);
        int stepY = direction.y > 0.0D ? 1 : (direction.y < 0.0D ? -1 : 0);
        int stepZ = direction.z > 0.0D ? 1 : (direction.z < 0.0D ? -1 : 0);
        double deltaX = stepX == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0D / direction.x);
        double deltaY = stepY == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0D / direction.y);
        double deltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0D / direction.z);
        double maxX = stepX == 0 ? Double.POSITIVE_INFINITY
                : (stepX > 0 ? x + 1.0D - eye.x : eye.x - x) * deltaX;
        double maxY = stepY == 0 ? Double.POSITIVE_INFINITY
                : (stepY > 0 ? y + 1.0D - eye.y : eye.y - y) * deltaY;
        double maxZ = stepZ == 0 ? Double.POSITIVE_INFINITY
                : (stepZ > 0 ? z + 1.0D - eye.z : eye.z - z) * deltaZ;
        double distance = 0.0D;
        while (distance <= limit) {
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.hasChunkAt(pos)) {
                return null;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.isAir()) {
                VoxelShape shape = hasLoadedNeighbours(level, pos) ? state.getShape(level, pos)
                        : (state.isSolid() ? Shapes.block() : Shapes.empty());
                BlockHitResult hit = shape.clip(eye, end, pos);
                if (hit != null) {
                    double reach = limit + 0.01D;
                    return hit.getLocation().distanceToSqr(eye) <= reach * reach ? hit : null;
                }
            }
            if (maxX <= maxY && maxX <= maxZ) {
                x += stepX;
                distance = maxX;
                maxX += deltaX;
            } else if (maxY <= maxZ) {
                y += stepY;
                distance = maxY;
                maxY += deltaY;
            } else {
                z += stepZ;
                distance = maxZ;
                maxZ += deltaZ;
            }
        }
        return null;
    }

    private static double loadedLimit(ServerLevel level, Vec3 eye, Vec3 direction, double range) {
        for (double distance = 0.0D; distance <= range; distance += 0.5D) {
            if (!level.hasChunkAt(BlockPos.containing(eye.add(direction.scale(distance))))) {
                return Math.max(0.0D, distance - 0.5D);
            }
        }
        return range;
    }

    private static boolean hasLoadedNeighbours(ServerLevel level, BlockPos pos) {
        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (!level.getChunkSource().hasChunk(chunkX + x, chunkZ + z)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean usingSpyglass(ServerPlayer player) {
        return player.isUsingItem() && player.getUseItem().is(Items.SPYGLASS);
    }

    private static UUID partnerOwner(Entity entity) {
        if (entity instanceof ServerPlayer) return entity.getUUID();
        return entity instanceof EntityMaid maid && maid.isTame() ? maid.getOwnerUUID() : null;
    }

    private static String kind(Entity entity, Roster.Team team) {
        UUID owner = partnerOwner(entity);
        return owner != null && team.players().contains(owner) ? "partner" : "entity";
    }

    private static boolean isResource(BlockState state) {
        return isOre(state) || isContainer(state);
    }

    private static boolean isOre(BlockState state) {
        return state.is(Tags.Blocks.ORES)
                || state.is(BlockTags.COAL_ORES) || state.is(BlockTags.IRON_ORES) || state.is(BlockTags.COPPER_ORES)
                || state.is(BlockTags.GOLD_ORES) || state.is(BlockTags.REDSTONE_ORES)
                || state.is(BlockTags.LAPIS_ORES) || state.is(BlockTags.DIAMOND_ORES)
                || state.is(BlockTags.EMERALD_ORES) || state.is(Blocks.ANCIENT_DEBRIS);
    }

    private static boolean isContainer(BlockState state) {
        return state.is(Tags.Blocks.CHESTS)
                || state.getBlock() instanceof ChestBlock
                || state.getBlock() instanceof BarrelBlock
                || state.getBlock() instanceof ShulkerBoxBlock
                || state.getBlock() instanceof AbstractFurnaceBlock
                || state.getBlock() instanceof HopperBlock
                || state.getBlock() instanceof DispenserBlock
                || state.getBlock() instanceof BrewingStandBlock
                || state.getBlock() instanceof CrafterBlock
                || state.getBlock() instanceof DecoratedPotBlock
                || state.getBlock() instanceof ChiseledBookShelfBlock;
    }

    private static void bind(MinecraftServer server) {
        if (boundServer != server) {
            MarkerStore.clear();
            EXPIRED.clear();
            boundServer = server;
        }
    }

    private static long now(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    private static boolean validPosition(Vec3 pos) {
        return pos != null && Double.isFinite(pos.x) && Double.isFinite(pos.y) && Double.isFinite(pos.z);
    }

    private static String cleanName(String name) {
        if (name == null) {
            return "";
        }
        String trimmed = name.strip();
        return trimmed.length() <= MAX_NAME_LENGTH ? trimmed : trimmed.substring(0, MAX_NAME_LENGTH);
    }

    private record Pick(Vec3 pos, String kind, String name, MarkerStore.Target target) {
    }

    private record PickResult(Pick pick, String error) {
    }

    private record Expiry(long at, int count, UUID id) {
    }
}

final class MarkersPickRules {
    static final double REACH_SQR = 32.0D * 32.0D;

    private MarkersPickRules() {
    }

    static String entityKind(boolean partner, boolean down) {
        return partner ? (down ? "down" : "partner") : "entity";
    }

    static String pickFailure(boolean hasHit, boolean loaded, boolean validPoint, double distanceSqr) {
        if (!hasHit || !loaded) {
            return "no_target";
        }
        if (!validPoint) {
            return "out_of_bounds";
        }
        if (distanceSqr > REACH_SQR) {
            return "no_target";
        }
        return null;
    }
}
