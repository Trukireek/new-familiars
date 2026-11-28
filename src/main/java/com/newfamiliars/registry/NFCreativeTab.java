package com.newfamiliars.registry;

import com.newfamiliars.NewFamiliarsMod;
import io.redspace.ironsspellbooks.registries.CreativeTabRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NFCreativeTab {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NewFamiliarsMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.new_familiars.main_tab"))
                    .icon(() -> new ItemStack(NFItems.INQUISITOR_TRINKET.get()))
                    .displayItems((enabledFeatures, entries) -> NFItems.creativeTabItems().forEach(item -> entries.accept(item.get())))
                    .withTabsBefore(CreativeTabRegistry.EQUIPMENT_TAB.getId())
                    .build());

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }
}
