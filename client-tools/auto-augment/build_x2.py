"""Second step, run after build_x.py: the colored result glow is anchored to the window centre, so move it up by half
of the 124 pixels that the window grew, back onto the item. In: the player's current Interface.xdat; out /tmp/client/out."""
import sys,struct
d=open('/tmp/w/cur/Interface.xdat','rb').read();out=bytearray(d)
S=lambda s:bytes([len(s)+1])+s.encode()+b'\0'
o=d.index(S('RefineryWnd')+S('undefined')+b'\xff'*12)
for n in('01','02','03'):
    a=d.index(S('Window')+S('RefineResultAnimation'+n),o);old=struct.pack('<ff',-1,-26);p=d.index(old,a);assert p-a<160
    out[p:p+8]=struct.pack('<ff',-1,-88)
open('/tmp/client/out/Interface.xdat','wb').write(out);print('glow moved')
