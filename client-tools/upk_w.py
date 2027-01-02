def wci(v):
    n=v<0;v=abs(v);b=(0x80 if n else 0)|(v&0x3f);v>>=6
    if v:b|=0x40
    r=[b]
    while v:
        c=v&0x7f;v>>=7
        r.append(c|(0x80 if v else 0))
    return bytes(r)
