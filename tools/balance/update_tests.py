"""Rewrites the expected compendium spell counts in NFGameTests from spec.py. usage: python3 update_tests.py <project root>"""
import os
import re
import sys

sys.path.insert(0, os.path.dirname(__file__))
from spec import FAMILIARS  # noqa: E402

EXTRA = {'riftwalker': ['irons_spellbooks:shadow_slash']}
lines = []
for k, f in FAMILIARS.items():
    spells = []
    for c in ('attack', 'defense', 'movement', 'support', 'healing', 'buffing'):
        spells += f.get(c, [])
    spells += EXTRA.get(k, []) + [f['signature']]
    lines.append(f'        map.put("{k}", new Object[]{{NFEntities.{k.upper()}_PET, {len(dict.fromkeys(spells))}}});')
p = os.path.join(sys.argv[1], 'src/gametest/java/com/newfamiliars/gametest/NFGameTests.java')
s = open(p).read()
s = re.sub(r'        map\.put\("aeromancer".*?map\.put\("jade_duelist"[^\n]*\n', lambda m: '\n'.join(lines) + '\n', s, flags=re.S)
open(p, 'w').write(s)
