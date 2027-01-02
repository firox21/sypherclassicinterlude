import sys;sys.path.insert(0,'/tmp')
import re,struct,os
s=open('/tmp/panels/build_panels_x.py').read()
# the helpers of the panel build: record reading and copying
exec(s[:s.index("SW=d.index(")].replace(r"|\x13ShortcutItemWindow\0')",r"|\x13ShortcutItemWindow\0|\x08ListCtrl\0|\x09ListCtrl\0|\x07EditBox\0|\x08EditBox\0')"))
SW=d.index(S('AutoShotItemWnd')+S('undefined')+b'\xff'*12+b'\0')
EL=d.index(S('UIEasyLoginWnd')+S('undefined'))
auto=(SW,d.index(S('Texture')+S('EffectSlot1_hor_AniTex'),SW))
easy=(EL,d.index(S('Texture')+S('ListBG1'),EL))
R=dict(bg=rec('Texture','ListBG1',EL),lst=rec('ListCtrl','idList',EL),btn=rec('Button','loginButton',EL),
 edit=rec('EditBox','pwEditBox',EL),txt=rec('TextBox','idTxt',EL),chk=rec('CheckBox','HSVAdjustCheckBox'))
W='SavedLoginWnd';TL=(1,1)
def ints(*v):return I(*v)
def bg(n,x,y,w,h):return make(R['bg'],n,W,(w,h),TL,(x,y))
def lst():
    old=I(4)+I(6059,164,1,1,0)+I(99999,25,1,1,0)*2+I(-1,0,1,1,0)
    new=I(2)+I(57,108,1,1,0)+I(150,108,1,1,0)     # sysstrings "Description" and "ID"
    return make(R['lst'],'idList',W,(219,262),TL,(12,36),tail=rep((old,new)))
def button(n,par,label,x,y,w,h,base='btn',extra=()):
    return make(R['btn'],n,par,(w,h),TL,(x,y),tail=rep((S('Login'),S(label)),*extra))
def edit(n,y):return make(R['edit'],n,W,(170,20),TL,(344,y))
def text(n,x,y,w):
    return make(R['txt'],n,W,(w,14),TL,(x,y),tail=rep((S('ID:'),S(' '))))
TITLE=b'\x85'+bytes.fromhex('14bc5cb801c8a9c60000')
def check(n,label,y):return make(R['chk'],n,W,(300,14),TL,(256,y),tail=rep((TITLE,S(label))))
kids=[bg('leftBack',8,30,227,313),bg('rightBack',242,30,338,313),lst(),
 button('loginBtn',W,'Login',20,308,94,26),button('managerBtn',W,'Manager',130,308,94,26),
 text('lblDesc',264,44,76),text('lblID',264,74,76),text('lblPass',264,104,76),
 edit('descBox',40),edit('idBox',70),edit('pwBox',100),
 button('addBtn',W,'Add as new',256,137,94,26),button('saveBtn',W,'Save',366,137,94,26),button('delBtn',W,'Delete',476,137,94,26)]
kids+=[text(f'note{i+1}',254,y,322) for i,y in enumerate((182,197,212,227,247))]
kids+=[check('chkStreamer','Hide account name (Streamer mode)',297),check('chkShow','Show this window when on login screen',317)]
# main window: the frame of the client's own developer login window
def main():
    h,p=head(EL,False);assert h['sup']=='undefined'
    t=d[p:easy[1]]
    old=S('UIEasyLoginWnd')+S('LoginState');assert t.count(old)==1
    t=t.replace(old,S(W)+S('LoginState'))[:-4]+I(len(kids))
    return (S(W)+S('undefined')+I(1)+h['a'][4:]+S(h['par'])+S(h['u1'])+S(h['u2'])+I(*h['b'])+I(588,351)+I(*h['c'])+S(h['tgt'])+FL(70,110)+t+b''.join(kids))
L='SavedLoginLinkWnd'
# the link: a button without a picture, so it looks like the other links of the login screen
EMPTY=S('L2UI_CT1.EmptyBtn')
link=button('linkBtn',L,'Easy Login Manager   ?',0,0,170,22,extra=((S('L2UI_ct1.Button.Button_DF_Small'),EMPTY),(S('L2UI_ct1.Button.Button_DF_Small_Down'),EMPTY)))
def linkwin():
    o=S('AutoShotItemWnd')+S('GamingState')+I(-1,-1,-1,0,1,-1,-1,-9999,-1,-1,0,-1,-1,0,0);assert d.count(o,*auto)==1
    return make(auto,L,'',(170,22),(9,9),(-7,-66),ontop=True,typ=False,tail=lambda b:b.replace(o,S(L)+S('LoginState')+I(-1,-1,-1,-1,1,-1,-1,-9999,-1,-1,0,-1,-1,0,0))[:-4]+I(1))+link
wins=main()+linkwin()
nw,=struct.unpack_from('<i',d,21708)
out=d[:21708]+I(nw+2)+d[21712:SW]+wins+d[SW:]
open('/tmp/client/out/Interface.xdat','wb').write(out)
print('windows',nw,'->',nw+2,'bytes',len(d),'->',len(out))
