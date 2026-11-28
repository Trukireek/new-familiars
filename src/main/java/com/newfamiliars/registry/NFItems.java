package com.newfamiliars.registry;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.item.NFShard;
import com.newfamiliars.item.NFTrinket;
import com.newfamiliars.util.PetHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.curios.CurioBaseItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import net.alshanex.familiarslib.compat.FamiliarsCurios;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Shards and trinkets. Trinkets carry the same +10% resist / +10% spell power stats the base trinkets do,
 * for the familiar's first-listed school. Items for Wind/Geo familiars are only registered with that mod.
 */
public class NFItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, NewFamiliarsMod.MODID);
    private static final List<DeferredHolder<Item, ? extends Item>> TAB_ORDER = new ArrayList<>();

    // Trinkets
    public static final DeferredHolder<Item, CurioBaseItem> RIFTWALKER_TRINKET = trinket("riftwalker_trinket", AttributeRegistry.LIGHTNING_MAGIC_RESIST, AttributeRegistry.LIGHTNING_SPELL_POWER);
    public static final DeferredHolder<Item, CurioBaseItem> INQUISITOR_TRINKET = trinket("inquisitor_trinket", AttributeRegistry.FIRE_MAGIC_RESIST, AttributeRegistry.FIRE_SPELL_POWER);
    public static final DeferredHolder<Item, CurioBaseItem> BLIGHTWEAVER_TRINKET = trinket("blightweaver_trinket", AttributeRegistry.NATURE_MAGIC_RESIST, AttributeRegistry.NATURE_SPELL_POWER);
    public static final DeferredHolder<Item, CurioBaseItem> SOULBINDER_TRINKET = trinket("soulbinder_trinket", AttributeRegistry.BLOOD_MAGIC_RESIST, AttributeRegistry.BLOOD_SPELL_POWER);
    public static final DeferredHolder<Item, CurioBaseItem> RIMEBLOOD_TRINKET = trinket("rimeblood_trinket", AttributeRegistry.ICE_MAGIC_RESIST, AttributeRegistry.ICE_SPELL_POWER);
    public static final DeferredHolder<Item, CurioBaseItem> AEROMANCER_TRINKET;
    public static final DeferredHolder<Item, CurioBaseItem> STORMCALLER_TRINKET;
    public static final DeferredHolder<Item, CurioBaseItem> CRYOMANCER_TRINKET;
    public static final DeferredHolder<Item, CurioBaseItem> SERAPH_TRINKET;
    public static final DeferredHolder<Item, CurioBaseItem> GEOMANCER_TRINKET;
    public static final DeferredHolder<Item, CurioBaseItem> VOLCANIST_TRINKET;
    public static final DeferredHolder<Item, CurioBaseItem> RUNEKEEPER_TRINKET;

    // Shards
    public static final DeferredHolder<Item, Item> RIFTWALKER_SHARD = shard("riftwalker_shard", NFEntities.RIFTWALKER_PET);
    public static final DeferredHolder<Item, Item> INQUISITOR_SHARD = shard("inquisitor_shard", NFEntities.INQUISITOR_PET);
    public static final DeferredHolder<Item, Item> BLIGHTWEAVER_SHARD = shard("blightweaver_shard", NFEntities.BLIGHTWEAVER_PET);
    public static final DeferredHolder<Item, Item> SOULBINDER_SHARD = shard("soulbinder_shard", NFEntities.SOULBINDER_PET);
    public static final DeferredHolder<Item, Item> RIMEBLOOD_SHARD = shard("rimeblood_shard", NFEntities.RIMEBLOOD_PET);
    public static final DeferredHolder<Item, Item> AEROMANCER_SHARD;
    public static final DeferredHolder<Item, Item> STORMCALLER_SHARD;
    public static final DeferredHolder<Item, Item> CRYOMANCER_SHARD;
    public static final DeferredHolder<Item, Item> SERAPH_SHARD;
    public static final DeferredHolder<Item, Item> GEOMANCER_SHARD;
    public static final DeferredHolder<Item, Item> VOLCANIST_SHARD;
    public static final DeferredHolder<Item, Item> RUNEKEEPER_SHARD;

    static {
        if (NewFamiliarsMod.isWindSpellbooksInstalled()) {
            AEROMANCER_TRINKET = trinket("aeromancer_trinket", PetHelper.WIND_MAGIC_RESIST, PetHelper.WIND_SPELL_POWER);
            STORMCALLER_TRINKET = trinket("stormcaller_trinket", PetHelper.WIND_MAGIC_RESIST, PetHelper.WIND_SPELL_POWER);
            CRYOMANCER_TRINKET = trinket("cryomancer_trinket", AttributeRegistry.ICE_MAGIC_RESIST, AttributeRegistry.ICE_SPELL_POWER);
            SERAPH_TRINKET = trinket("seraph_trinket", AttributeRegistry.HOLY_MAGIC_RESIST, AttributeRegistry.HOLY_SPELL_POWER);
            AEROMANCER_SHARD = shard("aeromancer_shard", NFEntities.AEROMANCER_PET);
            STORMCALLER_SHARD = shard("stormcaller_shard", NFEntities.STORMCALLER_PET);
            CRYOMANCER_SHARD = shard("cryomancer_shard", NFEntities.CRYOMANCER_PET);
            SERAPH_SHARD = shard("seraph_shard", NFEntities.SERAPH_PET);
        } else {
            AEROMANCER_TRINKET = null;
            STORMCALLER_TRINKET = null;
            CRYOMANCER_TRINKET = null;
            SERAPH_TRINKET = null;
            AEROMANCER_SHARD = null;
            STORMCALLER_SHARD = null;
            CRYOMANCER_SHARD = null;
            SERAPH_SHARD = null;
        }

        if (NewFamiliarsMod.isGeomancyPlusInstalled()) {
            GEOMANCER_TRINKET = trinket("geomancer_trinket", PetHelper.GEO_MAGIC_RESIST, PetHelper.GEO_SPELL_POWER);
            VOLCANIST_TRINKET = trinket("volcanist_trinket", AttributeRegistry.FIRE_MAGIC_RESIST, AttributeRegistry.FIRE_SPELL_POWER);
            RUNEKEEPER_TRINKET = trinket("runekeeper_trinket", AttributeRegistry.EVOCATION_MAGIC_RESIST, AttributeRegistry.EVOCATION_SPELL_POWER);
            GEOMANCER_SHARD = shard("geomancer_shard", NFEntities.GEOMANCER_PET);
            VOLCANIST_SHARD = shard("volcanist_shard", NFEntities.VOLCANIST_PET);
            RUNEKEEPER_SHARD = shard("runekeeper_shard", NFEntities.RUNEKEEPER_PET);
        } else {
            GEOMANCER_TRINKET = null;
            VOLCANIST_TRINKET = null;
            RUNEKEEPER_TRINKET = null;
            GEOMANCER_SHARD = null;
            VOLCANIST_SHARD = null;
            RUNEKEEPER_SHARD = null;
        }
    }

    private static DeferredHolder<Item, CurioBaseItem> trinket(String name, Holder<Attribute> resist, Holder<Attribute> power) {
        DeferredHolder<Item, CurioBaseItem> holder = ITEMS.register(name, () -> new NFTrinket(name)
                .withAttributes(FamiliarsCurios.FAMILIAR_TRINKET_SLOT,
                        new AttributeContainer(resist, 0.1, Operation.ADD_MULTIPLIED_BASE),
                        new AttributeContainer(power, 0.1, Operation.ADD_MULTIPLIED_BASE)));
        TAB_ORDER.add(holder);
        return holder;
    }

    private static DeferredHolder<Item, Item> shard(String name, Supplier<? extends EntityType<? extends AbstractSpellCastingPet>> type) {
        DeferredHolder<Item, Item> holder = ITEMS.register(name, () -> new NFShard(type));
        TAB_ORDER.add(holder);
        return holder;
    }

    public static List<DeferredHolder<Item, ? extends Item>> creativeTabItems() {
        return Collections.unmodifiableList(TAB_ORDER);
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
