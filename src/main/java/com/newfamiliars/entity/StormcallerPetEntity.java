package com.newfamiliars.entity;

import com.newfamiliars.registry.NFEffects;
import com.newfamiliars.registry.NFItems;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.NFColorData;
import com.newfamiliars.util.NFBalance;
import com.newfamiliars.util.NFTags;
import com.newfamiliars.util.PetHelper;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import net.alshanex.familiarslib.compendium.CompendiumAbility;
import net.alshanex.familiarslib.entity.AbstractFlyingSpellCastingPet;
import net.alshanex.familiarslib.util.familiars.EggColor;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.FlyingWizardAttackGoal;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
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

/** Stormcaller: Wind + Lightning, Area Damage, flying. Requires Wind Spellbooks. */
public class StormcallerPetEntity extends AbstractFlyingSpellCastingPet {
    /** Signature spell: cast once per summon, like Alshanex's familiars' signature spells. */
    public static final String SIGNATURE_SPELL = "somakespells:thunder_cloud";
    public static final String NAME = "stormcaller_pet";

    public StormcallerPetEntity(EntityType<? extends AbstractFlyingSpellCastingPet> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.initializeAttackGoal(2);
    }

    @Override
    protected WizardAttackGoal createAttackGoal(float min, float max) {
        NFTags.SpellSet s = NFTags.STORMCALLER;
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
        return NFItems.STORMCALLER_TRINKET.get();
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0)
                .add(Attributes.MAX_HEALTH, 25.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.FLYING_SPEED, 0.12F)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (this.getSummoner() != null) {
            PetHelper.spawnSchoolBlastwave(this, PetHelper.WIND_SCHOOL);
        }
    }

    @Override
    public void tick() {
        super.tick();
        // Eye of the Storm: Scorcher's Heatproof, with lightning instead of fire.
        if (!this.level().isClientSide && this.tickCount % 5 == 0) {
            if (PetHelper.ownerInRange(this)) {
                PetHelper.refreshEffect(this.getSummoner(), NFEffects.EYE_OF_THE_STORM, 500);
            }
            this.addEffect(new MobEffectInstance(NFEffects.EYE_OF_THE_STORM, 20, 0, false, false, true));
        }
    }

    @Override
    protected void triggerAdvancement(ServerPlayer player) {
        NFTriggers.STORMCALLER.get().trigger(player);
    }

    @Override
    public @Nullable Holder<Attribute> getPreferredPowerAttribute() {
        return PetHelper.WIND_SPELL_POWER;
    }

    @Override
    protected void initializeLayerColors(LevelReader level, @Nullable MobSpawnType reason) {
        NFColorData.STORMCALLER.applyTo(this, level);
    }

    @Override
    public int getEyeDyeLayerSlot() {
        return 2;
    }

    @Override
    public List<AbstractSpell> getCompendiumSpells() {
        return PetHelper.compendiumSpells(NFTags.STORMCALLER, List.of(PetHelper.spell(SIGNATURE_SPELL)));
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
        return PetHelper.abilities(NAME, "eye_of_the_storm", "gale_guard");
    }

    @Override
    public EggColor getEggColor() {
        return EggColor.of(0x1F2E5A);
    }
}
