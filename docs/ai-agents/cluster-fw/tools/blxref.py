#!/usr/bin/env python3
"""blxref.py <image> <base> <addr> [<addr>…] — где код (Thumb) вызывает функции по адресу (bl/blx)."""
import struct, sys
img = open(sys.argv[1], "rb").read(); base = int(sys.argv[2], 16)
want = {int(a, 16) & ~1 for a in sys.argv[3:]}
hits = {}
for i in range(0, len(img) - 3, 2):
    h1, h2 = struct.unpack(">HH", img[i:i + 4])
    if 0xF000 <= h1 <= 0xF7FF and (0xD000 <= h2 <= 0xFFFF or 0xE800 <= h2 <= 0xEFFF):
        off = ((h1 & 0x7FF) << 12) | ((h2 & 0x7FF) << 1)
        if off & 0x400000:
            off -= 0x800000
        target = (base + i + 4 + off) & ~1
        if target in want:
            hits.setdefault(target, []).append(base + i)
for t in sorted(want):
    print("%05X <- %s" % (t, " ".join("%05X" % h for h in hits.get(t, [])[:40]) or "-"))
