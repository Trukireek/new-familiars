package com.newfamiliars.event;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.entity.*;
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
        // GEN-BEGIN attributes
        event.put(NFEntities.TIDECALLER_PET.get(), TidecallerPetEntity.prepareAttributes().build());
        event.put(NFEntities.ANCHORBOUND_PET.get(), AnchorboundPetEntity.prepareAttributes().build());
        event.put(NFEntities.WELLSPRING_PET.get(), WellspringPetEntity.prepareAttributes().build());
        event.put(NFEntities.BILGEWIGHT_PET.get(), BilgewightPetEntity.prepareAttributes().build());
        event.put(NFEntities.REEFGUNNER_PET.get(), ReefgunnerPetEntity.prepareAttributes().build());
        event.put(NFEntities.TEMPEST_EEL_PET.get(), TempestEelPetEntity.prepareAttributes().build());
        event.put(NFEntities.STARSEER_PET.get(), StarseerPetEntity.prepareAttributes().build());
        event.put(NFEntities.FROSTCOMET_PET.get(), FrostcometPetEntity.prepareAttributes().build());
        event.put(NFEntities.PRISM_PET.get(), PrismPetEntity.prepareAttributes().build());
        event.put(NFEntities.GLOWCAP_PET.get(), GlowcapPetEntity.prepareAttributes().build());
        event.put(NFEntities.CINDERSTEP_PET.get(), CinderstepPetEntity.prepareAttributes().build());
        event.put(NFEntities.HOLLOW_JESTER_PET.get(), HollowJesterPetEntity.prepareAttributes().build());
        event.put(NFEntities.PENITENT_PET.get(), PenitentPetEntity.prepareAttributes().build());
        event.put(NFEntities.RAVENER_PET.get(), RavenerPetEntity.prepareAttributes().build());
        event.put(NFEntities.SIGNAL_WRAITH_PET.get(), SignalWraithPetEntity.prepareAttributes().build());
        event.put(NFEntities.JADE_DUELIST_PET.get(), JadeDuelistPetEntity.prepareAttributes().build());
// GEN-END attributes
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
        // GEN-BEGIN placements
        register(event, NFEntities.TIDECALLER_PET);
        register(event, NFEntities.ANCHORBOUND_PET);
        register(event, NFEntities.WELLSPRING_PET);
        register(event, NFEntities.BILGEWIGHT_PET);
        register(event, NFEntities.REEFGUNNER_PET);
        register(event, NFEntities.TEMPEST_EEL_PET);
        register(event, NFEntities.STARSEER_PET);
        register(event, NFEntities.FROSTCOMET_PET);
        register(event, NFEntities.PRISM_PET);
        register(event, NFEntities.GLOWCAP_PET);
        register(event, NFEntities.CINDERSTEP_PET);
        register(event, NFEntities.HOLLOW_JESTER_PET);
        register(event, NFEntities.PENITENT_PET);
        register(event, NFEntities.RAVENER_PET);
        register(event, NFEntities.SIGNAL_WRAITH_PET);
        register(event, NFEntities.JADE_DUELIST_PET);
// GEN-END placements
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
