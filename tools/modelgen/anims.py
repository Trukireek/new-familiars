"""Animation helpers: start from one of Alshanex's familiar animation sets (used with permission)
and adapt it to a new rig: drop tracks for bones the new model lacks, rename bones, add tracks for new parts."""
import copy
import json
import math


def load(path):
    with open(path) as f:
        return json.load(f)


def adapt(ref, prefix_from, prefix_to, keep_bones, rename=None):
    """Copy every animation from `ref`, renaming 'animation.<prefix_from>.x' -> 'animation.<prefix_to>.x' isn't needed by
    GeckoLib (it plays by the short name), so names are kept as-is. Only tracks for bones in keep_bones survive."""
    rename = rename or {}
    out = {'format_version': ref.get('format_version', '1.8.0'), 'animations': {}}
    for name, anim in ref['animations'].items():
        a = copy.deepcopy(anim)
        bones = {}
        for bone, tracks in a.get('bones', {}).items():
            bone = rename.get(bone, bone)
            if bone in keep_bones:
                bones[bone] = tracks
        a['bones'] = bones
        out['animations'][name] = a
    return out


def wave(length, axis_amp, phase=0.0, steps=8, offset=(0, 0, 0)):
    """Looping sine keyframes for a rotation track: axis_amp = (ax, ay, az) degrees."""
    keys = {}
    for i in range(steps + 1):
        t = length * i / steps
        s = math.sin(2 * math.pi * i / steps + phase)
        keys[f"{t:.4f}".rstrip('0').rstrip('.') or '0'] = {
            'vector': [round(offset[j] + axis_amp[j] * s, 3) for j in range(3)]
        }
    return keys


def add_track(anims, anim_name, bone, channel, keys):
    a = anims['animations'].get(anim_name)
    if a is None:
        return
    a.setdefault('bones', {}).setdefault(bone, {})[channel] = keys


def anim_length(anims, name, default=1.0):
    a = anims['animations'].get(name, {})
    return float(a.get('animation_length', default))


def save(anims, path):
    with open(path, 'w') as f:
        json.dump(anims, f, indent=2)
