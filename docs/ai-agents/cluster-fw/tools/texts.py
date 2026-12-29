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

With `--tsv`, the same rows are written as tab-separated files for a spreadsheet that other people correct in —
a language per column everywhere: `texts.tsv` (the aligned sets and the menu names), `others.tsv` (the pages and the
string tables of the language blocks, aligned across the languages by align_blocks), `windows.tsv` (the tail: the
AUX / USB / Bluetooth / SD / iPod pages of every language and the ACC / CD / radio / limiter tables, mixed_pages).
These files are also the original state of the Google Sheet where people correct the texts right in the cells: a
later diff of the sheet against them gives every correction.

The records of the region are `<len:u16> 00 00 <ptr:u32> <bytecode>` with the header `1F` (page) or `24` (pop-up
line); texts inside are `<op> <len> <text>` (page_records, page_texts). Each language owns [its AUX / CD / USB / iPod
/ dimming pages] [its phone set] [its pop-ups and other pages], but the first part lies at the end of the block of
the previous language (align_blocks gives it back). The tail after the Portuguese pages holds the pages of all
languages, language by language in the order MIXED_ORDER, and the loose ACC / CD / radio / limiter tables.
"""
import argparse
import difflib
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

    # 4. everything else — the pages and loose strings of the language blocks — is aligned into columns by align_blocks()
    return rows, blocks


PAGE_HEAD = bytes.fromhex("07 00 b9 00 03 00")     # the fixed part of a page header after `1F` (page) or `24` (pop-up line)
TEXT_OPS = frozenset((0x07, 0x55, 0x57, 0x86, 0x8F, 0xA0, 0xA6))   # `<op> <len> <text>` inside a page (8C, A4 are
#                                                                   # element opcodes with u16 operands, not text)


LETTERS = frozenset(range(0x41, 0x5B)) | frozenset(range(0x61, 0x7B)) | frozenset(CYRILLIC) | frozenset(LATIN_EXT) | {0x07}


def real_text(raw):
    """A string the scanner can trust: two letters at least (ASCII, Cyrillic codes, Latin with diacritics — any other
    byte above 0x7F is data), no control bytes (0x01…0x0A)."""
    return len(raw) >= 3 and sum(1 for b in raw if b in LETTERS) >= 2 and not any(b < 0x0B and b != 0x07 for b in raw)


def page_records(data):
    """Every page record of the text region, in the order of the file: (offset, length, header, id, kind). A record is
    `<len:u16> 00 00 <ptr:u32> <bytecode of len bytes>` and its bytecode begins with the header `1F` (a page) or `24`
    (a pop-up status line): `1F [03 02] 07 00 B9 00 03 00 <id>`."""
    lo, hi = REGION
    out, p = [], lo + (lo & 1)
    while p < hi - 17:
        if data[p + 2:p + 4] == b"\x00\x00" and data[p + 8] in (0x1F, 0x24):
            if data[p + 9:p + 11] == b"\x03\x02" and data[p + 11:p + 17] == PAGE_HEAD:
                n = 9
            elif data[p + 9:p + 15] == PAGE_HEAD:
                n = 7
            else:
                n = None
            length = struct.unpack_from(">H", data, p)[0]
            if n and n < length < 0x4000 and p + 8 + length <= hi:
                out.append((p, length, n, data[p + 8 + n], data[p + 8]))
                p += 8 + length + ((8 + length) & 1)
                continue
        p += 2
    return out


def page_texts(data, rec):
    """The texts of a page record: [(address of the text, raw)], in the order of the bytecode."""
    p, length, n, _, _ = rec
    begin, end, out, j = p + 8 + n + 1, p + 8 + length, [], p + 8 + n + 1
    while j < end - 2:
        ln = data[j]
        text = data[j + 1:j + 1 + ln]
        if data[j - 1] in TEXT_OPS and ln and j + 1 + ln <= end and textlike(text) and len(text) == ln and real_text(text):
            out.append((j + 1, text))
            j += 1 + ln
            continue
        j += 1
    return out


def loose_texts(data, begin, end, recs):
    """Real strings of [begin, end) that lie outside every page record, in the order of the file."""
    inside = [r for r in recs if r[0] < end and r[0] + 8 + r[1] > begin]
    out, i = [], begin
    while i < end:
        rec = next((r for r in inside if r[0] <= i < r[0] + 8 + r[1]), None)
        if rec:
            i = rec[0] + 8 + rec[1]
            continue
        got = is_string_at(data, i, end)
        if not got:
            i += 1
            continue
        if real_text(got[1]):
            out.append((i + 1, got[1]))
        i += 1 + got[0]
    return out


FOREIGN = {"RU": frozenset(CYRILLIC) | {0xD7, 0xF7, 0xCB, 0xEB}, "TR": {0x14, 0x15, 0x16, 0x81, 0x82},
           "PL": {0x07, 0x0F, 0x1B, 0x1C, 0x1D, 0x1E, 0x5E, 0x80, 0x89, 0x8A}}
FOREIGN_LETTERS = frozenset().union(*FOREIGN.values())


def looks_like(texts, lang):
    """False when a page put into the column of a language carries letters that only another language uses (the
    English block, for one, keeps pages of other languages among its own)."""
    used = {b for _, raw in texts for b in raw}
    return not any(used & codes for other, codes in FOREIGN.items() if other != lang)


def align_blocks(data, blocks, recs=None):
    """The eleven languages own parallel lists of records: the same pages in the same order with other texts (each
    list = the AUX / CD / USB / iPod / dimming pages of the language, its phone set, its pop-ups and its other pages).
    The lists are paired by runs of equal ids (the reference is the Russian list), the pages inside paired runs by
    position, the loose strings after paired pages by order. A pair of pages counts only when both carry the same
    number of texts. Everything without a pair stays as it is: one language per row.
    Returns (rows, singles, items, pairs): a row = {"where", "id", "cells": {language: [(address, raw), …]}}; a
    single = (language, where, address, raw)."""
    recs = recs if recs is not None else page_records(data)
    ref = "RU"
    items = {}
    # a block as cut by the phone sets is [phone set][pop-ups and pages of the language][the first part of the NEXT
    # language: its AUX / CD / USB / iPod / dimming pages]; that first part (everything after the last pop-up record
    # and the last id B2 page) is given back to its language, so that every language owns one list of records
    # where the next language begins inside a block: in the English block — after its last pop-up record; in the
    # others — at the run of twenty and more pages of id 51 (the dimming pages) that follows the run of id 33
    split = {}
    for lang, (b, e) in blocks.items():
        rs = [r for r in recs if b <= r[0] < e]
        if lang == "EN":
            last = max([k for k, r in enumerate(rs) if r[4] == 0x24] or [0]) + 1
        else:
            last = len(rs)
            for k in range(len(rs) - 21):
                if rs[k][3] == 0x51 and rs[k][4] == 0x1F and all(r[3] == 0x51 and r[4] == 0x1F for r in rs[k:k + 21]) \
                        and any(r[3] == 0x33 for r in rs[:k]):
                    last = k
                    break
        split[lang] = (rs[:last], rs[last:])
    order = list(blocks)
    for n, lang in enumerate(order):
        head = split[order[n - 1]][1] if n else []
        items[lang] = []
        rs = head + split[lang][0]
        for k, r in enumerate(rs):
            after = rs[k + 1][0] if k + 1 < len(rs) else blocks[lang][1]
            items[lang].append(dict(id=r[3], texts=page_texts(data, r), loose=loose_texts(data, r[0] + 8 + r[1], after, recs), rec=r))
    # the pages of a block come in runs of one id; the runs are the same in every block up to their order and length
    # (English has whole runs moved and more pages of some ids), so the runs are aligned first, then the pages inside
    # paired runs by position
    pairs = {}
    for lang in LANGS:
        pairs[lang] = {}
        runs = {}
        for name in (ref, lang):
            runs[name] = []
            for k, it in enumerate(items[name]):
                key = (it["id"], it["rec"][4])
                if runs[name] and runs[name][-1][0] == key:
                    runs[name][-1][2] += 1
                else:
                    runs[name].append([key, k, 1])            # [key, first index, count]
        a, b = [r[0] for r in runs[ref]], [r[0] for r in runs[lang]]
        for tag, i1, i2, j1, j2 in difflib.SequenceMatcher(None, a, b, autojunk=False).get_opcodes():
            if tag == "equal" or (tag == "replace" and (i2 - i1) == (j2 - j1)):
                for d in range(i2 - i1):
                    ra, rb = runs[ref][i1 + d], runs[lang][j1 + d]
                    for n in range(min(ra[2], rb[2])):
                        pairs[lang][ra[1] + n] = rb[1] + n
    rows, paired = [], {lang: set(p.values()) for lang, p in pairs.items()}
    # a pair counts only when both pages carry the same number of texts (the pages of one kind have the same elements in
    # every language); the rest stays without a pair — the English block, with its moved runs and twice as many pages of
    # some ids, pairs badly by position
    for lang in LANGS:
        for i, j in list(pairs[lang].items()):
            if len(items[ref][i]["texts"]) != len(items[lang][j]["texts"]) or not looks_like(items[lang][j]["texts"], lang):
                del pairs[lang][i]
        paired[lang] = set(pairs[lang].values())
    n = len(items[ref])
    for i in range(n):
        row = dict(where="страница %02X" % items[ref][i]["id"], id="%02X" % items[ref][i]["id"], cells={})
        for lang in LANGS:
            if i in pairs[lang]:
                row["cells"][lang] = items[lang][pairs[lang][i]]["texts"]
        rows.append(row)
        # the loose strings after the page, up to the next paired page of the language: a row per table (a table =
        # strings lying one after another), the languages paired by the size of the table
        raw = {}
        for lang in LANGS:
            j = pairs[lang].get(i)
            if j is not None:
                k, out = j, []
                while k < len(items[lang]) and (k == j or k not in paired[lang]):
                    out += items[lang][k]["loose"]
                    k += 1
                raw[lang] = split_tables(out)
        for n, table in enumerate(raw.get(ref, [])):
            gap = dict(where="после страницы %02X" % items[ref][i]["id"], id="", cells={}, raw={})
            for lang, tables in raw.items():
                if n < len(tables) and len(tables[n]) == len(table):
                    gap["raw"][lang] = tables[n]
            rows.append(gap)
    singles = []
    for lang in LANGS:
        # the Portuguese tail (everything after its last paired page) is the mixed region of mixed_pages()
        tail = max(pairs["PT"]) + 1 if pairs["PT"] else 0
        for k, it in enumerate(items[lang]):
            if k in paired[lang] or (lang == "PT" and k >= tail):
                continue
            for off, raw_ in it["texts"]:
                singles.append((lang, "страница %02X" % it["id"], off, raw_))
            for off, raw_ in it["loose"]:
                singles.append((lang, "после страницы %02X" % it["id"], off, raw_))
    # a table goes into the row of its language; some tables are stored a block earlier than their language (the
    # Russian "Interior scan" table lies in the Turkish block) — a row whose cells carry the letters of other
    # languages is moved one language on when that removes the mismatch
    for row in rows:
        if not row.get("raw"):
            continue
        cells = dict(row["raw"])
        wrong = sum(1 for lang, out in cells.items() if not looks_like(out, lang))
        moved = {LANGS[LANGS.index(lang) + 1] if LANGS.index(lang) + 1 < len(LANGS) else lang: out for lang, out in cells.items()}
        wrong_moved = sum(1 for lang, out in moved.items() if not looks_like(out, lang))
        if wrong >= 2 and wrong_moved < wrong:
            cells = moved
        for lang, out in row["raw"].items():
            if lang not in cells or cells[lang] is not out:
                singles += [(lang, row["where"], off, raw_) for off, raw_ in out]
        row["cells"] = cells
        del row["raw"]
    return rows, singles, items, pairs


MIXED_ORDER = ["EN", "NL", "FR", "DE", "IT", "PL", "PT", "RU", "ES", "SV", "TR"]   # the order of the languages in the
#                                                                               # mixed tail — not the firmware's order


def split_tables(strings):
    """Strings lying one after another form a table: [[(address, raw), …], …]."""
    tables = []
    for off, raw in strings:
        if tables and tables[-1][-1][0] + len(tables[-1][-1][1]) == off:
            tables[-1].append((off, raw))
        else:
            tables.append([(off, raw)])
    return tables


def split_tables(strings):
    """Strings lying one after another form a table: [[(address, raw), …], …]."""
    tables = []
    for off, raw in strings:
        if tables and tables[-1][-1][0] + len(tables[-1][-1][1]) == off:
            tables[-1].append((off, raw))
        else:
            tables.append([(off, raw)])
    return tables


def family_key(raw):
    """The text of a tail string in lower case without the leading font code (the first byte 0x0D…0x13 of some
    strings) and the surrounding spaces."""
    text = decode(raw, "XX").strip().lower()
    return text.lstrip("".join(chr(c) for c in range(0x80, 0x100)) + "".join(chr(c) for c in range(0x0B, 0x20)) + "\r")


SEEK = ("zoek", "recherche", "seek", "cerca", "szuka", "procura", "поиск", "busca", "sök", "ara")
LIMITER = ("speed", "geschw", "limit", "hız", "огран", "snelh", "ograni", "hastig")


def tail_tables(loose):
    """The loose tables of the tail, in the order of the file (firmware 1122):
      * ACC with the limiter: ten languages (MIXED_ORDER without English), each a table of ten strings and a variant
        of seven for cars without the limiter; every table begins with «ACC» («AКК» in Russian);
      * CD: the same ten languages, ten strings each (Polish has nine), each begins with «CD»;
      * radio tuning: the seek string of every language with its «MHz» / «KHz» after it;
      * speed limiter title: eleven languages in the order of LANGS, four strings each.
    Returns (rows, rest): a row = {"code", "title", "cells": {language: [(address, raw), …]}}."""
    keys = [family_key(raw) for _, raw in loose]
    ten, end = MIXED_ORDER[1:], len(loose)
    acc = [k for k, key in enumerate(keys) if key in ("acc", "aкк")]
    cd = [k for k, key in enumerate(keys) if key == "cd"]
    lim = [k for k, key in enumerate(keys) if key.startswith(LIMITER) and cd and k > cd[-1]]
    tables = []
    if len(acc) == 20:
        full, variant = acc[0::2], acc[1::2]
        stop = cd[0] if cd else end
        tables.append(("ACC", "ACC", ten, [loose[full[i]:variant[i]] for i in range(10)]))
        tables.append(("ACC-", "ACC без ограничителя", ten, [loose[variant[i]:full[i + 1] if i < 9 else stop] for i in range(10)]))
    if len(cd) == 10:
        tables.append(("CD", "CD", ten, [loose[cd[i]:cd[i + 1] if i < 9 else cd[i] + 10] for i in range(10)]))
        radio_start = cd[-1] + 10
        seek = [k for k in range(radio_start, lim[0] if lim else end) if keys[k].startswith(SEEK)]
        if len(seek) == 10:
            bounds = seek + [lim[0] if lim else end]
            tables.append(("R", "Радио", ten, [loose[bounds[i]:bounds[i + 1]] for i in range(10)]))
    if len(lim) == 11:
        bounds = lim + [end]
        tables.append(("LIM", "Ограничитель скорости", LANGS, [loose[bounds[i]:bounds[i + 1]] for i in range(11)]))
    rows, used = [], set()
    for code, title, order, per in tables:
        for j in range(max(len(t) for t in per)):
            row = dict(code="%s-%02d" % (code, j + 1), title=title, cells={})
            for i, lang in enumerate(order):
                if j < len(per[i]):
                    row["cells"][lang] = [per[i][j]]
                    used.add(id(per[i][j]))
            rows.append(row)
    return rows, [x for x in loose if id(x) not in used]


def mixed_pages(data, items, pairs):
    """The tail of the Portuguese block holds the pages of every language — AUX / USB / Bluetooth / SD / iPod with
    their statuses, and the loose tables (ACC, CD, radio, speed limiter). For one id the pages (header 1F) and the
    pop-up lines (24) form two lists, each going language by language in the order MIXED_ORDER with the same list of
    status texts in every language: record n·k + j is the j-th status of the n-th language when the length of the list
    divides by eleven. The loose tables are split by tail_tables().
    Returns (rows, singles): a row = {"code", "title", "cells": {language: [(address, raw), …]}}."""
    paired = set(pairs["PT"].values())
    by_key, loose = {}, []
    for k, it in enumerate(items["PT"]):
        if k in paired:
            continue
        if it["texts"]:
            by_key.setdefault((it["id"], it["rec"][4]), []).append(it)
        loose += it["loose"]
    if paired:                                     # the strings between the last paired page and the tail are the tail's too
        loose = items["PT"][max(paired)]["loose"] + loose
    rows, singles = [], []
    for (wid, kind), its in sorted(by_key.items()):
        k, ok = len(its) // len(LANGS), len(its) >= len(LANGS) and len(its) % len(LANGS) == 0
        if not ok:
            singles += [("PT", "страница %02X" % wid, off, raw) for it in its for off, raw in it["texts"]]
            continue
        title = decode(its[0]["texts"][0][1], "EN") if its[0]["texts"] else ""
        for j in range(k):                          # one record = one status of the page
            row = dict(code="%02X%s-%02d" % (wid, "" if kind == 0x1F else "p", j + 1), title=title, cells={})
            for n, lang in enumerate(MIXED_ORDER):
                t = its[n * k + j]["texts"]
                row["cells"][lang] = t[1:] if len(t) > 1 else []
            rows.append(row)
    more, rest = tail_tables(loose)
    rows += more
    singles += [("PT", "хвост португальского блока", off, raw) for off, raw in rest]
    return rows, singles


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
    rows, blocks = table(data)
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
        aligned, singles, items, pairs = align_blocks(data, blocks)
        mixed, unmixed = mixed_pages(data, items, pairs)
        singles += unmixed
        md_table(f, "Прочие тексты — страницы и строки между ними по языкам", ["Код", "Где", "Окно"] + LANGS,
                 [("P%04d" % (i + 1), r["where"], r["id"], r["cells"]) for i, r in enumerate(aligned) if any(r["cells"].values())],
                 [("P%04d" % (len(aligned) + k + 1), lang, place, off, raw) for k, (lang, place, off, raw) in enumerate(singles)], "")
        md_table(f, "Страницы AUX / USB / Bluetooth / SD / iPod — по языкам (хвост португальского блока: порядок языков в файле — %s)"
                 % " ".join(MIXED_ORDER), ["Код", "Заголовок"] + LANGS, [(r["code"], r["title"], r["cells"]) for r in mixed], [], "")
    print({t: len(v) for t, v in rows.items()}, "pages aligned:", sum(1 for r in aligned if any(r["cells"].values())),
          "singles:", len(singles), "mixed:", len(mixed), "->", args.out)
    if args.tsv:
        write_tsv(args.tsv, rows, aligned, singles, mixed, menu_rows(open(args.main, "rb").read()) if args.main else {})


def md_table(f, title, head, cells_rows, singles, where):
    """A Markdown table: `cells_rows` = (code, …, {language: [(address, raw), …]}); one Markdown row per text index."""
    f.write("## %s (%d)\n\n" % (title, len(cells_rows)))
    f.write("| " + " | ".join(head[1:]) + " |\n|---|" + "---|" * (len(head) - 1) + "\n")
    for row in cells_rows:
        code, cells = row[0], row[-1]
        for j in range(max([len(v) for v in cells.values()] + [1])):
            f.write("| " + " | ".join([cell(c) for c in row[1:-1]] + [md_text(cells[l][j], l) if j < len(cells.get(l, [])) else "" for l in LANGS]) + " |\n")
    f.write("\n")
    if singles:
        f.write("Без пары в других языках (%d):\n\n| Код | Где | Язык | Текст |\n|---|---|---|---|\n" % len(singles))
        for code, lang, place, off, raw in singles:
            f.write("| %s | %s | %s | %s |\n" % (code, place, lang, md_text((off, raw), lang)))
        f.write("\n")


def md_text(item, lang):
    off, raw = item
    return "%s `@%06X`" % (decode(raw, lang).replace("|", "\\\\|"), off)


def cell(text):
    """A cell for a spreadsheet: a value it would turn into a formula or a number gets a leading apostrophe."""
    text = str(text).replace("\t", " ").replace("\r", " ").replace("\n", " ")
    plain = re.match(r"\s*[=+@-]", text) or re.fullmatch(r"\s*[-+.,:\d/%\s]+", text)
    return ("'" + text) if plain and text.strip() else text


def write_tsv(folder, rows, aligned, singles, mixed, menu):
    """The rows of the table as tab-separated files; the codes are those of the Markdown table."""
    os.makedirs(folder, exist_ok=True)
    slots = ["EN", "DE", "IT", "FR", "ES", "TR", "RU", "NL", "PL", "SV"]
    with open(os.path.join(folder, "texts.tsv"), "w", encoding="utf-8") as f:
        f.write("\t".join(["Код", "Набор"] + LANGS + ["Адрес EN (data-flash)", "RU, байт"]) + "\n")
        for title, items in rows.items():
            for code, cells, sizes, en in items:
                f.write("\t".join([cell(code), title] + [cell(cells[l]) for l in LANGS] + ["3000%06X" % en if en else "", str(sizes["RU"])]) + "\n")
        for code, names in sorted(menu.items()):
            cells = {l: (decode(n, l) if n else "") for l, n in zip(slots, names)}
            cells["PT"] = ""
            size = len(names[6]) if len(names) > 6 else 0
            f.write("\t".join([cell(code), "Меню"] + [cell(cells[l]) for l in LANGS] + [code[5:], str(size)]) + "\n")
    with open(os.path.join(folder, "others.tsv"), "w", encoding="utf-8") as f:
        f.write("\t".join(["Код", "Где", "Окно"] + LANGS + ["Адрес EN", "Адрес RU"]) + "\n")
        for i, r in enumerate(aligned):
            cells = r["cells"]
            if not any(cells.values()):
                continue
            for j in range(max(len(v) for v in cells.values())):
                en = cells.get("EN", [])
                ru = cells.get("RU", [])
                f.write("\t".join([cell("P%04d" % (i + 1)), r["where"], cell(r["id"])]
                                  + [cell(decode(cells[l][j][1], l)) if j < len(cells.get(l, [])) else "" for l in LANGS]
                                  + ["3000%06X" % en[j][0] if j < len(en) else "", "3000%06X" % ru[j][0] if j < len(ru) else ""]) + "\n")
        for k, (lang, place, off, raw) in enumerate(singles):
            f.write("\t".join([cell("P%04d" % (len(aligned) + k + 1)), place, ""] + [cell(decode(raw, lang)) if l == lang else "" for l in LANGS] + ["", ""]) + "\n")
    with open(os.path.join(folder, "windows.tsv"), "w", encoding="utf-8") as f:
        f.write("\t".join(["Код", "Заголовок"] + LANGS + ["Адрес EN"]) + "\n")
        for r in mixed:
            cells = r["cells"]
            f.write("\t".join([cell(r["code"]), cell(r["title"])]
                              + [cell(" / ".join(decode(raw, l) for _, raw in cells.get(l, []))) for l in LANGS]
                              + [" / ".join("3000%06X" % off for off, _ in cells.get("EN", []))]) + "\n")


if __name__ == "__main__":
    main()
