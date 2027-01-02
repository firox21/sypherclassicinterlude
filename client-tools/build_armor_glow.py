"""Glow on full armor sets by enchant level: silver from +6, blue from +8, gold from +10.
Usage: python3 -I build_armor_glow.py <repo> <client folder with the CURRENT files> <output folder>
The client has this effect built in; the server already sends the lowest enchant level of a worn set (CharInfo, UserInfo).
Writes three files to <output>/system:
- FullArmorEnchantEffectData.dat: the colors. 48 byte records, key = effect type << 16 | enchant level, the client takes the
  highest level that is not above the set's. Colors are R G B A: highlight, then the dim color between the highlights.
- Armorgrp_Classic.dat: the last byte of a record is the effect type. NCSoft sets it to 1 from R grade up, others have -1.
  Set to 1 here for the items of the server's armor sets (the client looks at the chest piece).
- Engine.dll: ApplyFullArmorEnchantEffectShaderAttribute turns the glow off for items below R grade (crystal type < 8), in two
  places. Both 8 become 0."""
import sys, os, struct, zlib, xml.etree.ElementTree as ET
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import l2ini
COLORS = {6: ('D2DCE6FF', '1E22285A'), 8: ('0A28E6FF', '0005785A'), 10: ('FFAA1EFF', '3C28005A')}
# armor type/slot check: cmp byte [eax+0x35], 8 followed by jae / cmovb
PATCH = [(bytes.fromhex('807835087309c745b000000000'), bytes.fromhex('807835007309c745b000000000')),
         (bytes.fromhex('8b4db033d2807835080f42ca'), bytes.fromhex('8b4db033d2807835000f42ca'))]
END = b'\x0cSafePackage\0'
u = lambda t, p: struct.unpack_from('<I', t, p)[0]

def read(path):
    b = open(path, 'rb').read(); return l2ini.dec(b, 'l2encdec'), b[len(b) - (len(b) - 28) % 128:]
def write(path, t, old):
    tail = bytearray(old); e = l2ini.enc(t, b'')
    if tail != b'\0' * 19 + b'd': tail[12:16] = struct.pack('<I', zlib.crc32(e))
    open(path, 'wb').write(e + tail); assert read(path)[0] == t

def armor_records(t):
    """[(item id, crystal type, offset of the effect type byte)]; the walk must end exactly at the end mark"""
    out = []; p = 4
    for _ in range(u(t, 0)):
        assert t[p] == 1; i = u(t, p + 1); p += 9; n = t[p]; p += 1
        for _ in range(n): p += 4; p += 1 + 4 * t[p]        # drop mesh and its textures
        p += 26; p += 1 + 2 * t[p]; p += 14                 # icons, durability, weight, material; quests; body part
        for _ in range(19):                                 # mesh and textures per race
            p += 1 + 4 * t[p]; p += 1 + 4 * t[p]; p += 1 + 6 * t[p]; p += 5 + 4 * t[p]
        p += 4; p += 1 + 4 * t[p]; p += 13                  # sounds
        out.append((i, t[p + 1], p + 8)); p += 9
    assert t[p:] == END; return out

def main():
    repo, cl, out = sys.argv[1:4]; cl += '/system/'; out += '/system/'; os.makedirs(out, exist_ok=True)
    n = 'FullArmorEnchantEffectData.dat'; t, tail = read(cl + n); assert u(t, 0) == 3 and t[148:] == END; t = bytearray(t)
    for k in range(3):
        p = 4 + 48 * k; level = u(t, p + 8); assert u(t, p) == 0x10000 | level
        t[p + 36:p + 44] = bytes.fromhex(''.join(COLORS[level]))
    write(out + n, bytes(t), tail)
    ids = {int(i.get('id')) for f in ('Sets.xml', 'Visual_Sets.xml') for s in ET.parse(f'{repo}/dist/game/data/stats/armorsets/{f}').getroot() for i in s.find('requiredItems')}
    n = 'Armorgrp_Classic.dat'; t, tail = read(cl + n); t = bytearray(t); c = 0
    for i, _, p in armor_records(t):
        if i in ids and t[p] == 255: t[p] = 1; c += 1
    print(c, 'set items now glow'); write(out + n, bytes(t), tail)
    b = open(cl + 'Engine.dll', 'rb').read()
    for a, z in PATCH: assert b.count(a) == 1, 'Engine.dll differs or is patched already'; b = b.replace(a, z)
    b = bytearray(b); c = u(b, 60) + 88; b[c:c + 4] = bytes(4); s = 0   # PE checksum
    for w in struct.unpack(f'<{(len(b) + 1) // 2}H', b + bytes(len(b) % 2)): s += w; s = (s & 0xffff) + (s >> 16)
    b[c:c + 4] = struct.pack('<I', ((s & 0xffff) + (s >> 16)) + len(b)); open(out + 'Engine.dll', 'wb').write(b)
if __name__ == '__main__': main()
