package com.merrysnow.tacticalteam;

import com.merrysnow.tacticalteam.server.ReconDrone;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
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

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final Supplier<EntityType<ReconDrone>> DRONE = ENTITIES.register("recon_drone", () ->
            EntityType.Builder.<ReconDrone>of(ReconDrone::new, MobCategory.MISC).sized(0.75F, 0.36F)
                    .eyeHeight(0.18F).noSave().noSummon().clientTrackingRange(8).updateInterval(1)
                    .build(MOD_ID + ":recon_drone"));
    public static final Supplier<Item> DRONE_KIT = ITEMS.register("recon_drone", ReconDrone.Kit::new);
    public static final Supplier<Item> TABLET = ITEMS.registerSimpleItem("tactical_tablet", new Item.Properties().stacksTo(1));

    public TacticalTeamNeoForge121(ModContainer container, IEventBus bus) {
        container.registerConfig(ModConfig.Type.SERVER, SERVER);
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(TacticalTeamNeoForge121::creativeTab);
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(TABLET.get());
            event.accept(DRONE_KIT.get());
        }
    }
}

