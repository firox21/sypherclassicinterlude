"""Silver Cloak tradable like the other cloaks, and "Cannot be used in the Olympiad." on the five cloak party skills, in the client files.
Usage: python3 -I build_cloak_trade.py <client folder with the CURRENT files> <output folder>
Changes ItemName_Classic-eu.dat and SkillName_Classic-eu.dat. Run it once, after build_silver_cloak.py."""
import sys, os, struct, zlib
from multiprocessing import get_context
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
CL, OUT = sys.argv[1:3]; sys.argv = [sys.argv[0], '', CL, OUT]
import l2ini
from build_item_icons import ci, wci, u, I
SILVER, GOLDEN, RARE = 13687, 37763, (55052, 28589, 28590, 28591, 28592)
NOTE, END = b' Cannot be used in the Olympiad.', b'\x0cSafePackage\0'
def skip(d, p): n, p = ci(d, p); return p + (n if n >= 0 else -2 * n)
def more(d, p, end):  # the string at p, with the note added
    n, q = ci(d, p); t = d[q:q + n - 1]; assert n > 0 and t.endswith(end) and d[q + n - 1] == 0, t
    t += NOTE + b'\0'; return wci(len(t)) + t
def items(d):
    p = 4; R = []; flags = {}
    for _ in range(u(d, 0)): i = u(d, p); a = skip(d, p + 8); b = skip(d, a); e = skip(d, b + 2) + 18; R.append((i, p, a, b, e)); flags[i] = d[e - 7:e]; p = e
    assert d[p:] == END; out = [d[:4]]
    for i, p, a, b, e in R:
        r = d[p:e]
        if i == SILVER: r = r[:-7] + flags[GOLDEN]
        if i in RARE: r = d[p:a] + more(d, a, b'Reuse time 12 minutes.') + d[b:e]
        out.append(r)
    return b''.join(out) + END
def skills(s):
    n, p = ci(s, 0); out = [s[:p]]; hits = 0
    for k in range(n):
        q = skip(s, p); t = s[p:q]
        if t.endswith(b' The reuse time is fixed.\0'): t = more(s, p, b' The reuse time is fixed.'); hits += 1
        out.append(t + s[q:q + 4]); p = q + 4
    assert hits == 5, hits; return b''.join(out) + s[p:]
def job(a):
    n, f = a; b = open(f'{CL}/system/{n}', 'rb').read(); t = f(l2ini.dec(b, 'l2encdec')); tail = bytearray(b[len(b) - (len(b) - 28) % 128:]); assert len(tail) == 20
    e = l2ini.enc(t, b''); old = zlib.crc32(b[:-20])
    if tail != b'\0' * 19 + b'd':
        o = '<I' if tail[12:16] == struct.pack('<I', old) else '>I'; assert tail[12:16] == struct.pack(o, old), n
        tail[12:16] = struct.pack(o, zlib.crc32(e))
    os.makedirs(OUT + '/system', exist_ok=True); open(f'{OUT}/system/{n}', 'wb').write(e + tail); assert l2ini.dec(e + tail, 'l2encdec') == t
if __name__ == '__main__':
    with get_context('fork').Pool(2) as P: P.map(job, [('ItemName_Classic-eu.dat', items), ('SkillName_Classic-eu.dat', skills)], 1)
