"""The Sypher Shirt (item 21580, was Power Shirt) and its blessed scroll (item 21582).
Usage: python3 -I build_shirt.py server <repo>
       python3 -I build_shirt.py client <client folder with the CURRENT files> <output folder>
Server: item names, enchant data, chances, bonuses. Run it once, on data without the shirt.
Client: names and descriptions (ItemName, L2GameDataName) and the bonus lines of the tooltip (optiondata_client). It can be run again.
The bonuses are options: the server gives their effects, the client shows the text of the same option number."""
import sys, os, re, struct, zlib
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
SHIRT, SCROLL = 21580, 21582
NAME, SCROLL_NAME = 'Sypher Shirt', 'Blessed Scroll: Enchant Sypher Shirt'
CHANCES = [('0-2', 100), ('3-3', 75), ('4-4', 66), ('5-5', 50), ('6-6', 33), ('7-7', 25), ('8-8', 15), ('9-9', 8), ('10-65535', 0)]  # from this level to the next
FIRST = 30259  # options 30259 to 30276 exist in the client and nothing on this server used them
DESC = 'Can be enchanted up to +10 with Blessed Scroll: Enchant Sypher Shirt. Grants additional bonuses when it is enchanted to +4 or above.'
SCROLL_DESC = ('Enchant scroll exclusive to the Sypher Shirt. If enchanting fails, the shirt is kept and its enchant value becomes 0.\\n'
               'Chances: up to +3 100%, +4 75%, +5 66%, +6 50%, +7 33%, +8 25%, +9 15%, +10 8%.')
STATS = ('STR', 'INT', 'WIT', 'DEX', 'CON', 'MEN')

def level(n):
    """All bonuses of the shirt at +n: [(text, [(effect, parameters)])]"""
    mdef = 11 + min(n, 3) + 3 * max(0, n - 3)  # 26 at +7
    o = [(f'Increase M. Def. by {mdef}.', [('MagicalDefence', dict(amount=mdef, mode='DIFF'))])]
    if n >= 4: o.append(('Increase Max CP by 500.', [('MaxCp', dict(amount=500, mode='DIFF'))]))
    if n >= 5: o.append(('Increase Speed by 5.', [('Speed', dict(amount=5, mode='DIFF'))]))
    if n >= 4: o.append((f'Increase resistance to damage in PvP by {n}%.', [(f'Pvp{k}DefenceBonus', dict(amount=n, mode='PER')) for k in ('PhysicalAttack', 'PhysicalSkill', 'MagicalSkill')]))
    s = dict.fromkeys(STATS, 0)
    for at, up in ((6, ('MEN', 'CON')), (7, ('STR', 'INT')), (8, ('WIT', 'DEX')), (9, STATS)):
        if n >= at:
            for k in up: s[k] += 1
    s = {k: v for k, v in s.items() if v}
    if s: o.append((', '.join(f'{k} +{v}' for k, v in s.items()), [('StatUp', dict(amount=v, stat=','.join(k for k in s if s[k] == v))) for v in sorted(set(s.values()))]))
    if n >= 10: o.append(('Increase damage dealt in PvP by 10%.', [(f'Pvp{k}DamageBonus', dict(amount=10, mode='PER')) for k in ('PhysicalAttack', 'PhysicalSkill', 'MagicalSkill')]))
    return o
OPTIONS, LEVELS = {}, {}  # option -> its (at most three) lines; enchant level -> options
for n in range(11):
    l = level(n); main = [x for x in l if not x[0].startswith(('Increase res', 'Increase dam')) and '+' not in x[0]]
    for part in (main, [x for x in l if x not in main]):
        if part: i = FIRST + len(OPTIONS); assert len(part) <= 3; OPTIONS[i] = part; LEVELS.setdefault(n, []).append(i)

def server(repo):
    G = repo + '/dist/game/data/'
    def edit(f, *subs):
        t = open(G + f, encoding='utf8', newline='').read()
        for a, b, count in subs:
            t, n = re.subn(a, lambda m: b.replace('\n', '\r\n'), t, flags=re.S); assert n == count or (count is None and n), (f, a, n)
        open(G + f, 'w', encoding='utf8', newline='').write(t)
    ids = '\n'.join(f'\t\t<current enchant="{a}" chance="{c}" />' for a, c in CHANCES)
    edit('EnchantItemGroups.xml',
         (r'\t<!-- Default scrolls enchanting route line. -->', f'\t<!-- Sypher Shirt enchant group. -->\n\t<enchantRateGroup name="SYPHER_SHIRT_GROUP">\n{ids}\n\t</enchantRateGroup>\n\n\t<!-- Default scrolls enchanting route line. -->', 1),
         (r'</list>', f'\t<!-- Blessed Scroll: Enchant Sypher Shirt. -->\n\t<enchantScrollGroup id="1">\n\t\t<enchantRate group="SYPHER_SHIRT_GROUP">\n\t\t\t<item itemId="{SHIRT}" /> <!-- {NAME} -->\n\t\t</enchantRate>\n\t</enchantScrollGroup>\n</list>', 1))
    edit('EnchantItemData.xml',
         (rf'\t\t<item id="{SHIRT}" />[^\r\n]*\r\n', '', None),  # no other scroll works on the shirt
         (rf'\t<!-- [^\r\n]* -->\r\n\t<enchant id="{SCROLL}".*?</enchant>', f'\t<!-- {SCROLL_NAME} -->\n\t<enchant id="{SCROLL}" maxEnchant="10" scrollGroupId="1">\n\t\t<item id="{SHIRT}" /> <!-- {NAME} -->\n\t</enchant>', 1))
    rows = '\n'.join(f'\t\t<options level="{n}" ' + ' '.join(f'option{k + 1}="{i}"' for k, i in enumerate(o)) + ' />' for n, o in LEVELS.items())
    edit('EnchantItemOptions.xml', (rf'\t<item id="{SHIRT}">.*?</item>', f'\t<item id="{SHIRT}"> <!-- {NAME} -->\n{rows}\n\t</item>', 1))
    x = ''
    for i, part in OPTIONS.items():
        n = next(n for n, o in LEVELS.items() if i in o)
        x += f'\t<option id="{i}" name="sypher_shirt_{n}_{LEVELS[n].index(i) + 1}">\n' + ''.join(f'\t\t<!-- {t} -->\n' for t, _ in part) + '\t\t<effects>\n'
        for _, effects in part:
            for name, p in effects: x += f'\t\t\t<effect name="{name}">\n' + ''.join(f'\t\t\t\t<{k}>{v}</{k}>\n' for k, v in p.items()) + '\t\t\t</effect>\n'
        x += '\t\t</effects>\n\t</option>\n'
    x = '<?xml version="1.0" encoding="UTF-8"?>\n<list xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:noNamespaceSchemaLocation="../../../xsd/optionsData.xsd">\n\t<!-- Enchant bonuses of the Sypher Shirt. The client shows its own text for the same option numbers. -->\n' + x + '</list>\n'
    open(G + 'stats/augmentation/options/30200-30299.xml', 'x', encoding='utf8', newline='').write(x.replace('\n', '\r\n'))
    for i, old, name, desc in ((SHIRT, 'Power Shirt', NAME, DESC), (SCROLL, 'Blessed Scroll: Enchant Power Shirt', SCROLL_NAME, SCROLL_DESC.replace('\\n', ' '))):
        edit('stats/items/21500-21599.xml', (rf'\t<item id="{i}" name="{old}" type="(?:Armor|EtcItem)">\r\n\t\t<!--.*?-->', f'\t<item id="{i}" name="{name}" type="{"Armor" if i == SHIRT else "EtcItem"}">\n\t\t<!-- {desc} -->', 1))
    edit('stats/items/23800-23899.xml', (rf'(?<=<item id="{SCROLL}" min="1" max="5" chance="5" /> <!-- )Blessed Scroll: Enchant Power Shirt', SCROLL_NAME, 1))

def client(CL, OUT):
    import l2ini
    u = lambda b, p: struct.unpack_from('<I', b, p)[0]; I = lambda v: struct.pack('<I', v); END = b'\x0cSafePackage\0'
    def ci(d, p):
        b = d[p]; p += 1; neg = b & 0x80; v = b & 0x3f
        if b & 0x40:
            sh = 6
            while True:
                b = d[p]; p += 1; v |= (b & 0x7f) << sh; sh += 7
                if not b & 0x80: break
        return (-v if neg else v), p
    def wci(a):
        b = a & 0x3f; a >>= 6; o = bytearray([b | (0x40 if a else 0)])
        while a: o.append((a & 0x7f) | (0x80 if a > 0x7f else 0)); a >>= 7
        return bytes(o)
    def s8(t): r = t.encode('latin1') + b'\0' if t else b''; return wci(len(r)) + r
    def skip(d, p): n, p = ci(d, p); return p + (n if n >= 0 else -2 * n)
    def read(n): return l2ini.dec(open(f'{CL}/system/{n}', 'rb').read(), 'l2encdec')
    def write(n, t):
        b = open(f'{CL}/system/{n}', 'rb').read(); tail = bytearray(b[len(b) - (len(b) - 28) % 128:]); assert len(tail) == 20
        e = l2ini.enc(t, b''); old = zlib.crc32(b[:-20])
        if tail != b'\0' * 19 + b'd':  # a checksum, or the fixed tail
            order = '<I' if tail[12:16] == struct.pack('<I', old) else '>I'; assert tail[12:16] == struct.pack(order, old), n
            tail[12:16] = struct.pack(order, zlib.crc32(e))
        os.makedirs(OUT + '/system', exist_ok=True); open(f'{OUT}/system/{n}', 'wb').write(e + tail); assert l2ini.dec(e + tail, 'l2encdec') == t
    d = read('L2GameDataName.dat'); p = 4; N = []
    for _ in range(u(d, 0)): n = u(d, p); N.append(d[p + 4:p + 4 + n].decode('utf-16le')); p += 4 + n
    assert d[p:] == END; new = [x for x in (NAME, SCROLL_NAME) if x not in N]; N += new
    write('L2GameDataName.dat', I(len(N)) + d[4:p] + b''.join(I(2 * len(x)) + x.encode('utf-16le') for x in new) + END)
    d = read('ItemName_Classic-eu.dat'); p = 4; o = [d[:4]]; seen = 0
    for _ in range(u(d, 0)):
        a = p; i = u(d, p); q = skip(d, p + 8); e = skip(d, q); p = skip(d, e + 2) + 18; r = d[a:p]
        if i in (SHIRT, SCROLL): r = I(i) + I(N.index(NAME if i == SHIRT else SCROLL_NAME)) + d[a + 8:q] + s8(DESC if i == SHIRT else SCROLL_DESC) + d[e:p]; seen += 1
        o.append(r)
    assert d[p:] == END and seen == 2; write('ItemName_Classic-eu.dat', b''.join(o) + END)
    n = 'optiondata_client_Classic-eu.dat'; d = read(n); p = 4; o = [d[:4]]; seen = 0
    for _ in range(u(d, 0)):
        a = p; i = u(d, p); p = skip(d, skip(d, skip(d, p + 12))); r = d[a:p]
        if i in OPTIONS: t = [x for x, _ in OPTIONS[i]] + ['', '']; r = I(i) + I(1) + I(1) + b''.join(map(s8, t[:3])); seen += 1
        o.append(r)
    assert d[p:] == END and seen == len(OPTIONS); write(n, b''.join(o) + END)

if __name__ == '__main__': {'server': server, 'client': client}[sys.argv[1]](*sys.argv[2:])
