exec(open('/tmp/w/tools/sn.py').read().split('t,r=load')[0])
import glob,xml.etree.ElementTree as ET
t,r=load('SkillName_Classic-eu.dat')
cl=collections.defaultdict(set)
for x in r:
    sub=x[1]>>16
    if sub: cl[(x[0],x[1]&0xffff)].add(sub)
sv={}
for f in glob.glob('/home/user/sypherclassicinterlude/dist/game/data/stats/skills/*.xml'):
    for s in ET.parse(f).getroot().findall('skill'):
        rng=collections.defaultdict(set)
        for el in s.iter():
            a=el.get('fromSubLevel')
            if a:
                for v in range(int(a),int(el.get('toSubLevel'))+1): rng[v//1000].add(v)
        if rng: sv[int(s.get('id'))]=(int(s.get('toLevel',1)),{k:(min(v),max(v),len(v)) for k,v in rng.items()},s.get('name'))
print(len(sv), len(cl), len(set(k[0] for k in cl)))
print(collections.Counter(v[1][k][1]%1000 for v in sv.values() for k in v[1]))
miss=[i for i,(l,_,n) in sv.items() if (i,l) not in cl]; print('server enchantable missing in client',len(miss),[(i,sv[i][2]) for i in miss[:40]])
for i in (1230,1401,1068,1400,1462,101):
    l=sv.get(i); 
    if l: print(i,l, sorted(cl.get((i,l[0]),[]))[:3], len(cl.get((i,l[0]),[])), sorted({s//1000 for s in cl.get((i,l[0]),[])}))
bad=collections.Counter()
for i,(l,rg,n) in sv.items():
    c=cl.get((i,l),set())
    for k,(mn,mx,cnt) in rg.items():
        cm=max([s for s in c if s//1000==k] or [k*1000]); bad[(mx-k*1000, cm-k*1000)]+=1
print(bad)
def s(i): return t[i] if i<len(t) else i
for sk in (1230,1339,101,1401,1068):
    lv=max(x[1]&0xffff for x in r if x[0]==sk and x[1]>>16)
    for x in r:
        if x[0]==sk and x[1]&0xffff==lv and x[1]>>16 and (x[1]>>16)%1000 in (1,30): print(sk,lv,x[1]>>16,[s(i) for i in x[4:]])
g=l2ini.dec(open(CL+'/system/Skillgrp_Classic.dat','rb').read(),'l2encdec')
print(len(g), u(g,0), g.count(struct.pack('<HBH',1230,28,1001)), [g[i-4:i+70].hex() for i in [g.find(struct.pack('<HB',1230,28))]])
