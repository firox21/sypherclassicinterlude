"""Next Target (Range) button and Ctrl+T (Monsters / Players).
usage: python3 build_next_target.py <client system folder with the CURRENT files> <icon.png 32x32> <output folder>
- ActionName_Classic-eu.dat: action 2000 (handled inside the client, see patch_next_target.py), icon SysTextures/SypherTarget.utx
- Interface.xdat: new hotkey Ctrl+T, shortcut command "test" (Alt+T keeps the status window)
- Interface.u: the empty Shortcut.HandleShortcutTest does action 2001 (the toggle)
Copy the tools to /tmp first (upk.py, val.py, uc.py)."""
import sys, os, struct, zlib
SRC, ICON, OUT = sys.argv[1:4]
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [HERE, '/tmp']
import upk; upk.D = SRC.rstrip('/') + '/'
from val import *
from upk_w import wci
import l2ini
sys.argv = [sys.argv[0], '', os.path.dirname(SRC.rstrip("/")), OUT]
import build_item_icons as B
from PIL import Image
os.makedirs(OUT + '/system', exist_ok=True); os.makedirs(OUT + '/SysTextures', exist_ok=True)
END = b'\x0cSafePackage\0'
u32 = lambda b, p: struct.unpack_from('<I', b, p)[0]
I = lambda v: struct.pack('<i', v)
def read(n): return l2ini.dec(open(f'{upk.D}{n}', 'rb').read(), 'l2encdec')
def write(n, t):  # the last 20 bytes hold a checksum
    b = open(f'{upk.D}{n}', 'rb').read(); tail = bytearray(b[len(b) - (len(b) - 28) % 128:]); assert len(tail) == 20
    e = l2ini.enc(t, b''); old = zlib.crc32(b[:-20])
    if tail != b'\0' * 19 + b'd':
        f = '<I' if tail[12:16] == struct.pack('<I', old) else '>I'; assert tail[12:16] == struct.pack(f, old), n
        tail[12:16] = struct.pack(f, zlib.crc32(e))
    open(f'{OUT}/system/{n}', 'wb').write(e + tail); assert l2ini.dec(e + tail, 'l2encdec') == t
# --- names, icon, action
pool = read('L2GameDataName.dat'); assert pool.endswith(END); names = []; p = 4
for _ in range(u32(pool, 0)): l = u32(pool, p); names.append(pool[p + 4:p + 4 + l].decode('utf-16le')); p += 4 + l
assert p == len(pool) - len(END); first = len(names)
ICONNAME = 'SypherTarget.nexttarget_range'
assert ICONNAME not in names; names.append(ICONNAME)
if 'targetnext2' not in names: names.append('targetnext2')  # the command a macro gets when the button is dragged in
B.PACKAGE = 'SypherTarget'
open(OUT + '/SysTextures/SypherTarget.utx', 'wb').write(B.package({'nexttarget_range': Image.open(ICON).convert('RGBA')}))
write('L2GameDataName.dat', struct.pack('<I', len(names)) + pool[4:p] + b''.join(struct.pack('<I', 2 * len(x)) + x.encode('utf-16le') for x in names[first:]) + END)
S = lambda s: wci(len(s) + 1) + s.encode('latin1') + b'\0'
a = read('ActionName_Classic-eu.dat'); assert a.endswith(END) and S('Next Target (Range)') not in a
rec = I(1) + I(2000) + I(-1) + I(1) + wci(1) + I(-2) + S('Next Target (Range)') + I(first) + I(1) + S('Select the nearest attackable target within 1400. (/targetnext2)') + bytes(4) + I(names.index('targetnext2'))
write('ActionName_Classic-eu.dat', struct.pack('<I', u32(a, 0) + 1) + a[4:-len(END)] + rec + END)
# --- /targetnext2: command id 2000, handled by the patched NWindow.dll
c = read('CommandName_Classic-eu.dat'); assert c.endswith(END) and S('targetnext2') not in c
write('CommandName_Classic-eu.dat', struct.pack('<I', u32(c, 0) + 1) + c[4:-len(END)] + I(2000) + I(2000) + S('targetnext2') + END)
# --- Ctrl+T
X = open(upk.D + 'Interface.xdat', 'rb').read()
C = lambda s: bytes([len(s) + 1]) + s.encode() + b'\0'
g = X.index(C('GamingStateShortcut') + C('GamingState'))
p = g + len(C('GamingStateShortcut') + C('GamingState'))
flag, count = struct.unpack_from('<2i', X, p); q_ = p + 8
for _ in range(count):
    key, k1, k2 = struct.unpack_from('<3i', X, q_); assert not (key == ord('T') and 0x11 in (k1, k2)), 'Ctrl+T is taken'
    q_ += 12; q_ += 1 + X[q_] + 4
rec_ = struct.pack('<3i', ord('T'), 0x11, 0) + C('test') + struct.pack('<i', 1)
open(OUT + '/system/Interface.xdat', 'wb').write(X[:p + 4] + struct.pack('<i', count + 1) + rec_ + X[p + 8:])
print('shortcuts', count, '->', count + 1)
# --- Interface.u
pass
cls = uc.CL['shortcut']
f = next(x for x in (info(('Interface', n)) for n in q.kids[cls[1]]['handleshortcuttest']) if x.cls == 'Function')
c, sz = final(body(cls, '{\n\tDoAction(GetItemID(2001));\n}', f.locals, f.ret), oi, ni)
dd = bytearray(q.d); i = f.o[1] - 1; e = q.exp[i]; o = q.d[e[6]:e[6] + e[5]]; n = f.spos - e[6]; assert o[n:n + len(f.code)] == f.code
new = o[:n - 4] + struct.pack('<I', sz) + c + o[n + len(f.code):]; moved = {i: (len(new), len(dd))}; dd += new
eo = q.hdr[7]; neo = len(dd); p = eo
for j, (c_, s, ou, _, fl, z, of) in enumerate(q.exp):
    _, p = q.ci(p); _, p = q.ci(p); p += 4; nm, p = q.ci(p); p += 4; zz, p = q.ci(p); assert zz == z
    if z: _, p = q.ci(p)
    z, of = moved.get(j, (z, of))
    dd += wci(c_) + wci(s) + struct.pack('<i', ou) + wci(nm) + struct.pack('<I', fl) + wci(z) + (wci(of) if z else b'')
struct.pack_into('<I', dd, 24, neo)
open(OUT + '/system/Interface.u', 'wb').write(open(upk.D + 'Interface.u', 'rb').read()[:28] + bytes(x ^ 0xAC for x in dd))
print('done: action record', len(rec), 'bytes, HandleShortcutTest', len(f.code), '->', len(c))
