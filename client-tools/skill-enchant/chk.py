import glob,re
from lxml import etree
def num(x):
    try:return float(x)
    except:return None
def ev(tx,k):
    tx=tx.strip()
    if tx.startswith('{'):
        try:return float(eval(tx[1:-1],{'subIndex':k}))
        except Exception:return None
    return num(tx)
hf={s.get('id'):s for f in glob.glob('/tmp/w/hf/L2J_Mobius_CT_2.6_HighFive/dist/game/data/stats/skills/*.xml') for s in etree.parse(f).getroot().findall('skill')}
n=0
for f in sorted(glob.glob('/home/user/sypherclassicinterlude/dist/game/data/stats/skills/*.xml')):
    for s in etree.parse(f).getroot().findall('skill'):
        if not s.get('enchantGroup1'): continue
        L=s.get('toLevel')
        for par in [s,*s.iter('effect')]:
            if par.get('fromSubLevel'): continue
            for tag in {c.tag for c in par if isinstance(c.tag,str)}:
                base=None;subs=[]
                for c in par.findall(tag):
                    if len(c)==0: base=num((c.text or '').strip()) if base is None else base
                    for v in c.findall('value'):
                        if v.get('fromSubLevel'):
                            a,b=int(v.get('fromSubLevel')),int(v.get('toSubLevel')); subs+=[(a,ev(v.text,1)),(b,ev(v.text,b-a+1))]
                        elif v.get('level')==L: base=num(v.text)
                        elif v.get('fromLevel') and int(v.get('fromLevel'))<=int(L)<=int(v.get('toLevel')): base=ev(v.text.replace('index','subIndex'),int(L)-int(v.get('fromLevel'))+1)
                if tag in('magicLevel','effectPoint') or not subs: continue
                bad=[(k,x) for k,x in subs if x is not None and (base is None or base*x<0 or (base and (x/base>2.6 or x/base<.35)) or (base==0 and x))]
                if bad: n+=1; print(s.get('id'),s.get('name'),par.get('name') or '-',tag,'mode',par.findtext('mode'),'base',base,bad[0],bad[-1])
print(n)
