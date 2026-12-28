"""Prints decompiled functions from the Ghidra export of the cluster image with their literal references resolved.

usage: python3 -I fn.py <decomp.c> <image> <addr>[,<addr>...]      (odd addresses lose the Thumb bit)
       python3 -I fn.py <decomp.c> <image> -x <addr>[,<addr>...]   (list functions calling the given ones)

DAT_xxxxxxxx references become DAT_xxxxxxxx=0xvalue; a value that points into the image is followed by the
string or the 8 bytes found there. The first run builds <decomp.c>.idx next to the export.
"""
import os, re, struct, sys

src_path, img_path = sys.argv[1], sys.argv[2]
BASE = 0x5000
img = open(img_path, "rb").read()
idx_path = src_path + ".idx"
if not os.path.exists(idx_path):
    out = []
    with open(src_path, "rb") as f:
        pos = 0
        for line in f:
            m = re.match(rb"// ===== (FUN_[0-9a-f]+) (\S+) size=(\d+)\n", line)
            if m:
                out.append((int(m.group(1)[4:], 16), pos, m.group(2).decode()))
            pos += len(line)
    with open(idx_path, "w") as f:
        for a, p, mode in out:
            f.write("%x %d %s\n" % (a, p, mode))
index = {}
for line in open(idx_path):
    a, p, mode = line.split()
    index[int(a, 16)] = (int(p), mode)
starts = sorted(index)


def body(addr):
    if addr not in index:
        return None
    pos = index[addr][0]
    with open(src_path, "rb") as f:
        f.seek(pos)
        lines = []
        first = f.readline()
        while True:
            line = f.readline()
            if not line or line.startswith(b"// ===== FUN_"):
                break
            lines.append(line)
        return first + b"".join(lines)


def describe(v):
    off = v - BASE
    if not 0 <= off < len(img):
        return ""
    raw = img[off:off + 40]
    s = raw.split(b"\x00")[0]
    if len(s) >= 3 and all(0x20 <= c < 0x7F or c >= 0xB0 for c in s):
        return ' "%s"' % s.decode("cp1252", "replace")
    if v >= BASE and any(raw[:8]):
        return " [%s]" % raw[:8].hex()
    return ""


need_callers = None
args = sys.argv[3:]
if args and args[0] == "-x":
    need_callers = [int(a, 16) & ~1 for a in args[1].split(",")]
else:
    for a in args[0].split(","):
        addr = int(a, 16) & ~1
        b = body(addr)
        if b is None:
            print("// no function at %#x" % addr)
            continue
        text = b.decode("utf-8", "replace")
        if index[addr][1] == "arm?" and False:
            pass

        def sub(m):
            v = int.from_bytes(img[int(m.group(1), 16) - BASE:int(m.group(1), 16) - BASE + 4], "big") \
                if 0 <= int(m.group(1), 16) - BASE <= len(img) - 4 else None
            return m.group(0) if v is None else "%s=0x%X%s" % (m.group(0), v, describe(v))

        text = re.sub(r"DAT_([0-9a-f]{8})", sub, text)
        text = re.sub(r"\n\s*\n", "\n", text)
        sys.stdout.write(text)
        print()
    sys.exit(0)

# caller search
names = ["FUN_%08x" % a for a in need_callers]
pos = 0
with open(src_path, "rb") as f:
    cur = None
    for line in f:
        m = re.match(rb"// ===== (FUN_[0-9a-f]+) (\S+) size=(\d+)\n", line)
        if m:
            cur = m.group(1).decode()
            continue
        for n in names:
            if n.encode() + b"(" in line or n.encode() + b")" in line:
                print("%s <- %s: %s" % (n, cur, line.decode("utf-8", "replace").strip()))
