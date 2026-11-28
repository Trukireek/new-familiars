"""Builds geo + textures + animations for the 11 remaining familiars (and the Runekeeper's effigy).
usage: python3 build_all.py <assets/new_familiars dir> <Alshanex animations dir> [preview dir]"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import anims as A
import roster

ASSETS, REF, PREVIEW = sys.argv[1], sys.argv[2], (sys.argv[3] if len(sys.argv) > 3 else None)

GROUND = {'body', 'left_leg', 'right_leg', 'left_arm', 'right_arm'}
FLYING = {'body', 'left_arm', 'right_arm'}
MELEE = {'body', 'left_leg', 'right_leg', 'left_arm', 'right_arm'}

# helmet slot per familiar: (parent bone, head bottom-centre pivot, head size)
HATS = {
    'geomancer_pet': ('body', (0, 3, 0), (11, 9, 10)), 'riftwalker_pet': ('body', (0, 5, 0), (7, 8, 7)),
    'inquisitor_pet': ('body', (0, 3, 0), (9, 9, 9)), 'stormcaller_pet': ('body', (0, 8.5, 0), (8, 6, 8)),
    'volcanist_pet': ('body', (0, 10.5, -1), (6, 4, 6)), 'blightweaver_pet': ('cap', (-0.5, 13, 0), (7, 4, 7)),
    'cryomancer_pet': ('body', (0, 5, 0), (7, 8, 7)), 'soulbinder_pet': ('body', (0, 8, 0), (8, 8, 8)),
    'runekeeper_pet': ('body', (0, 17, 0), (9, 6, 5)), 'seraph_pet': ('body', (0, 6, 0), (8, 7, 8)),
    'rimeblood_pet': ('body', (0, 9, 0), (6, 6, 6)),
}

RIG = {
    'geomancer_pet': ('scorcher_pet', GROUND), 'inquisitor_pet': ('scorcher_pet', GROUND),
    'volcanist_pet': ('scorcher_pet', GROUND), 'blightweaver_pet': ('scorcher_pet', GROUND),
    'soulbinder_pet': ('scorcher_pet', GROUND), 'runekeeper_pet': ('scorcher_pet', GROUND),
    'rimeblood_pet': ('scorcher_pet', GROUND),
    'stormcaller_pet': ('mage_pet', FLYING), 'cryomancer_pet': ('mage_pet', FLYING), 'seraph_pet': ('mage_pet', FLYING),
    'riftwalker_pet': ('dragon_warrior_pet', MELEE),
}

LOOPING = ('idle', 'walk', 'continuous')
ACTIVE = ('walk', 'skill', 'long_cast', 'continuous', 'interact', 'melee_attack_1', 'melee_attack_2')


def spin(L, axis=1, turns=1):
    v0, v1 = [0, 0, 0], [0, 0, 0]
    v1[axis] = 360 * turns
    return {'0': {'vector': v0}, str(L): {'vector': v1}}


def calm_ground_arms(an):
    """The Scorcher's walk swings both arms ~110 degrees back (booster run) while its idle keeps them down, and
    familiars switch idle<->walk with no blending, so anything held in the hand jumped. Ground familiars keep the
    Scorcher's body/leg motion but get matching, gentle arm swings in idle and walk."""
    import math
    for a, amp in (('idle', 4), ('walk', 18)):
        anim = an['animations'].get(a)
        if not anim:
            continue
        L = float(anim.get('animation_length', 1.0))
        for bone, phase in (('left_arm', 0.0), ('right_arm', math.pi)):
            anim['bones'][bone] = {'rotation': A.wave(L, (amp, 0, 0), phase=phase)}


def extras(name, an):
    if RIG.get(name, (None,))[0] == 'scorcher_pet':
        calm_ground_arms(an)
    for a in an['animations']:
        L = A.anim_length(an, a)
        if a == 'spawn':
            continue
        if name == 'geomancer_pet':
            A.add_track(an, a, 'pebbles', 'rotation', spin(L))           # two pebbles orbit
            A.add_track(an, a, 'pebbles', 'position', A.wave(L, (0, 0.6, 0)))
        elif name == 'stormcaller_pet':
            A.add_track(an, a, 'funnel', 'rotation', spin(L, turns=2 if a in ACTIVE else 1))
            A.add_track(an, a, 'storm_clouds', 'position', A.wave(L, (0, 0.8, 0)))
        elif name == 'cryomancer_pet':
            amp = 18 if a in ACTIVE else 10
            A.add_track(an, a, 'scarf', 'rotation', A.wave(L, (0, amp, amp / 2)))
            A.add_track(an, a, 'scarf_end', 'rotation', A.wave(L, (0, amp * 1.2, 0), phase=1.1))
            if a in ('skill', 'long_cast', 'continuous'):
                A.add_track(an, a, 'crown', 'rotation', A.wave(L, (0, 0, 8)))  # crown tilts during cold casts
        elif name == 'seraph_pet':
            amp = 25 if a in ACTIVE else 14
            A.add_track(an, a, 'left_wing', 'rotation', A.wave(L * (0.5 if a in LOOPING else 1), (0, amp, 0)))
            A.add_track(an, a, 'right_wing', 'rotation', A.wave(L * (0.5 if a in LOOPING else 1), (0, -amp, 0)))
            A.add_track(an, a, 'halo', 'position', A.wave(L, (0, 0.5, 0)))
        elif name == 'soulbinder_pet' and a in ('skill', 'long_cast', 'continuous'):
            A.add_track(an, a, 'left_weapon', 'rotation', A.wave(L, (-25, 0, 0)))  # lantern swings forward
        elif name == 'blightweaver_pet' and a in ('skill', 'long_cast', 'continuous'):
            A.add_track(an, a, 'cap', 'rotation', A.wave(L, (6, 0, 4)))
        if name == 'seraph_pet' and a == 'sleep':
            A.add_track(an, a, 'left_wing', 'rotation', {'0': {'vector': [0, 0, 0]}, str(L): {'vector': [0, 30, 0]}})
            A.add_track(an, a, 'right_wing', 'rotation', {'0': {'vector': [0, 0, 0]}, str(L): {'vector': [0, -30, 0]}})


os.makedirs(f"{ASSETS}/animations", exist_ok=True)
models = {}
for name, builder in roster.ALL.items():
    m = builder()
    if name in HATS:
        m.hat(*HATS[name])
    m = m.save(ASSETS)
    models[name] = m
    if name == 'runekeeper_effigy':
        A.save({'format_version': '1.8.0', 'animations': {'idle': {'loop': True, 'animation_length': 1, 'bones': {}}}},
               f"{ASSETS}/animations/{name}.animation.json")
        continue
    ref_name, keep = RIG[name]
    an = A.adapt(A.load(f"{REF}/{ref_name}.animation.json"), ref_name, name, keep_bones=keep)
    extras(name, an)
    A.save(an, f"{ASSETS}/animations/{name}.animation.json")
    print('built', name, sum(len(b.cubes) for b in m.bones if b.name != 'hitbox'), 'cubes', len(m.bones), 'bones')

if PREVIEW:
    tints = {
        'geomancer_pet': [('default', {}), ('Dripstone Caves', {'armor': '#7A5A3C', 'crystal': '#FFB000'}), ('Badlands', {'armor': '#B5603D', 'crystal': '#C0392B'})],
        'riftwalker_pet': [('default', {}), ('End Barrens', {'arcs': '#9B59FF'}), ('Small End Islands', {'arcs': '#F2F2FF'})],
        'stormcaller_pet': [('default', {}), ('Beach', {'torso': '#1F2E5A', 'cloud_mantle': '#1F2E5A'}), ('Snowy Beach', {'torso': '#A8D8F0', 'cloud_mantle': '#A8D8F0'}), ('Stony Shore', {'torso': '#5E6B78', 'cloud_mantle': '#5E6B78'})],
        'blightweaver_pet': [('default', {}), ('Swamp', {'vines': '#4F7A3A', 'mushrooms': '#B3302A'}), ('Mangrove Swamp', {'vines': '#6B4A2E', 'mushrooms': '#E0782A'}), ('Dark Forest', {'vines': '#2E5A2A', 'mushrooms': '#5C4129'})],
        'runekeeper_pet': [('default', {}), ('Snowy Taiga', {'rune_glow': '#3FE0E0'}), ('Jungle', {'rune_glow': '#4CD964'}), ('Birch Forest', {'rune_glow': '#F5F5F5'})],
        'seraph_pet': [('default', {}), ('Meadow', {'robe': '#E8C15A', 'wings': '#FFFFFF'}), ('Cherry Grove', {'robe': '#F4A7C8', 'wings': '#E8C15A'})],
    }
    manifest = {}
    for name, m in models.items():
        variants = tints.get(name, [('default', {})])
        files = []
        for label, t in variants:
            p = f"{PREVIEW}/{name}__{label.replace(' ', '_')}.png"
            m.composite(t).save(p)
            files.append((label, p))
        manifest[name] = files
    with open(f"{PREVIEW}/manifest.json", 'w') as f:
        json.dump(manifest, f, indent=1)
print('done')
