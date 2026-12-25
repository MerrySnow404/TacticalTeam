package com.merrysnow.tacticalteam.client;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.neoforged.fml.loading.FMLPaths;

enum HudOptions {
    MODE("compact", "hidden", "full"), SIZE("normal", "small", "large"),
    SIDE("left", "right"), MARKERS("on", "off"), SUBTITLES("on", "off"), TONE("calm", "bright", "gentle", "tactical", "individual"),
    GUIDANCE("on", "off"), RADIO("standard", "immersive", "professional", "minimal", "silent", "off"),
    VOICE("auto", "pack", "system"), DIRECTION("compass", "relative", "clock", "off"),
    VOLUME("80", "100", "0", "20", "40", "60"), BEEP("on", "off"),
    ORDERS("on", "off"), INTEL("on", "off"), COMBAT("on", "off"), AID("on", "off"), DRONE("on", "off"), CREW("on", "off"), CHAT("on", "off");

    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("tacticalteam-hud.properties");
    private final String[] choices;
    private int index;

    static {
        if (Files.isRegularFile(FILE)) {
            try (var input = Files.newInputStream(FILE)) {
                Properties saved = new Properties();
                saved.load(input);
                for (HudOptions option : values()) {
                    String value = saved.getProperty(option.name());
                    for (int i = 0; i < option.choices.length; i++) {
                        if (option.choices[i].equals(value)) option.index = i;
                    }
                }
            } catch (IOException | IllegalArgumentException e) {
                LogUtils.getLogger().warn("Cannot read squad HUD settings", e);
            }
        }
    }

    HudOptions(String... choices) { this.choices = choices; }
    String value() { return choices[index]; }

    void next() {
        index = (index + 1) % choices.length;
        Properties saved = new Properties();
        for (HudOptions option : values()) saved.setProperty(option.name(), option.value());
        try (var output = Files.newOutputStream(FILE)) {
            saved.store(output, "Tactical Team");
        } catch (IOException e) {
            LogUtils.getLogger().warn("Cannot persist squad HUD settings", e);
        }
    }
}
