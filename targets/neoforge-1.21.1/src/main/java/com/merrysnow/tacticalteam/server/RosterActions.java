package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidTamedEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.core.Roster;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class RosterActions {
    private static final String OK = "ok";
    private static final double BIND_RANGE_SQR = 64.0D;

    private RosterActions() {
    }

    public static String apply(ServerPlayer actor, String action, UUID target, String value) {
        if (actor == null) {
            return "invalid_actor";
        }
        if (action == null) {
            return "invalid_action";
        }
        MinecraftServer server = actor.serverLevel().getServer();
        if (server == null) {
            return "invalid_server";
        }
        TeamData data = TeamData.get(server);
        Roster roster = data.roster();
        long now = server.overworld().getGameTime();
        String result;
        switch (action) {
            case "create" -> result = roster.create(actor.getUUID());
            case "invite" -> {
                if (target == null) {
                    return "invalid_target";
                }
                if (server.getPlayerList().getPlayer(target) == null) {
                    return "player_offline";
                }
                result = roster.invite(actor.getUUID(), target, now);
            }
            case "accept" -> {
                if (target == null) {
                    return "invalid_team";
                }
                result = roster.accept(actor.getUUID(), target, now);
            }
            case "decline" -> result = roster.decline(actor.getUUID(), now);
            case "transfer", "kick", "leave", "disband" ->
                    result = roster.manage(actor.getUUID(), action, target);
            case "bind" -> result = bind(roster, actor, target);
            case "unbind" -> {
                if (target == null) {
                    return "invalid_maid";
                }
                result = roster.unbind(actor.getUUID(), target);
            }
            case "group" -> result = group(roster, actor, target, value);
            case "formation" -> {
                if (value == null) {
                    return "invalid_formation";
                }
                result = roster.formation(actor.getUUID(), value);
            }
            default -> {
                return "invalid_action";
            }
        }
        if (OK.equals(result)) {
            GunnerDuty.prune(data);
            switch (action) {
                case "transfer", "kick", "leave", "disband", "unbind" -> Orders.rosterChanged(server, data);
            }
            data.setDirty();
        }
        return result;
    }

    public static boolean reconcile(EntityMaid maid) {
        if (maid == null || maid.isRemoved()) {
            return false;
        }
        if (maid.level() instanceof ServerLevel level) {
            return reconcile(maid, level);
        }
        return false;
    }

    @SubscribeEvent
    public static void onMaidTamed(MaidTamedEvent event) {
        reconcile(event.getMaid());
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof EntityMaid maid && event.getLevel() instanceof ServerLevel level) {
            reconcile(maid, level);
        }
    }

    private static boolean reconcile(EntityMaid maid, ServerLevel level) {
        MinecraftServer server = level.getServer();
        if (server == null) {
            return false;
        }
        UUID actualOwner = maid.isTame() ? maid.getOwnerUUID() : null;
        TeamData data = TeamData.get(server);
        boolean removed = data.roster().reconcile(maid.getUUID(), actualOwner);
        if (removed) {
            GunnerDuty.prune(data);
            Orders.rosterChanged(server, data);
            data.setDirty();
        }
        return removed;
    }

    private static String bind(Roster roster, ServerPlayer actor, UUID maidId) {
        if (maidId == null) {
            return "invalid_maid";
        }
        ServerLevel actorLevel = actor.serverLevel();
        Entity entity = actorLevel.getEntity(maidId);
        if (entity == null) {
            for (ServerLevel level : actorLevel.getServer().getAllLevels()) {
                if (level != actorLevel && level.getEntity(maidId) != null) {
                    return "wrong_dimension";
                }
            }
            return "maid_not_found";
        }
        if (!(entity instanceof EntityMaid maid)) {
            return "invalid_maid";
        }
        if (!maid.isTame()) {
            return "maid_untamed";
        }
        if (!maid.isAlive()) {
            return "maid_dead";
        }
        UUID actualOwner = maid.getOwnerUUID();
        if (actualOwner == null) {
            return "maid_untamed";
        }
        boolean reachable = maid.distanceToSqr(actor) <= BIND_RANGE_SQR;
        return roster.bind(actor.getUUID(), maidId, actualOwner, reachable);
    }

    private static String group(Roster roster, ServerPlayer actor, UUID maidId, String group) {
        if (maidId == null) {
            return "invalid_maid";
        }
        EntityMaid maid = findLoadedMaid(actor.serverLevel().getServer(), maidId);
        if (maid == null) {
            return "maid_not_found";
        }
        if (!maid.isTame()) {
            return "maid_untamed";
        }
        UUID actualOwner = maid.getOwnerUUID();
        if (actualOwner == null || !actualOwner.equals(actor.getUUID())) {
            return "not_owner";
        }
        return roster.group(actor.getUUID(), maidId, group);
    }

    private static EntityMaid findLoadedMaid(MinecraftServer server, UUID maidId) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntity(maidId) instanceof EntityMaid maid) {
                return maid;
            }
        }
        return null;
    }
}
