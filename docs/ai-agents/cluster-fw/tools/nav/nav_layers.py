# -*- coding: utf-8 -*-
"""nav_layers.py — шесть стрелок приложения, которые прошивка рисует в два слоя (накладка + стрелка): проверить, что кадр
стенда точно равен наложению декодированных картинок. Заодно сохранить исходные 58×80 всех 57 стрелок (PNG с прозрачностью,
цвета прошивки) в OUTDIR."""
import os
import sys

from PIL import Image

caps, png_all, outdir = sys.argv[1], sys.argv[2], sys.argv[3]
W, H = 58, 80
X0, Y0 = 334, 36
BG = (48, 64, 96)
CODES = ("cc0c 0103 0c03 3603 4c03 8c03 b603 cc03 0106 a006 0009 0107 a007 0109 a009 0104 0105 9b0c a60c b60c db0c e60c f60c "
         "1b0c 260c 360c 5b0c 660c 760c a00e a80e b80e c80e d80e e80e 080e 000e 0110 0113 0120 0c20 1b20 2620 3620 4c20 "
         "5b20 6620 7620 8c20 9b20 a620 b620 cc20 db20 e620 f620 0123").split()
# индекс → слои в порядке вывода (нижний первый)
LAYERS = {
    10: ["B717_3006CEC4_58x80.png", "B357_300540E8_58x80.png"],
    11: ["B715_3006CDAC_58x80.png", "B713_3005515C_58x80.png"],
    12: ["B716_3006CE1C_58x80.png", "B714_300552A0_58x80.png"],
    13: ["B378_3006CF94_58x80.png", "B358_300543B8_58x80.png"],
    14: ["B379_3006CF2C_58x80.png", "B364_30055018_58x80.png"],
}

os.makedirs(outdir, exist_ok=True)
for idx, code in enumerate(CODES):
    cap = Image.open(os.path.join(caps, "%02d.png" % idx)).convert("RGB").crop((X0, Y0, X0 + W, Y0 + H))
    rgba = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    cp, rp = cap.load(), rgba.load()
    for y in range(H):
        for x in range(W):
            if cp[x, y] != BG:
                rp[x, y] = cp[x, y] + (255,)
    rgba.save(os.path.join(outdir, code + ".png"))

for idx, layers in LAYERS.items():
    canvas = Image.new("RGBA", (W, H), BG + (255,))
    cp = canvas.load()
    for name in layers:
        lp = Image.open(os.path.join(png_all, name)).convert("RGBA").load()
        for y in range(H):
            for x in range(W):
                if lp[x, y][3]:
                    cp[x, y] = lp[x, y]
    cap = Image.open(os.path.join(caps, "%02d.png" % idx)).convert("RGB").crop((X0, Y0, X0 + W, Y0 + H)).load()
    bad = sum(1 for y in range(H) for x in range(W) if cap[x, y] != cp[x, y][:3])
    only = {}
    for k, name in enumerate(layers):
        lp = Image.open(os.path.join(png_all, name)).convert("RGBA").load()
        only[name] = sum(1 for y in range(H) for x in range(W) if lp[x, y][3])
    print("%02d %s: слои %s (%s непрозрачных пикселей) → несовпадений с кадром: %d" % (
        idx, CODES[idx], " + ".join(n.split("_")[0] for n in layers), "/".join(str(only[n]) for n in layers), bad))
print("исходные 58×80 →", outdir)
