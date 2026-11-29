package com.newfamiliars.entity;

import com.newfamiliars.registry.NFItems;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.NFBalance;
import com.newfamiliars.util.NFTags;
import com.newfamiliars.util.PetHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.alshanex.familiarslib.compendium.CompendiumAbility;
import net.alshanex.familiarslib.entity.AbstractFlyingSpellCastingPet;
import net.alshanex.familiarslib.util.familiars.EggColor;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.FlyingWizardAttackGoal;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Cryomancer: Ice + Wind, Crowd Control, flying. Requires Wind Spellbooks. */
public class CryomancerPetEntity extends AbstractFlyingSpellCastingPet {
    /** Signature spell: cast once per summon, like Alshanex's familiars' signature spells. */
    public static final String SIGNATURE_SPELL = "hazennstuff:hailstorm";
    public static final String NAME = "cryomancer_pet";

    public CryomancerPetEntity(EntityType<? extends AbstractFlyingSpellCastingPet> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.initializeAttackGoal(2);
    }

    @Override
    protected WizardAttackGoal createAttackGoal(float min, float max) {
        NFTags.SpellSet s = NFTags.CRYOMANCER;
        NFBalance.Entry b = PetHelper.balance(s);
        return new com.newfamiliars.entity.goal.DefensiveFlyingWizardAttackGoal(this, 1.0, b.interval()[0], b.interval()[1])
                .setPreferredHeight(4.0F)
                .setCombatRanges(5.0F, 7.0F, 10.0F)
                .setThreatAwarenessRadius(10.0F)
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
                .setIsFlying()
                .setSingleUseSpell(PetHelper.spell(SIGNATURE_SPELL), b.signatureDelay()[0], b.signatureDelay()[1], b.signatureLevel()[0], b.signatureLevel()[1])
                .setAllowFleeing(true)
                .setSpellQuality(min, max);
    }

    /** Helmet cosmetic slot, like Alshanex's familiars (rendered on the armorBipedHead bone). */
    @Override
    public boolean canWearCosmeticHat() {
        return true;
    }

    @Override
    protected Item getValidTrinket() {
        return NFItems.CRYOMANCER_TRINKET.get();
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0)
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.FLYING_SPEED, 0.1F)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (this.getSummoner() != null) {
            PetHelper.spawnSchoolBlastwave(this, SchoolRegistry.ICE);
        }
    }

    // Ice Heart: Frostling's Ice Heart (freeze immunity for him and his owner, including powder snow).
    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount % 8 == 0) {
            if (PetHelper.ownerInRange(this)) {
                LivingEntity owner = this.getSummoner();
                if (owner.hasEffect(MobEffectRegistry.CHILLED)) {
                    owner.removeEffect(MobEffectRegistry.CHILLED);
                }
                owner.setTicksFrozen(0);
                owner.setIsInPowderSnow(false);
            }
            this.removeEffect(MobEffectRegistry.CHILLED);
            this.setTicksFrozen(0);
        }
    }

    @Override
    protected void triggerAdvancement(ServerPlayer player) {
        NFTriggers.CRYOMANCER.get().trigger(player);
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
        return PetHelper.compendiumSpells(NFTags.CRYOMANCER, List.of(PetHelper.spell(SIGNATURE_SPELL)));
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
        return PetHelper.abilities(NAME, "ice_heart", "whiteout");
    }

    @Override
    public EggColor getEggColor() {
        return EggColor.of(0xE8F4FF);
    }
}
