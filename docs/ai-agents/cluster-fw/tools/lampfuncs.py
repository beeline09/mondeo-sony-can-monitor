#!/usr/bin/env python3
"""usage: lampfuncs.py ADDR [ADDR …] — для байта состояния лампы (0x40007Axx): функции, которые на него ссылаются,
с размером (по заголовкам decomp.c) и первой записью в этот байт — чтобы отличить логику от геттеров-обнулялок.
Запуск из build/cluster-fw: python3 -I tools/lampfuncs.py 40007A46"""
import re
import subprocess
import sys

RAMXREF = ["python3", "-I", "tools/ramxref.py", "out/decomp.c", "img/1122-preFL-main.bin", "ram"]
sizes = {}
cur = None
for line in open("out/decomp.c", encoding="utf-8", errors="replace"):
    m = re.match(r"// ===== FUN_([0-9a-f]{8}) arm\? size=(\d+)", line)
    if m:
        cur = m.group(1)
        sizes[int(cur, 16)] = int(m.group(2))
for addr in sys.argv[1:]:
    lo = int(addr, 16)
    hi = lo + 1
    out = subprocess.run(RAMXREF + ["%X" % lo, "%X" % hi], capture_output=True, text=True).stdout
    names = sorted(set(re.findall(r"FUN_([0-9a-f]+)", out)))
    print("== %s: %d функций" % (addr, len(names)))
    for n in names:
        print("   FUN_%s  size=%s" % (n, sizes.get(int(n, 16), "?")))
