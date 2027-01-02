"""Item panels, part 2: Interface.xdat. Adds the windows of the four classes of build_panels_u.py and the menu button on
the shortcut bar. All records are copies of records that the client already has. Input is the player's current
Interface.xdat (see xd.py); output goes to /tmp/client/out.
"""
import sys;sys.path.insert(0,'/tmp')
import re,struct,os
from xd import d
I=lambda *v:struct.pack('<%di'%len(v),*v)
FL=lambda *v:struct.pack('<%df'%len(v),*v)
S=lambda s:b'\0' if s=='' else bytes([len(s)+1])+s.encode()+b'\0'
KINDS=re.compile(rb'\x08Texture\0|\x07Window\0|\x0bItemWindow\0|\x07Button\0|\x08TextBox\0|\x0bSliderCtrl\0|\x09CheckBox\0|\x13ShortcutItemWindow\0')
def rs(p):
    n=d[p];return('',p+1) if n==0 else(d[p+1:p+n].decode(),p+n+1)
def head(p,typ=True):
    r={}
    if typ:r['t'],p=rs(p)
    r['n'],p=rs(p);r['sup'],p=rs(p);r['a']=d[p:p+12];p+=12;r['par'],p=rs(p);r['u1'],p=rs(p);r['u2'],p=rs(p)
    r['b']=struct.unpack_from('<5i',d,p);p+=20;r['wh']=struct.unpack_from('<2i',d,p);p+=8
    r['c']=struct.unpack_from('<3i',d,p);p+=12;r['tgt'],p=rs(p);r['xy']=struct.unpack_from('<2f',d,p);p+=8
    return r,p
def at(t,n,start=0):
    i=d.find(S(t)+S(n),start);assert i>0,(t,n);return i
def rec(t,n,start=0):
    a=at(t,n,start);return a,KINDS.search(d,a+len(S(t))).start()
def make(r,name,par,wh,anc,xy,tgt='',ontop=False,tail=lambda b:b,typ=True):
    h,p=head(r[0],typ);assert h['sup']=='undefined' and h['c'][0]==1,h
    return(S(h['t']) if typ else b'')+S(name)+S('undefined')+I(1 if ontop else -1)+h['a'][4:]+S(par)+S(h['u1'])+S(h['u2'])+I(*h['b'])+I(*wh)+I(1)+I(*anc)+S(tgt)+FL(*xy)+tail(d[p:r[1]])
def rep(*pairs):
    def f(b):
        for o,n in pairs:assert b.count(o)==1,(o,b.count(o),b);b=b.replace(o,n)
        return b
    return f
count=lambda n:lambda b:b[:-4]+I(n)
TL=(1,1)
TITLE=b'\x85'+bytes.fromhex('14bc5cb801c8a9c60000')  # Korean title of the copied check box
SW=d.index(S('AutoShotItemWnd')+S('undefined')+b'\xff'*12+b'\0')
top=(SW,d.index(S('Texture')+S('EffectSlot1_hor_AniTex'),SW))
R=dict(
 slot=rec('ItemWindow','ShotItemSlot1',SW),box=rec('Texture','bakdrop1',at('Window','ShortcutWndHorizontal')),
 back=rec('Texture','BG_Texture_SubWnd',SW),sub=rec('Window','AutoShotItemSubWnd',SW),gear=rec('Button','EditorSetting_Btn'),
 exp=rec('Button','ExpandButton',at('Window','ShortcutWndHorizontal')),red=rec('Button','ReduceButton',at('Window','ShortcutWndHorizontal')),
 lck=rec('Button','LockBtn',at('Window','ShortcutWndHorizontal')),unl=rec('Button','UnlockBtn',at('Window','ShortcutWndHorizontal')),
 ok=rec('Button','Place_Button'),txt=rec('TextBox','txtSetTime'),sli=rec('SliderCtrl','sliderSetTime'),chk=rec('CheckBox','HSVAdjustCheckBox'),
 cut=rec('ShortcutItemWindow','Shortcut1',at('Window','ShortcutWndHorizontal')))
GEAR=rep((S('Text')+I(2331),S('Text')+I(-9999)))
BOXTEX=S('l2ui_ct1.ItemWindow_DF_SlotBox_2x2')
def tex(name):return rep((BOXTEX,S(name)))
def slot(tip='Inventory'):
    # flags: no select, no drag, button click, reuse time, no scroll, ...
    return rep((I(1,1,-1,-1,1,-1,-1,-1),I(1,-1,-1,1 if tip=='Skill' else -1,1,-1,-1,-1)),(S('Inventory'),S(tip)),(I(24,24),I(32,32)),(I(26,26),I(34,34)))
def box(n,par,x,y):return make(R['box'],n,par,(36,36),TL,(x,y))
def frame(n,par,x,y):return make(R['box'],n,par,(46,46),TL,(x-5,y-5),tail=tex('L2UI_CT1.ShortcutWnd.ShortcutWnd_DF_Select'))
def item(n,par,x,y,tip='Inventory'):return make(R['slot'],n,par,(34,34),TL,(x+1,y+1),tail=slot(tip))
def back(n,par,w,h):return make(R['back'],n,par,(w,h),TL,(0,0))
def text(n,par,x,y,w):return make(R['txt'],n,par,(w,14),TL,(x,y))
def ok(n,par):return make(R['ok'],n,par,(84,27),(8,8),(0,-8))
def slider(n,par,x,y,ticks):return make(R['sli'],n,par,(104,19),TL,(x,y),tail=rep((I(240,128,12,18),I(ticks,0,12,18))))
# after script and state: frame, icon, stuck, hidden, full alpha, save position, save size, resize frame, exit button, frame movable, draggable
HIDE=rep((S('undefined')*4+I(-1,-1,-1,-1,-1,-1,-1,-9999,-1,-1,0),S('undefined')*4+I(-1,-1,-1,1,-1,-1,-1,-9999,-1,-1,1)))
def popback(b):
    # the background belongs to the window itself, a texture on top of it would take the mouse
    o=S('undefined')+I(*[-9999]*5)+S('undefined')*4;assert b.count(o)==1
    return b.replace(o,S('undefined')+I(*[-9999]*5)+S('undefined')+S('L2UI_ct1.Windows.Windows_DF_Drawer_Bg')+S('undefined')*2)
def popup(n,par,w,h,kids):return make(R['sub'],n,par,(w,h),TL,(0,-h),tail=lambda b:count(len(kids))(popback(HIDE(b))))+b''.join(kids)
def barback(b,B,strip):
    if not strip:return b
    assert b.count(B)==1,b;return b.replace(B,S('L2UI_CT1.Windows_DF_Small_Vertical_Bg')+B[len(S('undefined')):])
def window(n,w,h,kids,strip=True):
    B=S('undefined')+S(n)+S('GamingState')
    o=S('AutoShotItemWnd')+S('GamingState')+I(-1,-1,-1,0,1,-1,-1,-9999,-1,-1,0,-1,-1,0,0);assert d.count(o,*top)==1
    return make(top,n,'',(w,h),TL,(300,300),typ=False,tail=lambda b:count(len(kids))(barback(b.replace(o,S(n)+S('GamingState')+(I(1,-1,-1,1,1,-1,-1,-9999,-1,1,1,0,1,-1,0) if strip else I(-1,-1,-1,1,1,-1,-1,-9999,-1,-1,1,-1,-1,0,0))),B,strip)))+b''.join(kids)
def strip(par,p,edit):
    r=[make(R['gear'],p+'SizeBtn',par,(15,15),(7,7),(1,-1),ontop=True,tail=GEAR)]
    # the shortcut bar's own lock: the closed one shows while the panel is locked
    r+=[make(R[k],p+n,par,(15,15),(7,7),(1,-16),ontop=True) for k,n in(('unl','UnlockedBtn'),('lck','LockedBtn'))]
    if edit:r+=[make(R['exp'],p+'EditBtn',par,(14,14),TL,(1,1),ontop=True),make(R['red'],p+'DoneBtn',par,(14,14),TL,(1,1),ontop=True)]
    return r
def size(par,p,rows):
    n=p+'SizeWnd';k=[]
    for i,(t,ticks) in enumerate(rows):
        y=14+i*24;k+=[text(p+t+'Title',n,12,y,46),slider(p+t+'Slider',n,58,y-2,ticks),text(p+t+'Value',n,170,y,24)]
    return popup(n,par,200,60+24*len(rows),k+[ok(p+'SizeOk',n)])
X0,Y0,P=20,5,37
wins=[]
# Set Library
W='SetLibraryWnd';k=[]
k+=[box(f'SetPanel{i}',W,X0+i*P,Y0+5) for i in range(12)]+[frame(f'SetFrame{i}',W,X0+i*P,Y0+5) for i in range(12)]+[item(f'SetSlot{i}',W,X0+i*P,Y0+5) for i in range(12)]
k+=strip(W,'Set',True)
E='SetPartWnd';e=[]
HINT=['icon.armor_t01_u_i00','icon.armor_t01_l_i00','icon.armor_leather_helmet_i00','icon.armor_t01_g_i00','icon.armor_t01_b_i00']
e+=[box(f'SetPartPanel{i}',E,6+i*P,Y0) for i in range(5)]
e+=[make(R['box'],f'SetHint{i}',E,(32,32),TL,(8+i*P,Y0+2),tail=tex(t)) for i,t in enumerate(HINT)]
e+=[item(f'SetPart{i}',E,6+i*P,Y0) for i in range(5)]
k+=[popup(E,W,197,46,e),size(W,'Set',[('Size',12)])]
wins.append((W,window(W,171,56,k)))
# Item Skill
W='ItemSkillWnd';pos=[(X0+i%4*P,Y0+i//4*P) for i in range(12)];k=[]
k+=[box(f'SkillPanel{i}',W,*p) for i,p in enumerate(pos)]+[frame(f'SkillFrame{i}',W,*p) for i,p in enumerate(pos)]+[item(f'SkillSlot{i}',W,*p,'Skill') for i,p in enumerate(pos)]
k+=strip(W,'Skill',True)
E='SkillSetWnd';e=[text('SkillSetTitle',E,12,10,200)]
for i,t in enumerate(['Inventory','Skill','Inventory']):
    y=30+i*39;e+=[box(f'SkillPartPanel{i}',E,12,y),item(f'SkillPart{i}',E,12,y,t),text(f'SkillText{i}',E,56,y+11,326)]
k+=[popup(E,W,390,190,e+[ok('SkillSetClose',E)]),size(W,'Skill',[('Width',4),('Height',3)])]
wins.append((W,window(W,171,83,k)))
# Additional
W='ExtraPanelWnd';pos=[(X0+i%12*P,Y0+i//12*P) for i in range(36)];k=[]
k+=[box(f'ExtraPanel{i}',W,*p) for i,p in enumerate(pos)]+[make(R['cut'],f'ExtraSlot{i}',W,(36,36),TL,p) for i,p in enumerate(pos)]
k+=strip(W,'Extra',False)+[size(W,'Extra',[('Width',12),('Height',3)])]
wins.append((W,window(W,208,83,k)))
# Menu
W='PanelMenuWnd';k=[back('PanelMenuBack',W,160,128),text('PanelMenuTitle',W,12,10,140)]
k+=[make(R['chk'],f'PanelCheck{i}',W,(136,14),TL,(12,30+(i-1)*20),tail=lambda b,t=t:rep((TITLE,S(t)))(b)) for i,t in enumerate(['Set Library Panel','Item Skill Panel','Additional Panel'],1)]
k+=[make(R['ok'],'PanelMenuOk',W,(84,27),(8,8),(0,-8))]
wins.append((W,window(W,160,128,k,False)))
# The bar draws its background over its buttons unless they are always on top, like its own ExpandButton.
# --- write: the new windows go in front of AutoShotItemWnd, the button goes first into both shortcut bars
out=d[:SW]+b''.join(w for _,w in wins)+d[SW:];added=len(out)-len(d)
nw,=struct.unpack_from('<i',d,21708);assert nw==330  # number of windows, 329 before the auto potions window
out=out[:21708]+I(nw+len(wins))+out[21712:]
for bar,xy in(('ShortcutWndHorizontal',(1,29)),('ShortcutWndVertical',(27,1))):
    a=out.index(S('Window')+S(bar)+S('undefined'));f=KINDS.search(out,a+len(S('Window')+S(bar))).start()
    n,=struct.unpack_from('<i',out,f-4);assert n in(37,38),n
    out=out[:f-4]+I(n+1)+make(R['gear'],'PanelMenuBtn',bar,(15,15),TL,xy,ontop=True,tail=GEAR)+out[f:]
os.makedirs('/tmp/client/out',exist_ok=True);open('/tmp/client/out/Interface.xdat','wb').write(out)
print('windows',[(n,len(w)) for n,w in wins],'size',len(d),'->',len(out))
