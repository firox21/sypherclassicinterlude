import sys;sys.path.insert(0,'/tmp')
import upk,struct
A=upk.P('Interface.u');upk.D='/tmp/client/out/';B=upk.P('Interface.u')
print(A.hdr,B.hdr)
assert B.names[:len(A.names)]==A.names and B.imp==A.imp and B.exp[:len(A.exp)]==A.exp
assert B.d[64:A.hdr[5]]==A.d[64:A.hdr[5]]
hi=max(e[6]+e[5] for e in A.exp);assert B.d[64:hi]==A.d[64:hi]
print('old content identical; new names',B.names[len(A.names):])
def chain(q,cn):
    i=next(i for i,e in enumerate(q.exp) if e[3]==cn and e[0]==0);e=q.exp[i];d=q.d;p=e[6];r=[]
    print(cn,[x for x in e], d[p:p+e[5]].hex(' '))
    v=[]
    for _ in range(4):x,p=q.ci(p);v.append(x)
    c=v[3];o=[]
    while c:
        x=q.exp[c-1];o.append((q.cls(x),x[3],hex(x[4]),x[5]));y=x[6];_,y=q.ci(y);_,y=q.ci(y);c,y=q.ci(y)
        assert c==0 or q.exp[c-1][2]==i+1
    print(len(o),[k for k in o][:6],o[-12:],'script',q.nm(v[2]))
chain(A,'AutoShotItemWnd');chain(B,'AutoPotionWnd')
def dump(q,c,f):
    ci=next(i for i,e in enumerate(q.exp) if e[3]==c and e[0]==0)+1
    for i,e in enumerate(q.exp):
        if e[2]==ci and e[3]==f:
            print(f,e,q.d[e[6]:e[6]+e[5]].hex(' '))
            for j,x in enumerate(q.exp):
                if x[2]==i+1:print('   ',q.cls(x),x[3],hex(x[4]),q.d[x[6]:x[6]+x[5]].hex(' '))
dump(A,'AutoShotItemWnd','OnTimer');dump(B,'AutoPotionWnd','OnTimer');dump(B,'AutoPotionWnd','GetPotionID')
