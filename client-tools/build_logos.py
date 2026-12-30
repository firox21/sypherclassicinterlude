"""Builds SysTextures/L2Sypher.utx, the small logos of the Community Board.
Usage: build_logos.py <folder with emblem.png and wordmark.png (cropped, with alpha), and armor0, 6, 8, 10.png for the Visual Armorsets page> <output L2Sypher.utx>
The client draws images in pages at their real size and cuts them to width and height, it never scales them. So a logo
needs a texture made at the size it is shown at. Page use: <img src="L2Sypher.Emblem" width=234 height=241>. EmblemHome is on the home page with the Icon* pictures (icon_*.png, star.png), EmblemSmall on the Gatekeeper, GM-Shop and Services pages."""
import sys, struct, os, uuid
from PIL import Image
LOGOS = [('Emblem', 'emblem.png', (234, 241), 8, 8), ('EmblemMedium', 'emblem.png', (150, 154), 8, 8),
         ('EmblemHome', 'emblem.png', (163, 168), 8, 8), ('Star', 'star.png', (16, 16), 4, 4),
         *((f'Icon{n}', f'icon_{n.lower()}.png', (96, 96), 7, 7) for n in ('Gatekeeper', 'Buffer', 'Shop')),
         ('EmblemSmall', 'emblem.png', (105, 108), 7, 7), ('Wordmark', 'wordmark.png', (180, 70), 8, 7),
         *((f'ArmorSet{n}', f'armor{n}.png', (128, 256), 7, 8) for n in (0, 6, 8, 10))]
SRC, OUT = sys.argv[1:3]

def ci(v):
    neg = v < 0; v = abs(v); b = (0x80 if neg else 0) | (v & 0x3f); v >>= 6; r = [b | (0x40 if v else 0)]
    while v: r.append((v & 0x7f) | (0x80 if v >> 7 else 0)); v >>= 7
    return bytes(r)

names = [(n, 0x4070410) for n in ('None', 'Class', 'Package')] + [(n, 0x4070010) for n in ('Texture', 'Engine', 'Core')]
names += [(n, 0x70010) for n in ('bAlphaTexture', 'Format', 'UBits', 'VBits', 'USize', 'VSize', 'UClamp', 'VClamp')] + [(l[0], 0x70010) for l in LOGOS]
N = {n: i for i, (n, _) in enumerate(names)}
HEADER = 64
body = b''; exports = []
def prop_byte(n, v): return ci(N[n]) + b'\x01' + bytes([v])
def prop_int(n, v): return ci(N[n]) + b'\x22' + struct.pack('<i', v)
for name, png, size, ub, vb in LOGOS:
    w, h = 1 << ub, 1 << vb
    im = Image.open(os.path.join(SRC, png)).convert('RGBa').resize(size, Image.LANCZOS).convert('RGBA')
    full = Image.new('RGBA', (w, h)); full.paste(im, (0, 0))
    data = full.tobytes('raw', 'BGRA'); start = HEADER + len(body)
    o = ci(N['bAlphaTexture']) + b'\xd3\x00' + prop_byte('Format', 5) + prop_byte('UBits', ub) + prop_byte('VBits', vb)
    o += prop_int('USize', w) + prop_int('VSize', h) + prop_int('UClamp', w) + prop_int('VClamp', h) + ci(N['None'])
    o += ci(1); head = ci(len(data))
    o += struct.pack('<i', start + len(o) + 4 + len(head) + len(data)) + head + data + struct.pack('<iiBB', w, h, ub, vb)
    exports.append((name, len(o), start)); body += o
no = HEADER + len(body); nt = b''.join(ci(len(n) + 1) + n.encode() + b'\0' + struct.pack('<I', f) for n, f in names)
io = no + len(nt)
imports = [('Core', 'Package', 0, 'Engine'), ('Core', 'Class', -1, 'Texture')]
it = b''.join(ci(N[a]) + ci(N[b]) + struct.pack('<i', o) + ci(N[n]) for a, b, o, n in imports)
eo = io + len(it)
et = b''.join(ci(-2) + ci(0) + struct.pack('<i', 0) + ci(N[n]) + struct.pack('<I', 0xf0004) + ci(z) + ci(o) for n, z, o in exports)
guid = uuid.uuid5(uuid.NAMESPACE_DNS, 'l2sypher.utx').bytes
hdr = struct.pack('<IHHIIIIIII', 0x9E2A83C1, 123, 0, 1, len(names), no, len(exports), eo, len(imports), io) + guid + struct.pack('<III', 1, len(exports), len(names))
assert len(hdr) == HEADER
key = sum(map(ord, os.path.basename(OUT).lower())) & 255
open(OUT, 'wb').write('Lineage2Ver121'.encode('utf-16le') + bytes(b ^ key for b in hdr + body + nt + it + et))
print(OUT, 'key', hex(key), [(n, z) for n, z, _ in exports])
