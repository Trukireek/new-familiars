package com.newfamiliars;

import com.mojang.logging.LogUtils;
import com.newfamiliars.registry.NFCreativeTab;
import com.newfamiliars.registry.NFEffects;
import com.newfamiliars.registry.NFEntities;
import com.newfamiliars.registry.NFItems;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.NFColorData;
import com.newfamiliars.util.NFCompendium;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

@Mod(NewFamiliarsMod.MODID)
public class NewFamiliarsMod {
    public static final String MODID = "new_familiars";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final String WIND_SPELLBOOKS = "wind_spellbooks";
    public static final String GEOMANCY_PLUS = "gtbcs_geomancy_plus";

    public NewFamiliarsMod(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        NFEntities.register(modEventBus);
        NFItems.register(modEventBus);
        NFEffects.register(modEventBus);
        NFTriggers.register(modEventBus);
        NFCreativeTab.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(this::onAddReloadListeners);
        BIOME_MODIFIERS.register(modEventBus);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, NFConfig.SPEC);
    }

    private static final net.neoforged.neoforge.registries.DeferredRegister<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.BiomeModifier>> BIOME_MODIFIERS =
            net.neoforged.neoforge.registries.DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MODID);

    static {
        BIOME_MODIFIERS.register("configured_spawns", () -> com.newfamiliars.world.ConfiguredSpawnsBiomeModifier.CODEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(NFCompendium::register);
    }

    private void onAddReloadListeners(AddReloadListenerEvent event) {
        NFColorData.all().forEach(event::addListener);
        event.addListener(com.newfamiliars.util.NFBalance.INSTANCE);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static boolean isWindSpellbooksInstalled() {
        return ModList.get().isLoaded(WIND_SPELLBOOKS);
    }

    public static boolean isGeomancyPlusInstalled() {
        return ModList.get().isLoaded(GEOMANCY_PLUS);
    }
}
