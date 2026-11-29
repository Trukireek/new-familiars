"""Builds geo + textures + animations for the second batch (roster2.py).
usage: python3 build_batch2.py <assets/new_familiars dir> <Alshanex animations dir> [preview dir]"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import anims as A
import roster2

ASSETS, REF, PREVIEW = sys.argv[1], sys.argv[2], (sys.argv[3] if len(sys.argv) > 3 else None)

GROUND = {'body', 'left_leg', 'right_leg', 'left_arm', 'right_arm'}
FLYING = {'body', 'left_arm', 'right_arm'}
MELEE = {'body', 'left_leg', 'right_leg', 'left_arm', 'right_arm'}   # Dragoon set without left_weapon (keeps held items level)

RIG = {
    'tidecaller_pet': 'ground', 'reefgunner_pet': 'ground', 'prism_pet': 'ground', 'glowcap_pet': 'ground',
    'ravener_pet': 'ground_melee',
    'anchorbound_pet': 'flying_melee', 'cinderstep_pet': 'flying_melee', 'jade_duelist_pet': 'flying_melee',
}
LOOPING = ('idle', 'walk', 'continuous')
ACTIVE = ('walk', 'skill', 'long_cast', 'continuous', 'interact', 'melee_attack_1', 'melee_attack_2')


def spin(L, axis=1, turns=1):
    v1 = [0, 0, 0]
    v1[axis] = 360 * turns
    return {'0': {'vector': [0, 0, 0]}, str(L): {'vector': v1}}


def calm_ground_arms(an):
    """Same as build_all.py: gentle opposite-phase arm swings in idle/walk so held items don't jump."""
    for a, amp in (('idle', 4), ('walk', 18)):
        anim = an['animations'].get(a)
        if anim:
            L = float(anim.get('animation_length', 1.0))
            for bone, phase in (('left_arm', 0.0), ('right_arm', math.pi)):
                anim['bones'][bone] = {'rotation': A.wave(L, (amp, 0, 0), phase=phase)}


def animations(name):
    rig = RIG.get(name, 'flying')
    if rig in ('ground', 'ground_melee'):
        an = A.adapt(A.load(f'{REF}/scorcher_pet.animation.json'), 'scorcher_pet', name, keep_bones=GROUND)
        calm_ground_arms(an)
        if rig == 'ground_melee':
            # melee swings from the Dragoon (arms and body only), so FamiliarsLib's melee goal has its animations
            dragoon = A.adapt(A.load(f'{REF}/dragon_warrior_pet.animation.json'), 'dragon_warrior_pet', name, keep_bones={'body', 'left_arm', 'right_arm'})
            for a in ('melee_attack_1', 'melee_attack_2'):
                an['animations'][a] = dragoon['animations'][a]
    elif rig == 'flying_melee':
        an = A.adapt(A.load(f'{REF}/dragon_warrior_pet.animation.json'), 'dragon_warrior_pet', name, keep_bones=MELEE)
        if name == 'anchorbound_pet':
            # the Dragoon holds his spear arm out; the anchor should hang at the side except while swinging
            for a, anim in an['animations'].items():
                if not a.startswith('melee_attack'):
                    L = float(anim.get('animation_length', 1.0))
                    anim['bones']['left_arm'] = {'rotation': A.wave(L, (6, 0, 0))}
    else:
        an = A.adapt(A.load(f'{REF}/mage_pet.animation.json'), 'mage_pet', name, keep_bones=FLYING)
    for a in an['animations']:
        if a == 'spawn':
            continue
        L = A.anim_length(an, a)
        busy = a in ACTIVE
        if name == 'tempest_eel_pet':
            A.add_track(an, a, 'spout', 'rotation', spin(L, turns=2 if busy else 1))
        elif name == 'signal_wraith_pet':
            A.add_track(an, a, 'shards', 'rotation', spin(L, turns=2 if busy else 1))
        elif name == 'starseer_pet':
            A.add_track(an, a, 'compass', 'rotation', spin(L))
            A.add_track(an, a, 'compass', 'position', A.wave(L, (0, 0.6, 0)))
        elif name == 'frostcomet_pet':
            A.add_track(an, a, 'tail', 'rotation', A.wave(L, (0, 14 if busy else 8, 4)))
        elif name in ('cinderstep_pet', 'ravener_pet'):
            A.add_track(an, a, 'tail', 'rotation', A.wave(L * (0.5 if a in LOOPING else 1), (8, 20 if busy else 12, 0)))
        elif name == 'glowcap_pet' and a in ('skill', 'long_cast', 'continuous', 'walk'):
            A.add_track(an, a, 'cap', 'rotation', A.wave(L, (5, 0, 4)))
        elif name == 'hollow_jester_pet':
            A.add_track(an, a, 'hat', 'rotation', A.wave(L, (0, 0, 10 if busy else 5)))
    return an


os.makedirs(f'{ASSETS}/animations', exist_ok=True)
models = {}
for name, builder in roster2.ALL.items():
    m = builder().save(ASSETS)
    models[name] = m
    A.save(animations(name), f'{ASSETS}/animations/{name}.animation.json')
    print('built', name, sum(len(b.cubes) for b in m.bones if b.name not in ('hitbox', 'armorBipedHead')), 'cubes')

if PREVIEW:
    os.makedirs(PREVIEW, exist_ok=True)
    for name, m in models.items():
        m.composite().save(f'{PREVIEW}/{name}.png')
print('done')
