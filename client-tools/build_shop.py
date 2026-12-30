"""Builds the Sypher Shop client files.
usage: python3 build_shop.py <repo> <client folder with the ORIGINAL files> <output folder>
Rerun it (on the original files) after adding products to PrimeShop.xml."""
import sys,struct,glob,re,zlib,os
import xml.etree.ElementTree as E
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import l2ini
REPO,CL,OUT=sys.argv[1:4]
NEW_ITEMS={ # id: (description, stackable); items the client does not know
 55001:('Completes your third class transfer. Level 75 or higher.',0), 55002:('Changes the sex of your character. You must log in again afterwards.',0),
 55003:('Gives you 200 recommendations (255 at most).',0), 55006:('Lets you rename your summoned pet.',0),
 55007:('Lets you rename your character. Can be used once every 30 days.',0), 55008:('Completes the quests needed to add a subclass. Level 75 or higher.',0), 55009:('Takes you straight to the Barakiel step of the Noblesse quest. Level 75 or higher.',0),
 55010:('Removes 1 to 5 from your PK count.',0), 55011:('Swaps your main class with one of your subclasses. You must log in again afterwards.',0),
 29505:('Gives VIP points when used.',1),
 55013:('VIP status for 1 day: 50% more XP, SP, Adena, drop and spoil. Adds to the VIP time you have left.',1),55014:('VIP status for 3 days: 50% more XP, SP, Adena, drop and spoil. Adds to the VIP time you have left.',1),55015:('VIP status for 7 days: 50% more XP, SP, Adena, drop and spoil. Adds to the VIP time you have left.',1),55016:('VIP status for 30 days: 50% more XP, SP, Adena, drop and spoil. Adds to the VIP time you have left.',1)}
KINDS={'hair':'Hair accessory.','hair2':'Hair accessory.','hairall':'Hair accessory.','back':'Cloak.','lbracelet':'Agathion bracelet.','rbracelet':'Mount.','brooch':'Costume.'}
LOCK='\\nUntradeable / Undropable / Unsellable' # the client reads \n (two characters) as a new line
NEW_ITEMS={i:(d+LOCK,s) for i,(d,s) in NEW_ITEMS.items()}
NAMES={} # item id: the client's name, where it differs from the server's
# shop version of an item: original item, original's name in the client. Same record, but not tradeable
CLONES={55017:(728,'Mana Potion'),55018:(1539,'Major Healing Potion'),55019:(5592,'Greater CP Potion'),55020:(8762,'Top-grade Life Stone - Lv. 76'),55021:(8752,'High-grade Life Stone - Lv. 76')}
STRINGS={5001:'Sypher Shop',5021:'Sypher Shop',5005:'Premium Services',5007:'Misc',5008:'Accessories',5009:'Costumes'}
def rd(n):
    b=open(f'{CL}/system/{n}','rb').read(); return l2ini.dec(b,'l2encdec')
def wr(n,t):
    # tail: 12 zero bytes, crc32 of all before it, 4 zero bytes
    b=open(f'{CL}/system/{n}','rb').read(); tail=b[len(b)-(len(b)-28)%128:]
    e=l2ini.enc(t,b''); assert len(tail)==20,(n,len(tail))
    crc=struct.pack('<I',zlib.crc32(e)&0xffffffff)
    old=struct.pack('<I',zlib.crc32(b[:-20])&0xffffffff)
    if tail[12:16]==old: tail=tail[:12]+crc+tail[16:]
    elif tail[12:16]==old[::-1]: tail=tail[:12]+crc[::-1]+tail[16:]
    else: print('note: tail of',n,'is not a crc, kept as is',tail.hex())
    os.makedirs(OUT+'/system',exist_ok=True); open(f'{OUT}/system/{n}','wb').write(e+tail); assert l2ini.dec(e+tail,'l2encdec')==t
def ci(d,p):
    b=d[p]; p+=1; neg=b&0x80; v=b&0x3f
    if b&0x40:
        sh=6
        while 1:
            b=d[p]; p+=1; v|=(b&0x7f)<<sh; sh+=7
            if not b&0x80: break
    return (-v if neg else v),p
def wci(v):
    a=abs(v); b=(0x80 if v<0 else 0)|(a&0x3f); a>>=6; o=bytearray([b|(0x40 if a else 0)])
    while a: o.append((a&0x7f)|(0x80 if a>0x7f else 0)); a>>=7
    return bytes(o)
def s8(t): 
    r=t.encode('latin1')+b'\0' if t else b''; return wci(len(r))+r
def skip(d,p):
    n,p=ci(d,p); return p+(n if n>=0 else -2*n)
u=lambda d,p:struct.unpack_from('<I',d,p)[0]
I=lambda v:struct.pack('<I',v)
# names pool
d=rd('L2GameDataName.dat'); c=u(d,0); p=4; N=[]
for _ in range(c): n=u(d,p); N.append(d[p+4:p+4+n].decode('utf-16le')); p+=4+n
pool_end=p; exact={}; low={}
for i,n in enumerate(N): exact.setdefault(n,i); low.setdefault(n.lower(),i)
added=[]
def name(t,icon=False):
    if t in exact: return exact[t]
    if icon and t.lower() in low: return low[t.lower()]
    assert not icon,t
    exact[t]=c+len(added); added.append(t); return exact[t]
# server data
S={}
for f in glob.glob(REPO+'/dist/game/data/stats/items/**/*.xml',recursive=True):
    for i in E.parse(f).getroot().findall('item'): S[int(i.get('id'))]=(i.get('name'),{s.get('name'):s.get('val') for s in i.findall('set')})
# item names: records are sorted by id and start with id, name, additional name, description
T=rd('ItemName_Classic-eu.dat'); 
def find(i,after=4):
    want=NAMES.get(i,S[i][0]).lower().replace(' and ',' & '); k=I(i); q=after
    while 1:
        q=T.find(k,q)
        if q<0: return -1
        x=u(T,q+4)
        if 0<x<len(N) and (N[x].lower()==want or want in N[x].lower()): return q
        q+=1
def desc(q):
    a=skip(T,q+8); n,p=ci(T,a); return T[p:p+n-1].decode('latin1') if n>0 else ''
def insert(d,recs,starts):
    for i,r in sorted(recs.items(),reverse=True): d=d[:starts[i]]+r+d[starts[i]:]
    return I(u(d,0)+len(recs))+d[4:]
G=rd('EtcItemgrp_Classic.dat')
q=G.index(b'\x02'+I(10015)+b'\0\x03'); GT=G[q:q+83]; assert G[q+83:q+84]==b'\x02'
# trade, drop, destroy, private store, warehouse, npc, auction
flag=lambda stack:b'\0\0\0\0\xff\xff\x01\x01\0\0\0'+b'\0\0\1\0\1\0\0'
gi={};gs={};ti={};ts={}
# most record starts, found by the constant bytes around them; the first start with a larger id is where a new record goes
ST=sorted((u(T,m.end()),m.end()) for m in re.finditer(rb'\xff\xff\x01\x01\0\0\0[\x00-\x0f]{7}(?=.{8})',T,re.S) if 0<u(T,m.end()+4)<len(N))
SG=sorted((u(G,m.end()+1),m.end()) for m in re.finditer(rb'\x01\0\0\0[\0-\x03].\0\0\0.(?=\x02..[\0\1]\0\0)',G,re.S))
def order(l): # drop chance matches: positions must grow with the id
    o=[]
    for e in l:
        while o and o[-1][1]>e[1]: o.pop()
        o.append(e)
    return o
ST=order(ST); SG=order(SG); print('record starts found',len(ST),'of',u(T,0),'and',len(SG),'of',u(G,0))
def after(l,i):
    r=[p for j,p in l if j>i]; before=[j for j,p in l if j<=i]
    assert i not in before; return r[0] if r else None
next_name=lambda i:after(ST,i)
next_grp=lambda i:after(SG,i)
for i,(ds,st) in NEW_ITEMS.items():
    nm,at=S[i]; r=bytearray(GT); r[1:5]=I(i); r[19:23]=I(name(at['icon'],True)); r[77]=2 if st else 0
    gi[i]=bytes(r); gs[i]=next_grp(i)
    ti[i]=I(i)+I(name(nm))+b'\0'+s8(ds)+b'\xff\xff'+s8('action_skill_reduce')+flag(st); ts[i]=next_name(i)
    print(i,'before item',u(T,ts[i]),N[u(T,ts[i]+4)],'| grp before',u(G,gs[i]+1))
for i,(o,nm) in CLONES.items():
    NAMES[o]=nm; q=find(o); e=skip(T,q+8); e2=skip(T,e)
    ds=desc(q)+LOCK; end=T.index(b'\1\1\1\1\7\1\1',e2); assert end-e2<45,(i,end-e2)
    ti[i]=I(i)+I(name(S[i][0]))+T[q+8:e]+s8(ds)+T[e2:end]+b'\0\0\1\0\1\0\0'; ts[i]=next_name(i) # trade, drop, destroy, private store, warehouse, npc, auction
    k=[p for j,p in SG if j==o]; assert len(k)==1; g=G[k[0]:k[0]+83]; assert G[k[0]+83:k[0]+84]==b'\2'
    gi[i]=g[:1]+I(i)+g[5:]; gs[i]=next_grp(i); NEW_ITEMS[i]=(ds,1); print(i,'copy of',o,nm)
# products
P=rd('ProductName_Classic-eu.dat'); n=u(P,0); p=4
for _ in range(n): p=skip(P,p+8)+9
assert P[p:]==b'\x0cSafePackage\0'
prod=b''; cnt=0
for g in E.parse(REPO+'/dist/game/data/PrimeShop.xml').getroot():
    ids=[int(x.get('itemId')) for x in g]; i=ids[0]; nm,at=S[i]; nm=CLONES[i][1] if i in CLONES else NAMES.get(i,nm); n1=int(g[0].get('count')); nm+=f' x{n1}' if n1>1 else ''
    ds=NEW_ITEMS[i][0] if i in NEW_ITEMS else desc(find(i)) or KINDS[at['bodypart']]
    if 'bodypart' in at: ds=ds.rstrip()+' The copy from this shop cannot be traded, dropped or sold.'
    ds=re.sub(r'[^\x20-\x7e]',"'",ds.replace('\\n',' '))
    prod+=I(int(g.get('id')))+I(name(nm))+s8(ds)+I(name(at['icon'],True))+I(exact['icon.pannel_cursed'])+b'\0'; cnt+=1
P=I(n+cnt)+P[4:p]+prod+P[p:]
wr('ProductName_Classic-eu.dat',P)
T2=insert(T,ti,ts)
# Color Title: every copy is locked on the server, so its own record says so too
q=find(13021); e=skip(T,q+8); e2=skip(T,e); end=T.index(b'\1\1\1\1\t\0\0',e2); assert end-e2<45 and T2[q:end]==T[q:end]
T2=T2[:e]+s8(desc(q)+LOCK)+T2[e2:end]+b'\0\0\1\0\1\0\0'+T2[end+7:]
wr('ItemName_Classic-eu.dat',T2); wr('EtcItemgrp_Classic.dat',insert(G,gi,gs))
wr('L2GameDataName.dat',I(c+len(added))+d[4:pool_end]+b''.join(I(2*len(x))+x.encode('utf-16le') for x in added)+d[pool_end:])
print('products',cnt,'new names',added)
import subprocess; subprocess.run([sys.executable,'-I',os.path.dirname(os.path.abspath(__file__))+'/check_shop.py',REPO,OUT,CL],check=True) # reads the files the way Engine.dll does
# system strings
d=rd('SysString_Classic-eu.dat'); c2=u(d,0); p=4; o=I(c2); left=dict(STRINGS)
for _ in range(c2):
    e=skip(d,p+4); i=u(d,p); o+=I(i)+s8(left.pop(i)) if i in left else d[p:e]; p=e
assert not left; wr('SysString_Classic-eu.dat',o+d[p:])
t=rd('L2.ini')
for k in (b'UseClassicPrimeShop',):
    assert t.count(k+b'=false')==1; t=t.replace(k+b'=false',k+b'=true')
wr('L2.ini',t)
# shop window (ui6.ugx): tab captions of the shop flash movie
b=open(CL+'/SysTextures/ui6.ugx','rb').read(); k=b[28]^0xC1; x=lambda z:z.translate(bytes(a^k for a in range(256))); D=x(b[28:])
sig,ver,lic,fl,nc,no,ec,eo,ic,io=struct.unpack_from('<IHHIIIIIII',D,0)
NM=[];p=no
for _ in range(nc): l,p=ci(D,p); NM.append(D[p:p+l-1].decode('latin1')); p+=l+4
p=eo
for _ in range(ec):
    _,p=ci(D,p);_,p=ci(D,p);p+=4;m,p=ci(D,p);p+=4;zp=p;z,p=ci(D,p);of,p=ci(D,p) if z else (0,p)
    if NM[m]=='IngameShopWnd': break
else: raise SystemExit('IngameShopWnd not found')
obj=D[of:of+z]; h=obj.index(b'CFX'); L,lp=ci(obj,2); assert obj[:2]==b'\0\1' and lp==h and L==len(obj)-h
raw=zlib.decompress(obj[h+8:])
v=lambda a:b'\x25'+bytes([a&0x7f|0x80,a>>7]) # pushshort
old=[144,5006,5818,5819,3004]; new=[144,5005,5007,5008,5009]
pat=b'(.{1,6}?)'.join(re.escape(v(a)) for a in old); m=list(re.finditer(pat,raw,re.S)); assert len(m)==1,len(m)
m=m[0]; rep=b''.join(v(a)+(m.group(i+1) if i<4 else b'') for i,a in enumerate(new)); raw2=raw[:m.start()]+rep+raw[m.end():]; assert len(raw2)==len(raw)
co=zlib.compressobj(9,zlib.DEFLATED,15,9); body=obj[h:h+8]+co.compress(raw2)+co.flush(); o2=obj[:2]+wci(len(body))+body
nz,no2=wci(len(o2)),wci(len(D)); assert len(nz)+len(no2)==p-zp,'export entry would change size'
D=D[:zp]+nz+no2+D[p:]+o2
os.makedirs(OUT+'/SysTextures',exist_ok=True); open(OUT+'/SysTextures/ui6.ugx','wb').write(b[:28]+x(D)); print('ui6 ok',z,'->',len(o2))
