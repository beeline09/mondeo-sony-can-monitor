"""Who reads and writes the fields of a RAM struct in the Ghidra export (resolves DAT_ literal bases, local aliases of
them and +- offsets).

usage: python3 -I fieldxref.py <decomp.c> <image> <lo> <hi>      RAM byte range [lo, hi); prints per function: FIELD=R/W
A field is named by its address (AD38 … for 0x4000AD38); W = an assignment through the pointer in the same statement.
"""
import re, sys
src_path, img_path, lo, hi = sys.argv[1], sys.argv[2], int(sys.argv[3], 0), int(sys.argv[4], 0)
BASE = 0x5000
img = open(img_path, "rb").read()
src = open(src_path).read()
cache = {}


def lit(a):
    if a not in cache:
        off = a - BASE
        cache[a] = int.from_bytes(img[off:off + 4], "big") if 0 <= off <= len(img) - 4 else None
    return cache[a]


parts = re.split(r"^// ===== (FUN_[0-9a-f]+) ", src, flags=re.M)
ALIAS = re.compile(r"^\s*(?:(?:undefined\d?|int|uint|char|byte|short|ushort|void) \* *)?(?<!=)(\w+) = (?:\([^)]*\) *)?DAT_([0-9a-f]{8});")
ACC = re.compile(r"(?<![0-9a-f\w])(?:DAT_([0-9a-f]{8})|(\w+)|0x(400[0-9a-f]{5}))"
                 r"((?:\s*\+\s*-?(?:0x[0-9a-f]+|\d+)|\s*-\s*(?:0x[0-9a-f]+|\d+)|\[\s*-?\d+\s*\])*)")
OFF = re.compile(r"\+\s*(-?(?:0x[0-9a-f]+|\d+))|-\s*(0x[0-9a-f]+|\d+)|\[\s*(-?\d+)\s*\]")
WRITE = re.compile(r"\s*\)?\s*(\|=|&=|\+=|-=|\^=|<<=|>>=|=[^=])")
rows = {}
for i in range(1, len(parts), 2):
    fn = parts[i][-6:]
    alias = {}
    for line in parts[i + 1].splitlines():
        m = ALIAS.match(line)
        if m and lit(int(m.group(2), 16)) is not None:
            alias[m.group(1)] = lit(int(m.group(2), 16))
        for m in ACC.finditer(line):
            if m.group(1):
                base = lit(int(m.group(1), 16))
            elif m.group(2):
                base = alias.get(m.group(2))
            else:
                base = int(m.group(3), 16)
            if base is None:
                continue
            off = 0
            for tok in OFF.findall(m.group(4)):
                if tok[0]:
                    off += int(tok[0], 0)
                elif tok[1]:
                    off -= int(tok[1], 0)
                elif tok[2]:
                    off += int(tok[2]) * 4
            addr = base + off
            if lo <= addr < hi:
                kind = "W" if WRITE.match(line, m.end()) else "R"
                rows.setdefault(fn, {}).setdefault(addr, set()).add(kind)
for fn in sorted(rows):
    print(fn, " ".join("%04X%s" % (a & 0xFFFF, "".join(sorted(rows[fn][a]))) for a in sorted(rows[fn])))
