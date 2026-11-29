package com.newfamiliars.registry;

import com.newfamiliars.NewFamiliarsMod;
import net.alshanex.familiarslib.advancements.SimpleAdvancementTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Taming triggers, registered the same way FamiliarsLib registers the base familiars' triggers. */
public class NFTriggers {
    private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, NewFamiliarsMod.MODID);

    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> AEROMANCER = taming("aeromancer");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> GEOMANCER = taming("geomancer");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> RIFTWALKER = taming("riftwalker");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> INQUISITOR = taming("inquisitor");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> STORMCALLER = taming("stormcaller");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> VOLCANIST = taming("volcanist");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> BLIGHTWEAVER = taming("blightweaver");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> CRYOMANCER = taming("cryomancer");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> SOULBINDER = taming("soulbinder");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> RUNEKEEPER = taming("runekeeper");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> SERAPH = taming("seraph");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> RIMEBLOOD = taming("rimeblood");
    // GEN-BEGIN triggers
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> TIDECALLER = taming("tidecaller");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> ANCHORBOUND = taming("anchorbound");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> WELLSPRING = taming("wellspring");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> BILGEWIGHT = taming("bilgewight");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> REEFGUNNER = taming("reefgunner");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> TEMPEST_EEL = taming("tempest_eel");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> STARSEER = taming("starseer");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> FROSTCOMET = taming("frostcomet");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> PRISM = taming("prism");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> GLOWCAP = taming("glowcap");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> CINDERSTEP = taming("cinderstep");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> HOLLOW_JESTER = taming("hollow_jester");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> PENITENT = taming("penitent");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> RAVENER = taming("ravener");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> SIGNAL_WRAITH = taming("signal_wraith");
    public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> JADE_DUELIST = taming("jade_duelist");
// GEN-END triggers

    private static DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> taming(String name) {
        return TRIGGERS.register(name + "_taming", SimpleAdvancementTrigger::new);
    }

    public static void register(IEventBus eventBus) {
        TRIGGERS.register(eventBus);
    }
}
