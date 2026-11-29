package com.newfamiliars.registry;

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
import com.newfamiliars.entity.misc.RunekeeperEffigy;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Familiars that need Wind Spellbooks or Geomancy Plus are only registered when that mod is loaded;
 * their holders are null otherwise (same approach Alshanex's Familiars uses for the Bard).
 */
public class NFEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, NewFamiliarsMod.MODID);

    // Iron's Spells only
    public static final DeferredHolder<EntityType<?>, EntityType<RiftwalkerPetEntity>> RIFTWALKER_PET =
            pet("riftwalker_pet", RiftwalkerPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<InquisitorPetEntity>> INQUISITOR_PET =
            pet("inquisitor_pet", InquisitorPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<BlightweaverPetEntity>> BLIGHTWEAVER_PET =
            pet("blightweaver_pet", BlightweaverPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<SoulbinderPetEntity>> SOULBINDER_PET =
            pet("soulbinder_pet", SoulbinderPetEntity::new, MobCategory.CREATURE);
    public static final DeferredHolder<EntityType<?>, EntityType<RimebloodPetEntity>> RIMEBLOOD_PET =
            pet("rimeblood_pet", RimebloodPetEntity::new, MobCategory.CREATURE);

    // GEN-BEGIN entities
    public static final DeferredHolder<EntityType<?>, EntityType<TidecallerPetEntity>> TIDECALLER_PET =
        pet("tidecaller_pet", TidecallerPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<AnchorboundPetEntity>> ANCHORBOUND_PET =
        pet("anchorbound_pet", AnchorboundPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<WellspringPetEntity>> WELLSPRING_PET =
        pet("wellspring_pet", WellspringPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<BilgewightPetEntity>> BILGEWIGHT_PET =
        pet("bilgewight_pet", BilgewightPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<ReefgunnerPetEntity>> REEFGUNNER_PET =
        pet("reefgunner_pet", ReefgunnerPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<TempestEelPetEntity>> TEMPEST_EEL_PET =
        pet("tempest_eel_pet", TempestEelPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<StarseerPetEntity>> STARSEER_PET =
        pet("starseer_pet", StarseerPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<FrostcometPetEntity>> FROSTCOMET_PET =
        pet("frostcomet_pet", FrostcometPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<PrismPetEntity>> PRISM_PET =
        pet("prism_pet", PrismPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<GlowcapPetEntity>> GLOWCAP_PET =
        pet("glowcap_pet", GlowcapPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<CinderstepPetEntity>> CINDERSTEP_PET =
        pet("cinderstep_pet", CinderstepPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<HollowJesterPetEntity>> HOLLOW_JESTER_PET =
        pet("hollow_jester_pet", HollowJesterPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<PenitentPetEntity>> PENITENT_PET =
        pet("penitent_pet", PenitentPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<RavenerPetEntity>> RAVENER_PET =
        pet("ravener_pet", RavenerPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<SignalWraithPetEntity>> SIGNAL_WRAITH_PET =
        pet("signal_wraith_pet", SignalWraithPetEntity::new, MobCategory.MONSTER);
    public static final DeferredHolder<EntityType<?>, EntityType<JadeDuelistPetEntity>> JADE_DUELIST_PET =
        pet("jade_duelist_pet", JadeDuelistPetEntity::new, MobCategory.MONSTER);
// GEN-END entities
    // Wind Spellbooks
    public static final DeferredHolder<EntityType<?>, EntityType<AeromancerPetEntity>> AEROMANCER_PET;
    public static final DeferredHolder<EntityType<?>, EntityType<StormcallerPetEntity>> STORMCALLER_PET;
    public static final DeferredHolder<EntityType<?>, EntityType<CryomancerPetEntity>> CRYOMANCER_PET;
    public static final DeferredHolder<EntityType<?>, EntityType<SeraphPetEntity>> SERAPH_PET;

    // Geomancy Plus
    public static final DeferredHolder<EntityType<?>, EntityType<GeomancerPetEntity>> GEOMANCER_PET;
    public static final DeferredHolder<EntityType<?>, EntityType<VolcanistPetEntity>> VOLCANIST_PET;
    public static final DeferredHolder<EntityType<?>, EntityType<RunekeeperPetEntity>> RUNEKEEPER_PET;
    public static final DeferredHolder<EntityType<?>, EntityType<RunekeeperEffigy>> RUNEKEEPER_EFFIGY;

    static {
        if (NewFamiliarsMod.isWindSpellbooksInstalled()) {
            AEROMANCER_PET = pet("aeromancer_pet", AeromancerPetEntity::new, MobCategory.MONSTER);
            STORMCALLER_PET = pet("stormcaller_pet", StormcallerPetEntity::new, MobCategory.MONSTER);
            CRYOMANCER_PET = pet("cryomancer_pet", CryomancerPetEntity::new, MobCategory.MONSTER);
            SERAPH_PET = pet("seraph_pet", SeraphPetEntity::new, MobCategory.MONSTER);
        } else {
            AEROMANCER_PET = null;
            STORMCALLER_PET = null;
            CRYOMANCER_PET = null;
            SERAPH_PET = null;
        }

        if (NewFamiliarsMod.isGeomancyPlusInstalled()) {
            GEOMANCER_PET = pet("geomancer_pet", GeomancerPetEntity::new, MobCategory.MONSTER);
            VOLCANIST_PET = pet("volcanist_pet", VolcanistPetEntity::new, MobCategory.MONSTER);
            RUNEKEEPER_PET = pet("runekeeper_pet", RunekeeperPetEntity::new, MobCategory.MONSTER);
            RUNEKEEPER_EFFIGY = ENTITIES.register("runekeeper_effigy",
                    () -> EntityType.Builder.<RunekeeperEffigy>of(RunekeeperEffigy::new, MobCategory.MISC)
                            .sized(0.6F, 1.0F)
                            .clientTrackingRange(64)
                            .build(NewFamiliarsMod.id("runekeeper_effigy").toString()));
        } else {
            GEOMANCER_PET = null;
            VOLCANIST_PET = null;
            RUNEKEEPER_PET = null;
            RUNEKEEPER_EFFIGY = null;
        }
    }

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> pet(String name, EntityType.EntityFactory<T> factory, MobCategory category) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, category)
                .sized(1.0F, 1.0F)
                .clientTrackingRange(64)
                .build(NewFamiliarsMod.id(name).toString()));
    }

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
