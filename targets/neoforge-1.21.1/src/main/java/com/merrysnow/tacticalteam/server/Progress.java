package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Progress {
    private static final Object LOCK = new Object();
    private static final String PREFIX = "support.";
    private static final String AREAS = AreaStore.PREFIX;
    private static final String DISCOVER = "discover";
    private static final String SHARE_SUPPLY = "share_supply";
    private static final String CALL_BOAT = "call_boat";
    private static final List<String> ACTIONS = List.of(DISCOVER, SHARE_SUPPLY, CALL_BOAT);
    private static final int COOLDOWN_TICKS = 1200;
    private static final double DISCOVER_RANGE = 32.0D;
    private static final double DISCOVER_RANGE_SQR = DISCOVER_RANGE * DISCOVER_RANGE;
    private static final double BOAT_RANGE = 24.0D;
    private static final double BOAT_RANGE_SQR = BOAT_RANGE * BOAT_RANGE;
    private static final int BOAT_WATER_RADIUS = 10;
    private static final double BOAT_WATER_RANGE_SQR = (double) BOAT_WATER_RADIUS * (double) BOAT_WATER_RADIUS;
    private static final double SHARE_RANGE = 8.0D;
    private static final double SHARE_RANGE_SQR = SHARE_RANGE * SHARE_RANGE;
    private static final float SHARE_HEAL = 4.0F;

    private Progress() {
    }

    public static String apply(ServerPlayer player, String action, String value) {
        if (player == null) {
            return "invalid_actor";
        }
        String normalized = action == null ? null : action.toLowerCase(Locale.ROOT);
        if (normalized == null || !ACTIONS.contains(normalized)) {
            return "invalid_action";
        }
        MinecraftServer server = player.serverLevel().getServer();
        if (server == null) {
            return "invalid_server";
        }
        if (server.getPlayerList().getPlayer(player.getUUID()) != player || player.isRemoved()) {
            return "player_offline";
        }
        if (player.isSpectator()) {
            return "spectator";
        }
        synchronized (LOCK) {
            TeamData data = TeamData.get(server);
            Roster.Team team = data.roster().team(player.getUUID());
            if (team == null) {
                return "not_in_team";
            }
            if (!unlocked(team, normalized)) {
                return "locked";
            }
            long now = server.overworld().getGameTime();
            if (now < stored(data, team.id()).getLong(normalized)) {
                return "cooldown";
            }
            String result = switch (normalized) {
                case DISCOVER -> discover(player, team);
                case SHARE_SUPPLY -> share(server, player, team);
                case CALL_BOAT -> boat(server, player, team);
                default -> "invalid_action";
            };
            if ("ok".equals(result)) {
                start(data, team.id(), normalized, now);
            }
            return result;
        }
    }

    public static void describe(ServerPlayer player, CompoundTag root) {
        if (player == null || root == null) {
            return;
        }
        MinecraftServer server = player.serverLevel().getServer();
        if (server == null) {
            return;
        }
        ListTag rows = new ListTag();
        synchronized (LOCK) {
            TeamData data = TeamData.get(server);
            Roster.Team team = data.roster().team(player.getUUID());
            long now = server.overworld().getGameTime();
            if (team != null) {
                CompoundTag areas = data.extra().getCompound(AREAS + team.id());
                root.putInt("areaCount", areas.size());
                root.putString("area", areaKey(player));
            }
            for (String action : ACTIONS) {
                CompoundTag row = new CompoundTag();
                row.putString("action", action);
                row.putBoolean("unlocked", team != null && unlocked(team, action));
                long until = team == null ? 0L : stored(data, team.id()).getLong(action);
                row.putLong("cooldown", Math.max(0L, until - now));
                rows.add(row);
            }
        }
        root.put("support", rows);
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        synchronized (LOCK) {
            TeamData data = TeamData.get(server);
            Roster roster = data.roster();
            long now = server.overworld().getGameTime();
            Set<UUID> teams = new HashSet<>();
            for (Roster.Team team : roster.teams()) {
                teams.add(team.id());
                if (unlocked(team, DISCOVER)) {
                    for (UUID id : team.players()) {
                        ServerPlayer player = server.getPlayerList().getPlayer(id);
                        if (player == null || player.isSpectator() || !player.isAlive() || Downed.isDown(server, id)) continue;
                        visit(data, team, player);
                    }
                }
            }
            boolean changed = false;
            for (String key : new ArrayList<>(data.extra().getAllKeys())) {
                boolean areas = key.startsWith(AREAS);
                if (!areas && !key.startsWith(PREFIX)) continue;
                UUID teamId;
                try {
                    teamId = UUID.fromString(key.substring(areas ? AREAS.length() : PREFIX.length()));
                } catch (IllegalArgumentException exception) {
                    continue;
                }
                if (!teams.contains(teamId)) {
                    data.extra().remove(key);
                    changed = true;
                    continue;
                }
                if (areas) continue;
                CompoundTag updated = data.extra().getCompound(key).copy();
                boolean cleared = false;
                for (String action : ACTIONS) {
                    if (updated.contains(action, Tag.TAG_LONG) && updated.getLong(action) <= now) {
                        updated.remove(action);
                        cleared = true;
                    }
                }
                if (!cleared) {
                    continue;
                }
                if (updated.isEmpty()) {
                    data.extra().remove(key);
                } else {
                    data.extra().put(key, updated);
                }
                changed = true;
            }
            if (changed) {
                data.setDirty();
            }
        }
    }

    public static void clear() {
        synchronized (LOCK) {
            // Cooldowns live in TeamData.extra(); there is no in-memory state to reset.
        }
    }

    private static String areaKey(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        return AreaStore.areaKey(player.level().dimension().location().toString(), pos.getX(), pos.getZ());
    }

    private static void visit(TeamData data, Roster.Team team, ServerPlayer player) {
        String area = areaKey(player);
        MinecraftServer server = player.serverLevel().getServer();
        if (!AreaStore.recordArea(data.extra(), team.id(), area, server.overworld().getGameTime())) return;
        data.stats().record(player.getUUID(), com.merrysnow.tacticalteam.core.ActionStat.AREA, 1);
        data.setDirty();
        for (UUID id : team.players()) {
            ServerPlayer member = server.getPlayerList().getPlayer(id);
            if (member != null) {
                String label = member.clientInformation().language().startsWith("zh_") ? "发现新区域：" : "New area: ";
                member.displayClientMessage(Component.literal(label + area), false);
            }
        }
    }

    private static String discover(ServerPlayer player, Roster.Team team) {
        ServerLevel level = player.serverLevel();
        List<Entity> found = level.getEntities(player, player.getBoundingBox().inflate(DISCOVER_RANGE),
                candidate -> candidate.isAlive() && !candidate.isRemoved() && !candidate.isSpectator()
                        && (!(candidate instanceof ItemEntity item) || !item.getItem().isEmpty())
                        && level.hasChunkAt(candidate.blockPosition())
                        && player.distanceToSqr(candidate) <= DISCOVER_RANGE_SQR);
        Set<UUID> down = new HashSet<>(team.players());
        for (Roster.Maid maid : team.maids()) down.add(maid.id());
        down.removeIf(id -> !Downed.isDown(level.getServer(), id));
        found.sort(Comparator.comparing((Entity entity) -> !down.contains(entity.getUUID()))
                .thenComparingDouble(entity -> player.distanceToSqr(entity))
                .thenComparing(Entity::getUUID));
        int added = 0;
        int attempted = found.size();
        boolean full = false;
        for (Entity entity : found) {
            String result = Markers.discover(player, entity);
            if ("ok".equals(result)) {
                added++;
            } else if ("mark_limit".equals(result)) {
                full = true;
                break;
            }
        }
        HitResult hit = full ? null : Markers.blockRay(level, player.getEyePosition(), player.getLookAngle(), DISCOVER_RANGE);
        if (hit != null && hit.getType() == HitResult.Type.BLOCK && hit instanceof BlockHitResult blockHit) {
            BlockPos pos = blockHit.getBlockPos();
            if (level.hasChunkAt(pos)) {
                attempted++;
                String result = Markers.discover(player, blockHit);
                if ("ok".equals(result)) {
                    added++;
                } else if ("mark_limit".equals(result)) {
                    full = true;
                }
            }
        }
        if (added > 0) {
            return "ok";
        }
        if (full) {
            return "mark_limit";
        }
        return attempted > 0 ? "duplicate" : "no_target";
    }

    private static String share(MinecraftServer server, ServerPlayer player, Roster.Team team) {
        LivingEntity target = nearestWounded(server, player, team);
        if (target == null) {
            return "no_target";
        }
        int slot = foodSlot(player);
        if (slot < 0) {
            return "no_supply";
        }
        float before = target.getHealth();
        target.heal(SHARE_HEAL);
        if (target.getHealth() <= before) {
            return "no_effect";
        }
        Inventory inventory = player.getInventory();
        ItemStack stack = inventory.getItem(slot);
        ItemStack consumed = stack.copyWithCount(1);
        stack.shrink(1);
        if (stack.isEmpty()) {
            inventory.setItem(slot, ItemStack.EMPTY);
        }
        inventory.setChanged();
        notifyTeam(server, team, Component.translatableWithFallback("tt.support.share_supply", "Shared supply")
                .append(Component.literal(" "))
                .append(consumed.getHoverName()));
        return "ok";
    }

    private static boolean availableForSupply(ServerLevel level, ServerPlayer member) {
        return member != null && member.isAlive() && !member.isRemoved() && !member.isSpectator()
                && member.level() == level && level.hasChunkAt(member.blockPosition());
    }

    private static LivingEntity nearestWounded(MinecraftServer server, ServerPlayer player, Roster.Team team) {
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (UUID id : team.players()) {
            if (id.equals(player.getUUID())) {
                continue;
            }
            ServerPlayer member = server.getPlayerList().getPlayer(id);
            if (!availableForSupply(player.serverLevel(), member)) continue;
            if (member.getHealth() >= member.getMaxHealth()
                    || Downed.isDown(server, id)) {
                continue;
            }
            double distance = player.distanceToSqr(member);
            if (distance > SHARE_RANGE_SQR) {
                continue;
            }
            if (closer(member, best, distance, bestDistance)) {
                best = member;
                bestDistance = distance;
            }
        }
        for (Roster.Maid ref : team.maids()) {
            ServerPlayer companionOwner = server.getPlayerList().getPlayer(ref.owner());
            if (!team.players().contains(ref.owner()) || !availableForSupply(player.serverLevel(), companionOwner)) {
                continue;
            }
            if (!(player.serverLevel().getEntity(ref.id()) instanceof EntityMaid maid) || maid.isRemoved() || !maid.isAlive()
                    || !maid.isTame()) {
                continue;
            }
            UUID owner = maid.getOwnerUUID();
            if (owner == null || !owner.equals(ref.owner())) {
                continue;
            }
            if (maid.level() != player.level() || maid.getHealth() >= maid.getMaxHealth()
                    || Downed.isDown(server, ref.id())) {
                continue;
            }
            double distance = player.distanceToSqr(maid);
            if (distance > SHARE_RANGE_SQR) {
                continue;
            }
            if (closer(maid, best, distance, bestDistance)) {
                best = maid;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static boolean closer(LivingEntity candidate, LivingEntity best, double distance, double bestDistance) {
        if (distance < bestDistance) {
            return true;
        }
        return distance == bestDistance && (best == null || candidate.getUUID().compareTo(best.getUUID()) < 0);
    }

    private static int foodSlot(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && stack.has(DataComponents.FOOD)) {
                return slot;
            }
        }
        return -1;
    }

    private static String boat(MinecraftServer server, ServerPlayer player, Roster.Team team) {
        ServerLevel level = player.serverLevel();
        List<Entity> boats = level.getEntitiesOfClass(Entity.class, player.getBoundingBox().inflate(BOAT_RANGE),
                candidate -> BoatAccess.callable(candidate) && level.hasChunkAt(candidate.blockPosition())
                        && player.distanceToSqr(candidate) <= BOAT_RANGE_SQR);
        if (boats.isEmpty()) {
            return "no_boat";
        }
        boats.sort(Comparator.comparingDouble((Entity candidate) -> player.distanceToSqr(candidate))
                .thenComparing(Entity::getUUID));
        Entity boat = boats.get(0);
        if (boat instanceof Boat vanillaBoat) {
            Vec3 spot = safeBoatWater(level, vanillaBoat, player);
            if (spot == null) {
                return "no_safe_water";
            }
            float yaw = (float) (Mth.atan2(player.getZ() - spot.z, player.getX() - spot.x)
                    * (180.0D / Math.PI)) - 90.0F;
            vanillaBoat.setPos(spot.x, spot.y, spot.z);
            vanillaBoat.setYRot(Mth.wrapDegrees(yaw));
            vanillaBoat.setXRot(0.0F);
            vanillaBoat.setDeltaMovement(Vec3.ZERO);
        }
        String mark = Markers.add(player, boat.getBoundingBox().getCenter(), "entity", boat.getDisplayName().getString());
        if (boat instanceof LimitlessVehicle && !"ok".equals(mark)) return mark;
        notifyTeam(server, team, Component.translatableWithFallback("tt.support.call_boat", "Vessel nearby")
                .append(Component.literal(" " + boat.getBlockX() + ", " + boat.getBlockY() + ", "
                        + boat.getBlockZ())));
        return "ok";
    }

    private static Vec3 safeBoatWater(ServerLevel level, Boat boat, ServerPlayer player) {
        BlockPos origin = player.blockPosition();
        Vec3 playerPos = player.position();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-BOAT_WATER_RADIUS, -BOAT_WATER_RADIUS,
                -BOAT_WATER_RADIUS), origin.offset(BOAT_WATER_RADIUS, BOAT_WATER_RADIUS, BOAT_WATER_RADIUS))) {
            double distance = playerPos.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
            if (distance > BOAT_WATER_RANGE_SQR) {
                continue;
            }
            if (distance > bestDistance || (distance == bestDistance && best != null
                    && pos.asLong() >= best.asLong())) {
                continue;
            }
            if (!safeBoatWaterAt(level, boat, pos)) {
                continue;
            }
            best = pos.immutable();
            bestDistance = distance;
        }
        if (best == null) {
            return null;
        }
        double y = best.getY() + level.getFluidState(best).getHeight(level, best)
                - (double) boat.getBbHeight() + 0.101D;
        return new Vec3(best.getX() + 0.5D, y, best.getZ() + 0.5D);
    }

    private static boolean safeBoatWaterAt(ServerLevel level, Boat boat, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || level.isOutsideBuildHeight(pos.above())) {
            return false;
        }
        if (!level.getWorldBorder().isWithinBounds(pos) || !level.hasChunkAt(pos)) {
            return false;
        }
        FluidState fluid = level.getFluidState(pos);
        if (!fluid.is(FluidTags.WATER) || !fluid.isSource() || !level.getFluidState(pos.above()).isEmpty()) {
            return false;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos water = pos.offset(dx, 0, dz);
                BlockPos above = water.above();
                if (!level.hasChunkAt(water) || !level.hasChunkAt(above)) {
                    return false;
                }
                if (!level.getWorldBorder().isWithinBounds(water)) {
                    return false;
                }
                FluidState state = level.getFluidState(water);
                if (!state.is(FluidTags.WATER) || !state.isSource()
                        || !level.getFluidState(above).isEmpty()) {
                    return false;
                }
                if (!level.getBlockState(water).getCollisionShape(level, water).isEmpty()
                        || !level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
                    return false;
                }
                if (level.getBlockState(water.below()).isAir()) {
                    return false;
                }
            }
        }
        double y = pos.getY() + fluid.getHeight(level, pos) - (double) boat.getBbHeight() + 0.101D;
        AABB box = boat.getDimensions(boat.getPose()).makeBoundingBox(pos.getX() + 0.5D, y,
                pos.getZ() + 0.5D);
        return level.getWorldBorder().isWithinBounds(box) && level.noCollision(boat, box);
    }

    private static void notifyTeam(MinecraftServer server, Roster.Team team, Component message) {
        for (UUID id : team.players()) {
            ServerPlayer member = server.getPlayerList().getPlayer(id);
            if (member != null) {
                member.displayClientMessage(message, false);
            }
        }
    }

    private static int level(Roster.Team team) {
        return Integer.bitCount(team.badges() & 7);
    }

    private static boolean unlocked(Roster.Team team, String action) {
        int required = switch (action) {
            case DISCOVER -> 1;
            case SHARE_SUPPLY -> 2;
            case CALL_BOAT -> 3;
            default -> Integer.MAX_VALUE;
        };
        return level(team) >= required;
    }

    private static CompoundTag stored(TeamData data, UUID teamId) {
        return data.extra().getCompound(PREFIX + teamId);
    }

    private static void start(TeamData data, UUID teamId, String action, long now) {
        String key = PREFIX + teamId;
        CompoundTag updated = data.extra().getCompound(key).copy();
        updated.putLong(action, now + COOLDOWN_TICKS);
        data.extra().put(key, updated);
        data.setDirty();
    }
}
