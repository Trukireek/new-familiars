"""Turns the spell measurements (run/spell_measure.tsv from `gradlew runGameTestServer -PspellMeasure`) and spec.py into:
  - spell tags            data/new_familiars/tags/irons_spellbooks/spells/<familiar>/<category>.json
  - balance files         data/new_familiars/familiar_balance/<familiar>.json
  - per-spell aim tag     data/new_familiars/tags/irons_spellbooks/spells/aim_low.json
and prints a report.

Method
  * Damage per cast = total damage to a cluster of 5 dummies within the cast + 6 s, at the level familiars use (20% of max
    level), measured from the ground and from 4 blocks up, aiming at the target's eyes (Iron's default) and low.
    Area spells hit several dummies, so they score higher than single-target ones.
  * Aim: a spell aims low (aim_low tag) when that measured higher for the familiars that use it.
  * Weights inside each category: compared with the median damage of that category for that familiar,
    light (<= 0.6x median) = 3, medium = 2, heavy (>= 1.75x median) = 1. Spells that do no damage (buffs, utility)
    are weighted by cooldown: < 15 s = 3, < 60 s = 2, otherwise 1.
  * Cast speed (Alshanex's pattern): his familiars' kits come out at a median ~15 damage per second at their cast
    speeds. Each familiar's interval is set so its weighted average damage per cast lands near that, then snapped to the
    nearest of the intervals Alshanex uses. Melee familiars keep the Dragoon's 40-50 ticks.
  * Signature (Alshanex's pattern): weak signatures fire early at a higher level (Ray of Frost, Root), standard ones at
    400-500 ticks (Hiken, Megido), strong ones later, summons last at a low level (Summon Vex, Raise Dead).

usage: python3 tools/balance/balance.py <run/spell_measure.tsv> <src/main/resources>
"""
import json
import os
import statistics
import sys

sys.path.insert(0, os.path.dirname(__file__))
from spec import FAMILIARS  # noqa: E402

TSV, RES = sys.argv[1], sys.argv[2]
DATA = os.path.join(RES, 'data', 'new_familiars')
TARGET_DPS = 15.0
ALSHANEX_INTERVALS = [(30, 40), (40, 60), (50, 75), (60, 100), (80, 120), (100, 150)]

# ---- load measurements --------------------------------------------------------------------------------
meas = {}
for line in open(TSV).read().splitlines()[1:]:
    c = line.split('\t')
    spell, mode = c[0], c[1]
    meas.setdefault(spell, {'max': int(c[4]), 'cd': float(c[9]), 'cast': int(c[8])})[mode] = float(c[6])


def column(body):
    return 'ground' if body in ('ground', 'ground_melee') else 'flying'


# ---- aim: per spell, summed over the familiars that use it --------------------------------------------
gain = {}
for name, f in FAMILIARS.items():
    col = column(f['body'])
    for s in set(f['attack'] + f.get('defense', []) + [f['signature']]):
        m = meas.get(s)
        if m and f'{col}-eye' in m:
            gain[s] = gain.get(s, 0.0) + (m[f'{col}-low'] - m[f'{col}-eye'])
aim_low = sorted(s for s, g in gain.items() if g > 0 and g >= 0.1 * max(1.0, max(meas[s].get(k, 0) for k in meas[s] if '-' in k)))


def damage(spell, body):
    m = meas.get(spell)
    if not m:
        return None
    col = column(body)
    return m[f'{col}-low'] if spell in aim_low else m[f'{col}-eye']


def by_cooldown(spell):
    cd = meas.get(spell, {}).get('cd')
    if cd is None:
        return 2
    return 3 if cd < 15 else 2 if cd < 60 else 1


def weights(spells, body):
    dmg = {s: damage(s, body) for s in spells}
    hitting = [d for d in dmg.values() if d]
    med = statistics.median(hitting) if hitting else 0
    out = {}
    for s in spells:
        d = dmg[s]
        if not d:
            out[s] = by_cooldown(s)
        elif d >= 1.75 * med:
            out[s] = 1
        elif d <= 0.6 * med:
            out[s] = 3
        else:
            out[s] = 2
    return out


def snap(interval):
    return min(ALSHANEX_INTERVALS, key=lambda iv: abs((iv[0] + iv[1]) / 2 - interval))


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as fh:
        json.dump(obj, fh, indent=2)
        fh.write('\n')


report = []
for name, f in FAMILIARS.items():
    body = f['body']
    # spell tags
    cats = ['attack', 'defense', 'movement', 'support'] + [c for c in ('healing', 'buffing') if c in f]
    for cat in cats:
        values = [{'id': s, 'required': False} if not s.startswith('irons_spellbooks:') else s for s in f.get(cat, [])]
        write(os.path.join(DATA, 'tags', 'irons_spellbooks', 'spells', name, f'{cat}.json'), {'replace': False, 'values': values})

    # weights per category
    w = {}
    for cat in ('attack', 'defense', 'movement', 'support'):
        w.update(weights(f.get(cat, []), body))

    # cast speed from the weighted average damage per attack cast
    att = f['attack']
    num = sum(w[s] * (damage(s, body) or 0) for s in att)
    den = sum(w[s] for s in att) or 1
    avg = num / den
    if body.endswith('melee'):
        interval = (40, 50)
    else:
        interval = snap(avg / TARGET_DPS * 20)

    # signature timing and level
    sig = f['signature']
    sig_max = meas.get(sig, {}).get('max', 5)
    sig_dmg = damage(sig, body) or 0
    ratio = sig_dmg / avg if avg else 0
    if f.get('summon'):
        band, delay, lvl = 'summon', (2000, 3000), (1, max(1, round(sig_max * 0.4)))
    elif ratio < 1.5:
        band, delay, lvl = 'weak', (160, 300), (max(1, round(sig_max * 0.3)), max(1, round(sig_max * 0.5)))
    elif ratio < 4:
        band, delay, lvl = 'standard', (400, 500), (max(1, round(sig_max * 0.1)), max(1, round(sig_max * 0.3)))
    elif ratio < 8:
        band, delay, lvl = 'strong', (800, 1000), (1, max(1, round(sig_max * 0.2)))
    else:
        band, delay, lvl = 'ultimate', (1400, 1800), (1, max(1, round(sig_max * 0.2)))

    write(os.path.join(DATA, 'familiar_balance', f'{name}.json'), {
        'cast_interval': list(interval),
        'signature': {'spell': sig, 'delay': list(delay), 'level': list(lvl)},
        'weights': {s: v for s, v in sorted(w.items())},
    })
    misses = [s for s in att if damage(s, body) == 0 and meas.get(s, {}).get('cd') is not None]
    report.append(f"{name:14s} {body:12s} avg/cast {avg:6.1f} -> interval {interval} | signature {sig.split(':')[1]} "
                  f"{sig_dmg:.0f} dmg ({ratio:.1f}x, {band}) delay {delay} lvl {lvl}"
                  + (f" | no damage (utility): {[s.split(':')[1] for s in misses]}" if misses else ''))

write(os.path.join(DATA, 'tags', 'irons_spellbooks', 'spells', 'aim_low.json'),
      {'replace': False, 'values': [{'id': s, 'required': False} for s in aim_low]})
print('aim_low:', [s.split(':')[1] for s in aim_low])
print('\n'.join(report))
missing = sorted({s for f in FAMILIARS.values() for s in f['attack'] + [f['signature']] if s not in meas})
print('not measured:', missing)
