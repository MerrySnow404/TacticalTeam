package com.merrysnow.tacticalteam;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

@Mod(TacticalTeamNeoForge121.MOD_ID)
public final class TacticalTeamNeoForge121 {
    public static final String MOD_ID = "tacticalteam";
    public static final ModConfigSpec.BooleanValue GUNNERS;
    private static final ModConfigSpec SERVER;
    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        GUNNERS = builder.comment("Allow dedicated maid gunner stations on supported Limitless Vehicle mounts.")
                .define("vehicleGunners", false);
        SERVER = builder.build();
    }

    public TacticalTeamNeoForge121(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SERVER);
    }
}

