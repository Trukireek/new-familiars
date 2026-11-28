import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import aeromancer
import anims as A

ASSETS = sys.argv[1]          # .../src/main/resources/assets/new_familiars
REF_ANIMS = sys.argv[2]       # Alshanex animations dir
PREVIEW = sys.argv[3] if len(sys.argv) > 3 else None

m = aeromancer.build()
m.hat('body', (0, 4, 0), (8, 8, 8))
m = m.save(ASSETS)

# Animations: Lightning Mage set (flying caster rig), minus its weapon bone, plus scarf ripple.
ref = A.load(f"{REF_ANIMS}/mage_pet.animation.json")
an = A.adapt(ref, 'mage_pet', 'aeromancer_pet', keep_bones={'body', 'left_arm', 'right_arm', 'hat'})
for name in an['animations']:
    L = A.anim_length(an, name)
    fast = name in ('walk', 'skill', 'long_cast', 'continuous')
    amp = 14 if fast else 8
    if name in ('sleep',):
        # tails droop while asleep
        A.add_track(an, name, 'scarf_left', 'rotation', {'0': {'vector': [0, 0, 0]}, str(L): {'vector': [35, 0, 0]}})
        A.add_track(an, name, 'scarf_right', 'rotation', {'0': {'vector': [0, 0, 0]}, str(L): {'vector': [40, 0, 0]}})
        continue
    if name == 'spawn':
        continue
    A.add_track(an, name, 'scarf_left', 'rotation', A.wave(L, (amp, 4, 0)))
    A.add_track(an, name, 'scarf_left_end', 'rotation', A.wave(L, (amp * 1.3, 0, 0), phase=1.2))
    A.add_track(an, name, 'scarf_right', 'rotation', A.wave(L, (amp, -4, 0), phase=0.7))
    A.add_track(an, name, 'scarf_right_end', 'rotation', A.wave(L, (amp * 1.3, 0, 0), phase=1.9))
os.makedirs(f"{ASSETS}/animations", exist_ok=True)
A.save(an, f"{ASSETS}/animations/aeromancer_pet.animation.json")

if PREVIEW:
    m.composite().save(f"{PREVIEW}/aeromancer_default.png")
    for biome, col in {'hills': '#A8C8A0', 'savanna': '#D8C27A', 'forest': '#3E6B3A', 'gravelly': '#6B7480'}.items():
        m.composite({'robe': col, 'scarf': col}).save(f"{PREVIEW}/aeromancer_{biome}.png")
print("aeromancer ok")
