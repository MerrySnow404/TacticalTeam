package com.merrysnow.tacticalteam.devinput;

import com.sighs.autojs.neoforge.client.ClientScriptBridge;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class BackgroundMouseMixin {
    @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true, require = 1)
    private void tacticalteam$blockBackgroundGrab(CallbackInfo callback) {
        if (ClientScriptBridge.isBackgroundActive()) callback.cancel();
    }
}
