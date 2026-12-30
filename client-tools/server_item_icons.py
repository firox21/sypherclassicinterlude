"""Points the server's items to the icons the client shows: <repo> <built client folder>"""
import sys,re,glob,json
sys.argv=[sys.argv[0],sys.argv[1],sys.argv[2],'/tmp/w/none']
sys.path.insert(0,__import__('os').path.dirname(__import__('os').path.abspath(__file__)));import build_item_icons as b
pool=b.read('L2GameDataName.dat');p=4;N=[]
for _ in range(b.u(pool,0)):n=b.u(pool,p);N.append(pool[p+4:p+4+n].decode('utf-16le'));p+=4+n
g=b.read('EtcItemgrp_Classic.dat')
want={i:N[b.u(g,q)] for i,q in b.records(g).items() if N[b.u(g,q)].startswith('SypherIcons.')}
done=set();files=[]
for f in sorted(glob.glob(b.REPO+'/dist/game/data/stats/items/**/*.xml',recursive=True)):
    s=open(f,'rb').read().decode('utf-8')
    def item(m):
        i=int(m[1])
        if i not in want:return m[0]
        t,n=re.subn(r'(<set name="icon" val=")[^"]*(")',lambda k:k[1]+want[i]+k[2],m[0]);assert n==1,(i,n);assert i not in done;done.add(i);return t
    t=re.sub(r'<item id="(\d+)".*?</item>',item,s,flags=re.S)
    if t!=s:open(f,'wb').write(t.encode('utf-8'));files.append(f.split('/items/')[1])
assert done==set(want);print(len(done),'items',len(files),'files')
