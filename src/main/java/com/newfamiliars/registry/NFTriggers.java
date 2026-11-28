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

    private static DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> taming(String name) {
        return TRIGGERS.register(name + "_taming", SimpleAdvancementTrigger::new);
    }

    public static void register(IEventBus eventBus) {
        TRIGGERS.register(eventBus);
    }
}
