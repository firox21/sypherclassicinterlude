import re,struct,sys
d=open('/mnt/user-data/uploads/Classic_Interlude_Client_NA-110/system/Interface.xdat','rb').read()
def dump(a,b):
    p=a;o=[]
    while p<b:
        n=d[p]
        s=d[p+1:p+n]
        if 1<n<64+64 and d[p+n]==0 and p+n<len(d) and re.fullmatch(rb'[\x20-\x7e]+',s) and n>2:
            o.append(f'\n"{s.decode()}"' if s!=b'undefined' else 'U');p+=n+1;continue
        if d[p]==0 and d[p+1:p+5]!=b'\0\0\0\0' and False:pass
        if p+4<=b:
            v,=struct.unpack_from('<i',d,p)
            f,=struct.unpack_from('<f',d,p)
            if v==-9999:o.append('N');p+=4;continue
            if -300<=v<=5000:o.append(str(v));p+=4;continue
            if 0.001<abs(f)<20000 and abs(f*8-round(f*8))<1e-6:o.append(f'{f}f');p+=4;continue
        o.append(f'b{d[p]:02x}');p+=1
    return ' '.join(o)
if __name__=='__main__':
    a,b=map(int,sys.argv[1:3]);print(dump(a,b))
