import sys, struct, zlib
sys.dont_write_bytecode=True; sys.path.insert(0,'/mnt/project-files/client-tools')
import l2ini
src,out=sys.argv[1:3]
ALIASES=[('i','invite'),('l','leave'),('t','target'),('tr','trade'),('d','dismiss'),('cpl','changepartyleader'),('ci','channelinvite'),('ck','channelkick'),('cl','channelleave'),('e','evaluate'),('os','olympiadstat'),('pi','partyinfo'),('ai','allyinfo'),('us','useskill'),('usf','useskillforce')]
b=open(src,'rb').read(); t=l2ini.dec(b,'l2encdec'); END=b'\x0cSafePackage\0'; assert t.endswith(END)
def parse(t):
    p=4; r=[]
    for _ in range(struct.unpack_from('<I',t)[0]):
        i,a=struct.unpack_from('<II',t,p); l=t[p+8]; assert l<64; r.append((i,a,t[p+9:p+8+l].decode())); p+=9+l
    assert p==len(t)-len(END); return r
rec=parse(t); byname={n.lower():a for i,a,n in rec}; nid=max(i for i,_,_ in rec if i<1000)+1; add=b''
for k,(s,full) in enumerate(ALIASES):
    assert s not in byname, s
    add+=struct.pack('<II',nid+k,byname[full])+bytes([len(s)+1])+s.encode()+b'\0'
new=struct.pack('<I',len(rec)+len(ALIASES))+t[4:-len(END)]+add+END
e=l2ini.enc(new,b''); tail=bytearray(b[len(b)-(len(b)-28)%128:]); print('tail',len(tail),tail.hex())
assert len(tail)==20
if tail!=b'\0'*19+b'd':
    old=zlib.crc32(b[:-20]); f='<I' if tail[12:16]==struct.pack('<I',old) else '>I'; assert tail[12:16]==struct.pack(f,old); tail[12:16]=struct.pack(f,zlib.crc32(e))
open(out,'wb').write(e+tail)
r2=parse(l2ini.dec(e+tail,'l2encdec')); assert r2[:len(rec)]==rec
for s,a,n in r2[len(rec):]: print(s,a,n)
