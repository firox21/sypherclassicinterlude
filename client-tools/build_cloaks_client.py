"""Puts the craftable cloaks, their recipes, skills and the Cloak Fragment into the client files.
Usage: python3 -I build_cloaks_client.py <client folder with the CURRENT files> <output folder>
Changes Armorgrp, EtcItemgrp, ItemName, ItemStatData, item_baseinfo, Recipe, Skillgrp, SkillName and L2GameDataName and adds
SysTextures/SypherCloaks.utx. Run it once on files without the cloaks; it only adds or replaces the records of these items.
The names and numbers are in cloaks_data.py, which build_cloaks_server.py uses too."""
import sys, os, struct, zlib
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
CL, OUT = sys.argv[1:3]
sys.argv = [sys.argv[0], '', CL, OUT]
import l2ini, build_item_icons as B
from build_item_icons import ci, wci, u, I
from cloaks_data import *
from PIL import Image
END = b'\x0cSafePackage\0'
B.PACKAGE = 'SypherCloaks'
def read(n): return l2ini.dec(open(f'{CL}/system/{n}', 'rb').read(), 'l2encdec')
JOBS = []
def write(n, t): JOBS.append((n, t))
def save(job):
    n, t = job; b = open(f'{CL}/system/{n}', 'rb').read(); tail = bytearray(b[len(b) - (len(b) - 28) % 128:]); assert len(tail) == 20
    e = l2ini.enc(t, b''); old = zlib.crc32(b[:-20])
    if tail != b'\0' * 19 + b'd':
        assert tail[12:16] in (struct.pack('<I', old), struct.pack('>I', old)), n
        tail[12:16] = struct.pack('<I' if tail[12:16] == struct.pack('<I', old) else '>I', zlib.crc32(e))
    os.makedirs(OUT + '/system', exist_ok=True); open(f'{OUT}/system/{n}', 'wb').write(e + tail); assert l2ini.dec(e + tail, 'l2encdec') == t
def s8(t): r = t.encode('latin1') + b'\0' if t else b''; return wci(len(r)) + r
def skip(d, p): n, p = ci(d, p); return p + (n if n >= 0 else -2 * n)
# names
pool = read('L2GameDataName.dat'); p = 4; N = []
for _ in range(u(pool, 0)): n = u(pool, p); N.append(pool[p + 4:p + 4 + n].decode('utf-16le')); p += 4 + n
pool_end = p; assert pool[p:] == END; known = {}; low = {}; first = len(N)
for i, n in enumerate(N): known.setdefault(n, i); low.setdefault(n.lower(), i)
def name(t):
    if t not in known: known[t] = len(N); low.setdefault(t.lower(), len(N)); N.append(t)
    return known[t]
def icon(t): return low[t.lower()]
RECIPE_ICON, FRAGMENT_ICON = 'SypherCloaks.recipe_cloak', 'SypherCloaks.part_s_cloak_fragment'
name(RECIPE_ICON); name(FRAGMENT_ICON)
def rebuild(d, records, new):
    """records: [(id, bytes)] in file order; new: {id: bytes}. Known ids are replaced; the others go before the first larger id if the file is sorted, else to the end"""
    new = dict(new); out = []; ids = [i for i, _ in records]; is_sorted = ids == sorted(ids)
    for i, r in records: out.append((i, new.pop(i, r)))
    out += sorted(new.items())
    if is_sorted: out.sort(key=lambda x: x[0])
    return I(len(out)) + b''.join(r for _, r in out) + END
# record readers: position -> (id, end)
def armor(t, p):
    assert t[p] == 1; i = u(t, p + 1); p += 9; n = t[p]; p += 1
    for _ in range(n): p += 4; p += 1 + 4 * t[p]
    p += 26; p += 1 + 2 * t[p]; p += 14
    for _ in range(19): p += 1 + 4 * t[p]; p += 1 + 4 * t[p]; p += 1 + 6 * t[p]; p += 5 + 4 * t[p]
    p += 4; p += 1 + 4 * t[p]; return i, p + 22
def etc(d, p):
    def arr(p, f):
        n, p = ci(d, p)
        for _ in range(n): p = f(p)
        return p
    four = lambda p: p + 4
    assert d[p] == 2; i = u(d, p + 1); p = arr(p + 9, lambda p: arr(p + 4, four)); p = arr(p + 8 + 18, lambda p: p + 2) + 13; p = arr(arr(p, four), four) + 14; return i, p
def itemname(d, p):
    i = u(d, p); p = skip(d, skip(d, p + 8)); return i, skip(d, p + 2) + 18
def recipe(d, p):
    p = skip(d, p); return u(d, p), p + 40 + 12 * u(d, p + 36)
def split(d, f):
    p = 4; o = []
    for _ in range(u(d, 0)): i, e = f(d, p); o.append((i, d[p:e])); p = e
    assert d[p:] == END, 'records do not end at the end mark'; return o
def tip(*l): return '\\n'.join(x for x in l if x)  # the client reads \n (two characters) as a new line
def look(c): return c['look'] or c['rare']
items = {}  # id -> (name, description, action, quality)
flags = b'\1\1\1\1\7\1\0'  # trade, drop, destroy, private store, warehouse, npc shop, auction
for c in CLOAKS:
    items[c['item']] = (c['name'], tip(*lines(c['s1'])), 'action_equip', 1)
    act = [f"Active skill {ACTIVES[c['act']][0]}: {ACTIVES[c['act']][3]} Reuse time 12 minutes."] if c['act'] else []
    items[c['rare']] = (c['name'], tip('Masterwork Item', *lines(c['s2']), *act), 'action_equip', 2)
    items[c['found']] = ('Foundation ' + c['name'], f"Rare {c['name']} that requires a thorough varnishing. It can be varnished by the Blacksmith of Mammon.", 'action_none', 1)
    items[c['recipe']] = (f"Recipe: {c['name']} ({CHANCE}%)", f"For Dwarves only. Recipe for {c['name']}. Requires Create Item - Skill Lv. {c['level']}. The success rate is {CHANCE}%.", 'action_recipe', 1)
items[FRAGMENT] = ('Cloak Fragment', 'Used by Dwarves to craft cloaks. Dropped by raid bosses of level 61 and higher and by all grand bosses.', 'action_none', 1)
d = read('ItemName_Classic-eu.dat'); R = split(d, itemname)
write('ItemName_Classic-eu.dat', rebuild(d, R, {i: I(i) + I(name(n)) + b'\0' + s8(ds) + b'\xff\xff' + s8(a) + b'\0\0\0\0\xff\xff' + bytes([q]) + b'\1\0\0\0' + flags for i, (n, ds, a, q) in items.items()}))
# looks and icons
d = read('Armorgrp_Classic.dat'); R = split(d, armor); by = dict(R); new = {}
def icon_at(r):
    p = 9; n = r[p]; p += 1
    for _ in range(n): p += 4; p += 1 + 4 * r[p]
    return p
def armored(src, i, grade): r = bytearray(by[src]); r[1:5] = I(i); r[-8] = {'A': 4, 'S': 5}[grade]; q = icon_at(r); r[q + 22:q + 24] = b'\0\0'; return bytes(r)  # weight 0
for c in CLOAKS: new[c['item']] = armored(c['item'], c['item'], c['grade']); new[c['rare']] = armored(look(c), c['rare'], c['grade'])
write('Armorgrp_Classic.dat', rebuild(d, R, new))
def armor_icon(i): return u(by[i], icon_at(by[i]))
d = read('EtcItemgrp_Classic.dat'); R = split(d, etc); eb = dict(R); new = {}
def etced(src, i, ic, weight):
    r = bytearray(eb[src]); r[1:5] = I(i);
    q = 9; n, q = ci(r, q)
    for _ in range(n): q += 4; m, q = ci(r, q); q += 4 * m
    r[q:q + 4] = I(ic); assert ic < len(N)
    r[q + 22:q + 24] = struct.pack('<H', weight); assert etc(r, 0) == (i, len(r))
    return bytes(r)
for c in CLOAKS:
    new[c['recipe']] = etced(6881, c['recipe'], name(RECIPE_ICON), 30); new[c['found']] = etced(12600 if c['grade'] == 'A' else 12636, c['found'], armor_icon(c['item']), 0)
new[FRAGMENT] = etced(6688, FRAGMENT, name(FRAGMENT_ICON), 0)
write('EtcItemgrp_Classic.dat', rebuild(d, R, new))
# numbers: P. Def. shown by the client, base price
d = read('ItemStatData_Classic.dat'); assert len(d) == 4 + 44 * u(d, 0) + 13
new = {i: I(i) + bytes(40) for i in items}
for c in CLOAKS:
    for i in (c['item'], c['rare']): new[i] = I(i) + struct.pack('<H', 20) + bytes(38)
write('ItemStatData_Classic.dat', rebuild(d, [(u(d, p), d[p:p + 44]) for p in range(4, len(d) - 13, 44)], new))
d = read('item_baseinfo.dat'); assert len(d) == 4 + 12 * u(d, 0) + 13; R = [(u(d, p), d[p:p + 12]) for p in range(4, len(d) - 13, 12)]
write('item_baseinfo.dat', rebuild(d, R, {i: I(i) + bytes(8) for i in items if i not in dict(R)}))
# recipes; a material that has a recipe of its own names it, as in the client's other recipes
d = read('Recipe_Classic.dat'); R = split(d, recipe); sub = {}
for _, r in R:
    p = skip(r, 0)
    for k in range(u(r, p + 36)): q = p + 40 + 12 * k; sub.setdefault(u(r, q), u(r, q + 8))
new = {}
for c in CLOAKS:
    m = [(c['recipe'], 1)] + list(c['mats'].items())
    new[c['rid']] = s8(f"mk_{c['key']}_cloak") + struct.pack('<10I', c['rid'], c['recipe'], c['level'], c['item'], 1, 1, 0, c['mp'], CHANCE, len(m)) + b''.join(struct.pack('<3I', i, n, sub.get(i, 0)) for i, n in m)
write('Recipe_Classic.dat', rebuild(d, R, new))
# skills
g = read('Skillgrp_Classic.dat'); sk = []
def skill(tpl_passive, i, ic, act=False, visual=1):
    # id, level, sub level, kind, -, -, MP, range, cast style, hit / cool / reuse time, effect points, magic, animations, visual effect, icon, icon panel, ...
    if act: r = struct.pack('<HBH', i, 1, 0) + b'\5\0\1' + struct.pack('<Hi', 0, -1) + b'\1' + struct.pack('<3f', 1.0, 0.0, REUSE) + I(0) + I(0) + I(1) + I(name('X')) + I(name(visual)) + I(ic) + I(1) + b'\0\0\0' + I(1) + b'\0\0' + b'\x08\x0a'
    else: r = struct.pack('<HBH', i, 1, 0) + b'\x10\0\2' + struct.pack('<Hi', 0, -1) + b'\0' + bytes(12) + I(0) + I(0) + I(1) + I(1) + I(1) + I(ic) + I(1) + b'\0\0\0' + I(1) + b'\0\0' + b'\xff\xff'
    assert len(r) == 66; return r
assert N[1] == 'None'
def template(i): k = g.index(struct.pack('<HBH', i, 1, 0) + {3807: b'\x10\0\2', 3632: b'\5\0\1'}[i]); return g[k:k + 66]
t = template(3807); x = skill(0, 3807, u(t, 47)); assert x == t, (x.hex(' '), t.hex(' '))   # the layout above gives the client's own records back
t = template(3632); x = bytearray(skill(0, 3632, u(t, 47), True, N[u(t, 43)])); x[15:27] = t[15:27]; assert bytes(x) == t, (x.hex(' '), t.hex(' '))
s = read('SkillName_Classic-eu.dat'); n, p = ci(s, 0); texts = 0
for k in range(n): p = skip(s, p); assert u(s, p) == k; p += 4
strings, rows = s[len(wci(n)):p], s[p + 4:-13]; count = u(s, p); assert wci(n) == s[:len(wci(n))] and len(rows) == 44 * count and count == u(g, 0) and s[-13:] == END
def text(t):
    global strings, n
    strings += s8(t) + I(n); n += 1; return n - 1
assert strings.count(b'\0\1\0\0\0') >= 1
add_g = b''; add_s = b''
def add(i, title, desc, ic, act=False):
    global add_g, add_s, count
    add_g += skill(0, i, ic, act, 'None'); add_s += struct.pack('<4I', i, 1, 0, 0xffffffff) + struct.pack('<7I', text(title), text(desc), 1, 1, 1, 1, 1); count += 1
for c in CLOAKS:
    add(c['p1'], c['name'], ', '.join(lines(c['s1'])) + '.', armor_icon(c['item'])); add(c['p2'], c['name'], ', '.join(lines(c['s2'])) + '.', armor_icon(look(c)))
for c in CLOAKS:   # the animations come from build_cloak_effects.py
    if c['act']: add(c['act'], ACTIVES[c['act']][0], ACTIVES[c['act']][3] + ' The reuse time is fixed.', armor_icon(c['rare'] if not c['look'] else c['look']), True)
assert not any(struct.pack('<IIII', i, 1, 0, 0xffffffff) in rows for i in [*ACTIVES, *(c['p1'] for c in CLOAKS)])
write('Skillgrp_Classic.dat', I(count) + g[4:-13] + add_g + END)
write('SkillName_Classic-eu.dat', wci(n) + strings + I(count) + rows + add_s + END)
write('L2GameDataName.dat', I(len(N)) + pool[4:pool_end] + b''.join(I(2 * len(x)) + x.encode('utf-16le') for x in N[first:]) + END)
# pictures: the recipe sheet in bright yellow, and the gold shard with the border and S of the key parts
tex = B.Textures(CL + '/SysTextures/Icon.utx'); sheet = tex.get('etc_recipe_white_i00').convert('RGB'); im = sheet.copy()
RAMP = [(0, (24, 10, 0)), (70, (120, 66, 0)), (130, (214, 146, 4)), (190, (255, 206, 24)), (255, (255, 246, 130))]
for y in range(32):
    for x in range(32):
        r, gr, b = sheet.getpixel((x, y))
        if r - b > 26: continue  # the brown background
        l = (r * 3 + gr * 6 + b) // 10; l = max(0, min(255, int((l - 40) * 1.25)))
        k = max(i for i in range(4) if RAMP[i][0] <= l); (a, ca), (z, cz) = RAMP[k], RAMP[k + 1]
        im.putpixel((x, y), tuple(round(v + (w - v) * (l - a) / (z - a)) for v, w in zip(ca, cz)))
im.putalpha(255); images = {'recipe_cloak': im, 'part_s_cloak_fragment': B.graded(B.Textures(CL + '/SysTextures/BranchSys2.utx').get('shine_cubic_a_piece_i01'), 'S')}
os.makedirs(OUT + '/SysTextures', exist_ok=True); open(OUT + '/SysTextures/SypherCloaks.utx', 'wb').write(B.package(images))
os.makedirs(OUT + '/icons', exist_ok=True)
for k, v in images.items(): v.convert('RGB').save(f'{OUT}/icons/{k}.png')
import multiprocessing
with multiprocessing.get_context('fork').Pool(4) as pool4: pool4.map(save, sorted(JOBS, key=lambda j: -len(j[1])), 1)
print('names added:', N[first:])
