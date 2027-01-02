"""DXT1 for 32x32 icons. The client draws the icon under the mouse (drag) only for compressed pictures, like Icon.utx."""
import struct
import numpy as np
from PIL import Image

def _565(c):
    c = np.clip(c, 0, 255)
    return (np.round(c[..., 0] * 31 / 255).astype(int) << 11) | (np.round(c[..., 1] * 63 / 255).astype(int) << 5) | np.round(c[..., 2] * 31 / 255).astype(int)
def _rgb(v):
    r, g, b = v >> 11, (v >> 5) & 63, v & 31
    return np.stack([(r << 3) | (r >> 2), (g << 2) | (g >> 4), (b << 3) | (b >> 2)], -1).astype(float)

def _fit(px, a, b):
    """best 4 colour block among the endpoint pairs a[k], b[k] (565 numbers)"""
    hi, lo = np.maximum(a, b), np.minimum(a, b)
    keep = hi > lo; hi, lo = hi[keep], lo[keep]
    if not len(hi): return None
    c0, c1 = _rgb(hi), _rgb(lo)
    pal = np.stack([c0, c1, np.floor((2 * c0 + c1) / 3), np.floor((c0 + 2 * c1) / 3)], 1)  # k x 4 x 3
    d = ((pal[:, None, :, :] - px[None, :, None, :]) ** 2).sum(-1)  # k x 16 x 4
    err = d.min(2).sum(1); k = err.argmin()
    return err[k], int(hi[k]), int(lo[k]), d[k].argmin(1)

def _block(px):
    cols = np.unique(_565(px))
    if len(cols) == 1:
        v = int(cols[0]); return struct.pack('<HHI', v, v, 0)
    i, j = np.triu_indices(len(cols), 1)
    best = _fit(px, cols[i], cols[j])
    for _ in range(4):  # least squares endpoints for the chosen indices, then small steps around them
        err, hi, lo, idx = best
        w = np.array([1, 0, 2 / 3, 1 / 3])[idx]; A = np.stack([w, 1 - w], 1)
        e = np.linalg.lstsq(A, px, rcond=None)[0]
        ends = []
        for v in (int(_565(e[0])), int(_565(e[1])), hi, lo):
            r, g, b = v >> 11, (v >> 5) & 63, v & 31
            ends.append([(min(max(r + x, 0), 31) << 11) | (min(max(g + y, 0), 63) << 5) | min(max(b + z, 0), 31) for x in (-1, 0, 1) for y in (-1, 0, 1) for z in (-1, 0, 1)])
        new = best
        for first, second in ((0, 1), (2, 3)):
            a, b = np.meshgrid(ends[first], ends[second]); f = _fit(px, a.ravel(), b.ravel())
            if f and f[0] < new[0]: new = f
        if new[0] >= best[0]: break
        best = new
    _, hi, lo, idx = best
    return struct.pack('<HHI', hi, lo, sum(int(v) << (2 * n) for n, v in enumerate(idx)))

def encode(im):
    a = np.asarray(im.convert('RGBA'), float); assert a.shape == (32, 32, 4) and (a[..., 3] == 255).all(), 'opaque 32x32 only'
    return b''.join(_block(a[y:y + 4, x:x + 4, :3].reshape(16, 3)) for y in range(0, 32, 4) for x in range(0, 32, 4))

def decode(data):
    im = Image.frombytes('RGBA', (32, 32), data, 'bcn', 1); im.putalpha(255); return im
