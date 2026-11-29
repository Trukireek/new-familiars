package com.newfamiliars.gametest.client;

import com.newfamiliars.NewFamiliarsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.List;

/**
 * Dev-only: with -Dnew_familiars.screenshot=true, creates a flat creative world, lines up every familiar
 * (plus one of Alshanex's as a reference), takes screenshots into run/screenshots, and quits.
 */
@EventBusSubscriber(modid = NewFamiliarsMod.MODID, value = Dist.CLIENT)
public class ScreenshotHarness {
    private static final boolean ENABLED = Boolean.getBoolean("new_familiars.screenshot");
    private static final List<String> MOBS = "old".equals(System.getProperty("new_familiars.screenshotSet")) ? List.of(
            "alshanex_familiars:scorcher_pet",
            "new_familiars:aeromancer_pet",
            "new_familiars:geomancer_pet",
            "new_familiars:riftwalker_pet",
            "new_familiars:inquisitor_pet",
            "new_familiars:stormcaller_pet",
            "new_familiars:volcanist_pet",
            "new_familiars:blightweaver_pet",
            "new_familiars:cryomancer_pet",
            "new_familiars:soulbinder_pet",
            "new_familiars:runekeeper_pet",
            "new_familiars:seraph_pet",
            "new_familiars:rimeblood_pet") : List.of(
            "alshanex_familiars:scorcher_pet",
            "new_familiars:tidecaller_pet",
            "new_familiars:anchorbound_pet",
            "new_familiars:wellspring_pet",
            "new_familiars:bilgewight_pet",
            "new_familiars:reefgunner_pet",
            "new_familiars:tempest_eel_pet",
            "new_familiars:starseer_pet",
            "new_familiars:frostcomet_pet",
            "new_familiars:prism_pet",
            "new_familiars:glowcap_pet",
            "new_familiars:cinderstep_pet",
            "new_familiars:hollow_jester_pet",
            "new_familiars:penitent_pet",
            "new_familiars:ravener_pet",
            "new_familiars:signal_wraith_pet",
            "new_familiars:jade_duelist_pet");
    private static int stage = 0;
    private static int ticks = 0;

    private static void run(MinecraftServer server, String cmd) {
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), cmd));
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (!ENABLED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ticks++;
        if (stage == 0 && mc.level == null && mc.getOverlay() == null && mc.screen != null && ticks > 40) {
            stage = 1;
            LevelSettings settings = new LevelSettings("nf_screens", GameType.CREATIVE, false, Difficulty.EASY, true,
                    new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("nf_screens", settings, new WorldOptions(12345L, false, false),
                    access -> access.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    mc.screen);
            NewFamiliarsMod.LOGGER.info("[screens] creating world");
            return;
        }
        if (stage == 1 && mc.player != null && mc.level != null && mc.getSingleplayerServer() != null && mc.screen == null) {
            stage = 2;
            ticks = 0;
            MinecraftServer server = mc.getSingleplayerServer();
            run(server, "time set noon");
            run(server, "weather clear");
            run(server, "gamerule doDaylightCycle false");
            run(server, "gamerule doMobSpawning false");
            run(server, "kill @e[type=!player]");
            for (int i = 0; i < MOBS.size(); i++) {
                int col = i % 7, row = i / 7;
                double x = (col - 3) * 2.2, z = 6 + row * 3.0;
                run(server, String.format(java.util.Locale.ROOT, "summon %s %.1f -60 %.1f {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}", MOBS.get(i), x, z));
            }
            run(server, "tp @p 0 -58.5 -3 0 15");
            NewFamiliarsMod.LOGGER.info("[screens] world ready, mobs summoned");
            return;
        }
        if (stage == 2 && ticks == 200) {
            mc.options.hideGui = true;
        }
        if (stage == 2 && ticks == 220) {
            Screenshot.grab(mc.gameDirectory, "nf_row_front.png", mc.getMainRenderTarget(), c -> NewFamiliarsMod.LOGGER.info("[screens] {}", c.getString()));
            run(mc.getSingleplayerServer(), "tp @p 0 -59 4.5 0 25");
        }
        if (stage == 2 && ticks == 300) {
            Screenshot.grab(mc.gameDirectory, "nf_row_close.png", mc.getMainRenderTarget(), c -> NewFamiliarsMod.LOGGER.info("[screens] {}", c.getString()));
            // helmets go on only with -Dnew_familiars.screenshotHats=true
            MinecraftServer server = mc.getSingleplayerServer();
            if (Boolean.getBoolean("new_familiars.screenshotHats")) server.execute(() -> {
                var player = server.getPlayerList().getPlayers().get(0);
                int i = 0;
                for (var e : player.serverLevel().getEntitiesOfClass(net.alshanex.familiarslib.entity.AbstractSpellCastingPet.class, player.getBoundingBox().inflate(30))) {
                    var hat = (i++ % 2 == 0) ? net.minecraft.world.item.Items.IRON_HELMET : net.minecraft.world.item.Items.GOLDEN_HELMET;
                    if (e.canWearCosmeticHat()) {
                        e.setCosmetic(net.alshanex.familiarslib.util.familiars.FamiliarCosmeticSlot.HAT, new net.minecraft.world.item.ItemStack(hat));
                    }
                }
            });
        }
        // close-up of each familiar wearing its helmet
        if (stage == 2 && ticks >= 330 && ticks < 330 + MOBS.size() * 15) {
            int i = (ticks - 330) / 15, step = (ticks - 330) % 15;
            int col = i % 7, row = i / 7;
            double x = (col - 3) * 2.2, z = 6 + row * 3.0;
            if (step == 0) {
                run(mc.getSingleplayerServer(), String.format(java.util.Locale.ROOT, "tp @p %.2f -59.3 %.2f 20 12", x + 0.9, z - 2.4));
            }
            if (step == 12) {
                String file = "nf_hat_" + MOBS.get(i).substring(MOBS.get(i).indexOf(':') + 1) + ".png";
                Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), c -> NewFamiliarsMod.LOGGER.info("[screens] {}", c.getString()));
            }
        }
        // live-AI fight: melee familiars and the Penitent against tough zombies, screenshots mid-fight
        int fight = 330 + MOBS.size() * 15 + 20;
        if (stage == 2 && ticks == fight) {
            MinecraftServer server = mc.getSingleplayerServer();
            run(server, "kill @e[type=!player]");
            run(server, "tp @p 0 -58 -6 0 20");
            String[] fighters = {"new_familiars:anchorbound_pet", "new_familiars:cinderstep_pet", "new_familiars:jade_duelist_pet",
                    "new_familiars:ravener_pet", "new_familiars:penitent_pet", "new_familiars:riftwalker_pet"};
            for (int i = 0; i < fighters.length; i++) {
                double x = (i - 2.5) * 3.0;
                run(server, String.format(java.util.Locale.ROOT, "summon %s %.1f -60 4 {PersistenceRequired:1b,Tags:[\"nf_fighter\"]}", fighters[i], x));
                run(server, String.format(java.util.Locale.ROOT,
                        "summon zombie %.1f -60 9 {PersistenceRequired:1b,Tags:[\"nf_target\"],Attributes:[{id:\"minecraft:generic.max_health\",base:500},{id:\"minecraft:generic.movement_speed\",base:0.0}],Health:500f}", x));
            }
            server.execute(() -> {
                var level = server.getPlayerList().getPlayers().get(0).serverLevel();
                var box = server.getPlayerList().getPlayers().get(0).getBoundingBox().inflate(40);
                var targets = level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, box);
                for (var pet : level.getEntitiesOfClass(net.alshanex.familiarslib.entity.AbstractSpellCastingPet.class, box)) {
                    targets.stream().min(java.util.Comparator.comparingDouble(pet::distanceTo)).ifPresent(pet::setTarget);
                }
            });
        }
        for (int k = 1; k <= 4; k++) {
            if (stage == 2 && ticks == fight + 40 * k) {
                Screenshot.grab(mc.gameDirectory, "nf_fight_" + k + ".png", mc.getMainRenderTarget(), c -> NewFamiliarsMod.LOGGER.info("[screens] {}", c.getString()));
            }
        }
        if (stage == 2 && ticks == fight + 200) {
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
                var level = server.getPlayerList().getPlayers().get(0).serverLevel();
                for (var z : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, server.getPlayerList().getPlayers().get(0).getBoundingBox().inflate(40))) {
                    NewFamiliarsMod.LOGGER.info("[fight] target at x={} health {}/{}", String.format("%.1f", z.getX()), z.getHealth(), z.getMaxHealth());
                }
            });
        }
        if (stage == 2 && ticks == fight + 210) {
            // Heal check: a Seraph owned by the real player, player hurt and in survival.
            MinecraftServer server = mc.getSingleplayerServer();
            run(server, "kill @e[type=!player]");
            run(server, "tp @p 0 -60 0 0 0");
            run(server, "gamemode survival @p");
            run(server, "summon new_familiars:seraph_pet 2 -59 2 {Tags:[\"nf_heal\"],PersistenceRequired:1b}");
            server.execute(() -> {
                var player = server.getPlayerList().getPlayers().get(0);
                for (var e : player.serverLevel().getEntitiesOfClass(com.newfamiliars.entity.SeraphPetEntity.class, player.getBoundingBox().inflate(20))) {
                    e.setOwnerUUID(player.getUUID());
                }
                player.setHealth(6.0F);
                NewFamiliarsMod.LOGGER.info("[heal] start: player health {}", player.getHealth());
            });
            stage = 3;
            ticks = 0;
        }
        if (stage == 3 && ticks % 100 == 0 && ticks > 0) {
            MinecraftServer server = mc.getSingleplayerServer();
            int t = ticks;
            server.execute(() -> {
                var player = server.getPlayerList().getPlayers().get(0);
                var seraphs = player.serverLevel().getEntitiesOfClass(com.newfamiliars.entity.SeraphPetEntity.class, player.getBoundingBox().inflate(30));
                String casts = seraphs.isEmpty() ? "no seraph" : String.valueOf(com.newfamiliars.gametest.CastLog.CASTS.getOrDefault(seraphs.get(0).getUUID(), List.of()));
                String target = seraphs.isEmpty() ? "-" : String.valueOf(seraphs.get(0).getSupportTarget());
                NewFamiliarsMod.LOGGER.info("[heal] t={}s player health {}/{} casts={} supportTarget={}", t / 20, player.getHealth(), player.getMaxHealth(), casts, target);
            });
        }
        if (stage == 3 && ticks == 620) {
            NewFamiliarsMod.LOGGER.info("[screens] done");
            mc.stop();
        }
    }
}
