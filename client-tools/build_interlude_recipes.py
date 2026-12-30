"""Interlude recipes: no masterwork results (cloaks excepted), Dynasty recipes, and the client's recipe list made equal to the server's.
Usage: python3 -I build_interlude_recipes.py <server data folder> <client system folder> <output folder>
The server data folder holds Recipes.xml and stats/items/; the client folder the CURRENT Recipe_Classic.dat. Safe to run again."""
import sys, os, re, struct, zlib
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
import l2ini, xml.etree.ElementTree as ET
SRV, CL, OUT = sys.argv[1:4]
CLOAK_RECIPES = range(55031, 55037)
# Dynasty recipe item (60% or 70%), 100% item or None, product, key piece, Interlude S recipe item (60% or 70%) it is priced from
W = [(9967, 9976, 9442, 9616, 6881), (9968, 9977, 9443, 9617, 6897), (9969, 9978, 9444, 9618, 6881), (9970, 9979, 9445, 9619, 7580),
     (9971, 9980, 9446, 9620, 6887), (9972, 9981, 9447, 9621, 6893), (9973, 9982, 9448, 9622, 6883), (9974, 9983, 9449, 9623, 6899),
     (9975, 9984, 9450, 9624, 6895), (10544, None, 10252, 10546, 6885), (10545, None, 10253, 10547, 6891)]
# armour: breastplate, gaiters, helmet, gauntlets, boots from Imperial Crusader; light from Draconic; robe from Major Arcana
for k, base in enumerate((6853, 6855, 6863, 6857, 6859, 6865, 6855, 6871, 6867, 6869, 6873, 6855, 6879, 6875, 6877, 6861)):
    W.append((9482 + k, 9498 + k, 9514 + k, 9530 + k, base))
W += [(9985, 9988, 9452, 9991, 6847), (9986, 9989, 9453, 9992, 6851), (9987, 9990, 9454, 9993, 6849), (10115, 10116, 13886, 10114, 6861)]
text = open(f'{SRV}/Recipes.xml', 'rb').read().decode('utf-8')
nl = '\r\n' if '\r\n' in text else '\n'
blocks = re.findall(r'[ \t]*<item id=.*?</item>\r?\n', text, re.S)
def attr(b, n): return int(re.search(rf'<item [^>]*\b{n}="(\d+)"', b).group(1))
by_item = {attr(b, 'recipeId'): b for b in blocks}
# 1. no masterwork results outside the cloaks
removed = 0
for b in blocks:
    if attr(b, 'recipeId') not in CLOAK_RECIPES and '<productionRare' in b:
        n = re.sub(r'[ \t]*<productionRare [^>]*/>\r?\n', '', b); text = text.replace(b, n); removed += 1
# 2. Dynasty: one more key piece than the S recipe, 20% more (rounded up) of everything else
used = {attr(b, 'id') for b in blocks}; free = 1000; list_id = {}; added = 0
items_src = {}
for f in sorted(os.listdir(f'{SRV}/stats/items')):
    if f.endswith('.xml'): items_src[f] = open(f'{SRV}/stats/items/{f}', 'rb').read().decode('utf-8')
items = {int(m.group(1)): (f, m.group(0)) for f, t in items_src.items() for m in re.finditer(r'<item id="(\d+)".*?</item>', t, re.S)}
new = []
for r60, r100, prod, key, base in W:
    for rid, brid in ((r60, base), (r100, base + 1)):
        if rid is None: continue
        if rid in by_item: list_id[rid] = attr(by_item[rid], 'id'); continue
        b = by_item[brid]
        m = re.search(r'name="recipe_id" val="(\d+)"', items[rid][1])
        want = int(m.group(1)) if m else 0
        if not want or want in used:
            while free in used: free += 1
            want = free
        used.add(want); list_id[rid] = want
        ing = [(int(i), int(c)) for i, c in re.findall(r'<ingredient id="(\d+)" count="(\d+)"', b)]
        assert ing[0][0] == brid and ing[1][1] == 17, (brid, ing)
        mats = [(rid, 1), (key, 18)] + [(i, (c * 12 + 9) // 10) for i, c in ing[2:]]
        mp = re.search(r'<statUse name="MP" value="(\d+)"', b).group(1)
        rate = re.search(r'successRate="(\d+)"', b).group(1)
        slug = re.sub(r'[^a-z]+', '_', re.search(r'name="([^"]*)"', items[prod][1]).group(1).lower()) + ('_i' if rid == r60 else '_ii')
        x = [f'\t<item id="{want}" recipeId="{rid}" name="mk_{slug}" craftLevel="9" type="dwarven" successRate="{rate}">']
        x += [f'\t\t<ingredient id="{i}" count="{c}" />' for i, c in mats]
        x += [f'\t\t<production id="{prod}" count="1" />', f'\t\t<statUse name="MP" value="{mp}" />', '\t</item>']
        new.append(nl.join(x) + nl); added += 1
k = text.rindex('</list>'); text = text[:k] + ''.join(new) + text[k:]
os.makedirs(f'{OUT}/server', exist_ok=True); open(f'{OUT}/server/Recipes.xml', 'wb').write(text.encode('utf-8'))
# 3. recipe items teach the right recipe
changed = {}
for rid, want in list_id.items():
    f, old = items[rid]; n = old
    eol = '\r\n' if '\r\n' in old else '\n'
    if 'name="handler"' not in n:
        add = [f'<set name="{a}" val="{v}" />' for a, v in (('default_action', 'RECIPE'), ('etcitem_type', 'RECIPE'), ('recipe_id', want), ('handler', 'Recipes')) if f'name="{a}"' not in n]
        n = n[:n.rindex('</item>')].rstrip() + eol + ''.join('\t\t' + a + eol for a in add) + '\t</item>'
    n = re.sub(r'(name="recipe_id" val=")\d+', rf'\g<1>{want}', n)
    if n != old: changed.setdefault(f, items_src[f]); changed[f] = changed[f].replace(old, n)
os.makedirs(f'{OUT}/server/stats/items', exist_ok=True)
for f, t in changed.items(): ET.fromstring(t.encode('utf-8')); open(f'{OUT}/server/stats/items/{f}', 'wb').write(t.encode('utf-8'))
# 4. client recipe list
raw = open(f'{CL}/Recipe_Classic.dat', 'rb').read(); d = l2ini.dec(raw, 'l2encdec'); END = b'\x0cSafePackage\0'
def u(p): return struct.unpack_from('<I', d, p)[0]
def ci(p):
    b = d[p]; p += 1; v = b & 63; s = 6
    if b & 64:
        while True:
            c = d[p]; p += 1; v |= (c & 127) << s; s += 7
            if not c & 128: break
    return (-v if b & 128 else v), p
def wci(v):
    o = [v & 63]; v >>= 6
    if v: o[0] |= 64
    while v:
        o.append((v & 127) | (128 if v >> 7 else 0)); v >>= 7
    return bytes(o)
p = 4; rec = {}; sub = {}
for _ in range(u(0)):
    s = p; n, p = ci(p); p += n if n >= 0 else -2 * n
    f = struct.unpack_from('<10I', d, p); p += 40
    for k in range(f[9]):
        i, c, sl = struct.unpack_from('<3I', d, p); p += 12
        if sl: sub.setdefault(i, sl)
    rec[f[0]] = d[s:p]
assert d[p:] == END
root = ET.fromstring(text.encode('utf-8'))
for r in root.findall('item'):
    lid, item = int(r.get('id')), int(r.get('recipeId'))
    pr = r.find('production'); mats = [(int(x.get('id')), int(x.get('count'))) for x in r.findall('ingredient')]
    mp = sum(int(x.get('value')) for x in r.findall('statUse') if x.get('name') == 'MP')
    name = r.get('name').encode('latin1') + b'\0'
    rec[lid] = wci(len(name)) + name + struct.pack('<10I', lid, item, int(r.get('craftLevel')), int(pr.get('id')), int(pr.get('count')), 1, 0, mp, int(r.get('successRate')), len(mats)) + b''.join(struct.pack('<3I', i, c, sub.get(i, 0)) for i, c in mats)
plain = struct.pack('<I', len(rec)) + b''.join(rec[i] for i in sorted(rec)) + END
tail = bytearray(raw[len(raw) - (len(raw) - 28) % 128:]); assert len(tail) == 20
e = l2ini.enc(plain, b''); old = zlib.crc32(raw[:-20])
if tail != b'\0' * 19 + b'd':
    fmt = '<I' if tail[12:16] == struct.pack('<I', old) else '>I'
    assert tail[12:16] == struct.pack(fmt, old); tail[12:16] = struct.pack(fmt, zlib.crc32(e))
os.makedirs(f'{OUT}/system', exist_ok=True); open(f'{OUT}/system/Recipe_Classic.dat', 'wb').write(e + tail)
assert l2ini.dec(e + tail, 'l2encdec') == plain
print('masterwork removed', removed, 'dynasty added', added, 'item files', sorted(changed), 'client records', len(rec))
