"""cchar.py — cluster font byte -> Unicode (inverse of the adapter's ClusterCharset.kt)."""
import re
TABLE = []
import os, sys
# ClusterCharset.kt приложения: путь — первый аргумент, иначе пять уровней выше этого файла (корень репозитория)
_kt = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..", "..", "..",
                                                         "app", "src", "main", "java", "ru", "mondeosonycan", "adg", "protocol", "ClusterCharset.kt")
src = open(_kt, encoding="utf-8").read()
body = src[src.index("intArrayOf("):src.index(")", src.index("intArrayOf("))]
vals = [int(x, 16) for x in re.findall(r"0x([0-9A-Fa-f]+)", body)]
DEC = {b: chr(b) for b in range(0x20, 0x7F)}
for i in range(0, len(vals), 2):
    cp, b = vals[i], vals[i + 1]
    DEC.setdefault(b, chr(cp))


def decode(b):
    return "".join(DEC.get(x, "?") for x in b)


def encode(s):
    enc = {v: k for k, v in DEC.items()}
    out = bytearray()
    for ch in s:
        if ord(ch) < 0x80:
            out.append(ord(ch))
        else:
            # prefer a dedicated code (the last table entry for that char)
            codes = [k for k, v in DEC.items() if v == ch]
            out.append(codes[-1] if codes else 0x23)
    return bytes(out)


if __name__ == "__main__":
    import sys
    print(decode(bytes(range(0x0B, 0x100))))
    for w in sys.argv[1:]:
        print(w, encode(w).hex(" ").upper())
