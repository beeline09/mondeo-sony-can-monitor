# -*- coding: utf-8 -*-
"""nav_offset.py — найти точное положение окна иконки навигации в кадре дисплея: для нескольких стрелок сравнить кадр
с декодированной картинкой при смещениях dx, dy ∈ −2…2 и разной допустимой погрешности цвета."""
import os
import sys

from PIL import Image

caps, png_all = sys.argv[1], sys.argv[2]
W, H = 58, 80
BG = (48, 64, 96)
CASES = {1: "B357_300540E8_58x80.png", 7: "B364_30055018_58x80.png", 19: "B396_30055730_58x80.png",
         29: "B518_300614E8_58x80.png", 37: "B773_30053A7C_58x80.png", 39: "B624_3006BB88_58x80.png", 56: "B436_3006C50C_58x80.png"}


def bad(px, win, ox, oy, tol):
    n = 0
    for y in range(H):
        for x in range(W):
            r, g, b, a = px[x, y]
            cr, cg, cb = win[x + ox, y + oy]
            if a == 0:
                if abs(cr - BG[0]) > tol or abs(cg - BG[1]) > tol or abs(cb - BG[2]) > tol:
                    n += 1
            elif abs(cr - r) > tol or abs(cg - g) > tol or abs(cb - b) > tol:
                n += 1
    return n


for idx, name in CASES.items():
    cap = Image.open(os.path.join(caps, "%02d.png" % idx)).convert("RGB")
    big = Image.new("RGB", (cap.width + 8, cap.height + 8), (255, 0, 255))
    big.paste(cap, (4, 4))
    win = big.load()
    px = Image.open(os.path.join(png_all, name)).convert("RGBA").load()
    res = []
    for tol in (0, 4, 12, 40):
        best = None
        for dy in range(-2, 3):
            for dx in range(-2, 3):
                n = bad(px, win, 335 + dx + 4, 37 + dy + 4, tol)
                if best is None or n < best[0]:
                    best = (n, 335 + dx, 37 + dy)
        res.append("tol %2d: x=%d y=%d несовп.%d" % (tol, best[1], best[2], best[0]))
    print("%02d %-26s | %s" % (idx, name, " | ".join(res)))
