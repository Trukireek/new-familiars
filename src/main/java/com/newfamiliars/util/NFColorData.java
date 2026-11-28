package com.newfamiliars.util;

import net.alshanex.familiarslib.util.familiars.BiomeLayerColorData;
import net.alshanex.familiarslib.util.familiars.BiomeLayerColorData.Layer;

import java.util.List;

/** Biome palettes, loaded from data/new_familiars/familiar_colors/<familiar>/ (same format as the Druid, Hunter and Scorcher). */
public final class NFColorData {
    public static final BiomeLayerColorData AEROMANCER = new BiomeLayerColorData("familiar_colors/aeromancer", new Layer("robe", 0), new Layer("scarf", 1));
    public static final BiomeLayerColorData GEOMANCER = new BiomeLayerColorData("familiar_colors/geomancer", new Layer("armor", 0), new Layer("crystal", 1));
    public static final BiomeLayerColorData RIFTWALKER = new BiomeLayerColorData("familiar_colors/riftwalker", new Layer("arcs", 0));
    public static final BiomeLayerColorData STORMCALLER = new BiomeLayerColorData("familiar_colors/stormcaller", new Layer("torso", 0), new Layer("cloud_mantle", 1));
    public static final BiomeLayerColorData BLIGHTWEAVER = new BiomeLayerColorData("familiar_colors/blightweaver", new Layer("vines", 0), new Layer("mushrooms", 1));
    public static final BiomeLayerColorData RUNEKEEPER = new BiomeLayerColorData("familiar_colors/runekeeper", new Layer("rune_glow", 0));
    public static final BiomeLayerColorData SERAPH = new BiomeLayerColorData("familiar_colors/seraph", new Layer("robe", 0), new Layer("wings", 1));

    public static List<BiomeLayerColorData> all() {
        return List.of(AEROMANCER, GEOMANCER, RIFTWALKER, STORMCALLER, BLIGHTWEAVER, RUNEKEEPER, SERAPH);
    }

    private NFColorData() {
    }
}
