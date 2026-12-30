"""Auto macro changes in NWindow.dll. usage: patch_auto_macro.py <NWindow.dll> <out dll>
Run on the current file (it already has the Next Target patch, section .sypher). Adds section .sypauto.
- Auto macro steps that waited the client's built-in 1 second now wait STEP seconds (/delay is unchanged).
- Moving, clicking, items, skills and chat no longer stop an auto macro. Right click on it still does.
- Turning one on in a peace zone is refused with a system message.
- Turning one on while flagged or red is refused; the server shows the on-screen text (bypass "automacro pvp").
- In a peace zone (compass zone code 12) it waits, and carries on once the character leaves.
- Tells the server (bypass "automacro 1/0") when an auto macro starts or stops running, for the yellow name.
- One auto macro per PC: turning one on stops those of the other game windows (shared counter Local\\SypherAutoMacro).
- It stops when the character dies (HP 0), is flagged (User+0x1a0) or has negative reputation (User+0x1a4)."""
import sys, struct, pefile, keystone
STEP = 0.2
ks = keystone.Ks(keystone.KS_ARCH_X86, keystone.KS_MODE_32)
def asm(src, va): return bytes(ks.asm(src, va)[0])
align = lambda v, a: (v + a - 1) // a * a
src, out = sys.argv[1], sys.argv[2]
pe = pefile.PE(src, fast_load=True); d = bytearray(pe.__data__)
base = pe.OPTIONAL_HEADER.ImageBase; oh = pe.OPTIONAL_HEADER
assert not any(s.Name.startswith(b'.sypauto') for s in pe.sections), 'already patched'
last = pe.sections[-1]
assert len(d) == last.PointerToRawData + last.SizeOfRawData
rva = align(last.VirtualAddress + last.Misc_VirtualSize, 0x1000); cave = base + rva
GAME = 0x10eb7fa0; STOPALL = 0x10519f00
ZONE = cave + 0x3f0          # last compass zone code from the server

def here(va):
    """code at va that leaves (load address - link address) in edx"""
    c = b'\xe8\x00\x00\x00\x00\x5a'                       # call $+5; pop edx
    return c + b'\x81\xea' + struct.pack('<I', va + 5)    # sub edx, link address of the pop

# 1. step time (Tick, before the elapsed/duration compare). eax is free here.
step = cave
c_step = asm(f'''
    movss xmm1, dword ptr [edi+0x14]
    cmp byte ptr [esi+0xe29], 0
    je back
    cmp dword ptr [edi], 6
    je back
    cmp dword ptr [edi+0x14], 0x3f800000
    jne back
    mov eax, {struct.unpack('<I', struct.pack('<f', STEP))[0]}
    movd xmm1, eax
back:
    jmp 0x10533b53
''', step)

# 2. die / flag / pk check (Tick). xmm1 holds the frame time, al the running flag: keep both.
chk = cave + 0x80
pre = asm('cmp byte ptr [esi+0xe29], 0; je %d; pushad; sub esp, 16; movups xmmword ptr [esp], xmm1' % (chk + 0x100), chk)
va = chk + len(pre)
body = pre + here(va); va = chk + len(body)
mid = asm(f'''
    push edx
    mov ecx, dword ptr [edx+{GAME}]
    mov eax, dword ptr [ecx]
    call dword ptr [eax+0xfb8]
    pop edx
    test eax, eax
    je keep
    cmp dword ptr [eax+0x10], 0
    jle stop
    cmp dword ptr [eax+0x1a0], 0
    jne stop
    cmp dword ptr [eax+0x1a4], 0
    jge keep
stop:
    mov ecx, dword ptr [edx+{GAME}]
    mov ecx, dword ptr [ecx+0xfc]
    call {STOPALL}
ret_stop:
    movups xmm1, xmmword ptr [esp]
    add esp, 16
    popad
    jmp 0x10533c59
keep:
    cmp dword ptr [edx+{ZONE}], 12
    jne run
    movups xmm1, xmmword ptr [esp]
    add esp, 16
    popad
    jmp 0x10533c59
run:
    movups xmm1, xmmword ptr [esp]
    add esp, 16
    popad
''', va)
i = mid.index(b'\xe8', mid.index(b'\xff\x90\xb8\x0f\x00\x00'))
while struct.unpack_from('<i', mid, i+1)[0] + va + i + 5 != STOPALL: i = mid.index(b'\xe8', i+1)
ret_stop = va + i + 5
body += mid
assert len(body) <= 0x100
body = body.ljust(0x100, b'\x90') + asm('mov ecx, dword ptr [esi+0x3c]; cmp ecx, dword ptr [esi+0x38]; jmp 0x10533aaf', chk + 0x100)

# 3. StopAll: only the right click toggle (SetAutoMacro), the chat-macro refusal and our check stop auto macros
def allowed(va, yes, no):
    """uses edx and flags; needs ebp of MacroStopAllExecution"""
    c = here(va)
    c += asm(f'''
        neg edx
        add edx, dword ptr [ebp+4]
        cmp edx, 0x1054e53e
        je {yes}
        cmp edx, 0x10533c15
        je {yes}
        cmp edx, {ret_stop}
        je {yes}
        jmp {no}
    ''', va + len(c))
    return c
loop = cave + 0x200
# eax = macro. skip = 0x10519f57, stop = 0x10519f50
h = asm('cmp byte ptr [eax+0xe28], 0; je 0x10519f57', loop)
auto = loop + 0x40
h += asm(f'cmp byte ptr [eax+0xe29], 0; je 0x10519f50; push edx; jmp {auto}', loop + len(h))
assert len(h) <= 0x40
loop_code = h.ljust(0x40, b'\x90') + allowed(auto, auto + 0x38, auto + 0x40)
assert len(loop_code) <= 0x40 + 0x38
loop_code = loop_code.ljust(0x78, b'\x90') + asm('pop edx; jmp 0x10519f50', loop + 0x78)
loop_code = loop_code.ljust(0x80, b'\x90') + asm('pop edx; jmp 0x10519f57', loop + 0x80)
ui = cave + 0x300   # replaces "call StopAllAutoMacro" (ecx = shortcut manager)
ui_code = allowed(ui, ui + 0x40, ui + 0x50)
assert len(ui_code) <= 0x40
ui_code = ui_code.ljust(0x40, b'\x90') + asm('call 0x1054f890; jmp 0x10519f68', ui + 0x40)
ui_code = ui_code.ljust(0x50, b'\x90') + asm('jmp 0x10519f68', ui + 0x50)

# 4. remember the zone code (NConsoleWnd::OnExSetCompassZoneCode; eax and edx are free there)
zone = cave + 0x380
zone_code = asm('mov dword ptr [edi+0xac0], esi', zone)
zone_code += here(zone + len(zone_code))
zone_code += asm(f'mov dword ptr [edx+{ZONE}], esi; jmp 0x104b944b', zone + len(zone_code))
assert len(zone_code) <= 0x70

# 5. after NConsoleWnd::Tick has run the macros: tell the server when "an auto macro is running" changes
REPORTED = cave + 0x3f4
DENIED = cave + 0x980; PVP = cave + 0x9c0; PTR = cave + 0x3f8; MINE = cave + 0x3fc; SHARED = cave + 0x600; NAME = cave + 0x900
tell = cave + 0x400; ON = cave + 0x940; OFF = cave + 0x960
c = asm('pushad', tell) + b'\xe8\x00\x00\x00\x00\x5b'                    # call $+5; pop ebx
c += b'\x81\xeb' + struct.pack('<I', tell + 6)                              # sub ebx: ebx = load delta
c += asm(f'''
    call {SHARED}
    test eax, eax
    je synced
    mov eax, dword ptr [eax]
    cmp eax, dword ptr [ebx+{MINE}]
    je synced
    mov dword ptr [ebx+{MINE}], eax
    xor esi, esi
    xor edi, edi
revoke:
    mov ecx, dword ptr [ebx+{GAME}]
    mov ecx, dword ptr [ecx+0xfc]
    call 0x105188f0
    cmp esi, eax
    jge revoked
    push esi
    mov ecx, dword ptr [ebx+{GAME}]
    mov ecx, dword ptr [ecx+0xfc]
    call 0x10518990
    inc esi
    test eax, eax
    je revoke
    cmp byte ptr [eax+0xe28], 0
    je revoke
    cmp byte ptr [eax+0xe29], 0
    je revoke
    mov ecx, eax
    call 0x10533360
    mov edi, 1
    jmp revoke
revoked:
    test edi, edi
    je synced
    mov ecx, dword ptr [ebx+{GAME}]
    mov ecx, dword ptr [ecx+0x5c]
    call 0x1054f890
synced:
    xor edi, edi
    xor esi, esi
    cmp dword ptr [ebx+{ZONE}], 12
    je decided
next:
    mov ecx, dword ptr [ebx+{GAME}]
    mov ecx, dword ptr [ecx+0xfc]
    call 0x105188f0
    cmp esi, eax
    jge decided
    push esi
    mov ecx, dword ptr [ebx+{GAME}]
    mov ecx, dword ptr [ecx+0xfc]
    call 0x10518990
    inc esi
    test eax, eax
    je next
    cmp byte ptr [eax+0xe28], 0
    je next
    cmp byte ptr [eax+0xe29], 0
    je next
    mov edi, 1
decided:
    mov eax, edi
    cmp byte ptr [ebx+{REPORTED}], al
    je done
    mov byte ptr [ebx+{REPORTED}], al
    lea esi, [ebx+{OFF}]
    test edi, edi
    je send
    lea esi, [ebx+{ON}]
send:
    sub esp, 0x40
    mov ecx, esp
    call dword ptr [ebx+0x108658d8]
    push 0
    push esi
    lea ecx, [esp+8]
    call dword ptr [ebx+0x108658e4]
    mov eax, esp
    push eax
    mov ecx, dword ptr [ebx+{GAME}]
    call 0x104d9200
    mov ecx, esp
    call dword ptr [ebx+0x108658dc]
    add esp, 0x40
done:
    popad
    call 0x103bc310
    jmp 0x104fffe9
''', tell + len(c))
assert len(c) <= 0x200

# 6. one per PC. SHARED returns in eax the address of a counter all game windows share (0 if it cannot be made); ebx = load delta
h = asm(f'''
    mov eax, dword ptr [ebx+{PTR}]
    test eax, eax
    jne have
    lea eax, [ebx+{NAME}]
    push eax
    push 4
    push 0
    push 4
    push 0
    push -1
    call dword ptr [ebx+0x10866524]
    test eax, eax
    je have
    push 4
    push 0
    push 0
    push 6
    push eax
    call dword ptr [ebx+0x10866478]
    mov dword ptr [ebx+{PTR}], eax
have:
    ret
''', SHARED)
assert len(h) <= 0x100
# right click turned an auto macro on (SetAutoMacro): take the next number, then do the replaced call (MacroSetAuto)
claim = cave + 0x700
q = asm('pushad', claim) + b'\xe8\x00\x00\x00\x00\x5b' + b'\x81\xeb' + struct.pack('<I', claim + 6)
q += asm(f'''
    cmp dword ptr [ebx+{ZONE}], 12
    je refused
    mov ecx, dword ptr [ebx+{GAME}]
    mov eax, dword ptr [ecx]
    call dword ptr [eax+0xfb8]
    test eax, eax
    je allowed
    cmp dword ptr [eax+0x1a0], 0
    jne flagged
    cmp dword ptr [eax+0x1a4], 0
    jl flagged
allowed:
    call {SHARED}
    test eax, eax
    je done
    push eax
    call dword ptr [ebx+0x10866538]
    mov dword ptr [ebx+{MINE}], eax
done:
    popad
    jmp 0x105172b0
refused:
    lea eax, [ebx+{DENIED}]
    push 2
    push -1
    push eax
    mov ecx, dword ptr [ebx+{GAME}]
    mov eax, dword ptr [ecx]
    call dword ptr [eax+0x4d8]
    popad
    add esp, 8
    jmp 0x1054e5df
flagged:
    lea esi, [ebx+{PVP}]
    sub esp, 0x40
    mov ecx, esp
    call dword ptr [ebx+0x108658d8]
    push 0
    push esi
    lea ecx, [esp+8]
    call dword ptr [ebx+0x108658e4]
    mov eax, esp
    push eax
    mov ecx, dword ptr [ebx+{GAME}]
    call 0x104d9200
    mov ecx, esp
    call dword ptr [ebx+0x108658dc]
    add esp, 0x40
    popad
    add esp, 8
    jmp 0x1054e5df
''', claim + len(q))
assert len(q) <= 0x200

sec = bytearray(0xA00)
for off, text in ((0x940, 'automacro 1'), (0x960, 'automacro 0'), (0x900, 'Local\\SypherAutoMacro'), (0x980, 'You cant use auto macro here'), (0x9c0, 'automacro pvp')):
    b = text.encode('utf-16le'); sec[off:off+len(b)] = b
for off, c in ((0, c_step), (0x80, body), (0x200, loop_code), (0x300, ui_code), (0x380, zone_code), (0x400, c), (0x600, h), (0x700, q)):
    assert not any(sec[off:off+len(c)]); sec[off:off+len(c)] = c

SITES = []
def patch(va, old, new):
    SITES.append((va, len(bytes.fromhex(old))))
    o = pe.get_offset_from_rva(va - base); old = bytes.fromhex(old)
    assert d[o:o+len(old)] == old, (hex(va), d[o:o+len(old)].hex())
    d[o:o+len(old)] = new + b'\x90' * (len(old) - len(new))
patch(0x104b9445, '89b7c00a0000', asm(f'jmp {zone}', 0x104b9445))
patch(0x104fffe4, asm('call 0x103bc310', 0x104fffe4).hex(), asm(f'jmp {tell}', 0x104fffe4))
patch(0x1054e558, asm('call 0x105172b0', 0x1054e558).hex(), asm(f'call {claim}', 0x1054e558))
patch(0x10533b4e, 'f30f104f14', asm(f'jmp {step}', 0x10533b4e))
patch(0x10533aa9, '8b4e3c3b4e38', asm(f'jmp {chk}', 0x10533aa9))
patch(0x10519f46, '8a88280e000084c97407', asm(f'jmp {loop}', 0x10519f46))
patch(0x10519f63, 'e82859 0300'.replace(' ', ''), asm(f'jmp {ui}', 0x10519f63))
# no jump or call anywhere may land inside a replaced range (a loop once jumped into one and crashed the game)
text = pe.sections[0]; code = bytes(pe.__data__[text.PointerToRawData:text.PointerToRawData + text.SizeOfRawData]); tb = base + text.VirtualAddress
for va, size in SITES:
    for i in range(max(0, va - tb - 0x1000), va - tb + 0x1000):
        op = code[i]
        if op == 0xEB or 0x70 <= op <= 0x7F: t = tb + i + 2 + struct.unpack_from('<b', code, i+1)[0]
        elif op in (0xE8, 0xE9): t = tb + i + 5 + struct.unpack_from('<i', code, i+1)[0]
        elif op == 0x0F and 0x80 <= code[i+1] <= 0x8F: t = tb + i + 6 + struct.unpack_from('<i', code, i+2)[0]
        else: continue
        if va < t < va + size: print('possible branch into patch', hex(va), 'from', hex(tb + i), 'to', hex(t))
hdr = last.get_file_offset() + 40
assert hdr + 40 <= oh.SizeOfHeaders and not any(d[hdr:hdr+40])
d[hdr:hdr+40] = struct.pack('<8sIIIIIIHHI', b'.sypauto', 0xA00, rva, 0xA00, len(d), 0, 0, 0, 0, 0xE0000020)
d += sec
struct.pack_into('<H', d, pe.FILE_HEADER.get_field_absolute_offset('NumberOfSections'), len(pe.sections) + 1)
struct.pack_into('<I', d, oh.get_field_absolute_offset('SizeOfImage'), rva + 0x1000)
open(out, 'wb').write(d)
print('cave', hex(cave), 'ret_stop', hex(ret_stop))
