"""Percent of the reuse time on skill and item icons (%0 to %99, bottom right), like the user's video.
Usage: python3 -I build_reuse_percent.py <original L2_SkillTime.utx> <output L2_SkillTime.utx>
The client darkens an icon on cooldown with 360 pictures (Rotation_Type.cooltime0 to 359, one per degree, 32 x 32 DXT3)
and picks one by elapsed / total time. The percent is painted into those pictures in place, so nothing else changes."""
import struct, sys

SIDE, LIGHT = 32, 0xE73C  # RGB565 light gray
GLYPHS = {  # 8 high; # full, + softer
 '%': '.#...#. #+#.+#. .#..#.. ...+#.. ..#+... ..#..#. .#+.#+# .#...#.',
 '0': '+##+ #..# #..# #..# #..# #..# #..# +##+', '1': '.#. ##. .#. .#. .#. .#. .#. ###',
 '2': '+##+ #..# ...# ..+# .+#. +#.. #... ####', '3': '+##+ #..# ...# .##+ ...# ...# #..# +##+',
 '4': '..+# .+## .#.# +#.# #..# #### ...# ...#', '5': '#### #... #... ###+ ...# ...# #..# +##+',
 '6': '+##+ #..# #... ###+ #..# #..# #..# +##+', '7': '#### ...# ..+# ..#. ..#. .+#. .#.. .#..',
 '8': '+##+ #..# #..# +##+ #..# #..# #..# +##+', '9': '+##+ #..# #..# #..# +### ...# #..# +##+'}

def ci(d, p):
    b = d[p]; p += 1; v = b & 0x3f; n = b & 0x80; s = 6
    while b & (0x40 if s == 6 else 0x80):
        b = d[p]; p += 1; v |= (b & 0x7f) << s; s += 7
    return (-v if n else v), p

def pictures(d):
    """name -> offset of the 1024 bytes of DXT3 data"""
    _, _, _, _, nc, no, ec, eo, _, _ = struct.unpack_from('<IHHIIIIIII', d, 0)
    names, p = [], no
    for _ in range(nc):
        l, p = ci(d, p); names.append(d[p:p + l - 1].decode('latin1')); p += l + 4
    out, p = {}, eo
    for _ in range(ec):
        _, p = ci(d, p); _, p = ci(d, p); p += 4; n, p = ci(d, p); p += 4; size, p = ci(d, p); off = 0
        if size: off, p = ci(d, p)
        if names[n].startswith('cooltime') and names[n][8:].isdigit():
            end = off + size
            assert d[end - 10:end] == struct.pack('<iiBB', SIDE, SIDE, 5, 5) and ci(d, end - 1036) == (1024, end - 1034), names[n]
            out[names[n]] = end - 1034
    return out

def text(n):
    """(x, y) -> palette index: 0 light, 2 softer, 1 black edge"""
    on, x = {}, SIDE - 1
    for c in reversed('%' + str(n)):
        rows = GLYPHS[c].split(); x -= len(rows[0])
        for y, row in enumerate(rows):
            for i, v in enumerate(row):
                if v != '.': on[x + i, SIDE - 9 + y] = 0 if v == '#' else 2
        x -= 1
    edge = {(x + a, y + b): 1 for x, y in on for a in (-1, 0, 1) for b in (-1, 0, 1)}
    return {k: v for k, v in {**edge, **on}.items() if 0 <= k[0] < SIDE and 0 <= k[1] < SIDE}

def paint(d, off, px):
    for (bx, by) in {(x // 4, y // 4) for x, y in px}:
        o = off + (by * 8 + bx) * 16; alpha = int.from_bytes(d[o:o + 8], 'little'); index = 0
        for i in range(16):
            v = px.get((bx * 4 + i % 4, by * 4 + i // 4))
            if v is not None: alpha |= 15 << 4 * i
            index |= (1 if v is None else v) << 2 * i  # everything that is not text stays black, with its old alpha
        d[o:o + 16] = alpha.to_bytes(8, 'little') + struct.pack('<HHI', LIGHT, 0, index)

if __name__ == '__main__':
    raw = open(sys.argv[1], 'rb').read(); key = raw[28] ^ 0xC1
    assert raw[:28] == 'Lineage2Ver121'.encode('utf-16le')
    d = bytearray(b ^ key for b in raw[28:]); pics = pictures(d); assert len(pics) == 360, len(pics)
    for name, off in pics.items():
        assert all(d[off + k + 12:off + k + 16] == b'UUUU' for k in range(0, 1024, 16)), name + ' is not an original picture'  # all black
        paint(d, off, text(int(name[8:]) * 100 // 360))
    open(sys.argv[2], 'wb').write(raw[:28] + bytes(b ^ key for b in d)); print('painted', len(pics))
