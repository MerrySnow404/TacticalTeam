package com.merrysnow.tacticalteam.server;

import static com.merrysnow.tacticalteam.core.RadioCue.*;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.core.RadioCue;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public final class CombatWatch {
    private final Map<UUID, Patrol> patrols = new HashMap<>();
    private long quietUntil, chatterAt;
    private UUID replyTo;

    private static class Patrol {
        long seen = -1, fought = -1;
        boolean mounted;
        String dimension;
        Set<UUID> visible = Set.of();
    }

    boolean alert(long now) { return quietUntil > now; }

    private static LivingEntity brainTarget(EntityMaid maid) {
        var brain = maid.getBrain();
        return brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET) ? brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) : null;
    }

    private static boolean hostile(EntityMaid maid, Entity other) {
        if (!(other instanceof LivingEntity living) || other instanceof Player || other instanceof EntityMaid
                || other.isSpectator() || maid.isAlliedTo(other)) return false;
        return other instanceof Enemy || maid.getTarget() == other || other instanceof Mob mob && mob.getTarget() == maid
                || brainTarget(maid) == living;
    }

    static void damage(LivingEntity hurt, Entity attacker) {
        if (attacker instanceof EntityMaid maid && hostile(maid, hurt) && !GunnerDuty.onStation(maid)) engaged(maid);
        if (attacker instanceof ServerPlayer player && !player.isSpectator() && player.isAlive()
                && hurt instanceof Enemy && !(hurt instanceof EntityMaid) && !(hurt instanceof Player) && !player.isAlliedTo(hurt)) {
            MinecraftServer server = player.serverLevel().getServer();
            Roster.Team team = TeamData.get(server).roster().team(player.getUUID());
            if (team != null && !Downed.isDown(server, player.getUUID())) {
                var channel = Comms.channel(server, team);
                long now = server.overworld().getGameTime();
                channel.watch.quietUntil = now + 160;
                if (channel.allow("player:" + player.getUUID(), now, 600))
                    channel.send(server, player.getUUID(), ENGAGING, player.getUUID(), player, null, 0, "");
            }
        }
        if (!(hurt instanceof EntityMaid || hurt instanceof ServerPlayer) || !(attacker instanceof LivingEntity)
                || attacker instanceof Player || attacker instanceof EntityMaid || hurt.isAlliedTo(attacker)
                || !hurt.isAlive() || hurt.isSpectator()) return;
        if (hurt instanceof EntityMaid maid && !hostile(maid, attacker)) return;
        if (hurt instanceof Player && !(attacker instanceof Enemy || attacker instanceof Mob mob && mob.getTarget() == hurt)) return;
        MinecraftServer server = hurt.getServer();
        Roster.Team team = Comms.team(server, hurt.getUUID());
        if (team == null || Downed.isDown(server, hurt.getUUID())) return;
        if (hurt instanceof EntityMaid maid && !eligible(server, team, maid)) return;
        Comms.Channel channel = Comms.channel(server, team);
        channel.watch.quietUntil = server.overworld().getGameTime() + 160;
        channel.send(server, hurt.getUUID(), hurt.getHealth() <= hurt.getMaxHealth() * .3 ? HELP : HIT,
                hurt.getUUID(), hurt, null, 0, "");
    }

    public static void fired(LivingEntity shooter) {
        if (!(shooter instanceof EntityMaid maid) || !(maid.level() instanceof ServerLevel level)) return;
        LivingEntity target = maid.getTarget();
        if (target == null) target = brainTarget(maid);
        if (hostile(maid, target) && target.isAlive() && !target.isInvisible() && target.level() == level
                && Markers.visible(level, maid.getEyePosition(), target.getBoundingBox().getCenter())) engaged(maid);
    }

    private static boolean eligible(MinecraftServer server, Roster.Team team, EntityMaid maid) {
        if (team == null || !maid.isAlive() || !maid.isTame() || maid.getOwnerUUID() == null) return false;
        ServerPlayer owner = server.getPlayerList().getPlayer(maid.getOwnerUUID());
        return owner != null && owner.level() == maid.level() && !owner.isSpectator()
                && team.maids().stream().anyMatch(ref -> ref.id().equals(maid.getUUID()) && ref.owner().equals(owner.getUUID()))
                && !Downed.isDown(server, maid.getUUID());
    }

    private static void engaged(EntityMaid maid) {
        MinecraftServer server = maid.getServer();
        if (server == null || !server.isSameThread()) return;
        Roster.Team team = Comms.team(server, maid.getUUID());
        if (!eligible(server, team, maid)) return;
        var channel = Comms.channel(server, team);
        long now = server.overworld().getGameTime();
        Patrol patrol = channel.watch.patrol(maid);
        channel.watch.quietUntil = now + 160;
        if (patrol.fought < 0 && channel.allow("fight:" + patrol.dimension, now, 100))
            channel.send(server, maid.getUUID(), ENGAGING, maid.getUUID(), maid, null, 0, "");
        patrol.fought = now;
    }

    private Patrol patrol(EntityMaid maid) {
        String dim = maid.level().dimension().location().toString();
        Patrol patrol = patrols.get(maid.getUUID());
        if (patrol == null || !dim.equals(patrol.dimension)) {
            patrol = new Patrol();
            patrol.dimension = dim;
            patrols.put(maid.getUUID(), patrol);
        }
        return patrol;
    }

    void tick(MinecraftServer server, Roster.Team team, Comms.Channel channel, long now) {
        if (now % 10 != Math.floorMod(team.id().hashCode(), 10)) return;
        List<EntityMaid> available = new ArrayList<>();
        Set<UUID> active = new HashSet<>();
        for (Roster.Maid ref : team.maids()) {
            ServerPlayer owner = server.getPlayerList().getPlayer(ref.owner());
            if (owner == null || !(owner.serverLevel().getEntity(ref.id()) instanceof EntityMaid maid)
                    || !eligible(server, team, maid) || maid.isSleeping()) continue;
            active.add(ref.id());
            Patrol patrol = patrol(maid);
            if (patrol.mounted != maid.isPassenger()) {
                patrol.mounted = maid.isPassenger();
                if (!GunnerDuty.onStation(maid)) Comms.report(maid, patrol.mounted ? ABOARD : DISEMBARK);
            }
            observe(owner.serverLevel(), channel, maid, patrol, now);
            if (!owner.isShiftKeyDown() && !Aid.busy(server, ref.id())) available.add(maid);
        }
        patrols.keySet().retainAll(active);
        if (chatterAt == 0) chatterAt = now + 2400 + server.overworld().random.nextInt(3601);
        if (alert(now) || !channel.entries.isEmpty() || available.isEmpty()) {
            if (replyTo != null && (alert(now) || available.isEmpty() || channel.entries.stream().anyMatch(e -> e.getInt("priority") > 0))) {
                replyTo = null;
                chatterAt = now + 2400;
            }
            return;
        }
        if (now < chatterAt) return;
        chatterAt = now + 2400 + server.overworld().random.nextInt(3601);
        if (replyTo != null) {
            available.stream().filter(m -> !m.getUUID().equals(replyTo)).findFirst().ifPresent(m -> Comms.report(m, REPLY));
            replyTo = null;
        } else {
            EntityMaid speaker = available.get(server.overworld().random.nextInt(available.size()));
            Comms.report(speaker, CHATTER);
            if (available.size() > 1) {
                replyTo = speaker.getUUID();
                chatterAt = now + 100;
            }
        }
    }

    private void observe(ServerLevel level, Comms.Channel channel, EntityMaid maid, Patrol patrol, long now) {
        var candidates = level.getEntitiesOfClass(Mob.class, maid.getBoundingBox().inflate(24),
                mob -> mob.isAlive() && !mob.isInvisible() && mob.distanceToSqr(maid) <= 576 && hostile(maid, mob));
        candidates.sort(Comparator.comparingDouble(maid::distanceToSqr));
        var visible = candidates.stream().limit(8).filter(mob -> Markers.visible(level, maid.getEyePosition(),
                mob.getBoundingBox().getCenter())).toList();
        if (!visible.isEmpty()) {
            quietUntil = now + 160;
            patrol.seen = now;
            contacts(channel, maid, maid, visible, patrol.visible, now, CONTACT);
            patrol.visible = new HashSet<>();
            visible.forEach(m -> patrol.visible.add(m.getUUID()));
        } else if (patrol.seen >= 0 && now - patrol.seen >= 60) {
            if (patrol.fought < 0 && channel.allow("lost:" + patrol.dimension, now, 160))
                channel.send(level.getServer(), maid.getUUID(), LOST, maid.getUUID(), maid, null, 0, "");
            patrol.seen = -1;
            patrol.visible = Set.of();
        }
        if (patrol.fought >= 0 && now - patrol.fought >= 160 && patrol.seen < 0 && !alert(now)) {
            if (channel.allow("clear:" + patrol.dimension, now, 160))
                channel.send(level.getServer(), maid.getUUID(), CLEAR, maid.getUUID(), maid, null, 0, "");
            patrol.fought = -1;
        }
    }

    static void contacts(Comms.Channel channel, Entity actor, Entity observer, List<Mob> visible,
                         Set<UUID> previous, long now, RadioCue cue) {
        channel.watch.quietUntil = now + 160;
        Mob first = null;
        int count = 0;
        for (Mob mob : visible) {
            if (previous.contains(mob.getUUID()) || !channel.allow("seen:" + mob.getUUID(), now, 400)) continue;
            if (first == null) first = mob;
            count++;
        }
        if (first != null && channel.allow("contact:" + observer.level().dimension().location(), now, 60))
            channel.send(actor.getServer(), actor.getUUID(), cue, first.getUUID(), observer, first.position(), count, "");
    }
}
