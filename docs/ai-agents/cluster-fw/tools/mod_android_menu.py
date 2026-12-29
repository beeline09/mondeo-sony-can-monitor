#!/usr/bin/env python3
"""Adds the item «Меню Android» / «Android Menu» to the main menu of the cluster firmware (motral 1122 preFL).

    python3 -I mod_android_menu.py --main img/1122-preFL-main.bin --out build/mod/1122-preFL-main.bin [--gcc DIR]

What it does to the main image (loaded at 0x5000; chapter 05 of docs/ai-agents/cluster-fw):

* the screen record of the main menu — the header of 0x48 bytes at 0x7B9FC (its last word is the icon/state table of
  «Navigation») and ten item records of 0x48 bytes after it, `{type 0x0100002A, name[11], available, on_open, icons, 0, 0,
  flag}` (`FUN_00044ddc` reads `available` at +0x78 + 0x48·i, `on_open` at +0x7C + 0x48·i, `flag` at +0x8C + 0x48·i) —
  is copied into the linker filler at MOD_BASE (0xC6000) with one item more: our item goes right after «Navigation», so
  it is the first when the navigation is not available and the second when it is; the item count (the u16 at +8 of the
  header) becomes 11;
* the nineteen literal-pool words that point at 0x7B9FC are pointed at the copy;
* the item: `0x0100002A, name[11], available, on_open, icons, 0, 0, flag` — the names are «Android Menu» in every slot
  but the Russian one («Меню Android» in the font codes of the cluster), `on_open` is the firmware's own «return 0»
  (FUN_0004ba2c, that of «Trip computer»: nothing is opened yet), `icons` is the table of «CD» (0x7B8C0: the disc of the
  CD-MP3 function), `flag` is 0;
* `available` is our function, compiled from the C below with the installed arm-none-eabi-gcc in big-endian Thumb (the
  format of the image): the item is available while the cluster receives the frame 4D2 (the one multimedia-bus frame whose
  payload the firmware never reads) with the byte 0 equal to 0xA5 — that is the «configuration frame»: the head unit with
  the Android menu sends `4D2  A5 00 00 00 00 00 00 00`.

Nothing of Ford's is in this file: it patches the user's own copy of the image and must be given one.
"""
import argparse
import os
import re
import struct
import subprocess
import sys
import tempfile

MAIN_BASE = 0x5000
MENU = 0x7B9FC          # the screen record of the main menu in the stock image
ITEMS = 10
ITEM_SIZE = 0x48
HEADER_SIZE = 0x48   # 18 words; its last word is the icon/state table of «Navigation» (0x7B83C)
MOD_BASE = 0xC6000      # in the 0xEF filler 0xC5084…0xDA000
CODE_BASE = MOD_BASE + 0x400
ITEM_TYPE = 0x0100002A
OPEN_RETURN_0 = 0x4BA2D  # FUN_0004ba2c | 1 (Thumb)
ICONS_CD = 0x7B8C0
FRAME_RAW = 0x40006EDA   # the raw bytes of the frame 4D2
FRAME_VALID = 0x40006C58  # bit 0: the frame is being received
MAGIC = 0xA5

NAME_EN = b"Android Menu\x00"
NAME_RU = bytes([0x4D, 0x65, 0xAA, 0xD7, 0x20]) + b"Android\x00"   # «Меню Android»: М and е share the codes of M and e
RU_SLOT = 6               # EN DE IT FR ES TR RU NL PL SV PT

C_SOURCE = """int android_menu_available(void) {
    volatile unsigned char *raw = (volatile unsigned char *)0x%(RAW)08X;
    volatile unsigned char *valid = (volatile unsigned char *)0x%(VALID)08X;
    return (*valid & 1) && raw[0] == 0x%(MAGIC)02X;
}
""" % {"RAW": FRAME_RAW, "VALID": FRAME_VALID, "MAGIC": MAGIC}


def compile_available(gcc_dir):
    """The bytes of `android_menu_available` linked at CODE_BASE (big-endian Thumb) and its size."""
    d = tempfile.mkdtemp(prefix="zc_mod_")
    src, obj, elf, bin_ = (os.path.join(d, n) for n in ("a.c", "a.o", "a.elf", "a.bin"))
    open(src, "w").write(C_SOURCE)
    pref = os.path.join(gcc_dir, "arm-none-eabi-") if gcc_dir else "arm-none-eabi-"
    flags = ["-mcpu=arm7tdmi", "-mthumb", "-mbig-endian"]
    subprocess.run([pref + "gcc"] + flags + ["-Os", "-ffreestanding", "-fno-builtin", "-fno-stack-protector",
                    "-fomit-frame-pointer", "-c", src, "-o", obj], check=True)
    subprocess.run([pref + "gcc"] + flags + ["-nostdlib", "-Wl,-Ttext", hex(CODE_BASE), "-Wl,-e", "android_menu_available",
                    obj, "-o", elf], check=True)
    subprocess.run([pref + "objcopy", "-O", "binary", elf, bin_], check=True)
    code = open(bin_, "rb").read()
    for f in (src, obj, elf, bin_):
        os.unlink(f)
    os.rmdir(d)
    return code


def words(img, addr, n):
    return list(struct.unpack_from(">%dI" % n, img, addr - MAIN_BASE))


def put(img, addr, data):
    img[addr - MAIN_BASE:addr - MAIN_BASE + len(data)] = data


def patch(main, gcc_dir=None):
    img = bytearray(main)
    if len(img) != 1028096:
        sys.exit("not the 1122 preFL main image: %d bytes" % len(img))
    header = words(img, MENU, HEADER_SIZE // 4)
    if header[0] != 0x00930000 or (header[2] >> 16) != ITEMS or header[17] != 0x0007B83C or words(img, MENU + HEADER_SIZE, 1)[0] != ITEM_TYPE:
        sys.exit("the main menu record is not where chapter 05 says")
    if any(b != 0xEF for b in img[MOD_BASE - MAIN_BASE:CODE_BASE + 0x100 - MAIN_BASE]):
        sys.exit("0x%X…0x%X is not filler in this image" % (MOD_BASE, CODE_BASE + 0x100))
    first = MENU - MAIN_BASE + HEADER_SIZE
    items = [bytes(img[first + ITEM_SIZE * i:first + ITEM_SIZE * (i + 1)]) for i in range(ITEMS)]

    # our item
    str_en = MOD_BASE + 0x380
    str_ru = str_en + len(NAME_EN)
    code = compile_available(gcc_dir)
    if len(code) > 0x80:
        sys.exit("the predicate is too big: %d bytes" % len(code))
    names = [str_en] * 11
    names[RU_SLOT] = str_ru
    if len(ours_check := struct.pack(">18I", ITEM_TYPE, *names, CODE_BASE | 1, OPEN_RETURN_0, ICONS_CD, 0, 0, 0)) != ITEM_SIZE:
        sys.exit("the item record is not %d bytes" % ITEM_SIZE)
    ours = ours_check

    # the new record: header with eleven items, then Navigation, ours, the rest
    new_header = bytearray(bytes(img[MENU - MAIN_BASE:MENU - MAIN_BASE + HEADER_SIZE]))
    struct.pack_into(">H", new_header, 8, ITEMS + 1)
    record = bytes(new_header) + items[0] + ours + b"".join(items[1:])
    put(img, MOD_BASE, record)
    put(img, str_en, NAME_EN + NAME_RU)
    put(img, CODE_BASE, code)

    # the references to the record
    needle, repl = struct.pack(">I", MENU), struct.pack(">I", MOD_BASE)
    hits = [m.start() for m in re.finditer(re.escape(needle), bytes(img))]
    for h in hits:
        if h % 4 == 0:
            img[h:h + 4] = repl
    return bytes(img), len(hits), len(code)


def main():
    ap = argparse.ArgumentParser(description="add the «Android menu» item to the cluster's main menu")
    ap.add_argument("--main", required=True, help="the stock 1122 preFL main image")
    ap.add_argument("--out", required=True, help="where to write the patched image")
    ap.add_argument("--gcc", help="the directory of arm-none-eabi-gcc (default: PATH)")
    args = ap.parse_args()
    out, refs, size = patch(open(args.main, "rb").read(), args.gcc)
    os.makedirs(os.path.dirname(os.path.abspath(args.out)), exist_ok=True)
    open(args.out, "wb").write(out)
    print("patched: the record %05X -> %05X, %d references, the predicate %d bytes at %05X -> %s" % (MENU, MOD_BASE, refs, size, CODE_BASE, args.out))


if __name__ == "__main__":
    main()
