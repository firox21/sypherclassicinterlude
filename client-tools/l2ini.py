import zlib,struct,sys
KEYS={'orig':(0x97df398472ddf737ef0a0cd17e8d172f0fef1661a38a8ae1d6e829bc1c6e4c3cfc19292dda9ef90175e46e7394a18850b6417d03be6eea274d3ed1dde5b5d7bde72cc0a0b71d03608655633881793a02c9a67d9ef2b45eb7c08d4be329083ce450e68f7867b6749314d40511d09bc5744551baa86a89dc38123dc1668fd72d83,0x35),
'l2encdec':(0x75b4d6de5c016544068a1acf125869f43d2e09fc55b8b1e289556daf9b8757635593446288b3653da1ce91c87bb1a5c18f16323495c55d7d72c0890a83f69bfd1fd9434eb1c02f3e4679edfa43309319070129c267c85604d87bb65bae205de3707af1d2108881abb567c3b3d069ae67c3a4c6a3aa93d26413d4c66094ae2039,0x1d)}
DD=0x30b4c2d798d47086145c75063c8e841e719776e400291d7838d3e6c4405b504c6a07f8fca27f32b86643d2649d1d5f124cdd0bf272f0909dd7352fe10a77b34d831043d9ae541f8263c6fe3d1c14c2f04e43a7253a6dda9a8c1562cbd493c1b631a1957618ad5dfe5ca28553f746e2fc6f2db816c7db223ec91e955081c1de65
HDR='Lineage2Ver413'.encode('utf-16le')
def dec(b,key):
    n,e=KEYS[key]; out=b''; body=b[28:]; body=body[:len(body)//128*128]
    for i in range(0,len(body),128):
        m=pow(int.from_bytes(body[i:i+128],'big'),e,n).to_bytes(128,'big'); s=m[3]
        if m[:3]!=b'\0\0\0' or s>124: raise ValueError('bad block with key '+key)
        p=128-s-((124-s)%4); out+=m[p:p+s]
    n0,=struct.unpack('<I',out[:4]); t=zlib.decompress(out[4:]); assert len(t)==n0
    return t
def enc(t,tail):
    n,e=KEYS['l2encdec']; z=struct.pack('<I',len(t))+zlib.compress(t); o=HDR
    for i in range(0,len(z),124):
        c=z[i:i+124]; s=len(c); m=bytearray(128); m[3]=s; p=128-s-((124-s)%4); m[p:p+s]=c
        o+=pow(int.from_bytes(m,'big'),DD,n).to_bytes(128,'big')
    return o+tail
