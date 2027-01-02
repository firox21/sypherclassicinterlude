import sys,struct
sys.path.insert(0,'/tmp/w/tools')
import upk
for src,f,out in [('/mnt/user-data/uploads/Classic_Interlude_Client_NA-110/system/','Interface.u','/tmp/w/src_cl')]:
    upk.D=src
    try:
        p=upk.P(f)
    except Exception as e:
        print(src,repr(e), open(src+f,'rb').read(40)); continue
    names={}
    for i,e in enumerate(p.exp):
        if p.cls(e)=='TextBuffer':
            open(out+'/'+p.nm(e[2])+'.uc','w').write(p.text(i)); names[p.nm(e[2])]=1
    print(out,len(names),p.hdr)
