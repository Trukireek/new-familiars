package com.newfamiliars.entity;

import com.newfamiliars.registry.NFItems;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.NFColorData;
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
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Blightweaver: Nature + Eldritch, Damage Over Time, ground. */
public class BlightweaverPetEntity extends AbstractTerrestrianSpellCastingPet {
    /** Signature spell: cast once per summon, like Alshanex's familiars' signature spells. */
    public static final String SIGNATURE_SPELL = "somakespells:funeral_bloom";
    public static final String NAME = "blightweaver_pet";

    public BlightweaverPetEntity(EntityType<? extends AbstractTerrestrianSpellCastingPet> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.initializeAttackGoal(2);
    }

    @Override
    protected WizardAttackGoal createAttackGoal(float min, float max) {
        NFTags.SpellSet s = NFTags.BLIGHTWEAVER;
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
        return NFItems.BLIGHTWEAVER_TRINKET.get();
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0)
                .add(Attributes.MAX_HEALTH, 35.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (this.getSummoner() != null) {
            PetHelper.spawnSchoolBlastwave(this, SchoolRegistry.NATURE);
        }
    }

    @Override
    public void tick() {
        super.tick();
        // Fungal Sight: Summoner's True Vision.
        if (!this.level().isClientSide && this.tickCount % 5 == 0 && PetHelper.ownerInRange(this)) {
            LivingEntity owner = this.getSummoner();
            PetHelper.refreshEffect(owner, MobEffects.NIGHT_VISION, 500);
            if (owner.hasEffect(MobEffects.BLINDNESS)) {
                this.triggerAnim("interact_controller", "interact");
                owner.removeEffect(MobEffects.BLINDNESS);
            }
            if (owner.hasEffect(MobEffects.DARKNESS)) {
                this.triggerAnim("interact_controller", "interact");
                owner.removeEffect(MobEffects.DARKNESS);
            }
        }
    }

    @Override
    protected void triggerAdvancement(ServerPlayer player) {
        NFTriggers.BLIGHTWEAVER.get().trigger(player);
    }

    @Override
    public @Nullable Holder<Attribute> getPreferredPowerAttribute() {
        return AttributeRegistry.NATURE_SPELL_POWER;
    }

    @Override
    protected void initializeLayerColors(LevelReader level, @Nullable MobSpawnType reason) {
        NFColorData.BLIGHTWEAVER.applyTo(this, level);
    }

    @Override
    public int getEyeDyeLayerSlot() {
        return 2;
    }

    @Override
    public List<AbstractSpell> getCompendiumSpells() {
        return PetHelper.compendiumSpells(NFTags.BLIGHTWEAVER, List.of(PetHelper.spell(SIGNATURE_SPELL)));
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
        return PetHelper.abilities(NAME, "toxic_roots", "fungal_sight");
    }

    @Override
    public EggColor getEggColor() {
        return EggColor.of(0x4F7A3A);
    }
}
