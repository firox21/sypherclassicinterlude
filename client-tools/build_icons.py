"""Dominator buff icons: yellow border plus the small icon of the normal buff with the same effect.
Usage: build_icons.py <original Icon.utx> <sample skill1003.dds> <output folder>
Only the 512 byte DXT1 image of each listed texture is replaced; the file size, names and offsets stay the same."""
import sys, struct, io, os
import numpy as np
from PIL import Image

SRC, SAMPLE, OUT = sys.argv[1:4]
# Dominator skill icon -> icon shown small
PAIRS = {'skill1004': 'skill1085', 'skill1005': 'skill1040', 'skill1008': 'skill1036', 'skill1249': 'skill1240',
         'skill1250': 'skill1243', 'skill1256': 'skill1217', 'skill1260': 'skill1087', 'skill1261': 'skill1062',
         'skill1282': 'skill1204', 'skill1364': 'skill1242', 'skill1365': 'skill1059', 'skill1414': 'skill1363',
         'skill1415': 'skill1354', 'skill1416': 'etc_cp_potion_i00', 'skill1427': 'skill1418'}
HEAD = 28            # "Lineage2Ver121", body XOR with one byte
YELLOW = (255, 255, 0)

raw = open(SRC, 'rb').read()
KEY = raw[HEAD] ^ 0xC1
XOR = bytes(i ^ KEY for i in range(256))
d = raw[HEAD:].translate(XOR)

def ci(p):
    b = d[p]; p += 1; neg = b & 0x80; v = b & 0x3f
    if b & 0x40:
        sh = 6
        while True:
            b = d[p]; p += 1; v |= (b & 0x7f) << sh; sh += 7
            if not b & 0x80: break
    return (-v if neg else v), p

nc, no, ec, eo = struct.unpack_from('<4I', d, 12)
names = []; p = no
for _ in range(nc):
    l, p = ci(p)
    if l < 0: names.append(d[p:p - 2 * l].decode('utf-16le')[:-1]); p -= 2 * l
    else: names.append(d[p:p + l - 1].decode('latin1')); p += l
    p += 4
where = {}; p = eo
for _ in range(ec):
    c, p = ci(p); s, p = ci(p); p += 4; n, p = ci(p); p += 4; size, p = ci(p); off = 0
    if size: off, p = ci(p)
    where.setdefault(names[n].lower(), []).append((off, size))

def dxt1_offset(name):
    """Offset of the 32x32 DXT1 image: compact size 512, data, then width and height."""
    (off, size), = where[name]
    hits = []; k = d.find(b'\x40\x08', off, off + size)
    while k >= 0:
        if d[k + 514:k + 522] == struct.pack('<II', 32, 32): hits.append(k + 2)
        k = d.find(b'\x40\x08', k + 1, off + size)
    assert len(hits) == 1, (name, hits)
    return hits[0]

DDS = open(SAMPLE, 'rb').read()
def decode(data): return Image.open(io.BytesIO(DDS[:128] + data)).convert('RGB')
def icon(name): o = dxt1_offset(name); return d[o:o + 512]

LEVELS = np.array([31, 63, 31])
def expand(c): return np.round(c * 255.0 / LEVELS)

def encode_block(px, w):
    """Best 4 colour DXT1 block found for 16 pixels: all pairs of the block's colours, then local search."""
    def cost(a, b):          # a, b: (n, 3) in 565 levels
        A, B = expand(a), expand(b)
        pal = np.stack([A, B, (2 * A + B) / 3, (A + 2 * B) / 3], 1)
        e = ((pal[:, None] - px[None, :, None]) ** 2 * (0.3, 0.59, 0.11)).sum(-1)
        return (e.min(-1) * w).sum(-1), e.argmin(-1)
    q = np.unique(np.round(px * LEVELS / 255.0).astype(int), axis=0)
    i, j = np.meshgrid(range(len(q)), range(len(q)))
    a, b = q[i.ravel()], q[j.ravel()]
    e, _ = cost(a, b)
    best = None
    for s in np.argsort(e)[:4]:
        cur = np.concatenate([a[s], b[s]]); ce = e[s]
        while True:
            steps = np.concatenate([np.eye(6, dtype=int) * k for k in (-4, -2, -1, 1, 2, 4)])
            cand = np.clip(cur + steps, 0, np.tile(LEVELS, 2)); ne, _ = cost(cand[:, :3], cand[:, 3:])
            if ne.min() >= ce - 1e-9: break
            cur, ce = cand[ne.argmin()], ne.min()
        if best is None or ce < best[0]: best = (ce, cur)
    c = best[1]; _, idx = cost(c[None, :3], c[None, 3:]); idx = idx[0]
    x, y = [int(v[0]) << 11 | int(v[1]) << 5 | int(v[2]) for v in (c[:3], c[3:])]
    if x < y: x, y = y, x; idx = np.array([1, 0, 3, 2])[idx]
    if x == y: idx = np.zeros(16, int)      # equal endpoints would switch to the 3 colour mode
    return struct.pack('<HHI', x, y, sum(int(v) << 2 * n for n, v in enumerate(idx)))

def compose(big, small):
    im = decode(icon(big))
    im.paste(decode(icon(small)).resize((15, 15), Image.LANCZOS), (16, 16))
    a = np.array(im); a[0] = a[-1] = YELLOW; a[:, 0] = a[:, -1] = YELLOW
    return a

def encode(a, old):
    before = np.array(decode(old)); edge = np.ones((32, 32)); edge[0] = edge[-1] = 3; edge[:, 0] = edge[:, -1] = 3
    out = b''
    for y in range(0, 32, 4):
        for x in range(0, 32, 4):
            s = np.s_[y:y + 4, x:x + 4]; n = (y // 4 * 8 + x // 4) * 8
            out += old[n:n + 8] if (a[s] == before[s]).all() else encode_block(a[s].reshape(16, 3).astype(float), edge[s].ravel())
    return out

if __name__ == '__main__':
    new = bytearray(d); os.makedirs(OUT + '/icons', exist_ok=True)
    done = {'skill1003': DDS[128:640]}      # the user's own icon, as sent
    for big, small in PAIRS.items(): done[big] = encode(compose(big, small), icon(big))
    for name, data in done.items():
        assert len(data) == 512
        o = dxt1_offset(name); new[o:o + 512] = data
        open(f'{OUT}/icons/{name}.dds', 'wb').write(DDS[:128] + data)
    res = raw[:HEAD] + bytes(new).translate(XOR)
    assert len(res) == len(raw)
    open(OUT + '/Icon.utx', 'wb').write(res)
    print(len(done), 'icons written')
