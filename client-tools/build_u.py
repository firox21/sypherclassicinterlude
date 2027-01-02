import sys;sys.path.insert(0,'/tmp')
import val
from val import *
from upk_w import wci
from upk import D
OUT='/tmp/client/out';import os;os.makedirs(OUT,exist_ok=True)
src=open('/tmp/client/AutoPotionWnd.uc').read()
orig=open(D+'Interface.u','rb').read()
code=re.sub(r'"(?:\\.|[^"\\\n])*"|//[^\n]*',lambda m:m[0] if m[0][0]=='"' else ' ',src)
consts={m[1].lower():m[2].strip() for m in re.finditer(r'^const\s+(\w+)\s*=\s*([^;]+);',code,re.M)}
EC0=len(q.exp);names=list(q.names);nmap=dict(low);newnames=[]
def N(s):
    k=s.lower()
    if k not in nmap: nmap[k]=len(names);names.append(s);newnames.append(s)
    return nmap[k]
cls=('Interface',len(q.exp)+1);exps=[]  # dict(cls,super,outer,name,flags,data)
def add(c,sup,outer,name):
    exps.append(dict(c=c,s=sup,o=outer,n=N(name),f=0x60004,d=None));return('Interface',EC0+len(exps))
def impcls(n): return next(-i-1 for i,x in enumerate(q.imp) if x[0]=='Class' and x[1]==n and q.nm(x[2])=='Core')
base=CL['uicommonapi']
cobj=add(0,REV[base],0,'AutoPotionWnd');assert cobj==cls
exps[0]['f']=0xe0004
ki=F();ki.sup=base;ki.name='AutoPotionWnd';ki.cls='Class';ki.o=cls;uc._info[cls]=ki;CL['autopotionwnd']=cls
q.exp.append((0,REV[base],0,'AutoPotionWnd',0,0,0));REV[cls]=cls[1]
def typ(s):
    s=s.strip();l=s.lower()
    if l in('int','string','bool'):return(l,)
    m=re.match(r'(?i)array\s*<\s*(\w+)\s*>',s)
    if m:return('array',typ(m[1]))
    if l in CL:return('object',CL[l])
    for k in[base]:
        x=find(base,s,lambda c:c=='Struct')
        if x:return('struct',x.o)
    raise Exception('type '+s)
PC={'int':'IntProperty','string':'StrProperty','bool':'BoolProperty','struct':'StructProperty','object':'ObjectProperty','array':'ArrayProperty'}
def prop(t,name,outer,fl,dim=1):
    o=add(impcls(PC[t[0]]),0,outer[1],name)
    x=F();x.o=o;x.name=name;x.cls=PC[t[0]];x.type=t;x.dim=dim;x.flags=fl|(0x400000 if t[0] in('string','struct','array') else 0);x.next=None;x.extra=b''
    if t[0]=='array':
        y=prop(t[1],name,o,0);x.extra=wci(y.o[1])
    elif t[0] in('struct','object'):x.extra=wci(REV[t[1]])
    uc._info[o]=x;REV[o]=o[1]
    q.kids.setdefault(outer[1],{}).setdefault(name.lower(),[]).append(o[1])
    return x

# hook find(): it uses PK exports via kids + info cache, so new objects resolve through _info
chain=[]
for m in re.finditer(r'^var\s+([\w<> ]+?)\s+(\w+)(?:\[(\d+)\])?;',code,re.M):
    chain.append(prop(typ(m[1]),m[2],cls,0,int(m[3] or 1)))
funcs=[]
HD=re.compile(r'^function\s+(?:(\w+)\s+)?(\w+)\(([^)]*)\)\s*(?=\{)',re.M)
bod=dict(bodies(code))
for m in HD.finditer(code):
    ret,name,ps=m[1],m[2],m[3]
    b=bod[name]
    sup=find(base,name,lambda c:c=='Function')
    if sup and sup.o not in REV:
        print('no import for super',name); sup=None
    o=add(impcls('Function'),REV[sup.o] if sup else 0,cls[1],name)
    f=F();f.o=o;f.name=name;f.cls='Function';f.fname=name;f.nat=0;f.flags=0x20002;f.params=[];f.locals={};f.sup=sup.o if sup else None;f.kids=[];f.src=b;f.next=None;f.pos=src.find('function',src.find(m[0].split('(')[0]));f.ret=None
    for p in filter(None,(x.strip() for x in ps.split(','))):
        t,n=p.rsplit(None,1);x=prop(typ(t),n,o,0x80);f.params.append(x);f.kids.append(x)
    if ret:x=prop(typ(ret),'ReturnValue',o,0x580);f.ret=x.type;f.kids.append(x)
    for l in re.finditer(r'\blocal\s+([\w<>]+)\s+(\w+)\s*;',b):f.kids.append(prop(typ(l[1]),l[2],o,0))
    f.locals={x.name.lower():x for x in f.kids if x.name!='ReturnValue'}
    if sup:assert [tn(p.type) for p in sup.params]==[tn(p.type) for p in f.params],(name,)
    uc._info[o]=f;REV[o]=o[1];q.kids.setdefault(cls[1],{}).setdefault(name.lower(),[]).append(o[1]);funcs.append(f)
txt=add(impcls('TextBuffer'),0,cls[1],'ScriptText')
# own consts
of=uc.find
def f2(c,n,k):
    if n.lower() in consts and k('Const'):
        r=F();r.val=consts[n.lower()];return r
    return of(c,n,k)
uc.find=f2
def link(xs,last=0):
    for a,b in zip(xs,xs[1:]+[None]):a.nx=b.o[1] if b else last
link(chain);link(funcs[::-1],chain[0].o[1])
sizes=0
for f in funcs:
    link(f.kids)
    for x in f.kids:x.isarr=x.type[0]=='array'
    c,sz=final(uc.body(cls,f.src,f.locals,f.ret),lambda r:REV[r],N);f.code=c
    exps[f.o[1]-cls[1]]['d']=b'\0'+wci(REV[f.sup] if f.sup else 0)+wci(f.nx)+b'\0'+wci(f.kids[0].o[1] if f.kids else 0)+wci(N(f.name))+b'\0'+struct.pack('<III',src.count('\n',0,f.pos)+1,f.pos,sz)+c+struct.pack('<HBI',0,0,0x20002)
def pdata(x):exps[x.o[1]-cls[1]]['d']=b'\0\0'+wci(getattr(x,'nx',0))+struct.pack('<II',x.dim,x.flags)+b'\0'+x.extra
for o,x in list(uc._info.items()):
    if o[0]=='Interface' and o[1]>cls[1] and x.cls.endswith('Property'):pdata(x)
sb=src.replace('\n','\r\n').encode('ascii')+b'\0'
exps[txt[1]-cls[1]]['d']=b'\0'+struct.pack('<II',0,0)+wci(len(sb))+sb
exps[txt[1]-cls[1]]['f']=0x240000
import zlib
ref=q.exp[CL['autoshotitemwnd'][1]-1];rd=q.d[ref[6]:ref[6]+ref[5]]
p=0
def rci(b,p):
    s=P.__new__(P);s.d=b;return s.ci(p)
sup_,p=rci(rd,0);nx_,p=rci(rd,p)
for k in range(3):_,p=rci(rd,p)
_,p=rci(rd,p); a=p; mid=rd[a:a+12]; st=rd[a+12:a+12+8+8+2+4+4+16]
crc=lambda i:0
deps=wci(2)+wci(cls[1])+struct.pack('<II',1,crc(0))+wci(sup_)+struct.pack('<II',1,0)
tail=rd[-9:]; assert tail.hex(' ')=='04 0a 07 0b 09 8f 08 00 00',tail.hex(' ')
exps[0]['d']=wci(sup_)+b'\0'+wci(txt[1])+wci(funcs[-1].o[1])+wci(N('AutoPotionWnd'))+b'\0'+mid+st+deps+tail
# write
d=bytearray(q.d);h=list(struct.unpack_from('<IHHIIIIIII',d,0));nc,no,ec,eo,ic,io=h[4:]
body0=len(d)
for e in exps:
    e['p']=len(d);d+=e['d']
no2=len(d)
end=None
pp=no
for i in range(nc):
    l,pp=q.ci(pp);pp+=(l if l>0 else -2*l)+4
d+=q.d[no:pp]
flagsample=struct.unpack('<I',q.d[pp-4:pp])[0]
def nflag(n):
    pp=no
    for i in range(nc):
        l,pp=q.ci(pp);pp+=(l if l>0 else -2*l);f,=struct.unpack_from('<I',q.d,pp);pp+=4
        if i==n:return f
fl=nflag(low['autoshotitemwnd'])
for n in newnames:b=n.encode('ascii')+b'\0';d+=wci(len(b))+b+struct.pack('<I',fl)
io2=len(d);d+=q.d[io:eo] if eo>io else b''
assert eo>io and io+0<eo
eo2=len(d);pp=eo
for i in range(ec):
    _,pp=q.ci(pp);_,pp=q.ci(pp);pp+=4;_,pp=q.ci(pp);pp+=4;z,pp=q.ci(pp)
    if z:_,pp=q.ci(pp)
d+=q.d[eo:pp];rest=q.d[pp:]
print('after export table',len(rest),rest[:20].hex(),'| header rest',q.d[36:64].hex(' '))
for e in exps:d+=wci(e['c'])+wci(e['s'])+struct.pack('<i',e['o'])+wci(e['n'])+struct.pack('<I',e['f'])+wci(len(e['d']))+wci(e['p'])
struct.pack_into('<IIIIII',d,12,len(names),no2,ec+len(exps),eo2,ic,io2)
gc,=struct.unpack_from('<I',d,52);print('generations',gc,struct.unpack_from('<'+'II'*gc,d,56),nc,ec)
struct.pack_into('<II',d,56+8*(gc-1),ec+len(exps),len(names))
open(OUT+'/Interface.u','wb').write(orig[:28]+bytes(b^0xAC for b in d))
print('new exports',len(exps),'new names',len(newnames),hex(fl),'funcs',len(funcs),'size',len(d)+28)
