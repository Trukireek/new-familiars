package com.newfamiliars.gametest;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.registry.NFEntities;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * -PspellMeasure: casts every familiar spell (and every candidate spell for new familiars) at the level familiars
 * actually use (20% of max level, like Alshanex's 0.1-0.3 spell quality) into a cluster of five dummies, and records
 * total damage dealt and how many dummies were hit within the cast plus 6 seconds. Writes run/spell_measure.tsv.
 */
@EventBusSubscriber(modid = NewFamiliarsMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class NFSpellMeasure {
    private static final int CHUNKS = 12;
    private static final int AFTER = 120;
    private static final Map<UUID, double[]> DAMAGE = new ConcurrentHashMap<>();
    private static final Map<UUID, Set<UUID>> HITS = new ConcurrentHashMap<>();
    private static final Map<UUID, UUID> DUMMY_TO_CASTER = new ConcurrentHashMap<>();
    private static final List<String> ROWS = java.util.Collections.synchronizedList(new ArrayList<>());

    /** Spells used or proposed for the new familiars that aren't in any current tag. */
    private static final List<String> CANDIDATES = List.of(
            // current signatures
            "apprenticecodex:fujin", "somakespells:incinerator_judgment", "somakespells:thunder_cloud", "somakespells:eruption",
            "hazennstuff:hailstorm", "somakespells:crimson_marionette", "somakespells:sovereign_armory",
            // new familiars
            "somakespells:water_ball", "somakespells:water_spear", "somakespells:submerge", "somakespells:tsunami",
            "somakespells:hydro_slash", "somakespells:tidal_grasp", "somakespells:tidal_dash", "somakespells:sea_serpent_jet",
            "somakespells:sea_serpent", "somakespells:inverted_sea", "somakespells:summon_drowned", "somakespells:crimson_depths",
            "somakespells:abyssal_orbs", "apprenticecodex:arcane_blast", "apprenticecodex:sacred_arrow", "hazennstuff:golden_shower",
            "hazennstuff:bone_bolt", "apprenticecodex:higanbana", "hazennstuff:hydrobullet", "hazennstuff:horn_shell",
            "hazennstuff:shard_sword", "hazennstuff:trident_jetstream", "hazennstuff:water_bolt", "somakespells:lightning_lash",
            "somakespells:crawling_current", "somakespells:lightning_ball", "hazennstuff:razorblade_typhoon", "hazennstuff:cosmic_bolt",
            "hazennstuff:shooting_star", "apprenticecodex:lock_on_ray", "hazennstuff:moonkissed", "gtbcs_geomancy_plus:solar_beam",
            "hazennstuff:ice_arrow", "apprenticecodex:inscribe_ice", "apprenticecodex:lunar_aim", "hazennstuff:syringe_barrage",
            "hazennstuff:spectral_axe", "somakespells:resonant_pulse", "hazennstuff:call_forth_terraprisma", "hazennstuff:prismatic_shift",
            "hazennstuff:terraprismic_barrage", "hazennstuff:death_sentence", "hazennstuff:fiery_dagger", "somakespells:fire_blast",
            "hazennstuff:umbrashift_barrage", "hazennstuff:nights_edge_strike", "hazennstuff:cinderous_step", "hazennstuff:scorching_slash",
            "hazennstuff:arcane_cards", "hazennstuff:shadow_reaver", "somakespells:ram_tchum", "somakespells:jingle_bell",
            "discerning_the_eldritch:blades_of_rancor", "discerning_the_eldritch:libras_judgement", "discerning_the_eldritch:ravenous_revenant",
            "discerning_the_eldritch:silence", "hazennstuff:soul_seekers", "somakespells:lightning_spear", "discerning_the_eldritch:crystalline_carver",
            "somakespells:axe_cleave", "somakespells:halberd_strike", "apprenticecodex:heavenly_fist", "somakespells:lightning_swarm",
            "somakespells:lightning_field", "somakespells:apocalyptic_burst", "hazennstuff:endraconic_meteor", "apprenticecodex:archer_multiple",
            "apprenticecodex:tiro_volley", "wind_spellbooks:iron_slash", "somakespells:fire_orbs", "somakespells:pumpkin_bomb",
            "apprenticecodex:combustion_jet", "hazennstuff:evercomet_barrage", "somakespells:lightning_dance", "somakespells:water_control",
            "somakespells:storm_aura", "somakespells:funeral_bloom", "somakespells:fragmented_requiem", "somakespells:withered_rose_vortex",
            "somakespells:bloody_legacy", "somakespells:firestorm_vortex", "somakespells:phantom_barrage", "somakespells:desert_wrath",
            "somakespells:render_rush", "apprenticecodex:totem_of_permafrost", "apprenticecodex:frost_rune", "discerning_the_eldritch:esoteric_edge",
            "discerning_the_eldritch:zealous_harbinger", "discerning_the_eldritch:vein_ripper", "apprenticecodex:graced_rain",
            "apprenticecodex:slash_blade", "apprenticecodex:shiden", "apprenticecodex:thermal_slice", "apprenticecodex:magic_spear",
            "somakespells:lady_of_the_void", "gtbcs_geomancy_plus:solar_storm", "gtbcs_geomancy_plus:seismic_surf",
            "irons_spellbooks:magic_missile", "irons_spellbooks:sunbeam", "irons_spellbooks:stomp", "irons_spellbooks:acid_orb",
            "irons_spellbooks:ice_block", "irons_spellbooks:snowball", "irons_spellbooks:magma_bomb", "irons_spellbooks:lob_creeper",
            "irons_spellbooks:chain_creeper", "irons_spellbooks:blaze_storm", "irons_spellbooks:fireball", "irons_spellbooks:firebolt",
            "irons_spellbooks:scorch", "irons_spellbooks:devour", "irons_spellbooks:blood_needles", "irons_spellbooks:sonic_boom",
            "irons_spellbooks:sculk_tentacles", "irons_spellbooks:eldritch_blast", "irons_spellbooks:root", "irons_spellbooks:oakskin",
            "irons_spellbooks:firecracker", "irons_spellbooks:fang_strike", "irons_spellbooks:fang_ward", "irons_spellbooks:wisp",
            "irons_spellbooks:guiding_bolt", "irons_spellbooks:poison_splash", "irons_spellbooks:firefly_swarm");

    /** Alshanex's familiars' attack spells, for calibrating cast speed against his kits. */
    static final Map<String, List<String>> ALSHANEX = Map.ofEntries(
            Map.entry("archmage", List.of("magic_missile", "firebolt", "icicle", "guiding_bolt", "eldritch_blast")),
            Map.entry("cleric", List.of("sunbeam", "wisp", "guiding_bolt")),
            Map.entry("dragon_warrior", List.of("magic_missile", "dragon_breath", "shadow_slash")),
            Map.entry("druid", List.of("firefly_swarm", "lob_creeper")),
            Map.entry("frostling", List.of("ice_block", "ice_spikes", "icicle", "snowball", "cone_of_cold")),
            Map.entry("hunter", List.of("magic_arrow", "stomp", "firecracker", "fire_arrow", "poison_arrow")),
            Map.entry("illusionist", List.of("fang_strike", "gust", "lob_creeper", "firecracker")),
            Map.entry("mage", List.of("ball_lightning", "chain_lightning", "electrocute")),
            Map.entry("necromancer", List.of("devour", "blood_needles", "blood_slash", "wither_skull", "firefly_swarm", "ray_of_siphoning")),
            Map.entry("plague", List.of("acid_orb", "firefly_swarm", "poison_splash", "poison_breath")),
            Map.entry("scorcher", List.of("fireball", "firebolt", "magma_bomb", "scorch", "fire_breath", "blaze_storm")),
            Map.entry("summoner", List.of("devour", "sonic_boom", "sculk_tentacles", "eldritch_blast")));

    /** Every spell in our familiar tag files (tags aren't loaded yet when tests are generated, so read the files). */
    static List<String> tagSpells() {
        List<String> ids = new ArrayList<>();
        Path dir = Path.of("../src/main/resources/data/new_familiars/tags/irons_spellbooks/spells");
        try (var files = Files.walk(dir)) {
            for (Path f : files.filter(x -> x.toString().endsWith(".json")).toList()) {
                var json = com.google.gson.JsonParser.parseString(Files.readString(f)).getAsJsonObject();
                for (var v : json.getAsJsonArray("values")) {
                    ids.add(v.isJsonPrimitive() ? v.getAsString() : v.getAsJsonObject().get("id").getAsString());
                }
            }
        } catch (IOException e) {
            NewFamiliarsMod.LOGGER.error("[measure] could not read tags", e);
        }
        return ids;
    }

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        if (Boolean.getBoolean("new_familiars.spellMeasure")) {
            NeoForge.EVENT_BUS.addListener(NFSpellMeasure::onDamage);
            NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) -> write());
            event.register(NFSpellMeasure.class);
        }
    }

    private static void onDamage(LivingDamageEvent.Post event) {
        UUID caster = DUMMY_TO_CASTER.get(event.getEntity().getUUID());
        if (caster != null) {
            DAMAGE.computeIfAbsent(caster, k -> new double[1])[0] += event.getNewDamage();
            HITS.computeIfAbsent(caster, k -> ConcurrentHashMap.newKeySet()).add(event.getEntity().getUUID());
        }
    }

    private static List<AbstractSpell> spells() {
        Set<String> ids = new LinkedHashSet<>();
        String only = System.getProperty("new_familiars.measureOnly", "");
        if (!only.isEmpty()) {
            ids.addAll(List.of(only.split(",")));
        } else {
            ids.addAll(CANDIDATES);
            ids.addAll(tagSpells());
            ALSHANEX.values().forEach(l -> l.forEach(x -> ids.add("irons_spellbooks:" + x)));
        }
        List<AbstractSpell> result = new ArrayList<>();
        for (String id : ids) {
            AbstractSpell s = SpellRegistry.getSpell(ResourceLocation.parse(id));
            if (s != null && s != SpellRegistry.none()) {
                result.add(s);
            } else {
                NewFamiliarsMod.LOGGER.warn("[measure] missing spell {}", id);
            }
        }
        return result;
    }

    @GameTestGenerator
    public static List<TestFunction> measure() {
        List<AbstractSpell> all = spells();
        List<TestFunction> tests = new ArrayList<>();
        for (int c = 0; c < CHUNKS; c++) {
            List<AbstractSpell> chunk = new ArrayList<>();
            List<Boolean> flying = new ArrayList<>();
            List<Boolean> lowAim = new ArrayList<>();
            for (int i = c; i < all.size(); i += CHUNKS) {
                for (boolean fly : new boolean[]{false, true}) {
                    for (boolean low : new boolean[]{false, true}) {
                        chunk.add(all.get(i));
                        flying.add(fly);
                        lowAim.add(low);
                    }
                }
            }
            int[] starts = new int[chunk.size() + 1];
            for (int i = 0; i < chunk.size(); i++) {
                AbstractSpell s = chunk.get(i);
                starts[i + 1] = starts[i] + 10 + Math.min(200, Math.max(0, s.getCastTime(level(s)))) + AFTER;
            }
            final int chunkNo = c;
            tests.add(new TestFunction("new_familiars_measure", "new_familiars.measure_" + c, NewFamiliarsMod.MODID + ":arena",
                    starts[chunk.size()] + 200, 0L, true, helper -> {
                AbstractSpellCastingMob[] caster = {null};
                List<Vindicator> dummies = new ArrayList<>();
                int[] tick = {0};
                int[] index = {-1};
                helper.onEachTick(() -> {
                    int t = tick[0]++;
                    int i = index[0];
                    if (i + 1 < starts.length && t == starts[i + 1]) {
                        if (i >= 0) {
                            record(chunk.get(i), caster[0], flying.get(i), lowAim.get(i));
                        }
                        index[0] = ++i;
                        if (i >= chunk.size()) {
                            if (chunkNo == 0) {
                                dumpSchools();
                            }
                            helper.succeed();
                            return;
                        }
                        AABB box = new AABB(helper.absolutePos(new BlockPos(1, 1, 1)).getCenter(), helper.absolutePos(new BlockPos(17, 12, 17)).getCenter());
                        for (Entity e : helper.getLevel().getEntities((Entity) null, box, e -> !(e instanceof net.minecraft.world.entity.player.Player))) {
                            e.discard();
                        }
                        dummies.clear();
                        boolean fly = flying.get(i);
                        for (int y = 2; y <= 5; y++) {
                            helper.setBlock(new BlockPos(9, y, 14), fly ? net.minecraft.world.level.block.Blocks.GLASS : net.minecraft.world.level.block.Blocks.AIR);
                        }
                        var pet = helper.spawn(NFEntities.INQUISITOR_PET.get(), new BlockPos(9, fly ? 6 : 2, 14));
                        pet.goalSelector.removeAllGoals(g -> true);
                        pet.targetSelector.removeAllGoals(g -> true);
                        caster[0] = pet;
                        int[][] offsets = {{0, 0}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}};
                        for (int[] o : offsets) {
                            Vindicator v = helper.spawn(EntityType.VINDICATOR, new BlockPos(9 + o[0], 2, 9 + o[1]));
                            v.goalSelector.removeAllGoals(g -> true);
                            v.targetSelector.removeAllGoals(g -> true);
                            v.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
                            v.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
                            v.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(
                                    NewFamiliarsMod.id("measure_hp"), 5000, AttributeModifier.Operation.ADD_VALUE));
                            v.setHealth(v.getMaxHealth());
                            v.setPersistenceRequired();
                            DUMMY_TO_CASTER.put(v.getUUID(), pet.getUUID());
                            dummies.add(v);
                        }
                        pet.setTarget(dummies.get(0));
                    }
                    AbstractSpellCastingMob pet = caster[0];
                    if (pet != null && i >= 0 && i < chunk.size() && (t == starts[i] + 8 || t == starts[i] + 30 || t == starts[i] + 60) && !System.getProperty("new_familiars.measureOnly", "").isEmpty()) {
                        NewFamiliarsMod.LOGGER.info("[measure-dbg] {} casting={} spell={} alive={} pos={} rot={}/{} projectiles={}", chunk.get(i).getSpellResource(),
                                pet.isCasting(), pet.getMagicData().getCastingSpellId(), pet.isAlive(), pet.blockPosition(), pet.getYRot(), pet.getXRot(),
                                helper.getLevel().getEntities((Entity) null, pet.getBoundingBox().inflate(15), e -> e instanceof net.minecraft.world.entity.projectile.Projectile || e.getType().toString().contains("spell")).stream().map(e -> e.getType().toShortString() + "@" + e.position().subtract(pet.position()).toString().replace("(", "").replace(")", "") + " v" + e.getDeltaMovement()).limit(3).toList());
                        NewFamiliarsMod.LOGGER.info("[measure-dbg] dummy0 at {} hp {}", dummies.get(0).position().subtract(pet.position()), dummies.get(0).getHealth());
                    }
                    if (pet != null && i >= 0 && i < chunk.size() && !dummies.isEmpty()) {
                        LivingEntity center = dummies.get(0);
                        pet.setTarget(center);
                        pet.getLookControl().setLookAt(center, 180, 180);
                        pet.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, center.getEyePosition());
                        if (t == starts[i] + 5) {
                            AbstractSpell s = chunk.get(i);
                            try {
                                com.newfamiliars.util.NFAim.TEST_OVERRIDE.put(pet.getUUID(), lowAim.get(i));
                                pet.initiateCastSpell(s, level(s));
                            } catch (Throwable th) {
                                NewFamiliarsMod.LOGGER.warn("[measure] {} threw {}", s.getSpellResource(), th.toString());
                            }
                        }
                    }
                });
            }));
        }
        return tests;
    }

    /** Spell level familiars use: max level x 0.2 (middle of Alshanex's 0.1-0.3 quality), at least 1. */
    static int level(AbstractSpell s) {
        return Math.max(1, (int) (s.getDefaultConfig().maxLevel * 0.2F));
    }

    private static void record(AbstractSpell s, LivingEntity caster, boolean flying, boolean low) {
        if (caster == null) {
            return;
        }
        double dmg = DAMAGE.getOrDefault(caster.getUUID(), new double[1])[0];
        int hits = HITS.getOrDefault(caster.getUUID(), new HashSet<>()).size();
        int lvl = level(s);
        String row = String.format(java.util.Locale.ROOT, "%s\t%s\t%s\t%s\t%d\t%d\t%.1f\t%d\t%d\t%.1f",
                s.getSpellResource(), (flying ? "flying" : "ground") + (low ? "-low" : "-eye"), s.getDefaultConfig().schoolResource, s.getCastType(), s.getDefaultConfig().maxLevel, lvl, dmg, hits,
                s.getCastTime(lvl), s.getDefaultConfig().cooldownInSeconds);
        ROWS.add(row);
        NewFamiliarsMod.LOGGER.info("[measure] {}", row);
    }

    private static void dumpSchools() {
        for (SchoolType school : SchoolRegistry.REGISTRY) {
            var acc = (net.alshanex.familiarslib.mixin.SchoolTypeAccessor) school;
            NewFamiliarsMod.LOGGER.info("[school] {} power={} resist={}", school.getId(),
                    acc.getPowerAttribute() == null ? null : acc.getPowerAttribute().getRegisteredName(),
                    acc.getResistanceAttribute() == null ? null : acc.getResistanceAttribute().getRegisteredName());
        }
    }

    /** Called when the server stops: writes the table. */
    public static void write() {
        if (ROWS.isEmpty()) {
            return;
        }
        List<String> out = new ArrayList<>();
        out.add("spell\tfrom\tschool\ttype\tmaxLvl\tlvl\tdamage\thits\tcastTicks\tcooldownSec");
        out.addAll(ROWS);
        try {
            Files.write(Path.of("spell_measure.tsv"), out);
        } catch (IOException e) {
            NewFamiliarsMod.LOGGER.error("[measure] could not write table", e);
        }
    }
}
