"""The remaining 11 familiars. Each builder follows its written appearance description in new_familiars_final1.md.
Rigs reuse Alshanex's bone layouts so his animation sets fit:
  ground  (Scorcher):  body, left_leg, right_leg, left_arm, right_arm, left_weapon, tag_name, hitbox
  flying  (Lightning Mage): body, left_arm, right_arm, tag_name, hitbox
  flying-melee (Dragoon): body, left_leg, right_leg, left_arm, left_weapon, right_arm, tag_name, hitbox
"""
import random
from famgen import (Model, shaded, combine, hexrgb, shade, mix, glow_put, face_opening, lines, on_faces)

# Ground rig pivots (Scorcher / Frostling layout)
G_BODY = (0, 6.5, -0.5)
G_LLEG, G_RLEG = (2.975, 3, -0.125), (-2.975, 3, -0.125)
G_LARM, G_RARM = (4.1, 7.3, -0.1), (-3.85, 7.3, -0.1)


def ground_bones(m, tag_y=13, hitbox_h=13):
    m.bone('body', pivot=G_BODY)
    m.bone('left_leg', parent='body', pivot=G_LLEG)
    m.bone('right_leg', parent='body', pivot=G_RLEG)
    m.bone('left_arm', parent='body', pivot=G_LARM)
    m.bone('left_weapon', parent='left_arm', pivot=(5.5, 5.5, 0.4))
    m.bone('right_arm', parent='body', pivot=G_RARM)
    m.bone('tag_name', parent='body', pivot=(0, tag_y, -0.1))
    m.bone('hitbox', pivot=(0, 6.5, 0))
    m.cube('hitbox', (-5, 0, -5), (10, hitbox_h, 10), None)


def speckle(color, every=5, layer=None, seed=0, faces=('north', 'south', 'east', 'west', 'up')):
    col = hexrgb(color)

    def paint(f):
        if f.name not in faces:
            return
        rnd = random.Random(hash((seed, f.u, f.v, f.name)))
        for y in range(f.h):
            for x in range(f.w):
                if rnd.randrange(every) == 0:
                    f.put(x, y, col, layer)
    return paint


def outline_band(face_names, row_from_bottom, color, layer=None):
    col = hexrgb(color)

    def paint(f):
        if f.name in face_names and f.h > row_from_bottom:
            for x in range(f.w):
                f.put(x, f.h - 1 - row_from_bottom, col, layer)
    return paint


# =====================================================================================================
# 2. Geomancer - broad, low stone-armored mage; layered square pauldrons; squat legs; heavy crystal staff;
#    two small floating pebbles. Limestone + ochre with amber crystal. Layers: armor(0) crystal(1) eyes(2)
# =====================================================================================================
def geomancer():
    LIME, OCHRE, STONE, FACE, AMBER, EYE = '#CDBB94', '#B98A45', '#8D8270', '#2B2620', '#FFB000', '#FFD27A'
    m = Model('geomancer_pet')
    ground_bones(m, tag_y=14)
    armor = lambda s: combine(shaded(LIME, layer='armor', seed=s), outline_band(('north', 'south', 'east', 'west'), 0, OCHRE, 'armor'))
    m.cube('body', (-5, 3, -4.5), (10, 8, 9),
           face_opening(armor(1), (2, 2, 7, 5), FACE, [(3, 3), (6, 3)], EYE, clear_layer='armor'), layer='armor')
    m.cube('body', (-5.5, 10, -5), (11, 2, 10), shaded(OCHRE, layer='armor', seed=2), layer='armor')  # helm ridge
    m.cube('body', (-5.5, 3, -5), (11, 2, 10), shaded(OCHRE, layer='armor', seed=3, top=0.95), layer='armor')  # belt
    # layered square pauldrons
    for side in (1, -1):
        x = 4.5 if side > 0 else -8.5
        m.cube('body', (x, 8, -3.5), (4, 3, 7), shaded(LIME, layer='armor', seed=4), layer='armor',
               rotation=[0, 0, -12 * side], pivot=(5 * side, 9, 0))
        m.cube('body', (x + (0.5 if side > 0 else 0.5), 10.5, -3), (3, 2, 6), shaded(OCHRE, layer='armor', seed=5),
               layer='armor', rotation=[0, 0, -12 * side], pivot=(5 * side, 9, 0))
    m.cube('left_leg', (1, 0, -2), (4, 3, 4), shaded(STONE, seed=6))
    m.cube('right_leg', (-5, 0, -2), (4, 3, 4), shaded(STONE, seed=7))
    m.cube('left_arm', (4, 4, -1.5), (3, 4, 3), shaded(STONE, seed=8))
    m.cube('right_arm', (-7, 4, -1.5), (3, 4, 3), shaded(STONE, seed=9))
    # crystal staff: planted vertical shaft with an amber crystal head
    m.cube('left_weapon', (5, -1, -1), (1.5, 14, 1.5), shaded('#6E5A3C', seed=10))
    m.cube('left_weapon', (4.25, 12, -1.75), (3, 4, 3), shaded(AMBER, layer='crystal', seed=11, noise=0.1), layer='crystal')
    m.cube('left_weapon', (4.75, 15.5, -1.25), (2, 3, 2), shaded(AMBER, layer='crystal', seed=12), layer='crystal',
           rotation=[0, 45, 0], pivot=(5.75, 15.5, -0.25))
    # two floating pebbles orbiting
    m.bone('pebbles', parent='body', pivot=(0, 8, 0))
    m.cube('pebbles', (7.5, 9, 1), (2, 2, 2), shaded(STONE, seed=13))
    m.cube('pebbles', (-9, 6, -2), (2, 2, 2), shaded('#A3967E', seed=14))
    for l in ('armor', 'crystal', 'eyes'):
        m.layer(l)
    return m


# =====================================================================================================
# 3. Riftwalker - narrow forward-leaning hooded duelist; deep black face opening; two violet eyes; short split
#    cloak; angular lightning blade on each forearm; floating pointed feet; segmented electric accents.
#    Layers: arcs(0) eyes(1). Flying-melee (Dragoon) rig.
# =====================================================================================================
def riftwalker():
    HOOD, CLOAK, BODY, VOID, ARC, EYE = '#2E2A3D', '#3B3552', '#26222F', '#07060A', '#B48CFF', '#C9A0FF'
    m = Model('riftwalker_pet')
    m.bone('body', pivot=(0, 6.8, -0.2), rotation=[10, 0, 0])
    m.bone('left_leg', parent='body', pivot=(2, 3, -0.1))
    m.bone('right_leg', parent='body', pivot=(-2, 3, -0.1))
    m.bone('left_arm', parent='body', pivot=(3.5, 8, -0.1))
    m.bone('left_weapon', parent='left_arm', pivot=(5, 6, 0))
    m.bone('right_arm', parent='body', pivot=(-3.5, 8, -0.1))
    m.bone('tag_name', parent='body', pivot=(0, 16, -0.1))
    m.bone('hitbox', pivot=(0, 6.5, 0))
    m.cube('hitbox', (-5, 0, -5), (10, 14, 10), None)

    def arc_segments(f):
        # segmented accents: every other pixel along the face center line
        if f.name in ('east', 'west', 'north', 'south') and f.h >= 3:
            mx = f.w // 2
            for y in range(0, f.h, 2):
                f.put(mx, y, hexrgb(ARC), 'arcs')

    hood = shaded(HOOD, seed=1)
    m.cube('body', (-3.5, 5, -3.5), (7, 8, 7), face_opening(hood, (1, 1, 5, 6), VOID, [(2, 3), (4, 3)], EYE, eye_h=1))
    # pointed hood tip sweeping back -> arrowhead silhouette
    m.cube('body', (-2, 12, -1), (4, 3, 4), shaded(HOOD, seed=2), rotation=[-30, 0, 0], pivot=(0, 12, 1))
    m.cube('body', (-1, 14, 1), (2, 2, 3), shaded(HOOD, seed=3), rotation=[-45, 0, 0], pivot=(0, 14, 2))
    m.cube('body', (-2.5, 2, -2), (5, 3, 4), combine(shaded(BODY, seed=4), arc_segments))
    # short split cloak (two panels)
    for side in (1, -1):
        x0 = 0.3 if side > 0 else -4.3
        m.cube('body', (x0, 1, 3.6), (4, 9, 0), shaded(CLOAK, seed=5 + side), rotation=[18, 12 * side, 0],
               pivot=(2 * side, 10, 3.6))
    # floating pointed feet
    for bone, x in (('left_leg', 1), ('right_leg', -3)):
        m.cube(bone, (x, 1, -1), (2, 2, 2), combine(shaded(BODY, seed=7), arc_segments))
        m.cube(bone, (x + 0.5, -1, -0.5), (1, 2, 1), shaded(BODY, seed=8))
    # arms with an angular lightning blade along each forearm
    m.cube('left_arm', (3.5, 4, -1), (2, 4, 2), combine(shaded(BODY, seed=9), arc_segments))
    m.cube('right_arm', (-5.5, 4, -1), (2, 4, 2), combine(shaded(BODY, seed=10), arc_segments))

    def blade(seed):
        def paint(f):
            rnd = random.Random(seed)
            for y in range(f.h):
                for x in range(f.w):
                    zig = (x + (y % 2)) % 3 == 0
                    c = hexrgb('#F2E9FF') if zig else shade(hexrgb(ARC), 1 + rnd.uniform(-0.08, 0.08))
                    f.put(x, y, c, 'arcs')
        return paint
    m.cube('left_weapon', (5.5, 4, -7), (0, 3, 9), blade(11), layer='arcs', rotation=[0, 0, -10], pivot=(5.5, 5.5, 0))
    m.cube('left_weapon', (5.5, 5, -9), (0, 1, 2), blade(12), layer='arcs', rotation=[0, 0, -10], pivot=(5.5, 5.5, 0))
    m.cube('right_arm', (-5.5, 4, -7), (0, 3, 9), blade(13), layer='arcs', rotation=[0, 0, 10], pivot=(-5.5, 5.5, 0))
    m.cube('right_arm', (-5.5, 5, -9), (0, 1, 2), blade(14), layer='arcs', rotation=[0, 0, 10], pivot=(-5.5, 5.5, 0))
    m.layer('arcs'); m.layer('eyes')
    return m


# =====================================================================================================
# 4. Inquisitor - stout ivory paladin; closed square helmet; gold sunburst crest; short split tabard;
#    one broad flaming sword; heavy gauntlet on the other arm. Default palette ivory/gold. Layer: eyes(0)
# =====================================================================================================
def inquisitor():
    IVORY, GOLD, DARK, TABARD, STEEL = '#EDE6D3', '#D9A93A', '#1C1A1F', '#C98A2B', '#BDB6A3'
    m = Model('inquisitor_pet')
    ground_bones(m, tag_y=15)
    helm_base = combine(shaded(IVORY, seed=1), outline_band(('north', 'south', 'east', 'west'), 0, GOLD),
                        lines(('north',), lambda f: [(f.w // 2, y) for y in range(0, 3)], GOLD))
    # visor slit with eyes glinting through
    m.cube('body', (-4.5, 3, -4.5), (9, 9, 9),
           face_opening(helm_base, (1, 3, 7, 4), DARK, [(3, 3), (5, 3)], '#FFE7A8', eye_h=1, shadow_top=False))
    # gold sunburst crest on top (vertical fan + rays)
    def sunburst(f):
        if f.name in ('east', 'west'):
            cx, cy = f.w // 2, f.h - 1
            for y in range(f.h):
                for x in range(f.w):
                    dx, dy = x - cx, cy - y
                    ray = (abs(dx) == dy) or dx == 0 or dy <= 1
                    if ray and dx * dx + dy * dy <= (f.h) ** 2:
                        f.put(x, y, hexrgb(GOLD) if (x + y) % 2 else shade(hexrgb(GOLD), 1.15))
        else:
            f.fill(hexrgb(GOLD))
    m.cube('body', (0, 12, -4), (0, 5, 8), sunburst)
    m.cube('body', (-1, 12, -1), (2, 1, 2), shaded(GOLD, seed=2))
    # short split tabard (front + back)
    for side in (1, -1):
        x0 = 0.25 if side > 0 else -3.75
        m.cube('body', (x0, 0.5, -4.8), (3.5, 5, 0), combine(shaded(TABARD, seed=3), outline_band(('north', 'south'), 0, GOLD)))
        m.cube('body', (x0, 0.5, 4.8), (3.5, 5, 0), shaded(TABARD, seed=4))
    m.cube('left_leg', (1.5, 0, -1.5), (3, 3, 3), shaded(STEEL, seed=5))
    m.cube('right_leg', (-4.5, 0, -1.5), (3, 3, 3), shaded(STEEL, seed=6))
    # heavy gauntlet (right) / sword arm (left)
    m.cube('right_arm', (-8, 3, -2), (4, 5, 4), combine(shaded(IVORY, seed=7), outline_band(('north', 'south', 'east', 'west'), 1, GOLD)))
    m.cube('left_arm', (4, 4, -1.5), (3, 4, 3), shaded(IVORY, seed=8))

    def flame_blade(f):
        rnd = random.Random(9)
        for y in range(f.h):
            for x in range(f.w):
                t = y / max(1, f.h - 1)
                c = mix(hexrgb('#FFF4C2'), hexrgb('#FF7A1A'), t if f.name in ('east', 'west') else 0.3)
                if rnd.random() < 0.12:
                    c = hexrgb('#FFD45A')
                glow_put(f, x, y, c)
    m.cube('left_weapon', (5.25, 3, -13), (1, 3, 10), flame_blade)  # broad blade pointing forward
    m.cube('left_weapon', (4.75, 2.5, -3.5), (2, 4, 1), shaded(GOLD, seed=10))  # crossguard
    m.cube('left_weapon', (5.25, 3.5, -2.5), (1, 2, 3), shaded('#6B4A2B', seed=11))  # grip
    m.layer('eyes')
    return m


# =====================================================================================================
# 5. Stormcaller - wide flattened cloud mantle over a navy torso; lower body tapers into a twisting storm
#    funnel; small forked lightning crest and miniature storm clouds above a flat square head.
#    Silver edges, pale-blue sparks. Layers: torso(0) cloud_mantle(1) eyes(2). Flying rig.
# =====================================================================================================
def stormcaller():
    NAVY, CLOUD, SILVER, FUNNEL, FACE, SPARK, DARKCLOUD = '#1F2E5A', '#D9DEE8', '#C7CED9', '#7D8796', '#10131C', '#A8E4FF', '#59606E'
    m = Model('stormcaller_pet')
    m.bone('body', pivot=(0, 5, 0))
    navy = lambda s: combine(shaded(NAVY, layer='torso', seed=s), outline_band(('north', 'south', 'east', 'west'), 0, SILVER, 'torso'))
    # flat, square head
    m.cube('body', (-4, 9, -4), (8, 5, 8), face_opening(navy(1), (1, 1, 6, 3), FACE, [(2, 2), (5, 2)], SPARK, clear_layer='torso', eye_h=1), layer='torso')
    # wide flattened cloud mantle
    def cloud(s):
        def paint(f):
            rnd = random.Random(s)
            for y in range(f.h):
                for x in range(f.w):
                    c = shade(hexrgb(CLOUD), (1.08 if f.name == 'up' else 0.92) + rnd.uniform(-0.06, 0.06))
                    if f.name not in ('up', 'down') and y == f.h - 1:
                        c = hexrgb(SILVER)
                    f.put(x, y, c, 'cloud_mantle')
        return paint
    m.cube('body', (-7, 6.5, -5.5), (14, 3, 11), cloud(2), layer='cloud_mantle')
    m.cube('body', (-8.5, 7, -3), (3, 3, 6), cloud(3), layer='cloud_mantle')
    m.cube('body', (5.5, 7, -2), (3, 3, 6), cloud(4), layer='cloud_mantle')
    m.cube('body', (-3, 3.5, -3), (6, 3, 6), navy(5), layer='torso')
    # twisting funnel (own bone so it can spin)
    m.bone('funnel', parent='body', pivot=(0, 3.5, 0))
    for i, (w, y, r) in enumerate(((4, 1.5, 0), (3, -0.5, 20), (2, -2.5, 40), (1, -4.5, 60))):
        m.cube('funnel', (-w / 2, y, -w / 2), (w, 2, w),
               combine(shaded(FUNNEL, seed=10 + i), lines(('north', 'east', 'south', 'west'), lambda f: [(x, 0) for x in range(f.w) if (x + i) % 2 == 0], SILVER)),
               rotation=[0, r, 0], pivot=(0, y, 0))
    # forked lightning crest
    def bolt(f):
        if f.name in ('east', 'west'):
            pts = [(1, 0), (1, 1), (2, 1), (2, 2), (1, 2), (1, 3), (0, 3), (2, 3)]
            for x, y in pts:
                if x < f.w and y < f.h:
                    glow_put(f, x, y, hexrgb(SPARK))
    m.cube('body', (0, 14, -1.5), (0, 4, 3), bolt)
    # miniature hovering storm clouds
    m.bone('storm_clouds', parent='body', pivot=(0, 18, 0))
    m.cube('storm_clouds', (-7, 16, -1), (4, 2, 3), combine(shaded(DARKCLOUD, seed=20), speckle(SPARK, 9, seed=21, faces=('down',))))
    m.cube('storm_clouds', (3.5, 17, 0), (3, 2, 3), combine(shaded(DARKCLOUD, seed=22), speckle(SPARK, 9, seed=23, faces=('down',))))
    m.bone('left_arm', parent='body', pivot=(4, 6, 0))
    m.cube('left_arm', (4, 3.5, -1), (2, 3, 2), navy(30), layer='torso')
    m.bone('right_arm', parent='body', pivot=(-4, 6, 0))
    m.cube('right_arm', (-6, 3.5, -1), (2, 3, 2), navy(31), layer='torso')
    m.bone('tag_name', parent='body', pivot=(0, 22, 0))
    m.bone('hitbox', pivot=(0, 9, 0))
    m.cube('hitbox', (-5.5, -5, -5.5), (11, 24, 11), None)
    for l in ('torso', 'cloud_mantle', 'eyes'):
        m.layer(l)
    return m


# =====================================================================================================
# 6. Volcanist - squat obsidian furnace-golem; oversized blocky forearms; glowing rectangular magma core in
#    the chest; short heavy legs; jagged black shoulder blocks; short heavy stone hammer.
#    Orange cracks, basalt texture. Default palette. Layer: eyes(0) + glowmask.
# =====================================================================================================
def volcanist():
    OBS, BASALT, MAGMA, CORE = '#1E1A24', '#3A3540', '#FF7A1A', '#FFD45A'

    def obsidian(seed, cracks=True):
        def paint(f):
            shaded(OBS if seed % 2 else BASALT, seed=seed, noise=0.12)(f)
            if cracks and f.name in ('north', 'south', 'east', 'west', 'up'):
                rnd = random.Random(seed * 7 + len(f.name))
                x, y = rnd.randrange(max(1, f.w)), 0
                while y < f.h:
                    glow_put(f, x, y, hexrgb(MAGMA) if rnd.random() < 0.8 else hexrgb(CORE))
                    y += 1
                    x = max(0, min(f.w - 1, x + rnd.choice((-1, 0, 1))))
        return paint

    def chest(f):
        obsidian(1)(f)
        if f.name == 'north':
            for y in range(2, 6):
                for x in range(3, f.w - 3):
                    edge = y in (2, 5) or x in (3, f.w - 4)
                    glow_put(f, x, y, hexrgb(MAGMA) if edge else hexrgb(CORE))
    m = Model('volcanist_pet')
    ground_bones(m, tag_y=14)
    m.cube('body', (-5, 3, -4), (10, 8, 8), chest)
    m.cube('body', (-3, 10.5, -3.5), (6, 3, 5), face_opening(obsidian(2, cracks=False), (1, 1, 4, 1), '#120E14', [(1, 1), (4, 1)], '#FFB347', eye_h=1, shadow_top=False))
    # jagged shoulder blocks
    for side in (1, -1):
        x = 4 if side > 0 else -8
        m.cube('body', (x, 8, -3), (4, 4, 5), obsidian(3 + side), rotation=[0, 0, -15 * side], pivot=(5 * side, 9, 0))
        m.cube('body', (x + 1, 11, -1.5), (2, 3, 2), obsidian(5 + side, cracks=False), rotation=[10, 0, -30 * side], pivot=(5 * side, 11, 0))
    m.cube('left_leg', (1, 0, -2), (4, 3, 4), obsidian(7))
    m.cube('right_leg', (-5, 0, -2), (4, 3, 4), obsidian(8))
    # oversized blocky forearms
    m.cube('left_arm', (4.5, 5, -1.5), (3, 3, 3), obsidian(9, cracks=False))
    m.cube('left_arm', (4, 0.5, -2.5), (5, 5, 5), obsidian(10))
    m.cube('right_arm', (-7.5, 5, -1.5), (3, 3, 3), obsidian(11, cracks=False))
    m.cube('right_arm', (-9, 0.5, -2.5), (5, 5, 5), obsidian(12))
    # short heavy stone hammer
    m.cube('left_weapon', (6, 1.5, -6), (1.5, 1.5, 5), shaded('#4A3B2E', seed=13))
    m.cube('left_weapon', (4.75, 0, -10), (4, 4, 4), obsidian(14))
    m.layer('eyes')
    return m


# =====================================================================================================
# 7. Blightweaver - hunched woodland creature; asymmetric mushroom cap head; two short root legs; thorny vine
#    arms; one enlarged fungus-covered shoulder. Dark bark, muted moss, irregular caps, sickly luminous spots.
#    Layers: vines(0) mushrooms(1) eyes(2). Glowmask: luminous spots.
# =====================================================================================================
def blightweaver():
    BARK, MOSS, VINE, CAP, SPOT, FACE, EYE = '#3B2E22', '#5E6B3A', '#4F7A3A', '#B3302A', '#D8F27A', '#16110C', '#E3F58A'
    m = Model('blightweaver_pet')
    ground_bones(m, tag_y=15)
    m.by_name['body'].rotation = [12, 0, 0]  # hunched

    def bark(seed):
        return combine(shaded(BARK, seed=seed, noise=0.12),
                       lines(('north', 'south', 'east', 'west'), lambda f: [(x, y) for x in range(1, f.w, 3) for y in range(f.h) if (y + x) % 4 == 0], shade(hexrgb(BARK), 0.7)),
                       speckle(MOSS, 6, seed=seed + 50, faces=('up', 'east', 'west', 'south')))

    m.cube('body', (-4, 3, -3.5), (8, 7, 7), face_opening(bark(1), (1, 1, 6, 3), FACE, [(2, 2), (5, 2)], EYE, eye_h=1))

    def cap(seed):
        def paint(f):
            shaded(CAP, layer='mushrooms', seed=seed, top=1.1)(f)
            if f.name in ('up', 'north', 'east', 'west', 'south'):
                rnd = random.Random(seed)
                for _ in range(max(1, f.w * f.h // 10)):
                    x, y = rnd.randrange(f.w), rnd.randrange(f.h)
                    f.put(x, y, (0, 0, 0, 0), 'mushrooms')
                    glow_put(f, x, y, hexrgb(SPOT))
        return paint
    # asymmetric cap: big tilted lobe + smaller offset lobe
    m.bone('cap', parent='body', pivot=(0, 10, 0), rotation=[0, 0, 10])
    m.cube('cap', (-6.5, 10, -5), (12, 3, 10), cap(2), layer='mushrooms')
    m.cube('cap', (-4, 13, -3.5), (7, 2, 7), cap(3), layer='mushrooms')
    m.cube('cap', (-1, 15, -1.5), (3, 1, 3), cap(4), layer='mushrooms')
    # enlarged fungus-covered shoulder (right side)
    m.cube('body', (-8, 6, -3), (4, 4, 5), combine(shaded(MOSS, seed=5), speckle('#7A8A4A', 4, seed=6)))
    m.cube('body', (-8.5, 9.5, -2), (3, 1, 3), cap(7), layer='mushrooms')
    m.cube('body', (-6, 9.8, 0), (2, 1, 2), cap(8), layer='mushrooms')
    m.cube('body', (-9, 7.5, 1), (1, 2, 2), cap(9), layer='mushrooms')
    # thorny vine arms
    def vine(seed):
        return combine(shaded(VINE, layer='vines', seed=seed), lines(('north', 'east', 'west', 'south'), lambda f: [(0 if y % 2 else f.w - 1, y) for y in range(0, f.h, 2)], shade(hexrgb(VINE), 0.65), 'vines'))
    m.cube('left_arm', (4, 1, -1), (2, 7, 2), vine(10), layer='vines', rotation=[0, 0, -10], pivot=(4.5, 7.5, 0))
    m.cube('left_arm', (6, 3, -0.5), (1, 1, 1), shaded('#C9B98A', seed=11))
    m.cube('left_arm', (3.5, 2, -0.5), (1, 1, 1), shaded('#C9B98A', seed=12))
    m.cube('right_arm', (-6, 2, -1), (2, 5, 2), vine(13), layer='vines', rotation=[0, 0, 10], pivot=(-4.5, 7, 0))
    m.cube('right_arm', (-7, 4, -0.5), (1, 1, 1), shaded('#C9B98A', seed=14))
    # short root legs with splayed roots
    for bone, x in (('left_leg', 1.5), ('right_leg', -4)):
        m.cube(bone, (x, 0.5, -1), (2.5, 3, 2.5), bark(15))
        m.cube(bone, (x - 0.5, 0, -2), (3.5, 1, 1), shaded(BARK, seed=16))
    for l in ('vines', 'mushrooms', 'eyes'):
        m.layer(l)
    return m


# =====================================================================================================
# 8. Cryomancer - tall narrow floating mage, white robe; crown of three stepped icicles; icy mask with blue
#    eye slits; angular cloak fanning down into three frozen tips; short flowing ice-blue scarf to one side.
#    Default palette. Layer: eyes(0). Flying rig.
# =====================================================================================================
def cryomancer():
    WHITE, MASK, ICE, SCARF, SLIT, EYE = '#EEF3F7', '#CFE6F2', '#BFE7F7', '#7FC8E8', '#2A4A63', '#5FC8FF'
    m = Model('cryomancer_pet')
    m.bone('body', pivot=(0, 5, 0))

    def head(f):
        shaded(WHITE, seed=1)(f)
        if f.name == 'north':
            for y in range(1, 6):
                for x in range(1, f.w - 1):
                    f.put(x, y, shade(hexrgb(MASK), 1.0 - 0.03 * y))
            for x in (1, 2, f.w - 3, f.w - 2):
                f.put(x, 3, hexrgb(SLIT))
            f.put(2, 3, hexrgb(EYE), 'eyes')
            f.put(f.w - 3, 3, hexrgb(EYE), 'eyes')
    m.cube('body', (-3.5, 5, -3.5), (7, 8, 7), head)
    m.cube('body', (-3, 2, -3), (6, 3, 6), shaded(WHITE, seed=2))
    m.cube('body', (-2, 0, -2), (4, 2, 4), shaded(WHITE, seed=3))
    m.cube('body', (-1, -2, -1), (2, 2, 2), shaded(WHITE, seed=4))
    # crown: three stepped icicles, center tallest
    m.bone('crown', parent='body', pivot=(0, 13, 0))
    for x, h in ((-2.75, 3), (-0.75, 5), (1.25, 3)):
        m.cube('crown', (x, 13, -2), (1.5, h, 1.5), shaded(ICE, seed=int(h * 10 + x), noise=0.1, top=1.2))
    # angular cloak fanning down into three frozen tips
    m.cube('body', (-4.5, 1, 3.5), (9, 10, 1), shaded(WHITE, seed=5), rotation=[5, 0, 0], pivot=(0, 11, 3.5))
    for x, y in ((-4.5, -1.5), (-1.25, -2.5), (2, -1.5)):
        m.cube('body', (x, y, 3.6), (2.5, 3, 1), shaded(ICE, seed=int(x * 3), top=1.2), rotation=[5, 0, 0], pivot=(0, 11, 3.5))
    # short flowing scarf curving out to one side
    m.cube('body', (-4, 4.5, -4), (8, 1.5, 8), shaded(SCARF, seed=6))
    m.bone('scarf', parent='body', pivot=(3.5, 5, -1), rotation=[0, -20, -15])
    m.cube('scarf', (3.5, 4.5, -2), (4, 1, 2), shaded(SCARF, seed=7))
    m.bone('scarf_end', parent='scarf', pivot=(7.5, 5, -1), rotation=[0, -25, -10])
    m.cube('scarf_end', (7.5, 4.5, -2), (3, 1, 2), shaded(SCARF, seed=8))
    m.bone('left_arm', parent='body', pivot=(3.5, 7, 0))
    m.cube('left_arm', (3.5, 4, -1), (2, 3, 2), shaded(WHITE, seed=9))
    m.bone('right_arm', parent='body', pivot=(-3.5, 7, 0))
    m.cube('right_arm', (-5.5, 4, -1), (2, 3, 2), shaded(WHITE, seed=10))
    m.bone('tag_name', parent='body', pivot=(0, 22, 0))
    m.bone('hitbox', pivot=(0, 9, 0))
    m.cube('hitbox', (-5.5, -3, -5.5), (11, 23, 11), None)
    m.layer('eyes')
    return m


# =====================================================================================================
# 9. Soulbinder - tall solemn mage; angular black funerary hood; long split robe; oversized caged lantern
#    with a crimson soul; one hand raised in a binding gesture. Dark purple fabric, copper accents.
#    Default palette. Layer: eyes(0) + glowmask (soul).
# =====================================================================================================
def soulbinder():
    HOOD, ROBE, COPPER, VOID, SOUL, EYE = '#1A1620', '#3D2A4A', '#B0693A', '#050407', '#FF2E4D', '#FF8A9A'
    m = Model('soulbinder_pet')
    ground_bones(m, tag_y=18, hitbox_h=16)
    m.cube('body', (-4, 8, -4), (8, 8, 8), face_opening(shaded(HOOD, seed=1), (1, 1, 6, 6), VOID, [(2, 3), (5, 3)], EYE, eye_h=1))
    m.cube('body', (-2.5, 15, -2.5), (5, 3, 5), shaded(HOOD, seed=2), rotation=[-20, 0, 0], pivot=(0, 15, 0))  # angular peak
    m.cube('body', (-1, 17, -0.5), (2, 2, 2), shaded(HOOD, seed=3), rotation=[-35, 0, 0], pivot=(0, 17, 0))
    robe = combine(shaded(ROBE, seed=4), outline_band(('north', 'south', 'east', 'west'), 0, COPPER),
                   lines(('north',), lambda f: [(f.w // 2, y) for y in range(2, f.h)], '#1A1620'))  # split at the front
    m.cube('body', (-4.5, 1, -4), (9, 7, 8), robe)
    m.cube('body', (-2, 6.5, -4.3), (4, 1.5, 0.5), shaded(COPPER, seed=5))  # copper clasp band
    m.cube('left_leg', (1.5, 0, -1.5), (3, 1, 3), shaded(HOOD, seed=6))
    m.cube('right_leg', (-4.5, 0, -1.5), (3, 1, 3), shaded(HOOD, seed=7))
    m.cube('left_arm', (4, 4, -1.5), (3, 4, 3), shaded(ROBE, seed=8))
    # raised right hand (binding gesture)
    m.by_name['right_arm'].rotation = [0, 0, 120]
    m.cube('right_arm', (-7, 4, -1.5), (3, 4, 3), shaded(ROBE, seed=9))
    m.cube('right_arm', (-6.5, 3, -1), (2, 1, 2), shaded('#C9B9D6', seed=10))
    # oversized caged lantern (left hand)
    def cage(f):
        for y in range(f.h):
            for x in range(f.w):
                bar = x in (0, f.w - 1) or y in (0, f.h - 1) or x == f.w // 2
                if bar:
                    f.put(x, y, shade(hexrgb(COPPER), 0.9 + 0.2 * ((x + y) % 2)))
    def soul(f):
        rnd = random.Random(11)
        for y in range(f.h):
            for x in range(f.w):
                glow_put(f, x, y, mix(hexrgb('#FFC2CC'), hexrgb(SOUL), rnd.uniform(0.4, 1.0)))
    m.cube('left_weapon', (4, -4, -3), (5, 7, 5), cage)
    m.cube('left_weapon', (5, -3, -2), (3, 4, 3), soul)
    m.cube('left_weapon', (4.5, 3, -2.5), (4, 1, 4), shaded(COPPER, seed=12))
    m.cube('left_weapon', (6, 4, -0.5), (1, 2, 0), shaded(COPPER, seed=13))
    m.layer('eyes')
    return m


# =====================================================================================================
# 10. Runekeeper - tall rectangular walking stone tablet; carved face; detached small block hands; two sturdy
#     pedestal feet; three large runes glow down the front; chipped asymmetric back. Weathered sandstone,
#     bronze seams, tinted rune channel. Layers: rune_glow(0) eyes(1).
# =====================================================================================================
RUNES = [
    ["X...X", ".X.X.", "..X..", ".X.X.", "X...X"],
    ["XXXXX", "X....", "XXX..", "X....", "XXXXX"],
    ["..X..", ".XXX.", "X.X.X", "..X..", "..X.."],
]


def runekeeper(name='runekeeper_pet', stone='#D8C79A', seam='#9C6B32', rune='#FFB347', with_eyes=True):
    FACE = '#3A2F22'
    m = Model(name)
    ground_bones(m, tag_y=19, hitbox_h=18)

    def slab(f):
        shaded(stone, seed=1, noise=0.1)(f)
        speckle('#B8A67A', 7, seed=2)(f)
        if f.name in ('east', 'west', 'north', 'south'):
            for y in (3, 9):
                for x in range(f.w):
                    f.put(x, y, hexrgb(seam))
        if f.name == 'north':
            # carved face near the top
            for ex in (2, f.w - 4):
                for dx in (0, 1):
                    f.put(ex + dx, 1, shade(hexrgb(FACE), 1.3))
                    f.put(ex + dx, 2, hexrgb(FACE))
                    if with_eyes:
                        f.put(ex + dx, 2, hexrgb('#FFE2A8'), 'eyes')
            # three runes down the front (carved groove in base, glow in tint layer)
            for i, glyph in enumerate(RUNES):
                oy = 4 + i * 0  # placed below
            ys = [4, 10]
            for i, glyph in enumerate(RUNES[:2]):
                for gy, row in enumerate(glyph):
                    for gx, ch in enumerate(row):
                        if ch == 'X':
                            f.put(2 + gx, ys[i] + gy, hexrgb(FACE))
                            f.put(2 + gx, ys[i] + gy, hexrgb(rune), 'rune_glow')
        if f.name == 'south':
            rnd = random.Random(3)
            for _ in range(10):
                f.put(rnd.randrange(f.w), rnd.randrange(f.h), shade(hexrgb(stone), 0.7))

    def lower(f):
        shaded(stone, seed=4, noise=0.1)(f)
        if f.name == 'north':
            for gy, row in enumerate(RUNES[2]):
                for gx, ch in enumerate(row):
                    if ch == 'X':
                        f.put(2 + gx, gy, hexrgb(FACE))
                        f.put(2 + gx, gy, hexrgb(rune), 'rune_glow')
        if f.name in ('east', 'west', 'north', 'south'):
            for x in range(f.w):
                f.put(x, f.h - 1, hexrgb(seam))
    m.cube('body', (-4.5, 7, -2), (9, 15, 4), slab)
    m.cube('body', (-4.5, 3, -2), (9, 5, 4), lower)
    # chipped, asymmetric back: a raised step on one side, missing chunk on the other
    m.cube('body', (-4.5, 20, 0), (5, 3, 2), shaded(stone, seed=5))
    m.cube('body', (1, 13, 2), (3, 6, 1), shaded(shade(hexrgb(stone), 0.9), seed=6))
    # bronze seam bands across the sides
    m.cube('body', (-5, 12, -2.5), (10, 1, 5), shaded(seam, seed=7))
    # sturdy pedestal feet
    for bone, x in (('left_leg', 1), ('right_leg', -5)):
        m.cube(bone, (x + 0.5, 1, -1.5), (3, 2, 3), shaded(stone, seed=8))
        m.cube(bone, (x, 0, -2), (4, 1, 4), shaded(seam, seed=9))
    # detached small block hands (floating, gap from body)
    m.cube('left_arm', (6, 6, -1.5), (3, 3, 3), shaded(stone, seed=10))
    m.cube('right_arm', (-9, 6, -1.5), (3, 3, 3), shaded(stone, seed=11))
    m.layer('rune_glow')
    if with_eyes:
        m.layer('eyes')
    return m


def runekeeper_effigy():
    """Stone Effigy: the Runekeeper's silhouette in plain grey stone (rune layer still tinted)."""
    return runekeeper('runekeeper_effigy', stone='#9A958C', seam='#6E6A63', rune='#FFB347', with_eyes=False)


# =====================================================================================================
# 11. Seraph - small hovering angel; smooth round-edged square head; two broad stepped feather wings; thin
#     segmented golden halo; short bell-shaped robe. White and warm gold, subtle blush.
#     Layers: robe(0) wings(1) eyes(2). Glowmask: halo. Flying rig.
# =====================================================================================================
def seraph():
    SKIN, ROBE, WING, GOLD, BLUSH, EYE = '#FBF5EC', '#F7F3EA', '#FFFFFF', '#E8C15A', '#F2B8B0', '#8A6A3A'
    m = Model('seraph_pet')
    m.bone('body', pivot=(0, 5, 0))

    def head(f):
        shaded(SKIN, seed=1, edge=0.95)(f)
        if f.name == 'north':
            for ex in (2, f.w - 3):
                f.put(ex, 3, hexrgb(EYE), 'eyes')
                f.put(ex, 4, shade(hexrgb(EYE), 0.85), 'eyes')
            for bx in (1, f.w - 2):
                f.put(bx, 5, hexrgb(BLUSH))
    # round-edged square head: core plus slightly inset cubes soften the corners
    m.cube('body', (-4, 6, -4), (8, 7, 8), head)
    m.cube('body', (-3.5, 12.5, -3.5), (7, 1, 7), shaded(SKIN, seed=2))
    m.cube('body', (-3.5, 5.5, -3.5), (7, 1, 7), shaded(SKIN, seed=3))
    # short bell-shaped robe
    robe = lambda s: combine(shaded(ROBE, layer='robe', seed=s), outline_band(('north', 'south', 'east', 'west'), 0, GOLD, 'robe'))
    m.cube('body', (-3, 3, -3), (6, 3, 6), robe(4), layer='robe')
    m.cube('body', (-4, 0, -4), (8, 3, 8), robe(5), layer='robe')
    # broad stepped feather wings
    def feathers(seed):
        def paint(f):
            rnd = random.Random(seed)
            for y in range(f.h):
                for x in range(f.w):
                    c = shade(hexrgb(WING), 0.95 + rnd.uniform(-0.04, 0.04))
                    if y % 3 == 2:
                        c = shade(c, 0.86)
                    f.put(x, y, c, 'wings')
        return paint
    for side, name in ((1, 'left_wing'), (-1, 'right_wing')):
        m.bone(name, parent='body', pivot=(2 * side, 10, 3), rotation=[0, -10 * side, 0])
        x0 = 2 if side > 0 else -11
        m.cube(name, (x0, 7, 3), (9, 5, 1), feathers(10 + side), layer='wings')
        m.cube(name, (x0 + (1 if side > 0 else 2), 5, 3), (6, 2, 1), feathers(12 + side), layer='wings')
        m.cube(name, (x0 + (1 if side > 0 else 5), 3, 3), (3, 2, 1), feathers(14 + side), layer='wings')
    # thin segmented golden halo (four bars with gaps)
    m.bone('halo', parent='body', pivot=(0, 16, 0))
    halo = lambda f: [glow_put(f, x, y, hexrgb(GOLD) if (x + y) % 2 else shade(hexrgb(GOLD), 1.15)) for y in range(f.h) for x in range(f.w)]
    m.cube('halo', (-3, 16, -4), (6, 0.5, 1), halo)
    m.cube('halo', (-3, 16, 3), (6, 0.5, 1), halo)
    m.cube('halo', (-4, 16, -3), (1, 0.5, 6), halo)
    m.cube('halo', (3, 16, -3), (1, 0.5, 6), halo)
    m.bone('left_arm', parent='body', pivot=(3.5, 6, 0))
    m.cube('left_arm', (3.5, 3, -1), (2, 3, 2), robe(20), layer='robe')
    m.bone('right_arm', parent='body', pivot=(-3.5, 6, 0))
    m.cube('right_arm', (-5.5, 3, -1), (2, 3, 2), robe(21), layer='robe')
    m.bone('tag_name', parent='body', pivot=(0, 21, 0))
    m.bone('hitbox', pivot=(0, 9, 0))
    m.cube('hitbox', (-5.5, -1, -5.5), (11, 20, 11), None)
    for l in ('robe', 'wings', 'eyes'):
        m.layer(l)
    return m


# =====================================================================================================
# 12. Rimeblood - pale upright mage; frost-covered crimson robes; narrow frosted face; high angular collar;
#     long red icicle fingers below short sleeves; split robe hem; crimson ice accents.
#     Default palette. Layer: eyes(0).
# =====================================================================================================
def rimeblood():
    CRIMSON, PALE, FROST, ICE, EYE = '#8E1B2C', '#E8E4EA', '#F4F8FB', '#D3324A', '#BFEFFF'
    m = Model('rimeblood_pet')
    ground_bones(m, tag_y=17, hitbox_h=15)
    robe = combine(shaded(CRIMSON, seed=1), speckle('#D9A3AE', 11, seed=2, faces=('up', 'north', 'east', 'west', 'south')),
                   lines(('north',), lambda f: [(f.w // 2, y) for y in range(3, f.h)], '#4A0E18'))  # split hem
    m.cube('body', (-4, 1, -3), (8, 8, 6), robe)

    def face(f):
        shaded(PALE, seed=3)(f)
        speckle('#FFFFFF', 6, seed=4, faces=('up',))(f)
        if f.name == 'north':
            for ex in (1, f.w - 2):
                f.put(ex, 2, hexrgb(EYE), 'eyes')
            f.put(f.w // 2, 4, shade(hexrgb(PALE), 0.8))
    m.cube('body', (-3, 9, -3), (6, 6, 6), face)  # narrow frosted head
    # high angular collar
    m.cube('body', (-4.5, 8, 3), (9, 6, 0), shaded(CRIMSON, seed=5), rotation=[-15, 0, 0], pivot=(0, 8, 3))
    m.cube('body', (4, 8, -3), (0, 5, 6), shaded(CRIMSON, seed=6), rotation=[0, 0, -15], pivot=(4, 8, 0))
    m.cube('body', (-4, 8, -3), (0, 5, 6), shaded(CRIMSON, seed=7), rotation=[0, 0, 15], pivot=(-4, 8, 0))
    # crimson ice accents on the shoulders
    m.cube('body', (3, 9, -1), (1, 2, 1), shaded(ICE, seed=8, top=1.3), rotation=[0, 0, -30], pivot=(3.5, 9, -0.5))
    m.cube('body', (-4, 9, -1), (1, 2, 1), shaded(ICE, seed=9, top=1.3), rotation=[0, 0, 30], pivot=(-3.5, 9, -0.5))
    m.cube('left_leg', (1.5, 0, -1.5), (2, 1, 2), shaded('#4A0E18', seed=10))
    m.cube('right_leg', (-3.5, 0, -1.5), (2, 1, 2), shaded('#4A0E18', seed=11))
    # sleeves end above the hands; long red icicle fingers exposed
    for bone, x, sx in (('left_arm', 4, 1), ('right_arm', -7, -1)):
        m.cube(bone, (x, 5, -1.5), (3, 4, 3), combine(shaded(CRIMSON, seed=12), speckle('#D9A3AE', 9, seed=13), outline_band(('north', 'south', 'east', 'west'), 0, FROST)))
        for i, fz in enumerate((-1, 0, 1)):
            m.cube(bone, (x + 1.25 + 0.5 * sx * (i - 1), 1.5, fz - 0.25), (0.5, 3.5, 0.5), shaded(ICE, seed=14 + i, top=1.3))
    m.layer('eyes')
    return m


ALL = {
    'geomancer_pet': geomancer, 'riftwalker_pet': riftwalker, 'inquisitor_pet': inquisitor,
    'stormcaller_pet': stormcaller, 'volcanist_pet': volcanist, 'blightweaver_pet': blightweaver,
    'cryomancer_pet': cryomancer, 'soulbinder_pet': soulbinder, 'runekeeper_pet': runekeeper,
    'runekeeper_effigy': runekeeper_effigy, 'seraph_pet': seraph, 'rimeblood_pet': rimeblood,
}
