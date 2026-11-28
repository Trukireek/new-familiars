package com.newfamiliars.gametest;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.registry.NFEntities;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Smoke tests: each familiar spawns, survives 40 ticks of AI, and has the number of spells the design doc lists.
 * Dev-only (separate source set); not part of the mod jar.
 */
@GameTestHolder(NewFamiliarsMod.MODID)
@EventBusSubscriber(modid = NewFamiliarsMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class NFGameTests {
    private static final String TEMPLATE = NewFamiliarsMod.MODID + ":empty";

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        event.register(NFGameTests.class);
    }

    private static Map<String, Object[]> familiars() {
        Map<String, Object[]> map = new LinkedHashMap<>();
        map.put("aeromancer", new Object[]{NFEntities.AEROMANCER_PET, 8});
        map.put("geomancer", new Object[]{NFEntities.GEOMANCER_PET, 8});
        map.put("riftwalker", new Object[]{NFEntities.RIFTWALKER_PET, 8});
        map.put("inquisitor", new Object[]{NFEntities.INQUISITOR_PET, 8});
        map.put("stormcaller", new Object[]{NFEntities.STORMCALLER_PET, 8});
        map.put("volcanist", new Object[]{NFEntities.VOLCANIST_PET, 8});
        map.put("blightweaver", new Object[]{NFEntities.BLIGHTWEAVER_PET, 7});
        map.put("cryomancer", new Object[]{NFEntities.CRYOMANCER_PET, 8});
        map.put("soulbinder", new Object[]{NFEntities.SOULBINDER_PET, 8});
        map.put("runekeeper", new Object[]{NFEntities.RUNEKEEPER_PET, 8});
        map.put("seraph", new Object[]{NFEntities.SERAPH_PET, 8});
        map.put("rimeblood", new Object[]{NFEntities.RIMEBLOOD_PET, 8});
        return map;
    }

    @GameTestGenerator
    @SuppressWarnings("unchecked")
    public static List<TestFunction> spawnTests() {
        List<TestFunction> tests = new ArrayList<>();
        familiars().forEach((name, data) -> {
            Supplier<? extends EntityType<? extends AbstractSpellCastingPet>> type = (Supplier<? extends EntityType<? extends AbstractSpellCastingPet>>) data[0];
            int expectedSpells = (int) data[1];
            if (type == null) {
                NewFamiliarsMod.LOGGER.info("[gametest] {} not registered (its addon mod is not installed) - skipped", name);
                return;
            }
            tests.add(new TestFunction("new_familiars", "new_familiars.spawn_" + name, TEMPLATE, 100, 0L, true, helper -> {
                AbstractSpellCastingPet pet = helper.spawn(type.get(), new BlockPos(2, 2, 2));
                int spells = pet.getCompendiumSpells().size();
                if (spells != expectedSpells) {
                    helper.fail(name + ": expected " + expectedSpells + " spells, got " + spells + " " + pet.getCompendiumSpells());
                }
                if (pet.getCompendiumAbilities().size() != 2) {
                    helper.fail(name + ": expected 2 abilities");
                }
                helper.runAfterDelay(40, () -> {
                    if (!pet.isAlive() || pet.isRemoved()) {
                        helper.fail(name + " did not survive 40 ticks");
                    }
                    NewFamiliarsMod.LOGGER.info("[gametest] {} OK: {} spells, health {}/{}", name, spells, pet.getHealth(), pet.getMaxHealth());
                    helper.succeed();
                });
            }));
        });

        if (NFEntities.RUNEKEEPER_EFFIGY != null) {
            tests.add(new TestFunction("new_familiars", "new_familiars.stone_effigy", TEMPLATE, 100, 0L, true, helper -> {
                LivingEntity effigy = helper.spawn(NFEntities.RUNEKEEPER_EFFIGY.get(), new BlockPos(2, 2, 2));
                helper.runAfterDelay(10, () -> {
                    if (!effigy.isAlive()) {
                        helper.fail("effigy despawned early");
                    }
                    helper.succeed();
                });
            }));
        }
        return tests;
    }
}
