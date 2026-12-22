package com.merrysnow.tacticalteam.server;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Pose;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = TacticalTeamNeoForge121.MOD_ID)
public final class QuietFollow {
    private static final Object LOCK = new Object();
    private static final Map<ServerLevel, Map<UUID, State>> STATES = new WeakHashMap<>();

    private QuietFollow() {
    }

    public static void update(EntityMaid maid, boolean enabled) {
        if (maid == null) {
            return;
        }
        if (!(maid.level() instanceof ServerLevel level)) {
            return;
        }
        synchronized (LOCK) {
            UUID maidId = maid.getUUID();
            if (!enabled || maid.isRemoved() || !maid.isAlive()) {
                restore(level, maidId, maid);
                return;
            }
            State state = state(level, maidId);
            if (state == null) {
                if (maid.isSleeping()) {
                    return;
                }
                state = new State(maid.isShiftKeyDown(), maid.getPose(), maid.isSilent());
                STATES.computeIfAbsent(level, ignored -> new HashMap<>()).put(maidId, state);
            }
            if (!maid.isSleeping()) {
                apply(maid, state);
            }
        }
    }

    public static boolean active(EntityMaid maid) {
        if (maid == null) {
            return false;
        }
        if (!(maid.level() instanceof ServerLevel level)) {
            return false;
        }
        synchronized (LOCK) {
            return state(level, maid.getUUID()) != null;
        }
    }

    public static void overrideSavedSilent(EntityMaid maid, CompoundTag tag) {
        if (maid == null || tag == null) {
            return;
        }
        if (!(maid.level() instanceof ServerLevel level)) {
            return;
        }
        synchronized (LOCK) {
            State state = state(level, maid.getUUID());
            if (state == null) {
                return;
            }
            if (state.originalSilent) {
                tag.putBoolean("Silent", true);
            } else {
                tag.remove("Silent");
            }
        }
    }

    public static void clientTick(EntityMaid maid) {
        if (maid == null || !maid.level().isClientSide()) {
            return;
        }
        if (!((Object) maid instanceof QuietMarker marker)) {
            return;
        }
        boolean mirrored = marker.tacticalteam$isClientMirrored();
        boolean signal = marker.tacticalteam$isQuietSynced()
                && !maid.isSleeping()
                && maid.isShiftKeyDown()
                && maid.getPose() == Pose.CROUCHING;
        if (signal) {
            if (!mirrored) {
                marker.tacticalteam$setClientMirrored(true);
                marker.tacticalteam$setClientRestoreSilent(maid.isSilent());
            }
            if (!maid.isSilent()) {
                maid.setSilent(true);
            }
        } else if (mirrored) {
            marker.tacticalteam$setClientMirrored(false);
            if (!maid.isSleeping()) {
                boolean restore = marker.tacticalteam$getClientRestoreSilent();
                if (maid.isSilent() != restore) {
                    maid.setSilent(restore);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof EntityMaid maid)) {
            return;
        }
        if (!(maid.level() instanceof ServerLevel level)) {
            return;
        }
        synchronized (LOCK) {
            UUID maidId = maid.getUUID();
            State state = state(level, maidId);
            if (state == null) {
                return;
            }
            if (maid.isRemoved() || !maid.isAlive()) {
                restore(level, maidId, maid);
                return;
            }
            if (maid.isSleeping()) {
                return;
            }
            apply(maid, state);
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof EntityMaid maid)) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        synchronized (LOCK) {
            restore(level, maid.getUUID(), maid);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        synchronized (LOCK) {
            if (STATES.isEmpty()) {
                return;
            }
            List<ServerLevel> levels = new ArrayList<>();
            for (ServerLevel level : STATES.keySet()) {
                if (level != null && level.getServer() == event.getServer()) {
                    levels.add(level);
                }
            }
            for (ServerLevel level : levels) {
                Map<UUID, State> states = STATES.remove(level);
                if (states == null) {
                    continue;
                }
                for (Map.Entry<UUID, State> entry : states.entrySet()) {
                    if (level.getEntity(entry.getKey()) instanceof EntityMaid maid) {
                        restoreRaw(maid, entry.getValue());
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getEntity() instanceof EntityMaid maid && active(maid)) {
            event.setCanceled(true);
        }
    }

    private static void apply(EntityMaid maid, State state) {
        if (!maid.isSilent()) {
            maid.setSilent(true);
        }
        if (!maid.isShiftKeyDown()) {
            maid.setShiftKeyDown(true);
        }
        if (state.originalPose == Pose.STANDING && maid.getPose() == Pose.STANDING) {
            maid.setPose(Pose.CROUCHING);
        }
        if ((Object) maid instanceof QuietMarker marker && !marker.tacticalteam$isQuietSynced()) {
            marker.tacticalteam$setQuietSynced(true);
        }
    }

    private static void restore(ServerLevel level, UUID maidId, EntityMaid maid) {
        State state = removeState(level, maidId);
        if (state != null) {
            restoreRaw(maid, state);
        }
    }

    private static void restoreRaw(EntityMaid maid, State state) {
        if (maid.getPose() != state.originalPose) {
            maid.setPose(state.originalPose);
        }
        if (maid.isShiftKeyDown() != state.originalShiftKeyDown) {
            maid.setShiftKeyDown(state.originalShiftKeyDown);
        }
        if (maid.isSilent() != state.originalSilent) {
            maid.setSilent(state.originalSilent);
        }
        if ((Object) maid instanceof QuietMarker marker && marker.tacticalteam$isQuietSynced()) {
            marker.tacticalteam$setQuietSynced(false);
        }
    }

    private static State state(ServerLevel level, UUID maidId) {
        Map<UUID, State> states = STATES.get(level);
        return states == null ? null : states.get(maidId);
    }

    private static State removeState(ServerLevel level, UUID maidId) {
        Map<UUID, State> states = STATES.get(level);
        if (states == null) {
            return null;
        }
        State state = states.remove(maidId);
        if (states.isEmpty()) {
            STATES.remove(level);
        }
        return state;
    }

    public interface QuietMarker {
        void tacticalteam$setQuietSynced(boolean value);

        boolean tacticalteam$isQuietSynced();

        void tacticalteam$setClientMirrored(boolean value);

        boolean tacticalteam$isClientMirrored();

        void tacticalteam$setClientRestoreSilent(boolean value);

        boolean tacticalteam$getClientRestoreSilent();
    }

    private static final class State {
        private final boolean originalShiftKeyDown;
        private final Pose originalPose;
        private final boolean originalSilent;

        private State(boolean originalShiftKeyDown, Pose originalPose, boolean originalSilent) {
            this.originalShiftKeyDown = originalShiftKeyDown;
            this.originalPose = originalPose;
            this.originalSilent = originalSilent;
        }
    }
}
