import struct
D='/mnt/user-data/uploads/Classic_Interlude_Client_NA-110/system/'
class P:
    def __init__(s,f):
        d=open(D+f,'rb').read(); s.d=bytes(b^0xAC for b in d[28:]); d=s.d
        sig,ver,lic,fl,nc,no,ec,eo,ic,io=struct.unpack_from('<IHHIIIIIII',d,0)
        s.hdr=(hex(sig),ver,lic,hex(fl),nc,no,ec,eo,ic,io)
        p=no;s.names=[]
        for i in range(nc):
            l,p=s.ci(p)
            if l<0: t=d[p:p-2*l].decode('utf-16le')[:-1];p+=-2*l
            else: t=d[p:p+l-1].decode('latin1');p+=l
            p+=4;s.names.append(t)
        p=io;s.imp=[]
        for i in range(ic):
            a,p=s.ci(p);b,p=s.ci(p);o,=struct.unpack_from('<i',d,p);p+=4;n,p=s.ci(p);s.imp.append((s.names[b],s.names[n],o))
        p=eo;s.exp=[]
        for i in range(ec):
            c,p=s.ci(p);su,p=s.ci(p);o,=struct.unpack_from('<i',d,p);p+=4;n,p=s.ci(p);f,=struct.unpack_from('<I',d,p);p+=4;z,p=s.ci(p);of=0
            if z:of,p=s.ci(p)
            s.exp.append((c,su,o,s.names[n],f,z,of))
    def ci(s,p):
        d=s.d;b=d[p];p+=1;n=b&0x80;v=b&0x3f
        if b&0x40:
            sh=6
            while 1:
                b=d[p];p+=1;v|=(b&0x7f)<<sh;sh+=7
                if not b&0x80:break
        return(-v if n else v),p
    def nm(s,r): return 'None' if r==0 else s.exp[r-1][3] if r>0 else s.imp[-r-1][1]
    def cls(s,e): return s.nm(e[0]) if e[0] else 'Class'
    def text(s,i):
        e=s.exp[i];p=e[6];n,p=s.ci(p) # props None
        p+=8;l,p=s.ci(p); return (s.d[p:p+l-1].decode('cp949','replace') if l>=0 else s.d[p:p-2*l].decode('utf-16le','replace'))
