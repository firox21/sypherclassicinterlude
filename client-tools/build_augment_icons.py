"""Own icons for the weapon augmentation skills (3080-3259: active, passive and chance, every level):
the icon of the normal skill with the same effect, with a gold border and a star badge.
Usage: python3 -I build_augment_icons.py <client folder with the CURRENT files> <output folder>
Changes the icon in Skillgrp_Classic.dat, adds the names to L2GameDataName.dat and makes SysTextures/SypherAugment.utx.
SysTextures/Icon.utx is only read, so class skills keep their icons. It can be run again.
augment_overlay.png is the border and badge, measured from the user's pictures. The skill names come from SkillName_Classic-eu.dat."""
import sys, os, struct, zlib
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
CL, OUT = sys.argv[1:3]
sys.argv = [sys.argv[0], '', CL, OUT]
import l2ini, build_item_icons as B
from build_item_icons import ci, u, I
from PIL import Image
PACKAGE = B.PACKAGE = 'SypherAugment'
FIRST, LAST = 3080, 3259
MISSING = {3166, 3242}  # ids the client does not have
END = b'\x0cSafePackage\0'
# skill name without "Item Skill: " and "(Active)" etc. -> texture in Icon.utx, as in the user's pictures
ICONS = {
    'Heal': 'skill1011', 'Blessed Body': 'skill1045', 'Battle Roar': 'skill0121', 'Prayer': 'skill1307', 'Recharge': 'skill1013',
    'Blessed Soul': 'skill1048', 'Mana Gain': 'skill0285', 'Ritual': 'skill1306', 'Cheer': 'skill0440', 'Might': 'skill1068',
    'Empower': 'skill1059', 'Duel Might': 'skill0297', 'Shield': 'skill1040', 'Magic Barrier': 'skill1036', 'Duel Weakness': 'skill0485',
    'Heal Empower': 'skill1459', 'Agility': 'skill0198', 'Guidance': 'skill1240', 'Focus': 'skill1077', 'Wild Magic': 'skill1303',
    "Eva's Kiss": 'skill0195', 'Acrobatics': 'skill0173', 'Iron Body': 'skill0295', 'Return': 'skill1050', 'Quick Return': 'skill1050',
    'Vampiric Rage': 'skill1268', 'Aggression': 'skill0028', 'Aggression Up': 'skill0028', 'Aggression Down': 'skill0015',
    'Charm': 'skill0015', 'Peace': 'skill0015', 'Trick': 'skill0011', 'Vampiric Touch': 'skill1147', 'Mana Burn': 'skill1398',
    'Unlock': 'skill0027', 'Firecracker': 'etc_small_ultra_bomb_i00', 'Large Firecracker': 'etc_ultra_bomb_i00',
    'Celestial Shield': 'skill1418', 'Stealth': 'skill0411', 'Resurrection': 'skill1016', 'Skill Clarity': 'skill1397',
    'Spell Clarity': 'skill1397', 'Music Clarity': 'skill1397', 'Clarity': 'skill1397', 'Solar Flare': 'skill1265',
    'Shadow Flare': 'skill1267', 'Aura Flare': 'skill1231', 'Stone': 'skill4282_new', 'Slow': 'skill0095', 'Winter': 'skill1206',
    'Stun': 'skill0092', 'Hold': 'skill1201', 'Sleep': 'skill1069', 'Paralyze': 'skill1170', 'Medusa': 'skill1540', 'Fear': 'skill1169',
    'Poison': 'skill0129', 'Bleed': 'skill0096', 'Silence': 'skill1064', 'Doom': 'skill1336', 'Skill Refresh': 'skill0349',
    'Spell Refresh': 'skill0349', 'Music Refresh': 'skill0349', 'Refresh': 'skill0349', 'Mystery Skill': 'skill2513',
    'Reflect Damage': 'skill0086', 'Party Return': 'skill1255', 'Music': 'etc_echo_crystal_i00', 'Weight Limit': 'skill0150'}
# same name, other picture: single target, around the target, around the caster; passive Heal Empower
BY_ID = {3165: 'skill1230', 3167: 'skill1235', 3168: 'skill1239', 3173: 'skill1296', 3174: 'skill1295', 3175: 'skill1176',
         3180: 'skill1171', 3181: 'skill1174', 3182: 'skill1239', 3246: 'skill0485'}
def read(n): return l2ini.dec(open(f'{CL}/system/{n}', 'rb').read(), 'l2encdec')
def write(n, t):  # the last 20 bytes hold a checksum
    b = open(f'{CL}/system/{n}', 'rb').read(); tail = bytearray(b[len(b) - (len(b) - 28) % 128:]); assert len(tail) == 20
    e = l2ini.enc(t, b''); old = zlib.crc32(b[:-20])
    if tail != b'\0' * 19 + b'd':
        f = '<I' if tail[12:16] == struct.pack('<I', old) else '>I'; assert tail[12:16] == struct.pack(f, old), n
        tail[12:16] = struct.pack(f, zlib.crc32(e))
    os.makedirs(OUT + '/system', exist_ok=True); open(f'{OUT}/system/{n}', 'wb').write(e + tail); assert l2ini.dec(e + tail, 'l2encdec') == t
pool = read('L2GameDataName.dat'); assert pool.endswith(END); names = []; p = 4
for _ in range(u(pool, 0)): l = u(pool, p); names.append(pool[p + 4:p + 4 + l].decode('utf-16le')); p += 4 + l
assert p == len(pool) - len(END); first = len(names)
number = {n: i for i, n in reversed(list(enumerate(names)))}
# skill names and the levels of every skill
s = read('SkillName_Classic-eu.dat'); n, q = ci(s, 0); texts = []
for _ in range(n):
    l, q = ci(s, q); size = l if l >= 0 else -2 * l
    texts.append(s[q:q + size].decode('latin1' if l >= 0 else 'utf-16le').rstrip('\0')); q += size + 4
title = {}; levels = {}
for k in range(u(s, q)):
    r = struct.unpack_from('<5I', s, q + 4 + 44 * k)
    if FIRST <= r[0] <= LAST: levels.setdefault(r[0], []).append(r[1]); title.setdefault(r[0], texts[r[4]])
assert set(title) == set(range(FIRST, LAST + 1)) - MISSING
tex = B.Textures(CL + '/SysTextures/Icon.utx'); overlay = Image.open(HERE + '/augment_overlay.png'); images = {}
g = bytearray(read('Skillgrp_Classic.dat')); size = len(g); generic = {number.get(f'icon.skill{x}') for x in (3080, 3123, 3238)}
table = []; records = 0
for i in sorted(title):
    name = title[i].removeprefix('Item Skill: ').split(' (')[0]; src = BY_ID.get(i) or ICONS[name]
    if src not in images:
        im = tex.get(src); im.alpha_composite(overlay); im.putalpha(255); images[src] = im
        full = f'{PACKAGE}.{src}'
        if full not in number: number[full] = len(names); names.append(full)
    new = number[f'{PACKAGE}.{src}']; mine = {v for k, v in number.items() if k.startswith(PACKAGE + '.')}
    for lv in levels[i]:  # record: id, level, sub level, ..., icon at byte 47
        key = struct.pack('<HBH', i, lv, 0); hits = []; k = g.find(key)
        while k >= 0:
            if k + 51 <= len(g) and u(g, k + 47) in generic | mine: hits.append(k)
            k = g.find(key, k + 1)
        assert len(hits) == 1, (i, lv, len(hits)); g[hits[0] + 47:hits[0] + 51] = I(new); records += 1
    table.append((i, name, len(levels[i]), src))
assert len(g) == size
write('Skillgrp_Classic.dat', bytes(g))
write('L2GameDataName.dat', I(len(names)) + pool[4:p] + b''.join(I(2 * len(x)) + x.encode('utf-16le') for x in names[first:]) + END)
os.makedirs(OUT + '/SysTextures', exist_ok=True); open(f'{OUT}/SysTextures/{PACKAGE}.utx', 'wb').write(B.package(images))
for r in table: print(*r)
print(len(table), 'skills,', records, 'levels,', len(images), 'pictures')
