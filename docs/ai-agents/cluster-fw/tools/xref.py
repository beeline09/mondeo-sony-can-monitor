"""Cross-reference index over the Ghidra export of the cluster image.

usage: python3 -I xref.py <decomp.c> <image> build
       python3 -I xref.py <decomp.c> <image> ram <addr>[,<addr>...]   functions whose literals hit the address
       python3 -I xref.py <decomp.c> <image> call <addr>[,<addr>...]  callers of the function
       python3 -I xref.py <decomp.c> <image> val <value>[,<value>...] functions using the constant

`build` writes <decomp.c>.xref (funcaddr value ...) and <decomp.c>.callers (callee caller ...).
"""
import os, re, sys

src_path, img_path, cmd = sys.argv[1], sys.argv[2], sys.argv[3]
BASE = 0x5000
img = open(img_path, "rb").read()
xr_path, cl_path = src_path + ".xref", src_path + ".callers"


def val(addr):
    off = addr - BASE
    return int.from_bytes(img[off:off + 4], "big") if 0 <= off <= len(img) - 4 else None


if cmd == "build":
    xr, cl = [], []
    cur = None
    with open(src_path, "rb") as f:
        for line in f:
            if line.startswith(b"// ===== FUN_"):
                cur = int(line[14:22], 16)
                continue
            if cur is None:
                continue
            for m in re.finditer(rb"DAT_([0-9a-f]{8})", line):
                v = val(int(m.group(1), 16))
                if v is not None:
                    xr.append((cur, v))
            for m in re.finditer(rb"FUN_([0-9a-f]{8})\(", line):
                cl.append((int(m.group(1), 16), cur))
    with open(xr_path, "w") as f:
        for a, v in xr:
            f.write("%x %x\n" % (a, v))
    with open(cl_path, "w") as f:
        for c, a in sorted(set(cl)):
            f.write("%x %x\n" % (c, a))
    print("xref lines:", len(xr), "callers lines:", len(cl))
    sys.exit(0)

want = set(int(a, 16) for a in sys.argv[4].split(","))
path = {"ram": xr_path, "val": xr_path, "call": cl_path}[cmd]
hits = {}
with open(path) as f:
    for line in f:
        a, v = (int(x, 16) for x in line.split())
        key = v if cmd == "call" else a
        if cmd == "call":
            if v in want:
                hits.setdefault(v, set()).add(a)
        elif v in want:
            hits.setdefault(v, set()).add(a)
for w in sorted(want):
    print("%08X <- %s" % (w, " ".join("FUN_%05x" % h for h in sorted(hits.get(w, ()))) or "-"))
