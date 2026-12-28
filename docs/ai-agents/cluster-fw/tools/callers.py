"""Who calls whom in the Ghidra export of the cluster image.

usage: python3 -I callers.py <decomp.c> <fn>[,<fn>...]     functions calling each of the listed functions
       python3 -I callers.py <decomp.c> -callees <fn>       functions the given function calls
Addresses are six hex digits without FUN_ (e.g. 64598).
"""
import re, sys

src = open(sys.argv[1]).read()
HEAD = re.compile(r"^// ===== FUN_([0-9a-f]{8}) arm\? size=(\d+)", re.M)
heads = [(m.start(), m.group(1)[-6:].lstrip("0") or "0", int(m.group(2))) for m in HEAD.finditer(src)]
starts = [h[0] for h in heads]
CALL = re.compile(r"\b(?:thunk_)?FUN_([0-9a-f]{8})\b")

def fn_of(pos):
    import bisect
    i = bisect.bisect_right(starts, pos) - 1
    return heads[i][1] if i >= 0 else None

if sys.argv[2] == "-callees":
    a = sys.argv[3].lstrip("0") or "0"
    for i, h in enumerate(heads):
        if h[1] == a:
            end = heads[i + 1][0] if i + 1 < len(heads) else len(src)
            out = []
            for m in CALL.finditer(src[h[0]:end]):
                c = m.group(1)[-6:].lstrip("0") or "0"
                if c != a and c not in out:
                    out.append(c)
            print("FUN_%s (%d bytes) calls: %s" % (a, h[2], " ".join(out)))
            break
    sys.exit(0)

index = {}
for m in CALL.finditer(src):
    c = m.group(1)[-6:].lstrip("0") or "0"
    index.setdefault(c, []).append(m.start())
for want in sys.argv[2].split(","):
    w = want.lstrip("0") or "0"
    who = {}
    for pos in index.get(w, []):
        f = fn_of(pos)
        if f and f != w:
            who[f] = who.get(f, 0) + 1
    print("FUN_%s <- %s" % (w, " ".join("%s(%d)" % kv for kv in sorted(who.items())) or "nobody"))
