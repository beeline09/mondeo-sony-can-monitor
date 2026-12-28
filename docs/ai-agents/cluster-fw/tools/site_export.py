"""Exports what is known mechanically about the frames of one bus as JSON for the protocol site.

usage: python3 -I site_export.py <decomp.c> <output.json> [bus]

Reads the same tables and indexes as mkdoc.py (the received messages with timeouts and handlers, the transmitted
messages with the buffers and their builders, the bit-exact signal map) and writes, per frame id:
  rx.<ID>: idx, dlc, buffer, filter, callback, timeout_ticks, timeout_handler,
           signals [{addr, width, spans [[byte, lo, hi]], copy, getters, users, note}], raw [...]
  tx.<ID>: [idx], dlc, flags, word, buffer, writers
`spans` are the bits of the frame a field is copied from (bit 0 is the least significant one).
"""
import json
import re
import sys

src_path, out_path = sys.argv[1], sys.argv[2]
BUS = int(sys.argv[3]) if len(sys.argv) > 3 else 0
BASE = 0x5000
img = open(src_path.replace("out/decomp.c", "img/1122-preFL-main.bin"), "rb").read()


def u16(a):
    return int.from_bytes(img[a - BASE:a - BASE + 2], "big")


def u32(a):
    return int.from_bytes(img[a - BASE:a - BASE + 4], "big")


def fun(v):
    if not v:
        return None
    if 0x1020304 <= v < 0x100000000 and v > 0x70000:
        return "%X?" % v
    return "FUN_%05x" % (v & ~1)


# ---- примечания к полям: мои предположения о смысле поля по коду потребителей (то же, что mkdoc.py кладёт в gen-signals.md)
NOTES = {
    0x40007810: "4DC", 0x4000780C: "4DB: биты доступности навигации (бит 0 = 1, бит 3 = 1 → флаги 0x100)", 0x40007811: "4DB",
    0x40007785: "4D4: телефон (1, 2, 3)", 0x40007787: "4D5: == 1 — доступен текст CD", 0x40007775: "4D0", 0x40007776: "4D0",
    0x40007777: "4D0: тип источника (1, 2, 5, 6 — радио-подобные, 2 — CD, 3 — чейнджер, 10 — навигация)",
    0x400076DD: "2E3: состояние шины (2 — ГУ без навигации)", 0x400076DE: "2E3",
    0x40007791: "2E4 (навигация держит бит 7, когда 2E3 == 2 и здесь 0)", 0x40007789: "2E4", 0x4000778A: "2E4",
    0x4000778B: "2E4", 0x4000778D: "2E4", 0x4000778E: "2E4",
    0x40007724: "1E6: == 0xA и следующее == 0xC → бит 9 флагов навигации", 0x40007725: "1E6: == 0xC",
    0x40007726: "1E6: бит 0 байта 2 (== 0)", 0x40007727: "1E6: биты 1–3 байта 2 ∈ {2, 4, 5}",
    0x4000772B: "1E6: младшие 4 бита байта 1 (AUX: 0xC)", 0x4000772D: "1E6 → FUN_62e24",
    0x4000772E: "1E6 → FUN_62bc8 (навигация, каждый цикл)",
    0x4000773D: "2D5: диапазон FM1 = 1, FM2 = 2, FM_AST = 3, MW = 4, LW = 5, FM3 = 6", 0x4000773E: "2D5",
    0x40007740: "2D5: частота",
    0x40007744: "2D8: общая громкость (0…30, 0x1F — звук выключен)", 0x40007745: "2D8", 0x40007746: "2D8", 0x40007747: "2D8",
    0x40007780: "2D9: громкость 0…30 (0x1F — звук выключен)", 0x40007781: "2D9", 0x40007782: "2D9", 0x40007783: "2D9",
    0x4000775C: "2DC", 0x4000775D: "2DC", 0x4000775E: "2DC", 0x40007749: "2DA", 0x4000774B: "2DA",
    0x40007730: "2D0", 0x400076DB: "2D1", 0x40007732: "1E9: текст RDS", 0x400076ED: "090", 0x400076EC: "090",
}

# ---- received messages (the tables of mkdoc.py)
IDS, INDEX, GROUP, MASK, CB, FA, FB, LEN = 0x6F542, 0x6FBF4, 0x7076C, 0x707CA, 0x705F4, 0x7047C, 0x70304, 0x702A6
TMO, TOFN = 0x70F78, 0x71150
COUNT = 0x5E
slots = {}
for s in range(0x359):
    v = u16(IDS + 2 * s)
    if v != 0xFFFF:
        slots.setdefault(u16(INDEX + 2 * s), []).append(v)
MSG = {}
for i in range(COUNT):
    v = slots.get(i, [None])[0]
    bus, cid = ((v >> 11, v & 0x7FF) if v is not None else (None, None))
    MSG[i] = dict(idx=i, bus=bus, id=cid, buf=u32(FB + 4 * i), length=img[LEN + i - BASE], cb=u32(CB + 4 * i),
                  fn=u32(FA + 4 * i), group=img[GROUP + i - BASE], mask=img[MASK + i - BASE],
                  tmo=u16(TMO + 2 * i), tofn=u32(TOFN + 4 * i))

getters, field_getters, callers = {}, {}, {}
for line in open(src_path + ".signals"):
    p = line.split()
    if p and p[0] == "G":
        getters[int(p[1], 16)] = (int(p[2], 16), int(p[3], 16))
        field_getters.setdefault(int(p[2], 16), []).append(int(p[1], 16))
for line in open(src_path + ".callers"):
    c, a = (int(x, 16) for x in line.split())
    callers.setdefault(c, set()).add(a)

SPAN = re.compile(r"\[(\d+)(?:\.\.(\d+))?\]=(b(\d+)\[(\d+)(?:\.\.(\d+))?\]|pad|\?|[01])")


def spans(desc):
    """'[0]=b2[0] [1..7]=0' → the frame bits the field is made of, and whether there are constants or padding."""
    out, other = [], []
    for m in SPAN.finditer(desc):
        lo, hi = int(m.group(1)), int(m.group(2) or m.group(1))
        if m.group(3).startswith("b"):
            out.append([int(m.group(4)), int(m.group(5)), int(m.group(6) or m.group(5))])
        else:
            other.append(m.group(3))
    return out, other


rows, rawget = [], []
for line in open(src_path + ".sigmap.tsv"):
    a, msgs, addr, w, desc = line.rstrip("\n").split("\t")
    rows.append((int(a, 16), [int(x, 16) for x in msgs.split(",")], int(addr, 16), int(w), desc))
for line in open(src_path + ".sigmap.get"):
    a, msgs, desc = line.rstrip("\n").split("\t")
    rawget.append((int(a, 16), [int(x, 16) for x in msgs.split(",")], desc))

rx = {}
for i in range(COUNT):
    m = MSG[i]
    if m["id"] is None or m["bus"] != BUS:
        continue
    fr = [r for r in rows if i in r[1]]
    rg = [r for r in rawget if i in r[1]]
    signals = []
    for a, msgs, addr, w, desc in sorted(fr, key=lambda r: r[2]):
        sp, other = spans(desc)
        gs = field_getters.get(addr, [])
        users = sorted(set(u for g in gs for u in callers.get(g, ())))
        signals.append(dict(addr="%08X" % addr, width=w, spans=sp, other=other, copy=fun(a),
                            getters=[fun(g) for g in sorted(gs)], users=[fun(u) for u in users],
                            note=NOTES.get(addr, "")))
    raw = []
    for a, msgs, desc in sorted(rg):
        sp, other = spans(desc)
        raw.append(dict(fn=fun(a), spans=sp, other=other, desc=desc,
                        users=[fun(u) for u in sorted(callers.get(a, ()))]))
    more = [v & 0x7FF for v in slots.get(i, [])[1:]]
    rx["%03X" % m["id"]] = dict(idx=i, dlc=m["length"], buffer="%08X" % m["buf"] if m["buf"] else None,
                                filter=fun(m["fn"]), callback=fun(m["cb"]), group=m["group"], mask=m["mask"],
                                timeout_ticks=m["tmo"] if i < 0x31 else 0,
                                timeout_handler=fun(m["tofn"] if i < 0x31 else 0),
                                also_ids=["%03X" % x for x in more], signals=signals, raw=raw)

# ---- transmitted messages
tx_writers = {}
try:
    for line in open(src_path + ".ramxref"):
        p = line.split()
        for a in p[1:]:
            tx_writers.setdefault(int(a, 16), []).append(int(p[0], 16))
except FileNotFoundError:
    pass
tx = {}
for i in range(79):
    cid = u16(0x6F0EC + 2 * i)
    dlc = img[0x6F18A + i - BASE]
    ptr = u32(0x6F1DC + 4 * i)
    h = u16(0x708C4 + 2 * i)
    ctrl = u32(0x709B0 + 4 * h) if h < 4 else 0
    if ctrl != (0xFC094000 if BUS == 0 else 0xFC0A0000):
        continue
    key = "%03X" % (cid >> 2)
    w = sorted(set(tx_writers.get(ptr, ()))) if ptr else []
    entry = tx.setdefault(key, dict(idx=[], dlc=dlc, flags=cid & 3, word="%04X" % cid, buffers=[], writers=[]))
    entry["idx"].append(i)
    if ptr:
        entry["buffers"].append("%08X" % ptr)
    entry["writers"].extend(fun(x) for x in w)
for entry in tx.values():
    entry["writers"] = sorted(set(entry["writers"]))

with open(out_path, "w", encoding="utf-8") as f:
    json.dump(dict(bus={0: "MM-CAN", 1: "MS-CAN"}[BUS], rx=rx, tx=tx), f, ensure_ascii=False, indent=1)
print("written %s: %d received, %d transmitted frames" % (out_path, len(rx), len(tx)))
