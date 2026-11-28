package com.newfamiliars.client;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.client.NFPetRenderer.ColorLayer;
import com.newfamiliars.registry.NFEntities;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.function.Supplier;

@EventBusSubscriber(modid = NewFamiliarsMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class NFClientSetup {
    private static ColorLayer layer(String suffix, int slot) {
        return new ColorLayer(suffix, slot, false);
    }

    private static ColorLayer glowing(String suffix, int slot) {
        return new ColorLayer(suffix, slot, true);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        pet(event, NFEntities.AEROMANCER_PET, "aeromancer_pet", false, layer("robe", 0), layer("scarf", 1), glowing("eyes", 2));
        pet(event, NFEntities.GEOMANCER_PET, "geomancer_pet", false, layer("armor", 0), glowing("crystal", 1), glowing("eyes", 2));
        if (NFEntities.RIFTWALKER_PET != null) {
            event.registerEntityRenderer(NFEntities.RIFTWALKER_PET.get(),
                    context -> new NFPetRenderer<>(context, "riftwalker_pet", false, glowing("arcs", 0), glowing("eyes", 1)).withFlyingOffset(0.5));
        }
        pet(event, NFEntities.INQUISITOR_PET, "inquisitor_pet", true, glowing("eyes", 0));
        pet(event, NFEntities.STORMCALLER_PET, "stormcaller_pet", true, layer("torso", 0), layer("cloud_mantle", 1), glowing("eyes", 2));
        pet(event, NFEntities.VOLCANIST_PET, "volcanist_pet", true, glowing("eyes", 0));
        pet(event, NFEntities.BLIGHTWEAVER_PET, "blightweaver_pet", true, layer("vines", 0), layer("mushrooms", 1), glowing("eyes", 2));
        pet(event, NFEntities.CRYOMANCER_PET, "cryomancer_pet", false, glowing("eyes", 0));
        pet(event, NFEntities.SOULBINDER_PET, "soulbinder_pet", true, glowing("eyes", 0));
        pet(event, NFEntities.RUNEKEEPER_PET, "runekeeper_pet", false, glowing("rune_glow", 0), glowing("eyes", 1));
        pet(event, NFEntities.SERAPH_PET, "seraph_pet", true, layer("robe", 0), layer("wings", 1), glowing("eyes", 2));
        pet(event, NFEntities.RIMEBLOOD_PET, "rimeblood_pet", false, glowing("eyes", 0));
        if (NFEntities.RUNEKEEPER_EFFIGY != null) {
            event.registerEntityRenderer(NFEntities.RUNEKEEPER_EFFIGY.get(), RunekeeperEffigyRenderer::new);
        }
    }

    private static <T extends AbstractSpellCastingPet> void pet(EntityRenderersEvent.RegisterRenderers event, Supplier<EntityType<T>> type,
                                                               String name, boolean hasGlowmask, ColorLayer... layers) {
        if (type != null) {
            event.registerEntityRenderer(type.get(), context -> new NFPetRenderer<>(context, name, hasGlowmask, layers));
        }
    }
}
