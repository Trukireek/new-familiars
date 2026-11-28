package com.newfamiliars.gametest;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.registry.NFEntities;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * -PspellProbe: for every spell from the other spell mods, record school / cast type, then have a familiar
 * (Inquisitor) cast it at a skeleton and catch any error. Output: [probe] lines in the log.
 */
@EventBusSubscriber(modid = NewFamiliarsMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class NFSpellProbe {
    private static final Set<String> MODS = Set.of("wind_spellbooks", "gtbcs_geomancy_plus", "discerning_the_eldritch",
            "hazennstuff", "somakespells", "apprenticecodex");
    private static final Set<String> SKIP = Set.of(System.getProperty("new_familiars.probeSkip", "").split(","));
    private static final int STEP = 30;

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        if (Boolean.getBoolean("new_familiars.spellProbe")) {
            event.register(NFSpellProbe.class);
        }
    }

    @GameTestGenerator
    public static List<TestFunction> probe() {
        List<AbstractSpell> spells = SpellRegistry.REGISTRY.stream()
                .filter(s -> MODS.contains(s.getSpellResource().getNamespace()))
                .filter(s -> !SKIP.contains(s.getSpellResource().toString()))
                .sorted((a, b) -> a.getSpellResource().toString().compareTo(b.getSpellResource().toString()))
                .toList();
        List<TestFunction> tests = new ArrayList<>();
        tests.add(new TestFunction("new_familiars_probe", "new_familiars.spell_probe", NewFamiliarsMod.MODID + ":arena",
                spells.size() * STEP + 200, 0L, true, helper -> {
            LivingEntity[] caster = {null};
            Skeleton[] target = {null};
            Runnable reset = () -> {
                AABB box = new AABB(helper.absolutePos(new BlockPos(1, 1, 1)).getCenter(), helper.absolutePos(new BlockPos(17, 12, 17)).getCenter());
                for (Entity e : helper.getLevel().getEntities((Entity) null, box, e -> !(e instanceof net.minecraft.world.entity.player.Player))) {
                    e.discard();
                }
                var c = helper.spawn(NFEntities.INQUISITOR_PET.get(), new BlockPos(9, 2, 14));
                c.setNoAi(true);
                caster[0] = c;
                target[0] = helper.spawn(EntityType.SKELETON, new BlockPos(9, 2, 6));
                target[0].setNoAi(true);
                target[0].setPersistenceRequired();
                c.setTarget(target[0]);
                c.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target[0].getEyePosition());
            };
            int[] tick = {0};
            helper.onEachTick(() -> {
                int t = tick[0]++;
                int i = t / STEP, phase = t % STEP;
                if (i >= spells.size()) {
                    return;
                }
                if (phase == 1) {
                    reset.run();
                }
                if (phase == 3) {
                    AbstractSpell spell = spells.get(i);
                    String id = spell.getSpellResource().toString();
                    var cfg = spell.getDefaultConfig();
                    String info = String.format("school=%s type=%s maxLvl=%d enabled=%s", cfg.schoolResource, spell.getCastType(),
                            cfg.maxLevel, cfg.enabled);
                    var mob = (io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob) caster[0];
                    int lvl = Math.max(1, Math.min(3, cfg.maxLevel));
                    String result;
                    try {
                        boolean pre = spell.checkPreCastConditions(helper.getLevel(), lvl, mob, mob.getMagicData());
                        spell.onServerPreCast(helper.getLevel(), lvl, mob, mob.getMagicData());
                        spell.onCast(helper.getLevel(), lvl, mob, CastSource.MOB, mob.getMagicData());
                        result = pre ? "OK" : "OK(precheck=false)";
                    } catch (Throwable th) {
                        StringWriter sw = new StringWriter();
                        th.printStackTrace(new PrintWriter(sw));
                        String where = sw.toString().lines().filter(l -> l.contains("at ")).limit(2).map(String::trim).reduce((a, b) -> a + " <- " + b).orElse("");
                        result = "ERROR " + th.getClass().getSimpleName() + ": " + th.getMessage() + " @ " + where;
                    }
                    NewFamiliarsMod.LOGGER.info("[probe] {} | {} | {}", id, info, result);
                }
            });
            helper.runAfterDelay(spells.size() * STEP + 50, helper::succeed);
        }));
        return tests;
    }
}
