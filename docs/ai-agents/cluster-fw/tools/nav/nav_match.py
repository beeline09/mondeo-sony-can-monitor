# -*- coding: utf-8 -*-
"""nav_match.py — сверка снятых со стенда стрелок навигации (окно 58×80 в кадре дисплея) с картинками прошивки,
декодированными агентом (png_all/B…_58x80.png). Для каждого индекса NA<idx> — лучшее совпадение по пикселям.
usage: nav_match.py CAPDIR PNGALL_DIR OUT_TSV"""
import os
import sys

from PIL import Image

caps, png_all, out_tsv = sys.argv[1], sys.argv[2], sys.argv[3]
X0, Y0, W, H = 334, 36, 58, 80
BG = (48, 64, 96)
TOL = 0

CODES = ("cc0c 0103 0c03 3603 4c03 8c03 b603 cc03 0106 a006 0009 0107 a007 0109 a009 0104 0105 9b0c a60c b60c db0c e60c f60c "
         "1b0c 260c 360c 5b0c 660c 760c a00e a80e b80e c80e d80e e80e 080e 000e 0110 0113 0120 0c20 1b20 2620 3620 4c20 "
         "5b20 6620 7620 8c20 9b20 a620 b620 cc20 db20 e620 f620 0123").split()

pics = []
for name in sorted(os.listdir(png_all)):
    if not name.endswith("_58x80.png"):
        continue
    im = Image.open(os.path.join(png_all, name)).convert("RGBA")
    if im.size != (W, H):
        continue
    pics.append((name, im.load()))

rows = []
for idx, code in enumerate(CODES):
    cap = Image.open(os.path.join(caps, "%02d.png" % idx)).convert("RGB")
    win = cap.crop((X0, Y0, X0 + W, Y0 + H)).load()
    scores = []
    for name, px in pics:
        bad = 0
        for y in range(H):
            for x in range(W):
                r, g, b, a = px[x, y]
                cr, cg, cb = win[x, y]
                if a == 0:
                    if abs(cr - BG[0]) > TOL or abs(cg - BG[1]) > TOL or abs(cb - BG[2]) > TOL:
                        bad += 1
                elif abs(cr - r) > TOL or abs(cg - g) > TOL or abs(cb - b) > TOL:
                    bad += 1
        scores.append((bad, name))
    scores.sort()
    rows.append((idx, code, scores[0][1], scores[0][0], scores[1][1], scores[1][0]))
    print("%02d %s  %-26s несовп.%4d   след. %s (%d)" % (idx, code, scores[0][1], scores[0][0], scores[1][1], scores[1][0]))

with open(out_tsv, "w") as f:
    f.write("idx\tcode\tfile\tbad\tnext_file\tnext_bad\n")
    for r in rows:
        f.write("\t".join(str(v) for v in r) + "\n")
print("png_all 58x80:", len(pics), "→", out_tsv)
