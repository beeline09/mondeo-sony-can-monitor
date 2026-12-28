"""Display texts of the cluster's external data-flash image (the 2 MB file `*-flash.vbf`, erase 0x30000000+0x200000:
fonts, icons and the per-language string table of the dot-matrix display).

usage:
  python3 -I dataflash_strings.py dump   <flash.bin> [lo hi]     # every printable run (>= 3 chars) in [lo, hi)
  python3 -I dataflash_strings.py unique <flash.bin> [lo hi]     # same, word-like runs only, duplicates removed
  python3 -I dataflash_strings.py doc    <flash.bin> <out.md>    # gen-dataflash-strings.md (English block)

The text table starts at 0xAD853. Length-prefixed texts sit inside display command sequences (attribute bytes
before each text), so records are variable-sized; the languages follow each other in the blocks listed in LANGS.
Offsets are for the image cut correctly from the VBF (content starts with 7C C7 55 AA AA 55 C7 F0 at 0x30000000);
until 2026-12-24 the image in img/ was 9 bytes late and all of them were +9.
"""
import re
import sys

BASE = 0x30000000
TEXT_START = 0xAD853
TEXT_END = 0x10A9C0
LANGS = [  # (language, first offset) — boundaries are approximate, taken from where the translated texts start
    ("EN", 0xAD853), ("DE", 0xB56DE), ("IT", 0xB9D4E), ("FR", 0xBFC92), ("ES", 0xC50BE), ("TR", 0xCA477),
    ("PT", 0xCF68F), ("NL", 0xD496E), ("PL", 0xD9BAE), ("SV", 0xDEEA2),
]


def runs(data, lo, hi):
    for m in re.finditer(rb"[\x20-\x7e]{3,}", data[lo:hi]):
        yield lo + m.start(), m.group().decode("latin-1")


def wordlike(s):
    if len(s) < 3 or len(s) > 64:
        return False
    ok = sum(1 for c in s if c.isalpha() or c in " .,:;!?-/()'&+=%0123456789")
    return ok / len(s) >= 0.85 and re.search(r"[A-Za-z]{2,}", s) is not None


def unique(data, lo, hi):
    seen = set()
    for off, s in runs(data, lo, hi):
        if wordlike(s) and s not in seen:
            seen.add(s)
            yield off, s


mode, path = sys.argv[1], sys.argv[2]
data = open(path, "rb").read()
if mode == "dump":
    lo = int(sys.argv[3], 0) if len(sys.argv) > 3 else 0
    hi = int(sys.argv[4], 0) if len(sys.argv) > 4 else len(data)
    for off, s in runs(data, lo, hi):
        print("%06X  (0x%08X)  %s" % (off, BASE + off, s))
elif mode == "unique":
    lo = int(sys.argv[3], 0) if len(sys.argv) > 3 else TEXT_START
    hi = int(sys.argv[4], 0) if len(sys.argv) > 4 else TEXT_END
    for off, s in unique(data, lo, hi):
        print("%06X %s" % (off, s.strip()[:60]))
elif mode == "doc":
    with open(sys.argv[3], "w", encoding="utf-8") as f:
        f.write("# Генерация: тексты data-flash (образ `1122-preFL-flash.bin`, адреса 0x30000000 + смещение)\n\n")
        f.write("Скрипт `tools/dataflash_strings.py doc <flash.bin> <out.md>`. Тексты — уникальные «словесные» цепочки\n")
        f.write("английского блока 0x%06X–0x%06X в порядке следования; переводы (остальные языки) идут дальше теми же\n" % (TEXT_START, LANGS[1][1]))
        f.write("группами и здесь не приведены (полный список — `dataflash_strings.py unique` в `out/`).\n\n")
        f.write("| язык | начало блока |\n|---|---|\n")
        for name, off in LANGS:
            f.write("| %s | 0x%06X |\n" % (name, off))
        f.write("\n| смещение | адрес | текст |\n|---|---|---|\n")
        n = 0
        for off, s in unique(data, TEXT_START, LANGS[1][1]):
            n += 1
            f.write("| 0x%06X | 0x%08X | `%s` |\n" % (off, BASE + off, s.strip().replace("|", "\\|")))
        f.write("\nВсего %d уникальных текстов.\n" % n)
    print("written", sys.argv[3])
else:
    sys.exit(__doc__)
