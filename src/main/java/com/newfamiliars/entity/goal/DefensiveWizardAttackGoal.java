package com.newfamiliars.entity.goal;

import io.redspace.ironsspellbooks.api.entity.IMagicEntity;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import net.minecraft.world.entity.PathfinderMob;

/** Iron's ground caster AI, with incoming projectiles counted so defense spells fire when the familiar is shot at. */
public class DefensiveWizardAttackGoal extends WizardAttackGoal {
    private final ThreatSense threats = new ThreatSense();

    public <T extends PathfinderMob & IMagicEntity> DefensiveWizardAttackGoal(T mob, double speedModifier, int attackIntervalMin, int attackIntervalMax) {
        super(mob, speedModifier, attackIntervalMin, attackIntervalMax);
    }

    @Override
    public void tick() {
        this.projectileCount = this.threats.update(this.mob, false);
        super.tick();
    }
}
