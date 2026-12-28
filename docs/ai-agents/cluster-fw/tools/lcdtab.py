"""Таблицы дисплея: 256 × u32; на контроллер уходят байты 3 и 2 каждого слова (адрес i = 0…255 — в старшем байте слова).
usage: lcdtab.py <bin> <base-hex-адрес-в-образе>...     — печатает таблицы как ASCII-растр (байт 3 — банк А, байт 2 — банк Б)
       lcdtab.py ram <dump.bin> <offset>...               — то же для дампа ОЗУ (смещения в дампе)"""
import struct, sys
path = sys.argv[1]
data = open(path, "rb").read()
offs = [int(x, 0) for x in sys.argv[2:]]
if path != "ram":
    offs = [o - 0x5000 for o in offs]
for off in offs:
    entries = struct.unpack(">256I", data[off:off + 1024])
    hi = bytes((e >> 24) & 0xFF for e in entries)
    lo = bytes((e >> 16) & 0xFF for e in entries)
    nz = sum(1 for e in entries if e)
    print("== %s: ненулевых слов %d из 256; первые слова: %s" % (sys.argv[2 + offs.index(off)], nz, " ".join("%08X" % e for e in entries[:6])))
    for name, bank in (("байт 3", hi), ("байт 2", lo)):
        print("  -- %s" % name)
        for row in range(8):
            print("   " + "".join("#" if (b >> row) & 1 else "." for b in bank))
