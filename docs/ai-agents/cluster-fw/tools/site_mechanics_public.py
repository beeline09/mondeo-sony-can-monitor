"""site_mechanics_public.py <mechanics.json полный> <mechanics.json для сайта> — вычищает из экспорта для сайта
convers_plus имена процедур прошивки, адреса ОЗУ и буферов: в публикуемом файле остаются только те величины,
которые gen.py печатает человеком (индекс, длина, таймаут, битовая карта, число читателей, примечания).
Полный экспорт хранится рядом (build/cluster-fw/mechanics_full.json)."""

import json
import re
import sys

src, dst = sys.argv[1], sys.argv[2]
m = json.load(open(src, encoding="utf-8"))

NOTES = {                                  # примечания с именами процедур → словами
    "1E6 → FUN_62e24": "читает модуль навигации",
    "1E6 → FUN_62bc8 (навигация, каждый цикл)": "читает модуль навигации, каждый цикл",
}


def note(text):
    text = (text or "").strip()
    if text in NOTES:
        return NOTES[text]
    assert not re.search(r"FUN_|DAT_|thunk_|0x[0-9A-Fa-f]{6,}", text), text
    return text


rx = {}
for can_id, r in m["rx"].items():
    rx[can_id] = {
        "idx": r["idx"],
        "dlc": r["dlc"],
        "timeout_ticks": r["timeout_ticks"],
        "also_ids": r.get("also_ids", []),
        "signals": [{"width": s["width"], "spans": s["spans"], "readers": len(s["users"]), "note": note(s.get("note"))}
                    for s in r["signals"]],
    }
tx = {}
for can_id, t in m["tx"].items():
    tx[can_id] = {"idx": t["idx"], "dlc": t["dlc"], "writers": len(t["writers"])}

json.dump({"bus": m["bus"], "rx": rx, "tx": tx}, open(dst, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
open(dst, "a").write("\n")
print("rx", len(rx), "tx", len(tx), "сигналов", sum(len(r["signals"]) for r in rx.values()))
