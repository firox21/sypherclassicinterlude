import sys; sys.path.insert(0,'/tmp/w/pylib')
import pefile,capstone,struct,re
D='/mnt/user-data/uploads/Classic_Interlude_Client_NA-110/system/'
dll=sys.argv[1]
pe=pefile.PE(D+dll,fast_load=True); pe.parse_data_directories([0,1]); d=bytes(pe.__data__[:])
B=pe.OPTIONAL_HEADER.ImageBase
imp={i.address:(i.name or b'?').decode() for m in pe.DIRECTORY_ENTRY_IMPORT for i in m.imports}
ex={B+s.address:(s.name or b'?').decode() for s in pe.DIRECTORY_ENTRY_EXPORT.symbols}
md=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_32)
def off(v): return pe.get_offset_from_rva(v-B)
def s_at(v):
    if v in imp: return imp[v]
    if v in ex: return ex[v]
    try:
        o=off(v); m=re.match(rb'(?:[\x20-\x7e]\0){2,}',d[o:o+200]); return m.group().decode('utf-16le') if m else None
    except Exception: return None
def show(a,n):
    for x in md.disasm(d[off(a):off(a)+n],a):
        c=''
        for m in re.findall(r'0x[0-9a-f]{7,8}',x.op_str):
            t=s_at(int(m,16)); c+=' ; '+t if t else ''
        print(hex(x.address),x.mnemonic,x.op_str,c)
        if x.mnemonic=='int3': break
for a in sys.argv[2:]:
    a,_,n=a.partition(':'); n=int(n or 700)
    if a.startswith('0x'): show(int(a,16),n)
    else:
        for v,k in ex.items():
            if a in k: print('=====',k,hex(v)); show(v,n)
