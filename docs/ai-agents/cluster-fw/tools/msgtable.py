"""Prints the cluster's CAN message table: index, bus, id, task group, event mask, callback, buffer in RAM.

usage: python3 -I msgtable.py <image> [bus]
"""
import sys

BASE = 0x5000
img = open(sys.argv[1], "rb").read()
bus_filter = int(sys.argv[2]) if len(sys.argv) > 2 else None


def u16(a):
    return int.from_bytes(img[a - BASE:a - BASE + 2], "big")


def u32(a):
    return int.from_bytes(img[a - BASE:a - BASE + 4], "big")


IDS, INDEX, GROUP, MASK, CB, FA, FB = 0x6F542, 0x6FBF4, 0x7076C, 0x707CA, 0x705F4, 0x7047C, 0x70304
COUNT = 0x5E
ids = {}
for slot in range(0x359):  # hash table size, DAT_00020eb4
    v = u16(IDS + 2 * slot)
    if v != 0xFFFF:
        ids.setdefault(u16(INDEX + 2 * slot), []).append(v)
for idx in range(COUNT):
    v = ids.get(idx)
    if v is None:
        print("%02X  (no id slot)  grp=%2d mask=%02X  cb=%06X  fn=%06X  buf=%08X" % (
            idx, img[GROUP + idx - BASE], img[MASK + idx - BASE], u32(CB + 4 * idx), u32(FA + 4 * idx), u32(FB + 4 * idx)))
        continue
    bus, cid = v[0] >> 11, v[0] & 0x7FF
    if bus_filter is not None and bus != bus_filter:
        continue
    print("%02X  bus%d  %03X  grp=%2d mask=%02X  cb=%06X  fn=%06X  buf=%08X%s" % (
        idx, bus, cid, img[GROUP + idx - BASE], img[MASK + idx - BASE], u32(CB + 4 * idx), u32(FA + 4 * idx),
        u32(FB + 4 * idx), "" if len(v) == 1 else "  ids+" + ",".join("%03X" % x for x in v[1:])))
