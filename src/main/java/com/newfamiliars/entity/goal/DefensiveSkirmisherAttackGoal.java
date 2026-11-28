package com.newfamiliars.entity.goal;

import io.redspace.ironsspellbooks.api.entity.IMagicEntity;
import io.redspace.ironsspellbooks.entity.mobs.IAnimatedAttacker;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.FlyingSkirmisherAttackGoal;
import net.minecraft.world.entity.PathfinderMob;

/** FamiliarsLib's flying melee AI (Dragoon), with incoming projectiles counted as threats (it fights up close by design). */
public class DefensiveSkirmisherAttackGoal<T extends PathfinderMob & IAnimatedAttacker & IMagicEntity> extends FlyingSkirmisherAttackGoal<T> {
    private final ThreatSense threats = new ThreatSense();

    public DefensiveSkirmisherAttackGoal(T mob, float speedModifier, int attackIntervalMin, int attackIntervalMax) {
        super(mob, speedModifier, attackIntervalMin, attackIntervalMax);
    }

    @Override
    public void tick() {
        this.projectileCount = this.threats.update(this.mob, false);
        super.tick();
    }
}
