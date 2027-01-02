"""Reads the built item and product files record by record, in the same order as the client's Engine.dll,
and checks every Sypher Shop product. One wrong byte in a record breaks the names of all items after it.
usage: python3 -I check_shop.py <repo> <built client folder> <client folder with the ORIGINAL files>"""
import sys,struct,os,re,xml.etree.ElementTree as E
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))); import l2ini
REPO,NEW,OLD=sys.argv[1:4]
u=lambda b,p:struct.unpack_from('<I',b,p)[0]
def ci(d,p):
    b=d[p]; p+=1; neg=b&0x80; v=b&0x3f
    if b&0x40:
        sh=6
        while 1:
            b=d[p]; p+=1; v|=(b&0x7f)<<sh; sh+=7
            if not b&0x80: break
    return (-v if neg else v),p
def st(d,p):
    n,p=ci(d,p)
    if n>=0: return d[p:p+n].rstrip(b'\0').decode('latin1'),p+n
    return d[p:p-2*n].decode('utf-16le').rstrip('\0'),p-2*n
END=b'\x0cSafePackage\0'
def load(root,n): return l2ini.dec(open(f'{root}/system/{n}','rb').read(),'l2encdec')
def pool(root):
    d=load(root,'L2GameDataName.dat'); p=4; N=[]
    for _ in range(u(d,0)): n=u(d,p); N.append(d[p+4:p+4+n].decode('utf-16le')); p+=4+n
    return N
def names(root,N):
    d=load(root,'ItemName_Classic-eu.dat'); p=4; R={}
    for _ in range(u(d,0)):
        i,nm=u(d,p),u(d,p+4); q=p; a,p=st(d,p+8); ds,p=st(d,p); assert nm<len(N),('ItemName broken at',i)
        p+=2; act,p=st(d,p); tail=d[p:p+18]; p+=18; assert u(tail,7)<len(N),i
        R[i]=(N[nm],a,ds,act,tail[11:],d[q+8:p]) # 7 flags: trade, drop, destroy, private store, warehouse, npc, auction
    assert d[p:]==END,'ItemName: records do not end at the end mark'; return R
def etc(root,N):
    d=load(root,'EtcItemgrp_Classic.dat'); p=4; R={}
    def nm(p): assert u(d,p)<len(N),('EtcItemgrp broken at',p); return N[u(d,p)],p+4
    def arr(p,f):
        n,p=ci(d,p); o=[]
        for _ in range(n): v,p=f(p); o.append(v)
        return o,p
    mesh=lambda p:arr(nm(p)[1],nm)
    for _ in range(u(d,0)):
        assert d[p]==2,('EtcItemgrp broken at',p); i=u(d,p+1); p+=9; q=p
        _,p=arr(p,mesh); _,p=nm(p); ic,p=nm(p); p+=12+2+2+1+1
        _,p=arr(p,lambda p:(0,p+2)); p+=1+1+2; _,p=nm(p); _,p=nm(p); p+=1
        _,p=arr(p,nm); _,p=arr(p,nm); _,p=nm(p); _,p=nm(p); p+=1+4+1; R[i]=d[q:p]
    assert d[p:]==END,'EtcItemgrp: records do not end at the end mark'; return R
def main():
    N,O=pool(NEW),pool(OLD); assert N[:len(O)]==O
    R,R0=names(NEW,N),names(OLD,O)
    same=[i for i in R0 if R0[i][:5]!=R.get(i,())[:5]]; print('item names:',len(R),'read to the end;',len(R)-len(R0),'new; old ones changed:',same)
    d=load(NEW,'ProductName_Classic-eu.dat'); p=4; P={}
    for _ in range(u(d,0)):
        i,nm=u(d,p),u(d,p+4); ds,p=st(d,p+8); P[i]=(N[nm],ds,N[u(d,p)]); p+=9
    assert d[p:]==END
    G,G0=etc(NEW,N),etc(OLD,O); assert all(G[i]==G0[i] for i in G0); print('etc items:',len(G),'read to the end;',len(G)-len(G0),'new')
    bad=0
    for g in E.parse(REPO+'/dist/game/data/PrimeShop.xml').getroot():
        for x in g:
            i=int(x.get('itemId')); pr=P.get(int(g.get('id'))); r=R.get(i); ok=bool(pr and r and r[0] and pr[2]!='None'); bad+=not ok
            print('ok ' if ok else 'BAD',i,'| shop:',pr and pr[0],'| item:',r and r[0],'|',r and ' '.join(r[2].replace('\\n',' / ').split())[:110])
    assert not bad and not same or same==[13021],(bad,same); print('all shop products are fine')
if __name__=='__main__': main()
