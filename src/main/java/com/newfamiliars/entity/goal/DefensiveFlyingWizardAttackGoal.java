package com.newfamiliars.entity.goal;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.FlyingWizardAttackGoal;
import net.minecraft.util.Mth;

/**
 * FamiliarsLib's flying caster AI, with incoming projectiles and close attackers counted as threats. FamiliarsLib's
 * flyers stop casting entirely while anything targeting them is inside their minimum safe range, so they could never
 * defend against melee; in that state they now cast one of their defense spells every 5-8 seconds instead of only
 * backing off.
 */
public class DefensiveFlyingWizardAttackGoal extends FlyingWizardAttackGoal {
    private final ThreatSense threats = new ThreatSense();
    private int closeDefenseCooldown = 0;
    private int holdForDefenseCast = 0;
    private float minSafeRange = 5.0F;

    public DefensiveFlyingWizardAttackGoal(AbstractSpellCastingPet mob, double speedModifier, int attackIntervalMin, int attackIntervalMax) {
        super(mob, speedModifier, attackIntervalMin, attackIntervalMax);
    }

    @Override
    public FlyingWizardAttackGoal setCombatRanges(float min, float optimal, float max) {
        this.minSafeRange = min;
        return super.setCombatRanges(min, optimal, max);
    }

    @Override
    public void tick() {
        this.projectileCount = this.threats.update(this.mob, false);
        if (this.closeDefenseCooldown > 0) {
            this.closeDefenseCooldown--;
        }
        super.tick();
    }

    @Override
    protected void handleAttackLogic(double distanceSquared) {
        if (this.holdForDefenseCast > 0) {
            // let the defense spell finish; FamiliarsLib would cancel it because the enemy is still close
            this.holdForDefenseCast--;
            return;
        }
        if (this.closeDefenseCooldown <= 0 && !this.defenseSpells.isEmpty() && !this.spellCastingMob.isCasting()
                && ThreatSense.attackersWithin(this.mob, this.minSafeRange) > 0) {
            AbstractSpell spell = this.defenseSpells.get(this.mob.getRandom().nextInt(this.defenseSpells.size()));
            int level = Math.max(1, (int) (spell.getMaxLevel() * Mth.lerp(this.mob.getRandom().nextFloat(), this.minSpellQuality, this.maxSpellQuality)));
            this.closeDefenseCooldown = 100 + this.mob.getRandom().nextInt(61);
            if (!spell.shouldAIStopCasting(level, this.mob, this.target)) {
                this.spellCastingMob.initiateCastSpell(spell, level);
                this.lastSpellCategory = this.defenseSpells;
                this.holdForDefenseCast = spell.getCastTime(level) + 2;
                return;
            }
        }
        super.handleAttackLogic(distanceSquared);
    }
}
