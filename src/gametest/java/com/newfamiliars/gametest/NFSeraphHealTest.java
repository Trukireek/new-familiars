package com.newfamiliars.gametest;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.entity.SeraphPetEntity;
import com.newfamiliars.registry.NFEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;

import java.util.ArrayList;
import java.util.List;

/** A Seraph whose owner is hurt must cast one of its healing spells on them, even with no heal target set at taming. */
@GameTestHolder(NewFamiliarsMod.MODID)
@EventBusSubscriber(modid = NewFamiliarsMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class NFSeraphHealTest {
    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        event.register(NFSeraphHealTest.class);
    }

    @GameTestGenerator
    public static List<TestFunction> tests() {
        List<TestFunction> tests = new ArrayList<>();
        if (NFEntities.SERAPH_PET == null) {
            return tests;
        }
        tests.add(new TestFunction("new_familiars_heal", "new_familiars.seraph_heals_owner", NewFamiliarsMod.MODID + ":arena", 1300, 0L, true, helper -> {
            // Owner lookup (Iron's OwnerHelper) accepts any living entity; a villager avoids mock-player networking.
            var owner = helper.spawn(net.minecraft.world.entity.EntityType.VILLAGER, new BlockPos(9, 2, 6));
            owner.setNoAi(true);
            SeraphPetEntity seraph = helper.spawn(NFEntities.SERAPH_PET.get(), new BlockPos(9, 2, 9));
            seraph.setOwnerUUID(owner.getUUID());
            owner.setHealth(owner.getMaxHealth() * 0.4F);
            helper.succeedWhen(() -> {
                List<String> casts = CastLog.CASTS.getOrDefault(seraph.getUUID(), List.of());
                boolean healed = casts.contains("irons_spellbooks:healing_circle") || casts.contains("irons_spellbooks:blessing_of_life");
                NewFamiliarsMod.LOGGER.debug("[heal] casts={} summoner={}", casts, seraph.getSummoner());
                helper.assertTrue(healed, "Seraph never cast a healing spell on its owner (casts=" + casts + ", summoner=" + seraph.getSummoner() + ")");
                NewFamiliarsMod.LOGGER.info("[heal] Seraph healed its owner: casts={} ownerHealth={}/{}", casts, owner.getHealth(), owner.getMaxHealth());
            });
        }));
        return tests;
    }
}
