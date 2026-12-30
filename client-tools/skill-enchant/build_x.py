"""Skill enchant window: Interface.xdat part. No Learn Skill tab, Auto-enchant check box and level box in the enchant drawer."""
import sys;sys.path.insert(0,'/tmp')
import re,struct
s=open('/tmp/panels/build_panels_x.py').read()
exec(s[:s.index("SW=d.index(")].replace(r"|\x13ShortcutItemWindow\0')",r"|\x13ShortcutItemWindow\0|\x08ListCtrl\0|\x09ListCtrl\0|\x07EditBox\0|\x08EditBox\0')"))
W='MagicSkillDrawerWnd'
EL=d.index(S('UIEasyLoginWnd')+S('undefined'))
R=dict(chk=rec('CheckBox','HSVAdjustCheckBox'),edit=rec('EditBox','idEditBox',EL))
TITLE=b'\x85'+bytes.fromhex('14bc5cb801c8a9c60000')
kids=[make(R['chk'],'chkSkillAuto',W,(100,16),(1,1),(253,375),tail=rep((TITLE,S('Auto-enchant')))),
 make(R['edit'],'edSkillTarget',W,(32,20),(1,1),(350,372))]
# tie both to the drawer, like the other controls: an empty name here means a fixed place on the screen
def tie(b,x,y):
    f=struct.pack('<iff',1,x,y);i=b.index(f[:4]+b'\0'+f[4:]);return b[:i+4]+S(W)+b[i+5:]
kids=[tie(kids[0],253,375),tie(kids[1],350,372)]
# always on top = 1, like every other control of the drawer: with 0 they lie behind its background and stay where the drawer was created
def top(b):
    k=S(W)+S('undefined')*2;i=b.index(k)+len(k);assert b[i:i+4]==I(0);return b[:i]+I(1)+b[i+4:]
kids=[top(k) for k in kids]
out=bytearray(d)
# the drawer: 73 children -> 75, the new ones in front of NormalEnchant
o=d.index(S(W)+S('undefined'));a=d.index(S('CheckBox')+S('NormalEnchant'),o)
c=d.index(S('TextBox')+S('ResearchGuideDesc'),o)-4;assert struct.unpack_from('<i',d,c)[0]==73
# the tab: 3 pages -> 2
t=d.index(S('Tab')+S('TabCtrl')+S('undefined')+b'\xff'*12+S('MagicSkillWnd'));e=d.index(S('SkillTrain'),t)
page=I(2369)+S('undefined')+I(0,0);p0=e-len(page);assert d[p0:e]==page
p1=d.index(S('Texture')+S('Texgroupbox'),e)
k=d.index(I(3,120),t);assert k-t<200
P2=d[p0-0:p1]
edits=[(c,4,I(75)),(a,0,b''.join(kids)),(k,4,I(2)),(p0,p1-p0,b'')]
for pos,n,new in sorted(edits,reverse=True):out[pos:pos+n]=new
open('/tmp/client/out/Interface.xdat','wb').write(bytes(out));print(len(d),'->',len(out),'page',P2)
