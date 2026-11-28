package com.newfamiliars.gametest;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.registry.NFEntities;
import com.newfamiliars.util.NFTags;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.util.HelperMethods;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Skeleton;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Combat test: each familiar fights a tanky skeleton (which shoots back) inside a glass arena for 2 minutes.
 * Logs which of its tagged spells it actually cast. Report-only: never fails on spell coverage.
 * Run with -Dnew_familiars.castingTests=true (see build.gradle gameTestServer run).
 */
// Not @GameTestHolder: NeoForge auto-registers those; this class is registered only with -PcastingTests.
@EventBusSubscriber(modid = NewFamiliarsMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class NFCastingTests {
    private static final int DURATION = 7200;

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        if (Boolean.getBoolean("new_familiars.castingTests")) {
            event.register(NFCastingTests.class);
        }
    }

    private static List<AbstractSpell> expected(NFTags.SpellSet set, String extraPrefix) {
        List<AbstractSpell> all = new ArrayList<>();
        for (TagKey<AbstractSpell> t : List.of(set.attack(), set.defense(), set.movement(), set.support())) {
            all.addAll(HelperMethods.getSpellsFromTag(t));
        }
        if (extraPrefix != null) {
            all.addAll(HelperMethods.getSpellsFromTag(NFTags.SERAPH_HEALING));
            all.addAll(HelperMethods.getSpellsFromTag(NFTags.SERAPH_BUFFING));
        }
        return all.stream().distinct().toList();
    }

    @GameTestGenerator
    @SuppressWarnings("unchecked")
    public static List<TestFunction> castingTests() {
        Map<String, Object[]> map = new LinkedHashMap<>();
        map.put("aeromancer", new Object[]{NFEntities.AEROMANCER_PET, NFTags.AEROMANCER});
        map.put("geomancer", new Object[]{NFEntities.GEOMANCER_PET, NFTags.GEOMANCER});
        map.put("riftwalker", new Object[]{NFEntities.RIFTWALKER_PET, NFTags.RIFTWALKER});
        map.put("inquisitor", new Object[]{NFEntities.INQUISITOR_PET, NFTags.INQUISITOR});
        map.put("stormcaller", new Object[]{NFEntities.STORMCALLER_PET, NFTags.STORMCALLER});
        map.put("volcanist", new Object[]{NFEntities.VOLCANIST_PET, NFTags.VOLCANIST});
        map.put("blightweaver", new Object[]{NFEntities.BLIGHTWEAVER_PET, NFTags.BLIGHTWEAVER});
        map.put("cryomancer", new Object[]{NFEntities.CRYOMANCER_PET, NFTags.CRYOMANCER});
        map.put("soulbinder", new Object[]{NFEntities.SOULBINDER_PET, NFTags.SOULBINDER});
        map.put("runekeeper", new Object[]{NFEntities.RUNEKEEPER_PET, NFTags.RUNEKEEPER});
        map.put("seraph", new Object[]{NFEntities.SERAPH_PET, NFTags.SERAPH});
        map.put("rimeblood", new Object[]{NFEntities.RIMEBLOOD_PET, NFTags.RIMEBLOOD});

        List<TestFunction> tests = new ArrayList<>();
        map.forEach((name, data) -> {
            Supplier<? extends EntityType<? extends AbstractSpellCastingPet>> type = (Supplier<? extends EntityType<? extends AbstractSpellCastingPet>>) data[0];
            NFTags.SpellSet set = (NFTags.SpellSet) data[1];
            if (type == null) {
                return;
            }
            tests.add(new TestFunction("new_familiars_casting", "new_familiars.cast_" + name, NewFamiliarsMod.MODID + ":arena",
                    DURATION + 100, 0L, true, helper -> {
                AbstractSpellCastingPet pet = helper.spawn(type.get(), new BlockPos(9, 2, 14));
                Skeleton[] dummy = new Skeleton[1];
                Set<String> cast = new LinkedHashSet<>();
                int[] casts = {0};
                String[] last = {""};
                Runnable spawnDummy = () -> {
                    Skeleton s = helper.spawn(EntityType.SKELETON, new BlockPos(9, 2, 4));
                    s.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(NewFamiliarsMod.MODID, "test_hp"), 2000, AttributeModifier.Operation.ADD_VALUE));
                    s.setHealth(s.getMaxHealth());
                    s.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100000, 4));
                    s.setPersistenceRequired();
                    dummy[0] = s;
                };
                spawnDummy.run();
                helper.onEachTick(() -> {
                    if (dummy[0] == null || !dummy[0].isAlive()) {
                        spawnDummy.run();
                    }
                    if (pet.isAlive()) {
                        if (pet.getTarget() != dummy[0]) {
                            pet.setTarget(dummy[0]);
                        }
                        dummy[0].setTarget(pet);
                        if (pet.getHealth() < pet.getMaxHealth() * 0.3F) {
                            pet.heal(pet.getMaxHealth()); // keep the test running; defense spells still trigger on damage
                        }
                    }
                });
                helper.runAfterDelay(DURATION, () -> {
                    List<String> log = CastLog.CASTS.getOrDefault(pet.getUUID(), List.of());
                    List<String> rejected = CastLog.REJECTED.getOrDefault(pet.getUUID(), List.of());
                    cast.addAll(log);
                    casts[0] = log.size();
                    String goals = pet.goalSelector.getAvailableGoals().stream().filter(g -> g.isRunning())
                            .map(g -> g.getGoal().getClass().getSimpleName()).toList().toString();
                    List<String> expected = expected(set, name.equals("seraph") ? "seraph" : null).stream()
                            .map(sp -> sp.getSpellResource().toString()).toList();
                    List<String> missing = expected.stream().filter(e -> !cast.contains(e)).toList();
                    List<String> extra = cast.stream().filter(c -> !expected.contains(c)).toList();
                    NewFamiliarsMod.LOGGER.info("[casting] {}: {} casts, used {}/{} spells | never cast={} | failed pre-cast checks={} | other={} | alive={} target={} goals={}",
                            name, casts[0], expected.size() - missing.size(), expected.size(), missing,
                            rejected.stream().distinct().toList(), extra, pet.isAlive(), pet.getTarget() == null ? null : pet.getTarget().getType(), goals);
                    helper.succeed();
                });
            }));
        });
        return tests;
    }
}
