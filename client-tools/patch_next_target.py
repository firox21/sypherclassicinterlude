"""Native Monster/PC Next Target. usage: patch_next_target.py <system dir with unpatched Engine.dll, NWindow.dll> <out dir>
Action 2000 = Next Target within 1400, 2001/2002 = Ctrl+T toggle (client sends 2001 'now Monster', 2002 'now PC').
The normal Next Target (400, was 600) follows the same flag.
Monster mode (type 2): only NPCs (+0x88) that can be attacked (+0x1d4) and are not pets or summons (+0x1d0).
PC mode: only flagged (User+0x1a0) red (User+0x1a4 < 0) or auto attackable (+0x1d4: war, siege, arena) players outside own party, clan (+0x194) and alliance (+0x4e8)."""
import sys, struct, pefile, keystone
ks = keystone.Ks(keystone.KS_ARCH_X86, keystone.KS_MODE_32)
def asm(src, va):
    return bytes(ks.asm(src, va)[0])
MARK = 0x5EA7CE
align = lambda v, a: (v + a - 1) // a * a

class Dll:
    def __init__(s, path):
        s.pe = pefile.PE(path, fast_load=True); s.d = bytearray(s.pe.__data__)
        s.base = s.pe.OPTIONAL_HEADER.ImageBase
    def off(s, va): return s.pe.get_offset_from_rva(va - s.base)
    def patch(s, va, old, new):
        o = s.off(va); assert s.d[o:o+len(old)] == old, (hex(va), s.d[o:o+len(old)].hex())
        s.d[o:o+len(old)] = new + b'\x90' * (len(old) - len(new))
    def put(s, fo, fmt, v): struct.pack_into(fmt, s.d, fo, v)

def engine(src, out):
    x = Dll(src); pe = x.pe
    last = pe.sections[-1]; assert last.Name.startswith(b'.rsrc') and last.PointerToRawData + last.SizeOfRawData == len(x.d)
    raw = align(last.SizeOfRawData, 0x200)
    cave = x.base + last.VirtualAddress + max(align(last.Misc_VirtualSize, 16), raw)
    code = asm(f'''
        cmp dword ptr [ebp+8], 2
        je monster
        cmp dword ptr [ebp+8], 7
        je pc
        mov ecx, dword ptr [ebp+8]
        test ecx, ecx
        jmp 0x202c346f
    monster:
        cmp dword ptr [eax], 1
        jne no_monster
        cmp dword ptr [esi+0x88], 0
        je no_monster
        cmp dword ptr [esi+0x1d0], 0
        jne no_monster
        cmp dword ptr [esi+0x1d4], 0
        je no_monster
        mov ecx, dword ptr [esi+0x4d4]
        test ecx, ecx
        je no_monster
        mov ecx, dword ptr [ecx+0x89c]
        test ecx, ecx
        je no_monster
        test dword ptr [ecx+0x3e8], 0x80000
        jne no_monster
        mov eax, 1
        pop esi
        pop ebp
        ret 8
    no_monster:
        xor eax, eax
        pop esi
        pop ebp
        ret 8
    pc:
        push ebx
        push edi
        push ecx
        cmp dword ptr [eax], 1
        jne fail
        cmp dword ptr [esi+0x88], 0
        jne fail
        mov ebx, eax
        mov ecx, dword ptr [esi+0x4d4]
        test ecx, ecx
        je fail
        mov ecx, dword ptr [ecx+0x89c]
        test ecx, ecx
        je fail
        test dword ptr [ecx+0x3e8], 0x80000
        jne fail
        call here
    here:
        pop edi
        sub edi, OFFSET_HERE
        mov ecx, dword ptr [esp]
        add ecx, 0x25c
        lea eax, [edi+0x20ada7e4]
        push eax
        call 0x2015b430
        test eax, eax
        je fail
        mov ecx, dword ptr [eax+4]
        test ecx, ecx
        je fail
        cmp ecx, esi
        je fail
        cmp dword ptr [esi+0x1a0], 0
        jne hostile
        cmp dword ptr [esi+0x1a4], 0
        jl hostile
        cmp dword ptr [esi+0x1d4], 0
        je fail
    hostile:
        mov eax, dword ptr [esi+0x194]
        test eax, eax
        jle ally
        cmp eax, dword ptr [ecx+0x194]
        je fail
    ally:
        mov eax, dword ptr [esi+0x4e8]
        test eax, eax
        jle party
        cmp eax, dword ptr [ecx+0x4e8]
        je fail
    party:
        mov ecx, ebx
        call 0x20179e90
        mov ebx, eax
        mov ecx, dword ptr [edi+0x20b2e8c4]
        test ecx, ecx
        je good
        mov eax, dword ptr [ecx]
        call dword ptr [eax+0xce4]
        test eax, eax
        je good
        mov edx, dword ptr [eax+4]
        mov eax, dword ptr [eax]
    next:
        dec edx
        js good
        lea ecx, [edx+edx*2]
        mov ecx, dword ptr [eax+ecx*4+8]
        test ecx, ecx
        je next
        cmp dword ptr [ecx+8], ebx
        je fail
        jmp next
    good:
        mov eax, 1
        jmp done
    fail:
        xor eax, eax
    done:
        pop ecx
        pop edi
        pop ebx
        pop esi
        pop ebp
        ret 8
    '''.replace('OFFSET_HERE', '0x11111111'), cave)
    # link-time address of the "here" label, for the relocation delta
    i = code.index(b'\x5f\x81\xef\x11\x11\x11\x11')
    code = code[:i+3] + struct.pack('<I', cave + i) + code[i+7:]
    # FL2GameData::GetCmdStringByActionID looks commands up in a fixed table; give action 2000 its own, so that
    # dragging the button into a macro writes /targetnext2
    cmd = cave + 0x180
    stub = lambda h, text: asm(f'''
        cmp dword ptr [ebp+0xc], 2000
        jne other
        call h
    h:
        pop eax
        mov ecx, dword ptr [ebp+8]
        lea edx, [eax+{text}]
        push edx
        call dword ptr [eax+{0x21bd61e8 - h}]
    other:
        mov dword ptr [ebp-4], 0
        jmp 0x2034da18
    ''', cmd)
    g = stub(cmd + 0x100, 0x1111)
    h = cmd + g.index(b'\xe8\x00\x00\x00\x00') + 5
    n = len(stub(h, 0x1111))
    g = stub(h, cmd + n - h)
    g = g.ljust(n, b'\xcc') + 'targetnext2\0'.encode('utf-16le')
    assert len(code) <= 0x180
    x.patch(0x2034da11, bytes.fromhex('c745fc00000000'), asm(f'jmp {cmd}', 0x2034da11))
    code = code.ljust(0x180, b'\xcc') + g
    start = cave - x.base - last.VirtualAddress
    size = start + len(code)
    lo = last.get_file_offset()
    body = bytes(x.d[last.PointerToRawData:]).ljust(start, b'\0') + code
    body = body.ljust(align(size, 0x200), b'\0')
    x.patch(0x202c346a, bytes.fromhex('8b4d0885c9'), asm(f'jmp {cave}', 0x202c346a))
    x.d[last.PointerToRawData:] = body
    x.put(lo + 8, '<I', size); x.put(lo + 16, '<I', len(body))
    x.put(lo + 36, '<I', last.Characteristics | 0x20000020)
    x.put(pe.OPTIONAL_HEADER.get_field_absolute_offset('SizeOfImage'), '<I', last.VirtualAddress + align(size, 0x1000))
    open(out, 'wb').write(x.d)
    return cave, len(code)

def nwindow(src, out):
    x = Dll(src); pe = x.pe; oh = pe.OPTIONAL_HEADER
    last = pe.sections[-1]
    sec = oh.DATA_DIRECTORY[4]
    if sec.Size:  # the signature no longer matches a patched file: drop it
        assert sec.VirtualAddress + sec.Size == len(x.d)
        del x.d[sec.VirtualAddress:]
        x.put(sec.get_file_offset(), '<Q', 0)
    assert len(x.d) == last.PointerToRawData + last.SizeOfRawData
    rva = align(last.VirtualAddress + last.Misc_VirtualSize, 0x1000)
    cave = x.base + rva; flag = cave + 0x200
    # RequestNextTarget: range and search type
    a = asm(f'''
        push dword ptr [ebp+0xc]
        cmp dword ptr [ebp+8], {MARK}
        jne short_range
        push 0x44af0000
        jmp have
    short_range:
        push 0x43c80000
    have:
        call h
    h:
        pop edx
        cmp byte ptr [edx+DELTA], 0
        je monster
        push 7
        jmp go
    monster:
        push 2
    go:
        call dword ptr [eax+0x9ac]
        test eax, eax
        je done
        cmp dword ptr [eax], 1
        jne nothing
        mov eax, dword ptr [eax+4]
        jmp done
    nothing:
        xor eax, eax
    done:
        jmp 0x10510a27
    '''.replace('DELTA', '0x11111111'), cave)
    def fix(code, va):
        i = code.index(b'\x11\x11\x11\x11')
        j = code.rindex(b'\xe8\x00\x00\x00\x00', 0, i)
        return code[:i] + struct.pack('<i', flag - (va + j + 5)) + code[i+4:]
    a = fix(a, cave)
    use = cave + 0x80
    b = asm(f'''
        cmp ebx, 2000
        jne not_range
        mov ecx, edi
        call 0x1050f920
        push eax
        push {MARK}
        mov ecx, edi
        call 0x105109e0
        jmp 0x105105f4
    not_range:
        cmp ebx, 2001
        jne other
        call h
    h:
        pop edx
        xor byte ptr [edx+DELTA], 1
        movzx eax, byte ptr [edx+DELTA2]
        add ebx, eax
    other:
        mov eax, dword ptr [edi]
        mov ecx, edi
        call dword ptr [eax+0x7d8]
        jmp 0x10510561
    '''.replace('DELTA2', '0x22222222').replace('DELTA', '0x11111111'), use)
    i = b.index(b'\x22\x22\x22\x22'); b1 = fix(b, use)
    j = b1.rindex(b'\xe8\x00\x00\x00\x00', 0, i)
    b = b1[:i] + struct.pack('<i', flag - (use + j + 5)) + b1[i+4:]
    assert len(a) <= 0x80 and len(b) <= 0x180
    # command dispatcher: id 2000 is /targetnext2 (added to CommandName by build_next_target.py)
    cmd = cave + 0x300
    c = asm('''
        cmp edi, 2000
        jne other
        call h
    h:
        pop edx
        mov ecx, dword ptr [edx+0x11111111]
        push 0
        push 0
        push 2000
        call 0x1050fe80
        jmp 0x10479680
    other:
        cmp edi, 0x3e9
        jmp 0x1047807f
    ''', cmd)
    i = c.index(b'\x11\x11\x11\x11'); j = c.rindex(b'\xe8\x00\x00\x00\x00', 0, i)
    c = c[:i] + struct.pack('<i', 0x10eb7fa0 - (cmd + j + 5)) + c[i+4:]
    assert len(c) <= 0x100
    body = ((a.ljust(0x80, b'\xcc') + b).ljust(0x200, b'\0') + bytes(0x100) + c).ljust(0x400, b'\0')
    x.patch(0x10478079, bytes.fromhex('81ffe9030000'), asm(f'jmp {cmd}', 0x10478079))
    # macro editor: it rejects (and drops on save) command ids above 0xa7; let 2000 through
    chk, ser = cave + 0x380, cave + 0x3c0
    d = asm('cmp edx, 2000; je 0x10645919; cmp edx, 0xa7; jmp 0x106458e1', chk)
    e = asm('cmp ecx, 2000; je 0x10645700; cmp ecx, 0xa7; jmp 0x106456f6', ser)
    assert 0x300 + len(c) <= 0x380 and len(d) <= 0x40 and len(e) <= 0x40
    body = bytearray(body)
    body[0x380:0x380+len(d)] = d; body[0x3c0:0x3c0+len(e)] = e; body = bytes(body)
    assert len(body) == 0x400
    x.patch(0x106458db, bytes.fromhex('81faa7000000'), asm(f'jmp {chk}', 0x106458db))
    x.patch(0x106456f0, bytes.fromhex('81f9a7000000'), asm(f'jmp {ser}', 0x106456f0))
    x.patch(0x10510a16, bytes.fromhex('ff750c51c704240000164 4ff9064040000'.replace(' ', '')), asm(f'jmp {cave}', 0x10510a16))
    x.patch(0x10510557, bytes.fromhex('8b078bcfff90d8070000'), asm(f'jmp {use}', 0x10510557))
    hdr = last.get_file_offset() + 40
    assert hdr + 40 <= oh.SizeOfHeaders and not any(x.d[hdr:hdr+40])
    x.d[hdr:hdr+40] = struct.pack('<8sIIIIIIHHI', b'.sypher', 0x400, rva, len(body), len(x.d), 0, 0, 0, 0, 0xE0000020)
    x.d += body
    x.put(pe.FILE_HEADER.get_field_absolute_offset('NumberOfSections'), '<H', len(pe.sections) + 1)
    x.put(oh.get_field_absolute_offset('SizeOfImage'), '<I', rva + 0x1000)
    open(out, 'wb').write(x.d)
    return cave, flag

if __name__ == '__main__':
    s, o = sys.argv[1], sys.argv[2]
    print('Engine', engine(f'{s}/Engine.dll', f'{o}/Engine.dll'))
    print('NWindow', nwindow(f'{s}/NWindow.dll', f'{o}/NWindow.dll'))
