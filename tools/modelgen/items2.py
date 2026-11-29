"""Item art for the second batch: 16 shards (recolored Alshanex shard template, same as items.py) and 16 trinkets drawn
with small shape primitives plus an automatic dark outline.
usage: python3 items2.py <assets/new_familiars dir> <archmage_shard.png template> [preview.png]"""
import json
import math
import os
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(__file__))
from items import recolor  # noqa: E402

SHARD_COLORS = {
    'tidecaller': '#7FC4E0', 'anchorbound': '#B8873A', 'wellspring': '#9FE3F0', 'bilgewight': '#4F7A4A',
    'reefgunner': '#E8735A', 'tempest_eel': '#3E7CB1', 'starseer': '#3B2E8E', 'frostcomet': '#CDEFFF',
    'prism': '#E6DAFF', 'glowcap': '#4FE0B0', 'cinderstep': '#FF7A2A', 'hollow_jester': '#7A3DB0',
    'penitent': '#9A8458', 'ravener': '#8A1520', 'signal_wraith': '#1FB5C0', 'jade_duelist': '#3FA37A',
}


def hexc(h):
    if isinstance(h, tuple):
        return h if len(h) == 4 else h + (255,)
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def dim(c, f):
    if c[3] == 0:
        return c
    return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (c[3],)


class Canvas:
    def __init__(self):
        self.im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))

    def px(self, x, y, c):
        if 0 <= x < 16 and 0 <= y < 16:
            self.im.putpixel((int(x), int(y)), hexc(c) if isinstance(c, str) else c)

    def rect(self, x0, y0, x1, y1, c, shade=True):
        base = hexc(c)
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                k = 1.15 if (shade and (x == x0 or y == y0)) else (0.8 if (shade and (x == x1 or y == y1)) else 1.0)
                self.px(x, y, dim(base, k))

    def disk(self, cx, cy, r, c, shade=True):
        base = hexc(c)
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - cx, y - cy)
                if d <= r:
                    k = 1.0
                    if shade:
                        k = 1.25 - 0.45 * ((x - cx + y - cy) / (2 * r) + 0.5)
                    self.px(x, y, dim(base, k))

    def line(self, x0, y0, x1, y1, c):
        n = max(abs(x1 - x0), abs(y1 - y0), 1)
        for i in range(n + 1):
            self.px(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), c)

    def outline(self, c='#1E1A22'):
        src = self.im.copy()
        oc = hexc(c)
        for y in range(16):
            for x in range(16):
                if src.getpixel((x, y))[3]:
                    continue
                if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and src.getpixel((x + dx, y + dy))[3]
                       for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    self.im.putpixel((x, y), oc)
        return self.im


def glacial_pearl():           # Tidecaller: pearl in an open icy clam
    c = Canvas()
    c.disk(7.5, 11, 6, '#7FB8D8')
    c.rect(1, 11, 14, 14, '#5A93B8', shade=False)
    c.disk(7.5, 8.5, 3.5, '#F2FBFF')
    c.px(6, 7, '#FFFFFF')
    return c.outline()


def rusted_anchor():           # Anchorbound
    c = Canvas()
    c.rect(7, 3, 8, 12, '#6A6F76')
    c.rect(5, 4, 10, 4, '#6A6F76')
    c.disk(7.5, 2, 1.6, '#8A4B2A', shade=False)
    c.px(7, 2, (0, 0, 0, 0)); c.px(8, 2, (0, 0, 0, 0))
    c.line(2, 10, 7, 14, '#6A6F76'); c.line(13, 10, 8, 14, '#6A6F76')
    c.px(2, 9, '#6A6F76'); c.px(13, 9, '#6A6F76')
    for x, y in ((7, 6), (8, 9), (4, 12), (11, 12)):
        c.px(x, y, '#8A4B2A')
    return c.outline()


def everfull_chalice():        # Wellspring
    c = Canvas()
    c.rect(3, 3, 12, 7, '#E8C15A')
    c.rect(4, 3, 11, 4, '#7FE6FF', shade=False)
    c.rect(6, 8, 9, 9, '#C9A040')
    c.rect(7, 10, 8, 12, '#E8C15A')
    c.rect(4, 13, 11, 14, '#C9A040')
    c.px(5, 3, '#FFFFFF')
    return c.outline()


def drowned_lantern():         # Bilgewight
    c = Canvas()
    c.rect(4, 4, 11, 13, '#3A3A36')
    c.rect(5, 5, 10, 12, '#7CFF8A', shade=False)
    c.disk(7.5, 8.5, 1.6, '#E6FFE6', shade=False)
    c.rect(6, 2, 9, 3, '#3A3A36')
    c.line(6, 0, 9, 0, '#3A3A36'); c.px(6, 1, '#3A3A36'); c.px(9, 1, '#3A3A36')
    c.line(3, 6, 3, 11, '#2F5A32')
    return c.outline()


def coral_shell():             # Reefgunner
    c = Canvas()
    for i in range(5):
        c.line(7.5, 14, 2 + i * 2.8, 5, '#E8735A')
    c.disk(7.5, 12, 4, '#F09A80')
    c.line(4, 3, 4, 6, '#FF8FA3'); c.line(3, 4, 5, 4, '#FF8FA3')
    c.line(11, 2, 11, 6, '#F5C542'); c.line(10, 3, 12, 3, '#F5C542')
    return c.outline()


def storm_scale():             # Tempest Eel
    c = Canvas()
    for y in range(2, 15):
        w = int(5.5 * math.sin(math.pi * (y - 1) / 14))
        for x in range(8 - w, 8 + w):
            c.px(x, y, dim(hexc('#3E7CB1'), 1.2 - 0.03 * y))
    for x, y in ((8, 4), (7, 5), (7, 6), (8, 7), (9, 7), (8, 8), (7, 9), (7, 10), (8, 11)):
        c.px(x, y, '#FFF27A')
    return c.outline()


def astral_compass():          # Starseer
    c = Canvas()
    c.disk(7.5, 8, 6.5, '#E8C15A')
    c.disk(7.5, 8, 5, '#1F1B4A', shade=False)
    c.line(7, 4, 8, 8, '#FF5A5A'); c.line(8, 4, 7, 8, '#FF5A5A')
    c.line(7, 8, 8, 12, '#D6C8FF')
    for x, y in ((4, 6), (11, 10), (5, 11), (10, 5)):
        c.px(x, y, '#FFF6C9')
    c.rect(7, 0, 8, 1, '#E8C15A')
    return c.outline()


def comet_shard():             # Frostcomet
    c = Canvas()
    c.line(1, 14, 8, 7, '#9FD8FF'); c.line(2, 14, 9, 7, '#E6F7FF'); c.line(1, 13, 8, 6, '#CDEFFF')
    c.disk(10.5, 5, 3.5, '#BFE8FF')
    c.px(9, 3, '#FFFFFF'); c.px(10, 3, '#FFFFFF')
    return c.outline()


def prism_crystal():           # Prism
    c = Canvas()
    rainbow = ['#FF6B6B', '#FFB347', '#FFF27A', '#7CFF8A', '#6BC5FF', '#B48CFF']
    for y in range(1, 15):
        w = min(y, 15 - y, 5)
        for x in range(8 - w, 8 + w):
            col = '#EDE6FF' if (x + y) % 3 else '#C9B8F5'
            c.px(x, y, col)
    for i, col in enumerate(rainbow):
        c.px(5 + i, 8 + (i % 2), col)
    return c.outline('#3A2E5A')


def glowing_spore():           # Glowcap
    c = Canvas()
    c.disk(7.5, 6, 5.5, '#2C5A6B')
    c.rect(1, 7, 14, 8, (0, 0, 0, 0), shade=False)
    c.rect(6, 7, 9, 13, '#E8E2CF')
    for x, y in ((5, 3), (9, 2), (11, 5), (4, 5), (8, 5)):
        c.px(x, y, '#7CF5C8')
    im = c.outline()
    return im


def cinder_pearl():            # Cinderstep
    c = Canvas()
    c.disk(7.5, 8.5, 5.5, '#2A2328')
    for x, y in ((5, 7), (6, 8), (8, 9), (9, 10), (10, 8), (7, 11), (6, 5), (9, 6)):
        c.px(x, y, '#FF7A2A')
    c.px(7, 8, '#FFC24A'); c.px(8, 8, '#FFC24A')
    c.line(7, 2, 8, 0, '#FF7A2A'); c.line(9, 2, 10, 1, '#FFC24A')
    return c.outline('#120E10')


def jester_bell():             # Hollow Jester
    c = Canvas()
    c.disk(7.5, 9, 5, '#7A3DB0')
    c.rect(2, 11, 13, 12, '#5A2D82')
    c.rect(6, 13, 9, 14, '#D9D2FF')
    c.rect(6, 2, 9, 4, '#5A2D82')
    c.px(5, 7, '#C18CFF')
    return c.outline()


def smoking_censer():          # Penitent
    c = Canvas()
    c.line(7, 0, 7, 5, '#4A4A4A')
    c.disk(7.5, 9.5, 4.5, '#B8873A')
    c.rect(3, 9, 12, 9, '#FF9A3A', shade=False)
    c.rect(6, 14, 9, 15, '#8C6A2C')
    c.px(11, 2, '#BFB7A8'); c.px(12, 1, '#BFB7A8'); c.px(10, 3, '#9A938A')
    return c.outline()


def blood_fang():              # Ravener
    c = Canvas()
    for y in range(1, 15):
        w = max(1, int(3.5 * (1 - y / 15) + 0.5))
        x0 = 6 + int(2 * math.sin(y / 5))
        for x in range(x0 - w, x0 + w):
            c.px(x, y, '#E8DCC6' if y < 11 else '#D9CBB5')
    for x, y in ((5, 2), (6, 4), (7, 9), (8, 12)):
        c.px(x, y, '#B0202E')
    c.rect(3, 1, 9, 2, '#8A1520')
    return c.outline()


def fractured_antenna():       # Signal Wraith
    c = Canvas()
    c.line(4, 15, 9, 4, '#5A6470'); c.line(5, 15, 10, 4, '#7A8490')
    c.line(9, 4, 13, 2, '#5A6470')
    c.disk(13, 2, 1.5, '#8FFBFF', shade=False)
    c.line(2, 9, 6, 8, '#0F3B40'); c.px(3, 10, '#29DFEB'); c.px(11, 11, '#29DFEB'); c.line(10, 12, 13, 11, '#0F3B40')
    return c.outline()


def jade_token():              # Jade Duelist
    c = Canvas()
    c.disk(7.5, 7.5, 6.5, '#3FA37A')
    c.disk(7.5, 7.5, 2, (0, 0, 0, 0), shade=False)
    c.disk(7.5, 7.5, 4.5, '#2C7A5A', shade=False)
    c.disk(7.5, 7.5, 2, (0, 0, 0, 0), shade=False)
    c.rect(7, 0, 8, 2, '#C23A3A')
    c.px(4, 4, '#9FE8C8')
    return c.outline('#123A2A')


TRINKETS = {
    'tidecaller': glacial_pearl, 'anchorbound': rusted_anchor, 'wellspring': everfull_chalice, 'bilgewight': drowned_lantern,
    'reefgunner': coral_shell, 'tempest_eel': storm_scale, 'starseer': astral_compass, 'frostcomet': comet_shard,
    'prism': prism_crystal, 'glowcap': glowing_spore, 'cinderstep': cinder_pearl, 'hollow_jester': jester_bell,
    'penitent': smoking_censer, 'ravener': blood_fang, 'signal_wraith': fractured_antenna, 'jade_duelist': jade_token,
}


def spring_fed_icon():
    c = Canvas()
    for y in range(2, 15):
        w = int(4.5 * math.sin(math.pi * min(1.0, (y - 1) / 10)))
        for x in range(8 - w, 8 + w):
            c.px(x, y, dim(hexc('#6FD3E8'), 1.2 - 0.03 * y))
    c.px(6, 8, '#FFFFFF'); c.px(6, 9, '#E9FBFF')
    return c.outline('#1E4A5A')


def main():
    assets, template_path = sys.argv[1], sys.argv[2]
    preview = sys.argv[3] if len(sys.argv) > 3 else None
    template = Image.open(template_path).convert('RGBA')
    made = []
    for name, color in SHARD_COLORS.items():
        im = recolor(template, color)
        im.save(f'{assets}/textures/item/{name}_shard.png')
        made.append((f'{name}_shard', im))
    for name, fn in TRINKETS.items():
        im = fn()
        im.save(f'{assets}/textures/item/{name}_trinket.png')
        made.append((f'{name}_trinket', im))
    for name in list(SHARD_COLORS) :
        for kind in ('shard', 'trinket'):
            with open(f'{assets}/models/item/{name}_{kind}.json', 'w') as fh:
                json.dump({'parent': 'item/generated', 'textures': {'layer0': f'new_familiars:item/{name}_{kind}'}}, fh, indent=2)
                fh.write('\n')
    icon = spring_fed_icon()
    icon.save(f'{assets}/textures/mob_effect/spring_fed.png')
    made.append(('spring_fed', icon))
    if preview:
        S, cols = 96, 8
        rows_n = (len(made) + cols - 1) // cols
        out = Image.new('RGBA', (cols * (S + 12), rows_n * (S + 22)), (58, 63, 75, 255))
        d = ImageDraw.Draw(out)
        for i, (n, im) in enumerate(made):
            x, y = (i % cols) * (S + 12), (i // cols) * (S + 22)
            out.alpha_composite(im.resize((S, S), Image.NEAREST), (x, y))
            d.text((x, y + S + 3), n.replace('_', ' ')[:20], fill=(230, 230, 230))
        out.save(preview)
    print('items ok', len(made))


if __name__ == '__main__':
    main()
