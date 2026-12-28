# -*- coding: utf-8 -*-
"""fbpng.py — кадр дисплея приборки в PNG: save(c, path) для объекта Cluster или save_state(snap_dict, path) для /api/state."""
import sys

import scenario  # noqa: E402
from PIL import Image  # noqa: E402


def to_image(fb, pal):
    im = Image.new("RGB", (scenario.FB_WIDTH, scenario.FB_HEIGHT))
    px = im.load()
    for y in range(scenario.FB_HEIGHT):
        row = y * scenario.FB_WIDTH
        for x in range(scenario.FB_WIDTH):
            i = fb[row + x]
            px[scenario.FB_WIDTH - 1 - x, scenario.FB_HEIGHT - 1 - y] = (pal[3 * i], pal[3 * i + 1], pal[3 * i + 2])
    return im


def save(c, path, scale=1):
    s = scenario.snapshot(c)
    im = to_image(s["fb"], s["pal"])
    if scale != 1:
        im = im.resize((im.width * scale, im.height * scale), Image.NEAREST)
    im.save(path)
    return path
