"""Keeps auto enchant attempts 2.2 s apart from the last item/stone packet. Run on a build_speed.py result. Was: faster (run on a client that has auto enchant). Was: item count on the icons of stackable items (1 to 99, then 99+).
Usage: python3 build_item_counts.py <output folder>
Input is the player's current Interface.u (folder D of upk.py, script sources extracted to /tmp/src/Interface, see README.md).
Only sets ItemInfo.bShowCount in UICommonAPI.ParamToItemInfo; the client draws the number."""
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
    def timer(b):
        x = b.index("\tif ( TimerID != 7701 )")
        return b[:x] + """\t// 7702: send the attempt. The server jails an attempt under 2 s after the item or a stone was placed or removed
\tif ( TimerID == 7702 )
\t{
\t\tMe.KillTimer( 7702 );
\t\tif ( !bAutoRun || !bEnchantbool ) return;
\t\tbEnchantbool = false;
\t\tclass'EnchantAPI'.static.RequestEnchantItem(SelectItemInfo.ID, SelectHelperItemInfo.ID);
\t\treturn;
\t}
\tif ( TimerID != 7701 ) return;
\tMe.KillTimer( 7701 );
\tif ( !bAutoNext ) return;
\tbAutoNext = false;
\tHandleGoToFirstStep();
\tif ( scrolltemInfo.itemNum > 0 )
\t{
\t\tbEnchantbool = true;
\t\tEnchantBtn.DisableWindow();
\t\tExitBtn.SetNameText( GetSystemString(141) );
\t\tm_hItemEnchantWndEnchantProgress.SetProgressTime(2200);
\t\tm_hItemEnchantWndEnchantProgress.Start();
\t\tMe.SetTimer( 7702, 2200 );
\t\treturn;
\t}
\tStopAuto();
}"""
    def anim(b):
        return once(b, "if (bEnchantbool)\n", """if (bEnchantbool && bAutoRun)
\t\t\t{
\t\t\t\tMe.SetTimer( 7702, 700 );
\t\t\t}
\t\t\telse if (bEnchantbool)\n""")
    def stop(b):
        return once(b, "\tbAutoRun = false;\n", "\tMe.KillTimer( 7701 );\n\tMe.KillTimer( 7702 );\n\tbAutoRun = false;\n")
    def result(b):
        return once(b, "Me.SetTimer( 7701, 1300 );", "Me.SetTimer( 7701, 100 );")
    dd = bytearray(q.d); moved = {}
    def put(i, data): moved[i] = (len(data), len(dd)); dd.extend(data)
    texts = {}
    for cn, fn, change in (('ItemEnchantWnd', 'OnTimer', timer), ('ItemEnchantWnd', 'OnTextureAnimEnd', anim), ('ItemEnchantWnd', 'StopAuto', stop), ('ItemEnchantWnd', 'HandleAutoResult', result)):
        cls = CL[cn.lower()]; ti = next(i for i, e in enumerate(q.exp) if e[3] == 'ScriptText' and e[2] == cls[1])
        src = texts.get(ti) or q.text(ti).replace('\r\n', '\n')
        k = src.index('function ' + fn + '('); nxt = re.compile(r'\n}').search(src, k).end()
        new = src[:k] + change(src[k:nxt]) + src[nxt:]
        f = next(x for x in (info(('Interface', k)) for k in q.kids[cls[1]][fn.lower()]) if x.cls == 'Function')
        comp = lambda s: final(body(cls, next(b for n, b in bodies(s) if n == fn), f.locals, f.ret), oi, ni)
        assert comp(src) == (f.code, f.size), 'compiler does not reproduce ' + fn
        c, size = comp(new); i = f.o[1] - 1; e = q.exp[i]; old = q.d[e[6]:e[6] + e[5]]; n = f.spos - e[6]
        assert old[n:n + len(f.code)] == f.code
        put(i, old[:n - 4] + struct.pack('<I', size) + c + old[n + len(f.code):]); print('patched', cn, fn, f.size, '->', size)
        e = q.exp[ti]; _, p = q.ci(e[6]); head = q.d[e[6]:p + 8]; l, p2 = q.ci(p + 8); assert l > 0 and p2 - e[6] + l == e[5]
        t = q.d[p2:p2 + l - 1].decode('cp949'); texts[ti] = new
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
