"""Mana Potion buff (skill 26030): the picture of the Mana Potion item instead of an empty icon.
Usage: python3 -I fix_mana_potion_icon.py <CURRENT Skillgrp_Classic.dat> <CURRENT L2GameDataName.dat> <out Skillgrp_Classic.dat>"""
import sys, os, struct, zlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import l2ini
SRC, POOL, OUT = sys.argv[1:4]
u = lambda b, p: struct.unpack_from('<I', b, p)[0]
pool = l2ini.dec(open(POOL, 'rb').read(), 'l2encdec'); names = []; p = 4
for _ in range(u(pool, 0)): l = u(pool, p); names.append(pool[p + 4:p + 4 + l].decode('utf-16le')); p += 4 + l
old, new = names.index('icon.skill0000'), names.index('icon.etc_reagent_blue_i00')
b = open(SRC, 'rb').read(); g = bytearray(l2ini.dec(b, 'l2encdec'))
key = struct.pack('<HBH', 26030, 1, 0); hits = []; k = g.find(key)
while k >= 0:
    if k + 51 <= len(g) and u(g, k + 47) == old: hits.append(k)
    k = g.find(key, k + 1)
assert len(hits) == 1, hits
struct.pack_into('<I', g, hits[0] + 47, new); g = bytes(g)
tail = bytearray(b[len(b) - (len(b) - 28) % 128:]); assert len(tail) == 20  # holds a checksum
e = l2ini.enc(g, b''); crc = zlib.crc32(b[:-20])
if tail != b'\0' * 19 + b'd':
    f = '<I' if tail[12:16] == struct.pack('<I', crc) else '>I'; assert tail[12:16] == struct.pack(f, crc)
    tail[12:16] = struct.pack(f, zlib.crc32(e))
assert l2ini.dec(e + tail, 'l2encdec') == g
open(OUT, 'wb').write(e + tail); print('icon', names[old], '->', names[new])
