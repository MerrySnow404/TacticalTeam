package com.merrysnow.tacticalteam.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.server.QuietFollow;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityMaid.class)
public abstract class MaidQuietSaveMixin implements QuietFollow.QuietMarker {
    @Unique
    private static final EntityDataAccessor<Boolean> tacticalteam$DATA_QUIET =
            SynchedEntityData.defineId(EntityMaid.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private boolean tacticalteam$clientMirrored;
    @Unique
    private boolean tacticalteam$clientRestoreSilent;

    @Inject(method = "defineSynchedData(Lnet/minecraft/network/syncher/SynchedEntityData$Builder;)V", at = @At("TAIL"))
    private void tacticalteam$defineQuiet(SynchedEntityData.Builder builder, CallbackInfo callback) {
        builder.define(tacticalteam$DATA_QUIET, false);
    }

    @Override
    public void tacticalteam$setQuietSynced(boolean value) {
        ((EntityMaid) (Object) this).getEntityData().set(tacticalteam$DATA_QUIET, value);
    }

    @Override
    public boolean tacticalteam$isQuietSynced() {
        return ((EntityMaid) (Object) this).getEntityData().get(tacticalteam$DATA_QUIET);
    }

    @Override
    public void tacticalteam$setClientMirrored(boolean value) {
        this.tacticalteam$clientMirrored = value;
    }

    @Override
    public boolean tacticalteam$isClientMirrored() {
        return this.tacticalteam$clientMirrored;
    }

    @Override
    public void tacticalteam$setClientRestoreSilent(boolean value) {
        this.tacticalteam$clientRestoreSilent = value;
    }

    @Override
    public boolean tacticalteam$getClientRestoreSilent() {
        return this.tacticalteam$clientRestoreSilent;
    }

    @Inject(method = "tick()V", at = @At("RETURN"))
    private void tacticalteam$clientQuietTick(CallbackInfo callback) {
        QuietFollow.clientTick((EntityMaid) (Object) this);
    }

    @Inject(method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"))
    private void tacticalteam$overrideSavedSilent(CompoundTag tag, CallbackInfo callback) {
        EntityMaid maid = (EntityMaid) (Object) this;
        if (QuietFollow.active(maid)) {
            QuietFollow.overrideSavedSilent(maid, tag);
        }
    }

    @Inject(method = "onMaidSleep()V", at = @At("HEAD"), cancellable = true)
    private void tacticalteam$keepQuiet(CallbackInfo callback) {
        EntityMaid maid = (EntityMaid) (Object) this;
        if ((Object) maid instanceof QuietFollow.QuietMarker marker
                && marker.tacticalteam$isQuietSynced() && !maid.isSleeping()) {
            callback.cancel();
        }
    }
}
