package com.merrysnow.tacticalteam.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task.MaidFollowOwnerVehicleTask;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.server.Movement;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MaidFollowOwnerVehicleTask.class)
public abstract class MaidFollowOwnerVehicleTaskMixin {
    @Inject(
            method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lcom/github/tartaricacid/touhoulittlemaid/entity/passive/EntityMaid;)Z",
            at = @At("HEAD"),
            cancellable = true)
    private void tacticalteam$respectLease(ServerLevel level, EntityMaid maid, CallbackInfoReturnable<Boolean> callback) {
        if (Movement.blocksVanillaFollow(maid)) {
            callback.setReturnValue(false);
        }
    }
}
