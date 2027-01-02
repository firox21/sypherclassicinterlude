import sys;sys.path.insert(0,'/tmp')
from xd import d
import struct,re
I=lambda v:struct.pack('<i',v);FL=lambda v:struct.pack('<f',v)
S=lambda s:b'\0' if s=='' else bytes([len(s)+1])+s.encode()+b'\0'
def rs(p):
    n=d[p];
    if n==0:return '',p+1
    return d[p+1:p+n].decode(),p+n+1
TYPES=[b'Texture',b'Window',b'ItemWindow',b'Button',b'TextBox',b'SliderCtrl',b'CheckBox']
def head(p,typ=True):
    """parses a record header at p; returns fields and offset of the tail"""
    r={}
    if typ:r['t'],p=rs(p)
    r['n'],p=rs(p);r['sup'],p=rs(p);r['a']=d[p:p+12];p+=12;r['par'],p=rs(p);r['u1'],p=rs(p);r['u2'],p=rs(p)
    r['b']=struct.unpack_from('<5i',d,p);p+=20;r['wh']=struct.unpack_from('<2i',d,p);p+=8
    r['c']=struct.unpack_from('<3i',d,p);p+=12;r['tgt'],p=rs(p);r['xy']=struct.unpack_from('<2f',d,p);p+=8
    return r,p
def make(p,end,name,par,wh,anc,tgt,xy,typ=True,hidden=None,tail=lambda b:b):
    r,q=head(p,typ)
    a=r['a'] if hidden is None else I(1 if hidden else -1)+r['a'][4:]
    assert r['sup']=='undefined' and r['c'][0]==1,r
    return (S(r['t']) if typ else b'')+S(name)+S(r['sup'])+a+S(par)+S(r['u1'])+S(r['u2'])+struct.pack('<5i',*r['b'])+I(wh[0])+I(wh[1])+I(1)+I(anc[0])+I(anc[1])+S(tgt)+FL(xy[0])+FL(xy[1])+tail(d[q:end])
def at(t,n,start=0):
    k=S(t)+S(n);i=d.find(k,start);assert i>0,(t,n);return i
def rng(t,n,nextt,nextn,start=0):
    a=at(t,n,start);b=at(nextt,nextn,a);return a,b
SW=127309
panel=rng('Texture','Panel_WeaponWarrior_horTexture','Texture','Panel_WeaponMagic_horTexture',SW)
print('panel',panel)
a=at('ItemWindow','ShotItemSlot1',SW)
m=re.compile(rb'\x08Texture\0|\x0bItemWindow\0|\x07Window\0|\x07Button\0').search(d,a+12);slot=(a,m.start())
cnt=rng('Texture','counter1_slot1_texture','Texture','counter10_slot1_texture',SW)
gear=rng('Button','EditorSetting_Btn','TextBox','privateShopTitle_Txt')
okb=rng('Button','Place_Button','Button','Close_Button')
txt=(333328,333548)
sli=rng('SliderCtrl','sliderSetTime','CheckBox','checkBoxSetTime')
sub=rng('Window','AutoShotItemSubWnd','Texture','BG_Texture_SubWnd',SW)
bg=rng('Texture','BG_Texture_SubWnd','Texture','ArrowHor_Texture_SubWnd',SW)
top=(SW,d.find(S('Texture')+S('EffectSlot1_hor_AniTex'),SW))
for k,v in dict(slot=slot,cnt=cnt,gear=gear,okb=okb,txt=txt,sli=sli,sub=sub,bg=bg,top=top).items():print(k,v,v[1]-v[0],head(v[0],k!='top')[0]['n'])
def rep(o,n,c=1):
    def f(b):
        assert b.count(o)==c,(o,b.count(o));return b.replace(o,n)
    return f
def count(n):
    def f(b):return b[:-4]+I(n)
    return f
M='AutoPotionWnd';G='AutoPotionConfigWnd'
W,H=250,206
kids=[]
xs={1:131,2:161,3:191}      # CP, MP, HP from left to right like the reference is mapped in ORDER
ORDER=[1,3,2]
for k,t in enumerate(ORDER):
    x=133+k*30
    kids.append(make(*panel,f'PotionPanel{t}',M,(28,28),(1,1),'',(x,H-28)))
for t in(1,2,3):kids.append(make(*slot,f'PotionSlot{t}',M,(26,26),(1,1),f'PotionPanel{t}',(1,1)))
for t in(1,2,3):
    for n in(1,2,3):
        if n==1:kids.append(make(*cnt,f'PotionCount{t}_1',M,(9,12),(7,9),f'PotionSlot{t}',(-10,-1),hidden=True))
        else:kids.append(make(*cnt,f'PotionCount{t}_{n}',M,(9,12),(3,1),f'PotionCount{t}_{n-1}',(2,0),hidden=True))
def tip(b):
    o=S('Text')+I(2331);assert b.count(o)==1;return b.replace(o,S('Text')+I(-9999))
kids.append(make(*gear,'PotionConfigButton',M,(15,15),(1,1),'',(226,H-22),hidden=False,tail=tip))
CW,CH=240,166
c=[make(*bg,'PotionConfigBack',G,(CW,CH),(1,1),'',(0,0))]
c.append(make(*txt,'PotionTitle',G,(210,14),(1,1),'',(14,12)))
for t in(1,2,3):
    y=40+(t-1)*28
    c.append(make(*txt,f'PotionLabel{t}',G,(66,14),(1,1),'',(12,y)))
    c.append(make(*sli,f'PotionSlider{t}',G,(118,19),(1,1),'',(78,y-2),tail=rep(I(240)+I(128)+I(12)+I(18),I(101)+I(104)+I(12)+I(18))))
    c.append(make(*txt,f'PotionValue{t}',G,(42,14),(1,1),'',(200,y)))
c.append(make(*okb,'PotionOkButton',G,(84,27),(8,8),'',(0,-10)))
kids.append(make(*sub,G,M,(CW,CH),(1,1),'',(0,4),hidden=True,tail=count(len(c)))+b''.join(c))
def toptail(b):
    o=S('AutoShotItemWnd')+S('GamingState');assert b.count(o)==1
    return count(len(kids))(b.replace(o,S(M)+S('GamingState')))
if __name__=='__main__':
    w=make(*top,M,'undefined' if head(SW,False)[0]['par']=='undefined' else head(SW,False)[0]['par'],(W,H),(7,7),'',(619,-205),typ=False,tail=toptail)
    w+=b''.join(kids)
    n,=struct.unpack_from('<i',d,21708);assert n==329
    o=d[:21708]+I(n+1)+d[21712:SW]+w+d[SW:]
    open('/tmp/client/out/Interface.xdat','wb').write(o)
    assert o[:21708]+I(329)+o[21712:SW]+o[SW+len(w):]==d
    print('added',len(w),'children',len(kids),len(c),'size',len(o))
    import xd;xd.d=o;print(xd.dump(SW,SW+len(w)))
