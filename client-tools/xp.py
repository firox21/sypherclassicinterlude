import re,struct,sys
sys.path.insert(0,'/tmp')
from xd import d,dump
p=4
def s():
    global p
    n=d[p];sh=0
    assert n<0x40,(p,n);r=d[p+1:p+n].decode();p+=n+1;return r
def i():
    global p
    p+=4;return struct.unpack_from('<i',d,p-4)[0]
for k in range(24):
    nm=s();st=s() if d[p]!=0 else (globals().__setitem__('p',p+1) or '')
    ov=i();n=i()
    for j in range(n): i();i();i();c=s();i()
    i()
print(p);cnt=i();print('count',cnt);q=p;print(dump(q,q+700))
sig=struct.pack('<ffff',*[-9999.0]*4)
import collections
# window records: find by header: <str name><str super> -1 -1? ; use Window sig and walk back
tops=[];ch=0;pos=[m.start() for m in re.finditer(re.escape(sig),d)]
print(len(pos), d.count(b'\x07Window\0'))
