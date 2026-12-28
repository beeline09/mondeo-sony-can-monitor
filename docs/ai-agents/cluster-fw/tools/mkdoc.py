"""Generates the markdown tables of docs/ai-agents/cluster-fw from the analysis outputs.

usage: python3 -I mkdoc.py <decomp.c> <output directory>

Writes gen-rx-table.md (every received message with its timeouts and handlers) and gen-signals.md (bit-exact
field layouts of sigmap.py joined with the layer-3 getters and their consumers).  Requires decomp.c.idx,
.sigmap.tsv, .sigmap.get, .signals and .callers built by the other tools.
"""
import re, sys

src_path, outdir = sys.argv[1], sys.argv[2]
BASE = 0x5000
img_path = src_path.replace("out/decomp.c", "img/1122-preFL-main.bin")
img = open(img_path, "rb").read()


def u16(a):
    return int.from_bytes(img[a - BASE:a - BASE + 2], "big")


def u32(a):
    return int.from_bytes(img[a - BASE:a - BASE + 4], "big")


IDS, INDEX, GROUP, MASK, CB, FA, FB, LEN = 0x6F542, 0x6FBF4, 0x7076C, 0x707CA, 0x705F4, 0x7047C, 0x70304, 0x702A6
TMO, TOFN = 0x70F78, 0x71150
COUNT = 0x5E
slots = {}
for s in range(0x359):
    v = u16(IDS + 2 * s)
    if v != 0xFFFF:
        slots.setdefault(u16(INDEX + 2 * s), []).append(v)
MSG, RAW = {}, {}
for i in range(COUNT):
    v = slots.get(i, [None])[0]
    bus, cid = ((v >> 11, v & 0x7FF) if v is not None else (None, None))
    MSG[i] = dict(idx=i, bus=bus, id=cid, buf=u32(FB + 4 * i), length=img[LEN + i - BASE], cb=u32(CB + 4 * i),
                  fn=u32(FA + 4 * i), group=img[GROUP + i - BASE], mask=img[MASK + i - BASE],
                  tmo=u16(TMO + 2 * i), tofn=u32(TOFN + 4 * i), more=slots.get(i, [])[1:])
    if 0x40006ED2 <= MSG[i]["buf"] < 0x400070EE:
        RAW[MSG[i]["buf"]] = i


def msg_name(i):
    m = MSG[i]
    return ("MS-CAN " if m["bus"] == 1 else "MM-CAN " if m["bus"] == 0 else "") + ("%03X" % m["id"] if m["id"] is not None else "idx %02X" % i)


def fn(v):
    if not v:
        return "—"
    if 0x1020304 <= v < 0x100000000 and v > 0x70000:
        return "`%X`?" % v
    return "FUN_%05x" % (v & ~1)


# ------------------------------------------------------------------ RX table
with open(outdir + "/gen-rx-table.md", "w") as f:
    f.write("| idx | bus | ID | len | raw buffer | evt grp / mask | filter | RX callback | timeout (ticks) | timeout handler |\n")
    f.write("|---|---|---|---|---|---|---|---|---|---|\n")
    for i in range(COUNT):
        m = MSG[i]
        if m["id"] is None and m["buf"] == 0:
            continue
        extra = (" (+%s)" % ",".join("%03X" % x for x in m["more"])) if m["more"] else ""
        bus = {0: "MM-CAN", 1: "MS-CAN"}.get(m["bus"], "?")
        # the timeout-handler table has 0x31 entries (HS-CAN messages and the first MS-CAN ones)
        tofn = m["tofn"] if i < 0x31 else 0
        f.write("| %02X | %s | %03X%s | %d | %s | %d / %02X | %s | %s | %d | %s |\n" % (
            i, bus, m["id"], extra, m["length"], "%08X" % m["buf"] if m["buf"] else "—", m["group"], m["mask"],
            fn(m["fn"]), fn(m["cb"]), m["tmo"], fn(tofn)))

# ------------------------------------------------------------------ TX table
tx_writers = {}
try:
    for line in open(src_path + ".ramxref"):
        p = line.split()
        for a in p[1:]:
            tx_writers.setdefault(int(a, 16), []).append(int(p[0], 16))
except FileNotFoundError:
    pass
with open(outdir + "/gen-tx-table.md", "w") as f:
    # The id word is what FUN_00020f10 copies into the mailboxes: the 11-bit id shifted left by 2, the low two
    # bits are flags. Checked against the bus: 0x4C9 (flow control for 0x4C1), 0x433, 0x420, 0x285, 0x201, 0x080.
    f.write("| tx idx | bus | ID | флаги | слово | DLC | буфер данных | кто заполняет буфер |\n|---|---|---|---|---|---|---|---|\n")
    for i in range(79):
        cid = u16(0x6F0EC + 2 * i)
        dlc = img[0x6F18A + i - BASE]
        ptr = u32(0x6F1DC + 4 * i)
        h = u16(0x708C4 + 2 * i)
        ctrl = u32(0x709B0 + 4 * h) if h < 4 else 0
        bus = {0xFC094000: "MM-CAN", 0xFC0A0000: "MS-CAN"}.get(ctrl, "?")
        w = sorted(set(tx_writers.get(ptr, ()))) if ptr else []
        f.write("| %d | %s | %03X | %d | %04X | %d | %s | %s |\n" % (
            i, bus, cid >> 2, cid & 3, cid, dlc, "%08X" % ptr if ptr else "—",
            ", ".join("FUN_%05x" % x for x in w[:8]) + (" …" if len(w) > 8 else "") if w else "ISO-TP / драйвер"))

# ------------------------------------------------------------------ signals
getters = {}          # getter fn -> (value addr, status addr)
field_getters = {}    # value addr -> [getter fns]
callers = {}
for line in open(src_path + ".signals"):
    p = line.split()
    if p and p[0] == "G":
        getters[int(p[1], 16)] = (int(p[2], 16), int(p[3], 16))
        field_getters.setdefault(int(p[2], 16), []).append(int(p[1], 16))
for line in open(src_path + ".callers"):
    c, a = (int(x, 16) for x in line.split())
    callers.setdefault(c, set()).add(a)

NOTES = {
    0x40007810: "4DC", 0x4000780C: "4DB: nav available bits (bit0=1,bit3=1 → flags 0x100)", 0x40007811: "4DB",
    0x40007785: "4D4: phone (1,2,3)", 0x40007787: "4D5: ==1 CD text available", 0x40007775: "4D0", 0x40007776: "4D0",
    0x40007777: "4D0: source type (1,2,5,6 radio-ish, 2 CD, 3 CD changer, 10 navigation)",
    0x400076DD: "2E3: bus status (2 = no nav for HU)", 0x400076DE: "2E3",
    0x40007791: "2E4 (nav keeps bit 7 when 2E3 == 2 and this is 0)", 0x40007789: "2E4", 0x4000778A: "2E4", 0x4000778B: "2E4",
    0x4000778D: "2E4", 0x4000778E: "2E4",
    0x40007724: "1E6: ==0xA and next ==0xC → nav flags bit 9", 0x40007725: "1E6: ==0xC", 0x40007726: "1E6: b2 bit0 (==0)",
    0x40007727: "1E6: b2 bits1-3 ∈{2,4,5}", 0x4000772B: "1E6: b1 low nibble (AUX: 0xC)", 0x4000772D: "1E6 → FUN_62e24",
    0x4000772E: "1E6 → FUN_62bc8 (nav per-cycle)",
    0x4000773D: "2D5: band FM1=1,FM2=2,FM_AST=3,MW=4,LW=5,FM3=6", 0x4000773E: "2D5", 0x40007740: "2D5: frequency",
    0x40007744: "2D8: main volume (0..30, 0x1F = muted)", 0x40007745: "2D8", 0x40007746: "2D8", 0x40007747: "2D8",
    0x40007780: "2D9: volume 0..30 (0x1F = muted)", 0x40007781: "2D9", 0x40007782: "2D9", 0x40007783: "2D9",
    0x4000775C: "2DC", 0x4000775D: "2DC", 0x4000775E: "2DC", 0x40007749: "2DA", 0x4000774B: "2DA",
    0x40007730: "2D0", 0x400076DB: "2D1", 0x40007732: "1E9: RDS text", 0x400076ED: "090", 0x400076EC: "090",
}

rows, rawget = [], []
try:
    for line in open(src_path + ".sigmap.tsv"):
        a, msgs, addr, w, desc = line.rstrip("\n").split("\t")
        rows.append((int(a, 16), [int(x, 16) for x in msgs.split(",")], int(addr, 16), int(w), desc))
except FileNotFoundError:
    pass
try:
    for line in open(src_path + ".sigmap.get"):
        a, msgs, desc = line.rstrip("\n").split("\t")
        rawget.append((int(a, 16), [int(x, 16) for x in msgs.split(",")], desc))
except FileNotFoundError:
    pass

with open(outdir + "/gen-signals.md", "w") as f:
    f.write("# Карта сигналов (сгенерировано `tools/sigmap.py` + `tools/mkdoc.py`)\n\n")
    f.write("Обозначения: `b<k>[i..j]` — бит i..j байта k кадра (бит 0 — младший), `pad` — байт за пределами "
            "хранимой длины кадра (в таблице сообщений), `0` — константа. Столбец «getters» — функции слоя 3 "
            "(`FUN(&out) -> status`, статус `& 0x48` = значение недействительно), «кто читает» — прямые вызыватели этих "
            "getters. Всё вычислено из декомпилята; имена сигналов в примечаниях — мои предположения по потребителям.\n\n")
    for i in range(COUNT):
        if MSG[i]["id"] is None:
            continue
        fr = [r for r in rows if i in r[1]]
        rg = [r for r in rawget if i in r[1]]
        if not fr and not rg:
            continue
        m = MSG[i]
        f.write("## %s (idx %02X, буфер %08X, длина %d)\n\n" % (msg_name(i), i, m["buf"], m["length"]))
        if fr:
            f.write("| поле | шир. | биты кадра | copy-out | getters | кто читает | примечание |\n|---|---|---|---|---|---|---|\n")
            for a, msgs, addr, w, desc in sorted(fr, key=lambda r: r[2]):
                gs = field_getters.get(addr, [])
                users = sorted(set(u for g in gs for u in callers.get(g, ())))
                f.write("| %08X | u%d | `%s` | %s | %s | %s | %s |\n" % (
                    addr, w, desc, "FUN_%05x" % a, ", ".join("FUN_%05x" % g for g in sorted(gs)) or "—",
                    ", ".join("FUN_%05x" % u for u in users) or "—", NOTES.get(addr, "")))
            f.write("\n")
        if rg:
            f.write("Чтение напрямую из буфера кадра (raw getters):\n\n| функция | биты кадра | кто читает |\n|---|---|---|\n")
            for a, msgs, desc in sorted(rg):
                f.write("| FUN_%05x | `%s` | %s |\n" % (a, desc, ", ".join("FUN_%05x" % u for u in sorted(callers.get(a, ()))) or "—"))
            f.write("\n")
print("written %s/gen-rx-table.md (%d messages), gen-tx-table.md, gen-signals.md (%d field rows, %d raw getters)" % (
    outdir, sum(1 for i in MSG if MSG[i]["id"] is not None), len(rows), len(rawget)))
