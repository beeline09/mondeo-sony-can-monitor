"""Decodes Volvo/Ford VBF 2.x container files: prints the header fields of every file given and, with -o, writes the raw payload.

usage: python3 -I vbf2bin.py [-o <output dir>] <file.vbf> [...]
The header is text up to the closing brace after file_checksum; the body of version 2.2 files is
big-endian start address (4), length (4) and then exactly `length` bytes of flash content (it begins with the 7-byte
block signature 7C C7 55 AA AA 55 C7 + F0 and ends with the same signature + F0 + CRC/checksum), then 2 bytes of CRC.

Do not confuse: the signature is part of the content. An image cut with the '}' + address + length in front is shifted
by 9 bytes — then every data-flash bitmap descriptor (table 0x732CC, 224 entries) is missed and the cluster draws no
backgrounds, icons or menu highlights (found on 2026-12-24 after a day of hunting a "missing highlight").
"""
import hashlib, os, re, sys

args = sys.argv[1:]
outdir = None
if args and args[0] == "-o":
    outdir, args = args[1], args[2:]
    os.makedirs(outdir, exist_ok=True)


def decode(path):
    data = open(path, "rb").read()
    m = re.search(rb"file_checksum\s*=\s*(0x[0-9A-Fa-f]+)\s*;", data[:20000])
    if data[:16].lower().startswith(b"vbf_version") and m:
        close = data.index(b"}", m.end())
        head = data[:close]
        body = data[close + 1:]
        fields = {}
        for key in (b"sw_part_number", b"sw_part_type", b"network", b"ecu_address", b"call", b"data_format", b"file_format"):
            fm = re.search(key + rb"\s*=\s*([^;]+);", head)
            fields[key.decode()] = fm.group(1).decode("latin-1").strip().strip('"') if fm else "-"
        em = re.search(rb"main node with ECU description:\s*(.+?)\s*\n", head)
        fields["ecu"] = em.group(1).decode("latin-1").strip() if em else "-"
        ver = re.search(rb"vbf_version\s*=\s*([\d.]+)", head)
        fields["ver"] = ver.group(1).decode() if ver else "-"
        erases = re.findall(rb"\{\s*(0x[0-9A-Fa-f]+)\s*,\s*(0x[0-9A-Fa-f]+)\s*\}", head[head.find(b"erase") - 20: head.find(b"file_checksum")]) if b"erase" in head else []
        fields["erase"] = " ".join("%s+%s" % (a.decode(), b.decode()) for a, b in erases)
        start = length = None
        if fields["ver"].startswith("2."):
            start = int.from_bytes(body[0:4], "big")
            length = int.from_bytes(body[4:8], "big")
            payload = body[8:8 + length]                  # адрес и длина — не содержимое; подпись 7C C7… — содержимое
        else:
            payload = body
        return fields, start, length, payload, data
    return None, None, None, None, data


for path in args:
    fields, start, length, payload, data = decode(path)
    name = os.path.basename(path)
    if fields is None:
        print("%-34s %9d  not a VBF header (%s)" % (name, len(data), data[:24].hex()))
        continue
    note = ""
    if length is not None and len(payload) != length:
        note = "  !! payload %d of %d" % (len(payload), length)
    print("%-34s %9d  v%s %-18s %-4s %-7s %-46s start=%s len=%s erase=[%s]%s" % (
        name, len(data), fields["ver"], fields["sw_part_number"], fields["sw_part_type"], fields["network"],
        fields["ecu"][:46], hex(start) if start is not None else "-", hex(length) if length is not None else "-",
        fields["erase"], note))
    if outdir and length is not None:
        target = os.path.join(outdir, re.sub(r"[^A-Za-z0-9._+-]", "_", name) + ".bin")
        with open(target, "wb") as f:
            f.write(payload)
        print("    -> %s  md5=%s  first bytes: %s" % (target, hashlib.md5(payload).hexdigest()[:10], payload[:24].hex(" ")))
