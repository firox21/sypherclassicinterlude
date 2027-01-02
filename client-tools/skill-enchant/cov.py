exec(open('/tmp/w/tools/sn.py').read().split('t,r=load')[0])
import glob,xml.etree.ElementTree as ET
t,r=load('SkillName_Classic-eu.dat')
cl=collections.defaultdict(set)
for x in r:
    if x[1]>>16: cl[x[0]].add((x[1]&0xffff,x[1]>>16))
def skills(d):
    o={}
    for f in glob.glob(d+'/stats/skills/*.xml'):
        for s in ET.parse(f).getroot().findall('skill'): o[int(s.get('id'))]=(s,f)
    return o
hf=skills('/tmp/w/hf/L2J_Mobius_CT_2.6_HighFive/dist/game/data'); sv=skills('/home/user/sypherclassicinterlude/dist/game/data')
en={i:s for i,(s,f) in hf.items() if s.get('enchantGroup1')}
print('hf enchantable',len(en))
both=[i for i in en if i in sv]
print('in server',len(both))
prob=collections.defaultdict(list); good=[]
for i in both:
    h=en[i]; s=sv[i][0]
    if h.get('name')!=s.get('name'): prob['name'].append((i,h.get('name'),s.get('name')))
    if h.get('toLevel')!=s.get('toLevel'): prob['level'].append((i,h.get('name'),h.get('toLevel'),s.get('toLevel'))); continue
    L=int(s.get('toLevel'))
    hr={k for k in range(1,9) if h.get('enchantGroup%d'%k)}
    cr={sub//1000 for l,sub in cl.get(i,()) if l==L}
    if hr!=cr: prob['routes'].append((i,h.get('name'),sorted(hr),sorted(cr))); continue
    good.append(i)
print('good',len(good))
for k,v in prob.items(): print(k,len(v),v[:25])
print('client-only',len([i for i in cl if i not in en and i in sv]))
