"""Silver Cloak (item 13687, was Knight's Cloak): name, tooltip, B grade, weight 0 and the passive skill 55813 in the client files.
Usage: python3 -I build_silver_cloak.py <client folder with the CURRENT files> <output folder>
Changes ItemName, Armorgrp, Skillgrp, SkillName and L2GameDataName. Every other record stays as it is. Run it once."""
import sys, os, struct, zlib
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
CL, OUT = sys.argv[1:3]; sys.argv = [sys.argv[0], '', CL, OUT]
import l2ini
from build_item_icons import ci, wci, u, I
ITEM, GOLDEN, SKILL, TITLE = 13687, 37763, 55813, 'Silver Cloak'
TIP, SKILL_TIP = 'CON +1\\nPvE Damage +25%', 'CON +1, PvE Damage +25%.'
END = b'\x0cSafePackage\0'
def read(n): return l2ini.dec(open(f'{CL}/system/{n}', 'rb').read(), 'l2encdec')
def write(n, t):
    b = open(f'{CL}/system/{n}', 'rb').read(); tail = bytearray(b[len(b) - (len(b) - 28) % 128:]); assert len(tail) == 20
    e = l2ini.enc(t, b''); old = zlib.crc32(b[:-20])
    if tail != b'\0' * 19 + b'd':
        f = '<I' if tail[12:16] == struct.pack('<I', old) else '>I'; assert tail[12:16] == struct.pack(f, old), n
        tail[12:16] = struct.pack(f, zlib.crc32(e))
    os.makedirs(OUT + '/system', exist_ok=True); open(f'{OUT}/system/{n}', 'wb').write(e + tail); assert l2ini.dec(e + tail, 'l2encdec') == t
def s8(t): r = t.encode('latin1') + b'\0' if t else b''; return wci(len(r)) + r
def skip(d, p): n, p = ci(d, p); return p + (n if n >= 0 else -2 * n)
def itemname(d, p): i = u(d, p); p = skip(d, skip(d, p + 8)); return i, skip(d, p + 2) + 18
def armor(t, p):
    assert t[p] == 1; i = u(t, p + 1); p += 9; n = t[p]; p += 1
    for _ in range(n): p += 4; p += 1 + 4 * t[p]
    p += 26; p += 1 + 2 * t[p]; p += 14
    for _ in range(19): p += 1 + 4 * t[p]; p += 1 + 4 * t[p]; p += 1 + 6 * t[p]; p += 5 + 4 * t[p]
    p += 4; p += 1 + 4 * t[p]; return i, p + 22
def icon_at(r):
    p = 9; n = r[p]; p += 1
    for _ in range(n): p += 4; p += 1 + 4 * r[p]
    return p
def split(d, f):
    p = 4; o = []
    for _ in range(u(d, 0)): i, e = f(d, p); o.append((i, d[p:e])); p = e
    assert d[p:] == END; return o
def join(R): return I(len(R)) + b''.join(r for _, r in R) + END
pool = read('L2GameDataName.dat'); assert pool.endswith(END); p = 4; N = []
for _ in range(u(pool, 0)): l = u(pool, p); N.append(pool[p + 4:p + 4 + l].decode('utf-16le')); p += 4 + l
assert p == len(pool) - len(END)
if TITLE not in N: pool = I(len(N) + 1) + pool[4:p] + I(2 * len(TITLE)) + TITLE.encode('utf-16le') + END; N.append(TITLE)
write('L2GameDataName.dat', pool)
# name and tooltip; the trade flags at the end of the record stay
R = split(read('ItemName_Classic-eu.dat'), itemname); hits = 0
for k, (i, r) in enumerate(R):
    if i != ITEM: continue
    a = skip(r, 8); b = skip(r, a); print('item before:', N[u(r, 4)], '|', r[a:b], '|', r[b:].hex(' ')); hits += 1
    R[k] = (i, r[:4] + I(N.index(TITLE)) + r[8:a] + s8(TIP) + r[b:])
assert hits == 1; write('ItemName_Classic-eu.dat', join(R))
R = split(read('Armorgrp_Classic.dat'), armor); by = dict(R); print('grade byte: silver', by[ITEM][-8], 'golden', by[GOLDEN][-8]); assert by[GOLDEN][-8] == 4
r = bytearray(by[ITEM]); r[-8] = 3; q = icon_at(r); icon = u(r, q); print('weight before', r[q + 22:q + 24].hex(), 'icon', N[icon]); r[q + 22:q + 24] = b'\0\0'
write('Armorgrp_Classic.dat', join([(i, bytes(r) if i == ITEM else x) for i, x in R]))
# passive skill, made like those of the other cloaks (55801)
g = read('Skillgrp_Classic.dat'); s = read('SkillName_Classic-eu.dat'); key = struct.pack('<HBH', 55801, 1, 0) + b'\x10\0\2'
assert g.count(key) == 1 and struct.pack('<HBH', SKILL, 1, 0) + b'\x10\0\2' not in g
k = g.index(key); rec = bytearray(g[k:k + 66]); rec[:2] = struct.pack('<H', SKILL); rec[47:51] = I(icon)
n, p = ci(s, 0); start = p
for k in range(n): p = skip(s, p); assert u(s, p) == k; p += 4
count = u(s, p); rows = s[p + 4:-13]; assert count == u(g, 0) and len(rows) == 44 * count
write('Skillgrp_Classic.dat', I(count + 1) + g[4:-13] + bytes(rec) + END)
row = struct.pack('<4I', SKILL, 1, 0, 0xffffffff) + struct.pack('<7I', n, n + 1, 1, 1, 1, 1, 1)
write('SkillName_Classic-eu.dat', wci(n + 2) + s[start:p] + s8(TITLE) + I(n) + s8(SKILL_TIP) + I(n + 1) + I(count + 1) + rows + row + END)
