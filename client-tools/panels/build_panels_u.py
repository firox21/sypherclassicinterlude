"""Item panels (Set Library, Item Skill, Additional and their menu), part 1: Interface.u.

Adds the four classes PanelMenuWnd, SetLibraryWnd, ItemSkillWnd and ExtraPanelWnd and patches ShortcutWnd: the menu
button, and MAX_Page 17 instead of 20 because the Additional panel uses pages 18 to 20. Input is the player's current
Interface.u (folder D of upk.py), so everything built before stays. Output goes to /tmp/client/out.
"""
import sys;sys.path.insert(0,'/tmp')
import os,struct
import upk
from val import *
from upk_w import wci
HERE=os.path.dirname(os.path.abspath(__file__));OUT='/tmp/client/out';os.makedirs(OUT,exist_ok=True)
NAMES=['SetLibraryWnd','ItemSkillWnd','ExtraPanelWnd','PanelMenuWnd']
MASK=lambda s:re.sub(r'"(?:\\.|[^"\\\n])*"|//[^\n]*',lambda m:m[0] if m[0][0]=='"' else ' '*len(m[0]),s)
CONST=re.compile(r'^const\s+(\w+)\s*=\s*([^;]+);',re.M)
EC0=len(q.exp);names=list(q.names);nmap=dict(low);newnames=[]
def N(s):
    k=s.lower()
    if k not in nmap:nmap[k]=len(names);names.append(s);newnames.append(s)
    return nmap[k]
exps=[];base=CL['uicommonapi']
def add(c,sup,outer,name,flags=0x60004):
    exps.append(dict(c=c,s=sup,o=outer,n=N(name),f=flags,d=None));return('Interface',EC0+len(exps))
def impcls(n):return next(-i-1 for i,x in enumerate(q.imp) if x[0]=='Class' and x[1]==n and q.nm(x[2])=='Core')
# TextureHandle.SetColorModify is not used in the client's scripts, so it needs an import of its own
TH=next(-i-1 for i,x in enumerate(q.imp) if x[0]=='Class' and x[1]=='TextureHandle')
NEWIMP=wci(N('Core'))+wci(N('Function'))+struct.pack('<i',TH)+wci(N('SetColorModify'))
assert not any(x[1]=='SetColorModify' for x in q.imp)
REV[uc.find(CL['texturehandle'],'SetColorModify',lambda c:c=='Function').o]=-len(q.imp)-1
consts={}
of=uc.find
def find2(c,n,k):
    if k('Const') and n.lower() in consts.get(c,{}):
        r=F();r.val=consts[c][n.lower()];return r
    return of(c,n,k)
uc.find=find2
# --- declarations first, because the classes use each other
srcs={}
for name in NAMES:
    o=add(0,REV[base],0,name,0xe0004)
    k=F();k.sup=base;k.name=name;k.cls='Class';k.o=o;uc._info[o]=k;CL[name.lower()]=o
    q.exp.append((0,REV[base],0,name,0,0,0));REV[o]=o[1]
    srcs[o]=open(f'{HERE}/{name}.uc').read()
    consts[o]={m[1].lower():m[2].strip() for m in CONST.finditer(MASK(srcs[o]))}
def typ(s):
    s=s.strip();l=s.lower()
    if l in('int','string','bool'):return(l,)
    m=re.match(r'(?i)array\s*<\s*(\w+)\s*>',s)
    if m:return('array',typ(m[1]))
    if l in CL:return('object',CL[l])
    x=of(base,s,lambda c:c=='Struct')
    if x:return('struct',x.o)
    raise Exception('type '+s)
PC={'int':'IntProperty','string':'StrProperty','bool':'BoolProperty','struct':'StructProperty','object':'ObjectProperty','array':'ArrayProperty'}
props=[]
def prop(t,name,outer,fl,dim=1):
    o=add(impcls(PC[t[0]]),0,outer[1],name)
    x=F();x.o=o;x.name=name;x.cls=PC[t[0]];x.type=t;x.dim=dim;x.flags=fl|(0x400000 if t[0] in('string','array') or t[0]=='struct' and info(t[1]).name!='Rect' else 0);x.nx=0;x.extra=b''
    if t[0]=='array':y=prop(t[1],name,o,0);x.extra=wci(y.o[1])
    elif t[0] in('struct','object'):x.extra=wci(REV[t[1]])
    uc._info[o]=x;REV[o]=o[1];props.append(x)
    q.kids.setdefault(outer[1],{}).setdefault(name.lower(),[]).append(o[1])
    return x
def link(xs,last=0):
    for a,b in zip(xs,xs[1:]+[None]):a.nx=b.o[1] if b else last
HD=re.compile(r'^function\s+(?:(\w+)\s+)?(\w+)\(([^)]*)\)\s*(?=\{)',re.M)
decl={}
for cls,src in srcs.items():
    code=MASK(src);assert len(code)==len(src)
    chain=[prop(typ(m[1]),m[2],cls,0,int(m[3] or 1)) for m in re.finditer(r'^var\s+([\w<> ]+?)\s+(\w+)(?:\[(\d+)\])?;',code,re.M)]
    funcs=[];bod=dict(bodies(src))
    for m in HD.finditer(code):
        ret,name,ps=m[1],m[2],m[3]
        sup=of(base,name,lambda c:c=='Function')
        if sup and sup.o not in REV:print('no import for super',name);sup=None
        o=add(impcls('Function'),REV[sup.o] if sup else 0,cls[1],name)
        f=F();f.o=o;f.name=f.fname=name;f.cls='Function';f.nat=0;f.flags=0x20002;f.params=[];f.sup=sup.o if sup else None;f.kids=[];f.src=bod[name];f.pos=m.start();f.ret=None
        for p in filter(None,(x.strip() for x in ps.split(','))):
            t,n=p.rsplit(None,1);x=prop(typ(t),n,o,0x80);f.params.append(x);f.kids.append(x)
        if ret:x=prop(typ(ret),'ReturnValue',o,0x580);f.ret=x.type;f.kids.append(x)
        for l in re.finditer(r'\blocal\s+([\w<>]+)\s+(\w+)\s*;',f.src):f.kids.append(prop(typ(l[1]),l[2],o,0))
        f.locals={x.name.lower():x for x in f.kids if x.name!='ReturnValue'}
        if sup:assert [tn(p.type) for p in sup.params]==[tn(p.type) for p in f.params],name
        uc._info[o]=f;REV[o]=o[1];q.kids.setdefault(cls[1],{}).setdefault(name.lower(),[]).append(o[1]);funcs.append(f)
    assert len(funcs)==len(bod),name
    txt=add(impcls('TextBuffer'),0,cls[1],'ScriptText',0x240000)
    link(chain);link(funcs[::-1],chain[0].o[1]);decl[cls]=(funcs,txt)
# --- bodies and data
def data(o,d):exps[o[1]-EC0-1]['d']=d
bad=0
for cls,(funcs,txt) in decl.items():
    src=srcs[cls]
    for f in funcs:
        link(f.kids)
        try:c,sz=final(uc.body(cls,f.src,f.locals,f.ret),lambda r:REV[r],N)
        except Exception as e:print('ERROR',info(cls).name,f.name,type(e).__name__,e);bad=1;continue
        f.code=c
        data(f.o,b'\0'+wci(REV[f.sup] if f.sup else 0)+wci(f.nx)+b'\0'+wci(f.kids[0].o[1] if f.kids else 0)+wci(N(f.name))+b'\0'+struct.pack('<III',src.count('\n',0,f.pos)+1,f.pos+src.count('\n',0,f.pos),sz)+c+struct.pack('<HBI',0,0,0x20002))
    sb=src.replace('\n','\r\n').encode('ascii')+b'\0'
    data(txt,b'\0'+struct.pack('<II',0,0)+wci(len(sb))+sb)
if bad:sys.exit(1)
for x in props:data(x.o,b'\0\0'+wci(x.nx)+struct.pack('<II',x.dim,x.flags)+b'\0'+x.extra)
ref=q.exp[CL['autoshotitemwnd'][1]-1];rd=q.d[ref[6]:ref[6]+ref[5]]
def rci(b,p):
    s=P.__new__(P);s.d=b;return s.ci(p)
sup_,p=rci(rd,0)
for _ in range(5):_z,p=rci(rd,p)
mid=rd[p:p+12];st=rd[p+12:p+12+8+8+2+4+4+16]
tail=rd[-9:];assert tail.hex(' ')=='04 0a 07 0b 09 8f 08 00 00',tail.hex(' ')
for cls,(funcs,txt) in decl.items():
    deps=wci(2)+wci(cls[1])+struct.pack('<II',1,0)+wci(sup_)+struct.pack('<II',1,0)
    data(cls,wci(sup_)+b'\0'+wci(txt[1])+wci(funcs[-1].o[1])+wci(N(info(cls).name))+b'\0'+mid+st+deps+tail)
# --- ShortcutWnd
d=bytearray(q.d);moved={}
def put(i,b):moved[i]=(len(b),len(d));d.extend(b)
def sub(t,o,n):
    assert t.count(o)==1,(o,t.count(o));return t.replace(o,n)
sw=CL['shortcutwnd'];ti=next(i for i,e in enumerate(q.exp) if e[3]=='ScriptText' and e[2]==sw[1])
old_src=q.text(ti).replace('\r\n','\n')
m=re.search(r'const MAX_Page = 20;[^\n]*',old_src)
new=old_src[:m.start()]+'const MAX_Page = 17; // 20 before. The Additional panel (ExtraPanelWnd) uses the last three pages'+old_src[m.end():]
new=sub(new,'\tcase "PrevBtn":\n','\tcase "PanelMenuBtn":\n\t\tPanelMenuWnd(GetScript("PanelMenuWnd")).ToggleMenu();\n\t\tbreak;\n\tcase "PrevBtn":\n')
new=sub(new,'\tnShortcutNum = ( nShortcutID % MAX_ShortcutPerPage ) + 1;\n','''\tnShortcutNum = ( nShortcutID % MAX_ShortcutPerPage ) + 1;

\t// The last three pages are in the Additional panel
\tif( nShortcutID >= 204 && nShortcutID < 240 && GetGameStateName() == "GAMINGSTATE" )
\t{
\t\tExtraPanelWnd(GetScript("ExtraPanelWnd")).RefreshSlot( nShortcutID - 204 );
\t}
''')
m=re.search(r'function HandleShortcutClear\(\)\n\{\n\tlocal int i;\n',new)
new=new[:m.end()]+'''
\tif( GetGameStateName() == "GAMINGSTATE" )
\t{
\t\tPanelMenuWnd(GetScript("PanelMenuWnd")).RefreshShortcuts();
\t}
'''+new[m.end():]
def patch(consts_,text,only=None):
    consts[sw]=consts_;r={}
    for fn,b in bodies(text):
        f=next((k for k in(info(('Interface',k)) for k in q.kids[sw[1]].get(fn.lower(),[])) if k.cls=='Function'),None)
        if not f or only and fn not in only:continue
        try:r[fn]=(f,*final(uc.body(sw,b,f.locals,f.ret),oi if only is None else lambda r:REV[r],N if only else ni))
        except Exception as e:r[fn]=(f,None,str(e))
    return r
before=patch({},old_src)
need=[fn for fn,b in bodies(old_src) if re.search(r'\bMAX_Page\b',b)]+['OnClickButton','HandleShortcutUpdate','HandleShortcutClear']
exact=[fn for fn in need if before[fn][1]==before[fn][0].code]
# HandleShortcutUpdate differs in one constant only: 12 is stored as 12.0, the same value for the float operator %
print('functions to patch',need);assert set(need)-set(exact)<={'HandleShortcutUpdate'},set(need)-set(exact)
for fn,(f,c,sz) in patch({'max_page':'17'},new,need).items():
    assert c and c!=f.code,(fn,sz)
    i=f.o[1]-1;e=q.exp[i];old=q.d[e[6]:e[6]+e[5]];n=f.spos-e[6];assert old[n:n+len(f.code)]==f.code
    put(i,old[:n-4]+struct.pack('<I',sz)+c+old[n+len(f.code):])
k=next(info(('Interface',k)) for k in q.kids[sw[1]]['max_page']);e=q.exp[k.o[1]-1];old=q.d[e[6]:e[6]+e[5]]
assert old.count(b' 20\0')==1;put(k.o[1]-1,old.replace(b' 20\0',b' 17\0'))
e=q.exp[ti];_,p=q.ci(e[6]);head=q.d[e[6]:p+8];l,p2=q.ci(p+8);assert p2-e[6]+(l if l>0 else -2*l)==e[5]
t=new.replace('\n','\r\n');put(ti,head+(wci(len(t.encode('cp949'))+1)+t.encode('cp949')+b'\0' if l>0 else wci(-len(t)-1)+t.encode('utf-16le')+b'\0\0'))
# --- write
nc,no,ec,eo,ic,io=q.hdr[4:10] if len(q.hdr)>=10 else struct.unpack_from('<IIIIII',q.d,12)
assert ec==EC0
for e in exps:e['p']=len(d);d+=e['d']
no2=len(d);p=no;fl={}
for i in range(nc):
    l,p=q.ci(p);p+=(l if l>0 else -2*l);fl[i],=struct.unpack_from('<I',q.d,p);p+=4
d+=q.d[no:p]
for n in newnames:b=n.encode('ascii')+b'\0';d+=wci(len(b))+b+struct.pack('<I',fl[low['autoshotitemwnd']])
# the import table may be followed by other data, so find its end
p=io
for _ in range(ic):
    _z,p=q.ci(p);_z,p=q.ci(p);p+=4;_z,p=q.ci(p)
io2=len(d);d+=q.d[io:p]+NEWIMP
eo2=len(d);p=eo
for i in range(ec):
    c,p=q.ci(p);s,p=q.ci(p);o,=struct.unpack_from('<i',q.d,p);p+=4;n,p=q.ci(p);f,=struct.unpack_from('<I',q.d,p);p+=4;z,p=q.ci(p);of_=0
    if z:of_,p=q.ci(p)
    z,of_=moved.get(i,(z,of_))
    d+=wci(c)+wci(s)+struct.pack('<i',o)+wci(n)+struct.pack('<I',f)+wci(z)+(wci(of_) if z else b'')
for e in exps:d+=wci(e['c'])+wci(e['s'])+struct.pack('<i',e['o'])+wci(e['n'])+struct.pack('<I',e['f'])+wci(len(e['d']))+wci(e['p'])
struct.pack_into('<IIIIII',d,12,len(names),no2,ec+len(exps),eo2,ic+1,io2)
gc,=struct.unpack_from('<I',d,52);struct.pack_into('<II',d,56+8*(gc-1),ec+len(exps),len(names))
open(OUT+'/Interface.u','wb').write(open(upk.D+'Interface.u','rb').read()[:28]+bytes(b^0xAC for b in d))
print('new exports',len(exps),'new names',len(newnames),'patched',len(moved),'size',len(d)+28)
