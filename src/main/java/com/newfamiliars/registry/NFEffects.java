package com.newfamiliars.registry;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.effect.ColdBloodEffect;
import com.newfamiliars.effect.ImmunityEffect;
import com.newfamiliars.util.NFTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NFEffects {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, NewFamiliarsMod.MODID);

    /** Aeromancer: Feather's Blessing (fall damage immunity). */
    public static final DeferredHolder<MobEffect, ImmunityEffect> FEATHERS_BLESSING = EFFECTS.register("feathers_blessing",
            () -> new ImmunityEffect(0xD9E8C8, NFTags.FEATHERS_BLESSING_IMMUNE));
    /** Geomancer: Rockproof (suffocation, falling blocks, stalactites). */
    public static final DeferredHolder<MobEffect, ImmunityEffect> ROCKPROOF = EFFECTS.register("rockproof",
            () -> new ImmunityEffect(0xC9A66B, NFTags.ROCKPROOF_IMMUNE));
    /** Stormcaller: Eye of the Storm (lightning immunity). */
    public static final DeferredHolder<MobEffect, ImmunityEffect> EYE_OF_THE_STORM = EFFECTS.register("eye_of_the_storm",
            () -> new ImmunityEffect(0x9FC6E8, NFTags.EYE_OF_THE_STORM_IMMUNE));
    /** Wellspring: Spring-fed (drowning immunity). */
    public static final DeferredHolder<MobEffect, ImmunityEffect> SPRING_FED = EFFECTS.register("spring_fed",
            () -> new ImmunityEffect(0x9FE3F0, NFTags.SPRING_FED_IMMUNE));
    /** Rimeblood: Cold Blood. */
    public static final DeferredHolder<MobEffect, ColdBloodEffect> COLD_BLOOD = EFFECTS.register("cold_blood",
            () -> new ColdBloodEffect(MobEffectCategory.BENEFICIAL, 0x9E1B2F));

    public static void register(IEventBus eventBus) {
        EFFECTS.register(eventBus);
    }
}
