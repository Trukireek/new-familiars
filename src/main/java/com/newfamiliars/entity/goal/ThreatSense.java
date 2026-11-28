package com.newfamiliars.entity.goal;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

/**
 * Iron's WizardAttackGoal weighs defense spells by an incoming-projectile count ("projectileCount") that nothing ever
 * sets, so familiars only defend when badly hurt. Our attack goals fill it in from this helper. Spells are only chosen
 * every few seconds while an arrow is in the air for under a second, so a seen threat is remembered for 2 seconds.
 */
public final class ThreatSense {
    private static final double PROJECTILE_RANGE = 10.0;
    public static final double CLOSE_RANGE = 4.0;
    private static final int MEMORY_TICKS = 40;

    private int remembered;
    private int memoryTimer;
    private int scanTimer;

    /** Call every tick; returns the (remembered) threat count. */
    public int update(Mob mob, boolean countCloseEnemies) {
        if (++this.scanTimer >= 5) {
            this.scanTimer = 0;
            int now = count(mob, countCloseEnemies);
            if (now >= this.remembered) {
                this.remembered = now;
                this.memoryTimer = MEMORY_TICKS;
            }
        }
        if (this.memoryTimer > 0 && --this.memoryTimer == 0) {
            this.remembered = 0;
        }
        return this.remembered;
    }

    /** Hostile projectiles near the familiar that are moving toward it; optionally also enemies close by targeting it. */
    public static int count(Mob mob, boolean countCloseEnemies) {
        int threats = 0;
        Vec3 pos = mob.position().add(0, mob.getBbHeight() / 2.0, 0);
        for (Projectile p : mob.level().getEntitiesOfClass(Projectile.class, mob.getBoundingBox().inflate(PROJECTILE_RANGE))) {
            Entity owner = p.getOwner();
            if (owner == mob || (owner != null && mob.isAlliedTo(owner))) {
                continue;
            }
            Vec3 velocity = p.getDeltaMovement();
            if (velocity.lengthSqr() < 0.01) {
                continue;
            }
            if (velocity.dot(pos.subtract(p.position())) > 0) {
                threats++;
            }
        }
        if (countCloseEnemies) {
            threats += closeAttackers(mob);
        }
        return Math.min(threats, 3);
    }

    /** Enemies within melee-ish range that are targeting the familiar. */
    public static int closeAttackers(Mob mob) {
        return attackersWithin(mob, CLOSE_RANGE);
    }

    /** Mobs targeting the familiar within the given distance (FamiliarsLib's flying goal uses the same test). */
    public static int attackersWithin(Mob mob, double range) {
        return mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(range),
                e -> e != mob && e.isAlive() && e.getTarget() == mob && e.distanceToSqr(mob) < range * range).size();
    }
}
