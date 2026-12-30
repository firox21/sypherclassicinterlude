import glob,sys
from lxml import etree
def load(g):return {s.get('id'):s for f in glob.glob(g) for s in etree.parse(f).getroot().findall('skill')}
import subprocess
A=load('/home/user/sypherclassicinterlude/dist/game/data/stats/skills/*.xml')
B=load('/tmp/w/hf/L2J_Mobius_CT_2.6_HighFive/dist/game/data/stats/skills/*.xml')
if __name__=='__main__':
  for i in sys.argv[1:]:
    for n,D in (('OURS',A),('HF',B)):
        print('=====',n,i,D[i].get('name'),D[i].get('toLevel'))
        for e in D[i].iter('effect'):
            L=D[i].get('toLevel')
            print(' <',dict(e.attrib))
            for c in e:
                if not isinstance(c.tag,str):continue
                vs=[(dict(v.attrib),(v.text or '').strip()) for v in c.findall('value') if v.get('fromSubLevel') or v.get('level')==L or v.get('subLevel') or v.get('fromLevel')]
                print('    ',c.tag,(c.text or '').strip(),*[' '.join(a.values())+'='+t for a,t in vs][:7])
