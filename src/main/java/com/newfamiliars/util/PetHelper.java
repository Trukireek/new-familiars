package com.newfamiliars.util;

import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import net.alshanex.familiarslib.compendium.CompendiumAbility;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.util.HelperMethods;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

/** Shared helpers for the new familiars. Each one mirrors a snippet repeated across Alshanex's familiar classes. */
public final class PetHelper {
    /** Same range check every owner-buff ability in Alshanex's Familiars uses (20 blocks horizontally). */
    public static final float OWNER_RANGE_SQR = 400.0F;

    /** A spell from any mod by id, e.g. "somakespells:eruption" (used for signature spells). */
    public static AbstractSpell spell(String id) {
        return io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(ResourceLocation.parse(id));
    }

    /**
     * Spell lists for the attack AI. The AI picks uniformly from a list, so each spell appears as many times as its
     * weight (light 3, medium 2, heavy 1): light spells are cast most, heavy ones least.
     */
    public static List<AbstractSpell> attack(NFTags.SpellSet set) {
        return weighted(set, set.attack());
    }

    public static List<AbstractSpell> defense(NFTags.SpellSet set) {
        return weighted(set, set.defense());
    }

    public static List<AbstractSpell> movement(NFTags.SpellSet set) {
        return weighted(set, set.movement());
    }

    public static List<AbstractSpell> support(NFTags.SpellSet set) {
        return weighted(set, set.support());
    }

    public static List<AbstractSpell> weighted(NFTags.SpellSet set, net.minecraft.tags.TagKey<AbstractSpell> tag) {
        List<AbstractSpell> result = new ArrayList<>();
        for (AbstractSpell spell : HelperMethods.getSpellsFromTag(tag)) {
            for (int i = NFBalance.weight(set.name(), spell.getSpellResource()); i > 0; i--) {
                result.add(spell);
            }
        }
        return result;
    }

    public static NFBalance.Entry balance(NFTags.SpellSet set) {
        return NFBalance.get(set.name());
    }

    /** Unweighted (one entry per spell), for the compendium. */
    private static List<AbstractSpell> plain(net.minecraft.tags.TagKey<AbstractSpell> tag) {
        return HelperMethods.getSpellsFromTag(tag);
    }

    public static List<AbstractSpell> compendiumSpells(NFTags.SpellSet set, List<AbstractSpell> extra) {
        List<AbstractSpell> result = new ArrayList<>();
        result.addAll(plain(set.attack()));
        result.addAll(plain(set.defense()));
        result.addAll(plain(set.movement()));
        result.addAll(plain(set.support()));
        result.addAll(extra);
        return result.stream().distinct().toList();
    }

    public static List<AbstractSpell> compendiumSpells(NFTags.SpellSet set) {
        return compendiumSpells(set, List.of());
    }

    public static List<Component> description(String pet) {
        return List.of(Component.translatable("compendium.new_familiars." + pet + ".description"));
    }

    public static List<Component> obtaining(String pet) {
        return List.of(Component.translatable("compendium.new_familiars." + pet + ".obtaining"));
    }

    public static List<CompendiumAbility> abilities(String pet, String... abilityIds) {
        List<CompendiumAbility> abilities = new ArrayList<>();
        for (String ability : abilityIds) {
            String key = "compendium.new_familiars." + pet + ".ability." + ability;
            abilities.add(CompendiumAbility.of(Component.translatable(key), Component.translatable(key + ".desc")));
        }
        return abilities;
    }

    public static boolean ownerInRange(AbstractSpellCastingPet pet) {
        return pet.getSummoner() != null && HelperMethods.horizontalDistanceSqr(pet.getSummoner(), pet.position()) < OWNER_RANGE_SQR;
    }

    /** Keeps an effect topped up to {@code duration} ticks, the same way Scorcher's Heatproof refreshes Fire Resistance. */
    public static void refreshEffect(LivingEntity entity, Holder<MobEffect> effect, int duration) {
        MobEffectInstance current = entity.getEffect(effect);
        if (current != null) {
            if (current.getDuration() < duration) {
                entity.addEffect(new MobEffectInstance(effect, duration - current.getDuration(), 0, false, false, true));
            }
        } else {
            entity.addEffect(new MobEffectInstance(effect, duration, 0, false, false, true));
        }
    }

    public static void spawnSchoolBlastwave(AbstractSpellCastingPet pet, java.util.function.Supplier<SchoolType> school) {
        spawnBlastwave(pet, school.get());
    }

    public static void spawnSchoolBlastwave(AbstractSpellCastingPet pet, ResourceLocation schoolId) {
        SchoolType school = SchoolRegistry.getSchool(schoolId);
        if (school != null) {
            spawnBlastwave(pet, school);
        }
    }

    public static void spawnBlastwave(LivingEntity entity, SchoolType school) {
        MagicManager.spawnParticles(entity.level(), new BlastwaveParticleOptions(school.getTargetingColor(), 2.0F),
                entity.getX(), entity.getY() + 0.165F, entity.getZ(), 1, 0.0, 0.0, 0.0, 0.0, true);
    }

    /** Lazy reference to an attribute that may come from an optional mod. */
    public static DeferredHolder<Attribute, Attribute> attribute(String namespace, String path) {
        return DeferredHolder.create(Registries.ATTRIBUTE, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    /** Lazy reference to a mob effect that may come from an optional mod. */
    public static DeferredHolder<MobEffect, MobEffect> effect(String namespace, String path) {
        return DeferredHolder.create(Registries.MOB_EFFECT, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    public static final ResourceLocation WIND_SCHOOL = ResourceLocation.fromNamespaceAndPath("wind_spellbooks", "wind");
    public static final ResourceLocation GEO_SCHOOL = ResourceLocation.fromNamespaceAndPath("gtbcs_geomancy_plus", "geo");

    public static final DeferredHolder<Attribute, Attribute> WIND_SPELL_POWER = attribute("wind_spellbooks", "wind_spell_power");
    public static final DeferredHolder<Attribute, Attribute> WIND_MAGIC_RESIST = attribute("wind_spellbooks", "wind_magic_resist");
    public static final DeferredHolder<Attribute, Attribute> GEO_SPELL_POWER = attribute("gtbcs_geomancy_plus", "geo_spell_power");
    public static final DeferredHolder<Attribute, Attribute> GEO_MAGIC_RESIST = attribute("gtbcs_geomancy_plus", "geo_magic_resist");

    public static final DeferredHolder<MobEffect, MobEffect> TAILWIND = effect("wind_spellbooks", "tailwind");
    public static final DeferredHolder<MobEffect, MobEffect> AEGIS = effect("gtbcs_geomancy_plus", "aegis");

    private PetHelper() {
    }
}
