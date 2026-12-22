package com.merrysnow.tacticalteam.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.merrysnow.tacticalteam.server.QuietFollow;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityQuietFollowMixin {
    @Inject(method = "isIgnoringBlockTriggers()Z", at = @At("HEAD"), cancellable = true)
    private void tacticalteam$quietIgnoreTriggers(CallbackInfoReturnable<Boolean> callback) {
        if ((Object) this instanceof EntityMaid maid && QuietFollow.active(maid)) {
            callback.setReturnValue(true);
        }
    }
}
