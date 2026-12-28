"""Extracts a zip into an empty directory, repairing file names stored without the UTF-8 flag.

usage: python3 -I unzip_safe.py <zip> <destination dir>
Names are decoded as UTF-8, cp1251 or cp866 (first that decodes); entries with ".." or absolute paths are refused.
"""
import os, sys, zipfile

SRC, DEST = sys.argv[1], sys.argv[2]
os.makedirs(DEST, exist_ok=True)
if os.listdir(DEST):
    raise SystemExit("destination is not empty: " + DEST)


def decode(info):
    raw = info.filename
    if info.flag_bits & 0x800:
        return raw
    try:
        raw = raw.encode("cp437")
    except UnicodeEncodeError:
        return raw
    for enc in ("utf-8", "cp1251", "cp866"):
        try:
            return raw.decode(enc)
        except UnicodeDecodeError:
            pass
    return raw.decode("utf-8", "replace")


with zipfile.ZipFile(SRC) as z:
    for info in z.infolist():
        name = decode(info).replace("\\", "/")
        parts = [p for p in name.split("/") if p not in ("", ".")]
        if any(p == ".." for p in parts) or name.startswith("/"):
            print("REFUSED", name)
            continue
        target = os.path.join(DEST, *parts)
        if info.is_dir() or name.endswith("/"):
            os.makedirs(target, exist_ok=True)
            continue
        os.makedirs(os.path.dirname(target), exist_ok=True)
        with z.open(info) as src, open(target, "wb") as dst:
            while True:
                chunk = src.read(1 << 20)
                if not chunk:
                    break
                dst.write(chunk)
        print("%9d  %s" % (info.file_size, name))
