"""Buff lock, part 1: the two lock icons and their skills (55901 self, 55902 party, clan and alliance; they exist only in the client).
Usage: python3 -I build_dat.py <client folder with the CURRENT files> <output folder>
Changes Skillgrp_Classic.dat, SkillName_Classic-eu.dat, L2GameDataName.dat and adds SysTextures/SypherBuffLock.utx. Run it once."""
import sys,os,struct,zlib
HERE=os.path.dirname(os.path.abspath(__file__));sys.path[:0]=[HERE,os.path.dirname(HERE)]
CL,OUT=sys.argv[1:3]
src=open(os.path.dirname(HERE)+'/build_cloaks_client.py').read()
sys.argv=[sys.argv[0],CL,OUT]
# the readers and writers of the cloak build, without its data
a=src.index('import l2ini');b=src.index("RECIPE_ICON, FRAGMENT_ICON")
pre=src[a:b].replace('from cloaks_data import *\n','').replace("B.PACKAGE = 'SypherCloaks'","B.PACKAGE = 'SypherBuffLock'").replace('import l2ini',"sys.argv=[sys.argv[0],'',CL,OUT]\nimport l2ini",1)
exec(pre)
from art import images
im=images();ICON={k:name('SypherBuffLock.'+k) for k in im}
g=read('Skillgrp_Classic.dat');k=g.index(struct.pack('<HBH',3807,1,0)+b'\x10\0\2');tpl=g[k:k+66]
s=read('SkillName_Classic-eu.dat');n,p=ci(s,0)
for j in range(n):p=skip(s,p);assert u(s,p)==j;p+=4
strings,rows=s[len(wci(n)):p],s[p+4:-13];count=u(s,p);assert len(rows)==44*count and count==u(g,0) and s[-13:]==END and g[-13:]==END
def text(t):
    global strings,n
    strings+=s8(t)+I(n);n+=1;return n-1
add_g=add_s=b''
for i,key,title,desc in((55901,'lock_self','Block Buff - Self','You can receive buffs only from yourself.'),(55902,'lock_friends','Block Buff - Party','You can receive buffs from party, clan and alliance members and yourself.')):
    assert struct.pack('<4I',i,1,0,0xffffffff) not in rows
    add_g+=struct.pack('<HBH',i,1,0)+tpl[5:47]+I(ICON[key])+tpl[51:];add_s+=struct.pack('<4I',i,1,0,0xffffffff)+struct.pack('<7I',text(title),text(desc),1,1,1,1,1)
c2=count+2
write('Skillgrp_Classic.dat',I(c2)+g[4:-13]+add_g+END)
write('SkillName_Classic-eu.dat',wci(n)+strings+I(c2)+rows+add_s+END)
write('L2GameDataName.dat',I(len(N))+pool[4:pool_end]+b''.join(I(2*len(x))+x.encode('utf-16le') for x in N[first:])+END)
os.makedirs(OUT+'/SysTextures',exist_ok=True);open(OUT+'/SysTextures/SypherBuffLock.utx','wb').write(B.package(im))
import multiprocessing
with multiprocessing.get_context('fork').Pool(3) as q:q.map(save,JOBS,1)
print('names',N[first:],'skills',count,'->',c2)
