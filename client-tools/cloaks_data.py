"""The craftable cloaks: one description used by build_cloaks_server.py and build_cloaks_client.py."""
FRAGMENT = 55030
PVP3 = {'pvpdef': 3}
SIX = 'STR,DEX,CON,INT,WIT,MEN'
FOUR = 'STR,CON,INT,MEN'
def st(stats, n, atk, dfn, hp, **more): return dict(stats=stats, n=n, pvpatk=atk, pvpdef=dfn, hp=hp, **more)
# key, name, grade, normal item, masterwork item, item whose look the masterwork copies (None: it has its own), foundation, recipe item,
# recipe list id, passive skill of the normal / masterwork cloak, stats of both, active skill id (masterwork only)
CLOAKS = [
 dict(key='golden', name='Golden Cloak', grade='A', item=37763, rare=55051, look=37763, found=55041, recipe=55031, rid=872, p1=55801, p2=55802, act=None,
      s1=st('CON,MEN', 1, 0, 3, 200), s2=st(FOUR, 1, 0, 3, 300), mats={4048: 8, FRAGMENT: 14, 2133: 46, 1887: 66, 1461: 122, 1890: 198, 4043: 132}),
 dict(key='champion', name="Champion's Cloak", grade='S', item=23636, rare=55052, look=23636, found=55042, recipe=55032, rid=873, p1=55803, p2=55804, act=55821,
      s1=st(FOUR, 1, 0, 5, 300), s2=st(SIX, 1, 5, 5, 300), mats={5553: 6, FRAGMENT: 17, 2133: 28, 1462: 150, 5550: 460, 4043: 168, 1890: 456}),
 dict(key='arcanist', name="Arcanist's Cloak", grade='S', item=28586, rare=28590, look=None, found=55043, recipe=55033, rid=874, p1=55805, p2=55806, act=55822,
      s1=st(SIX, 1, 5, 5, 300, matk=10, cast=5), s2=st(SIX, 2, 10, 10, 400, matk=10, cast=5), mats=None),
 dict(key='blademaster', name="Blademaster's Cloak", grade='S', item=28587, rare=28591, look=None, found=55044, recipe=55034, rid=875, p1=55807, p2=55808, act=55823,
      s1=st(SIX, 1, 5, 5, 300, patk=5, aspd=3), s2=st(SIX, 2, 10, 10, 400, patk=5, aspd=3), mats=None),
 dict(key='warden', name="Warden's Cloak", grade='S', item=28585, rare=28589, look=None, found=55045, recipe=55035, rid=876, p1=55809, p2=55810, act=55824,
      s1=st(SIX, 1, 5, 5, 300, pdef=5, mdef=5, speed=5), s2=st(SIX, 2, 10, 10, 400, pdef=5, mdef=5, speed=8), mats=None),
 dict(key='cleric', name="Cleric's Cloak", grade='S', item=28588, rare=28592, look=None, found=55046, recipe=55036, rid=877, p1=55811, p2=55812, act=55825,
      s1=st(SIX, 1, 5, 5, 300, pdef=5, mdef=5, heal=5, mreuse=5), s2=st(SIX, 2, 10, 10, 400, pdef=5, mdef=5, heal=5, mreuse=5), mats=None),
]
for c in CLOAKS:
    c['mats'] = c['mats'] or {5553: 12, FRAGMENT: 34, 2133: 56, 1462: 300, 5550: 850, 4043: 422, 1890: 926}
    c['level'], c['mp'] = (8, 201) if c['grade'] == 'A' else (9, 225)
    c['unseal'] = 2 * (772500 if c['grade'] == 'A' else 1305000)  # Ancient Adena, twice the dearest main armor: Majestic Plate Armor (A), Draconic Leather Armor (S)
CHANCE, RARITY = 60, 5
DROP = 41.6667  # chance of the Cloak Fragments; the VIP drop bonus (x1.2, skill 55024) makes it 50. Change both together
# active skills: name, seconds, animation (abnormal visual effect, drawn by build_cloak_effects.py), sentence for players; they use the icon of their cloak
ACTIVES = {
 55821: ("Champion's Blessing", 30, 'INFINITE_SHIELD4_AVE_2', 'Removes all debuffs from nearby party members and makes them immune to debuffs for 30 seconds.'),
 55822: ("Arcanist's Fate", 59, 'INFINITE_SHIELD2_AVE', "For 59 seconds, increases nearby party members' magic Critical Damage by 25% and magic Critical Rate by 50%."),
 55823: ("Blademaster's Fate", 59, 'INFINITE_SHIELD3_AVE', "For 59 seconds, increases nearby party members' physical Critical Damage by 25% and physical Critical Rate by 50%."),
 55824: ("Warden's Fate", 59, 'INFINITE_SHIELD4_AVE', "For 59 seconds, increases nearby party members' P. Def. and M. Def. by 1000 and decreases the reuse time of their magic and physical skills by 10%."),
 55825: ("Cleric's Fate", 9, 'INFINITE_SHIELD1_AVE', 'Makes nearby party members invincible for 9 seconds, even while they attack or cast.'),
}
REUSE = 720  # seconds, not changed by anything
RANGE = 900
def lines(s):
    """Stats as short texts, for tooltips and comments"""
    o = [f"{s['stats'].replace(',', '/')} +{s['n']}"]
    if s['pvpatk']: o.append(f"PvP Attack +{s['pvpatk']}%")
    o.append(f"PvP Defense +{s['pvpdef']}%"); o.append(f"Max HP +{s['hp']}, Max CP +{s['hp']}")
    for k, t in (('matk', 'M. Atk. +{}%'), ('cast', 'Casting Spd. +{}%'), ('patk', 'P. Atk. +{}%'), ('aspd', 'Atk. Spd. +{}%'), ('pdef', 'P. Def. +{}%'), ('mdef', 'M. Def. +{}%'),
                 ('speed', 'Speed +{}'), ('heal', 'Heal amount +{}%'), ('mreuse', 'Magic skill reuse -{}%')):
        if s.get(k): o.append(t.format(s[k]))
    return o
