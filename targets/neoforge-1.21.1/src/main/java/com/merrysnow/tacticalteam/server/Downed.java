package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidDeathEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.core.RescueTimer;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class Downed {
    // extra.downed.<uuid> = { until: absolute game time, guard: absolute anti-loop time, x/z/dim: player anchor }
    private static final String ROOT = "downed";
    private static final String UNTIL = "until";
    private static final String GUARD = "guard";
    private static final String ANCHOR_X = "x";
    private static final String ANCHOR_Z = "z";
    private static final String ANCHOR_DIM = "dim";
    private static final double ANCHOR_EPSILON_SQR = 0.0004D;
    private static final double ANCHOR_TELEPORT_SQR = 1.0D;
    private static final long DOWN_TICKS = 400L;
    private static final long GUARD_TICKS = 1200L;
    private static final float HOLD_HEALTH = 1.0F;

    private Downed() {
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        TeamData data = TeamData.get(server);
        CompoundTag entries = read(data);
        if (entries.isEmpty()) {
            return;
        }
        long now = server.overworld().getGameTime();
        for (String key : new ArrayList<>(entries.getAllKeys())) {
            if (!entries.contains(key)) {
                continue;
            }
            UUID id = parse(key);
            if (id == null) {
                entries.remove(key);
                save(data, entries);
                continue;
            }
            CompoundTag entry = compound(entries, key);
            long until = entry.getLong(UNTIL);
            long guard = entry.getLong(GUARD);
            if (until <= 0L) {
                if (guard <= now) {
                    entries.remove(key);
                    save(data, entries);
                }
                continue;
            }
            LivingEntity entity = find(server, id);
            if (entity == null) {
                continue;
            }
            if (entity.isRemoved()) {
                entry.putLong(UNTIL, 0L);
                if (guard <= now) {
                    entries.remove(key);
                } else {
                    entries.put(key, entry);
                }
                save(data, entries);
                continue;
            }
            if (now < until) {
                hold(entity);
                entries = read(data);
                continue;
            }
            expire(entity);
            entries = read(data);
        }
    }

    public static boolean isDown(MinecraftServer server, UUID id) {
        if (server == null || id == null) {
            return false;
        }
        return isDown(TeamData.get(server), id, server.overworld().getGameTime());
    }

    public static boolean revive(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide() || entity.isRemoved() || !entity.isAlive()) {
            return false;
        }
        MinecraftServer server = entity.getServer();
        if (server == null) {
            return false;
        }
        long now = server.overworld().getGameTime();
        TeamData data = TeamData.get(server);
        CompoundTag entries = read(data);
        String key = entity.getUUID().toString();
        CompoundTag entry = compound(entries, key);
        if (entry.getLong(UNTIL) <= now) {
            return false;
        }
        entry.putLong(UNTIL, 0L);
        entry.putLong(GUARD, now + GUARD_TICKS);
        entries.put(key, entry);
        save(data, entries);

        float restored = (float) RescueTimer.restored(entity.getMaxHealth());
        if (entity instanceof ServerPlayer player) ActionStats.count(player, com.merrysnow.tacticalteam.core.ActionStat.REVIVED);
        entity.setHealth(Math.max(HOLD_HEALTH, restored));
        entity.setSprinting(false);
        return true;
    }

    public static long until(MinecraftServer server, UUID id) {
        if (server == null || id == null) {
            return 0L;
        }
        return compound(read(TeamData.get(server)), id.toString()).getLong(UNTIL);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)
                || player.level().isClientSide()) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        TeamData data = TeamData.get(server);
        long now = server.overworld().getGameTime();
        UUID id = player.getUUID();
        if (forced(event.getSource())) {
            clearDown(data, id, now);
            return;
        }
        CompoundTag entry = compound(read(data), id.toString());
        if (entry.getLong(UNTIL) > now) {
            event.setCanceled(true);
            hold(player);
            return;
        }
        if (entry.getLong(GUARD) > now) {
            return;
        }
        Roster.Team team = data.roster().team(id);
        if (!hasRescuer(server, data, team, id, player.level(), now)) {
            return;
        }
        startDown(data, player, now);
        ActionStats.count(player, com.merrysnow.tacticalteam.core.ActionStat.DOWN);
        event.setCanceled(true);
        hold(player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMaidDeath(MaidDeathEvent event) {
        if (event.isCanceled()) {
            return;
        }
        EntityMaid maid = event.getMaid();
        if (maid == null || maid.level().isClientSide()) {
            return;
        }
        MinecraftServer server = maid.getServer();
        if (server == null) {
            return;
        }
        TeamData data = TeamData.get(server);
        long now = server.overworld().getGameTime();
        UUID id = maid.getUUID();
        if (forced(event.getSource())) {
            clearDown(data, id, now);
            return;
        }
        CompoundTag entry = compound(read(data), id.toString());
        if (entry.getLong(UNTIL) > now) {
            event.setCanceled(true);
            hold(maid);
            return;
        }
        if (entry.getLong(GUARD) > now) {
            return;
        }
        Roster.Team team = maidTeam(data.roster(), id, maid);
        if (!hasRescuer(server, data, team, id, maid.level(), now)) {
            return;
        }
        startDown(data, maid, now);
        event.setCanceled(true);
        hold(maid);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && downed(player)) {
            hold(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        MinecraftServer server = entity.getServer();
        if (server == null) {
            return;
        }
        DamageSource source = event.getSource();
        if (forced(source)) {
            return;
        }
        if (isDown(server, entity.getUUID())) {
            event.setCanceled(true);
            return;
        }
        if (source.getEntity() instanceof LivingEntity attacker && isDown(server, attacker.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHeal(LivingHealEvent event) {
        if (downed(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseItem(LivingEntityUseItemEvent.Start event) {
        cancel(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onUseItemTick(LivingEntityUseItemEvent.Tick event) {
        cancel(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        cancel(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        cancel(event, event.getPlayer());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        cancel(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        cancel(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        cancel(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        cancel(event, event.getEntity());
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        cancel(event, event.getEntity());
    }

    private static void cancel(ICancellableEvent event, Entity entity) {
        if (downed(entity)) {
            event.setCanceled(true);
        }
    }

    private static boolean downed(Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return false;
        }
        MinecraftServer server = entity.getServer();
        return server != null && isDown(server, entity.getUUID());
    }

    private static boolean isDown(TeamData data, UUID id, long now) {
        CompoundTag entry = compound(read(data), id.toString());
        long until = entry.getLong(UNTIL);
        return until > 0L && now < until;
    }

    private static boolean hasRescuer(MinecraftServer server, TeamData data, Roster.Team team, UUID target,
            Level level, long now) {
        if (team == null) {
            return false;
        }
        for (UUID member : team.players()) {
            if (member.equals(target)) {
                continue;
            }
            ServerPlayer player = server.getPlayerList().getPlayer(member);
            if (player == null || player.isRemoved() || !player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (!player.level().dimension().equals(level.dimension())) {
                continue;
            }
            if (isDown(data, member, now)) {
                continue;
            }
            return true;
        }
        for (Roster.Maid ref : team.maids()) {
            if (ref.id().equals(target)) {
                continue;
            }
            EntityMaid maid = findMaid(server, ref.id());
            if (!validMaid(server, team, ref, maid)) {
                continue;
            }
            if (!maid.level().dimension().equals(level.dimension()) || isDown(data, ref.id(), now)) {
                continue;
            }
            return true;
        }
        return false;
    }

    private static boolean validMaid(MinecraftServer server, Roster.Team team, Roster.Maid ref, EntityMaid maid) {
        if (maid == null || maid.isRemoved() || !maid.isAlive() || !maid.isTame()
                || maid.isMaidInSittingPose() || maid.isSleeping() || maid.isLeashed()) {
            return false;
        }
        UUID owner = maid.getOwnerUUID();
        if (owner == null || !owner.equals(ref.owner()) || !team.players().contains(owner)) {
            return false;
        }
        ServerPlayer ownerPlayer = server.getPlayerList().getPlayer(owner);
        return ownerPlayer != null && !ownerPlayer.isRemoved() && maid.level() == ownerPlayer.level();
    }

    private static Roster.Team maidTeam(Roster roster, UUID id, EntityMaid maid) {
        if (!maid.isTame()) {
            return null;
        }
        UUID owner = maid.getOwnerUUID();
        if (owner == null) {
            return null;
        }
        Roster.Team team = roster.team(owner);
        if (team == null || !team.players().contains(owner)) {
            return null;
        }
        for (Roster.Maid ref : team.maids()) {
            if (ref.id().equals(id) && ref.owner().equals(owner)) {
                return team;
            }
        }
        return null;
    }

    private static void startDown(TeamData data, LivingEntity entity, long now) {
        CompoundTag entries = read(data);
        String key = entity.getUUID().toString();
        CompoundTag entry = compound(entries, key);
        entry.putLong(UNTIL, now + DOWN_TICKS);
        if (entry.getLong(GUARD) <= now) {
            entry.remove(GUARD);
        }
        if (entity instanceof ServerPlayer player) {
            entry.putDouble(ANCHOR_X, player.getX());
            entry.putDouble(ANCHOR_Z, player.getZ());
            entry.putString(ANCHOR_DIM, player.level().dimension().location().toString());
        }
        entries.put(key, entry);
        save(data, entries);
    }

    private static void clearDown(TeamData data, UUID id, long now) {
        CompoundTag entries = read(data);
        String key = id.toString();
        if (!entries.contains(key)) {
            return;
        }
        CompoundTag entry = compound(entries, key);
        if (entry.getLong(UNTIL) <= 0L) {
            return;
        }
        entry.putLong(UNTIL, 0L);
        if (entry.getLong(GUARD) <= now) {
            entries.remove(key);
        } else {
            entries.put(key, entry);
        }
        save(data, entries);
    }

    private static void hold(LivingEntity entity) {
        if (entity.isRemoved()) {
            return;
        }
        float health = Math.min(HOLD_HEALTH, entity.getMaxHealth());
        if (health > 0.0F) {
            entity.setHealth(health);
        }
        if (entity.isUsingItem()) {
            entity.stopUsingItem();
        }
        entity.setSprinting(false);
        Vec3 delta = entity.getDeltaMovement();
        entity.setDeltaMovement(0.0D, Math.min(0.0D, delta.y), 0.0D);
        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
        }
        if (entity instanceof ServerPlayer player) {
            player.setShiftKeyDown(false);
            anchor(player);
        }
    }

    private static void anchor(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        TeamData data = TeamData.get(server);
        CompoundTag entries = read(data);
        String key = player.getUUID().toString();
        CompoundTag entry = compound(entries, key);
        if (!entry.contains(ANCHOR_X, Tag.TAG_DOUBLE) || !entry.contains(ANCHOR_Z, Tag.TAG_DOUBLE)
                || !entry.contains(ANCHOR_DIM, Tag.TAG_STRING)) {
            return;
        }
        if (!entry.getString(ANCHOR_DIM).equals(player.level().dimension().location().toString())) {
            entry.putString(ANCHOR_DIM, player.level().dimension().location().toString());
            entry.putDouble(ANCHOR_X, player.getX());
            entry.putDouble(ANCHOR_Z, player.getZ());
            entries.put(key, entry);
            save(data, entries);
            return;
        }
        double x = entry.getDouble(ANCHOR_X);
        double z = entry.getDouble(ANCHOR_Z);
        double dx = player.getX() - x;
        double dz = player.getZ() - z;
        double distanceSqr = dx * dx + dz * dz;
        if (distanceSqr > ANCHOR_TELEPORT_SQR) {
            entry.putDouble(ANCHOR_X, player.getX());
            entry.putDouble(ANCHOR_Z, player.getZ());
            entries.put(key, entry);
            save(data, entries);
            return;
        }
        if (distanceSqr > ANCHOR_EPSILON_SQR) {
            player.teleportTo(x, player.getY(), z);
        }
    }

    private static void expire(LivingEntity entity) {
        MinecraftServer server = entity.getServer();
        if (server == null) {
            return;
        }
        DamageSource source = entity.damageSources().genericKill();
        entity.hurt(source, Float.MAX_VALUE);
        if (!entity.isRemoved() && entity.isAlive() && !entity.isDeadOrDying()) {
            entity.setHealth(0.0F);
            entity.die(source);
        }
    }

    private static boolean forced(DamageSource source) {
        return source == null
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || source.is(DamageTypes.FELL_OUT_OF_WORLD)
                || source.is(DamageTypes.GENERIC_KILL)
                || source.is(DamageTypes.OUTSIDE_BORDER);
    }

    private static LivingEntity find(MinecraftServer server, UUID id) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(id);
            if (entity instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    private static EntityMaid findMaid(MinecraftServer server, UUID id) {
        return find(server, id) instanceof EntityMaid maid ? maid : null;
    }

    private static UUID parse(String key) {
        try {
            return UUID.fromString(key);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static CompoundTag read(TeamData data) {
        Tag tag = data.extra().get(ROOT);
        return tag instanceof CompoundTag value ? value.copy() : new CompoundTag();
    }

    private static CompoundTag compound(CompoundTag entries, String key) {
        Tag tag = entries.get(key);
        return tag instanceof CompoundTag value ? value : new CompoundTag();
    }

    private static void save(TeamData data, CompoundTag entries) {
        data.extra().put(ROOT, entries.copy());
        data.setDirty();
    }
}
