"""Lists the string literals referenced by the functions of the Ghidra export whose entries fall in an address range.

usage: python3 -I strrange.py <decomp.c>.idx <decomp.c> <image> <lo> <hi> [min length]
"""
import os, re, sys

idx_path, src_path, img_path = sys.argv[1], sys.argv[2], sys.argv[3]
lo, hi = int(sys.argv[4], 16), int(sys.argv[5], 16)
minlen = int(sys.argv[6]) if len(sys.argv) > 6 else 3
BASE = 0x5000
img = open(img_path, "rb").read()
funcs = []
for line in open(idx_path):
    a, p, mode = line.split()
    if lo <= int(a, 16) < hi:
        funcs.append((int(a, 16), int(p)))
out = []
with open(src_path, "rb") as f:
    for a, pos in funcs:
        f.seek(pos)
        first = f.readline()
        body = []
        while True:
            line = f.readline()
            if not line or line.startswith(b"// ===== FUN_"):
                break
            body.append(line)
        text = b"".join(body).decode("utf-8", "replace")
        seen = set()
        for m in re.finditer(r"DAT_([0-9a-f]{8})", text):
            d = int(m.group(1), 16)
            if d in seen:
                continue
            seen.add(d)
            off = d - BASE
            if not 0 <= off < len(img) - 4:
                continue
            v = int.from_bytes(img[off:off + 4], "big")
            so = v - BASE
            if not 0 <= so < len(img):
                continue
            raw = img[so:so + 80].split(b"\x00")[0]
            if len(raw) >= minlen and all(0x20 <= c < 0x7F or c >= 0xA0 for c in raw):
                out.append((a, v, raw.decode("cp1252", "replace")))
print("functions in range: %d, strings: %d" % (len(funcs), len(out)))
for a, v, s in out:
    print("FUN_%05x  @%05X  \"%s\"" % (a, v, s))
