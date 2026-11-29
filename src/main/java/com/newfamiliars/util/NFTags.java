package com.newfamiliars.util;

import com.newfamiliars.NewFamiliarsMod;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

public final class NFTags {
    /** Spell tag set for one familiar: data/new_familiars/tags/irons_spellbooks/spells/<familiar>/<category>.json */
    public record SpellSet(String name, TagKey<AbstractSpell> attack, TagKey<AbstractSpell> defense, TagKey<AbstractSpell> movement,
                           TagKey<AbstractSpell> support) {
        public static SpellSet of(String familiar) {
            return new SpellSet(familiar, spell(familiar + "/attack"), spell(familiar + "/defense"), spell(familiar + "/movement"), spell(familiar + "/support"));
        }
    }

    public static final SpellSet AEROMANCER = SpellSet.of("aeromancer");
    public static final SpellSet GEOMANCER = SpellSet.of("geomancer");
    public static final SpellSet RIFTWALKER = SpellSet.of("riftwalker");
    public static final SpellSet INQUISITOR = SpellSet.of("inquisitor");
    public static final SpellSet STORMCALLER = SpellSet.of("stormcaller");
    public static final SpellSet VOLCANIST = SpellSet.of("volcanist");
    public static final SpellSet BLIGHTWEAVER = SpellSet.of("blightweaver");
    public static final SpellSet CRYOMANCER = SpellSet.of("cryomancer");
    public static final SpellSet SOULBINDER = SpellSet.of("soulbinder");
    public static final SpellSet RUNEKEEPER = SpellSet.of("runekeeper");
    public static final SpellSet SERAPH = SpellSet.of("seraph");
    public static final SpellSet RIMEBLOOD = SpellSet.of("rimeblood");

    public static final TagKey<AbstractSpell> SERAPH_HEALING = spell("seraph/healing");
    public static final TagKey<AbstractSpell> SERAPH_BUFFING = spell("seraph/buffing");
    // GEN-BEGIN tags
    public static final SpellSet TIDECALLER = SpellSet.of("tidecaller");
    public static final SpellSet ANCHORBOUND = SpellSet.of("anchorbound");
    public static final SpellSet WELLSPRING = SpellSet.of("wellspring");
    public static final SpellSet BILGEWIGHT = SpellSet.of("bilgewight");
    public static final SpellSet REEFGUNNER = SpellSet.of("reefgunner");
    public static final SpellSet TEMPEST_EEL = SpellSet.of("tempest_eel");
    public static final SpellSet STARSEER = SpellSet.of("starseer");
    public static final SpellSet FROSTCOMET = SpellSet.of("frostcomet");
    public static final SpellSet PRISM = SpellSet.of("prism");
    public static final SpellSet GLOWCAP = SpellSet.of("glowcap");
    public static final SpellSet CINDERSTEP = SpellSet.of("cinderstep");
    public static final SpellSet HOLLOW_JESTER = SpellSet.of("hollow_jester");
    public static final SpellSet PENITENT = SpellSet.of("penitent");
    public static final SpellSet RAVENER = SpellSet.of("ravener");
    public static final SpellSet SIGNAL_WRAITH = SpellSet.of("signal_wraith");
    public static final SpellSet JADE_DUELIST = SpellSet.of("jade_duelist");
    public static final TagKey<AbstractSpell> WELLSPRING_HEALING = spell("wellspring/healing");
public static final TagKey<AbstractSpell> WELLSPRING_BUFFING = spell("wellspring/buffing");
// GEN-END tags

    /** Damage types each immunity ability blocks. */
    public static final TagKey<DamageType> FEATHERS_BLESSING_IMMUNE = damage("feathers_blessing_immune");
    public static final TagKey<DamageType> ROCKPROOF_IMMUNE = damage("rockproof_immune");
    public static final TagKey<DamageType> EYE_OF_THE_STORM_IMMUNE = damage("eye_of_the_storm_immune");
    public static final TagKey<DamageType> SPRING_FED_IMMUNE = damage("spring_fed_immune");

    private static TagKey<AbstractSpell> spell(String path) {
        return new TagKey<>(SpellRegistry.SPELL_REGISTRY_KEY, NewFamiliarsMod.id(path));
    }

    private static TagKey<DamageType> damage(String path) {
        return TagKey.create(Registries.DAMAGE_TYPE, NewFamiliarsMod.id(path));
    }

    private NFTags() {
    }
}
