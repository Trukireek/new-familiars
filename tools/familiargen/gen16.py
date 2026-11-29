"""Generates code and data for the second batch of familiars (code only; models/textures come from the visual pass).

usage: python3 tools/familiargen/gen16.py <project root>
Writes entity classes, registry entries (between GEN markers), spawns, advancements, tags, lang.
Spell lists, signatures and balance come from tools/balance/spec.py + balance.py.
"""
import json
import os
import re
import sys

ROOT = sys.argv[1]
sys.path.insert(0, os.path.join(ROOT, 'tools', 'balance'))
from spec import FAMILIARS  # noqa: E402

JAVA = os.path.join(ROOT, 'src/main/java/com/newfamiliars')
DATA = os.path.join(ROOT, 'src/main/resources/data')
LANG = os.path.join(ROOT, 'src/main/resources/assets/new_familiars/lang/en_us.json')

# school -> (power attribute, resist attribute) as Java expressions
SCHOOL = {
    'aqua': ('PetHelper.attribute("somakespells", "aqua_spell_power")', 'PetHelper.attribute("somakespells", "aqua_magic_resist")', 'somakespells:aqua'),
    'hydro': ('PetHelper.attribute("aces_spell_utils", "hydro_spell_power")', 'PetHelper.attribute("aces_spell_utils", "hydro_magic_resist")', 'aces_spell_utils:hydro'),
    'cosmic': ('PetHelper.attribute("hazentouvelib", "cosmic_spell_power")', 'PetHelper.attribute("hazentouvelib", "cosmic_magic_resist")', 'hazentouvelib:cosmic'),
    'radiance': ('PetHelper.attribute("hazentouvelib", "radiance_spell_power")', 'PetHelper.attribute("hazentouvelib", "radiance_magic_resist")', 'hazentouvelib:radiance'),
    'shadow': ('PetHelper.attribute("hazentouvelib", "shadow_spell_power")', 'PetHelper.attribute("hazentouvelib", "shadow_magic_resist")', 'hazentouvelib:shadow'),
    'ritual': ('PetHelper.attribute("discerning_the_eldritch", "ritual_spell_power")', 'PetHelper.attribute("discerning_the_eldritch", "ritual_magic_resist")', 'discerning_the_eldritch:ritual'),
    'lightning': ('AttributeRegistry.LIGHTNING_SPELL_POWER', 'AttributeRegistry.LIGHTNING_MAGIC_RESIST', 'irons_spellbooks:lightning'),
    'fire': ('AttributeRegistry.FIRE_SPELL_POWER', 'AttributeRegistry.FIRE_MAGIC_RESIST', 'irons_spellbooks:fire'),
}

# Charge Owner (Lightning Mage): ApplyRandomEffectGoal(effect for `dur` ticks, amplifier, every 600 ticks)
def charge(effect, amp=0, dur=600):
    return ('goal', f'this.goalSelector.addGoal(2, new ApplyRandomEffectGoal(this, this::getSummoner, List.of(new MobEffectInstance({effect}, {dur}, {amp}, false, false)), 600));')


# Molten Heart (Scorcher): something happens to the attacker
def molten(code):
    return ('hit', code)


ABILITY_CODE = {
    'protector': ('goal', 'this.goalSelector.addGoal(1, new AlshanexFamiliarGoals.ProtectiveSwapGoal(this, this::getSummoner, 4.0, 10));'),
    'watcher': ('target', 'this.targetSelector.addGoal(4, new FamiliarGoals.TargetAttackerOfPlayersGoal(this, this::getSummoner));'),
    'undead_chaos': ('goal', 'this.goalSelector.addGoal(2, new AlshanexFamiliarGoals.UndeadChaosGoal(this, this::getSummoner, 10.0, 100));'),
    'decoy': ('goal', 'this.goalSelector.addGoal(2, new AlshanexFamiliarGoals.DecoyGoal(this, 200));'),
    'pickpocket': ('goal', 'this.goalSelector.addGoal(3, new FamiliarGoals.StealItemsWhenNotWatchedGoal(this, 3.0));'),
    'overgrowth': ('goal', 'this.goalSelector.addGoal(8, new AlshanexFamiliarGoals.ApplyBonemealGoal(this, this::getSummoner, 300));'),
    'charge_creeper': ('goal', 'this.goalSelector.addGoal(10, new FamiliarGoals.ThunderstrikeGoal(this));'),
    'dark_ritual': ('goal', 'this.goalSelector.addGoal(3, new FamiliarGoals.DisableSculkShriekerGoal(this, this::getSummoner, 10));'),
    'magic_trick': ('tick', 'NFAbilities.magicTrick(this);'),
    'true_vision': ('tick', 'NFAbilities.trueVision(this);'),
    'frozen_feet': ('tick', 'NFAbilities.frostling(this, true, false);'),
    'ice_heart': ('tick', 'NFAbilities.frostling(this, false, true);'),
    'poison_blood': ('tick', 'NFAbilities.poisonBlood(this);'),
    'dragon_heart': ('tick', 'NFAbilities.dragonHeart(this);'),
    'spring_fed': ('tick', 'NFAbilities.immunity(this, NFEffects.SPRING_FED);'),
    'salvation': ('salvation', ''),
    'smelling_loot': ('hunter', ''),
}

NEW = {
    'tidecaller': dict(cls='Tidecaller', title='Tidecaller', schools=('aqua', 'ice'), egg=0x5FA8C9, hp=40, speed=0.2,
                       desc='A sturdy frost-shelled turtle who carries the cold sea with him wherever he walks.',
                       obtaining='Found on snowy beaches and frozen rivers.',
                       spawn=['minecraft:snowy_beach', 'minecraft:frozen_river'],
                       abilities=[('oceans_blessing', "Ocean's Blessing", 'Occasionally grants his owner Water Breathing.', charge('MobEffects.WATER_BREATHING')),
                                  ('frozen_feet', 'Frozen Feet', 'Tidecaller familiars and their owners freeze water below them to walk across it.', ABILITY_CODE['frozen_feet'])]),
    'anchorbound': dict(cls='Anchorbound', title='Anchorbound', schools=('aqua', 'ender'), egg=0x2F4F6F, hp=40, damage=5.0, speed=0.25,
                        desc='A drowned diver bound to an anchor he swings like a hammer. He never lets go of either.',
                        obtaining='Found on stony shores.',
                        spawn=['minecraft:stony_shore'],
                        abilities=[('protector', 'Protector', 'When an allied familiar gets attacked in melee range, Anchorbound familiars swap places with it and target the attacker.', ABILITY_CODE['protector']),
                                   ('deep_diver', 'Deep Diver', "Occasionally grants his owner Dolphin's Grace.", charge('MobEffects.DOLPHINS_GRACE'))]),
    'wellspring': dict(cls='Wellspring', title='Wellspring', schools=('aqua', 'holy'), egg=0x9FE3F0, hp=25, speed=0.25, healer=True,
                       desc='A water sprite carrying a chalice that never runs dry. She tends to her owner before anything else.',
                       obtaining='Found along rivers.',
                       spawn=['minecraft:river'],
                       abilities=[('spring_fed', 'Spring-fed', 'Wellspring familiars and their owners cannot drown.', ABILITY_CODE['spring_fed']),
                                  ('renewal', 'Renewal', 'Occasionally grants her owner Regeneration.', charge('MobEffects.REGENERATION', 0, 200))]),
    'bilgewight': dict(cls='Bilgewight', title='Bilgewight', schools=('aqua', 'blood'), egg=0x3D5A3A, hp=25, speed=0.25,
                       desc='A drowned lantern-bearer trailing kelp. The dead of the deep still answer his call.',
                       obtaining='Found in swamps.',
                       spawn=['minecraft:swamp'],
                       abilities=[('mutiny', 'Mutiny', 'Makes nearby undead go on a rampage, attacking whatever is near them.', ABILITY_CODE['undead_chaos']),
                                  ('drag_below', 'Drag Below', 'Attackers are slowed as if dragged underwater.', molten('attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));'))]),
    'reefgunner': dict(cls='Reefgunner', title='Reefgunner', schools=('hydro', 'nature'), egg=0xE8735A, hp=40, speed=0.2,
                       desc='A coral crab with a shell cannon on his back and an eye on everyone who looks at his owner wrong.',
                       obtaining='Found on beaches.',
                       spawn=['minecraft:beach'],
                       abilities=[('lookout', 'Lookout', 'Protects his owner from enemies aiming at them, even ones the owner has not noticed.', ABILITY_CODE['watcher']),
                                  ('coral_spines', 'Coral Spines', 'Attackers are pricked by his coral spines.', molten('attacker.hurt(this.damageSources().thorns(this), 2.0F);'))]),
    'tempest_eel': dict(cls='TempestEel', title='Tempest Eel', schools=('hydro', 'lightning'), egg=0x3E7CB1, hp=20, speed=0.25,
                        desc='An eel coiled inside a floating waterspout, crackling with stored lightning.',
                        obtaining='Found in mangrove swamps.',
                        spawn=['minecraft:mangrove_swamp'],
                        abilities=[('current', 'Current', 'Occasionally grants his owner Speed.', charge('MobEffects.MOVEMENT_SPEED', 1, 200)),
                                   ('charge_creeper', 'Charge Creeper', 'Every time a Tempest Eel finds a creeper, he will follow it to charge it.', ABILITY_CODE['charge_creeper'])]),
    'starseer': dict(cls='Starseer', title='Starseer', schools=('cosmic', 'holy'), egg=0x3B2E6E, hp=20, speed=0.25,
                     desc='A hooded astral pilgrim following a compass that only points to the stars.',
                     obtaining='Found on jagged peaks.',
                     spawn=['minecraft:jagged_peaks'],
                     abilities=[('starsight', 'Starsight', 'Gives his owner night vision and makes them immune to blindness and darkness.', ABILITY_CODE['true_vision']),
                                ('guiding_star', 'Guiding Star', 'Occasionally grants his owner Absorption.', charge('MobEffects.ABSORPTION', 1, 200))]),
    'frostcomet': dict(cls='Frostcomet', title='Frostcomet', schools=('cosmic', 'ice'), egg=0xBFE8FF, hp=20, speed=0.25,
                       desc='A small icy comet that fell from the night sky and decided to stay.',
                       obtaining='Found on frozen peaks.',
                       spawn=['minecraft:frozen_peaks'],
                       abilities=[('ice_heart', 'Ice Heart', 'Frostcomet familiars and their owners are immune to freezing, including powder snow.', ABILITY_CODE['ice_heart']),
                                  ('cold_core', 'Cold Core', 'Attackers start freezing solid.', molten('attacker.setTicksFrozen(Math.max(attacker.getTicksFrozen(), 300));'))]),
    'prism': dict(cls='Prism', title='Prism', schools=('radiance', 'evocation'), egg=0xF5F0FF, hp=35, speed=0.2,
                  desc='A walking crystal that splits every ray of light it catches into a weapon.',
                  obtaining='Found among ice spikes.',
                  spawn=['minecraft:ice_spikes'],
                  abilities=[('light_bend', 'Light Bend', 'When his owner has low health, Prism familiars bend light around them to hide them from enemies.', ABILITY_CODE['magic_trick']),
                             ('lumen', 'Lumen', 'Occasionally grants his owner Night Vision.', charge('MobEffects.NIGHT_VISION'))]),
    'glowcap': dict(cls='Glowcap', title='Glowcap', schools=('radiance', 'nature'), egg=0x7CF5C8, hp=35, speed=0.2,
                    desc='A glowing mushroom whose spores infect anything that crosses his owner.',
                    obtaining='Found in dark forests.',
                    spawn=['minecraft:dark_forest'],
                    abilities=[('infection', 'Infection', 'Makes him and his owner deal increased damage to poisoned entities and immune to poison.', ABILITY_CODE['poison_blood']),
                               ('overgrowth', 'Overgrowth', 'Has the ability to occasionally bonemeal nearby crops.', ABILITY_CODE['overgrowth'])]),
    'cinderstep': dict(cls='Cinderstep', title='Cinderstep', schools=('fire', 'shadow'), egg=0x2A2328, hp=40, damage=5.0, speed=0.25,
                       desc='A charcoal hellhound with a burning tail. All that remains where he stood is a trail of embers.',
                       obtaining='Found in soul sand valleys.',
                       spawn=['minecraft:soul_sand_valley'],
                       abilities=[('ember_decoy', 'Ember Decoy', 'When low on health, he disappears, leaving behind an explosive ember copy that taunts nearby enemies.', ABILITY_CODE['decoy']),
                                  ('burning_tail', 'Burning Tail', 'Upon getting hit, sets attackers on fire.', molten('attacker.setRemainingFireTicks(100);'))]),
    'hollow_jester': dict(cls='HollowJester', title='Hollow Jester', schools=('shadow', 'evocation'), egg=0x5A2D82, hp=20, speed=0.25,
                          desc='A floating jester mask with frozen bells. The joke is always on someone else.',
                          obtaining='Found in flower forests.',
                          spawn=['minecraft:flower_forest'],
                          abilities=[('pickpocket', 'Pickpocket', 'When no one is watching and there are gold nuggets or emeralds on the floor, this trickster takes them for himself.', ABILITY_CODE['pickpocket']),
                                     ('vanishing_act', 'Vanishing Act', 'When his owner has low health, he performs a trick that hides them from enemies.', ABILITY_CODE['magic_trick'])]),
    'penitent': dict(cls='Penitent', title='Penitent', schools=('ritual', 'holy'), egg=0x8A7A5C, hp=20, speed=0.25,
                     desc='A hooded monk swinging a smoking censer, passing judgement on the restless dead.',
                     obtaining='Found in windswept savannas.',
                     spawn=['minecraft:windswept_savanna'],
                     abilities=[('salvation', 'Salvation', 'Attacks undead on sight, but cures zombie villagers instead.', ABILITY_CODE['salvation']),
                                ('absolution', 'Absolution', 'Occasionally grants his owner Resistance.', charge('MobEffects.DAMAGE_RESISTANCE', 0, 200))]),
    'ravener': dict(cls='Ravener', title='Ravener', schools=('ritual', 'blood'), egg=0x6B1520, hp=40, damage=5.0, speed=0.3,
                    desc='A gaunt blood hound that never loses a scent once it has tasted it.',
                    obtaining='Found in crimson forests.',
                    spawn=['minecraft:crimson_forest'],
                    abilities=[('scent_of_prey', 'Scent of Prey', 'His owner can right click him with any item to make him search for nearby creatures that drop it, marking them for the owner to see.', ABILITY_CODE['smelling_loot']),
                               ('gorge', 'Gorge', 'Recovers health over time.', ABILITY_CODE['dragon_heart'])]),
    'signal_wraith': dict(cls='SignalWraith', title='Signal Wraith', schools=('lightning', 'eldritch'), egg=0x0F3B40, hp=20, speed=0.25,
                          desc='A broken antenna with sculk shards orbiting an electric eye. Spellcasters near it lose their voice.',
                          obtaining='Found in dripstone caves.',
                          spawn=['minecraft:dripstone_caves'],
                          abilities=[('signal_jam', 'Signal Jam', 'Deactivates nearby sculk shriekers, hiding his owner from the warden.', ABILITY_CODE['dark_ritual']),
                                     ('distortion', 'Distortion', 'Attackers are weakened by the static.', molten('attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));'))]),
    'jade_duelist': dict(cls='JadeDuelist', title='Jade Duelist', schools=('ice', 'shadow'), egg=0x3FA37A, hp=40, damage=5.0, speed=0.25,
                         desc='A masked swordsman in jade armor who settles every argument with a single cut.',
                         obtaining='Found in bamboo jungles.',
                         spawn=['minecraft:bamboo_jungle'],
                         abilities=[('discipline', 'Discipline', 'Occasionally grants his owner Strength.', charge('MobEffects.DAMAGE_BOOST', 0, 200)),
                                    ('meditation', 'Meditation', 'Recovers health over time.', ABILITY_CODE['dragon_heart'])]),
}

IRON_SCHOOLS = {'ice': 'ICE', 'holy': 'HOLY', 'blood': 'BLOOD', 'nature': 'NATURE', 'ender': 'ENDER', 'evocation': 'EVOCATION',
                'lightning': 'LIGHTNING', 'fire': 'FIRE', 'eldritch': 'ELDRITCH'}


def power_expr(school):
    if school in SCHOOL:
        return SCHOOL[school][0]
    return f'AttributeRegistry.{IRON_SCHOOLS[school]}_SPELL_POWER'


def resist_expr(school):
    if school in SCHOOL:
        return SCHOOL[school][1]
    return f'AttributeRegistry.{IRON_SCHOOLS[school]}_MAGIC_RESIST'


def school_blastwave(school):
    if school in SCHOOL:
        return f'PetHelper.spawnSchoolBlastwave(this, ResourceLocation.parse("{SCHOOL[school][2]}"));'
    return f'PetHelper.spawnSchoolBlastwave(this, SchoolRegistry.{IRON_SCHOOLS[school]});'


def entity_class(name, n):
    f = FAMILIARS[name]
    body = f['body']
    cls = n['cls'] + 'PetEntity'
    const = name.upper()
    base = {'ground': 'AbstractTerrestrianSpellCastingPet', 'flying': 'AbstractFlyingSpellCastingPet',
            'flying_melee': 'AbstractFlyingMeleeSpellCastingPet', 'ground_melee': 'AbstractGroundMeleePet'}[body]
    healer = n.get('healer', False)
    goals, targets, ticks, hits = [], [], [], []
    hunter = salvation = False
    for _id, _t, _d, (kind, code) in n['abilities']:
        if kind == 'goal':
            goals.append(code)
        elif kind == 'target':
            targets.append(code)
        elif kind == 'tick':
            ticks.append(code)
        elif kind == 'hit':
            hits.append(code)
        elif kind == 'hunter':
            hunter = True
        elif kind == 'salvation':
            salvation = True
            ticks.append('NFAbilities.salvation(this);')
            targets.append('this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Monster.class, 10, false, false,\n'
                           '                e -> e.getType().is(EntityTypeTags.UNDEAD) && !(e instanceof ZombieVillager)));')

    gap = f.get('gap_closer')
    if body == 'flying':
        goal = f'''        return new DefensiveFlyingWizardAttackGoal(this, 1.0, b.interval()[0], b.interval()[1])
                .setPreferredHeight(4.0F)
                .setCombatRanges(5.0F, 7.0F, 10.0F)
                .setThreatAwarenessRadius(10.0F)
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
                .setIsFlying()
                .setSingleUseSpell(PetHelper.spell(SIGNATURE_SPELL), b.signatureDelay()[0], b.signatureDelay()[1], b.signatureLevel()[0], b.signatureLevel()[1])
                .setAllowFleeing(true)
                .setSpellQuality(min, max);'''
    elif body == 'ground':
        goal = f'''        return new DefensiveWizardAttackGoal(this, 1.25, b.interval()[0], b.interval()[1])
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
                .setSingleUseSpell(PetHelper.spell(SIGNATURE_SPELL), b.signatureDelay()[0], b.signatureDelay()[1], b.signatureLevel()[0], b.signatureLevel()[1])
                .setAllowFleeing(true)
                .setSpellQuality(min, max);'''
    elif body == 'flying_melee':
        goal = f'''        return new DefensiveSkirmisherAttackGoal<>(this, 1.25F, b.interval()[0], b.interval()[1])
                .setGapCloserSpell(PetHelper.spell(GAP_CLOSER_SPELL), (int) max)
                .setGapCloserDistance(3.0)
                .setPreferredDistance(6.0F)
                .setDisengageDistance(8.0F)
                .setEngageCooldown(30)
                .setMaxCombosPerEngage(2)
                .setMaxEngageTicks(60)
                .setMaxDisengageTicks(50)
                .setThreatAwarenessRadius(12.0F)
                .setCrowdedThreshold(3)
                .setMoveset(List.of(new AttackAnimationData(20, "melee_attack_1", new int[]{{6}}), new AttackAnimationData(20, "melee_attack_2", new int[]{{10}})))
                .setComboChance(0.4F)
                .setMeleeAttackInverval(15, 20)
                .setMeleeMovespeedModifier(1.5F)
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
                .setIsFlying()
                .setSingleUseSpell(PetHelper.spell(SIGNATURE_SPELL), b.signatureDelay()[0], b.signatureDelay()[1], b.signatureLevel()[0], b.signatureLevel()[1])
                .setSpellQuality(min, max);'''
    else:  # ground_melee
        goal = f'''        return new DefensiveGroundMeleeAttackGoal<>(this, 1.25F, b.interval()[0], b.interval()[1])
                .setGapCloserSpell(PetHelper.spell(GAP_CLOSER_SPELL), (int) max)
                .setGapCloserDistance(4.0)
                .setMoveset(List.of(new AttackAnimationData(20, "melee_attack_1", new int[]{{6}}), new AttackAnimationData(20, "melee_attack_2", new int[]{{10}})))
                .setComboChance(0.4F)
                .setMeleeAttackInverval(15, 20)
                .setMeleeMovespeedModifier(1.4F)
                .setSpells(PetHelper.attack(s), PetHelper.defense(s), PetHelper.movement(s), PetHelper.support(s))
                .setSingleUseSpell(PetHelper.spell(SIGNATURE_SPELL), b.signatureDelay()[0], b.signatureDelay()[1], b.signatureLevel()[0], b.signatureLevel()[1])
                .setSpellQuality(min, max);'''

    attrs = [f'.add(Attributes.ATTACK_DAMAGE, {n.get("damage", 3.0)})',
             f'.add(Attributes.ATTACK_KNOCKBACK, {1.0 if "melee" in body else 0.0})',
             f'.add(Attributes.MAX_HEALTH, {float(n["hp"])})',
             '.add(Attributes.FOLLOW_RANGE, 24.0)']
    if body.startswith('flying'):
        attrs.append('.add(Attributes.FLYING_SPEED, 0.15F)')
    if 'melee' in body:
        attrs.append('.add(Attributes.ENTITY_INTERACTION_RANGE, 3.0)')
    attrs.append(f'.add(Attributes.MOVEMENT_SPEED, {n["speed"]})')

    ability_ids = ', '.join(f'"{a[0]}"' for a in n['abilities'])
    school = n['schools'][0]
    tick_body = '\n'.join('            ' + t for t in ticks)
    extra_fields, extra_methods, interfaces = '', '', []
    if hits:
        interfaces.append('NFOnHit')
        extra_methods += f'''
    @Override
    public void onHurtBy(LivingEntity attacker) {{
{chr(10).join('        ' + h for h in hits)}
    }}
'''
    if hunter:
        extra_methods += '''
    /** Hunter's Smelling Loot (handled by FamiliarsLib for hunter familiars). */
    @Override
    protected boolean isHunterPet() {
        return true;
    }
'''
    if healer:
        interfaces.append('SupportMob')
        extra_fields += '''    public GoalSelector supportTargetSelector;
    LivingEntity supportTarget;
'''
        extra_methods += '''
    @Override
    protected void clericSetGoal(ServerPlayer player) {
        this.setSupportTarget(player);
    }

    @Override
    public @Nullable LivingEntity getSupportTarget() {
        return this.supportTarget;
    }

    @Override
    public void setSupportTarget(LivingEntity target) {
        this.supportTarget = target;
    }
'''
    healer_goals = ''
    healer_tick = ''
    compendium_extra = 'List.of(PetHelper.spell(SIGNATURE_SPELL))'
    if healer:
        healer_goals = f'''        List<AbstractSpell> healingSpells = HelperMethods.getSpellsFromTag(NFTags.{const}_HEALING);
        List<AbstractSpell> buffingSpells = HelperMethods.getSpellsFromTag(NFTags.{const}_BUFFING);
        this.goalSelector.addGoal(2, new WizardSupportGoal<>(this, 1.25, 100, 180).setSpells(healingSpells, buffingSpells));
'''
        healer_tick = '''        // Cleric's healing target is only set on taming and isn't saved; fall back to the owner (as the Seraph does).
        if (!this.level().isClientSide && this.tickCount % 20 == 0) {
            LivingEntity owner = this.getSummoner();
            if (owner != null && (this.supportTarget == null || !this.supportTarget.isAlive() || this.supportTarget.level() != this.level())) {
                this.setSupportTarget(owner);
            }
        }
'''
        compendium_extra = (f'java.util.stream.Stream.concat(java.util.stream.Stream.concat(HelperMethods.getSpellsFromTag(NFTags.{const}_HEALING).stream(), '
                            f'HelperMethods.getSpellsFromTag(NFTags.{const}_BUFFING).stream()), java.util.stream.Stream.of(PetHelper.spell(SIGNATURE_SPELL))).toList()')
    healer_support_selector = ''
    if healer:
        healer_support_selector = '''        this.supportTargetSelector = new GoalSelector(this.level().getProfilerSupplier());
        this.supportTargetSelector.addGoal(0, new FindSupportableTargetGoal<>(this, LivingEntity.class, true,
                mob -> mob.getHealth() * 1.6F < mob.getMaxHealth() && (mob.getType().is(ModTags.VILLAGE_ALLIES) || mob instanceof Player)));
'''
    gap_const = f'    public static final String GAP_CLOSER_SPELL = "{gap}";\n' if gap else ''
    impl = (' implements ' + ', '.join(interfaces)) if interfaces else ''
    goals_body = '\n'.join('        ' + g for g in goals + targets)
    sit = '\n    @Override\n    protected boolean hasSitAnimation() {\n        return true;\n    }\n' if body in ('ground', 'ground_melee') else ''
    return f'''package com.newfamiliars.entity;

import com.newfamiliars.entity.goal.DefensiveFlyingWizardAttackGoal;
import com.newfamiliars.entity.goal.DefensiveGroundMeleeAttackGoal;
import com.newfamiliars.entity.goal.DefensiveSkirmisherAttackGoal;
import com.newfamiliars.entity.goal.DefensiveWizardAttackGoal;
import com.newfamiliars.registry.NFEffects;
import com.newfamiliars.registry.NFItems;
import com.newfamiliars.registry.NFTriggers;
import com.newfamiliars.util.NFAbilities;
import com.newfamiliars.util.NFBalance;
import com.newfamiliars.util.NFTags;
import com.newfamiliars.util.PetHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.entity.mobs.SupportMob;
import io.redspace.ironsspellbooks.entity.mobs.goals.FindSupportableTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardAttackGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardSupportGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.melee.AttackAnimationData;
import io.redspace.ironsspellbooks.util.ModTags;
import net.alshanex.alshanex_familiars.util.familiars.AlshanexFamiliarGoals;
import net.alshanex.familiarslib.compendium.CompendiumAbility;
import net.alshanex.familiarslib.entity.AbstractFlyingMeleeSpellCastingPet;
import net.alshanex.familiarslib.entity.AbstractFlyingSpellCastingPet;
import net.alshanex.familiarslib.entity.AbstractSpellCastingPet;
import net.alshanex.familiarslib.entity.AbstractTerrestrianSpellCastingPet;
import net.alshanex.familiarslib.util.HelperMethods;
import net.alshanex.familiarslib.util.familiars.EggColor;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals;
import net.alshanex.familiarslib.util.familiars.FamiliarGoals.ApplyRandomEffectGoal;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** {n['title']}: {' + '.join(s.capitalize() for s in n['schools'])}, {body.replace('_', ' ')}. Generated by tools/familiargen/gen16.py. */
@SuppressWarnings("unused")
public class {cls} extends {base}{impl} {{
    /** Signature spell: cast once per summon, like Alshanex's familiars' signature spells. */
    public static final String SIGNATURE_SPELL = "{f['signature']}";
{gap_const}    public static final String NAME = "{name}_pet";
{extra_fields}
    public {cls}(EntityType<? extends AbstractSpellCastingPet> type, Level level) {{
        super(type, level);
    }}

    @Override
    protected void registerGoals() {{
        super.registerGoals();
{healer_goals}        this.initializeAttackGoal(2);
{goals_body}
{healer_support_selector}    }}

    @Override
    protected WizardAttackGoal createAttackGoal(float min, float max) {{
        NFTags.SpellSet s = NFTags.{const};
        NFBalance.Entry b = PetHelper.balance(s);
{goal}
    }}

    @Override
    public void tick() {{
        super.tick();
{healer_tick}        if (!this.level().isClientSide && this.isAlive()) {{
{tick_body}
        }}
    }}
{extra_methods}
    /** Helmet cosmetic slot, like Alshanex's familiars (rendered on the armorBipedHead bone). */
    @Override
    public boolean canWearCosmeticHat() {{
        return true;
    }}

    @Override
    protected Item getValidTrinket() {{
        return NFItems.{const}_TRINKET.get();
    }}

    public static AttributeSupplier.Builder prepareAttributes() {{
        return LivingEntity.createLivingAttributes()
                {(chr(10) + '                ').join(attrs)};
    }}

    @Override
    public void onAddedToLevel() {{
        super.onAddedToLevel();
        if (this.getSummoner() != null) {{
            {school_blastwave(school)}
        }}
    }}

    @Override
    protected void triggerAdvancement(ServerPlayer player) {{
        NFTriggers.{const}.get().trigger(player);
    }}

    @Override
    public @Nullable Holder<Attribute> getPreferredPowerAttribute() {{
        return {power_expr(school)};
    }}
{sit}
    @Override
    public int getEyeDyeLayerSlot() {{
        return 0;
    }}

    @Override
    public List<AbstractSpell> getCompendiumSpells() {{
        return PetHelper.compendiumSpells(NFTags.{const}, {compendium_extra});
    }}

    @Override
    public List<Component> getCompendiumDescription() {{
        return PetHelper.description(NAME);
    }}

    @Override
    public List<Component> getCompendiumObtaining() {{
        return PetHelper.obtaining(NAME);
    }}

    @Override
    public List<CompendiumAbility> getCompendiumAbilities() {{
        return PetHelper.abilities(NAME, {ability_ids});
    }}

    @Override
    public EggColor getEggColor() {{
        return EggColor.of(0x{n['egg']:06X});
    }}
}}
'''


def replace_block(path, marker, lines):
    s = open(path).read()
    start, end = f'// GEN-BEGIN {marker}', f'// GEN-END {marker}'
    block = start + '\n' + '\n'.join(lines) + '\n' + end
    if start in s:
        s = re.sub(re.escape(start) + r'.*?' + re.escape(end), lambda m: block, s, flags=re.S)
    else:
        raise SystemExit(f'missing marker {marker} in {path}')
    open(path, 'w').write(s)


def indent(lines, n):
    return [' ' * n + l for l in lines]


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as fh:
        json.dump(obj, fh, indent=2)
        fh.write('\n')


# ---- entity classes ---------------------------------------------------------------------------------------------------
for name, n in NEW.items():
    with open(os.path.join(JAVA, 'entity', n['cls'] + 'PetEntity.java'), 'w') as fh:
        fh.write(entity_class(name, n))

def glowmask(k):
    """Only models with glowing parts get the glowmask layer; GeckoLib crashes on an empty or missing glowmask."""
    return 'true' if os.path.exists(os.path.join(ROOT, f'src/main/resources/assets/new_familiars/textures/entity/{k}_pet_glowmask.png')) else 'false'


# ---- registries -------------------------------------------------------------------------------------------------------
replace_block(os.path.join(JAVA, 'registry/NFEntities.java'), 'entities', indent([
    f'public static final DeferredHolder<EntityType<?>, EntityType<{n["cls"]}PetEntity>> {k.upper()}_PET =\n'
    f'        pet("{k}_pet", {n["cls"]}PetEntity::new, MobCategory.MONSTER);' for k, n in NEW.items()], 4))
replace_block(os.path.join(JAVA, 'registry/NFItems.java'), 'items', indent(
    [f'public static final DeferredHolder<Item, CurioBaseItem> {k.upper()}_TRINKET = trinket("{k}_trinket", {resist_expr(n["schools"][0])}, {power_expr(n["schools"][0])});' for k, n in NEW.items()]
    + [f'public static final DeferredHolder<Item, Item> {k.upper()}_SHARD = shard("{k}_shard", NFEntities.{k.upper()}_PET);' for k in NEW], 4))
replace_block(os.path.join(JAVA, 'registry/NFTriggers.java'), 'triggers', indent(
    [f'public static final DeferredHolder<CriterionTrigger<?>, SimpleAdvancementTrigger> {k.upper()} = taming("{k}");' for k in NEW], 4))
replace_block(os.path.join(JAVA, 'util/NFTags.java'), 'tags', indent(
    [f'public static final SpellSet {k.upper()} = SpellSet.of("{k}");' for k in NEW]
    + [f'public static final TagKey<AbstractSpell> {k.upper()}_HEALING = spell("{k}/healing");\npublic static final TagKey<AbstractSpell> {k.upper()}_BUFFING = spell("{k}/buffing");'
       for k, n in NEW.items() if n.get('healer')], 4))
replace_block(os.path.join(JAVA, 'event/NFModEvents.java'), 'attributes', indent(
    [f'event.put(NFEntities.{k.upper()}_PET.get(), {n["cls"]}PetEntity.prepareAttributes().build());' for k, n in NEW.items()], 8))
replace_block(os.path.join(JAVA, 'event/NFModEvents.java'), 'placements', indent(
    [f'register(event, NFEntities.{k.upper()}_PET);' for k in NEW], 8))
replace_block(os.path.join(JAVA, 'util/NFCompendium.java'), 'compendium', indent(
    [f'register(NFEntities.{k.upper()}_PET, defaultPalette());' for k in NEW], 8))
replace_block(os.path.join(JAVA, 'client/NFClientSetup.java'), 'renderers', indent(
    [(f'event.registerEntityRenderer(NFEntities.{k.upper()}_PET.get(), context -> new NFPetRenderer<>(context, "{k}_pet", {glowmask(k)}, glowing("eyes", 0)).withFlyingOffset(0.5));'
      if FAMILIARS[k]['body'] == 'flying_melee' else
      f'pet(event, NFEntities.{k.upper()}_PET, "{k}_pet", {glowmask(k)}, glowing("eyes", 0));') for k in NEW], 8))

# ---- data -------------------------------------------------------------------------------------------------------------
for k, n in NEW.items():
    write_json(f'{DATA}/new_familiars/tags/worldgen/biome/{k}_pet_spawns_in.json', {'values': n['spawn']})
    write_json(f'{DATA}/new_familiars/neoforge/biome_modifier/spawn_{k}_pet.json',
               {'type': 'new_familiars:configured_spawns', 'biomes': f'#new_familiars:{k}_pet_spawns_in', 'entity': f'new_familiars:{k}_pet'})
    write_json(f'{DATA}/new_familiars/advancement/tame/{k}.json', {
        'parent': 'alshanex_familiars:alshanex_familiars/tame_list',
        'display': {'icon': {'id': f'new_familiars:{k}_trinket'}, 'title': {'translate': f'advancement.new_familiars.tame_{k}'},
                    'description': {'translate': f'advancement.new_familiars.tame_{k}.desc'}},
        'criteria': {f'tame_{k}': {'trigger': f'new_familiars:{k}_taming'}}})


def add_values(path, ids):
    d = json.load(open(path))
    have = {v['id'] if isinstance(v, dict) else v for v in d['values']}
    for i in ids:
        if i not in have:
            d['values'].append({'id': i, 'required': False})
    write_json(path, d)


add_values(f'{DATA}/curios/tags/item/familiar_trinket.json', [f'new_familiars:{k}_trinket' for k in NEW])
add_values(f'{DATA}/alshanex_familiars/tags/item/familiar_trinkets.json', [f'new_familiars:{k}_trinket' for k in NEW])
add_values(f'{DATA}/alshanex_familiars/tags/item/familiar_shards.json', [f'new_familiars:{k}_shard' for k in NEW])
add_values(f'{DATA}/alshanex_familiars/tags/entity_type/familiars.json', [f'new_familiars:{k}_pet' for k in NEW])
add_values(f'{DATA}/minecraft/tags/entity_type/freeze_immune_entity_types.json', ['new_familiars:frostcomet_pet', 'new_familiars:jade_duelist_pet'])

# ---- lang -------------------------------------------------------------------------------------------------------------
lang = json.load(open(LANG))
for k, n in NEW.items():
    lang[f'entity.new_familiars.{k}_pet'] = n['title'] + ' Familiar'
    lang[f'item.new_familiars.{k}_shard'] = n['title'] + ' Shard'
    lang[f'item.new_familiars.{k}_trinket'] = n['title'] + "'s Trinket"
    lang[f'compendium.new_familiars.{k}_pet.description'] = n['desc']
    lang[f'compendium.new_familiars.{k}_pet.obtaining'] = n['obtaining']
    lang[f'advancement.new_familiars.tame_{k}'] = n['title']
    lang[f'advancement.new_familiars.tame_{k}.desc'] = f'Tame a {n["title"]} familiar'
    for aid, atitle, adesc, _ in n['abilities']:
        lang[f'compendium.new_familiars.{k}_pet.ability.{aid}'] = atitle
        lang[f'compendium.new_familiars.{k}_pet.ability.{aid}.desc'] = adesc
lang['effect.new_familiars.spring_fed'] = 'Spring-fed'
lang['effect.new_familiars.spring_fed.description'] = 'Immune to drowning.'
with open(LANG, 'w') as fh:
    json.dump(lang, fh, indent=2, ensure_ascii=False)
    fh.write('\n')
print('generated', len(NEW), 'familiars')
