"""Enchant level (+3) in the bottom left corner of the icons of weapons, armors and jewels.
Usage: python3 build_enchant_icons.py <output folder>
Input is the player's current Interface.u (folder D of upk.py, script sources extracted to /tmp/src/Interface, see README.md).
Writes SysTextures/SypherEnchant.utx (pictures e1 to e255) and system/Interface.u. UICommonAPI.ParamToItemInfo, which almost
every window with items uses, names the picture as the item's ForeTexture, the layer the client draws on top of an icon;
ItemEnchantWnd does the same for the result of an enchant."""
import sys, struct, os, uuid
sys.path.insert(0, '/tmp')
from PIL import Image
OUT = sys.argv[1]; PACKAGE = 'SypherEnchant'; MAX = 255
DIGITS = {  # 4 x 6, after the 3 in the user's picture; + is a light pixel, # a full one
 '0': '+##+ #..# #..# #..# #..# +##+', '1': '.#.. ##.. .#.. .#.. .#.. ###.', '2': '+##+ #..# ..## .#+. #... ####',
 '3': '+##+ #..# ..#+ ...# #..# +##+', '4': '..#. .##. #.#. #### ..#. ..#.', '5': '#### #... ###+ ...# #..# +##+',
 '6': '+##+ #... ###+ #..# #..# +##+', '7': '#### ...# ..#. ..#. .#.. .#..', '8': '+##+ #..# +##+ #..# #..# +##+',
 '9': '+##+ #..# #..# +### ...# +##+'}
TOP, BOTTOM = (224, 176, 255), (203, 128, 250)

def picture(n):
    on = {(2, 27): 1, (1, 28): 1, (2, 28): 1, (3, 28): 1, (2, 29): 1}
    for k, c in enumerate(str(n)):
        for y, row in enumerate(DIGITS[c].split()):
            for x, v in enumerate(row):
                if v != '.': on[6 + 5 * k + x, 25 + y] = 1 if v == '#' else .35
    im = Image.new('RGBA', (32, 32))
    for x, y in on:
        for a in (-1, 0, 1):
            for b in (-1, 0, 1):
                if 0 <= x + a < 32 and 0 <= y + b < 32: im.putpixel((x + a, y + b), (0, 0, 0, 255))
    for (x, y), v in on.items():
        t = (y - 25) / 5; im.putpixel((x, y), tuple(round((a + (b - a) * t) * v) for a, b in zip(TOP, BOTTOM)) + (255,))
    return im

def wci(v):
    a = abs(v); b = (0x80 if v < 0 else 0) | (a & 0x3f); a >>= 6; o = bytearray([b | (0x40 if a else 0)])
    while a: o.append((a & 0x7f) | (0x80 if a > 0x7f else 0)); a >>= 7
    return bytes(o)

def package(images):
    """Same layout as build_logos.py (32 bit with alpha), which the client is known to read."""
    base = ['None', 'Class', 'Package', 'Texture', 'Engine', 'Core', 'bAlphaTexture', 'Format', 'UBits', 'VBits', 'USize', 'VSize', 'UClamp', 'VClamp']
    names = [(n, 0x4070410 if i < 3 else 0x4070010 if i < 6 else 0x70010) for i, n in enumerate(base)] + [(n, 0x70010) for n in images]
    N = {n: i for i, (n, _) in enumerate(names)}; I = lambda v: struct.pack('<I', v)
    byte = lambda n, v: wci(N[n]) + b'\x01' + bytes([v]); num = lambda n, v: wci(N[n]) + b'\x22' + struct.pack('<i', v)
    body = b''; exports = []
    for name, im in images.items():
        data = im.tobytes('raw', 'BGRA'); start = 64 + len(body); head = wci(len(data))
        o = wci(N['bAlphaTexture']) + b'\xd3\x00' + byte('Format', 5) + byte('UBits', 5) + byte('VBits', 5) + num('USize', 32) + num('VSize', 32) + num('UClamp', 32) + num('VClamp', 32) + wci(0) + wci(1)
        o += struct.pack('<i', start + len(o) + 4 + len(head) + len(data)) + head + data + struct.pack('<iiBB', 32, 32, 5, 5)
        exports.append((name, len(o), start)); body += o
    no = 64 + len(body); nt = b''.join(wci(len(n) + 1) + n.encode() + b'\0' + I(f) for n, f in names)
    imp = [('Core', 'Package', 0, 'Engine'), ('Core', 'Class', -1, 'Texture')]
    it = b''.join(wci(N[a]) + wci(N[b]) + struct.pack('<i', o) + wci(N[n]) for a, b, o, n in imp); io_ = no + len(nt); eo = io_ + len(it)
    et = b''.join(wci(-2) + wci(0) + I(0) + wci(N[n]) + I(0xf0004) + wci(z) + wci(o) for n, z, o in exports)
    hdr = struct.pack('<IHHIIIIIII', 0x9E2A83C1, 123, 0, 1, len(names), no, len(exports), eo, len(imp), io_) + uuid.uuid5(uuid.NAMESPACE_DNS, PACKAGE.lower() + '.utx').bytes + struct.pack('<III', 1, len(exports), len(names))
    key = sum(map(ord, PACKAGE.lower() + '.utx')) & 255
    return 'Lineage2Ver121'.encode('utf-16le') + bytes(b ^ key for b in hdr + body + nt + it + et)

def interface():
    import upk, uc, re
    from uc import B
    from val import q, CL, bodies, info, body, final, oi, ni
    def string(s, w):  # the client's own scripts keep Korean text in cp949
        t = re.sub(r'\\(.)', r'\1', w[1:-1])
        try: return B([0x1f, *t.encode('cp949'), 0])
        except UnicodeError: return B([0x34, *t.encode('utf-16le'), 0, 0])
    uc.C.string = string
    def once(t, o, n): assert t.count(o) == 1, (o, t.count(o)); return t.replace(o, n)
    def enchant_result(b):
        a = '\t\t\tSelectItemInfo.Enchanted = EnchantValue;'
        assert len(re.findall(r'(?m)^' + re.escape(a), b)) == 3
        return re.sub(r'(?m)^' + re.escape(a), lambda m: m[0] + f'\n\t\t\tSelectItemInfo.ForeTexture = "";\n\t\t\tif ( EnchantValue > 0 && EnchantValue <= {MAX} )\n\t\t\t\tSelectItemInfo.ForeTexture = "{PACKAGE}.e" $ EnchantValue;', b)
    def item_info(b):
        a = '\tParseString( param, "MacroCommand", info.MacroCommand );\n'
        return once(b, a, a + f'''
	// Enchant level on the icon. Weapons, armors and jewels only: a pet item keeps the pet's level in Enchanted
	if ( info.Enchanted > 0 && info.Enchanted <= {MAX} && info.ItemType < 3 )
		info.ForeTexture = "{PACKAGE}.e" $ info.Enchanted;
	else if ( Left( info.ForeTexture, {len(PACKAGE)} ) == "{PACKAGE}" )
		info.ForeTexture = "";
''')
    dd = bytearray(q.d); moved = {}
    def put(i, data): moved[i] = (len(data), len(dd)); dd.extend(data)
    for cn, fn, change in (('UICommonAPI', 'ParamToItemInfo', item_info), ('ItemEnchantWnd', 'HandleEnchantResult', enchant_result)):
        cls = CL[cn.lower()]; ti = next(i for i, e in enumerate(q.exp) if e[3] == 'ScriptText' and e[2] == cls[1])
        src = q.text(ti).replace('\r\n', '\n'); assert PACKAGE not in src, 'this Interface.u already has it'
        k = src.index('function ' + fn + '('); nxt = re.compile(r'\n}').search(src, k).end()
        new = src[:k] + change(src[k:nxt]) + src[nxt:]
        f = next(x for x in (info(('Interface', k)) for k in q.kids[cls[1]][fn.lower()]) if x.cls == 'Function')
        comp = lambda s: final(body(cls, next(b for n, b in bodies(s) if n == fn), f.locals, f.ret), oi, ni)
        assert comp(src) == (f.code, f.size), 'compiler does not reproduce ' + fn
        c, size = comp(new); i = f.o[1] - 1; e = q.exp[i]; old = q.d[e[6]:e[6] + e[5]]; n = f.spos - e[6]
        assert old[n:n + len(f.code)] == f.code
        put(i, old[:n - 4] + struct.pack('<I', size) + c + old[n + len(f.code):]); print('patched', cn, fn, f.size, '->', size)
        e = q.exp[ti]; _, p = q.ci(e[6]); head = q.d[e[6]:p + 8]; l, p2 = q.ci(p + 8); assert l > 0 and p2 - e[6] + l == e[5]
        t = q.d[p2:p2 + l - 1].decode('cp949'); assert t.replace('\r\n', '\n') == src
        t = new.replace('\n', '\r\n').encode('cp949') + b'\0'; put(ti, head + wci(len(t)) + t)
    p = q.hdr[7]; neo = len(dd)
    for i, (c, s, o, _, f, z, of) in enumerate(q.exp):
        _, p = q.ci(p); _, p = q.ci(p); p += 4; n, p = q.ci(p); p += 4; zz, p = q.ci(p); assert zz == z
        if z: _, p = q.ci(p)
        z, of = moved.get(i, (z, of))
        dd += wci(c) + wci(s) + struct.pack('<i', o) + wci(n) + struct.pack('<I', f) + wci(z) + (wci(of) if z else b'')
    struct.pack_into('<I', dd, 24, neo)
    return open(upk.D + 'Interface.u', 'rb').read()[:28] + bytes(x ^ 0xAC for x in dd)

for d in ('system', 'SysTextures'): os.makedirs(f'{OUT}/{d}', exist_ok=True)
open(f'{OUT}/SysTextures/{PACKAGE}.utx', 'wb').write(package({f'e{n}': picture(n) for n in range(1, MAX + 1)}))
open(f'{OUT}/system/Interface.u', 'wb').write(interface())
