"""M. Critical in the character status window as a percentage (64 -> 6.40%).
Usage: python3 build_mcrit_percent.py <output folder>
Input is the player's current Interface.u (folder D of upk.py, script sources extracted to /tmp/src/Interface, see README.md).
Patches UpdateInterface of DetailStatusWnd and DetailStatusWndClassic."""
import sys, struct, os
sys.path.insert(0, '/tmp')
OUT = sys.argv[1]

def wci(v):
    a = abs(v); b = (0x80 if v < 0 else 0) | (a & 0x3f); a >>= 6; o = bytearray([b | (0x40 if a else 0)])
    while a: o.append((a & 0x7f) | (0x80 if a > 0x7f else 0)); a >>= 7
    return bytes(o)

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
    def percent(b):
        old = 'GetTextBoxHandle(m_WindowName $ ".txtMagicCritical").SetText(String(nMagicCriticalRate));'
        return once(b, old, 'GetTextBoxHandle(m_WindowName $ ".txtMagicCritical").SetText(string(nMagicCriticalRate / 10) $ "." $ string(nMagicCriticalRate - (nMagicCriticalRate / 10) * 10) $ "0%");')
    dd = bytearray(q.d); moved = {}
    def put(i, data): moved[i] = (len(data), len(dd)); dd.extend(data)
    for cn, fn, change in (('DetailStatusWnd', 'UpdateInterface', percent), ('DetailStatusWndClassic', 'UpdateInterface', percent)):
        cls = CL[cn.lower()]; ti = next(i for i, e in enumerate(q.exp) if e[3] == 'ScriptText' and e[2] == cls[1])
        src = q.text(ti).replace('\r\n', '\n'); assert '"0%");' not in src, 'this Interface.u already has it'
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

os.makedirs(f'{OUT}/system', exist_ok=True)
open(f'{OUT}/system/Interface.u', 'wb').write(interface())
