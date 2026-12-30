"""Community Board tabs: Home, Drop Search, Raidboss Status, Rankings, the L2Sypher button (opens the website) and the window title.

Patches the class BoardWnd in Interface.u and the window BoardWnd in Interface.xdat. Input is the player's current
files (folder D of upk.py), so the auto potions window stays. Output goes to /tmp/client/out. See README.md for the paths.
"""
import sys;sys.path.insert(0,'/tmp')
import os,struct
import upk
from val import *
from upk_w import wci
from xd import d as X
OUT='/tmp/client/out';os.makedirs(OUT,exist_ok=True)
URL='https://l2sypher.com'
TABS=['Home','Drop Search','Raidboss Status','Rankings']  # the first keeps the client's own text
TITLE='L2Sypher Menu'
W=114  # 4 * 114 = 6 * 76, so the line behind the tabs still fits
# --- Interface.u
cls=CL['boardwnd'];ti=next(i for i,e in enumerate(q.exp) if e[3]=='ScriptText' and e[2]==cls[1])
src=q.text(ti).replace('\r\n','\n')
def sub(t,o,n):
    assert t.count(o)==1,(o,t.count(o));return t.replace(o,n)
new=src
a=new.index('\tcase 1:\n');b=new.index('\t\tstrBypass = "bypass _friendlist_0_"');b=new.index('break;\n',b)+7
new=new[:a]+'''\tcase 1:
\t\tstrBypass = "bypass _bbssearchtool";
\t\tbreak;
\tcase 2:
\t\tstrBypass = "bypass _bbsboss";
\t\tbreak;
\tcase 3:
\t\tstrBypass = "bypass _bbsrank";
\t\tbreak;
\t// Clan pages, opened from the clan window only
\tcase 4:
\t\tstrBypass = "bypass _bbsclan";
\t\tbreak;
'''+new[b:]
new=re.sub(r'\n[^\n]*\n\tcase 1:\n','\n\tcase 1:\n',new,count=1)
new=sub(new,'''\t\tif ( Index == 8 )
\t\t{''','''\t\t// The clan window asks for tab 3, which shows the rankings now
\t\tif ( Index == 3 )
\t\t{
\t\t\tIndex = 4;
\t\t}
\t\tif ( Index > 3 )
\t\t{''')
a=new.index('function OnClickBookmark()');b=new.index('/**',a)
new=new[:a]+'function OnClickBookmark()\n{\n\tOpenGivenURL("%s");\n}\n\n'%URL+new[b:]
new=sub(new,'\tm_bShow = true;\n','\tm_bShow = true;\n\tGetWindowHandle("BoardWnd").SetWindowTitle("%s");\n'%TITLE)
dd=bytearray(q.d);moved={}
def put(i,data):
    moved[i]=(len(data),len(dd));dd.extend(data)
for fn,b in bodies(new):
    f=next(k for k in(info(('Interface',k)) for k in q.kids[cls[1]].get(fn.lower(),[])) if k.cls=='Function')
    c,sz=final(body(cls,b,f.locals,f.ret),oi,ni)
    if c==f.code:continue
    i=f.o[1]-1;e=q.exp[i];old=q.d[e[6]:e[6]+e[5]]
    n=f.spos-e[6];assert old[n:n+len(f.code)]==f.code
    put(i,old[:n-4]+struct.pack('<I',sz)+c+old[n+len(f.code):]);print('patched',fn,len(f.code),'->',len(c))
assert len(moved)==4
e=q.exp[ti];old=q.d[e[6]:e[6]+e[5]];_,p=q.ci(e[6]);head=q.d[e[6]:p+8]
l,p2=q.ci(p+8);assert l>0 and p2-e[6]+l==e[5]
t=new.replace('\n','\r\n').encode('cp949')+b'\0'
put(ti,head+wci(len(t))+t)
eo=q.hdr[7];neo=len(dd)
for i,(c,s,o,_,f,z,of) in enumerate(q.exp):
    p=eo if i==0 else p
    _,p=q.ci(p);_,p=q.ci(p);p+=4;n,p=q.ci(p);p+=4;zz,p=q.ci(p);assert zz==z
    if z:_,p=q.ci(p)
    z,of=moved.get(i,(z,of))
    dd+=wci(c)+wci(s)+struct.pack('<i',o)+wci(n)+struct.pack('<I',f)+wci(z)+(wci(of) if z else b'')
struct.pack_into('<I',dd,24,neo)
open(OUT+'/Interface.u','wb').write(open(upk.D+'Interface.u','rb').read()[:28]+bytes(x^0xAC for x in dd))
# --- Interface.xdat
S=lambda s:bytes([len(s)+1])+s.encode()+b'\0'
I=lambda *v:struct.pack('<%di'%len(v),*v)
U=S('undefined')
w=X.index(S('btnBookmark')+U+b'\xff'*12+S('BoardWnd'));t0=X.index(S('Tab')+S('TabCtrl')+U+b'\xff'*12+S('BoardWnd'),w)
end=X.index(S('Texture')+S('TabTex4'),t0);o=X[w:end]
k=S('L2UI_CT1.Button.Button_DF_Small_Down')+U+U+I(380)+U
assert o.count(k)==1;o=o.replace(k,k[:-len(I(380)+U)]+I(-9999)+S('L2Sypher'))
def tab(i,text,w):
    return I(i)+text+I(0,0)+S('HtmlViewer')+I(w,23)+S('l2ui_ct1.Tab_DF_Tab_Unselected')+S('l2ui_ct1.Tab_DF_Tab_Selected')+I(0,0,-1,-1)+b'\0'
olds=I(6)+b''.join(tab(i,U,76) for i in(377,379,2257,382,403,905));assert o.count(olds)==1 and o.endswith(olds)
o=o.replace(olds,I(len(TABS))+tab(377,U,W)+b''.join(tab(-9999,S(x),W) for x in TABS[1:]))
open(OUT+'/Interface.xdat','wb').write(X[:w]+o+X[end:])
print('xdat',len(X),'->',len(X)-(end-w)+len(o))
