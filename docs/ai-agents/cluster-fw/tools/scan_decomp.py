"""Scans a Ghidra decompilation export of the cluster image: resolves DAT_ literal references to their values
and prints functions that touch RAM, peripherals (0xE0000000+) or given constants.

usage: python3 -I scan_decomp.py <decomp.c> <image> [constants in hex, comma separated]
"""
import collections, re, sys
src, img = open(sys.argv[1], encoding="utf-8", errors="replace").read(), open(sys.argv[2], "rb").read()
BASE = 0x5000
want = [int(c, 16) for c in sys.argv[3].split(",")] if len(sys.argv) > 3 else []
parts = re.split(r"\n// ===== (FUN_[0-9a-f]+) (\S+) size=(\d+)\n", src)
bodies = {}
for i in range(1, len(parts), 4):
    bodies[parts[i]] = (int(parts[i + 2]), parts[i + 3])
def val(addr):
    off = addr - BASE
    if 0 <= off <= len(img) - 4:
        return int.from_bytes(img[off:off + 4], "big")
    return None
ram = collections.Counter(); per = collections.Counter(); hit = collections.defaultdict(list)
per_users = collections.defaultdict(set)
for name, (size, b) in bodies.items():
    dats = set(int(a, 16) for a in re.findall(r"DAT_([0-9a-f]{8})", b))
    vals = set(v for v in (val(a) for a in dats) if v is not None)
    for v in vals:
        if 0x20000000 <= v < 0x20020000: ram[v] += 1
        if 0xE0000000 <= v < 0xE0100000:
            per[v] += 1; per_users[v].add(name)
        if v in want: hit[v].append(name)
print("functions:", len(bodies), "| bad:", sum(1 for s, b in bodies.values() if "Bad instruction" in b))
pages = collections.Counter()
for v, n in ram.items(): pages[v >> 12] += n
print("RAM constants: %d distinct, by 4 KB page: %s" % (len(ram), " ".join("%03X:%d" % (p, n) for p, n in sorted(pages.items()))))
print("peripheral constants: %d distinct" % len(per))
for v, n in sorted(per.items()):
    print("  %08X x%-3d %s" % (v, n, " ".join(sorted(per_users[v])[:6])))
for w in want:
    print("%s: %s" % ("%#x" % w, " ".join(hit[w][:20])))
