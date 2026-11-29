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
import net.alshanex.familiarslib.entity.AbstractTerrestrianSpellCastingPet;
import net.alshanex.familiarslib.util.familiars.EggColor;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.ApplyRandomEffectGoal;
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

/** Geomancer: Geo, Defense / Crowd Control, ground. Requires Geomancy Plus. */
public class GeomancerPetEntity extends AbstractTerrestrianSpellCastingPet {
    /** Signature spell: cast once per summon, like Alshanex's familiars' signature spells. */
    public static final String SIGNATURE_SPELL = "gtbcs_geomancy_plus:pillar_of_the_resounding_earth";
    public static final String NAME = "geomancer_pet";

    public GeomancerPetEntity(EntityType<? extends AbstractTerrestrianSpellCastingPet> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.initializeAttackGoal(2);
        // Earth's Embrace: Lightning Mage's Charge Owner, with Aegis instead of Charged.
        this.goalSelector.addGoal(2, new ApplyRandomEffectGoal(this, this::getSummoner,
                List.of(new MobEffectInstance(PetHelper.AEGIS, 200, 1, false, false)), 600));
    }

    @Override
    protected WizardAttackGoal createAttackGoal(float min, float max) {
        NFTags.SpellSet s = NFTags.GEOMANCER;
        NFBalance.Entry b = PetHelper.balance(s);
        return new com.newfamiliars.entity.goal.DefensiveWizardAttackGoal(this, 1.25, b.interval()[0], b.interval()[1])
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
                .setAllowFleeing(true)
                .setSingleUseSpell(PetHelper.spell(SIGNATURE_SPELL), b.signatureDelay()[0], b.signatureDelay()[1], b.signatureLevel()[0], b.signatureLevel()[1])
                .setSpellQuality(min, max);
    }

    /** Weapon cosmetic slot, like Alshanex's Archmage/Mage/Summoner (rendered on the left_weapon bone). */
    @Override
    public boolean canHoldCosmeticWeapon() {
        return true;
    }

    /** Helmet cosmetic slot, like Alshanex's familiars (rendered on the armorBipedHead bone). */
    @Override
    public boolean canWearCosmeticHat() {
        return true;
    }

    @Override
    protected Item getValidTrinket() {
        return NFItems.GEOMANCER_TRINKET.get();
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0)
                .add(Attributes.MAX_HEALTH, 45.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (this.getSummoner() != null) {
            PetHelper.spawnSchoolBlastwave(this, PetHelper.GEO_SCHOOL);
        }
    }

    @Override
    public void tick() {
        super.tick();
        // Rockproof: Scorcher's Heatproof, with suffocation / falling block / stalactite damage instead of fire.
        if (!this.level().isClientSide && this.tickCount % 5 == 0) {
            if (PetHelper.ownerInRange(this)) {
                PetHelper.refreshEffect(this.getSummoner(), NFEffects.ROCKPROOF, 500);
            }
            this.addEffect(new MobEffectInstance(NFEffects.ROCKPROOF, 20, 0, false, false, true));
        }
    }

    @Override
    protected void triggerAdvancement(ServerPlayer player) {
        NFTriggers.GEOMANCER.get().trigger(player);
    }

    @Override
    public @Nullable Holder<Attribute> getPreferredPowerAttribute() {
        return PetHelper.GEO_SPELL_POWER;
    }

    @Override
    protected void initializeLayerColors(LevelReader level, @Nullable MobSpawnType reason) {
        NFColorData.GEOMANCER.applyTo(this, level);
    }

    @Override
    protected boolean hasSitAnimation() {
        return true;
    }

    @Override
    public int getEyeDyeLayerSlot() {
        return 2;
    }

    @Override
    public List<AbstractSpell> getCompendiumSpells() {
        return PetHelper.compendiumSpells(NFTags.GEOMANCER, List.of(PetHelper.spell(SIGNATURE_SPELL)));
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
        return PetHelper.abilities(NAME, "earths_embrace", "rockproof");
    }

    @Override
    public EggColor getEggColor() {
        return EggColor.of(0xC9A66B);
    }
}
