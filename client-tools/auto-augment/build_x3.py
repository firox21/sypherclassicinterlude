"""Third step, run after build_x2.py: smaller top panel and taller stats area in RefineryWnd (window 381 -> 399 high).
In: the player's current Interface.xdat (/tmp/w/cur); out /tmp/client/out."""
import struct
d=open('/tmp/w/cur/Interface.xdat','rb').read();out=bytearray(d)
S=lambda s:bytes([len(s)+1])+s.encode()+b'\0'
I=lambda a,b:struct.pack('<ii',a,b);F=lambda a,b:struct.pack('<ff',a,b)
o=d.index(S('RefineryWnd')+S('undefined')+b'\xff'*12)
def patch(t,n,old,new):
    a=o if t is None else d.index(S(t)+S(n),o);assert a-o<20000,(t,n)
    p=d.index(old,a);assert p-a<200,(n,p-a);out[p:p+8]=new
patch(None,None,I(265,381),I(265,399))
patch('Window','BackPattern',I(246,137),I(246,97))
patch('Texture','Groupbox1',I(254,145),I(254,105))
patch('Texture','Groupbox2',F(5,185),F(5,145));patch('Texture','Groupbox2',I(254,86),I(254,144))
patch('TextBox','txtInstruction',F(14,142),F(14,117));patch('TextBox','txtInstruction',I(238,50),I(238,24))
patch('TextBox','txtGemstoneName',F(13,192),F(13,152))
patch('TextBox','txtGemstoneCount',F(137,192),F(137,152))
for n,x,y,ny in(('ItemDragBox1Wnd',77,60,42),('ItemDragBox2Wnd',157,60,42),('ItemDragBox3Wnd',117,100,80),('ItemDragBoxResultWnd',116,90,66)):
    patch('Window',n,F(x,y),F(x,ny))
for n in('01','02','03'):patch('Window','RefineResultAnimation'+n,F(-1,-88),F(-1,-121))
patch('Window','RefineLoadingAnimation',F(0,-30),F(0,-54))
for i in range(4):patch('TextBox','txtStat%d'%(i+1),F(12,190+i*18),F(12,151+i*18))
patch('Progress','RefineryProgress',F(10,262),F(10,280))
for n,x,nx in(('chkActive',16,16),('chkPassive',102,102),('chkChance',188,188)):patch('CheckBox',n,F(x,278),F(x,296))
patch('TextBox','txtAutoHint1',F(14,302),F(14,320));patch('TextBox','txtAutoHint2',F(14,318),F(14,336))
for n,x in(('btnRefine',48),('btnClose',133)):patch('Button',n,F(x,348),F(x,366))
assert len(out)==len(d)
open('/tmp/client/out/Interface.xdat','wb').write(out);print('resized')
