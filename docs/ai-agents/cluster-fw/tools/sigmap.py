"""Symbolic bit-level map of the cluster's CAN signal layer, computed from the Ghidra export.

usage: python3 -I sigmap.py <decomp.c> build                 writes <decomp.c>.sigmap and .sigmap.tsv
       python3 -I sigmap.py <decomp.c> msg <id hex>          fields of one bus-0 message ("1:<id>" for bus 1)
       python3 -I sigmap.py <decomp.c> raw <buffer hex>      fields of the message with this raw buffer
       python3 -I sigmap.py <decomp.c> table                 every message and its traced fields

The decompiled C of the "copy-out" functions is interpreted bit by bit: every bit of a stored field is traced
to a bit of the received frame (b<k>[j] = byte k of the frame, bit j, 0 = LSB), to a constant, to a pad byte
beyond the frame length, or to "?" (unknown).  Raw getters (small functions reading the frame buffer) are
interpreted first and inlined into the copy-outs that call them.  Branch conditions are not followed: all
statements are executed in order, and any write whose value depends on a condition or on untracked memory
is dropped (the status bytes written on a timeout are of that kind).
"""
import re, sys

src_path, cmd = sys.argv[1], sys.argv[2]
BASE = 0x5000
img_path = src_path.replace("out/decomp.c", "img/1122-preFL-main.bin")
img = open(img_path, "rb").read()
idx_path = src_path + ".idx"
RAW_LO, RAW_HI = 0x40006ED2, 0x400070EE
LO, HI = 0x40000000, 0x40020000

TYPES = {"undefined": (32, False), "undefined1": (8, False), "undefined2": (16, False), "undefined3": (32, False),
         "undefined4": (32, False), "undefined8": (64, False), "char": (8, True), "byte": (8, False), "bool": (8, False),
         "short": (16, True), "ushort": (16, False), "int": (32, True), "uint": (32, False), "long": (32, True),
         "ulong": (32, False), "longlong": (64, True), "ulonglong": (64, False), "code": (32, False), "void": (32, False)}


# ---------------------------------------------------------------- message table
def u16(a):
    return int.from_bytes(img[a - BASE:a - BASE + 2], "big")


def u32(a):
    return int.from_bytes(img[a - BASE:a - BASE + 4], "big")


IDS, INDEX, GROUP, MASK, CB, FA, FB, LEN = 0x6F542, 0x6FBF4, 0x7076C, 0x707CA, 0x705F4, 0x7047C, 0x70304, 0x702A6
COUNT = 0x5E
slots = {}
for s in range(0x359):
    v = u16(IDS + 2 * s)
    if v != 0xFFFF:
        slots.setdefault(u16(INDEX + 2 * s), v)
MSG, RAW, RAWBASES = {}, {}, []
for i in range(COUNT):
    v = slots.get(i)
    bus, cid = (v >> 11, v & 0x7FF) if v is not None else (None, None)
    MSG[i] = dict(idx=i, bus=bus, id=cid, buf=u32(FB + 4 * i), length=img[LEN + i - BASE], cb=u32(CB + 4 * i),
                  fn=u32(FA + 4 * i), group=img[GROUP + i - BASE], mask=img[MASK + i - BASE])
    if RAW_LO <= MSG[i]["buf"] < RAW_HI:
        RAW[MSG[i]["buf"]] = i
RAWBASES = sorted(RAW)


def msg_name(i):
    m = MSG[i]
    return ("b1-" if m["bus"] == 1 else "") + ("%03X" % m["id"] if m["id"] is not None else "idx%02X" % i)


def lit(a):
    off = a - BASE
    return int.from_bytes(img[off:off + 4], "big") if 0 <= off <= len(img) - 4 else None


# ---------------------------------------------------------------- symbolic values
class Sym:
    """A value of w bits; bits[i] is the source of bit i (0 = LSB):
    ("f", byte_of_frame, bit) | ("c", 0/1) | ("p", byte_of_frame) | ("u",)"""
    __slots__ = ("w", "signed", "bits")

    def __init__(self, w, bits, signed=False):
        self.w, self.bits, self.signed = w, list(bits), signed


def csym(v, w=32, signed=False):
    return Sym(w, [("c", (v >> i) & 1) for i in range(w)], signed)


def usym(w=32, signed=False):
    return Sym(w, [("u",)] * w, signed)


def convert(s, w, signed):
    b = s.bits[:w]
    if w > s.w:
        ext = [("u",)] * (w - s.w) if (s.signed and s.w > 0 and s.bits[s.w - 1] != ("c", 0)) else [("c", 0)] * (w - s.w)
        b += ext
    return Sym(w, b, signed)


def is_const(s):
    return all(t[0] == "c" for t in s.bits)


def cval(s):
    v = sum(t[1] << i for i, t in enumerate(s.bits))
    if s.signed and s.bits[s.w - 1] == ("c", 1):
        v -= 1 << s.w
    return v


def to_int(x):
    if x is None:
        return None
    if x[0] == "int":
        return x[1]
    return cval(x[1]) if is_const(x[1]) else None


def binop(op, a, b):
    ia, ib = to_int(a), to_int(b)
    if ia is not None and ib is not None and op != ">>" and op != "<<":
        return ("int", {"+": ia + ib, "-": ia - ib, "&": ia & ib, "|": ia | ib, "^": ia ^ ib}.get(op))
    if op in ("==", "!=", "<", "<=", ">", ">=", "&&", "||", "/", "%", "*"):
        if ia is not None and ib is not None and op == "*":
            return ("int", ia * ib)
        return None
    if a is None or b is None:
        return None
    sa = a[1] if a[0] == "sym" else csym(ia, 32)
    sb = b[1] if b[0] == "sym" else csym(ib, sa.w)
    w = max(sa.w, sb.w)
    sa, sb = convert(sa, w, sa.signed), convert(sb, w, sb.signed)
    if op in ("<<", ">>"):
        if not is_const(sb):
            return ("sym", usym(w, sa.signed))
        n = cval(sb)
        if op == "<<":
            bits = [("c", 0)] * n + sa.bits[:max(w - n, 0)]
        else:
            fill = [sa.bits[w - 1]] if sa.signed else [("c", 0)]
            bits = sa.bits[n:] + fill * n
        return ("sym", Sym(w, bits, sa.signed))
    bits = []
    for x, y in zip(sa.bits, sb.bits):
        k, l = x[0], y[0]
        if k == "c" and l == "c":
            bits.append(("c", {"&": x[1] & y[1], "|": x[1] | y[1], "^": x[1] ^ y[1]}[op]))
        elif op == "&" and (x == ("c", 0) or y == ("c", 0)):
            bits.append(("c", 0))
        elif op == "|" and (x == ("c", 1) or y == ("c", 1)):
            bits.append(("c", 1))
        elif op == "&" and l == "c":
            bits.append(x)
        elif op == "&" and k == "c":
            bits.append(y)
        elif op in ("|", "^") and l == "c" and y == ("c", 0):
            bits.append(x)
        elif op in ("|", "^") and k == "c" and x == ("c", 0):
            bits.append(y)
        elif op == "^" and l == "c" and y == ("c", 1):
            bits.append(("u",))
        elif op == "|" and l == "c" and y == ("c", 0) and x[0] == "f":
            bits.append(x)
        else:
            bits.append(("u",))
    return ("sym", Sym(w, bits, sa.signed))


LOADS = set()      # raw buffer addresses loaded during the current function


def load(addr, w):
    """Big-endian load of w bytes at an address: frame bits for raw buffers, image bytes for flash, else unknown."""
    bits = []
    if RAW_LO <= addr < RAW_HI:
        LOADS.add(addr)
        base = max(b for b in RAWBASES if b <= addr)
        for k in reversed(range(w)):        # big-endian: bit 0 of the value is bit 0 of the last byte
            a = addr + k
            off = a - base
            if not (base <= a < RAW_HI) or off >= 8:
                lab = ("u",)
            elif off >= MSG[RAW[base]]["length"]:
                lab = ("p", off)
            else:
                lab = ("f", off)
            for j in range(8):
                bits.append(("f", off, j) if lab[0] == "f" else lab)
        return ("sym", Sym(w * 8, bits))
    off = addr - BASE
    if 0 <= off <= len(img) - w:
        return ("sym", csym(int.from_bytes(img[off:off + w], "big"), w * 8))
    return ("sym", usym(w * 8))


# ---------------------------------------------------------------- tokenizer / parser
TOK = re.compile(r"DAT_[0-9a-f]{8}(?:=0x[0-9A-Fa-f]{8})?|0[xX][0-9A-Fa-f]+[uUlL]*|\d+[uUlL]*|[A-Za-z_]\w*|<<|>>|<=|>=|==|!=|&&|\|\||->|\+=|-=|\|=|&=|\^=|<<=|>>=|.")


def tokenize(text):
    out = []
    for m in TOK.finditer(text):
        t = m.group(0)
        if t.isspace():
            continue
        if t.startswith("DAT_"):
            a = int(t[4:12], 16)
            v = t.split("=0x")
            out.append(("dat", a, int(v[1], 16) if len(v) > 1 else lit(a)))
        elif t[0].isdigit():
            out.append(("num", int(t.rstrip("uUlL"), 0)))
        elif t[0].isalpha() or t[0] == "_":
            out.append(("id", t))
        else:
            out.append(("op", t))
    return out


CHAR_LIT = re.compile(r"'(\\[0-9a-fA-F]{1,2}|\\.|[^\\'])'")


def prepliteral(text):
    """Replaces character literals ('\\0', 'A', '\\n') with their numeric value."""
    def rep(m):
        s = m.group(1)
        if not s.startswith("\\"):
            return str(ord(s))
        simple = {"\\0": 0, "\\n": 10, "\\r": 13, "\\t": 9, "\\\\": 92, "\\'": 39}
        return str(simple[s]) if s in simple else str(int(s[1:], 16))
    return CHAR_LIT.sub(rep, text)


class Parser:
    def __init__(self, text):
        self.t, self.i = tokenize(prepliteral(text)), 0

    def peek(self, k=0):
        return self.t[self.i + k] if self.i + k < len(self.t) else ("eof",)

    def next(self):
        tok = self.peek()
        self.i += 1
        return tok

    def expect(self, kind, val=None):
        tok = self.next()
        if tok[0] != kind or (val is not None and tok[1] != val):
            raise ValueError("expected %s %s, got %s" % (kind, val, tok))
        return tok

    def cast_here(self):
        """(width, signed, depth) when the next tokens are a C cast, else None; consumes it."""
        if self.peek() != ("op", "("):
            return None
        t, i = self.t, self.i + 1
        if i < len(t) and t[i][0] == "id" and t[i][1] in TYPES:
            depth = 0
            i += 1
            while i < len(t) and t[i] == ("op", "*"):
                depth += 1
                i += 1
            if i < len(t) and t[i] == ("op", ")"):
                self.i = i + 1
                w, s = TYPES[t[self.i - 2 - depth][1]]
                return (w, s, depth)
        return None

    def primary(self):
        tok = self.peek()
        if tok == ("op", "("):
            self.next()
            e = self.expr()
            self.expect("op", ")")
            return e
        if tok[0] == "num":
            self.next()
            return ("num", tok[1])
        if tok[0] == "dat":
            self.next()
            return ("dat", tok[1], tok[2])
        if tok[0] == "id":
            self.next()
            name = tok[1]
            if self.peek() == ("op", "("):
                args = []
                self.next()
                if self.peek() != ("op", ")"):
                    while True:
                        args.append(self.assign())
                        if self.peek() == ("op", ","):
                            self.next()
                            continue
                        break
                self.expect("op", ")")
                return ("call", name, args)
            if self.peek() == ("op", "."):
                self.next()
                m = self.next()
                return ("member", name, m[1] if m[0] == "id" else "?")
            return ("id", name)
        raise ValueError("unexpected token %s" % (tok,))

    def unary(self):
        tok = self.peek()
        if tok == ("op", "*"):
            self.next()
            return ("der", self.unary(), None)
        if tok == ("op", "&"):
            self.next()
            self.unary()
            return ("unk",)
        if tok == ("op", "-"):
            self.next()
            return ("bin", "-", ("num", 0), self.unary())
        if tok == ("op", "~"):
            self.next()
            return ("not", self.unary())
        if tok == ("op", "!"):
            self.next()
            self.unary()
            return ("unk",)
        c = self.cast_here()
        if c:
            if c[2] > 0:
                return ("ptr", self.unary(), c)
            return ("cast", c, self.unary())
        e = self.primary()
        while self.peek() == ("op", "["):
            self.next()
            k = self.expr()
            self.expect("op", "]")
            e = ("idx", e, k)
        return e

    def binlevel(self, ops, nxt):
        e = nxt()
        while self.peek()[0] == "op" and self.peek()[1] in ops:
            op = self.next()[1]
            e = ("bin", op, e, nxt())
        return e

    LEVELS = (("||",), ("&&",), ("|",), ("^",), ("&",), ("==", "!="), ("<", "<=", ">", ">="), ("<<", ">>"), ("+", "-"), ("*", "/", "%"))

    def level(self, n):
        if n == len(self.LEVELS):
            return self.unary()
        e = self.level(n + 1)
        while self.peek()[0] == "op" and self.peek()[1] in self.LEVELS[n]:
            op = self.next()[1]
            e = ("bin", op, e, self.level(n + 1))
        return e

    def expr(self):
        return self.level(0)

    def assign(self):
        e = self.expr()
        if self.peek()[0] == "op" and self.peek()[1] in ("=", "+=", "-=", "|=", "&=", "^=", "<<=", ">>="):
            op = self.next()[1]
            return ("set", op, e, self.assign())
        if self.peek() == ("op", "?"):
            self.next()
            a = self.assign()
            self.expect("op", ":")
            b = self.assign()
            return ("ter", e, a, b)
        return e

    def parse(self):
        e = self.expr()
        if self.i != len(self.t):
            raise ValueError("trailing tokens: %s" % self.t[self.i:self.i + 4])
        return e


# ---------------------------------------------------------------- interpreter
DECL = re.compile(r"(?:^|[;,{}(]\s*)(?:(?:const|static|register)\s+)*([A-Za-z_]\w*)\s*(\*+)?\s*(?:const\s+)?([A-Za-z_]\w*)\s*(?:\[(\d+)\])?\s*(?==|;|,|\))")
SDECL = re.compile(r"(?:^|[;,{}]\s*)(?:(?:const|static|register)\s+)*([A-Za-z_]\w*)\s+([A-Za-z_]\w*)\s*(?:\[(\d+)\])?\s*(?==|;|,)")


class Interp:
    def __init__(self, types, getters):
        self.types, self.getters = types, getters

    def elem_width(self, name):
        t = self.types.get(name)
        if t and t[2] > 0:
            return t[0] // 8
        return None

    def eval(self, e, env):
        k = e[0]
        if k == "num":
            return ("int", e[1])
        if k == "dat":
            return ("int", e[2]) if e[2] is not None else None
        if k == "id":
            return env.get(e[1])
        if k == "unk" or k == "member":
            return None
        if k == "cast":
            x = self.eval(e[2], env)
            if x is None:
                return None
            w, signed = e[1][0], e[1][1]
            x = x if x[0] == "sym" else ("sym", csym(x[1], 32, True))
            return ("sym", convert(x[1], w, signed))
        if k == "ptr":
            return self.eval(e[1], env)
        if k == "not":
            x = self.eval(e[1], env)
            if x is None:
                return None
            x = x if x[0] == "sym" else ("sym", csym(x[1], 32))
            return ("sym", Sym(x[1].w, [("c", 1 - t[1]) if t[0] == "c" else ("u",) for t in x[1].bits], x[1].signed))
        if k == "idx":
            base = self.eval(e[1], env)
            i = to_int(self.eval(e[2], env))
            if base is None or i is None:
                return None
            # DAT_xxxxxxxx[k] is printed by the decompiler for a typed pointer literal: k counts elements of the
            # type of the variable being assigned (ushort * → 2 bytes), so the width comes from the left side
            w = (e[1][2][0] // 8) if e[1][0] == "ptr" else (self.elem_width(e[1][1]) if e[1][0] == "id" else self.pending_width or 1)
            w = w or 1
            return load(to_int(base) + i * w, w) if to_int(base) is not None else None
        if k == "der":
            inner = self.eval(e[1], env)
            addr = to_int(inner)
            if addr is None:
                return None
            if e[2]:
                w = e[2] // 8
            elif e[1][0] == "ptr":
                w = e[1][2][0] // 8
            elif e[1][0] == "id":
                w = self.elem_width(e[1][1]) or self.pending_width or 4
            elif self.pending_width:
                w = self.pending_width
            elif RAW_LO <= addr < RAW_HI:
                # a bare `*DAT_xxxxxxxx` on a frame buffer without a cast: the decompiler drops the type of
                # these loads; on the raw CAN buffers they are ldrh (16-bit), ldrb is printed as (byte)
                w = 2
            else:
                w = 4
            return load(addr, w)
        if k == "call":
            a = e[1][6:] if e[1].startswith("thunk_FUN_") else e[1]
            if a.startswith("FUN_") and len(a) == 11:
                return self.getters.get(int(a[3:], 16) & ~1)
            return None
        if k == "bin":
            a = self.eval(e[2], env)
            b = self.eval(e[3], env)
            return binop(e[1], a, b)
        if k == "ter":
            c = to_int(self.eval(e[1], env))
            return None if c is None else self.eval(e[2] if c else e[3], env)
        raise ValueError("node %s" % k)


Interp.pending_width = None


def statements(text):
    """Statements of a function body with control-flow headers and blocks flattened."""
    text = re.sub(r"/\*.*?\*/", " ", text, flags=re.S)
    text = re.sub(r"//[^\n]*", " ", text)
    text = text[text.index("{") + 1:] if "{" in text else text
    out, buf, depth = [], [], 0
    for c in text:
        if c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
        if c in ";{}" and depth <= 0:
            if buf:
                out.append("".join(buf))
            buf = []
            continue
        buf.append(c)
    if buf:
        out.append("".join(buf))
    res = []
    for st in out:
        st = st.strip()
        st = re.sub(r"^(?:else\s+)?(?:LAB_[0-9a-f]+:\s*)?", "", st)
        st = re.sub(r"^(?:if|while|for|switch)\s*\(", "(", st)
        if st.startswith("("):
            d = 0
            for i, c in enumerate(st):
                d += (c == "(") - (c == ")")
                if d == 0:
                    st = st[i + 1:]
                    break
        st = st.strip()
        if st and st not in ("return", "break", "else", "continue", "do") and not st.startswith(("case ", "default:", "goto ")):
            res.append(st)
    return res


ASSIGN = re.compile(r"^(?P<lhs>[^=]*?)\s*(?P<op>=|\+=|-=|\|=|&=|\^=)\s*(?P<rhs>.+)$", re.S)
DECLINIT = re.compile(r"^(?:(?:const|static|register)\s+)*[A-Za-z_]\w*\s*\**\s*\**\s*(?P<name>[A-Za-z_]\w*)$")


TRACE = None       # list to collect (statement, outcome) when debugging


def note(st, what):
    if TRACE is not None:
        TRACE.append((st, what))


def run_function(text, getters):
    """Returns (writes, rets, raw loads): writes = [(addr, width, Sym)] for traced stores."""
    LOADS.clear()
    types = {}
    for m in DECL.finditer(text):
        if m.group(1) in TYPES:
            w, s = TYPES[m.group(1)]
            types[m.group(3)] = (w, s, len(m.group(2) or ""), int(m.group(4)) if m.group(4) else 1)
    for m in SDECL.finditer(text):
        if m.group(1) in TYPES and m.group(2) not in types:
            w, s = TYPES[m.group(1)]
            types[m.group(2)] = (w, s, 0, int(m.group(3)) if m.group(3) else 1)
    interp = Interp(types, getters)
    env, writes, rets = {}, [], []
    for name, (w, s, depth, n) in types.items():
        env[name] = ("sym", csym(0, w, s)) if depth == 0 else None
    for st in statements(text):
        if st.startswith("return ") or st == "return":
            if st == "return":
                continue
            try:
                Interp.pending_width = None
                v = interp.eval(Parser(st[7:]).parse(), env)
            except Exception as ex:
                note(st, "return error %s" % ex)
                v = None
            if v is not None and v[0] == "sym":
                rets.append(v)
            continue
        m = ASSIGN.match(st)
        if not m:
            note(st, "no assignment")
            continue
        lhs, op, rhs = m.group("lhs").strip(), m.group("op"), m.group("rhs").strip()
        name = None
        # a declaration with an initialiser has a type keyword, i.e. whitespace in the left side;
        # a bare name must not be split into "type + name" by the regex
        dm = DECLINIT.match(lhs) if re.search(r"\s", lhs) and not lhs.startswith("(") else None
        name = dm.group("name") if dm else (lhs if re.fullmatch(r"[A-Za-z_]\w*", lhs) else None)
        # a plain store to a typed variable through an untyped deref takes the variable's width
        Interp.pending_width = None
        if name and name in types and types[name][2] == 0:
            Interp.pending_width = types[name][0] // 8
        try:
            val = interp.eval(Parser(rhs).parse(), env)
        except Exception as ex:
            note(st, "rhs error %s" % ex)
            val = None
        Interp.pending_width = None
        if val is not None and val[0] == "sym" and all(t == ("u",) for t in val[1].bits):
            val = None
        if name:
            if val is None:
                env[name] = None
                continue
            if name in types and types[name][2] == 0:
                w, s = types[name][0], types[name][1]
                sym = val[1] if val[0] == "sym" else csym(val[1], 32, True)
                env[name] = ("sym", convert(sym, w, s))
            else:
                env[name] = ("int", to_int(val)) if to_int(val) is not None else None
            continue
        # store through a pointer
        if val is None or op != "=":
            continue
        try:
            ast_l = Parser(lhs).parse()
        except Exception:
            continue
        if ast_l[0] != "der":
            continue
        try:
            addr = to_int(interp.eval(ast_l[1], env))
        except Exception as ex:
            note(st, "lhs error %s" % ex)
            addr = None
        if addr is None:
            note(st, "lhs address unknown")
            continue
        note(st, "val=%s -> write %08X" % ("none" if val is None else (describe(val[1])[:70] if val[0] == "sym" else "int %X" % val[1]), addr))
        if ast_l[2]:
            w = ast_l[2] // 8
        elif ast_l[1][0] == "ptr":
            w = ast_l[1][2][0] // 8
        elif ast_l[1][0] == "id":
            w = interp.elem_width(ast_l[1][1]) or 1
        else:
            w = 1
        sym = val[1] if val[0] == "sym" else csym(val[1], w * 8)
        if LO <= addr < HI:
            writes.append((addr, w, convert(sym, w * 8, False)))
    return writes, rets, set(LOADS)


def body_of(f, pos):
    f.seek(pos)
    first = f.readline().decode("utf-8", "replace")
    m = re.search(r"size=(\d+)", first)
    body = []
    while True:
        line = f.readline()
        if not line or line.startswith(b"// ===== FUN_"):
            break
        body.append(line.decode("utf-8", "replace"))
    return (int(m.group(1)) if m else 0), "".join(body)


def describe(sym):
    """Runs of one source as [lo..hi]=src; frame bits: b<byte>[bit..bit]."""
    out, i, bits = [], 0, sym.bits
    while i < len(bits):
        t = bits[i]
        j = i
        while j < len(bits):
            u = bits[j]
            same = (u == t) if t[0] != "f" else (u[0] == "f" and u[1] == t[1] and u[2] == t[2] + (j - i))
            if not same:
                break
            j += 1
        if t[0] == "f":
            d = "b%d[%d]" % (t[1], t[2]) if j - i == 1 else "b%d[%d..%d]" % (t[1], t[2], t[2] + j - i - 1)
        elif t[0] == "c":
            d = str(t[1])
        elif t[0] == "p":
            d = "pad"
        else:
            d = "?"
        out.append("[%d]=%s" % (i, d) if j - i == 1 else "[%d..%d]=%s" % (i, j - 1, d))
        i = j
    return " ".join(out)


def build():
    texts, body_size = load_texts()
    getters, gloads = find_rawgetters(texts, body_size)
    rows = []
    for a, text in texts.items():
        try:
            writes, rets, loads = run_function(text, getters)
        except Exception:
            continue
        for addr, w, sym in writes:
            if not (LO <= addr < HI) or (RAW_LO <= addr < RAW_HI):
                continue
            if not any(t[0] == "f" for t in sym.bits):
                continue
            msgs = msgs_of(loads)
            rows.append((a, msgs, addr, w, sym))
    write_rawget(getters, gloads)
    with open(src_path + ".sigmap.tsv", "w") as f:
        for a, msgs, addr, w, sym in rows:
            f.write("%05x\t%s\t%08X\t%d\t%s\n" % (a, ",".join("%02X" % m for m in msgs), addr, w * 8, describe(sym)))
    print("raw getters: %d, traced field writes: %d in %d functions" % (len(getters), len(rows), len(set(r[0] for r in rows))))


def load_texts():
    funcs = []
    for line in open(idx_path):
        a, p, mode = line.split()
        funcs.append((int(a, 16), int(p)))
    texts, body_size = {}, {}
    with open(src_path, "rb") as f:
        for a, p in funcs:
            size, text = body_of(f, p)
            if 0 < size <= 3000:
                texts[a] = text
                body_size[a] = size
    return texts, body_size


def find_rawgetters(texts, body_size):
    """Small functions that only read a frame buffer and return frame bits: {fn: Sym}, {fn: loads}."""
    getters, gloads = {}, {}
    for a, text in texts.items():
        if body_size[a] > 200:      # a getter is a handful of instructions
            continue
        try:
            writes, rets, loads = run_function(text, getters)
        except Exception:
            continue
        if rets and loads and not writes:
            v = rets[-1]
            if any(t[0] == "f" for t in v[1].bits):
                getters[a] = v
                gloads[a] = set(loads)
    return getters, gloads


def msgs_of(loads):
    return sorted(set(RAW[max(b for b in RAWBASES if b <= r)] for r in loads))


def write_rawget(getters, gloads):
    """<decomp.c>.sigmap.get: raw getters (functions that return frame bits read straight from the buffer)."""
    with open(src_path + ".sigmap.get", "w") as f:
        for a, v in sorted(getters.items()):
            f.write("%05x\t%s\t%s\n" % (a, ",".join("%02X" % m for m in msgs_of(gloads[a])), describe(v[1])))


def load_rows():
    rows = []
    for line in open(src_path + ".sigmap.tsv"):
        a, msgs, addr, w, desc = line.rstrip("\n").split("\t")
        rows.append((int(a, 16), [int(x, 16) for x in msgs.split(",")], int(addr, 16), int(w), desc))
    return rows


if cmd == "build":
    build()
    sys.exit(0)
if cmd == "rawget":          # only the raw getters, without the full build
    texts, body_size = load_texts()
    getters, gloads = find_rawgetters(texts, body_size)
    write_rawget(getters, gloads)
    for a, v in sorted(getters.items()):
        print("FUN_%05x  [%s]  %s  <- %s" % (a, ",".join("%03X" % MSG[i]["id"] for i in msgs_of(gloads[a])), describe(v[1])[:60], ""))
    print("raw getters: %d" % len(getters))
    sys.exit(0)

rows = load_rows()
if cmd == "msg":
    want = sys.argv[3]
    bus, _, ident = want.rpartition(":")
    idx = [i for i in MSG if MSG[i]["bus"] == (int(bus) if bus else 0) and MSG[i]["id"] == int(ident, 16)]
    for i in idx:
        m = MSG[i]
        print("%s (idx %02X, buffer %08X, length %d, callback %05X, filter %05X, group %d mask %02X)" % (
            msg_name(i), i, m["buf"], m["length"], m["cb"], m["fn"], m["group"], m["mask"]))
        for a, msgs, addr, w, desc in rows:
            if i in msgs:
                print("   FUN_%05x  %08X u%-2d <- %s" % (a, addr, w, desc))
elif cmd == "raw":
    for a, msgs, addr, w, desc in rows:
        if any(MSG[i]["buf"] == int(sys.argv[3], 16) for i in msgs):
            print("   FUN_%05x  %08X u%-2d <- %s" % (a, addr, w, desc))
elif cmd == "table":
    for i in MSG:
        if MSG[i]["buf"] not in RAW:
            continue
        print("%s" % msg_name(i))
        for a, msgs, addr, w, desc in rows:
            if i in msgs:
                print("   FUN_%05x  %08X u%-2d <- %s" % (a, addr, w, desc))
elif cmd == "dbg":
    import bisect
    funcs, order = [], []
    for line in open(idx_path):
        a, p, mode = line.split()
        funcs.append((int(a, 16), int(p)))
        order.append(int(a, 16))
    for x in sys.argv[3].split(","):
        a = int(x, 16) & ~1
        i = bisect.bisect_left(order, a)
        with open(src_path, "rb") as f:
            size, text = body_of(f, funcs[i][1])
        TRACE.clear() if isinstance(TRACE, list) else None
        g = globals()
        g["TRACE"] = []
        try:
            w, r, l = run_function(text, {})
        except Exception as ex:
            print("FUN_%05x run error %s" % (a, ex))
            continue
        print("FUN_%05x writes=%d rets=%d loads=%s" % (a, len(w), len(r), [hex(x) for x in l]))
        for st, what in g["TRACE"]:
            print("   %-100s %s" % (st[:100], what))
        for addr, width, sym in w:
            print("   WRITE %08X u%d <- %s" % (addr, width * 8, describe(sym)))
        g["TRACE"] = None
