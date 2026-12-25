package com.merrysnow.tacticalteam.client;

import com.sighs.apricityui.ApricityUI;
import com.sighs.apricityui.init.Document;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "tacticalteam", value = Dist.CLIENT)
public final class FieldDialogue {
    private static String line = "", speaker = "";
    private static int remaining;
    private static Document overlay;

    private FieldDialogue() {}

    static void show(CompoundTag state) {
        String lesson = state.getString("lesson");
        if (!enabled() || !(lesson.equals("open") || lesson.equals("bind"))) return;
        remove();
        speaker = state.getString("speaker");
        if (speaker.isBlank()) speaker = I18n.get("tt.lesson.self");
        if (speaker.codePointCount(0, speaker.length()) > 16) speaker = speaker.substring(0, speaker.offsetByCodePoints(0, 15)) + "…";
        line = I18n.get("tt.lesson." + lesson);
        remaining = 150;
    }

    static boolean enabled() {
        return "on".equals(HudOptions.GUIDANCE.value()) && "on".equals(HudOptions.SUBTITLES.value());
    }

    static String tabletLine() { return remaining > 0 && enabled() ? speaker + "  /  " + line : ""; }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (remaining <= 0 || !enabled() || mc.player == null || mc.player.isSpectator()) {
            remaining = 0;
            remove();
            return;
        }
        if (mc.screen != null || mc.options.hideGui || DroneView.camera() != null || TabletInHand.raising()) {
            if (mc.screen instanceof TeamBookScreen) remaining--;
            remove();
            return;
        }
        if (overlay == null || overlay.isDisposed()) {
            overlay = ApricityUI.createDocument("overlays/field_dialogue.html");
            if (overlay != null) {
                overlay.getElementById("voice").setTextContent(speaker);
                overlay.getElementById("words").setTextContent(line);
            }
        }
        remaining--;
    }

    private static void remove() {
        if (overlay != null && !overlay.isDisposed()) overlay.remove();
        overlay = null;
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        remaining = 0;
        remove();
    }
}
