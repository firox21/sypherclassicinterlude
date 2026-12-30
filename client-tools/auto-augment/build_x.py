"""Auto augmentation: Interface.xdat part. A stats area, three check boxes and a hint in the Augment window (RefineryWnd).
Input: the player's current Interface.xdat (see xd.py); output /tmp/client/out/Interface.xdat. Uses panels/build_panels_x.py
(copy it beside xd.py as panels_x.py) for the record helpers."""
import sys;sys.path.insert(0,'/tmp/w/tools')
import re,struct
s=open('/tmp/w/tools/panels_x.py').read()
exec(s[:s.index("SW=d.index(")].replace("sys.path.insert(0,'/tmp')","sys.path.insert(0,'/tmp/w/tools')"))
W='RefineryWnd';TL=(1,1)
EL=d.index(S('UIEasyLoginWnd')+S('undefined'))
o=d.index(S(W)+S('undefined')+b'\xff'*12)
end=d.index(S('ReplayListWnd')+S('undefined')+b'\xff'*12,o)
assert S('txtStat1') not in d[o:end]
R=dict(chk=rec('CheckBox','HSVAdjustCheckBox'),txt=rec('TextBox','idTxt',EL))
kids=[make(R['txt'],'txtStat%d'%(i+1),W,(244,16),TL,(12,190+i*18),tail=rep((S('ID:'),S('')))) for i in range(4)]
kids+=[make(R['chk'],n,W,(70,14),TL,(x,278),tail=rep((TITLE,S(t)))) for n,t,x in(('chkActive','Active',16),('chkPassive','Passive',102),('chkChance','Chance',188))]
kids+=[make(R['txt'],n,W,(244,14),TL,(14,y),tail=rep((S('ID:'),S(t)))) for n,t,y in(('txtAutoHint1','Ticked: augments again until that skill',302),('txtAutoHint2','type comes up.',318))]
out=bytearray(d)
def patch(start,old,new,limit=200):
    p=d.index(old,start);assert p-start<limit,(old,p-start);out[p:p+len(new)]=new
patch(o,I(265,257),I(265,381),120)
patch(at('Texture','Groupbox2',o),I(254,37),I(254,86))
patch(at('Progress','RefineryProgress',o),FL(10,210),FL(10,262))
for n,x in(('btnRefine',48),('btnClose',133)):patch(at('Button',n,o),FL(x,224),FL(x,348))
first=at('Window','BackPattern',o);assert struct.unpack_from('<i',d,first-4)[0]==17
out[first-4:first]=I(17+len(kids))
out=bytes(out[:end])+b''.join(kids)+bytes(out[end:])
open('/tmp/client/out/Interface.xdat','wb').write(out)
print('kids',len(kids),len(d),'->',len(out))
