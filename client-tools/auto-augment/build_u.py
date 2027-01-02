"""Auto augmentation in the Augment window (RefineryWnd): Interface.u part.
Input: the player's current Interface.u (folder D of upk.py). Output: /tmp/client/out/Interface.u.
Adds functions to RefineryWnd and patches six of its functions."""
import sys;sys.path.insert(0,'/tmp/w/tools')
import os,struct,re
import upk,uc
from uc import B
from val import *
from upk_w import wci
def string(s,w):
    t=re.sub(r'\\(.)',r'\1',w[1:-1])
    try:return B([0x1f,*t.encode('cp949'),0])
    except UnicodeError:return B([0x34,*t.encode('utf-16le'),0,0])
uc.C.string=string
os.makedirs('/tmp/client/out',exist_ok=True)
EC0=len(q.exp);names=list(q.names);nmap=dict(low);newnames=[]
def N(s):
    k=s.lower()
    if k not in nmap:nmap[k]=len(names);names.append(s);newnames.append(s)
    return nmap[k]
exps=[]
def add(c,sup,outer,name,flags=0x60004):
    exps.append(dict(c=c,s=sup,o=outer,n=N(name),f=flags,d=None));return('Interface',EC0+len(exps))
def impcls(n):return next(-i-1 for i,x in enumerate(q.imp) if x[0]=='Class' and x[1]==n and q.nm(x[2])=='Core')
cls=CL['refinerywnd'];base=CL['uicommonapi'];ci=cls[1]-1
ti=next(i for i,e in enumerate(q.exp) if e[3]=='ScriptText' and e[2]==cls[1])
src=q.text(ti).replace('\r\n','\n');assert 'SendAugment' not in src
def func(s,name):
    k=s.index('function '+name+'(');return k,re.compile(r'\n}').search(s,k).end()
def edit(s,name,old,new,count=1):
    a,b=func(s,name);f=s[a:b];assert f.count(old)==count,(name,old,f.count(old));return s[:a]+f.replace(old,new)+s[b:]
new=src
# Augment again from the result screen: the server removes the old augmentation and augments
a,b=func(new,'OnClickButton');f=new[a:b]
i=f.index('OnClickCancelButton();');j=f.index('Playsound("Itemsound2.smelting.smelting_loding");')
j=f.rindex('else',i,j);j=f.rindex('}',i,j)
f=f[:i]+'Playsound("Itemsound2.smelting.smelting_loding");\n\t\t\t\tSendAugment();\n\t\t\t'+f[j:]
new=new[:a]+f+new[b:]
new=edit(new,'OnRefineRequest','class\'RefineryAPI\'.static.RequestRefine( m_TargetItemID, m_RefineItemID, m_GemStoneItemID, m_NecessaryGemstoneCount);','SendAugment();')
new=edit(new,'OnRefineDoneResult','OnRefineryRefineResult();','OnRefineryRefineResult();\n\t\tShowStats( Option1, Option2 );')
new=edit(new,'OnRefineDoneResult','GetSystemstring(1731)','GetSystemstring(1477)')
new=edit(new,'ResetReady','m_OkBtn.EnableWindow();','m_OkBtn.EnableWindow();\n\tClearStats();')
new=edit(new,'OnClickCancelButton','m_RefineryWnd_Main.HideWindow();','RequestBypassToServer("autoaugment stop");\n\tm_RefineryWnd_Main.HideWindow();')
ADDED='''function SendAugment()
{
	local int Mask;

	if ( GetCheckBoxHandle( "RefineryWnd.chkActive" ).IsChecked() ) Mask = 1;
	if ( GetCheckBoxHandle( "RefineryWnd.chkPassive" ).IsChecked() ) Mask = Mask + 2;
	if ( GetCheckBoxHandle( "RefineryWnd.chkChance" ).IsChecked() ) Mask = Mask + 4;
	RequestBypassToServer( "autoaugment " $ string( m_TargetItemID.ServerID ) $ " " $ string( m_RefineItemID.ClassID ) $ " " $ string( Mask ) );
}

function ClearStats()
{
	GetTextBoxHandle( "RefineryWnd.txtStat1" ).SetText( "" );
	GetTextBoxHandle( "RefineryWnd.txtStat2" ).SetText( "" );
	GetTextBoxHandle( "RefineryWnd.txtStat3" ).SetText( "" );
	GetTextBoxHandle( "RefineryWnd.txtStat4" ).SetText( "" );
}

function ShowStats( int Option1, int Option2 )
{
	local int Line;

	ClearStats();
	Line = ShowOption( Option1, 0 );
	Line = ShowOption( Option2, Line );
}

function int ShowOption( int Option, int Line )
{
	local string Desc1;
	local string Desc2;
	local string Desc3;

	if ( !class'UIDATA_REFINERYOPTION'.static.GetOptionDescription( Option, Desc1, Desc2, Desc3 ) ) return Line;
	Line = ShowLine( Desc1, Line );
	Line = ShowLine( Desc2, Line );
	Line = ShowLine( Desc3, Line );
	return Line;
}

function int ShowLine( string Desc, int Line )
{
	if ( Len( Desc ) == 0 || Line > 3 ) return Line;
	if ( Line == 0 ) GetTextBoxHandle( "RefineryWnd.txtStat1" ).SetText( Desc );
	if ( Line == 1 ) GetTextBoxHandle( "RefineryWnd.txtStat2" ).SetText( Desc );
	if ( Line == 2 ) GetTextBoxHandle( "RefineryWnd.txtStat3" ).SetText( Desc );
	if ( Line == 3 ) GetTextBoxHandle( "RefineryWnd.txtStat4" ).SetText( Desc );
	return Line + 1;
}
'''
new=new+'\n'+ADDED
# ---------------- objects ----------------
PC={'int':'IntProperty','bool':'BoolProperty','string':'StrProperty','struct':'StructProperty'}
props={}
def prop(t,name,outer,fl):
    o=add(impcls(PC.get(t[0],'ByteProperty') if t[0]!='enum' else 'ByteProperty'),0,outer[1],name)
    x=F();x.o=o;x.name=name;x.cls=PC.get(t[0],'ByteProperty');x.type=t;x.dim=1;x.flags=fl|(0x400000 if t[0]=='string' else 0);x.nx=0;x.extra=b''
    uc._info[o]=x;REV[o]=o[1];props[o]=x
    q.kids.setdefault(outer[1],{}).setdefault(name.lower(),[]).append(o[1])
    return x
def link(xs,last=0):
    for a,b in zip(xs,xs[1:]+[None]):a.nx=b.o[1] if b else last
# class body: super, next, script text, children
def cbody():
    e=q.exp[ci];d=q.d[e[6]:e[6]+e[5]];s=upk.P.__new__(upk.P);s.d=d;p=0;v=[]
    _,p=s.ci(p);_,p=s.ci(p);_,p=s.ci(p);a=p;ch,p=s.ci(p);return d,a,p,ch
cd,ca,cb,children=cbody()
cvars=[]
bod=dict(bodies(new));funcs=[]
HD=re.compile(r'^function\s+(?:(\w+)\s+)?(\w+)\(([^)]*)\)',re.M)
sig={m[2]:(m[1],m[3]) for m in HD.finditer(ADDED)}
def etype(s):
    x=uc.find(base,s,lambda c:c=='Enum');assert x,s;return x
for name,(ret,ps) in sig.items():
    sup=uc.find(base,name,lambda c:c=='Function')
    o=add(impcls('Function'),REV[sup.o] if sup else 0,cls[1],name)
    f=F();f.o=o;f.name=f.fname=name;f.cls='Function';f.nat=0;f.flags=0x20002;f.params=[];f.sup=sup.o if sup else None;f.kids=[];f.src=bod[name];f.ret=None
    for p in filter(None,(x.strip() for x in ps.split(','))):
        t,n=p.split();x=prop((t.lower(),),n,o,0x80);f.params.append(x);f.kids.append(x)
    if ret:x=prop((ret.lower(),),'ReturnValue',o,0x580);f.ret=x.type;f.kids.append(x)
    for l in re.finditer(r'\blocal\s+(\w+)\s+(\w+)\s*;',f.src):
        if l[1].lower() in('int','string','bool'):x=prop((l[1].lower(),),l[2],o,0)
        else:
            # an enum local is a byte property that names the enum: copy the type of an existing one
            g=next(k for k in (info(('Interface',k)) for k in q.kids[cls[1]]['getisbreakable']) if k.cls=='Function')
            x0=g.locals['eetcitemtype'];x=prop(('int',),l[2],o,0);x.type=x0.type;x.cls=x0.cls;exps[x.o[1]-EC0-1]['c']=impcls('ByteProperty')
            ex0=q.exp[x0.o[1]-1];raw=q.d[ex0[6]:ex0[6]+ex0[5]];x.raw=raw
        f.kids.append(x)
    f.locals={x.name.lower():x for x in f.kids if x.name!='ReturnValue'}
    uc._info[o]=f;REV[o]=o[1];q.kids.setdefault(cls[1],{}).setdefault(name.lower(),[]).append(o[1]);funcs.append(f)
def data(o,d):exps[o[1]-EC0-1]['d']=d
link(funcs,children)
for f in funcs:
    link(f.kids)
    c,sz=final(uc.body(cls,f.src,f.locals,f.ret),lambda r:REV[r],N)
    data(f.o,b'\0'+wci(REV[f.sup] if f.sup else 0)+wci(f.nx)+b'\0'+wci(f.kids[0].o[1] if f.kids else 0)+wci(N(f.name))+b'\0'+struct.pack('<III',1,0,sz)+c+struct.pack('<HBI',0,0,0x20002))
# chain: new functions, then new variables, then what the class had
for x in props.values():
    if hasattr(x,'raw'):
        s=upk.P.__new__(upk.P);s.d=x.raw;_,p=s.ci(2)  # \0\0 next
        data(x.o,b'\0\0'+wci(x.nx)+x.raw[p:])
    else:data(x.o,b'\0\0'+wci(x.nx)+struct.pack('<II',1,x.flags)+b'\0'+x.extra)
moved={};d=bytearray(q.d)
def put(i,b):moved[i]=(len(b),len(d));d.extend(b)
put(ci,cd[:ca]+wci(funcs[0].o[1])+cd[cb:])
# patched functions
for fn in('OnClickButton','OnRefineRequest','OnRefineDoneResult','ResetReady','OnClickCancelButton'):
    f=next(x for x in (info(('Interface',k)) for k in q.kids[cls[1]][fn.lower()]) if x.cls=='Function')
    comp=lambda s:final(uc.body(cls,dict(bodies(s))[fn],f.locals,f.ret),lambda r:REV[r],N)
    if comp(src)!=(f.code,f.size):
        # HandleEnchantResult was patched by the enchant icon build, the script text has that change
        raise SystemExit('compiler does not reproduce '+fn)
    c,size=comp(new);i=f.o[1]-1;e=q.exp[i];old=q.d[e[6]:e[6]+e[5]];n=f.spos-e[6]
    assert old[n:n+len(f.code)]==f.code
    put(i,old[:n-4]+struct.pack('<I',size)+c+old[n+len(f.code):]);print('patched',fn,f.size,'->',size)
e=q.exp[ti];_,p=q.ci(e[6]);head=q.d[e[6]:p+8];l,p2=q.ci(p+8);assert l>0 and p2-e[6]+l==e[5]
t=new.replace('\n','\r\n').encode('cp949')+b'\0';put(ti,head+wci(len(t))+t)
# ---------------- write ----------------
nc,no,ec,eo,ic,io=struct.unpack_from('<IIIIII',q.d,12);assert ec==EC0
for x in exps:x['p']=len(d);d+=x['d']
no2=len(d);p=no;fl={}
for i in range(nc):
    l,p=q.ci(p);p+=(l if l>0 else -2*l);fl[i],=struct.unpack_from('<I',q.d,p);p+=4
d+=q.d[no:p]
for n in newnames:b=n.encode('ascii')+b'\0';d+=wci(len(b))+b+struct.pack('<I',fl[low['onshow']])
eo2=len(d);p=eo
for i in range(ec):
    c,p=q.ci(p);s,p=q.ci(p);o,=struct.unpack_from('<i',q.d,p);p+=4;n,p=q.ci(p);f,=struct.unpack_from('<I',q.d,p);p+=4;z,p=q.ci(p);of=0
    if z:of,p=q.ci(p)
    z,of=moved.get(i,(z,of))
    d+=wci(c)+wci(s)+struct.pack('<i',o)+wci(n)+struct.pack('<I',f)+wci(z)+(wci(of) if z else b'')
for x in exps:d+=wci(x['c'])+wci(x['s'])+struct.pack('<i',x['o'])+wci(x['n'])+struct.pack('<I',x['f'])+wci(len(x['d']))+wci(x['p'])
struct.pack_into('<IIIIII',d,12,len(names),no2,ec+len(exps),eo2,ic,io)
gc,=struct.unpack_from('<I',d,52);struct.pack_into('<II',d,56+8*(gc-1),ec+len(exps),len(names))
open('/tmp/client/out/Interface.u','wb').write(open(upk.D+'Interface.u','rb').read()[:28]+bytes(b^0xAC for b in d))
open('/tmp/client/out/RefineryWnd.uc','w').write(new)
print('new exports',len(exps),'new names',newnames)
