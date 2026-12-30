"""Reads the client files built by build_cloaks_client.py back and prints the cloak records.
Usage: python3 -I check_cloaks.py <client folder with the files before> <built folder>"""
import sys, os, struct
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
OLD, NEW = sys.argv[1:3]
sys.argv = ['', '', NEW, OLD]
import l2ini, check_shop as K
from cloaks_data import *
from check_shop import u, ci, st
import build_item_icons as B
load = lambda r, n: l2ini.dec(open(f'{r}/system/{n}', 'rb').read(), 'l2encdec')
N0, N = K.pool(OLD), K.pool(NEW); assert N[:len(N0)] == N0
ours = {FRAGMENT} | {c[k] for c in CLOAKS for k in ('item', 'rare', 'found', 'recipe')}
a, b = K.names(OLD, N0), K.names(NEW, N); assert all(a[i] == b[i] for i in a if i not in ours); assert set(b) - set(a) <= ours <= set(b)
for i in sorted(ours): print(i, b[i][0], '|', b[i][2].replace('\\n', ' / '), '|', b[i][3], b[i][4].hex())
a, b = K.etc(OLD, N0), K.etc(NEW, N); assert all(a[i] == b[i] for i in a); print('etc new', sorted(set(b) - set(a)))
at = B.records(load(NEW, 'EtcItemgrp_Classic.dat')); g = load(NEW, 'EtcItemgrp_Classic.dat')
print({i: N[u(g, at[i])] for i in sorted(ours) if i in at})
for n, size in (('ItemStatData_Classic.dat', 44), ('item_baseinfo.dat', 12)):
    r = [{u(d, p): d[p:p + size] for p in range(4, len(d) - 13, size)} for d in (load(OLD, n), load(NEW, n))]
    assert all(r[0][i] == r[1][i] for i in r[0] if i not in ours) and ours <= set(r[1]); print(n, 'ok', len(r[1]) - len(r[0]), 'new')
d = load(NEW, 'Recipe_Classic.dat'); p = 4
for _ in range(u(d, 0)):
    n, p = st(d, p); f = struct.unpack_from('<10I', d, p); p += 40; m = [struct.unpack_from('<3I', d, p + 12 * k) for k in range(f[9])]; p += 12 * f[9]
    if f[0] in [c['rid'] for c in CLOAKS]: print(n, f, m)
assert d[p:] == K.END
s = load(NEW, 'SkillName_Classic-eu.dat'); n, p = ci(s, 0); S = []
for k in range(n): x, p = st(s, p); assert u(s, p) == k; p += 4; S.append(x)
g = load(NEW, 'Skillgrp_Classic.dat'); assert u(s, p) == u(g, 0) and len(s) == p + 4 + 44 * u(s, p) + 13
want = {*ACTIVES, *(c[k] for c in CLOAKS for k in ('p1', 'p2'))}
for q in range(p + 4, len(s) - 13, 44):
    i, l, _, _, a, b_ = struct.unpack_from('<6I', s, q)
    if i in want: k = g.rindex(struct.pack('<HBH', i, l, 0)); print(i, S[a], '|', S[b_], '|', N[u(g, k + 47)], N[u(g, k + 43)], 'reuse', struct.unpack_from('<f', g, k + 23)[0])
def armor(t):
    o = {}; p = 4
    for _ in range(u(t, 0)):
        q = p; i = u(t, p + 1); p += 9; n = t[p]; p += 1
        for _ in range(n): p += 4; p += 1 + 4 * t[p]
        p += 26; p += 1 + 2 * t[p]; p += 14
        for _ in range(19): p += 1 + 4 * t[p]; p += 1 + 4 * t[p]; p += 1 + 6 * t[p]; p += 5 + 4 * t[p]
        p += 4; p += 1 + 4 * t[p]; p += 22; o[i] = t[q:p]
    assert t[p:] == K.END; return o
a, b = armor(load(OLD, 'Armorgrp_Classic.dat')), armor(load(NEW, 'Armorgrp_Classic.dat')); assert all(a[i] == b[i] for i in a if i not in ours)
for c in CLOAKS:
    for new, old in ((c['rare'], c['look'] or c['rare']), (c['item'], c['item'])):
        x, y = b[new], a[old]; assert len(x) == len(y); d = [k if k < 60 else k - len(x) for k in range(5, len(x)) if x[k] != y[k]]   # only weight and grade may differ
        assert all(k == -8 or k in range(20, 60) for k in d) and len(d) <= 3, (new, d); print(new, 'differs from', old, 'at', d)
print('armor ok', sorted(set(b) - set(a)))
t = open(NEW + '/SysTextures/SypherCloaks.utx', 'rb').read(); print('SypherCloaks.utx', len(t)); print('all fine')
