"""Auto enchant: Interface.xdat part. A check box, a label and a number box in the Item Enchant window."""
import sys;sys.path.insert(0,'/tmp')
import re,struct
s=open('/tmp/panels/build_panels_x.py').read()
exec(s[:s.index("SW=d.index(")].replace(r"|\x13ShortcutItemWindow\0')",r"|\x13ShortcutItemWindow\0|\x08ListCtrl\0|\x09ListCtrl\0|\x07EditBox\0|\x08EditBox\0')"))
W='ItemEnchantWnd';TL=(1,1)
EL=d.index(S('UIEasyLoginWnd')+S('undefined'))
R=dict(chk=rec('CheckBox','HSVAdjustCheckBox'),txt=rec('TextBox','idTxt',EL),edit=rec('EditBox','idEditBox',EL))
TITLE=b'\x85'+bytes.fromhex('14bc5cb801c8a9c60000')
kids=[make(R['chk'],'chkAuto',W,(110,14),TL,(14,208),tail=rep((TITLE,S('Auto-enchant')))),
 make(R['txt'],'lblTarget',W,(70,14),TL,(148,208),tail=rep((S('ID:'),S('Enchant to:')))),
 make(R['edit'],'edTarget',W,(36,20),TL,(216,205))]
# window 237 -> 260 high, the two buttons one row down
o=d.index(S(W)+S('undefined')+b'\xff'*12);sz=I(265,237);p=d.index(sz,o);assert p-o<120
out=bytearray(d);out[p:p+8]=I(265,260)
for n,x in(('EnchantBtn',48),('ExitBtn',133)):
    a=at('Button',n,o);q_=d.index(FL(x,204),a);assert q_-a<220,q_-a;out[q_:q_+8]=FL(x,230)
first=at('AnimTexture','EnchantProgressAnim',o) if False else d.index(S('EnchantProgressAnim'),o)-len(S(d[0:0].decode()or'x'))
a=d.index(S('EnchantProgressAnim'),o);a-=a-d.rindex(b'Texture\0',o,a)+1
cnt=a-4;assert struct.unpack_from('<i',d,cnt)[0]==20,struct.unpack_from('<i',d,cnt)
out[cnt:cnt+4]=I(23)
end=d.index(S('ItemJewelEnchantSubWnd')+S('undefined')+b'\xff'*12,o)
out=bytes(out[:end])+b''.join(kids)+bytes(out[end:])
open('/tmp/client/out/Interface.xdat','wb').write(out)
for n in('CheckBox','TextBox','EditBox'):pass
for k in kids:print(k[:200],'\n')
print('bytes',len(d),'->',len(out))
