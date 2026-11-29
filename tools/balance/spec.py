"""Spell setup for every familiar. Source of truth for the spell tags and tools/balance/balance.py.

body: ground | flying | flying_melee | ground_melee  (which measurement column applies, and melee cast speed)
Spell ids without a namespace are Iron's Spells.
"""

I = 'irons_spellbooks:'
W = 'wind_spellbooks:'
G = 'gtbcs_geomancy_plus:'
S = 'somakespells:'
H = 'hazennstuff:'
A = 'apprenticecodex:'
D = 'discerning_the_eldritch:'


def ids(*names):
    return [n if ':' in n else I + n for n in names]


FAMILIARS = {
    # ---------------- original 12 ----------------
    'aeromancer': dict(body='flying', attack=ids(W + 'wind_blade', W + 'tornado', A + 'feather_rush', W + 'iron_slash'),
                       defense=ids('gust'), movement=ids(W + 'wind_jump'), support=ids(W + 'tailwind', 'slow', 'evasion'),
                       signature=S + 'storm_aura'),
    'geomancer': dict(body='ground', attack=ids(G + 'dripstone_bolt', G + 'fissure', G + 'eroding_boulder'),
                      defense=ids(G + 'petrivise'), movement=ids(G + 'seismic_surf'), support=ids(G + 'geo_conductor', S + 'earthbound'),
                      signature=G + 'pillar_of_the_resounding_earth'),
    'riftwalker': dict(body='flying_melee', attack=ids('chain_lightning', 'electrocute', 'shadow_slash', S + 'lightning_spear'),
                       defense=ids('shockwave'), movement=ids('volt_strike', 'teleport'), support=ids('evasion'),
                       signature=D + 'esoteric_edge'),
    'inquisitor': dict(body='ground', attack=ids('fireball', 'firebolt', 'fire_breath', 'sunbeam', 'guiding_bolt', 'wisp'),
                       defense=ids('heat_surge'), movement=ids('burning_dash'), support=[],
                       signature=G + 'solar_beam'),
    'stormcaller': dict(body='flying', attack=ids(W + 'tornado', W + 'aeropic', 'chain_lightning', 'ball_lightning'),
                        defense=ids('shockwave', 'gust'), movement=ids('volt_strike'), support=ids('charge'),
                        signature=S + 'thunder_cloud'),
    'volcanist': dict(body='ground', attack=ids('magma_bomb', 'fireball', 'blaze_storm', G + 'fissure', G + 'eroding_boulder'),
                      defense=ids('heat_surge', G + 'petrivise'), movement=[], support=ids(G + 'tremor_step'),
                      signature=S + 'firestorm_vortex'),
    'blightweaver': dict(body='ground', attack=ids('poison_splash', 'poison_breath', 'acid_orb', 'sculk_tentacles', 'eldritch_blast', H + 'thorn_chakram'),
                         defense=[], movement=[], support=ids('blight', 'slow'),
                         signature=S + 'funeral_bloom'),
    'cryomancer': dict(body='flying', attack=ids(W + 'tornado', W + 'wind_blade', 'cone_of_cold', 'ice_spikes', H + 'ice_arrow'),
                       defense=ids('frostwave', 'gust'), movement=ids(W + 'wind_jump'), support=ids('frostbite'),
                       signature=H + 'hailstorm'),
    'soulbinder': dict(body='ground', attack=ids('devour', 'ray_of_siphoning', 'blood_needles', 'sonic_boom', 'eldritch_blast', 'sculk_tentacles'),
                       defense=[], movement=ids('blood_step'), support=ids('heartstop'),
                       signature=S + 'crimson_marionette'),
    'runekeeper': dict(body='ground', attack=ids('fang_strike', G + 'pillar_of_the_resounding_earth', G + 'dripstone_bolt', D + 'guardians_gaze'),
                       defense=ids('fang_ward', G + 'petrivise'), movement=[], support=ids(G + 'geo_conductor'),
                       signature=A + 'heavenly_fist'),
    'seraph': dict(body='flying', attack=ids('guiding_bolt', 'wisp', W + 'wind_blade'), defense=ids('gust'), movement=[],
                   support=ids('haste'), healing=ids('healing_circle', 'blessing_of_life'), buffing=ids('fortify'),
                   signature=S + 'sovereign_armory'),
    'rimeblood': dict(body='ground', attack=ids('ice_spikes', 'icicle', 'blood_needles', 'blood_slash', 'ray_of_siphoning', D + 'glacial_edge'),
                      defense=[], movement=ids('blood_step'), support=ids('frostbite'),
                      signature=S + 'halberd_strike'),

    # ---------------- new 16 ----------------
    'tidecaller': dict(body='ground', attack=ids(S + 'water_ball', S + 'water_spear', S + 'sea_serpent_jet', 'icicle', 'cone_of_cold'),
                       defense=ids('frostwave'), movement=[], support=ids(S + 'submerge'),
                       signature=S + 'tsunami'),
    'anchorbound': dict(body='flying_melee', attack=ids(S + 'tidal_grasp', S + 'sea_serpent_jet', 'magic_arrow', 'magic_missile'),
                        defense=[], movement=[], support=[],
                        signature=S + 'sea_serpent', gap_closer=S + 'tidal_grasp'),
    'wellspring': dict(body='flying', attack=ids(S + 'water_ball', S + 'sea_serpent_jet', H + 'golden_shower', A + 'sacred_arrow'),
                       defense=[], movement=[], support=[], healing=ids('healing_circle', 'blessing_of_life'), buffing=ids('fortify'),
                       signature=G + 'solar_storm'),
    'bilgewight': dict(body='flying', attack=ids(S + 'water_spear', S + 'water_ball', 'blood_needles', 'blood_slash', 'ray_of_siphoning', S + 'withered_rose_vortex'),
                       defense=[], movement=[], support=[],
                       signature=S + 'summon_drowned', summon=True),
    'reefgunner': dict(body='ground', attack=ids(H + 'hydrobullet', H + 'water_bolt', H + 'razorblade_typhoon', H + 'horn_shell', H + 'thorn_chakram', 'poison_splash'),
                       defense=[], movement=[], support=[],
                       signature=S + 'inverted_sea'),
    'tempest_eel': dict(body='flying', attack=ids(H + 'water_bolt', H + 'hydrobullet', S + 'lightning_lash', S + 'lightning_ball', 'chain_lightning', 'electrocute'),
                        defense=[], movement=[], support=[],
                        signature=S + 'lightning_swarm'),
    'starseer': dict(body='flying', attack=ids(H + 'cosmic_bolt', H + 'shooting_star', A + 'lock_on_ray', 'sunbeam'),
                     defense=[], movement=[], support=ids(H + 'moonkissed', 'fortify'),
                     signature=H + 'endraconic_meteor'),
    'frostcomet': dict(body='flying', attack=ids(H + 'cosmic_bolt', H + 'shooting_star', H + 'ice_arrow', 'icicle', A + 'lunar_aim', 'ice_block'),
                       defense=[], movement=[], support=[],
                       signature=A + 'frost_rune'),
    'prism': dict(body='ground', attack=ids(H + 'syringe_barrage', H + 'terraprismic_barrage', H + 'spectral_axe', S + 'resonant_pulse'),
                  defense=ids('fang_ward'), movement=[], support=[],
                  signature=H + 'call_forth_terraprisma', summon=True),
    'glowcap': dict(body='ground', attack=ids(H + 'syringe_barrage', 'firefly_swarm', H + 'shard_sword', 'poison_arrow', 'root'),
                    defense=[], movement=[], support=ids('blight'),
                    signature=H + 'death_sentence'),
    'cinderstep': dict(body='flying_melee', attack=ids(H + 'umbrashift_barrage', S + 'fire_blast', 'firebolt', A + 'combustion_jet', H + 'nights_edge_strike'),
                       defense=[], movement=ids('burning_dash'), support=[],
                       signature=H + 'scorching_slash', gap_closer=I + 'burning_dash'),
    'hollow_jester': dict(body='flying', attack=ids(H + 'arcane_cards', S + 'resonant_pulse', 'firecracker', 'fang_strike'),
                          defense=[], movement=[], support=ids('invisibility', 'slow'),
                          signature=S + 'jingle_bell'),
    'penitent': dict(body='flying', attack=ids(D + 'libras_judgement', 'guiding_bolt', 'sunbeam', A + 'sacred_arrow'),
                     defense=[], movement=[], support=ids('fortify'),
                     signature=D + 'zealous_harbinger'),
    'ravener': dict(body='ground_melee', attack=ids('blood_slash', 'blood_needles', 'devour', D + 'vein_ripper', 'ray_of_siphoning'),
                    defense=[], movement=ids('blood_step'), support=[],
                    signature=D + 'ravenous_revenant', gap_closer=I + 'blood_step'),
    'signal_wraith': dict(body='flying', attack=ids('ball_lightning', 'chain_lightning', S + 'lightning_spear', S + 'lightning_lash', 'eldritch_blast', D + 'silence'),
                          defense=[], movement=[], support=ids('charge'),
                          signature=H + 'soul_seekers'),
    'jade_duelist': dict(body='flying_melee', attack=ids('icicle', H + 'arcane_cards', H + 'umbrashift_barrage', H + 'ice_arrow', D + 'glacial_edge'),
                         defense=[], movement=ids(S + 'render_rush'), support=[],
                         signature=H + 'shadow_reaver', gap_closer=S + 'render_rush'),
}
