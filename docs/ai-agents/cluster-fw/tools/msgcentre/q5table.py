"""q5table.py — markdown table of the message-centre records from evmsg.py output + known CAN inputs.
usage: q5table.py <out_evmsg_en_ru.txt>"""
import sys
import re
known = {
 "04": "06B b6.4 = 0 (raw mode 7, 06B + 084 valid, NVM 0x153 bit 3) → red popup + icon 1",
 "05": "06B b6.5 = 0 (same gates, NVM 0x153 bit 2) → red popup + icon 1",
 "00": "dead predicate (cond always 0)", "01": "dead predicate", "02": "dead predicate", "03": "dead predicate",
 "0D": "220 b1.1 = 1 → red popup, icon 6 flashing",
 "0E": "220 b0[2..5] = 5 → red popup, icon 6 flashing",
 "2C": "220 b1.0 = 1 → amber popup, icon 5",
 "1C": "200 b5.6 = 1 → amber (needs NVM 0x14B bit 5)",
 "2B": "200 b6.3 = 1 → amber + book icon",
 "38": "050 b7.6 = 1 → amber + book icon",
 "3A": "220 b1.2 / b1.3 → “Diesel filter / overloaded” (which of 0x3A/0x74 not resolved)",
 "74": "220 b1.2 / b1.3 → “Diesel filter / overloaded” (which of 0x3A/0x74 not resolved)",
 "2F": "220 b0[2..5] ∈ {6,7} → “Factory mode” (icon 0D; not seen within 6 s)",
 "43": "040 b3.7 = 1 for ≥ 5000 units (≈11 s), class 2 → text line, no icon",
 "18": "NVM 0x177 ∈ {2,3}, raw mode < 7, 0x200 b1[4..6] ≠ 0 (diag report)",
 "06": "park-brake word [0x40007FFE] bit 0 (06B b3/b4 via FUN_000399c8)",
 "07": "[0x40007FFE] bit 2", "08": "[0x40007FFE] bit 3", "17": "[0x40007FFE] bit 1",
 "30": "[0x40007FFE] bit 4", "31": "[0x40007FFE] bit 7", "34": "[0x40007FFE] bit 5", "35": "[0x40007FFE] bit 6",
 "71": "keyless module 0x5DBxx (cond FUN_0005db5c), input not traced",
 "09": "frame 280 b1/b2 bulb-fault module FUN_00053ab8: class 2, NVM 0x186 == 3 (factory 1 → off)",
 "0A": "frame 280 bulb faults, NVM 0x186 == 3", "0B": "frame 280 bulb faults, NVM 0x186 == 3", "0C": "frame 280 bulb faults, NVM 0x186 == 3",
 "6C": "NVM 0x172 ∈ {2,3}, 0x200 b1[0..3] via FUN_00043bbe → [0x40008C4C] bit 3 (diag report)",
}
def sev(mask): return "red" if mask & 0x40 else ("amber" if mask & 0x20 else "info")
seen = set(); rows = []
for l in open(sys.argv[1], encoding="utf-8"):
    m = re.match(r"\s*(\d+) id ([0-9A-F]{3}) ic (\w\w) cls (\d) a (\w\w) \| st (\w\w) pm (\w\w) sel (\d+) cond (\w+) tid (\w+) cls (\d+) ic (\w\w) \| (.*?) \| RU: (.*)$", l.rstrip("\n"))
    if not m: continue
    e, pid, eic, ecls, a, st, grp, mask, cond, tid, cls, ic, en, ru = m.groups()
    stv = int(st, 16); mask = int(mask); grp = int(grp, 16)
    if stv in seen or e == "0": continue
    seen.add(stv)
    icon = "0x" + ic if ic != "00" else "—"
    if eic not in ("FF",): icon += " (ev 0x%s cls %s)" % (eic, ecls)
    rows.append("| %02X | %d | 0x%02X | %s | `%s` | 0x%s | %s | %s | %s | %s |" % (
        stv, grp, mask, sev(mask), cond, pid, icon, en, ru, known.get("%02X" % stv, "—")))
print("| idx | grp | pw mask | severity | cond | page | icon | EN | RU | CAN input / gate |")
print("|---|---|---|---|---|---|---|---|---|---|")
print("\n".join(sorted(rows, key=lambda r: int(r[2:4], 16))))
