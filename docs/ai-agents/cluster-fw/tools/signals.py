"""Rebuilds the cluster's CAN signal layer from the Ghidra export of the firmware image.

usage: python3 -I signals.py <decomp.c> build
       python3 -I signals.py <decomp.c> msg <raw buffer hex>     copy-out of one message and the getters of its fields
       python3 -I signals.py <decomp.c> field <addr hex>         copy-out lines and getters touching one RAM address
       python3 -I signals.py <decomp.c> getters <lo> <hi>        getters whose value lies in [lo, hi)
       python3 -I signals.py <decomp.c> who <fn>[,<fn>...]       callers of the functions (from .callers)

Layer 1: raw frame buffers (0x40006ED2..0x400070EE) filled by the CAN driver.
Layer 2: "copy-out" functions run on the RX event bit and unpack frame bits into signal structs.
Layer 3: generated "getters" hand one field and its status byte to the application: FUN(&out) -> status.
The decompiler hides addresses behind local aliases (iVar3 + 0x2d), so address expressions are evaluated
symbolically against the alias table of each function.
"""
import re, sys

src_path, cmd = sys.argv[1], sys.argv[2]
BASE = 0x5000
RAW_LO, RAW_HI = 0x40006ED2, 0x400070EE
LO, HI = 0x40000000, 0x40020000
idx_path, img_path = src_path + ".idx", src_path.replace("out/decomp.c", "img/1122-preFL-main.bin")
TYPES = r"(?:undefined[1248]?|char|byte|bool|short|ushort|int|uint|long|ulong|longlong|code|void)"
PAT_CAST = re.compile(r"\(\s*" + TYPES + r"\s*\*?\s*\*?\s*\)")
PAT_DAT = re.compile(r"DAT_([0-9a-f]{8})(?!=)")
PAT_DATVAL = re.compile(r"DAT_[0-9a-f]{8}=0x([0-9A-F]{8})")
PAT_NUM = r"(?:0x[0-9A-Fa-f]+|\d+)"
img = open(img_path, "rb").read()


def lit(a):
    off = a - BASE
    return int.from_bytes(img[off:off + 4], "big") if 0 <= off <= len(img) - 4 else None


def resolve(text):
    return PAT_DAT.sub(lambda m: m.group(0) if lit(int(m.group(1), 16)) is None
                       else "%s=0x%X" % (m.group(0), lit(int(m.group(1), 16))), text)


def value(expr, aliases):
    """Numeric value of an address expression, or None when it depends on unknowns."""
    e = PAT_DATVAL.sub(lambda m: str(int(m.group(1), 16)), expr)
    e = re.sub(r"\((?:int|uint|char|byte|short|ushort|longlong)\)", "", e)
    e = re.sub(r"\b[A-Za-z_]\w*\b", lambda m: str(aliases[m.group(0)]) if m.group(0) in aliases else "\x00", e)
    if "\x00" in e or not re.fullmatch(r"[0-9a-fA-Fx+\-*/() <>]*", e):
        return None
    try:
        return eval(e, {"__builtins__": {}}, {})
    except Exception:
        return None


def derefs(expr, aliases):
    """RAM addresses read by `*(EXPR)` or `*DAT_x=0xB` inside an expression."""
    out = []
    for m in re.finditer(r"\*\s*\(\s*([^()]+?)\s*\)", expr):
        a = value(m.group(1), aliases)
        if a is not None and LO <= a < HI:
            out.append(a)
    for m in re.finditer(r"\*\s*(DAT_[0-9a-f]{8}=0x[0-9A-F]{8}(?:\s*[+\-]\s*" + PAT_NUM + r")?)", expr):
        a = value(m.group(1), aliases)
        if a is not None and LO <= a < HI:
            out.append(a)
    return out


def analyse(text):
    """Walks the statements in order; returns (writes, reads, returns, prov, aliases)."""
    aliases, prov = {}, {}
    writes, reads, returns = [], [], []
    esize = {}
    for m in re.finditer(r"\b(undefined1|char|byte|bool|undefined2|short|ushort|undefined4|int|uint|long|undefined8|longlong)\s*\*\s*([A-Za-z_]\w*)\s*[;=,)]", text):
        esize[m.group(2)] = {"undefined1": 1, "char": 1, "byte": 1, "bool": 1, "undefined2": 2, "short": 2, "ushort": 2,
                             "undefined4": 4, "int": 4, "uint": 4, "long": 4, "undefined8": 8, "longlong": 8}[m.group(1)]
    text = re.sub(r"/\*.*?\*/", " ", text, flags=re.S)
    text = re.sub(r"//[^\n]*", " ", text)
    text = text[text.index("{") + 1:] if "{" in text else text      # drop the signature
    for st in text.split(";"):
        st = PAT_CAST.sub(" ", st)
        st = re.sub(r"\s+", " ", st).strip(" {}")
        st = re.sub(r"^(?:else\s+)?(?:LAB_[0-9a-f]+:\s*)?", "", st)
        st = re.sub(r"^(?:do|while|if|for|switch)\b.*?:\s*", "", st, flags=re.S) if st.startswith(("if", "while", "for", "switch", "else")) else st
        if not st or st in ("return", "break", "else"):
            continue
        m = re.match(r"^\*\s*\((.*)\)\s*=\s*(.+)$", st)
        if m:
            a = value(m.group(1), aliases)
            if a is not None and LO <= a < HI:
                writes.append((a, m.group(2), dict(prov)))
            reads += derefs(m.group(2), aliases)
            continue
        m = re.match(r"^\*\s*(DAT_[0-9a-f]{8}=0x[0-9A-F]{8}(?:\s*[+\-]\s*" + PAT_NUM + r")?)\s*=\s*(.+)$", st)
        if m:
            a = value(m.group(1), aliases)
            if a is not None and LO <= a < HI:
                writes.append((a, m.group(2), dict(prov)))
            reads += derefs(m.group(2), aliases)
            continue
        m = re.match(r"^\*\s*([A-Za-z_]\w*)\s*=\s*(.+)$", st)
        if m:
            name, rhs = m.group(1), m.group(2)
            if name == "param_1":
                reads += derefs(rhs, aliases)
                mm = re.match(r"^\*\s*\((.*)\)$", rhs) or re.match(r"^\*\s*(DAT_[0-9a-f]{8}=0x[0-9A-F]{8}(?:\s*[+\-]\s*" + PAT_NUM + r")?)$", rhs)
                if mm:
                    a = value(mm.group(1), aliases)
                    if a is not None and LO <= a < HI:
                        writes.append((a, "<out>", dict(prov)))
            elif name in aliases:
                writes.append((aliases[name], rhs, dict(prov)))
            reads += derefs(rhs, aliases)
            continue
        m = re.match(r"^(?:thunk_)?FUN_0006b3b8\s*\(\s*param_1\s*,\s*(.+?)\s*,\s*(\d+)\s*\)$", st)
        if m:
            a = value(m.group(1), aliases)
            if a is not None and LO <= a < HI:
                writes.append((a, "<out>", dict(prov)))
            continue
        m = re.match(r"^return\s+(.+)$", st)
        if m:
            expr = m.group(1)
            reads += derefs(expr, aliases)
            mi = re.match(r"^([A-Za-z_]\w*)$", expr)
            if mi and len(prov.get(mi.group(1), ())) == 1:
                returns.append(prov[mi.group(1)][0])
            mi = re.match(r"^([A-Za-z_]\w*)\s*\[\s*(\d+)\s*\]$", expr)
            if mi and mi.group(1) in aliases:
                returns.append(aliases[mi.group(1)] + int(mi.group(2)) * esize.get(mi.group(1), 1))
            mm = re.match(r"^\*\s*\((.*)\)$", expr) or re.match(r"^\*\s*(DAT_[0-9a-f]{8}=0x[0-9A-F]{8}(?:\s*[+\-]\s*" + PAT_NUM + r")?)$", expr)
            if mm:
                a = value(mm.group(1), aliases)
                if a is not None and LO <= a < HI:
                    returns.append(a)
            continue
        m = re.match(r"^(?:" + TYPES + r"\s+)*\**\s*([A-Za-z_]\w*)\s*=\s*(.+)$", st)
        if m:
            name, rhs = m.group(1), m.group(2)
            srcs = derefs(rhs, aliases)
            reads += srcs
            v = value(rhs, aliases)
            if v is not None:
                aliases[name] = v
                prov.pop(name, None)
                if LO <= v < HI and PAT_DATVAL.search(rhs):
                    reads.append(v)      # pointer to RAM taken from a literal
            else:
                aliases.pop(name, None)
                # a raw buffer reached through a literal (also as DAT[k] / alias[k] forms) still identifies the message
                for mm in PAT_DATVAL.finditer(rhs):
                    reads.append(int(mm.group(1), 16))
                for mm in re.finditer(r"\*?\b([A-Za-z_]\w*)\s*\[\s*(\d+)\s*\]", rhs):
                    if mm.group(1) in aliases:
                        srcs.append(aliases[mm.group(1)] + int(mm.group(2)) * esize.get(mm.group(1), 1))
                if srcs and not re.search(r"FUN_", rhs):
                    prov[name] = sorted(set(srcs))
                else:
                    # arithmetic on already-traced scalars keeps the provenance (status byte | 2, ...)
                    ids = set(re.findall(r"\b[A-Za-z_]\w*\b", rhs))
                    if ids and not re.search(r"FUN_", rhs) and all(i in prov for i in ids):
                        prov[name] = sorted(set(x for i in ids for x in prov[i]))
                    else:
                        prov.pop(name, None)
    return writes, reads, returns, prov, aliases


def annotate(rhs, prov, aliases):
    def sub(m):
        n = m.group(0)
        if n in prov:
            return "%s{%s}" % (n, ",".join("%X" % a for a in prov[n]))
        if n in aliases:
            return "%s{%X}" % (n, aliases[n])
        return n
    rhs = PAT_DATVAL.sub(lambda m: "DAT{%X}" % int(m.group(1), 16), rhs)
    rhs = re.sub(r"DAT_[0-9a-f]{8}", "DAT", rhs)
    return re.sub(r"\b[A-Za-z_]\w*\b", sub, rhs)


def load_funcs():
    funcs = []
    for line in open(idx_path):
        a, p, mode = line.split()
        funcs.append((int(a, 16), int(p)))
    return funcs, [f[0] for f in funcs]


if cmd == "build":
    funcs, order = load_funcs()
    getters, copyouts = {}, {}
    with open(src_path, "rb") as f:
        for a, p in funcs:
            f.seek(p)
            first = f.readline().decode("utf-8", "replace")
            m = re.search(r"size=(\d+)", first)
            size = int(m.group(1)) if m else 0
            if size == 0 or size > 1200:
                continue
            body = []
            while True:
                line = f.readline()
                if not line or line.startswith(b"// ===== FUN_"):
                    break
                body.append(line.decode("utf-8", "replace"))
                if len(body) > 800:
                    body = []
                    break
            if not body:
                continue
            writes, reads, returns, prov, aliases = analyse(resolve("".join(body)))
            outs = [w[0] for w in writes if w[1] == "<out>"]
            if size <= 24 and len(outs) == 1 and len(returns) == 1:
                getters[a] = (outs[0], returns[0], size)
            raws = set(x for x in reads if RAW_LO <= x < RAW_HI)
            if raws:
                fw = [(adr, annotate(rhs, pv, aliases)) for adr, rhs, pv in writes
                      if adr not in raws and rhs != "<out>"]
                copyouts[a] = (sorted(raws), fw, {k: v for k, v in aliases.items()})
    with open(src_path + ".signals", "w") as f:
        for a in sorted(getters):
            f.write("G %x %x %x %d\n" % (a, getters[a][0], getters[a][1], getters[a][2]))
        for a in sorted(copyouts):
            raws, fw, al = copyouts[a]
            f.write("C %x %s\n" % (a, " ".join("%x" % r for r in raws)))
            for adr, rhs in fw:
                f.write("F %x %x %s\n" % (a, adr, rhs))
            for k in sorted(al):
                f.write("A %x %s %x\n" % (a, k, al[k]))
    print("getters: %d, copy-out functions: %d" % (len(getters), len(copyouts)))
    sys.exit(0)

getters, copyofs, fields, callers = {}, {}, {}, {}
for line in open(src_path + ".signals"):
    if line.startswith("F "):
        p = line.split(None, 3)
        fields.setdefault(int(p[1], 16), []).append((int(p[2], 16), p[3].strip()))
        continue
    p = line.split()
    if p[0] == "G":
        getters[int(p[1], 16)] = (int(p[2], 16), int(p[3], 16))
    elif p[0] == "C":
        copyofs[int(p[1], 16)] = set(int(x, 16) for x in p[2].split())
for line in open(src_path + ".callers"):
    c, a = (int(x, 16) for x in line.split())
    callers.setdefault(c, set()).add(a)


def show_getters(addr):
    for g in sorted(getters):
        if getters[g][0] == addr:
            users = " ".join("FUN_%05x" % u for u in sorted(callers.get(g, ()))) or "-"
            print("       getter FUN_%05x (status %X) <- %s" % (g, getters[g][1], users))


if cmd == "msg":
    buf = int(sys.argv[3], 16)
    for a in sorted(copyofs):
        if buf in copyofs[a]:
            print("copy-out FUN_%05x (raw %s) <- %s" % (a, " ".join("%X" % r for r in sorted(copyofs[a])),
                                                        " ".join("FUN_%05x" % u for u in sorted(callers.get(a, ()))) or "-"))
            for adr, rhs in fields.get(a, []):
                print("  %08X <- %s" % (adr, rhs[:120]))
                show_getters(adr)
elif cmd == "field":
    d = int(sys.argv[3], 16)
    for a in sorted(fields):
        for adr, rhs in fields[a]:
            if adr == d:
                print("copy-out FUN_%05x (raw %s): %08X <- %s" % (a, " ".join("%X" % r for r in sorted(copyofs[a])), adr, rhs[:120]))
    show_getters(d)
elif cmd == "getters":
    lo, hi = int(sys.argv[3], 16), int(sys.argv[4], 16)
    for g in sorted(getters):
        if lo <= getters[g][0] < hi:
            users = " ".join("FUN_%05x" % u for u in sorted(callers.get(g, ()))) or "-"
            print("FUN_%05x: value %08X status %08X <- %s" % (g, getters[g][0], getters[g][1], users))
elif cmd == "who":
    for x in sys.argv[3].split(","):
        c = int(x, 16) & ~1
        print("FUN_%05x <- %s" % (c, " ".join("FUN_%05x" % u for u in sorted(callers.get(c, ()))) or "-"))
elif cmd == "dbg":
    import bisect
    funcs, order = load_funcs()
    for x in sys.argv[3].split(","):
        a = int(x, 16) & ~1
        i = bisect.bisect_left(order, a)
        if order[i] != a:
            print("no function at %x" % a)
            continue
        with open(src_path, "rb") as f:
            f.seek(funcs[i][1])
            f.readline()
            body = []
            while True:
                line = f.readline()
                if not line or line.startswith(b"// ===== FUN_"):
                    break
                body.append(line.decode("utf-8", "replace"))
        text = resolve("".join(body))
        w, r, ret, prov, al = analyse(text)
        print("FUN_%05x writes=%s reads=%s returns=%s" % (a, [(hex(x), y) for x, y, _ in w], [hex(x) for x in r], [hex(x) for x in ret]))
        for st in text.split(";"):
            st = PAT_CAST.sub(" ", st)
            st = re.sub(r"\s+", " ", st).strip(" {}")
            st = re.sub(r"^(?:else\s+)?(?:LAB_[0-9a-f]+:\s*)?", "", st)
            print("   st: %r" % st)
