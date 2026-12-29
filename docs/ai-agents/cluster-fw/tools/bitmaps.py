#!/usr/bin/env python3
"""Exports the bitmaps of the cluster firmware (motral 1122 preFL) to PNG — the pictures of chapter 20.

    python3 -I bitmaps.py export --main img/1122-preFL-main.bin --data img/1122-preFL-flash.bin --out DIR

Writes into DIR:
    png/NNN_<descriptor>_<W>x<H>.png     the main catalogue: 227 pointers at 0x732CC, NNN = the number a page uses
    png_all/B<id>_<descriptor>_<W>x<H>.png  every descriptor the images refer to (the catalogue and the other pointer
                                            tables alike); <id> is kept from the files already in DIR/png_all, new pictures
                                            get numbers after the last one
    sheets/sheet_NN.png                   contact sheets of the main catalogue, 50 per sheet

Formats (chapter 20.1): the descriptor is 20 bytes big-endian {w:u16, h:u16, w:u16, bpp:u16, pixels:u32, colours:u32,
method:u32}; the pixel stream is RLE of byte pairs (count, value): count >= 1 — count pixels of value, count = 0 — the
next `value` bytes are pixels one by one. Colours come from the first palette (0x76788, `{00, B, G, R}` × 256); value 0 is
transparent where the colour block's flags word is not zero, black where it is (the nine full-screen frames).

The decoded PNGs are Ford's pictures: they stay out of the repository (the folders are in .gitignore); this file has
nothing of Ford's and belongs to the repository.
"""
import argparse
import os
import re
import struct
import sys

try:
    from PIL import Image
except ImportError:  # the simulator's venv has Pillow
    sys.exit("Pillow is needed: run with ConversPlusSimulator/venv/bin/python")

MAIN_BASE, DATA_BASE = 0x5000, 0x30000000
CATALOGUE = 0x732CC
PALETTES = (0x76788, 0x77388, 0x76B88, 0x77788, 0x76F88)
METHOD_COMPRESSED = 0x5638
PER_SHEET = 50


class Images:
    def __init__(self, main, data):
        self.main, self.data = main, data

    def read(self, addr, n):
        if MAIN_BASE <= addr < MAIN_BASE + len(self.main):
            return self.main[addr - MAIN_BASE:addr - MAIN_BASE + n]
        if DATA_BASE <= addr < DATA_BASE + len(self.data):
            return self.data[addr - DATA_BASE:addr - DATA_BASE + n]
        return None

    def u32(self, addr):
        b = self.read(addr, 4)
        return None if b is None or len(b) < 4 else struct.unpack(">I", b)[0]


def descriptor(img, addr):
    """The 20-byte descriptor at addr, or None when there is none."""
    b = img.read(addr, 20)
    if b is None or len(b) < 20:
        return None
    w, h, w2, bpp, pixels, colours, method = struct.unpack(">4H3I", b)
    if not (0 < w <= 1024 and 0 < h <= 1024 and w2 >= w and method in (0, METHOD_COMPRESSED)):
        return None
    if img.read(pixels, 1) is None or (colours and img.read(colours, 1) is None):
        return None
    return w, h, bpp, pixels, colours, method


def decode(img, desc):
    """The pixels of the descriptor: bytes w*h, or None when the stream does not end exactly at w*h."""
    w, h, bpp, pixels, colours, method = desc
    if bpp:
        raw = img.read(pixels, w * h * ((bpp + 7) // 8))
        return None if raw is None or len(raw) < w * h * ((bpp + 7) // 8) else raw
    out = bytearray()
    pos = pixels
    total = w * h
    while len(out) < total:
        pair = img.read(pos, 2)
        if pair is None or len(pair) < 2:
            return None
        count, value = pair[0], pair[1]
        pos += 2
        if count:
            out += bytes([value]) * count
        else:
            lit = img.read(pos, value)
            if lit is None or len(lit) < value:
                return None
            out += lit
            pos += value
    return bytes(out) if len(out) == total else None


def colour_table(img, colours):
    """{value: (b, g, r)} of the colour block, or None when the picture uses the palette as it is."""
    if not colours:
        return None
    n = img.u32(colours)
    table = img.u32(colours + 8)
    if not n or n > 256 or not table:
        return None
    out = {}
    for i in range(n):
        b = img.read(table + 4 * i, 4)
        if b is None or len(b) < 4:
            return None
        out[i] = (b[1], b[2], b[3])
    return out


def palette(img, addr=PALETTES[0]):
    out = []
    for i in range(256):
        b = img.read(addr + 4 * i, 4)
        if b is None or len(b) < 4:
            return None
        out.append((b[1], b[2], b[3]))
    return out


def to_image(img, desc, pal):
    px = decode(img, desc)
    if px is None:
        return None
    w, h = desc[0], desc[1]
    table = colour_table(img, desc[4])
    # Value 0 is not drawn only when the colour block says so — its flags word is not zero (as the dispatcher does,
    # `FUN_0003c040`): the nine full-screen frames have the word 0 and paint it black
    flags = img.u32(desc[4] + 4) if desc[4] else 0
    transparent = (flags or 0) != 0
    rgba = bytearray(w * h * 4)
    for i, v in enumerate(px):
        rgb = table.get(v, (0, 0, 0)) if table is not None else pal[v]
        rgba[4 * i:4 * i + 4] = bytes((rgb[2], rgb[1], rgb[0], 0 if v == 0 and transparent else 255))
    return Image.frombytes("RGBA", (w, h), bytes(rgba))


def catalogue(img):
    """[(number, descriptor address)] of the main catalogue."""
    out, addr = [], CATALOGUE
    while True:
        p = img.u32(addr)
        if not p:
            return out
        out.append((len(out), p))
        addr += 4


def all_descriptors(img):
    """
    Every descriptor that decodes cleanly: those some 4-aligned word of the images points to, and those nobody points
    to — reached by the firmware through an index into a row of descriptors (the needles, the gear letters, the
    tell-tale squares): found by the shape, a compressed descriptor ends with the method 0x5638 and its colour block and
    its pixel stream lie right before it.
    """
    found = set()
    candidates = set()
    for base, blob in ((MAIN_BASE, img.main), (DATA_BASE, img.data)):
        for off in range(0, len(blob) - 3, 4):
            p = struct.unpack_from(">I", blob, off)[0]
            if (p & 3) == 0:
                candidates.add(p)
        for off in range(0, len(blob) - 19, 4):
            if blob[off + 16:off + 20] == b"\x00\x00\x56\x38":
                pixels, colours = struct.unpack_from(">II", blob, off + 8)
                if pixels < base + off and (colours == 0 or colours < base + off):
                    candidates.add(base + off)
    for p in candidates:
        desc = descriptor(img, p)
        if desc is not None and decode(img, desc) is not None:
            found.add(p)
    return sorted(found)


def file_address(addr):
    """The address in a file name: six digits in the main image as the first export wrote them, eight in the data-flash."""
    return "%08X" % addr if addr >= DATA_BASE else "%06X" % addr


def existing_ids(dir_all):
    """{descriptor address: id} from the file names already in png_all."""
    ids = {}
    if not os.path.isdir(dir_all):
        return ids
    for name in os.listdir(dir_all):
        m = re.match(r"B(\d+)_([0-9A-F]{6,8})_", name)
        if m:
            ids[int(m.group(2), 16)] = int(m.group(1))
    return ids


def sheets(dir_sheets, files, img):
    """Contact sheets: 50 pictures per sheet, 10 per row, on a dark background, each 2x."""
    for old in [f for f in os.listdir(dir_sheets) if re.match(r"sheet_\d+\.png", f)]:
        os.unlink(os.path.join(dir_sheets, old))
    cell = 140
    for n in range(0, len(files), PER_SHEET):
        part = files[n:n + PER_SHEET]
        rows = (len(part) + 9) // 10
        sheet = Image.new("RGB", (10 * cell, rows * cell), (40, 44, 56))
        for i, (number, path) in enumerate(part):
            pic = Image.open(path).convert("RGBA")
            pic = pic.resize((pic.width * 2, pic.height * 2), Image.NEAREST)
            if pic.width > cell - 8 or pic.height > cell - 24:
                k = min((cell - 8) / pic.width, (cell - 24) / pic.height)
                pic = pic.resize((max(1, int(pic.width * k)), max(1, int(pic.height * k))), Image.NEAREST)
            x, y = (i % 10) * cell, (i // 10) * cell
            sheet.paste(pic, (x + (cell - pic.width) // 2, y + 20), pic)
        sheet.save(os.path.join(dir_sheets, "sheet_%02d.png" % (n // PER_SHEET + 1)))


def export(main_path, data_path, out):
    img = Images(open(main_path, "rb").read(), open(data_path, "rb").read())
    pal = palette(img)
    if pal is None:
        sys.exit("the palette is not in the image")
    dir_cat, dir_all, dir_sheets = (os.path.join(out, d) for d in ("png", "png_all", "sheets"))
    for d in (dir_cat, dir_all, dir_sheets):
        os.makedirs(d, exist_ok=True)
    ids = existing_ids(dir_all)
    next_id = max(ids.values()) + 1 if ids else 1
    files = []
    written = 0
    for number, addr in catalogue(img):
        desc = descriptor(img, addr)
        pic = to_image(img, desc, pal) if desc else None
        if pic is None:
            print("catalogue %3d: %08X is not a bitmap" % (number, addr))
            continue
        name = "%03d_%s_%dx%d.png" % (number, file_address(addr), pic.width, pic.height)
        path = os.path.join(dir_cat, name)
        pic.save(path)
        files.append((number, path))
        ids.setdefault(addr, next_id)
        next_id = max(next_id, ids[addr] + 1)
    for addr in all_descriptors(img):
        desc = descriptor(img, addr)
        pic = to_image(img, desc, pal)
        if pic is None:
            continue
        if addr not in ids:
            ids[addr] = next_id
            next_id += 1
        name = "B%d_%s_%dx%d.png" % (ids[addr], file_address(addr), pic.width, pic.height)
        if not os.path.exists(os.path.join(dir_all, name)):
            pic.save(os.path.join(dir_all, name))
            written += 1
    sheets(dir_sheets, files, img)
    print("png: %d, png_all: %d descriptors (%d new files), sheets: %d" % (len(files), len(ids), written, (len(files) + PER_SHEET - 1) // PER_SHEET))


def main():
    ap = argparse.ArgumentParser(description="exports the bitmaps of the cluster firmware to PNG")
    sub = ap.add_subparsers(dest="cmd", required=True)
    ex = sub.add_parser("export")
    ex.add_argument("--main", required=True, help="img/1122-preFL-main.bin (loaded at 0x5000)")
    ex.add_argument("--data", required=True, help="img/1122-preFL-flash.bin (loaded at 0x30000000)")
    ex.add_argument("--out", required=True, help="the folder to write png/, png_all/ and sheets/ into")
    args = ap.parse_args()
    export(args.main, args.data, args.out)


if __name__ == "__main__":
    main()
