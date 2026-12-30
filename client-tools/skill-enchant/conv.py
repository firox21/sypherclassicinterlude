"""Puts the High Five skill enchant data (L2J Mobius CT 2.6, subLevels 101-830) into the server skills (subLevels 1001-8030)."""
exec(open('/tmp/w/tools/sn.py').read().split('t,r=load')[0])
import glob,copy,re,statmap
from lxml import etree
EQUIV={'Stun':('BlockActions',),'Paralyze':('BlockActions',),'MagicalDamage':('MagicalDamageRange',),'PhysicalDamage':('PhysicalAttack','PhysicalSoulDamage'),'ImmobileBuff':('BlockMove',),'ManaHeal':('Mp',),'CpHeal':('Cp',),'RunAway':('Fear',),'DamOverTime':('HealOverTime',)}
HF='/tmp/w/hf/L2J_Mobius_CT_2.6_HighFive/dist/game/data'; SV='/home/user/sypherclassicinterlude/dist/game/data'
t,r=load('SkillName_Classic-eu.dat')
cl=collections.defaultdict(set)
for x in r:
    if x[1]>>16: cl[(x[0],x[1]&0xffff)].add((x[1]>>16)//1000)
hf={}
for f in glob.glob(HF+'/stats/skills/*.xml'):
    for s in etree.parse(f).getroot().findall('skill'): hf[s.get('id')]=s
def sub(v): v=int(v); return str((v//100)*1000+v%100)
def ranged(e): return e.get('fromSubLevel') is not None or e.get('subLevel') is not None
def conv(e):
    e=copy.deepcopy(e)
    for x in [e,*e.iter('*')]:
        if x.get('subLevel'): x.set('fromSubLevel',x.get('subLevel')); x.set('toSubLevel',x.get('subLevel')); del x.attrib['subLevel']
        for a in ('fromSubLevel','toSubLevel'):
            if x.get(a) and int(x.get(a))<1000: x.set(a,sub(x.get(a)))
    return e
def vals(p): return [v for v in p if v.tag=='value' and v.get('fromSubLevel')]
def stat(e): return (e.get('name'),(e.findtext('attribute') or '').strip() if 'Attribute' in str(e.get('name')) else '',(e.findtext('magicType') or '').strip() if e.get('name')=='MagicMpCost' else '')
def holders(e): return [c for c in e if c.tag in ('effects','selfEffects','startEffects','endEffects','pvpEffects','pveEffects','channelingEffects','passiveEffects','conditions','targetConditions','passiveConditions')]
log=collections.Counter(); done=[]; odd={}
NODMG=('DamOverTime','HealOverTime','ManaDamOverTime','SilentMove','Fear','Mp','Cp','Hp')
def ev(tx,k,idx=1):
    tx=tx.strip()
    if tx.startswith('{'):
        if not re.fullmatch(r'[-+*/(). 0-9a-zA-Z]+',tx[1:-1]) or 'base' in tx: return None
        return float(eval(tx[1:-1],{'subIndex':k,'index':idx}))
    try: return float(tx)
    except ValueError: return None
def base_of(par,tag,L):
    'value of a parameter at the top level without enchant'
    if par is None: return None
    r=None
    for c in par.findall(tag):
        if len(c)==0 and r is None: r=ev(c.text or '',1)
        for v in c.findall('value'):
            if v.get('fromSubLevel') or v.get('subLevel'): continue
            if v.get('level')==str(L): r=ev(v.text,1)
            elif v.get('fromLevel') and int(v.get('fromLevel'))<=L<=int(v.get('toLevel')): r=ev(v.text,1,L-int(v.get('fromLevel'))+1)
    return r
def fmt(y): y=round(y,3); return str(int(y)) if y==int(y) else ('%.3f'%y).rstrip('0')
resc={}
def rescale(sk,tag,values,hb,ob,L,neg=False,dot=False):
    'our +0 value differs from the High Five one: keep the size of the enchant bonus, on top of our value'
    out=[conv(v) for v in values]
    if neg:
        hb=None if hb is None else -hb
    same=hb is None or ob is None or hb==ob or tag in('magicLevel','effectPoint','npcId','skillId','skillLevel','abnormalLevel','consumeItemId','consumeItemCount','ticks')
    if same and not neg: return out
    new=[]
    for v in out:
        a,b=int(v.get('fromSubLevel')),int(v.get('toSubLevel'))
        for x in range(a,b+1):
            y=ev(v.text or '',x-a+1)
            if y is None: return out
            if neg: y=-y
            if not same: 
                if (tag=='amount' and not (hb<0 and ob<0)) or hb==0 or ob==0: y=ob+(y-hb)
                else: y=ob*y/hb
                if tag in('abnormalTime','reuseDelay','hitTime','coolTime','mpConsume','mpInitialConsume','power','hpConsume','activateRate','chance','fullLethal','halfLethal','SHOCK','effectRange','castRange','affectRange'): y=round(y)
            if dot: y=max(y,ob)
            w=etree.Element('value',fromLevel=str(L),toLevel=str(L),fromSubLevel=str(x),toSubLevel=str(x)); w.text=fmt(y); new.append(w)
    # join neighbours with the same value
    j=[]
    for w in new:
        if j and j[-1].text==w.text and int(j[-1].get('toSubLevel'))+1==int(w.get('fromSubLevel')): j[-1].set('toSubLevel',w.get('toSubLevel'))
        else: j.append(w)
    if not same: resc[(sk.get('id'),sk.get('name'),tag)]=(hb,ob,new[0].text,new[-1].text)
    return j
def add_param(dst,name,values,plain_base=True):
    p=etree.SubElement(dst,name)
    for v in values: p.append(conv(v))
def merge(s,h):
    L=int(s.get('toLevel'))
    # drop what was there for subLevels
    for x in list(s.iter('*')):
        if x is not s and ranged(x): 
            par=x.getparent(); par.remove(x)
            if par.tag!='skill' and len(par)==0 and not (par.text or '').strip() and par.tag not in ('effects','effect','selfEffects'): par.getparent().remove(par)
    # skill wide power is meant for the damage/heal effects, not for damage over time
    skip={'effects','selfEffects','startEffects','endEffects','pvpEffects','pveEffects','channelingEffects','passiveEffects','conditions','targetConditions','passiveConditions'}
    own_eff=[e for hd in holders(s) for e in hd if e.tag=='effect']
    for p in h:
        if not isinstance(p.tag,str) or p.tag in skip or not vals(p): continue
        inner=[e for e in own_eff if e.find(p.tag) is not None and not (p.tag=='power' and e.get('name') in NODMG)]; hb=base_of(h,p.tag,L)
        if s.find(p.tag) is None and inner:
            for e in inner: add_param(e,p.tag,rescale(s,p.tag,vals(p),hb,base_of(e,p.tag,L),L))
            log['param->effect '+p.tag]+=1
        else:
            add_param(s,p.tag,rescale(s,p.tag,vals(p),hb,base_of(s,p.tag,L),L)); log['skill param '+p.tag]+=1
    for hd in holders(h):
        mine=s.find(hd.tag)
        for e in hd:
            if not isinstance(e.tag,str): continue
            if ranged(e):
                same=None
                if mine is not None:
                    same=next((m for m in mine if m.tag==e.tag and not ranged(m) and stat(m)==stat(e)),None)
                if same is None and mine is not None: same=next((m for m in mine if m.get('name')==e.get('name') and not ranged(m) and (stat(m)[1]=='' and stat(m)[2]=='')),None)
                base_names={stat(b) for b in hd if isinstance(b.tag,str) and not ranged(b)}
                if same is None and stat(e) in base_names and mine is not None:
                    names=EQUIV.get(e.get('name'),())
                    same=next((m for m in mine if m.get('name') in names and not ranged(m)),None)
                    if same is None: log['HF base effect we lack %s %s %s'%(s.get('id'),s.get('name'),e.get('name'))]+=1; continue
                    log['equivalent %s->%s'%(e.get('name'),same.get('name'))]+=1
                if same is None:
                    if mine is None: mine=etree.SubElement(s,hd.tag)
                    mine.append(conv(e)); log['new '+hd.tag+' '+str(e.get('name'))]+=1
                    if e.get('name')!='StatModify': odd[(s.get('id'),s.get('name'),e.get('name'))]=[m.get('name') for m in mine if not ranged(m)]
                    continue
                c=conv(e); fr,to=c.get('fromSubLevel'),c.get('toSubLevel')
                hbe=next((b for b in hd if isinstance(b.tag,str) and not ranged(b) and stat(b)==stat(e) and int(b.get('fromLevel') or 1)<=L<=int(b.get('toLevel') or 999)),None)
                neg=e.get('name')=='DamOverTime' and same.get('name')=='HealOverTime'
                for p in c:
                    if not isinstance(p.tag,str) or p.tag in ('stat','attribute','magicType'): continue
                    if vals(p): add_param(same,p.tag,rescale(s,p.tag,vals(p),base_of(hbe,p.tag,L),base_of(same,p.tag,L),L,neg and p.tag=='power',e.get('name')=='DamOverTime' and same.get('name')=='DamOverTime' and p.tag=='power'))
                    elif hbe is not None and (len(hbe.findall(p.tag))==1 and (hbe.findtext(p.tag) or '').strip()==p.text.strip() if p.text and base_of(hbe,p.tag,L) is None else base_of(hbe,p.tag,L)==ev(p.text or '',1)): continue
                    elif len(p)==0 and (p.text or '').strip():
                        own=same.find(p.tag)
                        if own is None or (own.text or '').strip()!=p.text.strip():
                            v=etree.Element('value',fromLevel=str(L),toLevel=str(L),fromSubLevel=fr,toSubLevel=to); v.text=p.text.strip(); add_param(same,p.tag,[v])
            else:
                rv=[p for p in e if isinstance(p.tag,str) and vals(p)]
                if not rv: continue
                if mine is None: log['no holder '+hd.tag]+=1; continue
                same=next((m for m in mine if m.tag==e.tag and m.get('name')==e.get('name') and stat(m)==stat(e)),None) or next((m for m in mine if m.get('name') in EQUIV.get(e.get('name'),()) and not ranged(m)),None)
                if same is None: log['missing effect %s %s'%(s.get('id'),e.get('name'))]+=1; continue
                for p in rv: add_param(same,p.tag,rescale(s,p.tag,vals(p),base_of(e,p.tag,L),base_of(same,p.tag,L),L,p.tag=='power' and e.get('name')=='DamOverTime' and same.get('name')=='HealOverTime')); log['effect param']+=1
GS={'1':30,'2':30,'5':15,'6':15}
def fill(s,routes):
    # High Five data has holes (a level without its value would fall back to +0): put the values between the neighbours in
    for par in [s,*s.iter('effect')]:
        tags={c.tag for c in par if isinstance(c.tag,str) and vals(c)}
        for tag in tags:
            got=collections.defaultdict(dict); dst=None
            for c in par.findall(tag):
                for v in vals(c):
                    dst=c; a,b=int(v.get('fromSubLevel')),int(v.get('toSubLevel'))
                    for x in range(a,b+1): got[a//1000][x%1000]=ev(v.text or '',x-a+1)
            for rt,g in got.items():
                if any(x is None for x in g.values()): continue
                top=GS[routes[rt]] if rt in routes else 0; ks=sorted(g)
                for k in range(ks[0]+1,top+1):
                    if k in g: continue
                    lo=max(x for x in ks if x<k); hi=[x for x in ks if x>k]
                    y=g[lo]+(g[hi[0]]-g[lo])*(k-lo)/(hi[0]-lo) if hi else g[lo]
                    if all(x==int(x) for x in g.values()): y=round(y)
                    y=round(y,3); L=s.get('toLevel')
                    v=etree.SubElement(dst,'value',fromLevel=L,toLevel=L,fromSubLevel=str(rt*1000+k),toSubLevel=str(rt*1000+k)); v.text='%g'%y if y<1e5 else str(int(y))
                    holes[(s.get('id'),tag,rt)]+=1
holes=collections.Counter()
for f in sorted(glob.glob(SV+'/stats/skills/*.xml')):
    raw=open(f,'rb').read(); tree=etree.fromstring(raw); changed=False
    for s in tree.findall('skill'):
        h=hf.get(s.get('id'))
        if h is None or not h.get('enchantGroup1') or h.get('toLevel')!=s.get('toLevel'): continue
        routes={k:h.get('enchantGroup%d'%k) for k in range(1,9) if h.get('enchantGroup%d'%k)}
        if set(routes)!=cl.get((int(s.get('id')),int(s.get('toLevel'))),set()): continue
        h=statmap.translate(copy.deepcopy(h),log)
        if s.get('id')=='193' and base_of(s.find('effects/effect'),'amount',7) is None: x=etree.SubElement(s.find('effects/effect/amount'),'value',level='7'); x.text='406'
        if s.get('id')=='508':
            for v in h.iter('value'):
                if v.text=='147': v.text='1477'
        merge(s,h)
        for e in s.iter('effect'):
            if e.get('name')!='SummonCubic': continue
            for t in ('cubicDelay','cubicDuration','cubicMaxCount','cubicSkillChance'):
                for x in e.findall(t): e.remove(x)
            hb=base_of(next(b for b in h.iter('effect') if b.get('name')=='SummonCubic' and not ranged(b)),'cubicPower',int(s.get('toLevel')))
            for x in e.findall('cubicPower'):
                if not hb: e.remove(x); print('cubic without base',s.get('id')); continue
                x.tag='powerRate'
                for v in x: v.text=fmt(ev(v.text,1)/hb) if not v.text.startswith('{') else '{('+v.text[1:-1]+') / '+fmt(hb)+'}'
        fill(s,routes); changed=True
        for e in s.iter('effect'):
            if e.get('name')=='DamOverTime' and e.find('ticks') is None: etree.SubElement(e,'ticks').text='5'
        for k,g in routes.items(): s.set('enchantGroup%d'%k,g)
        done.append(int(s.get('id')))
    if changed:
        etree.indent(tree,space='\t')
        head=raw[:raw.index(b'<list')]
        out=head.replace(b'\r\n',b'\n')+etree.tostring(tree,encoding='UTF-8')+b'\n'
        open(f,'wb').write(out.replace(b'\n',b'\r\n') if b'\r\n' in raw else out)
print(len(done))
for k,v in sorted(log.items()): print(v,k)
for k,v in odd.items(): print(k,v)
for k,v in resc.items(): print('RESCALE',*k,*v)
print('holes',len(holes),sum(holes.values()),list(holes.items())[:40])
