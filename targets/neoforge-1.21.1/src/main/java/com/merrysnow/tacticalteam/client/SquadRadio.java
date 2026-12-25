package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.core.RadioCue;
import com.merrysnow.tacticalteam.net.TeamWire;
import com.mojang.logging.LogUtils;
import com.mojang.text2speech.Narrator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

final class SquadRadio {
    private static final RadioQueue queue = new RadioQueue();
    private static final String[] tones = {"calm", "bright", "gentle", "tactical"};
    private static CompoundTag active;
    private static SoundInstance clip;
    private static Narrator voice;
    private static boolean speaking;
    private static long previewUntil;

    private SquadRadio() {}

    static void accept(CompoundTag packet) {
        queue.accept(packet, SquadRadio::enabled);
    }

    private static boolean enabled(RadioCue cue) {
        if (cue == null || HudOptions.valueOf(cue.channel().toUpperCase(Locale.ROOT)).value().equals("off")) return false;
        return switch (HudOptions.RADIO.value()) {
            case "off" -> false;
            case "minimal" -> cue.priority >= 3;
            case "professional" -> cue.priority > 0;
            case "standard" -> cue != RadioCue.REPLY;
            default -> true;
        };
    }

    static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        long now = mc.level.getGameTime();
        CompoundTag line = queue.tick(now, SquadRadio::enabled);
        if (line != active) {
            stop(mc);
            boolean opening = active == null;
            active = line;
            if (line != null && audible(mc, line)) {
                if (opening) beep(mc, true);
                play(mc, line);
            } else if (line == null && audible(mc, null)) beep(mc, false);
        } else if ((speaking || clip != null) && (!audible(mc, line) || line == null && now >= previewUntil)) stop(mc);
    }

    static CompoundTag current() { return active; }
    static long until() { return queue.until(); }

    private static boolean audible(Minecraft mc, CompoundTag line) {
        if (mc.options.getSoundSourceVolume(SoundSource.MASTER) <= 0 || mc.options.getSoundSourceVolume(SoundSource.VOICE) <= 0
                || HudOptions.VOLUME.value().equals("0") || HudOptions.RADIO.value().equals("off")
                || HudOptions.RADIO.value().equals("silent")) return false;
        return mc.player != null && (!mc.player.isShiftKeyDown() || line != null && line.getInt("priority") >= 3);
    }

    private static float volume() { return Integer.parseInt(HudOptions.VOLUME.value()) / 100f; }

    private static void beep(Minecraft mc, boolean open) {
        if (HudOptions.BEEP.value().equals("on")) mc.getSoundManager().play(local(
                ResourceLocation.fromNamespaceAndPath("tacticalteam", open ? "radio.open" : "radio.close"), .55f));
    }

    private static SoundInstance local(ResourceLocation id, float gain) {
        return new SimpleSoundInstance(id, SoundSource.VOICE, volume() * gain, 1f, SoundInstance.createUnseededRandom(),
                false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
    }

    static void preview() {
        Minecraft mc = Minecraft.getInstance();
        if (active != null || mc.level == null || !audible(mc, null)) return;
        stop(mc);
        CompoundTag line = new CompoundTag();
        line.putString("category", "arrived");
        previewUntil = mc.level.getGameTime() + 60;
        play(mc, line);
    }

    private static void play(Minecraft mc, CompoundTag line) {
        String event = line.getString("category");
        if (RadioCue.find(event) == null || line.contains("text") && !line.getString("text").equals("tt.comm." + event)) return;
        String mode = HudOptions.VOICE.value();
        if (!mode.equals("system")) {
            var manager = mc.getSoundManager();
            for (String path : List.of("radio." + tone(line) + "." + event, "radio." + event)) {
                var id = ResourceLocation.fromNamespaceAndPath("tacticalteam", path);
                var sound = manager.getSoundEvent(id);
                if (sound == null || sound.getWeight() == 0) continue;
                clip = local(id, 1f);
                manager.play(clip);
                return;
            }
        }
        if (mode.equals("pack")) return;
        try {
            if (voice == null) voice = Narrator.getNarrator();
            if (!voice.active()) return;
            String prefix = call(TeamWire.state(), line, false);
            voice.say((prefix.isEmpty() ? "" : prefix + ", ") + words(line, false), true);
            speaking = true;
        } catch (RuntimeException | LinkageError e) {
            LogUtils.getLogger().warn("Radio speech unavailable; keeping captions", e);
            voice = Narrator.EMPTY;
        }
    }

    private static void stop(Minecraft mc) {
        if (speaking) voice.clear();
        if (clip != null) mc.getSoundManager().stop(clip);
        clip = null;
        speaking = false;
    }

    static void clear() {
        stop(Minecraft.getInstance());
        if (voice != null) voice.destroy();
        voice = null;
        active = null;
        queue.reset();
    }

    static String call(CompoundTag state, CompoundTag line, boolean name) {
        String actor = line.getString("actor");
        RadioCue cue = RadioCue.find(line.getString("category"));
        if (cue != null && cue.channel().equals("drone")) return I18n.get("tt.radio.scout");
        int dawn = 0, dusk = 0;
        for (Tag entry : state.getList("maids", Tag.TAG_COMPOUND)) {
            CompoundTag maid = (CompoundTag) entry;
            String group = maid.getString("group");
            int index = group.equals("dawn") ? ++dawn : ++dusk;
            if (actor.equals(maid.getString("id"))) return I18n.get("tt.radio." + group, index)
                    + (name ? "  /  " + maid.getString("name") : "");
        }
        int index = 0;
        for (Tag entry : state.getList("players", Tag.TAG_COMPOUND)) {
            CompoundTag player = (CompoundTag) entry;
            index++;
            if (actor.equals(player.getString("id"))) return (actor.equals(state.getString("leader"))
                    ? I18n.get("tt.radio.lead") : I18n.get("tt.radio.member", index))
                    + (name ? "  /  " + player.getString("name") : "");
        }
        return name ? "SQUAD  /  COMMS" : "";
    }

    private static String tone(CompoundTag line) {
        if (HudOptions.RADIO.value().equals("professional")) return "tactical";
        String value = HudOptions.TONE.value();
        return value.equals("individual") ? tones[Math.floorMod(line.getString("actor").hashCode(), tones.length)] : value;
    }

    static String words(CompoundTag line, boolean details) {
        String key = "tt.comm." + line.getString("category");
        String text = line.getString("text");
        if (!text.isBlank() && !text.equals(key)) return text;
        String variant = key + "." + tone(line);
        if (I18n.exists(variant)) key = variant;
        String alternative = key + ".alt";
        if (line.getLong("seq") % 2 == 0 && I18n.exists(alternative)) key = alternative;
        text = I18n.exists(key) ? I18n.get(key) : "";
        if (!line.contains("count")) return text;
        String direction = switch (HudOptions.DIRECTION.value()) {
            case "compass" -> I18n.get("tt.radio.compass." + line.getInt("bearing"));
            case "relative" -> I18n.get("tt.radio.relative." + line.getInt("relative"));
            case "clock" -> I18n.get("tt.radio.clock", line.getInt("clock") == 0 ? 12 : line.getInt("clock"));
            default -> "";
        };
        if (line.getInt("count") > 1) text = I18n.get("tt.radio.multiple", line.getInt("count"));
        if (!direction.isEmpty()) text = I18n.get("tt.radio.located", direction, text);
        return details ? text + "  ·  " + line.getInt("distance") + " m" : text;
    }
}
