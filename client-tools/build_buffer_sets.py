"""Buffer window: the Share button gets an X (it clears a set), Icon_sword becomes the edit button and the hint under "My sets" is rewritten.
Usage: build_buffer_sets.py <purple ChristinaV1.utx> <output ChristinaV1.utx> [preview folder]
Pixels are changed in place, so the file keeps its size and names."""
import os, sys, struct
import numpy as np
from PIL import Image, ImageDraw, ImageFont
SRC, OUT = sys.argv[1:3]
PREVIEW = sys.argv[3] if len(sys.argv) > 3 else None
HERE = os.path.dirname(os.path.abspath(__file__))
code = open(os.path.join(HERE, 'build_buffer_theme.py')).read()
g = {'SRC': SRC, 'struct': struct}
exec(code[code.index("raw = open"):code.index("def purple")], g)
d, raw, T = g['d'], g['raw'], g['T']
FONT = os.path.join(HERE, 'BarlowSemiCondensed-Bold.ttf')

def cross(im, colour):
    a = np.asarray(im).astype(float)
    # the two people stand between columns 5 and 30: paint the button's own background over them
    top, bottom = a[7, 5:31].copy(), a[25, 5:31].copy()
    a[8:25, 5:31] = top[None] + (bottom - top)[None] * np.linspace(0, 1, 17)[:, None, None]
    im = Image.fromarray(a.round().astype('uint8'))
    big = Image.new('RGBA', (40 * 8, 32 * 8)); pen = ImageDraw.Draw(big)
    for p in ((11, 10, 23, 22), (23, 10, 11, 22)):
        pen.line([v * 8 for v in p], fill=colour, width=30)
        for x, y in (p[:2], p[2:]): pen.ellipse((x * 8 - 15, y * 8 - 15, x * 8 + 15, y * 8 + 15), fill=colour)
    im.alpha_composite(big.resize((40, 32), Image.LANCZOS).crop((0, 0, 40, 32)))
    return im

def pencil(save, lit):
    """The 18x18 edit button: the Save button made small, a pencil in place of the disk (drawn on Icon_sword, not used any more)."""
    face = save.crop((0, 0, 34, 32))
    a = np.asarray(face).astype(float)
    top, bottom = a[4, 4:30].copy(), a[27, 4:30].copy()
    a[5:27, 4:30] = top[None] + (bottom - top)[None] * np.linspace(0, 1, 22)[:, None, None]
    small = Image.fromarray(a.round().astype('uint8')).resize((18, 18), Image.LANCZOS)
    big = Image.new('RGBA', (144, 144)); pen = ImageDraw.Draw(big)
    gold = (255, 226, 140, 255) if lit else (222, 184, 104, 255)
    q = lambda *p: [(x * 8, y * 8) for x, y in p]
    pen.polygon(q((11, 3.5), (14.5, 7), (8, 13.5), (4.5, 10)), fill=gold)      # body
    pen.polygon(q((4.5, 10), (8, 13.5), (3.5, 14.5)), fill=(245, 236, 214, 255))  # tip
    pen.line(q((9.8, 4.7), (13.3, 8.2)), fill=(70, 45, 90, 255), width=7)
    small.alpha_composite(big.resize((18, 18), Image.LANCZOS))
    out = Image.new('RGBA', (64, 64)); out.paste(small, (0, 0))
    return out

all_textures = {name: (at, w, h) for name, at, w, h in g['textures']()}
def picture(name):
    at, w, h = all_textures[name]
    return Image.frombytes('RGBA', (w, h), bytes(d[at:at + w * h * 4]), 'raw', 'BGRA')
saves = {'Icon_sword': picture('Save'), 'Icon_sword_down': picture('Save_down')}

done = 0
for name, at, w, h in g['textures']():
    if name not in ('Home', 'Share', 'Share_down', 'Icon_sword', 'Icon_sword_down'): continue
    size = w * h * 4
    im = Image.frombytes('RGBA', (w, h), bytes(d[at:at + size]), 'raw', 'BGRA')
    if name == 'Home':
        a = np.asarray(im).astype(float)
        top, bottom = a[225, 116:720], a[250, 116:720]
        a[226:250, 116:720] = top[None] + (bottom - top)[None] * np.linspace(0, 1, 24)[:, None, None]
        im = Image.fromarray(a.round().astype('uint8'))
        ImageDraw.Draw(im).text((119, 241), 'Saves the buffs you are wearing now. Click a set name to change it, X to clear it.',
                                font=ImageFont.truetype(FONT, 15), fill=(150, 142, 166, 255), anchor='ls')
    elif name in saves:
        im = pencil(saves[name], name.endswith('down'))
    else:
        im.paste(cross(im.crop((0, 0, 40, 32)), (255, 226, 140, 255) if name.endswith('down') else (222, 184, 104, 255)), (0, 0))
    d[at:at + size] = im.tobytes('raw', 'BGRA'); done += 1
    if PREVIEW: im.save(os.path.join(PREVIEW, name + '.png'))
assert done == 5
open(OUT, 'wb').write(raw[:28] + bytes(d).translate(T))
print('ok', os.path.getsize(OUT) == len(raw))
