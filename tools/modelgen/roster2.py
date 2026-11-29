"""Second batch: 16 familiars. Same rigs as roster.py (Alshanex bone layouts, so his animation sets fit):
  ground (Scorcher): body, left_leg, right_leg, left_arm, right_arm, left_weapon, tag_name, hitbox
  flying (Lightning Mage): body, left_arm, right_arm, tag_name, hitbox
  flying melee (Dragoon): body, left_leg, right_leg, left_arm, left_weapon, right_arm, tag_name, hitbox
Every model: default palette with a glowing 'eyes' layer (slot 0) plus glowmask parts, and a helmet slot.
"""
import random
from famgen import Model, shaded, combine, hexrgb, shade, mix, glow_put, face_opening, lines
from roster import ground_bones, speckle, outline_band

ALL_SIDES = ('north', 'south', 'east', 'west')


def glow_fill(color, accent=None, seed=0, every=3):
    """Fullbright material (base + glowmask), optional accent speckle."""
    def paint(f):
        rnd = random.Random(hash((seed, f.u, f.v, f.name)))
        for y in range(f.h):
            for x in range(f.w):
                c = shade(hexrgb(color), 1 + rnd.uniform(-0.08, 0.08))
                if accent and rnd.randrange(every) == 0:
                    c = hexrgb(accent)
                glow_put(f, x, y, c)
    return paint


def stars(color, every=7, seed=0):
    def paint(f):
        rnd = random.Random(hash((seed, f.u, f.v, f.name)))
        for y in range(f.h):
            for x in range(f.w):
                if rnd.randrange(every) == 0:
                    glow_put(f, x, y, hexrgb(color))
    return paint


def flying_bones(m, arm_y=6, arm_x=4, tag_y=20):
    m.bone('body', pivot=(0, 5, 0))
    m.bone('left_arm', parent='body', pivot=(arm_x, arm_y, 0))
    m.bone('right_arm', parent='body', pivot=(-arm_x, arm_y, 0))
    m.bone('tag_name', parent='body', pivot=(0, tag_y, 0))
    m.bone('hitbox', pivot=(0, 9, 0))
    m.cube('hitbox', (-5.5, -3, -5.5), (11, 22, 11), None)


def melee_bones(m, tag_y=16, lean=10):
    m.bone('body', pivot=(0, 6.8, -0.2), rotation=[lean, 0, 0])
    m.bone('left_leg', parent='body', pivot=(2, 3, -0.1))
    m.bone('right_leg', parent='body', pivot=(-2, 3, -0.1))
    m.bone('left_arm', parent='body', pivot=(3.5, 8, -0.1))
    m.bone('left_weapon', parent='left_arm', pivot=(5, 6, 0))
    m.bone('right_arm', parent='body', pivot=(-3.5, 8, -0.1))
    m.bone('tag_name', parent='body', pivot=(0, tag_y, -0.1))
    m.bone('hitbox', pivot=(0, 6.5, 0))
    m.cube('hitbox', (-5, 0, -5), (10, 14, 10), None)


def finish(m, *layers):
    for l in layers:
        m.layer(l)
    m.layer('eyes')
    return m  # the 'glow' layer only exists if something glow_put() into it (GeckoLib rejects an empty glowmask)


# ----------------------------------------------------------------------------------------------------
# 13. Tidecaller - stout frost turtle: domed glacial shell with seaweed strands, blunt head poking out the front,
#     four stubby flippers. Ice blue / sea green. Ground.
# ----------------------------------------------------------------------------------------------------
def tidecaller():
    SHELL, RIM, SKIN, WEED, FACE, EYE, ICE = '#9CCBE0', '#E8F6FF', '#5E8C86', '#2F6B48', '#203B3A', '#B8F2FF', '#D6F1FF'
    m = Model('tidecaller_pet')
    ground_bones(m, tag_y=12, hitbox_h=11)
    def shell(seed):
        return combine(shaded(SHELL, seed=seed), speckle('#C4E6F5', 4, seed=seed + 50),
                       lines(ALL_SIDES, lambda f: [(x, f.h - 1) for x in range(f.w)], RIM),
                       lines(ALL_SIDES, lambda f: [(x, y) for y in range(f.h) for x in range(f.w) if (x + 2 * y) % 7 == 0], WEED))
    m.cube('body', (-5, 3, -4.5), (10, 5, 10), shell(1))           # shell dome
    m.cube('body', (-4, 8, -3.5), (8, 2, 8), shell(2))
    m.cube('body', (-2.5, 10, -2), (5, 1, 5), shell(3))
    m.cube('body', (-5.5, 2, -5), (11, 1.5, 11), shaded(RIM, seed=4))   # plastron rim
    for i, x in enumerate((-4, -1, 2.5)):                               # seaweed strands hanging off the rim
        m.cube('body', (x, 0.5, 5), (1, 3, 0), shaded(WEED, seed=10 + i))
    m.cube('body', (-2.5, 3.5, -8), (5, 4, 4), face_opening(shaded(SKIN, seed=5), (1, 1, 3, 2), FACE, [(1, 1), (3, 1)], EYE, eye_h=1))
    m.cube('body', (-1.5, 7, -7), (3, 1, 2), shaded(ICE, seed=6))     # icy brow
    for bone, x in (('left_leg', 2.5), ('right_leg', -5.5)):
        m.cube(bone, (x, 0, 1.5), (3, 3, 3), shaded(SKIN, seed=7))
    m.cube('left_arm', (4.5, 0, -4), (3, 3, 3), shaded(SKIN, seed=8))
    m.cube('right_arm', (-7.5, 0, -4), (3, 3, 3), shaded(SKIN, seed=9))
    m.hat('body', (0, 7.5, -6), (5, 4, 4))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 14. Anchorbound - drowned diver: round brass diving helmet with a glowing porthole, heavy coat, weighted boots,
#     swings a rusted anchor. Flying melee.
# ----------------------------------------------------------------------------------------------------
def anchorbound():
    BRASS, COAT, IRON, RUST, GLASS, EYE, BOOT = '#B8873A', '#2E3B4A', '#5A5F66', '#8A4B2A', '#1A3A4A', '#7FF0E0', '#2A2A2E'
    m = Model('anchorbound_pet')
    melee_bones(m, tag_y=17)
    m.cube('body', (-3.5, 6, -3.5), (7, 7, 7), face_opening(shaded(BRASS, seed=1), (1, 1, 5, 5), GLASS, [(2, 3), (4, 3)], EYE, eye_h=1))
    m.cube('body', (-2.5, 12, -3.9), (5, 0.5, 0.5), shaded('#E0B565', seed=2))  # porthole frame, along the top edge
    m.cube('body', (-1, 13, -1), (2, 1.5, 2), shaded(BRASS, seed=3))            # valve on top
    m.cube('body', (-4, 5, -4), (8, 1.5, 8), shaded('#8C6A2C', seed=4))          # neck collar
    m.cube('body', (-3, 1.5, -2), (6, 4, 4), combine(shaded(COAT, seed=5), outline_band(ALL_SIDES, 0, '#1C252F')))
    m.cube('body', (-1, 2.5, 2), (2, 3, 1.5), shaded(IRON, seed=6))              # air tank
    for bone, x in (('left_leg', 0.5), ('right_leg', -3.5)):
        m.cube(bone, (x, 0, -1.5), (3, 2, 3), shaded(BOOT, seed=7))
    m.cube('left_arm', (3.5, 3.5, -1), (2, 4.5, 2), shaded(COAT, seed=8))
    m.cube('right_arm', (-5.5, 3.5, -1), (2, 4.5, 2), shaded(COAT, seed=9))
    rust = lambda s: combine(shaded(IRON, seed=s), speckle(RUST, 3, seed=s + 40, faces=ALL_SIDES + ('up', 'down')))
    # big anchor hanging from the left hand, flukes down (reads from the front and side)
    m.cube('left_weapon', (4, -6, -1), (2, 11, 2), rust(10))                     # shank
    m.cube('left_weapon', (1.5, 3, -0.5), (7, 1.5, 1), rust(11))                 # stock (crossbar)
    m.cube('left_weapon', (1, -6, -0.5), (8, 1.5, 1), rust(12))                  # crown
    m.cube('left_weapon', (0, -6, -0.5), (1.5, 3, 1), rust(13))                  # flukes
    m.cube('left_weapon', (8.5, -6, -0.5), (1.5, 3, 1), rust(14))
    m.cube('left_weapon', (4, 5, -0.5), (2, 2, 1), rust(15))                     # ring
    m.hat('body', (0, 6, 0), (7, 7, 7))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 15. Wellspring - water sprite: droplet-shaped head with a tiny crest, flowing tapered body, holds a glowing chalice.
#     Flying healer.
# ----------------------------------------------------------------------------------------------------
def wellspring():
    WATER, DEEP, FOAM, GOLD, EYE = '#6FD3E8', '#3E9FC2', '#E9FBFF', '#E8C15A', '#FFFFFF'
    m = Model('wellspring_pet')
    flying_bones(m, arm_y=5, tag_y=18)
    water = lambda s: combine(shaded(WATER, seed=s, noise=0.1), speckle(FOAM, 9, seed=s + 30))
    m.cube('body', (-3.5, 5, -3.5), (7, 7, 7), face_opening(water(1), (1, 2, 5, 4), DEEP, [(2, 3), (4, 3)], EYE, eye_h=1, shadow_top=False))
    m.cube('body', (-2, 12, -2), (4, 2, 4), water(2))
    m.cube('body', (-1, 14, -1), (2, 2, 2), water(3))                    # droplet tip
    m.cube('body', (-3, 1, -3), (6, 4, 6), water(4))
    m.cube('body', (-2, -1.5, -2), (4, 2.5, 4), water(5))
    m.cube('body', (-1, -3.5, -1), (2, 2, 2), shaded(DEEP, seed=6))
    m.cube('body', (-4, 4, -4), (8, 1, 8), shaded(FOAM, seed=7))          # foam ring
    m.cube('left_arm', (4, 2.5, -1), (2, 3, 2), water(8))
    m.cube('right_arm', (-6, 2.5, -1), (2, 3, 2), water(9))
    m.cube('left_arm', (4, 0, -3.5), (2, 0.5, 2), shaded(GOLD, seed=10))  # chalice foot
    m.cube('left_arm', (4.5, 0.5, -3), (1, 1, 1), shaded(GOLD, seed=11))
    m.cube('left_arm', (3.5, 1.5, -4), (3, 2, 3), combine(shaded(GOLD, seed=12), lines(('up',), lambda f: [(x, y) for x in range(1, f.w - 1) for y in range(1, f.h - 1)], '#BFF6FF', glow=True)))
    m.hat('body', (0, 5, 0), (7, 7, 7))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 16. Bilgewight - drowned lantern-bearer: hunched, hooded in rotted sailcloth draped with kelp, green lantern.
# ----------------------------------------------------------------------------------------------------
def bilgewight():
    CLOTH, KELP, SKIN, VOID, EYE, LAMP, IRON = '#3E4A3C', '#2F5A32', '#6E8B7A', '#0B110D', '#9CFF9A', '#7CFF8A', '#3A3A36'
    m = Model('bilgewight_pet')
    flying_bones(m, arm_y=5, tag_y=17)
    cloth = lambda s: combine(shaded(CLOTH, seed=s), speckle('#55634F', 4, seed=s + 20),
                              lines(ALL_SIDES, lambda f: [(x, y) for y in range(f.h) for x in range(f.w) if (3 * x + y) % 9 == 0], KELP))
    m.cube('body', (-3.5, 4.5, -3), (7, 8, 7), face_opening(cloth(1), (1, 2, 5, 6), VOID, [(2, 4), (4, 4)], EYE, eye_h=1),
           rotation=[12, 0, 0], pivot=(0, 4.5, 0))                          # hunched hood
    m.cube('body', (-2, 11, 0), (4, 3, 4), cloth(2), rotation=[-25, 0, 0], pivot=(0, 11, 2))   # drooping hood tip
    m.cube('body', (-3, -1, -2.5), (6, 6, 5), cloth(3))
    for i, x in enumerate((-3, -0.5, 2)):                                   # hanging kelp
        m.cube('body', (x, -4, -2.6), (1, 4, 0), shaded(KELP, seed=10 + i))
    m.cube('left_arm', (4, 1, -1), (2, 4, 2), cloth(4))
    m.cube('right_arm', (-6, 1, -1), (2, 4, 2), cloth(5))
    m.cube('right_arm', (-5.5, 0, -0.5), (1, 1, 1), shaded(SKIN, seed=6))
    # lantern in the left hand
    m.cube('left_arm', (4.5, -3, -1.5), (3, 4, 3), combine(shaded(IRON, seed=7), lines(ALL_SIDES, lambda f: [(x, y) for x in range(1, f.w - 1) for y in range(1, f.h - 1)], LAMP, glow=True)))
    m.cube('left_arm', (5.5, 1, -0.5), (1, 1, 1), shaded(IRON, seed=8))
    m.hat('body', (0, 5, -0.5), (7, 7, 7))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 17. Reefgunner - coral crab: wide flat shell crowned with coral, a shell cannon on its back, two big claws.
# ----------------------------------------------------------------------------------------------------
def reefgunner():
    SHELL, CORAL, CORAL2, CLAW, FACE, EYE, PEARL = '#D9644A', '#FF8FA3', '#F5C542', '#E8735A', '#3A1D1A', '#FFE7A0', '#F5F0E6'
    m = Model('reefgunner_pet')
    ground_bones(m, tag_y=13, hitbox_h=11)
    m.cube('body', (-5.5, 3, -4.5), (11, 4, 9), face_opening(combine(shaded(SHELL, seed=1), speckle('#B84A36', 5, seed=31)),
                                                             (2, 1, 8, 2), FACE, [(3, 1), (7, 1)], EYE, eye_h=1))
    m.cube('body', (-4.5, 7, -3.5), (9, 1, 7), shaded('#C2553D', seed=2))
    for i, (x, z, h, c) in enumerate(((-4, -2, 3, CORAL), (-2, 1, 2, CORAL2), (3, -1, 3, CORAL))):   # coral crown
        m.cube('body', (x, 8, z), (1, h, 1), shaded(c, seed=10 + i))
        m.cube('body', (x - 1, 8 + h - 1, z), (3, 1, 1), shaded(c, seed=20 + i))
    # shell cannon on the back
    m.cube('body', (-1.5, 7.5, 1), (3, 3, 5), combine(shaded(PEARL, seed=3), lines(('south',), lambda f: [(x, y) for x in range(f.w) for y in range(f.h) if 0 < x < f.w - 1 and 0 < y < f.h - 1], '#2A2A2A')),
           rotation=[-25, 0, 0], pivot=(0, 8, 2))
    for bone, x in (('left_leg', 2), ('right_leg', -5)):
        m.cube(bone, (x, 0, -1), (1, 3, 1), shaded(CLAW, seed=4))
        m.cube(bone, (x + 2, 0, 1), (1, 3, 1), shaded(CLAW, seed=5))
    for bone, x, s in (('left_arm', 5, 6), ('right_arm', -9, 7)):
        m.cube(bone, (x, 3, -3), (4, 3, 4), shaded(CLAW, seed=s))
        m.cube(bone, (x, 3, -5), (1.5, 2, 2), shaded(CLAW, seed=s + 10))
        m.cube(bone, (x + 2.5, 3, -5), (1.5, 2, 2), shaded(CLAW, seed=s + 20))
    m.hat('body', (0, 7, 0), (9, 4, 8))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 18. Tempest Eel - an eel coiled inside a floating waterspout: stacked spinning water rings, eel head out the top,
#     crackling sparks. Flying.
# ----------------------------------------------------------------------------------------------------
def tempest_eel():
    WATER, SPRAY, EEL, BELLY, FACE, EYE, SPARK = '#4F8FCF', '#BFE4FF', '#2D3E57', '#C9D6E8', '#0E1420', '#FFF27A', '#FFF7B0'
    m = Model('tempest_eel_pet')
    flying_bones(m, arm_y=4, tag_y=20)
    m.bone('spout', parent='body', pivot=(0, 2, 0))
    for i, (w, y) in enumerate(((7, 2), (6, 0), (5, -2), (3, -4), (2, -6))):
        m.cube('spout', (-w / 2, y, -w / 2), (w, 2, w), combine(shaded(WATER, seed=i, noise=0.12), speckle(SPRAY, 4, seed=40 + i)), rotation=[0, 25 * i, 0], pivot=(0, y, 0))
    # eel head and neck rising from the spout
    eel = lambda s: combine(shaded(EEL, seed=s), lines(('north',), lambda f: [(x, f.h - 1) for x in range(f.w)], BELLY))
    m.cube('body', (-1.5, 4, -1.5), (3, 5, 3), eel(10), rotation=[-10, 0, 0], pivot=(0, 4, 0))
    m.cube('body', (-2.5, 8.5, -3.5), (5, 4, 6), face_opening(eel(11), (1, 1, 3, 2), FACE, [(1, 1), (3, 1)], EYE, eye_h=1))
    m.cube('body', (-0.5, 12.5, -1), (1, 2, 3), glow_fill(SPARK, seed=12))       # crackling fin
    m.cube('body', (-1.5, 9, -5), (3, 1, 1.5), shaded(BELLY, seed=13))          # jaw
    # arms: two small sparking fins
    m.cube('left_arm', (3.5, 2, -0.5), (2, 1, 2), glow_fill(SPARK, seed=14))
    m.cube('right_arm', (-5.5, 2, -0.5), (2, 1, 2), glow_fill(SPARK, seed=15))
    m.hat('body', (0, 8.5, -0.5), (5, 4, 6))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 19. Starseer - hooded astral pilgrim: midnight hood speckled with stars, oversized backpack, a compass orbiting.
# ----------------------------------------------------------------------------------------------------
def starseer():
    HOOD, ROBE, PACK, STRAP, VOID, EYE, GOLD = '#1F1B4A', '#2C2766', '#6B4A2E', '#4A321F', '#07051A', '#D6C8FF', '#E8C15A'
    m = Model('starseer_pet')
    flying_bones(m, arm_y=5, tag_y=19)
    hood = lambda s: combine(shaded(HOOD, seed=s), stars('#FFF6C9', 9, seed=s))
    m.cube('body', (-3.5, 5, -3.5), (7, 7, 7), face_opening(hood(1), (1, 1, 5, 5), VOID, [(2, 3), (4, 3)], EYE, eye_h=1))
    m.cube('body', (-2, 11.5, -1), (4, 3, 4), hood(2), rotation=[-25, 0, 0], pivot=(0, 11.5, 1))
    m.cube('body', (-3, -1, -3), (6, 6, 6), combine(shaded(ROBE, seed=3), stars('#C9D4FF', 11, seed=3)))
    m.cube('body', (-2, -3, -2), (4, 2, 4), shaded(ROBE, seed=4))
    m.cube('body', (-3, 3, 3), (6, 7, 3.5), combine(shaded(PACK, seed=5), outline_band(ALL_SIDES, 1, STRAP)))   # backpack
    m.cube('body', (-3.5, 9.5, 3.5), (7, 1.5, 2.5), shaded('#3A5A7A', seed=6))                                 # bedroll
    m.cube('left_arm', (4, 1.5, -1), (2, 4, 2), shaded(ROBE, seed=7))
    m.cube('right_arm', (-6, 1.5, -1), (2, 4, 2), shaded(ROBE, seed=8))
    m.bone('compass', parent='body', pivot=(0, 8, 0))
    m.cube('compass', (6, 9, -1), (3, 3, 0.5), combine(shaded(GOLD, seed=9), lines(('north',), lambda f: [(1, 0), (1, 1)], '#FF5A5A', glow=True)))
    m.hat('body', (0, 5, 0), (7, 7, 7))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 20. Frostcomet - small icy comet: round frosted core with a face, a streaming crystal tail behind, tiny shard arms.
# ----------------------------------------------------------------------------------------------------
def frostcomet():
    ICE, CORE, TAIL, FACE, EYE, STAR = '#BFE8FF', '#7FC8FF', '#E6F7FF', '#2A4A6E', '#FFFFFF', '#9FD8FF'
    m = Model('frostcomet_pet')
    flying_bones(m, arm_y=6, tag_y=16)
    m.cube('body', (-3.5, 3, -3.5), (7, 7, 7), face_opening(combine(shaded(ICE, seed=1), speckle(CORE, 5, seed=21)),
                                                           (1, 2, 5, 4), FACE, [(2, 3), (4, 3)], EYE, eye_h=1, shadow_top=False))
    m.cube('body', (-2.5, 2, -2.5), (5, 1, 5), shaded(CORE, seed=2))
    m.cube('body', (-2.5, 10, -2.5), (5, 1, 5), shaded(TAIL, seed=3))
    m.bone('tail', parent='body', pivot=(0, 6.5, 3.5))
    for i, (w, z, y) in enumerate(((5, 3.5, 4), (4, 6.5, 4.5), (3, 9, 5), (2, 11, 5.5))):
        m.cube('tail', (-w / 2, y, z), (w, w, 3), glow_fill(TAIL if i % 2 else STAR, accent='#FFFFFF', seed=10 + i, every=4))
    m.cube('left_arm', (3.5, 5, -0.5), (2, 1, 1), shaded(ICE, seed=4))
    m.cube('left_arm', (5.5, 4.5, -0.5), (1, 2, 1), shaded(CORE, seed=5))
    m.cube('right_arm', (-5.5, 5, -0.5), (2, 1, 1), shaded(ICE, seed=6))
    m.cube('right_arm', (-6.5, 4.5, -0.5), (1, 2, 1), shaded(CORE, seed=7))
    m.hat('body', (0, 3, 0), (7, 7, 7))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 21. Prism - walking crystal: tall faceted crystal body around a glowing prismatic core, stubby legs, floating shard hands.
# ----------------------------------------------------------------------------------------------------
def prism():
    CRYSTAL, EDGE, FACE, EYE = '#EDE6FF', '#C9B8F5', '#5A4A8A', '#FFFFFF'
    RAINBOW = ['#FF6B6B', '#FFB347', '#FFF27A', '#7CFF8A', '#6BC5FF', '#B48CFF']
    m = Model('prism_pet')
    ground_bones(m, tag_y=17, hitbox_h=15)
    def facets(seed):
        return combine(shaded(CRYSTAL, seed=seed, noise=0.04),
                       lines(ALL_SIDES, lambda f: [(x, y) for y in range(f.h) for x in range(f.w) if (x + y) % 4 == 0], EDGE))
    m.cube('body', (-3.5, 3, -3), (7, 10, 6), face_opening(facets(1), (1, 6, 5, 7), FACE, [(2, 6), (4, 6)], EYE, eye_h=1, shadow_top=False))
    m.cube('body', (-2.5, 13, -2), (5, 2, 4), facets(2))
    m.cube('body', (-1.5, 15, -1), (3, 2, 2), facets(3))
    m.cube('body', (-0.5, 17, -0.5), (1, 1.5, 1), facets(4))
    def core(f):
        for y in range(f.h):
            for x in range(f.w):
                glow_put(f, x, y, hexrgb(RAINBOW[(x + y) % len(RAINBOW)]))
    m.cube('body', (-1.5, 5, -3.2), (3, 3, 0.2), core)                 # prismatic core showing through the chest
    m.cube('body', (-4, 2, 1), (2, 4, 2), facets(5), rotation=[0, 0, 20], pivot=(-3, 2, 2))   # side crystals
    m.cube('body', (2, 3, 1), (2, 3, 2), facets(6), rotation=[0, 0, -20], pivot=(3, 3, 2))
    for bone, x in (('left_leg', 0.5), ('right_leg', -3.5)):
        m.cube(bone, (x, 0, -1.5), (3, 3, 3), facets(7))
    m.cube('left_arm', (4.5, 4, -1), (2, 3, 2), facets(8), rotation=[0, 0, -15], pivot=(5.5, 5.5, 0))
    m.cube('right_arm', (-6.5, 4, -1), (2, 3, 2), facets(9), rotation=[0, 0, 15], pivot=(-5.5, 5.5, 0))
    m.hat('body', (0, 9, 0), (7, 6, 6))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 22. Glowcap - bioluminescent mushroom: wide cap with glowing spots, pale stem body with a sleepy face, root feet.
# ----------------------------------------------------------------------------------------------------
def glowcap():
    CAP, SPOT, STEM, GILL, FACE, EYE, ROOT = '#2C5A6B', '#7CF5C8', '#E8E2CF', '#BFB49A', '#3A3A2A', '#7CF5C8', '#7A5A3A'
    m = Model('glowcap_pet')
    ground_bones(m, tag_y=16, hitbox_h=13)
    m.cube('body', (-3, 2, -3), (6, 6, 6), face_opening(shaded(STEM, seed=1), (1, 2, 4, 3), FACE, [(1, 2), (4, 2)], EYE, eye_h=1))
    m.bone('cap', parent='body', pivot=(0, 8, 0))
    capp = lambda s: combine(shaded(CAP, seed=s), stars(SPOT, 5, seed=s))
    m.cube('cap', (-6, 8, -6), (12, 3, 12), capp(2))
    m.cube('cap', (-4.5, 11, -4.5), (9, 2, 9), capp(3))
    m.cube('cap', (-2.5, 13, -2.5), (5, 1, 5), capp(4))
    m.cube('cap', (-5.5, 7.5, -5.5), (11, 0.5, 11), shaded(GILL, seed=5))
    for bone, x in (('left_leg', 0.5), ('right_leg', -3.5)):
        m.cube(bone, (x, 0, -1.5), (3, 2, 3), shaded(ROOT, seed=6))
    m.cube('left_arm', (3, 3.5, -1), (2, 3, 2), shaded(STEM, seed=7))
    m.cube('right_arm', (-5, 3.5, -1), (2, 3, 2), shaded(STEM, seed=8))
    m.hat('cap', (0, 11, 0), (9, 4, 9))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 23. Cinderstep - charcoal hellhound: long low body, wedge head with violet eyes, ember-cracked flanks, burning tail.
#     Flying melee (hovers with its legs tucked, front paws strike).
# ----------------------------------------------------------------------------------------------------
def cinderstep():
    CHAR, ASH, EMBER, FLAME, FACE, EYE = '#2A2328', '#4A4045', '#FF7A2A', '#FFC24A', '#120E10', '#C18CFF'
    m = Model('cinderstep_pet')
    melee_bones(m, tag_y=13, lean=0)
    cracks = lambda s: combine(shaded(CHAR, seed=s), lines(ALL_SIDES + ('up',), lambda f: [(x, y) for y in range(f.h) for x in range(f.w) if (x * 3 + y * 5) % 11 == 0], EMBER, glow=True))
    m.cube('body', (-2.5, 3, -4), (5, 4, 9), cracks(1))                       # long low body
    m.cube('body', (-2.5, 4.5, -8), (5, 4, 4.5), face_opening(cracks(2), (1, 1, 3, 2), FACE, [(1, 1), (3, 1)], EYE, eye_h=1))
    m.cube('body', (-1.5, 4.5, -10), (3, 2, 2), shaded(ASH, seed=3))          # snout
    m.cube('body', (-2.5, 8.5, -6.5), (1, 2, 1), shaded(ASH, seed=4))         # ears
    m.cube('body', (1.5, 8.5, -6.5), (1, 2, 1), shaded(ASH, seed=5))
    m.bone('tail', parent='body', pivot=(0, 6, 5))
    m.cube('tail', (-1, 5.5, 5), (2, 2, 4), cracks(6), rotation=[25, 0, 0], pivot=(0, 6, 5))
    m.cube('tail', (-1.5, 6.5, 8), (3, 3, 3), glow_fill(EMBER, accent=FLAME, seed=7), rotation=[25, 0, 0], pivot=(0, 6, 5))
    m.cube('left_leg', (0.5, 0, 2), (2, 3, 2), cracks(8))
    m.cube('right_leg', (-2.5, 0, 2), (2, 3, 2), cracks(9))
    m.cube('left_arm', (1, 0, -3.5), (2, 4, 2), cracks(10))
    m.cube('right_arm', (-3, 0, -3.5), (2, 4, 2), cracks(11))
    m.hat('body', (0, 4.5, -6), (5, 4, 4.5))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 24. Hollow Jester - floating porcelain jester mask: two-pointed hat with bells, frilled ruff, small gloved hands.
# ----------------------------------------------------------------------------------------------------
def hollow_jester():
    MASK, HAT1, HAT2, RUFF, BELL, VOID, EYE = '#F2EEF5', '#5A2D82', '#2A1B3D', '#C9C2D6', '#D9D2FF', '#0A0610', '#C18CFF'
    m = Model('hollow_jester_pet')
    flying_bones(m, arm_y=4, tag_y=20)
    def mask(f):
        shaded(MASK, seed=1, noise=0.03)(f)
        if f.name == 'north':
            for (x, y) in ((1, 2), (2, 2), (5, 2), (6, 2), (2, 1), (5, 1), (2, 3), (5, 3)):
                f.put(x, y, hexrgb(VOID))
            f.put(2, 2, hexrgb(EYE), 'eyes')
            f.put(5, 2, hexrgb(EYE), 'eyes')
            for x in range(2, 6):                                         # painted grin
                f.put(x, 5 + (1 if x in (3, 4) else 0), hexrgb('#5A2D82'))
    m.cube('body', (-4, 4, -3.5), (8, 8, 7), mask)
    m.bone('hat', parent='body', pivot=(0, 12, 0))
    for side, col in ((1, HAT1), (-1, HAT2)):
        x0 = 0 if side > 0 else -4
        m.cube('hat', (x0, 12, -3), (4, 3, 6), shaded(col, seed=2 + side))
        m.cube('hat', (x0 + (2 if side > 0 else -1), 14, -2), (3, 3, 4), shaded(col, seed=4 + side), rotation=[0, 0, -35 * side], pivot=(2 * side, 14, 0))
        m.cube('hat', (x0 + (5 if side > 0 else -3), 16, -1), (2, 2, 2), shaded(BELL, seed=6 + side))
    ruff = combine(shaded(RUFF, seed=8), lines(ALL_SIDES, lambda f: [(x, f.h - 1) for x in range(0, f.w, 2)], '#8A82A0'))
    m.cube('body', (-4.5, 2.5, -4), (9, 1.5, 8), ruff)
    m.cube('body', (-2, -1, -2), (4, 3.5, 4), shaded(HAT2, seed=9))
    m.cube('left_arm', (4, 1, -1), (2, 2, 2), shaded(HAT1, seed=10))
    m.cube('right_arm', (-6, 1, -1), (2, 2, 2), shaded(HAT1, seed=11))
    m.hat('body', (0, 4, 0), (8, 8, 7))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 25. Penitent - hooded monk: rough brown robe with a rope belt, deep hood with ember eyes, swings a smoking censer.
# ----------------------------------------------------------------------------------------------------
def penitent():
    ROBE, ROPE, HOOD, VOID, EYE, BRASS, EMBER = '#6B5A42', '#C9B07A', '#5A4A36', '#0C0906', '#FFC86B', '#B8873A', '#FF9A3A'
    m = Model('penitent_pet')
    flying_bones(m, arm_y=5, tag_y=19)
    m.cube('body', (-3.5, 5, -3.5), (7, 7, 7), face_opening(shaded(HOOD, seed=1), (1, 2, 5, 6), VOID, [(2, 4), (4, 4)], EYE, eye_h=1))
    m.cube('body', (-2, 11.5, -1), (4, 2, 4), shaded(HOOD, seed=2), rotation=[-20, 0, 0], pivot=(0, 11.5, 1))
    m.cube('body', (-3.5, -1, -3), (7, 6, 6), combine(shaded(ROBE, seed=3), outline_band(ALL_SIDES, 5, ROPE)))
    m.cube('body', (-2.5, -3.5, -2.5), (5, 2.5, 5), shaded(ROBE, seed=4))
    m.cube('body', (1.5, -0.5, -3.3), (1, 3, 0.3), shaded(ROPE, seed=5))       # rope tassel
    m.cube('left_arm', (4, 1.5, -1), (2, 4, 2), shaded(ROBE, seed=6))
    m.cube('right_arm', (-6, 1.5, -1), (2, 4, 2), shaded(ROBE, seed=7))
    m.cube('left_arm', (4.8, -2.5, -0.2), (0.4, 4, 0.4), shaded('#4A4A4A', seed=8))   # censer chain
    m.cube('left_arm', (4, -5, -1), (2, 2.5, 2), combine(shaded(BRASS, seed=9), lines(ALL_SIDES, lambda f: [(x, 1) for x in range(f.w)], EMBER, glow=True)))
    m.hat('body', (0, 5, 0), (7, 7, 7))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 26. Ravener - gaunt blood hound: lean ribbed body, long skull-like head, blood-red mane, four lanky legs. Ground melee.
# ----------------------------------------------------------------------------------------------------
def ravener():
    HIDE, RIB, MANE, BONE, FACE, EYE = '#3A1C22', '#5A2A30', '#8A1520', '#D9CBB5', '#140608', '#FF3A3A'
    m = Model('ravener_pet')
    ground_bones(m, tag_y=12, hitbox_h=10)
    ribs = lambda s: combine(shaded(HIDE, seed=s), lines(('east', 'west'), lambda f: [(x, y) for y in range(f.h) for x in range(f.w) if x % 2 == 0 and 0 < y < f.h - 1], RIB))
    m.cube('body', (-2.5, 4, -4), (5, 4, 9), ribs(1))
    m.cube('body', (-2, 7.5, -4.5), (4, 1.5, 6), combine(shaded(MANE, seed=2), speckle('#B02030', 3, seed=22)))   # mane
    m.cube('body', (-2, 5, -9), (4, 4, 5), face_opening(shaded(BONE, seed=3), (0, 1, 3, 2), FACE, [(1, 1), (2, 1)], EYE, eye_h=1))
    m.cube('body', (-1.5, 5, -11), (3, 2, 2), shaded(BONE, seed=4))           # long snout
    m.cube('body', (-1, 4, -10.5), (2, 1, 1.5), shaded('#F2E6D2', seed=5))    # fangs
    m.bone('tail', parent='body', pivot=(0, 7, 5))
    m.cube('tail', (-0.5, 6.5, 5), (1, 1, 5), shaded(HIDE, seed=6), rotation=[-20, 0, 0], pivot=(0, 7, 5))
    for bone, x in (('left_leg', 0.5), ('right_leg', -2.5)):
        m.cube(bone, (x, 0, 2), (2, 4.5, 2), shaded(HIDE, seed=7))
    m.cube('left_arm', (1, 0, -3.5), (2, 5, 2), shaded(HIDE, seed=8))
    m.cube('right_arm', (-3, 0, -3.5), (2, 5, 2), shaded(HIDE, seed=9))
    m.hat('body', (0, 5, -6.5), (4, 4, 5))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 27. Signal Wraith - broken antenna: a crackling electric eye in a cracked metal casing, a bent antenna mast with a dish,
#     sculk shards orbiting. Flying.
# ----------------------------------------------------------------------------------------------------
def signal_wraith():
    METAL, DARK, SCULK, SCULK2, EYE, SPARK = '#5A6470', '#2A3038', '#0F3B40', '#29DFEB', '#8FFBFF', '#E6FFFF'
    m = Model('signal_wraith_pet')
    flying_bones(m, arm_y=5, tag_y=20)
    def casing(f):
        shaded(METAL, seed=1)(f)
        lines(ALL_SIDES, lambda ff: [(x, y) for y in range(ff.h) for x in range(ff.w) if (x * 2 + y) % 9 == 0], DARK)(f)
        if f.name == 'north':
            for y in range(1, f.h - 1):
                for x in range(1, f.w - 1):
                    d = abs(x - (f.w - 1) / 2) + abs(y - (f.h - 1) / 2)
                    if d <= 2.5:
                        glow_put(f, x, y, hexrgb(EYE) if d > 0.6 else hexrgb('#FFFFFF'))
            f.put(f.w // 2, f.h // 2, hexrgb('#FFFFFF'), 'eyes')
    m.cube('body', (-3.5, 3, -3.5), (7, 7, 7), casing)
    m.cube('body', (-2.5, 0.5, -2.5), (5, 2.5, 5), shaded(DARK, seed=2))
    m.cube('body', (-0.5, 10, -0.5), (1, 6, 1), shaded(METAL, seed=3), rotation=[0, 0, 15], pivot=(0, 10, 0))     # bent mast
    m.cube('body', (1, 15, -2), (3, 3, 0.5), shaded(METAL, seed=4), rotation=[20, 0, 15], pivot=(0, 10, 0))     # dish
    m.cube('body', (2.2, 16.2, -2.4), (0.6, 0.6, 0.6), glow_fill(SPARK, seed=5), rotation=[20, 0, 15], pivot=(0, 10, 0))
    m.bone('shards', parent='body', pivot=(0, 6.5, 0))
    for i, (x, y, z) in enumerate(((5.5, 7, 0), (-7, 5, 1), (0, 4, 5.5), (1, 9, -6))):
        m.cube('shards', (x, y, z), (1.5, 2, 1.5), combine(shaded(SCULK, seed=10 + i), speckle(SCULK2, 3, seed=20 + i)), rotation=[0, 0, 25], pivot=(x, y, z))
    m.cube('left_arm', (4, 2, -1), (1.5, 3, 1.5), combine(shaded(SCULK, seed=30), speckle(SCULK2, 3, seed=31)))
    m.cube('right_arm', (-5.5, 2, -1), (1.5, 3, 1.5), combine(shaded(SCULK, seed=32), speckle(SCULK2, 3, seed=33)))
    m.hat('body', (0, 3, 0), (7, 7, 7))
    return finish(m)


# ----------------------------------------------------------------------------------------------------
# 28. Jade Duelist - masked swordsman: jade lamellar armor, white mask with slit eyes, conical hat, slim blade.
# ----------------------------------------------------------------------------------------------------
def jade_duelist():
    JADE, JADE2, MASK, HAT, CLOTH, EYE, STEEL = '#3FA37A', '#2C7A5A', '#F2F0EA', '#3A3226', '#1F2A26', '#7CFFE0', '#D9E6F2'
    m = Model('jade_duelist_pet')
    melee_bones(m, tag_y=18, lean=5)
    def mask(f):
        shaded(MASK, seed=1, noise=0.03)(f)
        if f.name == 'north':
            for x in range(1, f.w - 1):
                f.put(x, 2, hexrgb('#141414'))
            f.put(1, 2, hexrgb(EYE), 'eyes')
            f.put(f.w - 2, 2, hexrgb(EYE), 'eyes')
            f.put(f.w // 2, 4, hexrgb('#C23A3A'))
    m.cube('body', (-3, 7, -3), (6, 6, 6), mask)
    m.cube('body', (-5, 13, -5), (10, 1, 10), shaded(HAT, seed=2))           # conical hat brim
    m.cube('body', (-3, 14, -3), (6, 1.5, 6), shaded(HAT, seed=3))
    m.cube('body', (-1.5, 15.5, -1.5), (3, 1, 3), shaded(HAT, seed=4))
    lam = lambda s: combine(shaded(JADE, seed=s), lines(ALL_SIDES, lambda f: [(x, y) for y in range(f.h) for x in range(f.w) if y % 2 == 1 and (x + y // 2) % 2 == 0], JADE2))
    m.cube('body', (-3, 2, -2), (6, 5, 4), lam(5))
    m.cube('body', (-3.5, 1, -2.5), (7, 1.5, 5), shaded(CLOTH, seed=6))
    m.cube('body', (-4.5, 6, -2), (2, 1.5, 4), lam(7))                       # pauldrons
    m.cube('body', (2.5, 6, -2), (2, 1.5, 4), lam(8))
    for bone, x in (('left_leg', 0.5), ('right_leg', -2.5)):
        m.cube(bone, (x, 0, -1), (2, 3, 2), shaded(CLOTH, seed=9))
    m.cube('left_arm', (3.5, 4, -1), (2, 4, 2), lam(10))
    m.cube('right_arm', (-5.5, 4, -1), (2, 4, 2), lam(11))
    m.cube('left_weapon', (4, 3.5, -8), (0.5, 1, 9), combine(shaded(STEEL, seed=12), lines(('east', 'west'), lambda f: [(x, 0) for x in range(f.w)], '#FFFFFF')))
    m.cube('left_weapon', (3.5, 3, 0.5), (1.5, 2, 1), shaded('#8A6A2A', seed=13))   # guard
    m.hat('body', (0, 7, 0), (6, 6, 6))
    return finish(m)


ALL = {
    'tidecaller_pet': tidecaller, 'anchorbound_pet': anchorbound, 'wellspring_pet': wellspring, 'bilgewight_pet': bilgewight,
    'reefgunner_pet': reefgunner, 'tempest_eel_pet': tempest_eel, 'starseer_pet': starseer, 'frostcomet_pet': frostcomet,
    'prism_pet': prism, 'glowcap_pet': glowcap, 'cinderstep_pet': cinderstep, 'hollow_jester_pet': hollow_jester,
    'penitent_pet': penitent, 'ravener_pet': ravener, 'signal_wraith_pet': signal_wraith, 'jade_duelist_pet': jade_duelist,
}
