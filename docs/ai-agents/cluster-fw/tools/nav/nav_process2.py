# -*- coding: utf-8 -*-
"""nav_process2.py — PNG стрелок навигации 106×143 с прозрачностью из кадров приборки ($NAV_CAPS/NN.png, сняты nav_capture4.py): окно иконки 58×80
фон полосы «Навиг.» (48,64,96) → прозрачный, остальные цвета — как в прошивке; увеличение LANCZOS.
usage: nav_process2.py OUTDIR [SHEET.png]"""
import sys
from PIL import Image, ImageDraw

import os
CAP = os.environ.get("NAV_CAPS", "/tmp/zc_main/navcaps4/").rstrip("/") + "/"
CODES = ["cc0c", "0103", "0c03", "3603", "4c03", "8c03", "b603", "cc03", "0106", "a006", "0009", "0107", "a007", "0109", "a009", "0104",
         "0105", "9b0c", "a60c", "b60c", "db0c", "e60c", "f60c", "1b0c", "260c", "360c", "5b0c", "660c", "760c", "a00e", "a80e", "b80e",
         "c80e", "d80e", "e80e", "080e", "000e", "0110", "0113", "0120", "0c20", "1b20", "2620", "3620", "4c20", "5b20", "6620", "7620",
         "8c20", "9b20", "a620", "b620", "cc20", "db20", "e620", "f620", "0123"]
X0, Y0, W, H = 334, 36, 58, 80
BG = (48, 64, 96)
out = sys.argv[1]
sheet = Image.new("RGB", (10 * 118 + 10, 6 * 152 + 10), (24, 28, 36))
d = ImageDraw.Draw(sheet)
for idx, code in enumerate(CODES):
    im = Image.open(CAP + "%02d.png" % idx).convert("RGB").crop((X0, Y0, X0 + W, Y0 + H))
    rgba = Image.new("RGBA", (W, H), (212, 216, 212, 0))
    sp, dp = im.load(), rgba.load()
    n = 0
    for y in range(H):
        for x in range(W):
            c = sp[x, y]
            if c != BG:
                dp[x, y] = c + (255,)
                n += 1
    big = rgba.resize((106, 143), Image.LANCZOS)
    big.save("%s/%s.png" % (out, code))
    x, y = 5 + (idx % 10) * 118, 5 + (idx // 10) * 152
    sheet.paste(big, (x + 5, y), big)
    d.text((x + 30, y + 145), "%s %d" % (code, n), fill=(200, 200, 80))
if len(sys.argv) > 2:
    sheet.save(sys.argv[2])
print("готово:", len(CODES), "PNG →", out)
