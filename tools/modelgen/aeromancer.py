"""Aeromancer: compact kite-shaped wind mage. Wide slanted feathered hat, tapered robe, mitten hands, two long scarf tails.
Palette: pale sage fabric, cream feather, muted brass clasp. Tint layers: robe (0), scarf (1), eyes (2)."""
import random
from famgen import Model, shaded, combine, hexrgb, shade

SAGE = '#A9B99A'
SCARF = '#8FB39A'
HAT = '#6F7F68'
HAT_BAND = '#B59A5A'
CREAM = '#EFE6CC'
BRASS = '#B5995A'
FACE = '#262A33'
EYES = '#F4F1DE'
MITTEN = '#93A585'


def head(f):
    """Head/hood cube: sage fabric (robe layer) with a shadowed face opening and glowing eyes on the front."""
    shaded(SAGE, layer='robe', seed=1)(f)
    if f.name == 'north':
        for y in range(f.h):
            for x in range(f.w):
                inside = 1 <= x <= f.w - 2 and 1 <= y <= f.h - 3
                if inside:
                    f.put(x, y, (0, 0, 0, 0), 'robe')
                    c = hexrgb(FACE)
                    if y == 1:
                        c = shade(c, 0.75)  # brim shadow
                    f.put(x, y, c, 'base')
        for ex in (2, f.w - 3):
            f.put(ex, 3, hexrgb(EYES), 'eyes')
            f.put(ex, 4, shade(hexrgb(EYES), 0.85), 'eyes')
    if f.name == 'south':
        # hood seam down the back
        for y in range(f.h):
            f.put(f.w // 2, y, shade(hexrgb(SAGE), 0.82), 'robe')


def robe(seed):
    def paint(f):
        shaded(SAGE, layer='robe', seed=seed)(f)
        if f.name == 'north':
            # front opening seam
            for y in range(f.h):
                f.put(f.w // 2, y, shade(hexrgb(SAGE), 0.8), 'robe')
    return paint


def scarf(seed, tail=False):
    def paint(f):
        rnd = random.Random(seed)
        base = hexrgb(SCARF)
        for y in range(f.h):
            for x in range(f.w):
                c = shade(base, 1 + rnd.uniform(-0.05, 0.05))
                if f.name in ('east', 'west', 'up', 'down') and tail:
                    # stripes along the tail length
                    along = x if f.name in ('east', 'west') else y
                    if along % 3 == 2:
                        c = shade(c, 0.82)
                if f.name == 'down':
                    c = shade(c, 0.8)
                f.put(x, y, c, 'scarf')
        if tail and f.name == 'south':
            for x in range(f.w):
                f.put(x, f.h - 1, shade(base, 0.7), 'scarf')
    return paint


def hat_part(f):
    shaded(HAT, seed=3)(f)
    if f.name in ('north', 'south', 'east', 'west'):
        for x in range(f.w):
            f.put(x, f.h - 1, shade(hexrgb(HAT_BAND), 0.95 if x % 2 else 1.05))


def brim(f):
    shaded(HAT, seed=4, top=1.15, bottom=0.7)(f)
    if f.name == 'up':
        # stitched ring where the crown meets the brim
        for x in range(f.w):
            for y in range(f.h):
                if (x in (3, f.w - 4) and 3 <= y <= f.h - 4) or (y in (3, f.h - 4) and 3 <= x <= f.w - 4):
                    f.put(x, y, shade(hexrgb(HAT), 0.85))


def feather(f):
    c = hexrgb(CREAM)
    for y in range(f.h):
        for x in range(f.w):
            edge = x in (0, f.w - 1)
            barb = shade(c, 0.9 if (x + y) % 3 == 0 else 1.0)
            f.put(x, y, shade(barb, 0.82) if edge else barb)
    # quill down the middle
    if f.name in ('east', 'west'):
        mid = f.w // 2
        for y in range(f.h):
            f.put(mid, y, shade(c, 0.72))


def clasp(f):
    shaded(BRASS, seed=5, noise=0.0)(f)
    if f.name == 'north':
        f.put(0, 0, shade(hexrgb(BRASS), 1.25))


def build():
    m = Model('aeromancer_pet', visible_bounds=(2, 3.5, 1.25))
    m.bone('body', pivot=(0, 4, 0))
    m.cube('body', (-4, 4, -4), (8, 8, 8), head, layer='robe')
    m.cube('body', (-3, 1, -3), (6, 3, 6), robe(11), layer='robe')
    m.cube('body', (-2, -1, -2), (4, 2, 4), robe(12), layer='robe')
    m.cube('body', (-1, -3, -1), (2, 2, 2), robe(13), layer='robe')
    m.cube('body', (-4.5, 3.5, -4.5), (9, 2, 9), scarf(20), layer='scarf')
    m.cube('body', (-1, 3, -5), (2, 2, 1), clasp)

    # Wide, low, slanted traveler's hat: broad brim, short crown, crown tip bent back, big cream feather.
    m.bone('hat', parent='body', pivot=(0, 12, 0), rotation=[-6, 0, -14])
    m.cube('hat', (-8, 12, -7), (16, 1, 14), brim)
    m.cube('hat', (-4, 13, -4), (8, 3, 8), hat_part)
    m.cube('hat', (-2.5, 15.5, -2), (5, 2, 5), shaded(HAT, seed=6), rotation=[-20, 0, 10], pivot=(0, 15.5, 0))
    m.cube('hat', (4, 13.5, -1), (0, 9, 6), feather, rotation=[-38, 0, -18], pivot=(4, 13.5, 2))

    m.bone('left_arm', parent='body', pivot=(4.5, 7, 0))
    m.cube('left_arm', (4.5, 4, -1), (2, 3, 2), shaded(MITTEN, seed=7))
    m.bone('right_arm', parent='body', pivot=(-4.5, 7, 0))
    m.cube('right_arm', (-6.5, 4, -1), (2, 3, 2), shaded(MITTEN, seed=8))

    # Scarf tails trail behind (south = +z). Two segments each so animations can ripple them.
    m.bone('scarf_left', parent='body', pivot=(2, 5, 4.5), rotation=[-12, 10, 0])
    m.cube('scarf_left', (0.5, 4.5, 4.5), (3, 1, 8), scarf(21, tail=True), layer='scarf')
    m.bone('scarf_left_end', parent='scarf_left', pivot=(2, 5, 12.5), rotation=[14, 0, 0])
    m.cube('scarf_left_end', (0.5, 4.5, 12.5), (3, 1, 7), scarf(22, tail=True), layer='scarf')
    m.bone('scarf_right', parent='body', pivot=(-2, 5, 4.5), rotation=[-22, -12, 0])
    m.cube('scarf_right', (-3.5, 4.5, 4.5), (3, 1, 7), scarf(23, tail=True), layer='scarf')
    m.bone('scarf_right_end', parent='scarf_right', pivot=(-2, 5, 11.5), rotation=[16, 0, 0])
    m.cube('scarf_right_end', (-3.5, 4.5, 11.5), (3, 1, 6), scarf(24, tail=True), layer='scarf')

    m.bone('tag_name', parent='body', pivot=(0, 23, 0))
    m.bone('hitbox', pivot=(0, 9, 0))
    m.cube('hitbox', (-5.5, -3, -5.5), (11, 22, 11), None)

    # Eye layer must exist even if empty for some faces.
    m.layer('robe'); m.layer('scarf'); m.layer('eyes')
    return m


TINTS = {'robe': SAGE, 'scarf': SCARF}
