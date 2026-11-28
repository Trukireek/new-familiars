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
    private static final List<String> MOBS = List.of(
            "alshanex_familiars:scorcher_pet",
            "new_familiars:aeromancer_pet", "new_familiars:geomancer_pet", "new_familiars:riftwalker_pet",
            "new_familiars:inquisitor_pet", "new_familiars:stormcaller_pet", "new_familiars:volcanist_pet",
            "new_familiars:blightweaver_pet", "new_familiars:cryomancer_pet", "new_familiars:soulbinder_pet",
            "new_familiars:runekeeper_pet", "new_familiars:seraph_pet", "new_familiars:rimeblood_pet");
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
            // helmet check: put a helmet on every familiar (iron armor helmet + a carved pumpkin item hat alternate)
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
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
        if (stage == 2 && ticks == 330 + MOBS.size() * 15 + 20) {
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
