"""Buff lock, part 2: the lock button on the strip of the buff bar (Interface.xdat). Usage: build_x.py <Interface.xdat> <out>"""
import sys,struct
d=open(sys.argv[1],'rb').read()
S=lambda s:bytes([len(s)+1])+s.encode()+b'\0'
I=lambda *v:struct.pack('<%di'%len(v),*v);FL=lambda *v:struct.pack('<%df'%len(v),*v)
assert S('BuffLockBtn') not in d
# the shortcut bar's own lock button, copied
h=d.index(S('ShortcutWndHorizontal'));a=d.index(S('Button')+S('LockBtn'),h)
import re
b=re.compile(rb'\x08Texture\0|\x07Window\0|\x0bItemWindow\0|\x07Button\0|\x08TextBox\0|\x13ShortcutItemWindow\0').search(d,a+12).start()
r=d[a:b]
def rs(p):
    n=r[p];return('',p+1) if n==0 else(r[p+1:p+n].decode(),p+n+1)
p=len(S('Button'))+len(S('LockBtn'));p=rs(p)[1];al=r[p:p+12];p+=12;_,p=rs(p);u1,p=rs(p);u2,p=rs(p);flags=r[p:p+20];p+=28
assert struct.unpack_from('<i',r,p)[0]==1;p+=12;_,p=rs(p);p+=8
q=lambda s:S(s) if s else b'\0'
btn=S('Button')+S('BuffLockBtn')+S('undefined')+I(1)+al[4:]+S('AbnormalStatusWnd')+q(u1)+q(u2)+flags+I(15,15)+I(1,1,1)+b'\0'+FL(-1,1)+r[p:]
w=d.index(S('AbnormalStatusWnd')+S('undefined'));k=d.index(S('StatusIconCtrl')+S('StatusIcon'),w);assert k-w<700,(w,k)
assert d[k-4:k]==I(1),d[k-4:k]
open(sys.argv[2],'wb').write(d[:k-4]+I(2)+btn+d[k:]);print('button',len(btn),btn)
