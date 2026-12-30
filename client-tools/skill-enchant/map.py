import glob,collections
from lxml import etree
HF='/tmp/w/hf/L2J_Mobius_CT_2.6_HighFive/dist/game/data'; SV='/home/user/sypherclassicinterlude/dist/game/data'
def load(d): return {s.get('id'):s for f in glob.glob(d+'/stats/skills/*.xml') for s in etree.parse(f).getroot().findall('skill')}
hf=load(HF); sv=load(SV)
def amt(e,L):
    a=e.find('amount')
    if a is None: return None
    if (a.text or '').strip(): return (a.text.strip(),(e.findtext('mode') or 'DIFF').strip())
    v=[x.text for x in a if x.tag=='value' and x.get('level')=='1']
    return (v[0],(e.findtext('mode') or 'DIFF').strip()) if v else None
def num(t):
    try: return abs(float(t[0]))
    except: return None
c=collections.defaultdict(collections.Counter); used=collections.Counter(); stats=collections.Counter()
for i,h in hf.items():
    if not h.get('enchantGroup1'): continue
    for e in h.iter('effect'):
        if e.get('name')=='StatModify':
            st=(e.findtext('stat') or '').strip()
            if e.get('fromSubLevel') or e.findall('.//value[@fromSubLevel]'): stats[st]+=1
    if i not in sv: continue
    for e in h.iter('effect'):
        if e.get('name')=='StatModify' and not e.get('fromSubLevel'):
            st=(e.findtext('stat') or '').strip(); a=amt(e,1)
            if not a or num(a) is None: continue
            for m in sv[i].iter('effect'):
                b=amt(m,1)
                if b and num(b)==num(a) and b[1]==a[1] and not m.get('fromSubLevel'): c[st][m.get('name')]+=1
for st,n in stats.most_common(): print(st,n,c[st].most_common(3))
