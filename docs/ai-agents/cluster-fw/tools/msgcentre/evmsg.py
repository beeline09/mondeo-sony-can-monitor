"""evmsg.py — message-centre event table 0x72D8C {u16 id, u8 icon, u8 class, u8 a, u8 idx} -> status record 0x727D4
{u8 power mask, u8 sel, u16 0, cond fn, u8 tid, u8 sel2, u8 cls, u8 icon} -> page id -> text set T0 (0x12F14+4*lang).
Page = [style][len][6 bytes][len bytes]; text items 0b 02 00 00 <style> 00 <y> <len> <chars>.
usage: evmsg.py <main.bin> <flash.bin> [lo] [hi] [regex]   (prints EN and RU page texts)"""
import os, sys, struct, re
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import cchar
d = open(sys.argv[1], "rb").read(); f = open(sys.argv[2], "rb").read()
BASE, FB = 0x5000, 0x30000000
lo = int(sys.argv[3], 0) if len(sys.argv) > 3 else 0
hi = int(sys.argv[4], 0) if len(sys.argv) > 4 else 201
pat = re.compile(sys.argv[5], re.I) if len(sys.argv) > 5 else None
def u32(a): return struct.unpack_from(">I", d, a - BASE)[0]
def blob(p, n):
    if FB <= p < FB + len(f): return f[p - FB:p - FB + n]
    return d[p - BASE:p - BASE + n]
def page(p):
    b = blob(p, 2)
    body = blob(p + 8, b[1])
    texts, i = [], 0
    while i + 8 <= len(body):
        if body[i] == 0x0B and body[i + 1] == 0x02:
            l = body[i + 7]
            if 0 < l < 48 and all(c >= 0x20 for c in body[i + 8:i + 8 + l]):
                texts.append(cchar.decode(body[i + 8:i + 8 + l])); i += 8 + l; continue
        i += 1
    return b[0], texts
EVT, TAB = 0x72D8C, 0x727D4
t0 = [u32(0x12F14 + 4 * L) for L in (0, 6)]
for e in range(lo, hi):
    eid, icon, cls, x, idx = struct.unpack_from(">HBBBB", d, EVT - BASE + 6 * e)
    r = TAB + 12 * idx
    pm, sel, z, cond, tid, sel2, rcls, ricon = struct.unpack_from(">BBHIBBBB", d, r - BASE)
    p = u32(t0[0] + 4 * eid)
    s = " / ".join(page(p)[1]); s2 = " / ".join(page(u32(t0[1] + 4 * eid))[1])
    if pat and not (pat.search(s) or pat.search(s2)): continue
    print("%3d id %03X ic %02X cls %d a %02X | st %02X pm %02X sel %d cond %05X tid %02X cls %d ic %02X | %s | RU: %s" % (
        e, eid, icon, cls, x, idx, pm, sel, cond & ~1, tid, rcls, ricon, s, s2))
