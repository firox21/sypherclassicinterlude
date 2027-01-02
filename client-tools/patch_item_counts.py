"""Item counts in the bottom LEFT of icons instead of the right. usage: patch_item_counts.py <NWindow.dll> <out dll>
Run on the current file (Next Target and auto macro patches). Only the position maths of the number changes, in the
inventory (ItemWndIconDrawer) and the shortcut bar (ShortcutItemWndIconDrawer). The digits themselves are the texture
build_count_font.py makes."""
import sys, pefile, keystone
ks = keystone.Ks(keystone.KS_ARCH_X86, keystone.KS_MODE_32)
def asm(s, va): return bytes(ks.asm(s, va)[0])
src, out = sys.argv[1], sys.argv[2]
pe = pefile.PE(src, fast_load=True); d = bytearray(pe.__data__); base = pe.OPTIONAL_HEADER.ImageBase
def patch(va, old, new):
    at = pe.get_offset_from_rva(va - base); old = bytes.fromhex(old)
    assert d[at:at + len(old)] == old, (hex(va), d[at:at + len(old)].hex())
    d[at:at + len(old)] = new + b'\x90' * (len(old) - len(new))
# inventory: x was left + width - 1 - 8 * len, now left + 1
patch(0x1072f927, '8bcfe88229000003f08d0cdd0000000083caff2bd103f2', asm('inc esi', 0))
# shortcut bar: x was (4 - len) * 8, now 1; y 22 -> 21 so that the outline fits
patch(0x1078091a, '6a16b8040000002bc6c1e00350', asm('push 0x15; push 1', 0))
# the digit picture: our own package instead of the client's
OLD, NEW = 'BranchSys2.UI.ShortCutNumber_small'.encode('utf-16le'), 'SypherCount.Num'.encode('utf-16le')
assert d.count(OLD) == 1
at = d.find(OLD); d[at:at + len(OLD)] = NEW.ljust(len(OLD), b'\0')
open(out, 'wb').write(d)
print('written', out)
