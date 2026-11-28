"""
Tiny toolkit for building GeckoLib familiar models in code.

A Model has bones; bones have cubes. Every cube gets its own box-UV island on a 64x64 sheet.
Each cube face is painted by a painter callback that writes pixels into named texture layers:
  "base"            -> textures/entity/<name>.png
  "glow"            -> textures/entity/<name>_glowmask.png   (fullbright parts of the base texture)
  any other layer   -> textures/entity/layers/<name>_<layer>_layer.png and ..._layer_bw.png
Tint layers are what FamiliarsLib recolors per biome or dye; their *_bw* copy is a normalized grayscale.
"""
import json
import os
import random
from PIL import Image

TEX = 64


def hexrgb(h, a=255):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def shade(c, f):
    """Multiply an RGBA color's brightness by f (alpha unchanged)."""
    return (max(0, min(255, int(c[0] * f))), max(0, min(255, int(c[1] * f))), max(0, min(255, int(c[2] * f))), c[3])


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (a[3],)


class Face:
    """One face being painted. (x, y) are face-local pixel coords, origin at top-left of the face as it appears in the texture."""

    def __init__(self, gen, name, u, v, w, h, cube):
        self.gen, self.name, self.u, self.v, self.w, self.h, self.cube = gen, name, u, v, w, h, cube

    def put(self, x, y, color, layer=None):
        if 0 <= x < self.w and 0 <= y < self.h and color is not None:
            self.gen.layer(layer or self.cube.layer).putpixel((self.u + x, self.v + y), color)

    def fill(self, color, layer=None):
        for y in range(self.h):
            for x in range(self.w):
                self.put(x, y, color, layer)

    def clear(self, layer):
        for y in range(self.h):
            for x in range(self.w):
                self.gen.layer(layer).putpixel((self.u + x, self.v + y), (0, 0, 0, 0))


# bones whose cubes are never drawn: the hitbox, and the helmet anchor FamiliarsLib's FamiliarHatLayer reads
UNPAINTED = ('hitbox', 'armorBipedHead')


class Cube:
    def __init__(self, origin, size, painter, layer='base', rotation=None, pivot=None, inflate=0.0, mirror=False):
        self.origin, self.size, self.painter, self.layer = origin, size, painter, layer
        self.rotation, self.pivot, self.inflate, self.mirror = rotation, pivot, inflate, mirror
        self.uv = None


class Bone:
    def __init__(self, name, parent=None, pivot=(0, 0, 0), rotation=None):
        self.name, self.parent, self.pivot, self.rotation = name, parent, list(pivot), rotation
        self.cubes = []


class Model:
    def __init__(self, name, identifier=None, visible_bounds=(2, 3.5, 1.25)):
        self.name = name
        self.identifier = identifier or f"geometry.{name}"
        self.bones = []
        self.by_name = {}
        self.visible_bounds = visible_bounds
        self.layers = {}
        self.layer_order = []

    # ---- building ---------------------------------------------------------------------------
    def bone(self, name, parent=None, pivot=(0, 0, 0), rotation=None):
        b = Bone(name, parent, pivot, rotation)
        self.bones.append(b)
        self.by_name[name] = b
        return b

    def cube(self, bone, origin, size, painter, **kw):
        c = Cube(list(origin), list(size), painter, **kw)
        self.by_name[bone].cubes.append(c)
        return c

    def hat(self, parent, pivot, size):
        """Cosmetic helmet slot like Alshanex's familiars: an undrawn bone whose pivot is the bottom-centre of the
        head and whose cube size is the head size (GeckoLib scales the vanilla helmet to it)."""
        self.bone('armorBipedHead', parent, pivot)
        x, y, z = pivot
        w, h, d = size
        self.cube('armorBipedHead', (x - w / 2, y, z - d / 2), size, None)

    def layer(self, name):
        if name not in self.layers:
            self.layers[name] = Image.new('RGBA', (TEX, TEX), (0, 0, 0, 0))
            self.layer_order.append(name)
        return self.layers[name]

    # ---- UV packing (shelf packer over box-UV islands) --------------------------------------
    def _pack(self):
        """First-fit packing of box-UV islands on an occupancy grid (largest first)."""
        cubes = [c for b in self.bones for c in b.cubes if b.name not in UNPAINTED]
        islands = []
        for c in cubes:
            w, h, d = (max(0, round(s)) for s in c.size)
            islands.append((c, 2 * (w + d), d + h, w, h, d))
        islands.sort(key=lambda t: (-(t[1] * t[2]), -t[1]))
        used = [[False] * TEX for _ in range(TEX)]

        def cells(x, y, w, h, d):
            # only the six face rectangles of a box-UV island are actually used
            yield from ((x + i, y + j) for j in range(d) for i in range(d, d + 2 * w))
            yield from ((x + i, y + d + j) for j in range(h) for i in range(2 * (w + d)))

        for c, iw, ih, w, h, d in islands:
            if iw == 0 or ih == 0:
                c.uv = (0, 0)
                continue
            placed = False
            for y in range(TEX - ih + 1):
                for x in range(TEX - iw + 1):
                    if all(not used[cy][cx] for cx, cy in cells(x, y, w, h, d)):
                        for cx, cy in cells(x, y, w, h, d):
                            used[cy][cx] = True
                        c.uv = (x, y)
                        placed = True
                        break
                if placed:
                    break
            if not placed:
                raise ValueError(f"{self.name}: texture atlas overflow")

    def _faces(self, c):
        """Per-face (u, v, w, h) for box UV, Blockbench/Bedrock layout."""
        w, h, d = (max(0, round(s)) for s in c.size)
        u, v = c.uv
        return {
            'east': (u, v + d, d, h),
            'north': (u + d, v + d, w, h),
            'west': (u + d + w, v + d, d, h),
            'south': (u + 2 * d + w, v + d, w, h),
            'up': (u + d, v, w, d),
            'down': (u + d + w, v, w, d),
        }

    # ---- output ---------------------------------------------------------------------------
    def build(self):
        self.layer('base')
        self._pack()
        for b in self.bones:
            for c in b.cubes:
                if b.name in UNPAINTED:
                    continue
                for fname, (u, v, w, h) in self._faces(c).items():
                    if w and h:
                        c.painter(Face(self, fname, u, v, w, h, c))

    def geo_json(self):
        bones = []
        for b in self.bones:
            jb = {'name': b.name}
            if b.parent:
                jb['parent'] = b.parent
            jb['pivot'] = b.pivot
            if b.rotation:
                jb['rotation'] = b.rotation
            cubes = []
            for c in b.cubes:
                jc = {'origin': c.origin, 'size': c.size}
                if c.pivot is not None:
                    jc['pivot'] = c.pivot
                if c.rotation:
                    jc['rotation'] = c.rotation
                if c.inflate:
                    jc['inflate'] = c.inflate
                if b.name in UNPAINTED:
                    jc['uv'] = {}
                else:
                    uv = {}
                    for fname, (u, v, w, h) in self._faces(c).items():
                        if fname == 'down':
                            uv[fname] = {'uv': [u, v + h], 'uv_size': [w, -h]}
                        else:
                            uv[fname] = {'uv': [u, v], 'uv_size': [w, h]}
                    jc['uv'] = uv
                cubes.append(jc)
            if cubes:
                jb['cubes'] = cubes
            bones.append(jb)
        vw, vh, vo = self.visible_bounds
        return {
            'format_version': '1.12.0',
            'minecraft:geometry': [{
                'description': {
                    'identifier': self.identifier,
                    'texture_width': TEX, 'texture_height': TEX,
                    'visible_bounds_width': vw, 'visible_bounds_height': vh, 'visible_bounds_offset': [0, vo, 0],
                },
                'bones': bones,
            }],
        }

    def save(self, assets_dir, tint_defaults=None, eyes_layer='eyes'):
        """Writes geo, base texture, glowmask, and every tint layer (+ _bw)."""
        self.build()
        os.makedirs(f"{assets_dir}/geo", exist_ok=True)
        os.makedirs(f"{assets_dir}/textures/entity/layers", exist_ok=True)
        with open(f"{assets_dir}/geo/{self.name}.geo.json", 'w') as f:
            json.dump(self.geo_json(), f, indent=2)
        self.layers['base'].save(f"{assets_dir}/textures/entity/{self.name}.png")
        if 'glow' in self.layers:
            self.layers['glow'].save(f"{assets_dir}/textures/entity/{self.name}_glowmask.png")
        for name in self.layer_order:
            if name in ('base', 'glow'):
                continue
            img = self.layers[name]
            img.save(f"{assets_dir}/textures/entity/layers/{self.name}_{name}_layer.png")
            to_bw(img).save(f"{assets_dir}/textures/entity/layers/{self.name}_{name}_layer_bw.png")
            # Glowing layers (FamiliarColorLayer.glowing()) need a matching _glowmask for GeckoLib's emissive pass;
            # without one the pass draws the whole model black. Same file pairs as Alshanex's eye layers.
            img.save(f"{assets_dir}/textures/entity/layers/{self.name}_{name}_layer_glowmask.png")
            to_bw(img).save(f"{assets_dir}/textures/entity/layers/{self.name}_{name}_layer_bw_glowmask.png")
        return self

    def composite(self, tints=None):
        """Preview texture: base + every layer (optionally tinted bw layers) + glow."""
        tints = tints or {}
        out = self.layers['base'].copy()
        for name in self.layer_order:
            if name in ('base', 'glow'):
                continue
            img = self.layers[name]
            if name in tints:
                img = tint(to_bw(img), hexrgb(tints[name]))
            out.alpha_composite(img)
        return out


def to_bw(img):
    """Grayscale copy for FamiliarsLib tinting: the layer's dominant (median) shade maps to ~light gray (230) so a
    tint shows its true color; brighter details (trim, highlights) clip toward white, darker details stay darker."""
    px = list(img.getdata())
    lum = sorted(0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in px if p[3])
    mid = lum[len(lum) // 2] if lum else 255
    k = 230.0 / max(1.0, mid)
    out = Image.new('RGBA', img.size)
    out.putdata([(lambda g: (g, g, g, p[3]))(min(255, int((0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]) * k))) if p[3] else (0, 0, 0, 0) for p in px])
    return out


def tint(img, color):
    out = Image.new('RGBA', img.size)
    out.putdata([(p[0] * color[0] // 255, p[1] * color[1] // 255, p[2] * color[2] // 255, p[3]) for p in img.getdata()])
    return out


# ---- painters -----------------------------------------------------------------------------------
def shaded(color, outline=None, top=1.12, bottom=0.82, sides=0.9, noise=0.06, seed=0, layer=None, edge=0.88):
    """Flat material with Alshanex-style soft shading: lighter top face, darker bottom, slight pixel noise, optional rim."""
    base = hexrgb(color) if isinstance(color, str) else color
    rim = (hexrgb(outline) if isinstance(outline, str) else outline) if outline else None

    def paint(f):
        rnd = random.Random(hash((seed, f.u, f.v, f.name)))
        k = {'up': top, 'down': bottom, 'east': sides, 'west': sides}.get(f.name, 1.0)
        for y in range(f.h):
            for x in range(f.w):
                c = shade(base, k * (1 + rnd.uniform(-noise, noise)))
                if f.name not in ('up', 'down'):
                    c = shade(c, 1.06 - 0.16 * (y / max(1, f.h - 1)))  # vertical gradient
                if edge and f.w > 2 and f.h > 2 and (x in (0, f.w - 1) or y in (0, f.h - 1)):
                    c = shade(c, edge)  # soft pixel outline around each face
                if rim and f.name not in ('up', 'down') and (y == f.h - 1):
                    c = rim
                f.put(x, y, c, layer)
    return paint


def combine(*painters):
    def paint(f):
        for p in painters:
            p(f)
    return paint


def on_faces(faces, painter):
    def paint(f):
        if f.name in faces:
            painter(f)
    return paint


def pixels(face_name, rows, palette, layer=None, anchor='center'):
    """Stamp a small pixel pattern (list of strings; '.' = skip) onto one face."""
    def paint(f):
        if f.name != face_name:
            return
        ph, pw = len(rows), max(len(r) for r in rows)
        ox = (f.w - pw) // 2 if anchor == 'center' else 0
        oy = (f.h - ph) // 2 if anchor in ('center',) else (0 if anchor == 'top' else f.h - ph)
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch != '.' and ch in palette:
                    col, lay = palette[ch] if isinstance(palette[ch], tuple) and len(palette[ch]) == 2 and isinstance(palette[ch][1], str) else (palette[ch], None)
                    f.put(ox + x, oy + y, hexrgb(col) if isinstance(col, str) else col, lay or layer)
    return paint


# ---- shared face / glow helpers -------------------------------------------------------------------
def glow_put(f, x, y, color):
    """Paint a fullbright pixel: base texture + glowmask."""
    f.put(x, y, color, 'base')
    f.put(x, y, color, 'glow')


def face_opening(material, rect, face_color, eyes, eye_color, clear_layer=None, eye_h=2, face_name='north',
                 shadow_top=True):
    """Material on every face, plus a dark face opening (x0, y0, x1, y1 inclusive) with eyes on the front face.
    Eyes go to the 'eyes' tint layer. If the material lives on a tint layer, those pixels are cleared there."""
    fc = hexrgb(face_color) if isinstance(face_color, str) else face_color
    ec = hexrgb(eye_color) if isinstance(eye_color, str) else eye_color

    def paint(f):
        material(f)
        if f.name != face_name:
            return
        x0, y0, x1, y1 = rect
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                if clear_layer:
                    f.put(x, y, (0, 0, 0, 0), clear_layer)
                c = shade(fc, 0.75) if (shadow_top and y == y0) else fc
                f.put(x, y, c, 'base')
        for (ex, ey) in eyes:
            for k in range(eye_h):
                f.put(ex, ey + k, ec if k == 0 else shade(ec, 0.85), 'eyes')
    return paint


def lines(face_names, coords, color, layer=None, glow=False):
    """Draw specific pixels on given faces. coords: callable(f) -> iterable of (x, y)."""
    col = hexrgb(color) if isinstance(color, str) else color

    def paint(f):
        if f.name not in face_names:
            return
        for x, y in coords(f):
            if glow:
                glow_put(f, x, y, col)
            else:
                f.put(x, y, col, layer)
    return paint
