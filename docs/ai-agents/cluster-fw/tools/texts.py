#!/usr/bin/env python3
"""Texts of the cluster's external data-flash (the 2 MB image `*-flash.vbf`, mapped at 0x30000000) as one table per
language: what to fix in the Russian translation.

    python3 -I texts.py table <flash.bin> <out.md> [--main <main.bin>] [--tsv <dir>]

The text region (0xAD84B…0x10A9C0 of the image) holds eleven language blocks — EN, DE, IT, FR, ES, TR, RU, NL, PL, SV, PT
— each a string table followed by display pages (windows: `1F 07 00 B9 00 03 00 <id>`, texts inside them `<op> <len>
<text>` with op 07, 55 or 57), and after them the pages that are not part of the blocks (warnings, the AUX pages, the
navigation pages) with their own texts per language. A table string is `<len> <text>`; the six «Volume» records carry a
seven-byte prefix each. The table of the first language gives the code of a row: the address of its English text.

Letters: the bytes are the codes of the cluster's font. Codes 0x8B… and 0xD7, 0xF7 are Cyrillic letters that have no Latin
look-alike, codes 0x0B…0x1F are the Latin letters with diacritics (Č Ď Ě Į Ł Ń Ň Ŕ Ś Ţ Ů Ű Ž, ı); the Cyrillic letters
that look like Latin ones (А В Е К М Н О Р С Т Х а е о р с у х) are stored under the Latin codes and are told apart by
the other letters of the word.

With `--main`, the names of the menu items of the main image (11 languages per record) are appended as the section
«Menu»: the code is the address of the record.

With `--tsv`, the same rows are written as tab-separated files for a spreadsheet that other people correct in:
`texts.tsv` (the aligned sets and the menu names: a language per column), `others.tsv` (the texts outside the
sets: a row per text), `windows.tsv` (the texts inside the pages); every file ends with the empty columns of a
correction — the language, the corrected text, a comment.
"""
import argparse
import os
import re
import struct
import sys

BASE = 0x30000000
REGION = (0xAD84B, 0x10A9C0)
WINDOW = re.compile(rb"\x1f(?:[\x00-\xff]{0,3})\x07\x00\xb9\x00\x03\x00", re.S)
TEXT_OPS = (0x07, 0x55, 0x57)
LANGS = ["EN", "DE", "IT", "FR", "ES", "TR", "RU", "NL", "PL", "SV", "PT"]
MAIN_BASE = 0x5000

# Cyrillic of the font: byte -> letter (the table of the adapter, codetable.c)
CYRILLIC = {
    0x8B: "Б", 0x8C: "Г", 0x8D: "Д", 0x8E: "Ж", 0x8F: "И", 0x90: "К", 0x91: "Л", 0x92: "П", 0x93: "У", 0x94: "Ф",
    0x95: "Ц", 0x96: "Ч", 0x97: "Ш", 0x98: "Щ", 0x99: "Э", 0x9A: "Ю", 0x9B: "Я", 0x9C: "б", 0x9D: "в", 0x9E: "г",
    0x9F: "д", 0xA0: "ж", 0xA1: "і", 0xA2: "з", 0xA3: "и", 0xA4: "й", 0xA5: "к", 0xA7: "л", 0xA9: "м", 0xAA: "н",
    0xAC: "п", 0xAD: "т", 0xAE: "ф", 0xAF: "ц", 0xB1: "ч", 0xB2: "ш", 0xB3: "щ", 0xB5: "ъ", 0xB6: "ы", 0xB9: "ь",
    0xBA: "э", 0xD7: "ю", 0xF7: "я", 0xCB: "Ё", 0xEB: "ё",
}
# the same codes used for the Latin letters with diacritics
LATIN_EXT = {
    0x0B: "Č", 0x0C: "Ď", 0x0E: "Đ", 0x0F: "Ę", 0x10: "Ė", 0x11: "Ě", 0x12: "ě", 0x13: "Ĝ", 0x14: "ğ", 0x15: "ı",
    0x16: "ı", 0x17: "Ĺ", 0x18: "Í", 0x19: "Ľ", 0x1A: "ľ", 0x1B: "Ł", 0x1C: "ł", 0x1D: "Ń", 0x1E: "ń", 0x1F: "Ň",
    0x5E: "ň", 0x60: "Ŕ", 0x7B: "ŕ", 0x7C: "Ř", 0x7D: "ŕ", 0x7F: "Ś", 0x80: "ś", 0x81: "Ş", 0x82: "ş",
    0x83: "Ţ", 0x84: "ţ", 0x85: "Ť", 0x86: "ť", 0x87: "Ů", 0x88: "ů", 0x89: "Ź", 0x8A: "Ż", 0xD0: "ɪ",
    0xA6: "Š", 0xA8: "š", 0xB4: "Ž", 0xB8: "ž", 0xBC: "Œ", 0xBD: "œ", 0xBE: "Ÿ",
    0xAB: "«", 0xBB: "»", 0xB0: "°", 0xB7: "·",
}
# Cyrillic letters drawn with the Latin codes: told by the other letters of the word
LOOKALIKE = {"upper": dict(zip("ABEKMHOPCTX", "АВЕКМНОРСТХ")), "lower": dict(zip("aebopcyx", "аеворсух"))}
DIGIT_Z = "3"  # «З» is drawn with the digit 3


SPECIAL = {0x07: "ć"}  # the Polish ć is drawn with the code 0x07


def is_text_byte(b):
    return b >= 0x01


def decode(raw, lang):
    """The text as the screen shows it; Russian words with a letter of their own get all their letters back."""
    out = []
    for m in re.finditer(rb"[A-Za-z\x01-\x1F\x5E\x60\x7B\x7C\x7D\x7F\x80-\xFF]+|[^A-Za-z\x01-\x1F\x5E\x60\x7B\x7C\x7D\x7F\x80-\xFF]+", raw):
        word = m.group()
        cyrillic = any(b in CYRILLIC for b in word)
        s = []
        for b in word:
            if b >= 0x80 and b in CYRILLIC:
                s.append(CYRILLIC[b])
            elif b in SPECIAL:
                s.append(SPECIAL[b])
            elif b < 0x0B:
                s.append("⟨%02X⟩" % b)
            elif b in LATIN_EXT and not (0x80 <= b <= 0xB3 and b in CYRILLIC and cyrillic):
                s.append(LATIN_EXT[b])
            else:
                ch = chr(b)
                if cyrillic and lang == "RU":
                    ch = LOOKALIKE["upper"].get(ch) or LOOKALIKE["lower"].get(ch) or ch
                    if ch == DIGIT_Z:
                        ch = "З"
                s.append(ch)
        out.append("".join(s))
    return "".join(out)


def textlike(t):
    return all(is_text_byte(b) for b in t)


def has_letter(t):
    return any(0x41 <= b <= 0x7A or b >= 0x80 or 0x0B <= b <= 0x1F for b in t)


def windows(data):
    """[(offset, length of the header, window id)] of every display window of the region."""
    lo, hi = REGION
    return [(lo + m.start(), m.end() - m.start(), data[m.end()]) for m in WINDOW.finditer(data[lo:hi])]


def is_string_at(data, i, n):
    ln = data[i]
    t = data[i + 1:i + 1 + ln]
    ok = ln and ln <= 64 and i + 1 + ln <= n and textlike(t) and len(t) == ln and \
        sum(1 for b in t if 0x41 <= b <= 0x7A or b >= 0x80 or 0x01 <= b <= 0x1F) >= 2
    return (ln, t) if ok else None


def chains(data):
    """The string sets outside the windows: [(offset, [raw, …])] — a set is a row of strings `<len> <text>` that follow
    each other without a window between them; strings that stand alone are sets of one."""
    lo, hi = REGION
    winset = {w for w, _, _ in windows(data)}
    out, i = [], lo
    while i < hi:
        if i in winset:
            i += 1
            continue
        got = is_string_at(data, i, hi)
        if not got:
            i += 1
            continue
        off, strings = i, []
        while i < hi and i not in winset:
            got = is_string_at(data, i, hi)
            if not got:
                break
            strings.append(got[1])
            i += 1 + got[0]
        out.append((off, strings))
    return out


def window_texts(data):
    """[(offset, window id, raw)] — the texts inside the windows."""
    lo, hi = REGION
    wins = windows(data)
    out = []
    for k, (w, n, wid) in enumerate(wins):
        e = wins[k + 1][0] if k + 1 < len(wins) else hi
        j = w + n
        while j < e - 3:
            if data[j] == 0x00 and data[j + 1] in TEXT_OPS:
                ln = data[j + 2]
                t = data[j + 3:j + 3 + ln]
                if ln and textlike(t) and len(t) == ln:
                    out.append((j + 3, wid, t))
                    j += 3 + ln
                    continue
            j += 1
    return out


# the first string of the phone status set of every language: where a language block begins
PHONE_START = {"EN": b"Phone", "DE": b"Telefon", "IT": b"Telefono", "FR": b"T\xe9l\xe9phone", "ES": b"Tel\xe9fono",
               "TR": b"Telefon", "RU": b"Te\xa7e", "NL": b"Telefoon", "PL": b"nieobs", "SV": b"Telefon", "PT": b"Telefone"}
# «Telefon» is German, Turkish and Swedish alike: the second string tells them apart
PHONE_SECOND = {"DE": b"Verbunden", "TR": b"Ba\x14land", "SV": b"Ansluten"}
# the first string of the set of the AUX / CD states (twelve strings) of every language
AUX_START = {"EN": b"Seeking", "IT": b"Cerca", "FR": b"Recherche", "ES": b"Buscando", "TR": b"Ar\x16yor",
             "RU": bytes([0x92, 0x6F, 0xA3, 0x63, 0xA5]), "NL": b"Zoeken", "PL": b"Szuka", "SV": b"S\xf6ker", "PT": b"procura"}
VOLUME = re.compile(rb"\x0b\x02\x00\x00\x4a\x00\x95")


def language_blocks(data):
    """{language: (begin, end)} of the eleven blocks: a block begins with the language's phone status set and ends where
    the next language's begins; the sets of the English messages pages («ACC», «CD», «Seeking») lie in the English block,
    those of the other languages — after the Portuguese block, among pages of every language."""
    lo, hi = REGION
    starts = []
    for lang in LANGS:
        key = PHONE_START[lang]
        hits = []
        for m in re.finditer(re.escape(key), data[lo:hi + 1]):
            off = lo + m.start() - 1
            if off < lo or not is_string_at(data, off, hi) or not is_string_at(data, off, hi)[1].startswith(key):
                continue
            # a set of twenty and more strings: count them; «Telefon» needs the second string
            n, j, second = 0, off, None
            while True:
                got = is_string_at(data, j, hi)
                if not got:
                    break
                n += 1
                if n == 2:
                    second = got[1]
                j += 1 + got[0]
            if (n >= 20 or (lang == "PL" and n >= 6)) and (lang not in PHONE_SECOND or (second or b"").startswith(PHONE_SECOND[lang])):
                hits.append(off)
                break
        if not hits:
            raise SystemExit("the phone status set of %s is not found" % lang)
        starts.append(hits[0])
    order = [lang for lang in LANGS]
    blocks = {}
    for k, lang in enumerate(order):
        blocks[lang] = (starts[k], starts[k + 1] if k + 1 < len(starts) else REGION[1])
    return blocks


def sets_between(data, begin, end):
    """The string sets of [begin, end): strings in a row without a window between them."""
    winset = {w for w, _, _ in windows(data)}
    out, i = [], begin
    while i < end:
        if i in winset:
            i += 1
            continue
        got = is_string_at(data, i, end)
        if not got:
            i += 1
            continue
        off, strings = i, []
        while i < end and i not in winset:
            got = is_string_at(data, i, end)
            if not got:
                break
            strings.append(got[1])
            i += 1 + got[0]
        out.append((off, strings))
    return out


def find_set(data, key, lo, hi, size):
    """The set (a row of strings) that begins with a string starting with key and has `size` strings (a range)."""
    for m in re.finditer(re.escape(key), data[lo:hi + 1]):
        off = lo + m.start() - 1
        got = is_string_at(data, off, hi) if off >= lo else None
        if not got or not got[1].startswith(key):
            continue
        st, j = [], off
        while True:
            got = is_string_at(data, j, hi)
            if not got:
                break
            st.append((j + 1, got[1]))
            j += 1 + got[0]
        if size[0] <= len(st) <= size[1]:
            return st
    return []


def table(data):
    lo, hi = REGION
    blocks = language_blocks(data)
    rows = {}

    def add(title, per_lang, code_of=None):
        n = max(len(v) for v in per_lang.values())
        rows[title] = []
        for i in range(n):
            cells = {lang: decode(per_lang[lang][i][1], lang).replace("|", "\\\\|") if i < len(per_lang[lang]) else "" for lang in LANGS}
            sizes = {lang: len(per_lang[lang][i][1]) if i < len(per_lang[lang]) else 0 for lang in LANGS}
            code = code_of(i) if code_of else "%s-%02d" % (title, i + 1)
            en = per_lang["EN"][i][0] if i < len(per_lang["EN"]) else None
            address = per_lang["EN"][i][0] if i < len(per_lang["EN"]) else 0
            rows[title].append(("%s @%06X" % (code, en) if en is not None else code, cells, sizes, address))

    # 1. the «Volume» records: ten strings with the prefix `0B 02 00 00 4A 00 95`, ten records per language
    rec = [lo + m.start() for m in VOLUME.finditer(data[lo:hi])]
    clusters, cur = [], []
    for r in rec:
        if cur and r - cur[-1] > 0x200:
            clusters.append(cur)
            cur = []
        cur.append(r)
    clusters.append(cur)
    vol = {}
    for lang, cl in zip(LANGS, clusters):
        vol[lang] = [(r + 8, data[r + 8:r + 8 + data[r + 7]]) for r in cl]
    add("VOLUME", vol, lambda i: "VOL-%02d" % (i + 1))

    # 2. the phone status set: the first set of every block (twenty-eight strings)
    phone = {}
    for lang in LANGS:
        first = sets_between(data, *blocks[lang])[0]
        phone[lang] = [(first[0] + 1 + sum(1 + len(x) for x in first[1][:i]), first[1][i]) for i in range(min(28, len(first[1])))]
    add("PHONE", phone, lambda i: "PHONE-%02d" % (i + 1))

    # 3. the sets that lie wherever their page was put: found by their first string
    for title, starts, size in (("AUX-CD", AUX_START, (10, 14)),
                                ("SERVICE", {"EN": b"Next Service", "DE": b"\xd6lwechsel", "IT": b"Cambio olio", "FR": b"Vidange",
                                             "ES": b"Cambio de acei", "TR": b"Ya\x14 de", "RU": b"C\xa9e\xaa", "NL": b"Olieverversing",
                                             "PL": b"Wymiana Oleju", "SV": b"Oljeservice", "PT": b"Mudar o "}, (8, 12))):
        per = {lang: find_set(data, starts[lang], lo, hi, size) if lang in starts else [] for lang in LANGS}
        add(title, per, lambda i, t=title: "%s-%02d" % (t, i + 1))

    # 4. everything else: the language of the block it lies in, in the order of the file; the pages after the last block
    others = {}
    for lang in LANGS:
        begin, end = blocks[lang]
        sets = sets_between(data, begin, end)
        flat = [(off, x) for off, st in sets[1:] for x in st]
        known = {off for off, _ in phone[lang]}
        # strings with control bytes (0x01…0x0A) are binary data the scanner took for text — about seven thousand
        others[lang] = [(off, x) for off, x in flat if off not in known and not any(b < 0x0B and b != 0x07 for b in x)]
    return rows, blocks, others


def menu_rows(main):
    """The names of the menu items of the main image: {code: [10 names]} — the slots are EN DE IT FR ES TR RU NL PL SV."""
    out = {}
    for start, count in ((0x7BA40, 10), (0x7BDE0, 5), (0x80A10, 9), (0x81A90, 6), (0x7BE10, 5)):
        for n in range(count):
            a = start + n * 0x48
            names = []
            for k in range(10):
                p = struct.unpack_from(">I", main, a - MAIN_BASE + 8 + 4 * k)[0]
                if not (MAIN_BASE <= p < MAIN_BASE + len(main)):
                    names.append(b"")
                    continue
                i = p - MAIN_BASE
                names.append(main[i:main.index(b"\x00", i)])
            if any(names):
                out["MENU-%06X" % a] = names
    return out


def main():
    ap = argparse.ArgumentParser(description="texts of the cluster by language")
    sub = ap.add_subparsers(dest="cmd", required=True)
    t = sub.add_parser("table")
    t.add_argument("flash")
    t.add_argument("out")
    t.add_argument("--main", help="the main image: add the names of the menu items")
    t.add_argument("--tsv", help="a folder: also write the rows as tab-separated files for a spreadsheet")
    args = ap.parse_args()
    data = open(args.flash, "rb").read()
    rows, blocks, others = table(data)
    with open(args.out, "w", encoding="utf-8") as f:
        f.write("# Тексты приборки по языкам\n\n")
        f.write("Код — имя набора, номер строки в наборе и адрес английского текста (data-flash: 0x30000000 + смещение; для меню — адрес записи в главном образе). Буквы — коды шрифта приборки: 0x8B… — кириллица без латинских двойников, 0x0B…0x1F и 0x07 — латинские буквы с диакритикой; кириллица под латинскими кодами (А В Е К М Н О Р С Т Х а е о р с у х) восстановлена по словам, где есть своя кириллическая буква. Блоки языков в data-flash: %s.\n\n" % ", ".join("%s %06X…%06X" % (l, a, b) for l, (a, b) in blocks.items()))
        f.write("Генерация: `tools/texts.py table img/1122-preFL-flash.bin <этот файл> --main img/1122-preFL-main.bin`.\n\n")
        f.write("## Выровненные наборы\n\n")
        for title, items in rows.items():
            f.write("### %s (%d)\n\n" % (title, len(items)))
            f.write("| Код | " + " | ".join(LANGS) + " |\n|---|" + "---|" * len(LANGS) + "\n")
            for code, cells, _, _ in items:
                f.write("| " + code + " | " + " | ".join(cells[l] for l in LANGS) + " |\n")
            f.write("\n")
        if args.main:
            main = open(args.main, "rb").read()
            f.write("### Меню — имена пунктов главного образа (10 слотов: EN DE IT FR ES TR RU NL PL SV)\n\n")
            slots = ["EN", "DE", "IT", "FR", "ES", "TR", "RU", "NL", "PL", "SV"]
            f.write("| Код | " + " | ".join(slots) + " |\n|---|" + "---|" * len(slots) + "\n")
            for code, names in sorted(menu_rows(main).items()):
                f.write("| " + code + " | " + " | ".join(decode(n, l).replace("|", "\\\\|") for n, l in zip(names, slots)) + " |\n")
            f.write("\n")
        f.write("## Прочие тексты — по языку блока и по порядку в файле\n\n")
        f.write("| Код | Язык | Текст |\n|---|---|---|\n")
        for lang in LANGS:
            for off, raw in others[lang]:
                f.write("| T%06X | %s | %s |\n" % (off, lang, decode(raw, lang).replace("|", "\\\\|")))
        begin = blocks["PT"][0]
        f.write("\n## Тексты внутри страниц (окна `1F 07 00 B9 00 03 00 <id>`) после португальского блока — по порядку в файле; язык виден по тексту\n\n")
        f.write("| Код | Окно | Текст |\n|---|---|---|\n")
        for off, wid, raw in window_texts(data):
            if off >= begin:
                f.write("| W%06X | %02X | %s |\n" % (off, wid, decode(raw, "XX").replace("|", "\\\\|")))
    print({t: len(v) for t, v in rows.items()}, "others:", {l: len(v) for l, v in others.items()}, "->", args.out)
    if args.tsv:
        write_tsv(args.tsv, rows, others, window_texts(data), blocks["PT"][0],
                  menu_rows(open(args.main, "rb").read()) if args.main else {})


FIX = ["Язык исправления", "Исправленный текст", "Комментарий"]


def cell(text):
    """A cell for a spreadsheet: a value it would turn into a formula or a number gets a leading apostrophe."""
    text = str(text).replace("\t", " ").replace("\r", " ").replace("\n", " ")
    plain = re.match(r"\s*[=+@-]", text) or re.fullmatch(r"\s*[-+.,:\d/%\s]+", text)
    return ("'" + text) if plain and text.strip() else text


def write_tsv(folder, rows, others, windows, pt_begin, menu):
    """The rows of the table as tab-separated files; the codes are those of the Markdown table."""
    os.makedirs(folder, exist_ok=True)
    slots = ["EN", "DE", "IT", "FR", "ES", "TR", "RU", "NL", "PL", "SV"]
    with open(os.path.join(folder, "texts.tsv"), "w", encoding="utf-8") as f:
        f.write("\t".join(["Код", "Набор"] + LANGS + ["Адрес EN (data-flash)", "RU, байт"] + FIX) + "\n")
        for title, items in rows.items():
            for code, cells, sizes, en in items:
                f.write("\t".join([cell(code), title] + [cell(cells[l]) for l in LANGS] + ["3000%06X" % en if en else "", str(sizes["RU"])] + [""] * 3) + "\n")
        for code, names in sorted(menu.items()):
            cells = {l: (decode(n, l) if n else "") for l, n in zip(slots, names)}
            cells["PT"] = ""
            size = len(names[6]) if len(names) > 6 else 0
            f.write("\t".join([cell(code), "Меню"] + [cell(cells[l]) for l in LANGS] + [code[5:], str(size)] + [""] * 3) + "\n")
    with open(os.path.join(folder, "others.tsv"), "w", encoding="utf-8") as f:
        f.write("\t".join(["Код", "Язык", "Текст", "Байт"] + FIX) + "\n")
        for lang in LANGS:
            for off, raw in others[lang]:
                f.write("\t".join([cell("T%06X" % off), lang, cell(decode(raw, lang)), str(len(raw))] + [""] * 3) + "\n")
    with open(os.path.join(folder, "windows.tsv"), "w", encoding="utf-8") as f:
        # the pages repeat the same texts many times: a row per distinct text (of three bytes and more), where it is met
        groups = {}
        for off, wid, raw in windows:
            letters = sum(1 for b in raw if 0x41 <= b <= 0x7A or b >= 0x80 or 0x0B <= b <= 0x1F)
            if off >= pt_begin and len(raw) >= 3 and letters >= 2:
                groups.setdefault(raw, []).append((off, wid))
        f.write("\t".join(["Код", "Окна", "Текст", "Байт", "Повторов"] + FIX) + "\n")
        for raw, places in sorted(groups.items(), key=lambda kv: kv[1][0]):
            offs = sorted({"%02X" % wid for _, wid in places})
            f.write("\t".join([cell("W%06X" % places[0][0]), cell(" ".join(offs)), cell(decode(raw, "XX")), str(len(raw)),
                               str(len(places))] + [""] * 3) + "\n")


if __name__ == "__main__":
    main()
