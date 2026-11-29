package com.newfamiliars.event;

import com.newfamiliars.NewFamiliarsMod;
import com.newfamiliars.effect.ImmunityEffect;
import com.newfamiliars.entity.BlightweaverPetEntity;
import com.newfamiliars.entity.CryomancerPetEntity;
import com.newfamiliars.entity.InquisitorPetEntity;
import com.newfamiliars.entity.RimebloodPetEntity;
import com.newfamiliars.entity.SoulbinderPetEntity;
import com.newfamiliars.entity.StormcallerPetEntity;
import com.newfamiliars.registry.NFEffects;
import com.newfamiliars.registry.NFEntities;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.PetHelper;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import net.alshanex.alshanex_familiars.entity.FrostlingPetEntity;
import net.alshanex.alshanex_familiars.entity.NecromancerPetEntity;
import net.alshanex.familiarslib.data.FamiliarRoster;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.util.HelperMethods;
import net.alshanex.familiarslib.util.familiars.FamiliarAttributesHelper;
import net.alshanex.familiarslib.util.familiars.FamiliarManager;
import net.alshanex.familiarslib.util.familiars.FamiliarSync;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = NewFamiliarsMod.MODID)
public class NFServerEvents {
    private static final String RAY_OF_SIPHONING = "irons_spellbooks:ray_of_siphoning";

    /** Immunity abilities (Feather's Blessing, Rockproof, Eye of the Storm). */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        for (Map.Entry<Holder<MobEffect>, MobEffectInstance> active : entity.getActiveEffectsMap().entrySet()) {
            if (active.getKey().value() instanceof ImmunityEffect immunity && event.getSource().is(immunity.immuneTo())) {
                event.setCanceled(true);
                return;
            }
        }
    }

    /** On-hit abilities. All adapted from Scorcher's Molten Heart (attacker set on fire). */
    @SubscribeEvent
    public static void onDamageTaken(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        LivingEntity victim = event.getEntity();

        if (victim instanceof com.newfamiliars.entity.NFOnHit onHit && attacker != victim) {
            onHit.onHurtBy(attacker);
        }

        // Inquisitor - Retribution: exactly Molten Heart.
        if (victim instanceof InquisitorPetEntity) {
            attacker.setRemainingFireTicks(100);
        }

        // Stormcaller - Gale Guard: knockback instead of fire.
        if (victim instanceof StormcallerPetEntity pet) {
            attacker.knockback(1.5, pet.getX() - attacker.getX(), pet.getZ() - attacker.getZ());
            attacker.hurtMarked = true;
            if (pet.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.GUST, attacker.getX(), attacker.getY() + attacker.getBbHeight() / 2.0, attacker.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            }
        }

        // Blightweaver - Toxic Roots: poison instead of fire.
        if (victim instanceof BlightweaverPetEntity) {
            attacker.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
        }

        // Cryomancer - Whiteout: slowness instead of fire.
        if (victim instanceof CryomancerPetEntity) {
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
        }

        // Rimeblood - Cold Blood (on-hit half): Plague Doctor's Poison Blood spill, with slowness and frost.
        if (victim instanceof RimebloodPetEntity pet) {
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            pet.triggerAnim("block_controller", "block");
            if (pet.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.SNOWFLAKE, pet.getX(), pet.getY() + pet.getBbHeight() / 2.0, pet.getZ(), 20, 0.4, 0.4, 0.4, 0.05);
            }
        }
    }

    /** Rimeblood transformation: Cleric/Bard approach - cast a spell (Ray of Siphoning) near an untamed familiar (Frostling). */
    @SubscribeEvent
    public static void onSpellCast(SpellOnCastEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !RAY_OF_SIPHONING.equals(event.getSpellId())) {
            return;
        }
        int radiusSqr = 16;
        player.level().getEntitiesOfClass(FrostlingPetEntity.class,
                        new AABB(player.position().subtract(4.0, 4.0, 4.0), player.position().add(4.0, 4.0, 4.0)),
                        pet -> pet.getSummoner() == null && HelperMethods.horizontalDistanceSqr(pet, player.position()) < radiusSqr)
                .forEach(frostling -> {
                    RimebloodPetEntity rimeblood = NFEntities.RIMEBLOOD_PET.get().create(player.level());
                    if (rimeblood == null) {
                        return;
                    }
                    rimeblood.setPos(frostling.getX(), frostling.getY(), frostling.getZ());
                    rimeblood.setYRot(frostling.getYRot());
                    player.level().addFreshEntity(rimeblood);
                    PetHelper.spawnBlastwave(frostling, SchoolRegistry.BLOOD.get());
                    frostling.remove(Entity.RemovalReason.DISCARDED);
                });
    }

    /** Soulbinder transformation: Plague Doctor approach (PoisonVial) - use an Echo Shard on a tamed Necromancer. */
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.ECHO_SHARD) || !(event.getTarget() instanceof NecromancerPetEntity pet)) {
            return;
        }
        if (pet.getSummoner() == null || !pet.getSummoner().is(event.getEntity())) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            SoulbinderPetEntity soulbinder = NFEntities.SOULBINDER_PET.get().create(pet.level());
            if (soulbinder != null && transformTamed(serverPlayer, pet, soulbinder)) {
                PetHelper.spawnBlastwave(pet, SchoolRegistry.ELDRITCH.get());
                stack.consume(1, serverPlayer);
                NFTriggers.SOULBINDER.get().trigger(serverPlayer);
                FamiliarSync.snapshot(serverPlayer, soulbinder.getUUID());
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
    }

    /** Replaces a tamed familiar with a new one, keeping upgrades and roster state. Copied from Alshanex's PoisonVial. */
    private static boolean transformTamed(ServerPlayer serverPlayer, AbstractSpellCastingPet pet, AbstractSpellCastingPet replacement) {
        FamiliarRoster roster = FamiliarRoster.of(serverPlayer);
        UUID oldId = pet.getUUID();
        if (!roster.hasFamiliar(oldId)) {
            return false;
        }
        boolean wasSelected = oldId.equals(roster.getSelectedFamiliarId());
        replacement.setArmorStacks(pet.getArmorStacks());
        replacement.setHealthStacks(pet.getHealthStacks());
        replacement.setEnragedStacks(pet.getEnragedStacks());
        replacement.setIsBlocking(pet.getIsBlocking());
        replacement.setOwnerUUID(pet.getOwnerUUID());
        replacement.setPos(pet.getX(), pet.getY(), pet.getZ());
        replacement.setYRot(pet.getYRot());
        replacement.setPersistenceRequired();
        roster.removeTamedFamiliar(oldId);
        FamiliarManager.cleanFamiliarFromMultiSelectionCurio(serverPlayer, oldId);
        FamiliarAttributesHelper.handleFamiliarDismissed(serverPlayer, pet);
        pet.discard();
        pet.level().addFreshEntity(replacement);
        UUID newId = replacement.getUUID();
        roster.addTamedFamiliar(newId, FamiliarManager.createFamiliarNBT(replacement));
        roster.addSummonedFamiliar(newId);
        if (wasSelected || roster.getSelectedFamiliarId() == null) {
            roster.setSelectedFamiliarId(newId);
        }
        FamiliarAttributesHelper.handleFamiliarSummoned(serverPlayer, replacement);
        return true;
    }
}
