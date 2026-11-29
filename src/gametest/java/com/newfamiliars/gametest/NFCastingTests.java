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
    /** Melee hits landed per familiar (direct mob attacks). */
    static final java.util.Map<java.util.UUID, Integer> MELEE_HITS = new java.util.concurrent.ConcurrentHashMap<>();

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        if (Boolean.getBoolean("new_familiars.castingTests")) {
            event.register(NFCastingTests.class);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e) -> {
                if (e.getSource().getEntity() instanceof AbstractSpellCastingPet pet && e.getSource().is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK)) {
                    MELEE_HITS.merge(pet.getUUID(), 1, Integer::sum);
                }
            });
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> {
                if (e.getEntity() instanceof AbstractSpellCastingPet pet) {
                    NewFamiliarsMod.LOGGER.info("[death] {} killed by {} ({}), last casts {}", pet.getType().toShortString(), e.getSource().getMsgId(),
                            e.getSource().getEntity() == null ? "no entity" : e.getSource().getEntity().getType().toShortString(),
                            CastLog.CASTS.getOrDefault(pet.getUUID(), List.of()).stream().skip(Math.max(0, CastLog.CASTS.getOrDefault(pet.getUUID(), List.of()).size() - 3)).toList());
                }
            });
        }
    }

    private static List<AbstractSpell> expected(NFTags.SpellSet set, String extraPrefix) {
        List<AbstractSpell> all = new ArrayList<>();
        for (TagKey<AbstractSpell> t : List.of(set.attack(), set.defense(), set.movement(), set.support())) {
            all.addAll(HelperMethods.getSpellsFromTag(t));
        }
        all.addAll(HelperMethods.getSpellsFromTag(new TagKey<>(io.redspace.ironsspellbooks.api.registry.SpellRegistry.SPELL_REGISTRY_KEY, NewFamiliarsMod.id(extraPrefix + "/healing"))));
        all.addAll(HelperMethods.getSpellsFromTag(new TagKey<>(io.redspace.ironsspellbooks.api.registry.SpellRegistry.SPELL_REGISTRY_KEY, NewFamiliarsMod.id(extraPrefix + "/buffing"))));
        return all.stream().distinct().toList();
    }

    private static long defenseCasts(NFTags.SpellSet set, List<String> log) {
        List<String> defense = HelperMethods.getSpellsFromTag(set.defense()).stream().map(sp -> sp.getSpellResource().toString()).toList();
        return log.stream().filter(defense::contains).count();
    }

    /** Flyers vs a tanky zombie standing under them for 2 minutes: checks they defend against close attackers. */
    @GameTestGenerator
    @SuppressWarnings("unchecked")
    public static List<TestFunction> meleeDefenseTests() {
        Map<String, Object[]> map = new LinkedHashMap<>();
        map.put("aeromancer", new Object[]{NFEntities.AEROMANCER_PET, NFTags.AEROMANCER});
        map.put("stormcaller", new Object[]{NFEntities.STORMCALLER_PET, NFTags.STORMCALLER});
        map.put("cryomancer", new Object[]{NFEntities.CRYOMANCER_PET, NFTags.CRYOMANCER});
        map.put("seraph", new Object[]{NFEntities.SERAPH_PET, NFTags.SERAPH});
        List<TestFunction> tests = new ArrayList<>();
        map.forEach((name, data) -> {
            Supplier<? extends EntityType<? extends AbstractSpellCastingPet>> type = (Supplier<? extends EntityType<? extends AbstractSpellCastingPet>>) data[0];
            NFTags.SpellSet set = (NFTags.SpellSet) data[1];
            if (type == null) {
                return;
            }
            tests.add(new TestFunction("new_familiars_melee", "new_familiars.melee_" + name, NewFamiliarsMod.MODID + ":arena",
                    2500, 0L, true, helper -> {
                AbstractSpellCastingPet pet = helper.spawn(type.get(), new BlockPos(9, 2, 9));
                net.minecraft.world.entity.monster.Zombie[] z = new net.minecraft.world.entity.monster.Zombie[1];
                Runnable spawnZombie = () -> {
                    var zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(9, 2, 11));
                    zombie.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(NewFamiliarsMod.MODID, "test_hp"), 2000, AttributeModifier.Operation.ADD_VALUE));
                    zombie.setHealth(zombie.getMaxHealth());
                    zombie.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100000, 4));
                    zombie.setPersistenceRequired();
                    z[0] = zombie;
                };
                spawnZombie.run();
                helper.onEachTick(() -> {
                    if (z[0] == null || !z[0].isAlive()) {
                        spawnZombie.run();
                    }
                    if (pet.isAlive()) {
                        if (pet.getTarget() != z[0]) {
                            pet.setTarget(z[0]);
                        }
                        z[0].setTarget(pet);
                        if (pet.getHealth() < pet.getMaxHealth() * 0.3F) {
                            pet.heal(pet.getMaxHealth());
                        }
                    }
                });
                helper.runAfterDelay(2400, () -> {
                    List<String> log = CastLog.CASTS.getOrDefault(pet.getUUID(), List.of());
                    NewFamiliarsMod.LOGGER.info("[melee] {}: {} casts, {} defense | spells={}", name, log.size(), defenseCasts(set, log),
                            log.stream().distinct().toList());
                    helper.succeed();
                });
            }));
        });
        return tests;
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
        map.put("tidecaller", new Object[]{NFEntities.TIDECALLER_PET, NFTags.TIDECALLER});
        map.put("anchorbound", new Object[]{NFEntities.ANCHORBOUND_PET, NFTags.ANCHORBOUND});
        map.put("wellspring", new Object[]{NFEntities.WELLSPRING_PET, NFTags.WELLSPRING});
        map.put("bilgewight", new Object[]{NFEntities.BILGEWIGHT_PET, NFTags.BILGEWIGHT});
        map.put("reefgunner", new Object[]{NFEntities.REEFGUNNER_PET, NFTags.REEFGUNNER});
        map.put("tempest_eel", new Object[]{NFEntities.TEMPEST_EEL_PET, NFTags.TEMPEST_EEL});
        map.put("starseer", new Object[]{NFEntities.STARSEER_PET, NFTags.STARSEER});
        map.put("frostcomet", new Object[]{NFEntities.FROSTCOMET_PET, NFTags.FROSTCOMET});
        map.put("prism", new Object[]{NFEntities.PRISM_PET, NFTags.PRISM});
        map.put("glowcap", new Object[]{NFEntities.GLOWCAP_PET, NFTags.GLOWCAP});
        map.put("cinderstep", new Object[]{NFEntities.CINDERSTEP_PET, NFTags.CINDERSTEP});
        map.put("hollow_jester", new Object[]{NFEntities.HOLLOW_JESTER_PET, NFTags.HOLLOW_JESTER});
        map.put("penitent", new Object[]{NFEntities.PENITENT_PET, NFTags.PENITENT});
        map.put("ravener", new Object[]{NFEntities.RAVENER_PET, NFTags.RAVENER});
        map.put("signal_wraith", new Object[]{NFEntities.SIGNAL_WRAITH_PET, NFTags.SIGNAL_WRAITH});
        map.put("jade_duelist", new Object[]{NFEntities.JADE_DUELIST_PET, NFTags.JADE_DUELIST});

        List<TestFunction> tests = new ArrayList<>();
        java.util.Set<String> only = new java.util.HashSet<>(java.util.Arrays.asList(System.getProperty("new_familiars.castingOnly", "").split(",")));
        map.forEach((name, data) -> {
            Supplier<? extends EntityType<? extends AbstractSpellCastingPet>> type = (Supplier<? extends EntityType<? extends AbstractSpellCastingPet>>) data[0];
            NFTags.SpellSet set = (NFTags.SpellSet) data[1];
            if (type == null || (!only.contains("") && !only.contains(name))) {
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
                    List<String> expected = expected(set, name).stream()
                            .map(sp -> sp.getSpellResource().toString()).toList();
                    List<String> missing = expected.stream().filter(e -> !cast.contains(e)).toList();
                    List<String> extra = cast.stream().filter(c -> !expected.contains(c)).toList();
                    NewFamiliarsMod.LOGGER.info("[casting] {}: {} melee hits, {} casts ({} defense), used {}/{} spells | never cast={} | failed pre-cast checks={} | other={} | alive={} target={} goals={}",
                            name, MELEE_HITS.getOrDefault(pet.getUUID(), 0), casts[0], defenseCasts(set, log), expected.size() - missing.size(), expected.size(), missing,
                            rejected.stream().distinct().toList(), extra, pet.isAlive(), pet.getTarget() == null ? null : pet.getTarget().getType(), goals);
                    helper.succeed();
                });
            }));
        });
        return tests;
    }
}
