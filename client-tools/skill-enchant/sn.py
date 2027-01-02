import sys,struct,collections
sys.path.insert(0,'/mnt/project-files/client-tools')
import l2ini
sys.argv=['','','','']
from build_item_icons import ci,u
CL='/mnt/user-data/uploads/Classic_Interlude_Client_NA-110'
def load(fn):
    s=l2ini.dec(open(f'{CL}/system/{fn}','rb').read(),'l2encdec')
    n,q=ci(s,0);texts=[]
    for _ in range(n):
        l,q=ci(s,q);size=l if l>=0 else -2*l
        texts.append(s[q:q+size].decode('latin1' if l>=0 else 'utf-16le').rstrip('\0'));q+=size+4
    cnt=u(s,q);rows=[struct.unpack_from('<11I',s,q+4+44*k) for k in range(cnt)]
    print(fn,n,cnt,len(s)-(q+4+44*cnt))
    return texts,rows
t,r=load('SkillName_Classic-eu.dat')
sub=collections.Counter(x[2] for x in r); print(len(sub), sorted(sub.items())[:5], sorted(sub.items())[-5:])
for x in r:
    if x[0]==1230 and x[1]==28: print(x[:4],[t[i] if i<len(t) else i for i in x[4:]])
lv=[x for x in r if x[1]>1000]; print(len(lv), [x[:4] for x in lv[:10]], collections.Counter(x[1]>>16 for x in r).most_common(5))
for x in r:
    if x[0] in (1230,1401) and (x[7]<len(t) and t[x[7]]): print(x, [t[i] if i<len(t) else i for i in x[4:]]); break
print(sum(1 for x in r if x[7]<len(t) and t[x[7]]), [ (x[:4],[t[i] if i<len(t) else i for i in x[4:]]) for x in r if x[7]<len(t) and t[x[7]]][:5])
t2,r2=load('SkillName-eu.dat')
print(sum(1 for x in r2 if x[1]>100), [ (x[:4],[t2[i] if i<len(t2) else i for i in x[4:]]) for x in r2 if x[0]==1230 and x[1]>100][:3])
