package com.newfamiliars.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.newfamiliars.NFConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/** neoforge:add_spawns, with weight and group size read from config/new_familiars-common.toml. */
public record ConfiguredSpawnsBiomeModifier(HolderSet<Biome> biomes, EntityType<?> entity) implements BiomeModifier {
    public static final MapCodec<ConfiguredSpawnsBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(ConfiguredSpawnsBiomeModifier::biomes),
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity").forGetter(ConfiguredSpawnsBiomeModifier::entity)
    ).apply(i, ConfiguredSpawnsBiomeModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD || !this.biomes.contains(biome)) {
            return;
        }
        NFConfig.Spawn spawn = NFConfig.spawn(BuiltInRegistries.ENTITY_TYPE.getKey(this.entity).getPath());
        int weight = spawn == null ? 1 : spawn.weight().get();
        if (spawn != null && (!spawn.enabled().get() || weight <= 0)) {
            return;
        }
        int min = spawn == null ? 1 : spawn.min().get();
        int max = spawn == null ? 1 : Math.max(min, spawn.max().get());
        builder.getMobSpawnSettings().addSpawn(this.entity.getCategory(), new MobSpawnSettings.SpawnerData(this.entity, weight, min, max));
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
