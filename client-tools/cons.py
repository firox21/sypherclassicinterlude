import sys;sys.path.insert(0,'/tmp')
import val,re
from val import *
pats={'arrlen0':r'\w+\.Length\s*=\s*0;','cast':r'\bint\(Right\(','scriptcast':r'\w+Wnd\(\s*GetScript\(','arr0':r'= \w+\[0\];','staticarr[i]=':r'\w+\[\w+\] = \d','GameState':'GetGameStateName','Mid':r'\bMid\(','showwin':r'IsShowWindow\(\)','boolfalse':r'== false','slider':r'SetCurrentTick\(','anchor':r'\.SetAnchor\(','clearanch':r'\.ClearAnchor\(\)','killt':r'\.KillTimer\(','&&!=':r'&& Left|!= "'}
hit={k:0 for k in pats}
for cn,o in list(CL.items()):
    if o[0]!='Interface':continue
    try:src=open(f'/tmp/src/Interface/{info(o).name}.uc').read()
    except OSError:continue
    for fn,b in bodies(src):
        w=[k for k,p in pats.items() if re.search(p,b)]
        if not w:continue
        ks=[k for k in(info(('Interface',k)) for k in q.kids[o[1]].get(fn.lower(),[])) if k.cls=='Function']
        if not ks:continue
        try:
            c,s=final(body(o,b,ks[0].locals,ks[0].ret),oi,ni)
            if c==ks[0].code and s==ks[0].size:
                for k in w:hit[k]+=1
        except Exception:pass
print(hit)
