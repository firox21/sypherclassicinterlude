"""Buffer window (Christina) in dark purple, with the server logo and the title Buffer in the corner.
Usage: build_buffer_theme.py <original blue ChristinaV1.utx> <emblem.png> <output ChristinaV1.utx> [preview folder]
Every texture is raw BGRA, so its pixels are changed in place and the file keeps its size, names and offsets.
Blues become purple and darker. Gold, red and white stay, and so do the portraits and the skill pictures."""
import struct, re, sys, os
import numpy as np
from PIL import Image, ImageDraw, ImageFont
SRC, EMBLEM, OUT = sys.argv[1:4]
PREVIEW = sys.argv[4] if len(sys.argv) > 4 else None
HUE, DARKER = 272, 0.72
raw = open(SRC, 'rb').read(); K = raw[28] ^ 0xC1; T = bytes(i ^ K for i in range(256))
d = bytearray(raw[28:].translate(T))

def ci(p):
    b = d[p]; p += 1; neg = b & 0x80; v = b & 0x3f
    if b & 0x40:
        sh = 6
        while True:
            b = d[p]; p += 1; v |= (b & 0x7f) << sh; sh += 7
            if not b & 0x80: break
    return (-v if neg else v), p

def textures():
    nc, no, ec, eo = struct.unpack_from('<4I', d, 12); names = []; p = no
    for _ in range(nc):
        l, p = ci(p); names.append(d[p:p + l - 1].decode('latin1')); p += l + 4
    p = eo
    for _ in range(ec):
        _, p = ci(p); _, p = ci(p); p += 4; n, p = ci(p); p += 4; z, p = ci(p); q = 0
        if z: q, p = ci(p)
        r = {}
        while True:
            k, q = ci(q)
            if names[k] == 'None': break
            b = d[q]; q += 1; t, s = b & 15, (b >> 4) & 7
            if s == 5: L = d[q]; q += 1
            else: L = [1, 2, 4, 12, 16][s]
            if t == 3: continue
            r[names[k]] = d[q] if t == 1 else struct.unpack_from('<i', d, q)[0]; q += L
        assert r['Format'] == 5
        w, h = r['USize'], r['VSize']; size = w * h * 4
        for a in range(q, q + 4000):
            v, b = ci(a)
            if v == size and d[b + size:b + size + 8] == struct.pack('<II', w, h): yield names[n], b, w, h; break
        else: raise ValueError(names[n])

def purple(a):
    """a: h, w, 4 as RGBA. Hues from teal to violet go to one purple; the change fades out at both ends."""
    c = a[..., :3].astype(float) / 255; hi, lo = c.max(-1), c.min(-1); s = np.where(hi > 0, (hi - lo) / np.maximum(hi, 1e-6), 0)
    r, g, b = c[..., 0], c[..., 1], c[..., 2]; dl = np.maximum(hi - lo, 1e-6)
    h = np.where(hi == r, ((g - b) / dl) % 6, np.where(hi == g, (b - r) / dl + 2, (r - g) / dl + 4)) * 60
    m = np.clip((h - 140) / 25, 0, 1) * np.clip((335 - h) / 25, 0, 1) * np.clip((s - .1) / .15, 0, 1)
    def rgb(H, S, V):
        k = lambda n: (n + H / 60) % 6
        f = lambda n: V - V * S * np.clip(np.minimum(k(n), 4 - k(n)), 0, 1)
        return np.stack([f(5), f(3), f(1)], -1)
    new = rgb(np.full_like(h, HUE), np.clip(s * .86, 0, 1), hi * (DARKER + (1 - DARKER) * np.clip((hi - .5) / .4, 0, 1)))
    out = a.copy(); out[..., :3] = np.round((c * (1 - m[..., None]) + new * m[..., None]) * 255).astype('uint8'); return out

emblem = Image.open(EMBLEM).convert('RGBa'); emblem = emblem.resize((42, 43), Image.LANCZOS).convert('RGBA')
emblem = Image.merge('RGBA', [c.point(lambda v: min(255, round(v * 1.35))) for c in emblem.split()[:3]] + [emblem.getchannel('A')])
TITLE = ImageFont.truetype(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'BarlowSemiCondensed-Bold.ttf'), 19)      # SIL Open Font License
count = 0
for name, at, w, h in textures():
    size = w * h * 4
    a = np.asarray(Image.frombytes('RGBA', (w, h), bytes(d[at:at + size]), 'raw', 'BGRA')).copy(); old = a.copy()
    page = name == 'Home' or name.startswith('Bg_')
    if page: a[12:53, 4:132] = a[12:53, 630:758][:, ::-1]        # the clean right corner, mirrored over the old sun and title
    a = purple(a)
    if name.startswith('Bg_'): a[72:276, 518:743] = old[72:276, 518:743]
    elif name == 'Home': 
        k = np.clip((np.arange(185, 369) - 185) / 30, 0, 1)[None, :, None]        # the picture fades into the banner
        a[72:209, 185:369] = np.round(old[72:209, 185:369] * k + a[72:209, 185:369] * (1 - k)).astype('uint8')
    elif re.match(r'b\d', name): a[9:44, 10:46] = old[9:44, 10:46]
    im = Image.fromarray(a)
    if page: im.alpha_composite(emblem, (13, 12)); ImageDraw.Draw(im).text((58, 38), 'Buffer', font=TITLE, fill=(246, 227, 180, 255), anchor='ls')
    d[at:at + size] = im.tobytes('raw', 'BGRA'); count += 1
    if PREVIEW: im.save(os.path.join(PREVIEW, name + '.png'))
open(OUT, 'wb').write(raw[:28] + bytes(d).translate(T))
print(count, 'textures', os.path.getsize(OUT) == len(raw))
