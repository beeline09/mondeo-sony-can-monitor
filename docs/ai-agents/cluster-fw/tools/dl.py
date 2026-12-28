"""Downloads every file of a public Yandex Disk tree listing (path, type, size, md5, url) into a mirror directory, checking md5.

usage: python3 -I dl.py <tree.tsv> <destination dir> [parallel]
"""
import hashlib, os, sys, time, urllib.parse, urllib.request
from concurrent.futures import ThreadPoolExecutor

TSV, DEST = sys.argv[1], sys.argv[2]
PARALLEL = int(sys.argv[3]) if len(sys.argv) > 3 else 4
KEY = "https://disk.yandex.ru/d/vd0iIALAGTW2Vg"
UA = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Safari/537.36"


def fetch(url):
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=120) as r:
        return r.read()


def fresh_url(path):
    query = urllib.parse.urlencode({"public_key": KEY, "path": path})
    data = fetch("https://cloud-api.yandex.net/v1/disk/public/resources/download?" + query)
    start = data.index(b'"href":"') + len(b'"href":"')
    end = data.index(b'"', start)
    return data[start:end].decode().replace("\\/", "/")


def md5_of(path):
    h = hashlib.md5()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def save(path, blob):
    tmp = path + ".part"
    with open(tmp, "wb") as f:
        f.write(blob)
    os.replace(tmp, path)


def work(row):
    full, size, md5, url = row[0].strip(), int(row[2]), row[3], row[4]
    target = os.path.join(DEST, full.lstrip("/"))
    os.makedirs(os.path.dirname(target), exist_ok=True)
    if os.path.exists(target) and os.path.getsize(target) == size and md5_of(target) == md5:
        return "cached  %s" % full
    for attempt in range(6):
        try:
            blob = fetch(url) if attempt % 2 == 0 else fetch(fresh_url(full))
            if len(blob) != size or hashlib.md5(blob).hexdigest() != md5:
                raise IOError("size/md5 mismatch (%d of %d)" % (len(blob), size))
            save(target, blob)
            return "ok      %s (%d)" % (full, size)
        except Exception as e:  # noqa
            err = e
            time.sleep(3 + attempt * 3)
    return "FAILED  %s: %s" % (full, err)


rows = [l.rstrip("\n").split("\t") for l in open(TSV, encoding="utf-8") if l.split("\t")[1] == "file"]
print("files to fetch:", len(rows), flush=True)
with ThreadPoolExecutor(PARALLEL) as pool:
    for line in pool.map(work, rows):
        print(line, flush=True)
print("done", flush=True)
