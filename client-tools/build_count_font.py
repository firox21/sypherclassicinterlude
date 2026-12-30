"""The digits of item counts: bold, white, black outline.
usage: python3 -I build_count_font.py <output SysTextures folder>
Writes SypherCount.utx with SypherCount.Num, 128 x 16, cells of 8 pixels: 0-9 and +. patch_item_counts.py makes the client
draw counts (inventory and shortcut bar) with it instead of BranchSys2.UI.ShortCutNumber_small."""
import sys, struct, uuid
from PIL import Image
# 5 x 7, thin strokes so that the holes stay open; the black outline makes them readable
G = [g.split() for g in (
    '.###. #...# #...# #...# #...# #...# .###.', '..#.. .##.. ..#.. ..#.. ..#.. ..#.. .###.',
    '.###. #...# ....# ...#. ..#.. .#... #####', '####. ....# ....# .###. ....# ....# ####.',
    '...#. ..##. .#.#. #..#. ##### ...#. ...#.', '##### #.... ####. ....# ....# #...# .###.',
    '.###. #.... #.... ####. #...# #...# .###.', '##### ....# ...#. ..#.. .#... .#... .#...',
    '.###. #...# #...# .###. #...# #...# .###.', '.###. #...# #...# .#### ....# ....# .###.',
    '..... ..#.. ..#.. ##### ..#.. ..#.. .....')]

PACKAGE = 'SypherCount'

def wci(v):
    a = abs(v); b = (0x80 if v < 0 else 0) | (a & 0x3f); a >>= 6; o = bytearray([b | (0x40 if a else 0)])
    while a: o.append((a & 0x7f) | (0x80 if a > 0x7f else 0)); a >>= 7
    return bytes(o)

def package(images):
    """Same layout as build_logos.py (32 bit with alpha) as build_enchant_icons.py, which the client is known to read."""
    base = ['None', 'Class', 'Package', 'Texture', 'Engine', 'Core', 'bAlphaTexture', 'Format', 'UBits', 'VBits', 'USize', 'VSize', 'UClamp', 'VClamp']
    names = [(n, 0x4070410 if i < 3 else 0x4070010 if i < 6 else 0x70010) for i, n in enumerate(base)] + [(n, 0x70010) for n in images]
    N = {n: i for i, (n, _) in enumerate(names)}; I = lambda v: struct.pack('<I', v)
    byte = lambda n, v: wci(N[n]) + b'\x01' + bytes([v]); num = lambda n, v: wci(N[n]) + b'\x22' + struct.pack('<i', v)
    body = b''; exports = []
    for name, im in images.items():
        data = im.tobytes('raw', 'BGRA'); start = 64 + len(body); head = wci(len(data))
        o = wci(N['bAlphaTexture']) + b'\xd3\x00' + byte('Format', 5) + byte('UBits', 7) + byte('VBits', 4) + num('USize', 128) + num('VSize', 16) + num('UClamp', 128) + num('VClamp', 16) + wci(0) + wci(1)
        o += struct.pack('<i', start + len(o) + 4 + len(head) + len(data)) + head + data + struct.pack('<iiBB', 128, 16, 7, 4)
        exports.append((name, len(o), start)); body += o
    no = 64 + len(body); nt = b''.join(wci(len(n) + 1) + n.encode() + b'\0' + I(f) for n, f in names)
    imp = [('Core', 'Package', 0, 'Engine'), ('Core', 'Class', -1, 'Texture')]
    it = b''.join(wci(N[a]) + wci(N[b]) + struct.pack('<i', o) + wci(N[n]) for a, b, o, n in imp); io_ = no + len(nt); eo = io_ + len(it)
    et = b''.join(wci(-2) + wci(0) + I(0) + wci(N[n]) + I(0xf0004) + wci(z) + wci(o) for n, z, o in exports)
    hdr = struct.pack('<IHHIIIIIII', 0x9E2A83C1, 123, 0, 1, len(names), no, len(exports), eo, len(imp), io_) + uuid.uuid5(uuid.NAMESPACE_DNS, PACKAGE.lower() + '.utx').bytes + struct.pack('<III', 1, len(exports), len(names))
    key = sum(map(ord, PACKAGE.lower() + '.utx')) & 255
    return 'Lineage2Ver121'.encode('utf-16le') + bytes(b ^ key for b in hdr + body + nt + it + et)

def picture():
    im = Image.new('RGBA', (128, 16))
    for n, g in enumerate(G):
        on = {(x, y) for y, row in enumerate(g) for x, v in enumerate(row) if v == '#'}
        left = 8 * n + 1
        for x, y in on:
            for a in (-1, 0, 1):
                for b in (-1, 0, 1): im.putpixel((left + x + a, 2 + y + b), (0, 0, 0, 255))
        for x, y in on: im.putpixel((left + x, 2 + y), (255, 255, 255, 255))
    return im

open(sys.argv[1] + f'/{PACKAGE}.utx', 'wb').write(package({'Num': picture()}))
print('written')
