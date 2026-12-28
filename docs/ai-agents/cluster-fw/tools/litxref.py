#!/usr/bin/env python3
"""litxref.py ОБРАЗ БАЗА АДРЕС… — кто ссылается на адрес: указатели (32 бита, big-endian, как их хранит приборка) в образе
и команды LDR Rt,[PC,#imm] (Thumb, big-endian), читающие эти указатели; печатает адреса команд. Адрес — в пространстве образа (0x5000…)."""
import struct, sys
img = open(sys.argv[1], "rb").read()
base = int(sys.argv[2], 16)
ptr = {}
for off in range(0, len(img) - 3):
    v = struct.unpack_from(">I", img, off)[0]
    if base <= v < base + len(img):
        ptr.setdefault(v, []).append(base + off)
ldr = {}
for off in range(0, len(img) - 1, 2):
    hw = struct.unpack_from(">H", img, off)[0]
    if hw & 0xF800 == 0x4800:
        a = base + off
        tgt = ((a + 4) & ~3) + (hw & 0xFF) * 4
        ldr.setdefault(tgt, []).append(a)
for arg in sys.argv[3:]:
    addr = int(arg, 16)
    print("%05X:" % addr)
    for slot in ptr.get(addr, []):
        refs = ["%05X" % x for x in ldr.get(slot, [])]
        print("   указатель в %05X ← LDR %s" % (slot, " ".join(refs) if refs else "(нет)"))
