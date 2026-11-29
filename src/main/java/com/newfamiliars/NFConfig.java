package com.newfamiliars;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** config/new_familiars-common.toml: natural spawn settings per familiar. Takes effect on the next server start. */
public final class NFConfig {
    public static final ModConfigSpec SPEC;
    private static final Map<String, Spawn> SPAWNS = new LinkedHashMap<>();

    /** Familiars that spawn naturally (the Soulbinder and Rimeblood are obtained by transformation). */
    private static final List<String> NATURAL = List.of(
            "aeromancer", "geomancer", "riftwalker", "inquisitor", "stormcaller", "volcanist", "blightweaver", "cryomancer",
            "runekeeper", "seraph",
            "tidecaller", "anchorbound", "wellspring", "bilgewight", "reefgunner", "tempest_eel", "starseer", "frostcomet",
            "prism", "glowcap", "cinderstep", "hollow_jester", "penitent", "ravener", "signal_wraith", "jade_duelist");

    public record Spawn(ModConfigSpec.BooleanValue enabled, ModConfigSpec.IntValue weight, ModConfigSpec.IntValue min, ModConfigSpec.IntValue max) {
    }

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Natural spawns. weight is relative to the biome's other monsters (Alshanex's familiars use 1).",
                "Changes apply the next time the server starts.").push("spawns");
        for (String name : NATURAL) {
            b.push(name);
            SPAWNS.put(name, new Spawn(
                    b.define("enabled", true),
                    b.defineInRange("weight", 1, 0, 1000),
                    b.defineInRange("min_group", 1, 1, 8),
                    b.defineInRange("max_group", 1, 1, 8)));
            b.pop();
        }
        b.pop();
        SPEC = b.build();
    }

    /** Settings for a familiar entity id path like "aeromancer_pet", or null if it has none. */
    public static Spawn spawn(String entityPath) {
        return SPAWNS.get(entityPath.endsWith("_pet") ? entityPath.substring(0, entityPath.length() - 4) : entityPath);
    }

    private NFConfig() {
    }
}
