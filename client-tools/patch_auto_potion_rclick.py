"""Right click turns a potion on or off and OK saves the percentages. Patches AutoPotionWnd in a current Interface.u
that still has the left click version (copy upk, upk_w, uc, val and xd to /tmp/b). Output: /tmp/b/out/Interface.u."""
import sys;sys.path.insert(0,'/tmp/b')
import os,struct,upk
from val import *
from upk_w import wci
cls=CL['autopotionwnd']
ti=next(i for i,e in enumerate(q.exp) if e[3]=='ScriptText' and e[2]==cls[1])
src=q.text(ti).replace('\r\n','\n')
def sub(t,o,n):
    assert t.count(o)==1,(o,t.count(o));return t.replace(o,n)
new=sub(src,'function OnClickItem(string strID, int index)','function OnRClickItem(string strID, int index)')
new=sub(new,'''			ConfigWnd.HideWindow();
			SendLater();
''','''			nPercent[1] = GetSliderCtrlHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionSlider1").GetCurrentTick();
			nPercent[2] = GetSliderCtrlHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionSlider2").GetCurrentTick();
			nPercent[3] = GetSliderCtrlHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionSlider3").GetCurrentTick();
			ConfigWnd.HideWindow();
			SaveSettings();
			SendSettings();
''')
a=new.index('	if (nPercent[nType] == iCurrentTick)');b=new.index('function ShowPercents()')
new=new[:a]+'	GetTextBoxHandle("AutoPotionWnd.AutoPotionConfigWnd.PotionValue" $ String(nType)).SetText("< " $ String(iCurrentTick) $ "%");\n}\n\n'+new[b:]
open('/tmp/b/new.uc','w').write(new)

consts={m[1].lower():m[2].strip() for m in re.finditer(r'^const\s+(\w+)\s*=\s*([^;]+);',new,re.M)}
of_=uc.find
def f2(c,n,k):
    if n.lower() in consts and k('Const'):
        r=F();r.val=consts[n.lower()];return r
    return of_(c,n,k)
uc.find=f2
dd=bytearray(q.d);moved={};ren={}
def put(i,data): moved[i]=(len(data),len(dd));dd.extend(data)
changed=[]
for fn,b in bodies(new):
    old_name='OnClickItem' if fn=='OnRClickItem' else fn
    f=next(k for k in(info(('Interface',k)) for k in q.kids[cls[1]].get(old_name.lower(),[])) if k.cls=='Function')
    c,sz=final(body(cls,b,f.locals,f.ret),oi,ni)
    if c==f.code and fn==old_name:continue
    i=f.o[1]-1;e=q.exp[i];old=q.d[e[6]:e[6]+e[5]]
    n=f.spos-e[6];assert old[n:n+len(f.code)]==f.code
    data=old[:n-4]+struct.pack('<I',sz)+c+old[n+len(f.code):]
    if fn!=old_name:
        s=find(CL['uicommonapi'],fn,lambda c:c=='Function');sup=REV.get(s.o,0) if s else 0
        p=e[6]+1;_,p=q.ci(p);nx,p=q.ci(p);z=p;p+=1;ch,p=q.ci(p);fr,p=q.ci(p);assert q.names[fr]==old_name and q.d[z]==0
        head=b'\0'+wci(sup)+wci(nx)+b'\0'+wci(ch)+wci(ni(fn))
        data=head+data[p-e[6]:];ren[i]=(sup,ni(fn))
    put(i,data);changed.append(fn);print('patched',fn,len(f.code),'->',len(c))
assert sorted(changed)==['OnClickButton','OnModifyCurrentTickSliderCtrl','OnRClickItem'],changed
e=q.exp[ti];old=q.d[e[6]:e[6]+e[5]];_,p=q.ci(e[6]);head=q.d[e[6]:p+8]
l,p2=q.ci(p+8);assert l>0 and p2-e[6]+l==e[5]
t=new.replace('\n','\r\n').encode('cp949')+b'\0'
put(ti,head+wci(len(t))+t)
eo=q.hdr[7];neo=len(dd);p=eo
for i,(c,s,o,_,f,z,of) in enumerate(q.exp):
    _,p=q.ci(p);_,p=q.ci(p);p+=4;n,p=q.ci(p);p+=4;zz,p=q.ci(p);assert zz==z
    if z:_,p=q.ci(p)
    z,of=moved.get(i,(z,of))
    if i in ren:s,n=ren[i]
    dd+=wci(c)+wci(s)+struct.pack('<i',o)+wci(n)+struct.pack('<I',f)+wci(z)+(wci(of) if z else b'')
struct.pack_into('<I',dd,24,neo)
os.makedirs('/tmp/b/out',exist_ok=True)
open('/tmp/b/out/Interface.u','wb').write(open(upk.D+'Interface.u','rb').read()[:28]+bytes(x^0xAC for x in dd))
A=q;upk.D='/tmp/b/out/';B=upk.P('Interface.u')
assert A.names==B.names and A.imp==B.imp and len(A.exp)==len(B.exp)
print('changed exports',[(A.exp[i][3],B.exp[i][3]) for i in range(len(A.exp)) if A.exp[i]!=B.exp[i]])
