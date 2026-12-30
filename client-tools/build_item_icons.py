"""Item icons: crafting materials with a blue border and an M,
weapon, armor and jewel parts with a gold border and the grade letter of the item they craft (from Recipes.xml).
Usage: python3 -I build_item_icons.py <repo> <client folder with the CURRENT files> <output folder>
Writes system/EtcItemgrp_Classic.dat, system/L2GameDataName.dat and SysTextures/SypherIcons.utx, and icons/*.png for a look.
The new pictures are in a package of their own; SysTextures/Icon.utx is only read, so an item that shares an icon with a
material or part keeps the plain one. Items that already have an icon from the package keep it, and new pictures are added to the
existing package, so it can run on the current files. build_shop.py starts from the original files: run this again on its result. material_overlay.png is the border and M, taken from the user's picture."""
import sys, struct, glob, os, uuid
import xml.etree.ElementTree as ET
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import l2ini, dxt1
REPO, CL, OUT = sys.argv[1:4]
PACKAGE = 'SypherIcons'
# Not crafting materials, although the server gives them the material type: seasonal ornaments, skill reagents.
# Gemstones 2130-2134 keep their own icons (asked for 2026-12-30).
NOT_MATERIAL = {2130, 2131, 2132, 2133, 2134, 2508, 5556, 5557, 5558, 5559, 8615}
LAST_ID = 9400  # the materials of later chronicles start here, no recipe uses them
# Parts without a recipe on this server: grade of the item they are named after
NO_RECIPE = {**dict.fromkeys([2000, 5483, 5484, *range(5490, 5494), *range(5498, 5520), 5540], 'A'), **dict.fromkeys(range(5757, 5765), 'B')}

LETTERS = {  # 9 x 10, after the A and S in the user's picture
 'S': '..#####.. .##...##. .##...... .###..... ..#####.. ....####. ......##. .#....##. .##...##. ..#####..',
 'A': '...##.... ...###... ..####... ..#.##... ..#.##... .##..##.. .######.. .#....##. ##....##. ###..####',
 'B': '#######.. .##...##. .##...##. .##...##. .######.. .##...##. .##...##. .##...##. .##...##. #######..',
 'C': '..#####.# .##...### ##.....## ##......# ##....... ##....... ##......# ##.....## .##...##. ..#####..',
 'D': '#######.. .##...##. .##....## .##....## .##....## .##....## .##....## .##....## .##...##. #######..'}
GOLD, GOLD_LIGHT, GOLD_EDGE = (222, 178, 84, 255), (240, 214, 140, 255), (200, 162, 82, 255)
DARK = (16, 12, 0, 255)

def graded(im, letter):
    im = im.copy()
    for n in range(32):
        for p in ((n, 0), (n, 31), (0, n), (31, n)): im.putpixel(p, GOLD_EDGE)
    on = {(21 + x, 20 + y): y for y, row in enumerate(LETTERS[letter].split()) for x, v in enumerate(row) if v == '#'}
    for x, y in on:
        for a in (-1, 0, 1):
            for b in (-1, 0, 1): im.putpixel((x + a, y + b), DARK)
    for p, y in on.items(): im.putpixel(p, GOLD_LIGHT if y < 4 else GOLD)
    return im

u = lambda d, p: struct.unpack_from('<I', d, p)[0]
I = lambda v: struct.pack('<I', v)
def ci(d, p):
    b = d[p]; p += 1; neg = b & 0x80; v = b & 0x3f
    if b & 0x40:
        sh = 6
        while True:
            b = d[p]; p += 1; v |= (b & 0x7f) << sh; sh += 7
            if not b & 0x80: break
    return (-v if neg else v), p
def wci(v):
    a = abs(v); b = (0x80 if v < 0 else 0) | (a & 0x3f); a >>= 6; o = bytearray([b | (0x40 if a else 0)])
    while a: o.append((a & 0x7f) | (0x80 if a > 0x7f else 0)); a >>= 7
    return bytes(o)

class Textures:
    """32x32 textures of a client package (one byte XOR)."""
    def __init__(s, path):
        raw = open(path, 'rb').read(); k = raw[28] ^ 0xC1; d = s.d = raw[28:].translate(bytes(i ^ k for i in range(256)))
        nc, no, ec, eo = struct.unpack_from('<4I', d, 12); names = []; p = no
        for _ in range(nc):
            l, p = ci(d, p)
            if l < 0: names.append(d[p:p - 2 * l].decode('utf-16le')[:-1]); p -= 2 * l
            else: names.append(d[p:p + l - 1].decode('latin1')); p += l
            p += 4
        s.at = {}; p = eo
        for _ in range(ec):
            _, p = ci(d, p); _, p = ci(d, p); p += 4; n, p = ci(d, p); p += 4; size, p = ci(d, p); off = 0
            if size: off, p = ci(d, p)
            s.at.setdefault(names[n].lower(), []).append((off, size))
    def ours(s):
        """All pictures of a package made by package()"""
        out = {}
        for name, [(off, size)] in s.at.items():
            e = s.d[off:off + size]; assert e[-10:] == struct.pack('<iiBB', 32, 32, 5, 5)
            if size > 4096: out[name] = Image.frombytes('RGBA', (32, 32), e[-10 - 4096:-10], 'raw', 'BGRA')  # made before the DXT1 change
            else: assert e[-10 - 514:-10 - 512] == wci(512); out[name] = dxt1.decode(e[-10 - 512:-10])
        return out
    def get(s, name):
        hits = []
        for off, size in s.at[name.lower()]:
            k = s.d.find(b'\x40\x08', off, off + size)
            while k >= 0:
                if s.d[k + 514:k + 522] == struct.pack('<II', 32, 32): hits.append(s.d[k + 2:k + 514])
                k = s.d.find(b'\x40\x08', k + 1, off + size)
        assert len(hits) == 1, (name, len(hits))
        im = Image.frombytes('RGBA', (32, 32), hits[0], 'bcn', 1); im.putalpha(255); return im

def package(images):
    """Same layout as build_logos.py, which the client is known to read. 32x32, DXT1 like Icon.utx: uncompressed pictures vanish while dragged."""
    base = ['None', 'Class', 'Package', 'Texture', 'Engine', 'Core', 'Format', 'UBits', 'VBits', 'USize', 'VSize', 'UClamp', 'VClamp']
    names = [(n, 0x4070410 if i < 3 else 0x4070010 if i < 6 else 0x70010) for i, n in enumerate(base)] + [(n, 0x70010) for n in images]
    N = {n: i for i, (n, _) in enumerate(names)}; assert len({n.lower() for n in N}) == len(names)
    byte = lambda n, v: wci(N[n]) + b'\x01' + bytes([v]); num = lambda n, v: wci(N[n]) + b'\x22' + struct.pack('<i', v)
    body = b''; exports = []
    for name, im in images.items():
        data = dxt1.encode(im); start = 64 + len(body); head = wci(len(data))
        o = byte('Format', 3) + byte('UBits', 5) + byte('VBits', 5) + num('USize', 32) + num('VSize', 32) + num('UClamp', 32) + num('VClamp', 32) + wci(0) + wci(1)
        o += struct.pack('<i', start + len(o) + 4 + len(head) + len(data)) + head + data + struct.pack('<iiBB', 32, 32, 5, 5)
        exports.append((name, len(o), start)); body += o
    no = 64 + len(body); nt = b''.join(wci(len(n) + 1) + n.encode() + b'\0' + I(f) for n, f in names)
    imp = [('Core', 'Package', 0, 'Engine'), ('Core', 'Class', -1, 'Texture')]
    it = b''.join(wci(N[a]) + wci(N[b]) + struct.pack('<i', o) + wci(N[n]) for a, b, o, n in imp); io_ = no + len(nt); eo = io_ + len(it)
    et = b''.join(wci(-2) + wci(0) + I(0) + wci(N[n]) + I(0xf0004) + wci(z) + wci(o) for n, z, o in exports)
    hdr = struct.pack('<IHHIIIIIII', 0x9E2A83C1, 123, 0, 1, len(names), no, len(exports), eo, len(imp), io_) + uuid.uuid5(uuid.NAMESPACE_DNS, PACKAGE.lower() + '.utx').bytes + struct.pack('<III', 1, len(exports), len(names))
    key = sum(map(ord, PACKAGE.lower() + '.utx')) & 255
    return 'Lineage2Ver121'.encode('utf-16le') + bytes(b ^ key for b in hdr + body + nt + it + et)

def read(n): return l2ini.dec(open(f'{CL}/system/{n}', 'rb').read(), 'l2encdec')
def write(n, t):
    b = open(f'{CL}/system/{n}', 'rb').read(); tail = b[len(b) - (len(b) - 28) % 128:]
    assert tail == b'\0' * 19 + b'd', n  # these files have a fixed tail, no checksum
    e = l2ini.enc(t, tail); assert l2ini.dec(e, 'l2encdec') == t
    open(f'{OUT}/system/{n}', 'wb').write(e)

def records(d):
    """item id -> position of its icon name number"""
    def arr(p, f):
        n, p = ci(d, p)
        for _ in range(n): p = f(p)
        return p
    four = lambda p: p + 4; p = 4; R = {}
    for _ in range(u(d, 0)):
        assert d[p] == 2; i = u(d, p + 1); p = arr(p + 9, lambda p: arr(p + 4, four)); R[i] = p
        p = arr(p + 8 + 18, lambda p: p + 2) + 4 + 8 + 1; p = arr(arr(p, four), four) + 8 + 6
    assert d[p:] == b'\x0cSafePackage\0'; return R

def main():
    items = {}
    for f in glob.glob(REPO + '/dist/game/data/stats/items/*.xml'):
        for i in ET.parse(f).getroot().findall('item'): items[int(i.get('id'))] = (i.get('name'), i.get('type'), {s.get('name'): s.get('val') for s in i.findall('set')})
    crafts = {}  # ingredient -> what is made with it
    for recipe in ET.parse(REPO + '/dist/game/data/Recipes.xml').getroot():
        made = {int(x.get('id')) for x in recipe.iter('production')}
        for x in recipe.iter('ingredient'): crafts.setdefault(int(x.get('id')), set()).update(made)
    def grade(i):
        """Grade letter of a part: an ingredient of one or two weapons, armors or jewels of the same grade"""
        made = crafts.get(i, ())
        if not made: return NO_RECIPE.get(i)
        grades = {items[x][2].get('crystal_type') if items[x][1] in ('Weapon', 'Armor') else None for x in made}
        g = grades.pop(); return g if not grades and len(made) <= 2 and g in LETTERS else None
    pool = read('L2GameDataName.dat'); p = 4; names = []
    for _ in range(u(pool, 0)): n = u(pool, p); names.append(pool[p + 4:p + 4 + n].decode('utf-16le')); p += 4 + n
    end = p; number = {n.split('.')[1]: k for k, n in enumerate(names) if n.startswith(PACKAGE + '.')}
    grp = bytearray(read('EtcItemgrp_Classic.dat')); at = records(grp)
    old = lambda i: names[u(grp, at[i])]
    want = {}  # item id -> new texture name
    path = f'{CL}/SysTextures/{PACKAGE}.utx'
    images = Textures(path).ours() if number else {}; assert set(number) == set(images)
    tex = {}
    def picture(full):
        pkg, name = full.split('.')[0], full.split('.')[-1]
        path = {f.lower(): f for f in os.listdir(CL + '/SysTextures')}[pkg.lower() + '.utx']
        if path not in tex: tex[path] = Textures(f'{CL}/SysTextures/{path}')
        return tex[path].get(name)
    overlay = Image.open(HERE + '/material_overlay.png')
    for i, (name, _, s) in sorted(items.items()):
        if s.get('etcitem_type') != 'MATERIAL' or i in NOT_MATERIAL or not (i in crafts or i < LAST_ID): continue
        if i not in at: print('not in the client:', i, name); continue
        if old(i).startswith('Sypher'): continue  # has a picture of ours already (here or in another package)
        g = grade(i); t = (f'part_{g.lower()}_' if g else 'mat_') + old(i).split('.')[-1].lower()
        if t not in images:
            im = picture(old(i))
            if g: im = graded(im, g)
            else: im.alpha_composite(overlay)
            images[t] = im
        want[i] = t
    added = [t for t in images if t not in number]; number.update((t, len(names) + n) for n, t in enumerate(added))
    for i, t in want.items(): grp[at[i]:at[i] + 4] = I(number[t])
    for d in ('system', 'SysTextures', 'icons'): os.makedirs(f'{OUT}/{d}', exist_ok=True)
    write('EtcItemgrp_Classic.dat', bytes(grp))
    write('L2GameDataName.dat', I(len(names) + len(added)) + pool[4:end] + b''.join(I(2 * len(x)) + x.encode('utf-16le') for x in (f'{PACKAGE}.{t}' for t in added)) + pool[end:])
    open(f'{OUT}/SysTextures/{PACKAGE}.utx', 'wb').write(package(images))
    for t in added: images[t].convert('RGB').save(f'{OUT}/icons/{t}.png')
    count = lambda k: sum(t.startswith(k) for t in want.values())
    print(len(want), 'items changed,', len(added), 'pictures added:', count('mat_'), 'materials,', ', '.join(f"{count(f'part_{g.lower()}_')} {g} parts" for g in 'DCBAS'))
if __name__ == '__main__': main()
