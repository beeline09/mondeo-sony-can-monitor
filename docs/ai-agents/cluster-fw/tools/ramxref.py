"""Address-aware RAM cross-reference over the Ghidra export of the cluster image.

usage: python3 -I ramxref.py <decomp.c> <image> build
       python3 -I ramxref.py <decomp.c> <image> ram <lo> <hi>        functions touching RAM in [lo, hi)
       python3 -I ramxref.py <decomp.c> <image> fn <addr>[,<addr>...]  RAM addresses touched by the function

Unlike xref.py this resolves `DAT_xxxxxxxx + 0x1a` forms to the effective address, so struct fields reached
through a base pointer (0x4000A03C + 0x1a) are found, along with direct 0x4000xxxx / DAT_4000xxxx forms.
"""
import re, sys

src_path, img_path, cmd = sys.argv[1], sys.argv[2], sys.argv[3]
BASE = 0x5000
img = open(img_path, "rb").read()
db_path = src_path + ".ramxref"
LO, HI = 0x40000000, 0x40020000
# DAT_xxxxxxxx, optionally followed by + 0xNN / - 0xNN / + NN as in the decompiler's pointer arithmetic
PAT = re.compile(r"DAT_([0-9a-f]{8})(?:\s*\+\s*(0x[0-9a-f]+|\d+)|\s*-\s*(0x[0-9a-f]+|\d+))?")
PAT_DIRECT = re.compile(r"(?<![0-9a-f])0x(400[0-9a-f]{5})(?![0-9a-f])")
PAT_DATRAM = re.compile(r"DAT_(4000[0-9a-f]{3})")


def lit(a):
    off = a - BASE
    return int.from_bytes(img[off:off + 4], "big") if 0 <= off <= len(img) - 4 else None


def addrs(text):
    out = set()
    for m in PAT.finditer(text):
        v = lit(int(m.group(1), 16))
        if v is None or not LO <= v < HI:
            continue
        out.add(v)
        if m.group(2):
            out.add(v + int(m.group(2), 0))
        if m.group(3):
            out.add(v - int(m.group(3), 0))
    for m in PAT_DIRECT.finditer(text):
        out.add(int(m.group(1), 16))
    for m in PAT_DATRAM.finditer(text):
        out.add(int(m.group(1), 16))
    return set(a for a in out if LO <= a < HI)


if cmd == "build":
    cur, body, db = None, [], {}

    def flush():
        if cur is not None:
            a = addrs("\n".join(body))
            if a:
                db[cur] = a

    with open(src_path, "rb") as f:
        for line in f:
            if line.startswith(b"// ===== FUN_"):
                flush()
                cur = int(line[14:22], 16)
                body = []
            else:
                body.append(line.decode("utf-8", "replace"))
    flush()
    with open(db_path, "w") as f:
        for a in sorted(db):
            f.write("%x %s\n" % (a, " ".join("%x" % x for x in sorted(db[a]))))
    print("functions with RAM refs: %d" % len(db))
    sys.exit(0)

db = {}
for line in open(db_path):
    p = line.split()
    db[int(p[0], 16)] = set(int(x, 16) for x in p[1:])

if cmd == "ram":
    lo, hi = int(sys.argv[4], 16), int(sys.argv[5], 16)
    for a in sorted(db):
        hit = [x for x in sorted(db[a]) if lo <= x < hi]
        if hit:
            print("FUN_%05x: %s" % (a, " ".join("%X" % x for x in hit)))
elif cmd == "fn":
    for a in (int(x, 16) & ~1 for x in sys.argv[4].split(",")):
        print("FUN_%05x: %s" % (a, " ".join("%X" % x for x in sorted(db.get(a, ())))))
