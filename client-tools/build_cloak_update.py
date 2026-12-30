"""Icons of the five cloak party skills: the user's pictures (cloak-skill-icons/*.dds) with a yellow edge of 2 pixels.
Takes the word Masterwork out of the names of the cloaks and their passive skills.
Usage: python3 -I build_cloak_update.py <client folder with the CURRENT files> <output folder>
Changes the icon in Skillgrp_Classic.dat, adds the names to L2GameDataName.dat and makes SysTextures/SypherSkillIcons.utx.
Names: ItemName_Classic-eu.dat and SkillName_Classic-eu.dat.
Run it after build_cloaks_client.py. It can be run again."""
import sys, os, struct, zlib
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
CL, OUT = sys.argv[1:3]
sys.argv = [sys.argv[0], '', CL, OUT]
import l2ini, build_item_icons as B
from cloaks_data import CLOAKS
from PIL import Image
PACKAGE = B.PACKAGE = 'SypherSkillIcons'
SKILLS = {55821: 'champions_blessing', 55822: 'arcanists_fate', 55823: 'blademasters_fate', 55824: 'wardens_fate', 55825: 'clerics_fate'}
YELLOW, EDGE = (255, 216, 0, 255), 2
END = b'\x0cSafePackage\0'
I = lambda v: struct.pack('<I', v)
u = lambda d, p: struct.unpack_from('<I', d, p)[0]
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
assert p == len(pool) - len(END)
first = len(names); images = {}; g = bytearray(read('Skillgrp_Classic.dat')); before = bytes(g)
for i, n in SKILLS.items():
    im = Image.open(f'{HERE}/cloak-skill-icons/{n}.dds').convert('RGBA'); assert im.size == (32, 32)
    edged = Image.new('RGBA', (32, 32), YELLOW); edged.paste(im.crop((EDGE, EDGE, 32 - EDGE, 32 - EDGE)), (EDGE, EDGE)); im = edged
    im.putalpha(255); images[n] = im
    full = f'{PACKAGE}.{n}'
    if full not in names: names.append(full)
    key = struct.pack('<HBH', i, 1, 0) + b'\5\0\1'; assert g.count(key) == 1, i
    k = g.index(key) + 47; print(i, names[u(g, k)], '->', full); g[k:k + 4] = I(names.index(full))
assert len(g) == len(before)
write('Skillgrp_Classic.dat', bytes(g))
write('L2GameDataName.dat', I(len(names)) + pool[4:p] + b''.join(I(2 * len(x)) + x.encode('utf-16le') for x in names[first:]) + END)
# names: the item record holds the number of its name; the skill names are strings with their length in front
d = bytearray(read('ItemName_Classic-eu.dat')); s = read('SkillName_Classic-eu.dat'); s8 = lambda x: B.wci(len(x) + 1) + x.encode() + b'\0'
for c in CLOAKS:
    old, new = 'Masterwork ' + c['name'], c['name']; hits = 0
    if old in names:
        key = I(c['rare']) + I(names.index(old)); hits = d.count(key); assert hits <= 1, old
        if hits: k = d.index(key); d[k + 4:k + 8] = I(names.index(new))
    n = s.count(s8(old)); assert n <= 1; s = s.replace(s8(old), s8(new)); print(old, '->', new, 'item', hits, 'skill', n)
write('ItemName_Classic-eu.dat', bytes(d)); write('SkillName_Classic-eu.dat', s)
os.makedirs(OUT + '/SysTextures', exist_ok=True); open(f'{OUT}/SysTextures/{PACKAGE}.utx', 'wb').write(B.package(images))
sheet = Image.new('RGB', (len(images) * 136, 128))
for k, im in enumerate(images.values()): sheet.paste(im.convert('RGB').resize((128, 128), 0), (k * 136, 0))
sheet.save(OUT + '/skill-icons.png')
