package com.newfamiliars.entity;

import com.newfamiliars.registry.NFEffects;
import com.newfamiliars.registry.NFItems;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.NFBalance;
import com.newfamiliars.util.NFTags;
import com.newfamiliars.util.PetHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import net.alshanex.familiarslib.compendium.CompendiumAbility;
import net.alshanex.familiarslib.entity.AbstractTerrestrianSpellCastingPet;
import net.alshanex.familiarslib.util.familiars.EggColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Rimeblood: Ice + Blood, Lifesteal / Control, ground. Obtained by casting Ray of Siphoning near an untamed Frostling. */
public class RimebloodPetEntity extends AbstractTerrestrianSpellCastingPet {
    /** Signature spell: cast once per summon, like Alshanex's familiars' signature spells. */
    public static final String SIGNATURE_SPELL = "somakespells:halberd_strike";
    public static final String NAME = "rimeblood_pet";

    public RimebloodPetEntity(EntityType<? extends AbstractTerrestrianSpellCastingPet> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.initializeAttackGoal(2);
    }

    @Override
    protected WizardAttackGoal createAttackGoal(float min, float max) {
        NFTags.SpellSet s = NFTags.RIMEBLOOD;
        NFBalance.Entry b = PetHelper.balance(s);
        return new com.newfamiliars.entity.goal.DefensiveWizardAttackGoal(this, 1.25, b.interval()[0], b.interval()[1])
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
                .setAllowFleeing(true)
                .setSingleUseSpell(PetHelper.spell(SIGNATURE_SPELL), b.signatureDelay()[0], b.signatureDelay()[1], b.signatureLevel()[0], b.signatureLevel()[1])
                .setSpellQuality(min, max);
    }

    /** Helmet cosmetic slot, like Alshanex's familiars (rendered on the armorBipedHead bone). */
    @Override
    public boolean canWearCosmeticHat() {
        return true;
    }

    @Override
    protected Item getValidTrinket() {
        return NFItems.RIMEBLOOD_TRINKET.get();
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0)
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (this.getSummoner() != null) {
            PetHelper.spawnSchoolBlastwave(this, SchoolRegistry.ICE);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount % 8 == 0) {
            if (PetHelper.ownerInRange(this)) {
                // Cold Blood: Plague Doctor's Poison Blood (which keeps Spider Aspect up), with Cold Blood instead.
                PetHelper.refreshEffect(this.getSummoner(), NFEffects.COLD_BLOOD, 500);
                // Frozen Feet: Frostling's Frozen Feet.
                this.applyFrostWalkerEffect(this.getSummoner());
            }
            this.addEffect(new MobEffectInstance(NFEffects.COLD_BLOOD, 15, 0, false, false, true));
            this.applyFrostWalkerEffect(this);
        }
    }

    private void applyFrostWalkerEffect(LivingEntity entity) {
        if (entity.onGround()) {
            BlockState blockState = Blocks.FROSTED_ICE.defaultBlockState();
            float radius = 2.0F;
            BlockPos blockPos = entity.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(blockPos.offset(-2, -1, -2), blockPos.offset(2, -1, 2))) {
                if (pos.closerToCenterThan(entity.position(), radius)) {
                    BlockState currentState = this.level().getBlockState(pos);
                    if (currentState.getBlock() == Blocks.WATER
                            && currentState.getValue(LiquidBlock.LEVEL) == 0
                            && this.level().isEmptyBlock(pos.above())
                            && currentState.canSurvive(this.level(), pos)
                            && this.level().isUnobstructed(blockState, pos, CollisionContext.empty())) {
                        this.level().setBlockAndUpdate(pos, blockState);
                        this.level().scheduleTick(pos, Blocks.FROSTED_ICE, Mth.nextInt(this.random, 60, 120));
                    }
                }
            }
        }
    }

    @Override
    protected void triggerAdvancement(ServerPlayer player) {
        NFTriggers.RIMEBLOOD.get().trigger(player);
    }

    @Override
    public @Nullable Holder<Attribute> getPreferredPowerAttribute() {
        return AttributeRegistry.ICE_SPELL_POWER;
    }

    @Override
    public int getEyeDyeLayerSlot() {
        return 0;
    }

    @Override
    public List<AbstractSpell> getCompendiumSpells() {
        return PetHelper.compendiumSpells(NFTags.RIMEBLOOD, List.of(PetHelper.spell(SIGNATURE_SPELL)));
    }

    @Override
    public List<Component> getCompendiumDescription() {
        return PetHelper.description(NAME);
    }

    @Override
    public List<Component> getCompendiumObtaining() {
        return PetHelper.obtaining(NAME);
    }

    @Override
    public List<CompendiumAbility> getCompendiumAbilities() {
        return PetHelper.abilities(NAME, "cold_blood", "frozen_feet");
    }

    @Override
    public EggColor getEggColor() {
        return EggColor.of(0x9E1B2F);
    }
}
