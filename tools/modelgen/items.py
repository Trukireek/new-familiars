"""Item textures (shards, trinkets) and mob effect icons, 16x16 like Alshanex's.
Shards: Alshanex's shard pixel map (used with permission) recolored per familiar.
Trinkets / effect icons: original pixel art drawn from the item names in the design doc.
usage: python3 items.py <assets/new_familiars dir> <alshanex shard template png> [preview png]"""
import os
import sys
from PIL import Image, ImageDraw


def rgb(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def draw(rows, palette):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), rgb(palette[ch]) + (255,))
    return im


# ---- shards: recolor the template by luminance onto a ramp built from one base color ----------------
SHARD_COLORS = {
    'aeromancer': '#A9C99A', 'geomancer': '#B5702A', 'riftwalker': '#A070FF', 'inquisitor': '#F5B84A',
    'stormcaller': '#3557B8', 'volcanist': '#D2381A', 'blightweaver': '#5E8A2A', 'cryomancer': '#BFE9FF',
    'soulbinder': '#6E2E7E', 'runekeeper': '#C9B07A', 'seraph': '#FFF4EA', 'rimeblood': '#C02838',
}


def recolor(template, base):
    b = rgb(base)
    out = Image.new('RGBA', template.size)
    px = template.load()
    lums = [0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in (px[x, y] for y in range(template.height) for x in range(template.width)) if p[3]]
    lo, hi = min(lums), max(lums)
    for y in range(template.height):
        for x in range(template.width):
            p = px[x, y]
            if not p[3]:
                continue
            t = (0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] - lo) / max(1, hi - lo)
            if t < 0.55:  # dark -> base
                k = t / 0.55
                c = tuple(int(b[i] * (0.22 + 0.78 * k)) for i in range(3))
            else:         # base -> near white highlight
                k = (t - 0.55) / 0.45
                c = tuple(int(b[i] + (255 - b[i]) * k * 0.85) for i in range(3))
            out.putpixel((x, y), c + (255,))
    return out


# ---- trinkets ------------------------------------------------------------------------------------
TRINKETS = {
    # Gale Pinwheel: four sage/cream vanes on a wooden stick
    'aeromancer': ([
        "................",
        "......oo........",
        ".....oAAo..oo...",
        ".....oAAAooBBo..",
        "......oAAoBBBo..",
        "..oo...oAcBBo...",
        ".oCCoo.ocyoo....",
        ".oCCCCocyyc.....",
        "..oCCCoyDDo.....",
        "...ooooDDDDo....",
        "......ow.oDDo...",
        ".....ow...oo....",
        "....ow..........",
        "...ow...........",
        "..ow............",
        "................"],
        {'o': '#3B4A36', 'A': '#A9C99A', 'B': '#EFE6CC', 'C': '#EFE6CC', 'D': '#A9C99A', 'c': '#B5995A', 'y': '#E0C27A', 'w': '#8A6A44'}),
    # Heartstone Geode: cracked stone sphere with amber crystals inside
    'geomancer': ([
        "................",
        ".....oooooo.....",
        "....oSSSSSSo....",
        "...oSsssssSSo...",
        "..oSsoooooosSo..",
        "..oSoAaAAaAosSo.",
        ".oSsoaAYYAaAosSo",
        ".oSoAAYWYAAAosSo",
        ".oSoaAYYAAaAosSo",
        ".oSsoAaAAAAoosSo",
        "..oSsooaAAoossSo",
        "..oSSssoooossSo.",
        "...oSSSssssSSo..",
        "....ooSSSSSoo...",
        "......oooooo....",
        "................"],
        {'o': '#3A2E22', 'S': '#B39A72', 's': '#8D7A5C', 'A': '#FFB000', 'a': '#C97A00', 'Y': '#FFD56A', 'W': '#FFF4C8'}),
    # Charged Pearl: violet pearl with a lightning crack
    'riftwalker': ([
        "................",
        "................",
        ".....oooooo.....",
        "....oPPPPPPo....",
        "...oPpWPPPPPo...",
        "..oPpWWPPYPPPo..",
        "..oPpWPPPYYPPo..",
        "..oPPPPPYYPPPo..",
        "..oPPPPPPYYPPo..",
        "..oPPPPPYYPPdo..",
        "..oPPPPPYPPPdo..",
        "...oPPPPPPPdo...",
        "....oddPPddo....",
        ".....oooooo.....",
        "................",
        "................"],
        {'o': '#1A1030', 'P': '#7B4FD0', 'p': '#A27BEA', 'W': '#E8DAFF', 'Y': '#F2E9FF', 'd': '#4E2E94'}),
    # Sunforged Censer: golden incense burner on a chain with a holy flame
    'inquisitor': ([
        ".......oo.......",
        ".......oc.......",
        ".......co.......",
        ".......oc.......",
        "......oGGo......",
        ".....oGgGGo.....",
        "....oFfFFfFo....",
        "...oGFYYYYFGo...",
        "..oGGGGGGGGGGo..",
        "..oGgGGGgGGGgo..",
        "..ogGGGGGGGGgo..",
        "...ogGGGGGGgo...",
        "....oggGGggo....",
        "......oGGo......",
        ".....oggggo.....",
        "................"],
        {'o': '#5A3A0A', 'c': '#9C8A5A', 'G': '#E3B23C', 'g': '#B07D1E', 'F': '#FF8A1A', 'f': '#FFC44A', 'Y': '#FFF2B0'}),
    # Bottled Squall: glass bottle holding a storm cloud and a spark
    'stormcaller': ([
        "......oooo......",
        "......oKKo......",
        "......oooo......",
        ".......ob.......",
        "......obbo......",
        ".....oCCCbo.....",
        "....oCDCCCCo....",
        "...oCDDCCDCbo...",
        "...oCCDDCCCbo...",
        "...obCCYCCCbo...",
        "...obbbYYbbbo...",
        "...obbbbYbbbo...",
        "...obbbbbbbbo...",
        "....obbbbbbo....",
        ".....oooooo.....",
        "................"],
        {'o': '#2A3346', 'K': '#8A6A44', 'b': '#A7C4E6', 'C': '#D9DEE8', 'D': '#8B93A3', 'Y': '#FFF27A'}),
    # Cooled Core: dark obsidian cube with a dimmed ember center
    'volcanist': ([
        "................",
        "................",
        "...oooooooooo...",
        "..oKKKKKKKKKKo..",
        "..oKkKKKKKKkKo..",
        "..oKKkkKKkkKKo..",
        "..oKKkrrrrkKKo..",
        "..oKKkrRRrkKKo..",
        "..oKKkrRRrkKKo..",
        "..oKKkrrrrkKKo..",
        "..oKKkkKKkkKKo..",
        "..oKkKKKKKKkKo..",
        "..oKKKKKKKKKKo..",
        "...oooooooooo...",
        "................",
        "................"],
        {'o': '#0C0A10', 'K': '#2A2430', 'k': '#3E3646', 'r': '#7A2E18', 'R': '#C2561E'}),
    # Rotten Heartwood: heart-shaped bark chunk with fungus and sickly spots
    'blightweaver': ([
        "................",
        "..oooo....oooo..",
        ".oWWWWo..oWWWWo.",
        "oWwWWWWooWWWwWWo",
        "oWWMMWWWWWWWWwWo",
        "oWMMMMWWWwWWWWWo",
        "oWWMSMWWWWWWRRWo",
        ".oWWWWWwWWWRRRo.",
        ".oWWwWWWWWWWRSo.",
        "..oWWWWWWwWWWo..",
        "...oWWwWWWWWo...",
        "....oWWWWWWo....",
        ".....oWWWwo.....",
        "......oWWo......",
        ".......oo.......",
        "................"],
        {'o': '#1E160E', 'W': '#4A3826', 'w': '#2E2216', 'M': '#5E6B3A', 'R': '#B3302A', 'S': '#D8F27A'}),
    # Crown of Rime: white band with three stepped icicles
    'cryomancer': ([
        "................",
        ".......oo.......",
        ".......oIo......",
        "......oIIo......",
        "...o..oIio..o...",
        "..oIo.oIio.oIo..",
        "..oIio.oIIo.oIo.",
        "..oIIioIIIioIIo.",
        ".oWWWWWWWWWWWWo.",
        ".oWwWBWWWWBWwWo.",
        ".oWWWWWWWWWWWWo.",
        ".owwwwwwwwwwwwo.",
        "..oooooooooooo..",
        "................",
        "................",
        "................"],
        {'o': '#2A4A63', 'I': '#BFE7F7', 'i': '#8CCDEA', 'W': '#F4F8FB', 'w': '#C9D6E0', 'B': '#5FC8FF'}),
    # Crimson Lantern: copper cage with a crimson soul
    'soulbinder': ([
        "......oooo......",
        ".....oc..co.....",
        "......oooo......",
        ".....oCCCCo.....",
        "....oCCCCCCo....",
        "....oCRRRRCo....",
        "....oCRSSRCo....",
        "....oCRSSRCo....",
        "....oCRSSRCo....",
        "....oCRRRRCo....",
        "....oCCCCCCo....",
        ".....oCCCCo.....",
        "......oooo......",
        "................",
        "................",
        "................"],
        {'o': '#3A1E10', 'c': '#8A4F2A', 'C': '#B0693A', 'R': '#C21E3A', 'S': '#FF8A9A'}),
    # Inscribed Tablet: small sandstone tablet with a glowing rune
    'runekeeper': ([
        "................",
        "....ooooooo.....",
        "...oSSSSSSSo....",
        "...oSsSSSSSSo...",
        "...oSSRSSSRSo...",
        "...oSSSRSRSSo...",
        "...oSSSSRSSSo...",
        "...oSSSRSRSSo...",
        "...oSSRSSSRSo...",
        "...oBBBBBBBBo...",
        "...oSSSSSSsSo...",
        "...oSsSSSSSSo...",
        "...oSSSSSSSSo...",
        "....oooooooo....",
        "................",
        "................"],
        {'o': '#4A3A22', 'S': '#D8C79A', 's': '#B8A67A', 'R': '#FFB347', 'B': '#9C6B32'}),
    # Sunrise Halo: thin golden ring with short sun rays
    'seraph': ([
        "................",
        ".......y........",
        "..y....y....y...",
        "...y.......y....",
        ".....oGGGGo.....",
        "....oGgoooGo....",
        "...oGo....oGo...",
        "yy.oG......Go.yy",
        "...oGo....oGo...",
        "....oGgoooGo....",
        ".....oGGGGo.....",
        "...y.......y....",
        "..y....y....y...",
        ".......y........",
        "................",
        "................"],
        {'o': '#8A6420', 'G': '#F2CC5A', 'g': '#FFF0A8', 'y': '#FFE08A'}),
    # Frozen Heart: crimson heart encased in ice
    'rimeblood': ([
        "................",
        "..IIII....IIII..",
        ".IiiiiI..IiiiiI.",
        "IiooooiIIiooooiI",
        "IioRRRoiioRRRoiI",
        "IioRrRRooRRRRoiI",
        "IioRRRRRRRRRRoiI",
        ".IioRRRRRRRRoiI.",
        ".IiioRRRRRRoiiI.",
        "..IiioRRRRoiiI..",
        "...IiioRRoiiI...",
        "....IiiooiiI....",
        ".....IiiiiI.....",
        "......IiiI......",
        ".......II.......",
        "................"],
        {'I': '#8CCDEA', 'i': '#DDF3FB', 'o': '#4A0E18', 'R': '#C02838', 'r': '#FF7A8A'}),
}

# ---- mob effect icons ----------------------------------------------------------------------------------
EFFECTS = {
    # Feather's Blessing: cream feather
    'feathers_blessing': ([
        "................",
        "...........oo...",
        "..........oCCo..",
        ".........oCCCo..",
        "........oCcCCo..",
        ".......oCCcCo...",
        "......oCCcCCo...",
        ".....oCCcCCo....",
        "....oCCcCCo.....",
        "....oCcCCo......",
        "...oCcCCo.......",
        "...ocCoo........",
        "..oqoo..........",
        ".oqo............",
        ".oo.............",
        "................"],
        {'o': '#5A5040', 'C': '#EFE6CC', 'c': '#CFC2A0', 'q': '#B5995A'}),
    # Rockproof: grey boulder with a crack
    'rockproof': ([
        "................",
        "................",
        ".....ooooo......",
        "...ooSSSSSoo....",
        "..oSSsSSSSSSo...",
        "..oSSSSSdSSSSo..",
        ".oSSSSSSdSSSSo..",
        ".oSsSSSSSdSSSSo.",
        ".oSSSSSSdSSSsSo.",
        ".oSSSSSSSdSSSSo.",
        ".oSSsSSSSSSSSSo.",
        "..oSSSSSSSSsSo..",
        "...oSSSSSSSSo...",
        "....oooooooo....",
        "................",
        "................"],
        {'o': '#3A332A', 'S': '#A3967E', 's': '#C9BC9E', 'd': '#5A5040'}),
    # Eye of the Storm: storm cloud with a lightning eye
    'eye_of_the_storm': ([
        "................",
        "................",
        ".....ooooo......",
        "...ooCCCCCoo....",
        "..oCCCCCCCCCo...",
        ".oCCCoooooCCCo..",
        ".oCCoBBYBBoCCo..",
        ".oCCoBYYYBoCCo..",
        ".oCCoBBYBBoCCo..",
        ".oCCCoooooCCCo..",
        "..oCCCCCCCCCo...",
        "...ooooYoooo....",
        "......YY........",
        ".....YY.........",
        "......Y.........",
        "................"],
        {'o': '#2A3346', 'C': '#8B93A3', 'B': '#A8E4FF', 'Y': '#FFF27A'}),
    # Cold Blood: crimson droplet with frost
    'cold_blood': ([
        "................",
        ".......o........",
        "......oRo.......",
        "......oRo.......",
        ".....oRRRo......",
        ".....oRRRo......",
        "....oRRRRRo.....",
        "....oRrRRRo.....",
        "...oRRrRRRRo....",
        "...oRRRRRRRo....",
        "...oRRRRRRRo....",
        "...oIRRRRRIo....",
        "....oIIRIIo.....",
        ".....ooooo......",
        "................",
        "................"],
        {'o': '#4A0E18', 'R': '#C02838', 'r': '#FF7A8A', 'I': '#DDF3FB'}),
}


def pinwheel():
    """Gale Pinwheel: four curled vanes (sage / cream alternating) around a brass pin, on a wooden stick."""
    import math
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    cx, cy = 9.5, 6.5
    vane = [rgb('#A9C99A'), rgb('#EFE6CC')]
    for y in range(16):
        for x in range(16):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            r = math.hypot(dx, dy)
            a = (math.degrees(math.atan2(dy, dx)) + 360) % 360
            q, frac = int(a // 90), (a % 90) / 90
            if r <= 1.6 + 4.6 * frac and r <= 6.2:
                c = vane[q % 2]
                c = tuple(int(v * (0.82 + 0.18 * frac)) for v in c)
                im.putpixel((x, y), c + (255,))
    for i, (x, y) in enumerate([(8, 8), (7, 9), (7, 10), (6, 11), (5, 12), (5, 13), (4, 14)]):
        im.putpixel((x, y), rgb('#8A6A44' if i % 2 else '#6E5236') + (255,))
    out = im.copy()
    for y in range(16):
        for x in range(16):
            if im.getpixel((x, y))[3] == 0 and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and im.getpixel((x + dx, y + dy))[3]
                                                   for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out.putpixel((x, y), rgb('#3B4A36') + (255,))
    out.putpixel((9, 6), rgb('#E0C27A') + (255,))
    out.putpixel((9, 7), rgb('#B5995A') + (255,))
    return out


def main():
    assets, template_path = sys.argv[1], sys.argv[2]
    preview = sys.argv[3] if len(sys.argv) > 3 else None
    item_dir = f"{assets}/textures/item"
    os.makedirs(item_dir, exist_ok=True)
    os.makedirs(f"{assets}/textures/mob_effect", exist_ok=True)
    template = Image.open(template_path).convert('RGBA')
    made = []
    for name, color in SHARD_COLORS.items():
        im = recolor(template, color)
        im.save(f"{item_dir}/{name}_shard.png")
        made.append((f"{name}_shard", im))
    for name, (rows, pal) in TRINKETS.items():
        im = pinwheel() if name == 'aeromancer' else draw(rows, pal)
        im.save(f"{item_dir}/{name}_trinket.png")
        made.append((f"{name}_trinket", im))
    for name, (rows, pal) in EFFECTS.items():
        im = draw(rows, pal)
        im.save(f"{assets}/textures/mob_effect/{name}.png")
        made.append((name, im))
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
