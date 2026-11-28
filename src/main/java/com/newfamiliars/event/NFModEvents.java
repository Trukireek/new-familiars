package com.newfamiliars.event;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.entity.AeromancerPetEntity;
import com.newfamiliars.entity.BlightweaverPetEntity;
import com.newfamiliars.entity.CryomancerPetEntity;
import com.newfamiliars.entity.GeomancerPetEntity;
import com.newfamiliars.entity.InquisitorPetEntity;
import com.newfamiliars.entity.RiftwalkerPetEntity;
import com.newfamiliars.entity.RimebloodPetEntity;
import com.newfamiliars.entity.RunekeeperPetEntity;
import com.newfamiliars.entity.SeraphPetEntity;
import com.newfamiliars.entity.SoulbinderPetEntity;
import com.newfamiliars.entity.StormcallerPetEntity;
import com.newfamiliars.entity.VolcanistPetEntity;
import com.newfamiliars.registry.NFEntities;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import java.util.function.Supplier;

@EventBusSubscriber(modid = NewFamiliarsMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class NFModEvents {
    @SubscribeEvent
    public static void onAttributeCreate(EntityAttributeCreationEvent event) {
        event.put(NFEntities.RIFTWALKER_PET.get(), RiftwalkerPetEntity.prepareAttributes().build());
        event.put(NFEntities.INQUISITOR_PET.get(), InquisitorPetEntity.prepareAttributes().build());
        event.put(NFEntities.BLIGHTWEAVER_PET.get(), BlightweaverPetEntity.prepareAttributes().build());
        event.put(NFEntities.SOULBINDER_PET.get(), SoulbinderPetEntity.prepareAttributes().build());
        event.put(NFEntities.RIMEBLOOD_PET.get(), RimebloodPetEntity.prepareAttributes().build());
        if (NewFamiliarsMod.isWindSpellbooksInstalled()) {
            event.put(NFEntities.AEROMANCER_PET.get(), AeromancerPetEntity.prepareAttributes().build());
            event.put(NFEntities.STORMCALLER_PET.get(), StormcallerPetEntity.prepareAttributes().build());
            event.put(NFEntities.CRYOMANCER_PET.get(), CryomancerPetEntity.prepareAttributes().build());
            event.put(NFEntities.SERAPH_PET.get(), SeraphPetEntity.prepareAttributes().build());
        }
        if (NewFamiliarsMod.isGeomancyPlusInstalled()) {
            event.put(NFEntities.GEOMANCER_PET.get(), GeomancerPetEntity.prepareAttributes().build());
            event.put(NFEntities.VOLCANIST_PET.get(), VolcanistPetEntity.prepareAttributes().build());
            event.put(NFEntities.RUNEKEEPER_PET.get(), RunekeeperPetEntity.prepareAttributes().build());
            event.put(NFEntities.RUNEKEEPER_EFFIGY.get(), AbstractSpellCastingPet.prepareAttributes().build());
        }
    }

    /** Biome spawns only; placement rules match the base familiars that spawn without a block whitelist. */
    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        register(event, NFEntities.RIFTWALKER_PET);
        register(event, NFEntities.INQUISITOR_PET);
        register(event, NFEntities.BLIGHTWEAVER_PET);
        if (NewFamiliarsMod.isWindSpellbooksInstalled()) {
            register(event, NFEntities.AEROMANCER_PET);
            register(event, NFEntities.STORMCALLER_PET);
            register(event, NFEntities.CRYOMANCER_PET);
            register(event, NFEntities.SERAPH_PET);
        }
        if (NewFamiliarsMod.isGeomancyPlusInstalled()) {
            register(event, NFEntities.GEOMANCER_PET);
            register(event, NFEntities.VOLCANIST_PET);
            register(event, NFEntities.RUNEKEEPER_PET);
        }
    }

    private static <T extends Mob> void register(RegisterSpawnPlacementsEvent event, Supplier<EntityType<T>> type) {
        event.register(type.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
