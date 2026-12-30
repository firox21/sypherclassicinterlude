import sys;sys.path.insert(0,'/tmp')
import uc,re
from uc import *
from collections import Counter
uc.init();q=PK['Interface'];REV={}
for i in range(len(q.exp)):REV[('Interface',i+1)]=i+1
for i in range(len(q.imp)):
    r=res(q,-i-1)
    if r:REV.setdefault(r,-i-1)
low={n.lower():i for i,n in reversed(list(enumerate(q.names)))}
def oi(r): return REV[r]
def ni(n): return low[n.lower()]
FN=re.compile(r'(?:^|\n)[ \t]*(?:(?:static|final|private|protected|simulated)\s+)*(?:function|event)\b([^;{()]*)\(([^)]*)\)\s*(?=\{)')
def bodies(src):
    # blank comments, keep strings
    s=re.sub(r'"(?:\\.|[^"\\\n])*"|//[^\n]*|/\*.*?\*/',lambda m:m[0] if m[0][0]=='"' else ' ' ,src,flags=re.S)
    for m in FN.finditer(s):
        d=0;i=m.end();j=i
        while 1:
            c=s[j]
            if c=='"':
                j=re.compile(r'"(?:\\.|[^"\\\n])*"').match(s,j).end();continue
            if c=='{':d+=1
            if c=='}':
                d-=1
                if d==0:break
            j+=1
        yield m[1].split()[-1],s[i:j+1]
if __name__=='__main__':
    ok=bad=0;er=Counter();want=sys.argv[1:];ex=[]
    for cn,o in list(CL.items()):
        if o[0]!='Interface' or want and info(o).name not in want:continue
        nm=info(o).name
        try:src=open(f'/tmp/src/Interface/{nm}.uc').read()
        except OSError:continue
        for fn,b in bodies(src):
            ks=[info(('Interface',k)) for k in q.kids[o[1]].get(fn.lower(),[])];ks=[k for k in ks if k.cls=='Function']
            if not ks:er['nofunc']+=1;continue
            f=ks[0]
            try:
                c,sz=final(body(o,b,f.locals,f.ret),oi,ni)
                if c==f.code and sz==f.size:ok+=1
                else:
                    bad+=1;er['mismatch']+=1;ex.append((nm,fn))
                    if want:
                        i=next((i for i,(x,y) in enumerate(zip(c,f.code)) if x!=y),-1);print(nm,fn,i,sz,f.size,'\n  got ',c[max(0,i-20):i+20].hex(' '),'\n  want',f.code[max(0,i-20):i+20].hex(' '))
            except Exception as e:
                bad+=1;er[type(e).__name__+' '+str(e)[:50]]+=1
                if want:print(nm,fn,type(e).__name__,e)
    print('exact',ok,'other',bad);print(er.most_common(25));print(ex[:60:3])
