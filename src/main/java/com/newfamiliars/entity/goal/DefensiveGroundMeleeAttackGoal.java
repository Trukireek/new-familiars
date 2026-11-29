package com.newfamiliars.entity.goal;

import io.redspace.ironsspellbooks.api.entity.IMagicEntity;
import io.redspace.ironsspellbooks.entity.mobs.IAnimatedAttacker;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.MeleeSpellCastWarlockAttackGoal;
import net.minecraft.world.entity.PathfinderMob;

/** FamiliarsLib's ground melee + spell AI, with incoming projectiles counted as threats like our other goals. */
public class DefensiveGroundMeleeAttackGoal<T extends PathfinderMob & IAnimatedAttacker & IMagicEntity> extends MeleeSpellCastWarlockAttackGoal<T> {
    private final ThreatSense threats = new ThreatSense();

    public DefensiveGroundMeleeAttackGoal(T mob, float speedModifier, int attackIntervalMin, int attackIntervalMax) {
        super(mob, speedModifier, attackIntervalMin, attackIntervalMax);
    }

    @Override
    public void tick() {
        this.projectileCount = this.threats.update(this.mob, false);
        super.tick();
    }
}
