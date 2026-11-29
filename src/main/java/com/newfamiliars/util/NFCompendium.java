package com.newfamiliars.util;

import com.newfamiliars.registry.NFEntities;
import net.alshanex.familiarslib.compendium.CompendiumProfile;
import net.alshanex.familiarslib.compendium.FamiliarCompendium;
import net.alshanex.familiarslib.util.familiars.BiomeLayerColorData;
import net.minecraft.world.entity.EntityType;

import java.util.function.Supplier;

/** Compendium profiles, registered like AlshanexCompendium. Layer names reuse Alshanex's keys where they exist. */
public final class NFCompendium {
    private static String layer(String name) {
        return "compendium.new_familiars.layer." + name;
    }

    private static String alshanexLayer(String name) {
        return "compendium.alshanex_familiars.layer." + name;
    }

    /** Two biome-colored layers + eyes at slot 2. */
    private static CompendiumProfile twoLayerBiome(String first, String second, BiomeLayerColorData colors) {
        return CompendiumProfile.builder()
                .layer(0, layer(first))
                .layer(1, layer(second))
                .layer(2, alshanexLayer("eyes"))
                .eyeDyeable(2)
                .spawnsFromBiomes(new BiomeLayerColorData[]{colors})
                .build();
    }

    /** One biome-colored layer + eyes at slot 1. */
    private static CompendiumProfile oneLayerBiome(String first, BiomeLayerColorData colors) {
        return CompendiumProfile.builder()
                .layer(0, layer(first))
                .layer(1, alshanexLayer("eyes"))
                .eyeDyeable(1)
                .spawnsFromBiomes(new BiomeLayerColorData[]{colors})
                .build();
    }

    /** Default palette: only the eyes layer (slot 0) is dyeable. */
    private static CompendiumProfile defaultPalette() {
        return CompendiumProfile.builder().layer(0, alshanexLayer("eyes")).eyeDyeable(0).build();
    }

    private static void register(Supplier<? extends EntityType<?>> type, CompendiumProfile profile) {
        if (type != null) {
            FamiliarCompendium.register(type, profile);
        }
    }

    public static void register() {
        register(NFEntities.AEROMANCER_PET, twoLayerBiome("robe", "scarf", NFColorData.AEROMANCER));
        register(NFEntities.GEOMANCER_PET, twoLayerBiome("armor", "crystal", NFColorData.GEOMANCER));
        register(NFEntities.RIFTWALKER_PET, oneLayerBiome("arcs", NFColorData.RIFTWALKER));
        register(NFEntities.INQUISITOR_PET, defaultPalette());
        register(NFEntities.STORMCALLER_PET, twoLayerBiome("torso", "cloud_mantle", NFColorData.STORMCALLER));
        register(NFEntities.VOLCANIST_PET, defaultPalette());
        register(NFEntities.BLIGHTWEAVER_PET, twoLayerBiome("vines", "mushrooms", NFColorData.BLIGHTWEAVER));
        register(NFEntities.CRYOMANCER_PET, defaultPalette());
        register(NFEntities.SOULBINDER_PET, defaultPalette());
        register(NFEntities.RUNEKEEPER_PET, oneLayerBiome("rune_glow", NFColorData.RUNEKEEPER));
        register(NFEntities.SERAPH_PET, twoLayerBiome("robe", "wings", NFColorData.SERAPH));
        register(NFEntities.RIMEBLOOD_PET, defaultPalette());
        // GEN-BEGIN compendium
        register(NFEntities.TIDECALLER_PET, defaultPalette());
        register(NFEntities.ANCHORBOUND_PET, defaultPalette());
        register(NFEntities.WELLSPRING_PET, defaultPalette());
        register(NFEntities.BILGEWIGHT_PET, defaultPalette());
        register(NFEntities.REEFGUNNER_PET, defaultPalette());
        register(NFEntities.TEMPEST_EEL_PET, defaultPalette());
        register(NFEntities.STARSEER_PET, defaultPalette());
        register(NFEntities.FROSTCOMET_PET, defaultPalette());
        register(NFEntities.PRISM_PET, defaultPalette());
        register(NFEntities.GLOWCAP_PET, defaultPalette());
        register(NFEntities.CINDERSTEP_PET, defaultPalette());
        register(NFEntities.HOLLOW_JESTER_PET, defaultPalette());
        register(NFEntities.PENITENT_PET, defaultPalette());
        register(NFEntities.RAVENER_PET, defaultPalette());
        register(NFEntities.SIGNAL_WRAITH_PET, defaultPalette());
        register(NFEntities.JADE_DUELIST_PET, defaultPalette());
// GEN-END compendium
    }

    private NFCompendium() {
    }
}
