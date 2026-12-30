"""Animations of the masterwork cloak skills, shown on every player who has the buff.
Usage: python3 -I build_cloak_effects.py <client folder> <output folder>
Writes system/SypherEffects.u (new) and system/AbnormalDefaultEffect.dat.
Copies the client's own effects (LineageEffect.u) with other colors into a small package of their own, together with
recolored copies of the textures and meshes they use. No original effect changes.
The client shows them through five abnormal visual effect numbers that nothing on the server used
(INFINITE_SHIELD1_AVE to INFINITE_SHIELD4_AVE = 183 to 186, INFINITE_SHIELD4_AVE_2 = 206), so the server needs no new jar."""
import sys, os, struct, copy, colorsys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import l2ini
CL, OUT = sys.argv[1:3]
PKG = 'SypherEffects'
F = lambda *v: struct.pack(f'<{len(v)}f', *v)
I = lambda v: struct.pack('<i', v)

# ---------------------------------------------------------------- packages
def rci(d, p):
    b = d[p]; p += 1; n = b & 0x80; v = b & 0x3f
    if b & 0x40:
        s = 6
        while 1:
            b = d[p]; p += 1; v |= (b & 0x7f) << s; s += 7
            if not b & 0x80: break
    return (-v if n else v), p
def wci(v):
    n = v < 0; v = abs(v); b = (0x80 if n else 0) | (v & 0x3f); v >>= 6; r = [b | 0x40 if v else b]
    while v: c = v & 0x7f; v >>= 7; r.append(c | (0x80 if v else 0))
    return bytes(r)
class Pkg:
    def __init__(s, rel):
        raw = open(f'{CL}/{rel}', 'rb').read(); k = raw[28] ^ 0xC1; d = s.d = raw[28:].translate(bytes(i ^ k for i in range(256)))
        _, s.ver, s.lic, _, nc, no, ec, eo, ic, io = struct.unpack_from('<IHHIIIIIII', d); s.names = []; s.nflag = {}; p = no
        for _ in range(nc):
            l, p = rci(d, p); t = d[p:p + l - 1].decode('latin1'); p += l; s.names.append(t); s.nflag[t] = struct.unpack_from('<I', d, p)[0]; p += 4
        s.imp = []; p = io
        for _ in range(ic):
            a, p = rci(d, p); b, p = rci(d, p); o, = struct.unpack_from('<i', d, p); n, p = rci(d, p + 4); s.imp.append((s.names[a], s.names[b], o, s.names[n]))
        s.exp = []; p = eo
        for _ in range(ec):
            c, p = rci(d, p); su, p = rci(d, p); o, = struct.unpack_from('<i', d, p); n, p = rci(d, p + 4); f, = struct.unpack_from('<I', d, p); z, p = rci(d, p + 4); a = 0
            if z: a, p = rci(d, p)
            s.exp.append((c, su, o, s.names[n], f, z, a))
        s.base = rel.split('/')[-1].split('.')[0]
    def cls(s, i): c = s.exp[i][0]; return 'Class' if not c else s.imp[-c - 1][3] if c < 0 else s.exp[c - 1][3]
    def ref(s, r):
        """object number -> chain of (class package, class, name), outermost first"""
        if not r: return None
        o = []
        while r:
            if r < 0: a, b, r, n = s.imp[-r - 1]; o.append((a, b, n))
            else:
                i = r - 1; r = s.exp[i][2]; o.append(('Core', 'Package', s.exp[i][3]) if s.cls(i) == 'Package' else ('Engine', s.cls(i), s.exp[i][3]))
                if not r: o.append(('Core', 'Package', s.base))
        return tuple(reversed(o))
    def find(s, name, cls):
        r = [i for i, e in enumerate(s.exp) if e[3].lower() == name.lower() and s.cls(i) == cls]; assert len(r) == 1, (name, r); return r[0]

# ---------------------------------------------------------------- property lists as trees: [name, type, struct, index, value]
RAW = {'Vector', 'Rotator', 'Color', 'Plane'}
LISTS = {'ColorScale', 'SizeScale', 'RevolutionScale', 'VelocityScale', 'Materials'}
def rprops(k, p, d=None):
    d = d if d is not None else k.d; o = []
    while 1:
        n, p = rci(d, p); n = k.names[n]
        if n == 'None': return o, p
        i = d[p]; p += 1; t = i & 15; z = i >> 4 & 7; st = None; ix = 0
        if t == 10: st, p = rci(d, p); st = k.names[st]
        if z < 5: z = (1, 2, 4, 12, 16)[z]
        elif z == 5: z = d[p]; p += 1
        elif z == 6: z, = struct.unpack_from('<H', d, p); p += 2
        else: z, = struct.unpack_from('<I', d, p); p += 4
        if t == 3: o.append([n, 3, None, 0, bool(i & 128)]); continue
        if i & 128: ix = d[p]; p += 1; assert ix < 128
        v = d[p:p + z]; p += z
        if t == 5: v = ('ref', k.ref(rci(v, 0)[0]))
        elif t == 6: v = ('name', k.names[rci(v, 0)[0]])
        elif t == 10 and st not in RAW: v, q = rprops(k, 0, v); assert q == z, (n, st)
        elif t == 9:
            c, q = rci(v, 0); a = []
            for _ in range(c):
                if n in LISTS: x, q = rprops(k, q, v)
                else: assert n == 'Emitters', n; x, q = rci(v, q)
                a.append(x)
            assert q == z; v = a
        else: assert t in (1, 2, 4, 10, 13), (n, t)
        o.append([n, t, st, ix, v])
def wprops(w, L):
    o = b''
    for n, t, st, ix, v in L:
        if t == 3: o += wci(w.name(n)) + bytes([0x53 | (0x80 if v else 0), 0]); continue
        if t == 5: b = wci(w.obj(v[1]))
        elif t == 6: b = wci(w.name(v[1]))
        elif t == 9: b = wci(len(v)) + b''.join(wprops(w, x) if isinstance(x, list) else wci(x) for x in v)
        elif isinstance(v, list): b = wprops(w, v)
        else: b = v
        z = len(b); c = {1: 0, 2: 1, 4: 2, 12: 3, 16: 4}.get(z); tail = b''
        if c is None: c, tail = (5, bytes([z])) if z < 256 else (6, struct.pack('<H', z))
        o += wci(w.name(n)) + bytes([t | c << 4 | (0x80 if ix else 0)]) + (wci(w.name(st)) if t == 10 else b'') + tail + (bytes([ix]) if ix else b'') + b
    return o + wci(w.name('None'))

class Writer:
    def __init__(s): s.names = {}; s.flags = {}; s.imps = {}; s.exps = []; s.local = {}
    def name(s, n): return s.names.setdefault(n, len(s.names))
    def obj(s, chain):
        if not chain: return 0
        if chain[-1][0] == 'local': return s.local[chain[-1][1]]
        r = 0
        for i in range(1, len(chain) + 1):
            key = chain[:i]
            if key not in s.imps: s.imps[key] = None; s.imps[key] = -len(s.imps)
        return s.imps[chain]

# ---------------------------------------------------------------- colors
def ramp(stops):
    """brightness -> color"""
    def f(r, g, b):
        l = max(r, g, b) * .75 + (r + g + b) / 3 * .25
        for (a, ca), (z, cz) in zip(stops, stops[1:]):
            if l <= z: t = (l - a) / (z - a); return tuple(round(x + (y - x) * t) for x, y in zip(ca, cz))
        return stops[-1][1]
    return f
PURPLE = ramp([(0, (0, 0, 0)), (110, (74, 8, 128)), (190, (158, 38, 246)), (255, (232, 176, 255))])
GOLD = ramp([(0, (0, 0, 0)), (110, (150, 58, 0)), (190, (255, 146, 8)), (255, (255, 228, 140))])
EMBER = ramp([(0, (0, 0, 0)), (110, (136, 22, 0)), (190, (252, 72, 6)), (255, (255, 186, 96))])
GREY = ramp([(0, (0, 0, 0)), (255, (255, 255, 255))])
def dxt(b, f, step):
    """recolors DXT1 (step 8) or DXT3/DXT5 (step 16, transparency first) blocks through their end colors"""
    def un(c): return (c >> 11) * 255 // 31, (c >> 5 & 63) * 255 // 63, (c & 31) * 255 // 31
    def pk(c): return round(c[0] * 31 / 255) << 11 | round(c[1] * 63 / 255) << 5 | round(c[2] * 31 / 255)
    memo = {}; o = bytearray(b)
    for p in range(step - 8, len(b), step):
        a, z, bits = struct.unpack_from('<HHI', b, p)
        for c in (a, z):
            if c not in memo: memo[c] = pk(f(*un(c)))
        x, y = memo[a], memo[z]
        if step == 16: pass   # always four colors
        elif a > z:   # four colors
            if x < y: x, y = y, x; bits ^= 0x55555555
            elif x == y: bits = 0
        elif x > y: # three colors and a clear one: swap the two end colors only
            x, y = y, x; low, high = bits & 0x55555555, bits >> 1 & 0x55555555; bits = (low ^ (0x55555555 & ~high)) | high << 1
        struct.pack_into('<HHI', o, p, x, y, bits)
    return bytes(o)

# ---------------------------------------------------------------- what is built
LE = Pkg('system/LineageEffect.u'); TXS = [Pkg('SysTextures/LineageEffectsTextures.utx'), Pkg('SysTextures/LineageEffectsTextures2.utx')]; SM = Pkg('StaticMeshes/LineageEffectsStaticmeshes.usx')
W = Writer(); jobs = []
def add(name, cls, group, flags, build):
    """build(position in the file) -> bytes; always the same length"""
    W.exps.append([name, cls, group, flags]); jobs.append(build); W.local[(group, name)] = len(W.exps); return ('local', (group, name))
CORE = lambda c: (('Core', 'Package', 'Engine'), ('Core', 'Class', c))
textures = {}; meshes = {}
def texture(src, tag, f):
    key = src + '_' + tag
    if key in textures: return textures[key]
    TX = next(x for x in TXS if any(e[3].lower() == src.lower() for e in x.exp)); i = TX.find(src, 'Texture'); e = TX.exp[i]; d = TX.d; end = e[6] + e[5]; L, p = rprops(TX, e[6]); q = {x[0]: x[4] for x in L}; step = {3: 8, 7: 16, 8: 16}[q['Format'][0]]
    size = [struct.unpack('<i', q[n])[0] for n in ('USize', 'VSize')]; full = size[0] * size[1] * step // 16; big = wci(full)
    m = p
    while 1:
        m = d.index(big, m, end); at = m + len(big)
        if d[at + full:at + full + 8] == struct.pack('<II', *size): break
        m += 1
    head = d[p:m - 4]; assert d.startswith(I(at + full), m - 4); q = m - 4; mips = []   # head ends with the number of mips
    for _ in range(head[-1]):
        stop, = struct.unpack_from('<i', d, q); n, a = rci(d, q + 4); assert stop == a + n; mips.append((dxt(d[a:a + n], f, step), d[stop:stop + 10])); q = stop + 10
    assert q == end, (src, end - q)
    L = [x for x in L if x[0] not in ('InternalTime', 'MipZero', 'MaxColor')]
    def build(pos):
        o = wprops(W, L) + head
        for data, tail in mips: h = wci(len(data)); o += I(pos + len(o) + 4 + len(h) + len(data)) + h + data + tail
        return o
    textures[key] = (add(key, CORE('Texture'), None, 0xE0004, build),); return textures[key]
def mesh(src, tag, f):
    key = src + '_' + tag
    if key in meshes: return meshes[key]
    i = SM.find(src, 'StaticMesh'); e = SM.exp[i]; d = SM.d; end = e[6] + e[5]; L, p = rprops(SM, e[6])
    for m in L[0][4]:
        for x in m:
            if x[0] == 'Material': x[4] = ('ref', texture(x[4][1][-1][2], tag, f))
    # the body holds three positions in the file, each after a list that can be skipped
    q = p + 41; n, q = rci(d, q); q += 14 * n + 25; n, q = rci(d, q); q += 24 * n + 4
    for _ in range(2): n, q = rci(d, q); q += 4 * n + 4
    s, q = rci(d, q)
    for _ in range(s): n, q = rci(d, q); q += 8 * n + 8
    for _ in range(2): n, q = rci(d, q); q += 2 * n + 4
    assert d[q] == 0; at = [q + 1]; at.append(struct.unpack_from('<i', d, at[0])[0]); at.append(struct.unpack_from('<i', d, at[1])[0] + 46)
    assert struct.unpack_from('<i', d, at[2])[0] == end - 26, src
    def build(pos):
        h = wprops(W, L); b = bytearray(d[p:end]); shift = pos + len(h) - p
        for a in at: struct.pack_into('<i', b, a - p, struct.unpack_from('<i', d, a)[0] + shift)
        return h + bytes(b)
    meshes[key] = (add(key, CORE('StaticMesh'), None, 0xE0004, build),); return meshes[key]

def get(L, n): return next((x for x in L if x[0] == n), None)
def put(L, n, t, v, st=None):
    x = get(L, n)
    if x: x[4] = v
    else: L.append([n, t, st, 0, v])
def rng(a, b): return [['Min', 4, None, 0, F(a)], ['Max', 4, None, 0, F(b)]]
def vec(x, y, z): return [['X', 10, 'Range', 0, rng(*x)], ['Y', 10, 'Range', 0, rng(*y)], ['Z', 10, 'Range', 0, rng(*z)]]
def tint(L, r, g, b): put(L, 'ColorMultiplierRange', 10, vec((r, r), (g, g), (b, b)), 'RangeVector')
def grey_scale(L):
    x = get(L, 'ColorScale')
    for s in x[4] if x else ():
        c = get(s, 'Color')
        if c: m = max(c[4][:3]); c[4] = bytes([m, m, m, c[4][3]])
def recolor(L, tag, f, mult=None, whole=False):
    """texture or mesh in other colors; the old color multiplier only keeps its brightness"""
    t = get(L, 'Texture'); m = get(L, 'StaticMesh'); grey_scale(L)
    if t and whole: t[4] = ('ref', texture(t[4][1][-1][2], tag, f))
    if m and whole: m[4] = ('ref', mesh(m[4][1][-1][2], tag, f))
    tint(L, *(mult or (1, 1, 1)))

def source(name):
    c = LE.find(name, 'Class'); e = LE.exp[c]; d = LE.d; end = e[6] + e[5]; hit = None
    for p in range(e[6] + 74, end):
        try: L, q = rprops(LE, p)
        except Exception: continue
        if q == end and get(L, 'Emitters') and get(L, 'Emitters') is L[0]: hit = L; break
    assert hit, name
    return hit, [[LE.cls(i - 1), LE.exp[i - 1][3], rprops(LE, LE.exp[i - 1][6])[0]] for i in hit[0][4]]
def effect(name, props, subs):
    for n in (name, name + '_simple'):   # the second one is for low detail settings
        me = ('local', (None, n)); at = len(W.exps); L = copy.deepcopy(props)
        def cls(pos, n=n, me=me, L=L):
            nm = lambda x: wci(W.name(x)); L[0][4] = [W.local[(n, f'{c}{j}')] for j, (c, _, _) in enumerate(subs)]; em = wci(W.obj(CORE('Emitter')))
            return (em + b'\0' + b'\0' + b'\0' + nm(n) + b'\0' + b'\xff' * 8 + bytes(4) + bytes.fromhex('40000000 00008000') + b'\xff' * 10 + bytes(4) + bytes.fromhex('12020000') + bytes(16)
                    + b'\2' + wci(W.obj((me,))) + I(1) + bytes(4) + em + I(1) + bytes.fromhex('39c0e292') + b'\3' + nm(IMPORTS[0]) + nm(IMPORTS[1]) + nm(IMPORTS[2]) + wci(W.obj(WITHIN)) + nm(CONFIG) + b'\0' + wprops(W, L))
        add(n, None, None, 0xE0004, cls)
        for j, (c, _, P) in enumerate(subs): add(f'{c}{j}', CORE(c), n, 0x60000, lambda pos, P=P: wprops(W, P))
# the fixed part of a class is taken from the original, so check that it looks as expected
c = LE.exp[LE.find('d_ave_mp_shield', 'Class')]; b = LE.d[c[6]:c[6] + c[5]]; p = 0
sup, p = rci(b, 0); assert LE.ref(sup) == CORE('Emitter') and b[p] == 0; t, p = rci(b, p + 1); assert b[p] == 0; fr, p = rci(b, p + 1); assert LE.names[fr] == 'd_ave_mp_shield' and b[p] == 0
assert b[p + 1:p + 13] == b'\xff' * 8 + bytes(4) and b[p + 13:p + 31] == bytes.fromhex('4000000000008000') + b'\xff' * 10 and b[p + 31:p + 55] == bytes(4) + bytes.fromhex('12020000') + bytes(16) and b[p + 55] == 2, b[p:p + 60].hex(' ')
_, p = rci(b, p + 56); p += 8; x, p = rci(b, p); assert x == sup and b[p:p + 8] == I(1) + bytes.fromhex('39c0e292') and b[p + 8] == 3; p += 9; IMPORTS = []
for _ in range(3): x, p = rci(b, p); IMPORTS.append(LE.names[x])
x, p = rci(b, p); WITHIN = LE.ref(x); x, p = rci(b, p); CONFIG = LE.names[x]; assert b[p] == 0; assert rprops(LE, p + 1, b)[1] == len(b)

KEEP = ['AutoDestroy', 3, None, 0, False]   # like the client's other one-time effects in this list: stays until the buff ends
# Cleric's Fate: Arcane Shield in purple, repeats for as long as the buff lasts
P, S = source('d_ave_mp_shield')
recolor(S[0][2], 'purple', PURPLE, (.62, .16, 1)); recolor(S[1][2], 'purple', PURPLE, whole=True); recolor(S[2][2], 'purple', PURPLE, (1, .9, 1), whole=True)
effect('clerics_fate', P, S)
# Arcanist's Fate: Empower in red-orange
P, S = source('su_empower_ta'); P.append(KEEP)
for c, n, L in S: recolor(L, 'ember', EMBER, whole=True)
effect('arcanists_fate', P, S)
# Blademaster's Fate: Might in dark grey. Light can't be dark, so a first layer darkens what is behind the ring and the grey ring is drawn on top; streaks and sparks are purple
P, S = source('su_might_ta'); P.append(KEEP)
ring, streak, spark, flash = S
for x in (ring, flash): recolor(x[2], 'grey', GREY, (.36, .35, .39), whole=True)
dark = []
for x in (ring, flash): y = copy.deepcopy(x); put(y[2], 'DrawStyle', 1, b'\5'); tint(y[2], .95, .95, .95); dark.append(y)
recolor(streak[2], 'purple', PURPLE, whole=True); recolor(spark[2], 'purple', PURPLE, whole=True)
effect('blademasters_fate', P, dark + [ring, streak, spark, flash])
# Warden's Fate: Magic Barrier as it is, with flames that rise around the body and flare up at the shield
P, S = source('wh_magic_barrier_ta'); P.append(KEEP)
FLAME = (('Core', 'Package', 'LineageEffectsTextures'), ('Core', 'Package', 'Particles2'), ('Engine', 'Texture', 'fx_m_t_3049'))
def points(n, *v): return [[['RelativeTime', 4, None, 0, F(t)], ['RelativeSize', 4, None, 0, F(x)]] for t, x in v]
def flames(name, count, rate, z, radius, size, life, delay, rise):
    same = lambda a: (a, a); L = []
    L += [['FadeOutStartTime', 4, None, 0, F(life[0] * .45)], ['FadeOut', 3, None, 0, True], ['FadeInEndTime', 4, None, 0, F(.12)], ['FadeIn', 3, None, 0, True]]
    L += [['MaxParticles', 2, None, 0, I(count)], ['RespawnDeadParticles', 3, None, 0, False], ['Name', 13, None, 0, bytes([len(name) + 1]) + name.encode() + b'\0']]
    L += [['StartLocationOffset', 10, 'Vector', 0, F(0, 0, z)], ['StartLocationShape', 1, None, 0, b'\2'], ['StartLocationPolarRange', 10, 'RangeVector', 0, vec((0, 360), same(90), radius)]]
    L += [['SpinParticles', 3, None, 0, True], ['StartSpinRange', 10, 'RangeVector', 0, vec((-.06, .06), same(0), same(0))], ['UseSizeScale', 3, None, 0, True], ['UseRegularSizeScale', 3, None, 0, False], ['UniformSize', 3, None, 0, True]]
    L += [['SizeScale', 9, None, 0, points(0, (0, .5), (.3, 1), (1, 1.5))], ['StartSizeRange', 10, 'RangeVector', 0, vec(size, size, size)]]
    L += [['InitialParticlesPerSecond', 4, None, 0, F(rate)], ['AutomaticInitialSpawning', 3, None, 0, False], ['Texture', 5, None, 0, ('ref', FLAME)], ['TextureUSubdivisions', 2, None, 0, I(4)], ['TextureVSubdivisions', 2, None, 0, I(4)]]
    L += [['BlendBetweenSubdivisions', 3, None, 0, True], ['SubdivisionEnd', 2, None, 0, I(15)], ['LifetimeRange', 10, 'Range', 0, rng(*life)], ['InitialDelayRange', 10, 'Range', 0, rng(delay, delay)]]
    L += [['StartVelocityRange', 10, 'RangeVector', 0, vec(same(0), same(0), rise)]]
    return ['SpriteEmitter', name, L]
S += [flames('BodyFlames', 44, 24, -40, (10, 15), (9, 14), (.7, 1.0), .1, (24, 46)), flames('ShieldFlames', 14, 60, 2, (4, 12), (8, 12), (.5, .8), 1.4, (12, 26))]
for n in ('RelativeTime', 'RelativeSize', 'FadeInEndTime', 'BlendBetweenSubdivisions'): assert n in LE.names, n
effect('wardens_fate', P, S)
# Champion's Blessing: Cleanse in gold and orange, with flames; its middle is at the feet
P, S = source('su_empower_third_ta'); P.append(KEEP)
for c, n, L in S: recolor(L, 'gold', GOLD, whole=True)
S += [flames('BodyFlames', 40, 26, 5, (10, 15), (9, 14), (.7, 1.0), .1, (24, 46))]
effect('champions_blessing', P, S)

def package():
    for _ in range(3):   # the tables fill up in the first pass
        pos = 64; body = b''; at = []
        for b in jobs: x = b(pos); at.append((len(x), pos)); body += x; pos += len(x)
        if _ == 0:
            for n, c, g, f in W.exps: W.name(n); W.obj(c)
            for k in list(W.imps): W.name(k[-1][0]); W.name(k[-1][1]); W.name(k[-1][2])
            for x in ('Core', 'Package', 'Class'): W.name(x)
    flag = lambda n: LE.nflag.get(n) or TXS[0].nflag.get(n) or 0x70010
    nt = b''.join(wci(len(n) + 1) + n.encode('latin1') + b'\0' + struct.pack('<I', flag(n)) for n in W.names)
    it = b''.join(wci(W.name(k[-1][0])) + wci(W.name(k[-1][1])) + I(W.imps[k[:-1]] if len(k) > 1 else 0) + wci(W.name(k[-1][2])) for k in W.imps)
    et = b''.join(wci(W.obj(c) if c else 0) + wci(W.obj(CORE('Emitter')) if not c else 0) + I(W.local[(None, g)] if g else 0) + wci(W.name(n)) + struct.pack('<I', f) + wci(z) + wci(o) for (n, c, g, f), (z, o) in zip(W.exps, at))
    no = 64 + len(body); io = no + len(nt); eo = io + len(it)
    import uuid
    h = struct.pack('<IHHIIIIIII', 0x9E2A83C1, LE.ver, LE.lic, 1, len(W.names), no, len(W.exps), eo, len(W.imps), io) + uuid.uuid5(uuid.NAMESPACE_DNS, PKG.lower() + '.u').bytes + struct.pack('<III', 1, len(W.exps), len(W.names))
    assert len(h) == 64; return 'Lineage2Ver111'.encode('utf-16le') + (h + body + nt + it + et).translate(bytes(i ^ 0xAC for i in range(256)))

def table():
    n = 'AbnormalDefaultEffect.dat'; raw = open(f'{CL}/system/{n}', 'rb').read(); d = l2ini.dec(raw, 'l2encdec'); p = 4; o = b''; seen = set()
    new = {183: ('clerics_fate', 0), 184: ('arcanists_fate', 0), 185: ('blademasters_fate', 0), 186: ('wardens_fate', 23), 206: ('champions_blessing', -23)}   # Magic Barrier hangs at the top of the character and Cleanse at its feet, half its height from the middle
    for _ in range(struct.unpack_from('<I', d)[0]):
        i, = struct.unpack_from('<I', d, p); l = d[p + 4]; name = d[p + 5:p + 4 + l]; body = d[p + 5 + l:p + 5 + l + 44]; assert d[p + 4 + l] == 0; p += 5 + l + 44
        if i in new:
            cn, z = new[i]; seen.add(i); assert name.startswith(b'LineageEffect.y_infinite_shield') or name == f'{PKG}.{cn}'.encode()
            name = f'{PKG}.{cn}'.encode(); body = bytes(8) + I(1) + I(1) + F(0, 0, z) + I(0) + I(0) + F(1) + I(0)   # no bone, follows the character
        o += struct.pack('<IB', i, len(name) + 1) + name + b'\0' + body
    assert seen == set(new) and d[p:] == b'\x0cSafePackage\0'
    tail = raw[len(raw) - (len(raw) - 28) % 128:]; e = l2ini.enc(d[:4] + o + d[p:], tail); assert l2ini.dec(e, 'l2encdec') == d[:4] + o + d[p:]
    open(f'{OUT}/system/{n}', 'wb').write(e)

if __name__ == '__main__':
    os.makedirs(OUT + '/system', exist_ok=True); b = package(); assert b == package(); open(f'{OUT}/system/{PKG}.u', 'wb').write(b); table()
    print(PKG + '.u', len(b), 'bytes;', len(W.exps), 'objects;', len(textures), 'textures;', len(meshes), 'meshes')
