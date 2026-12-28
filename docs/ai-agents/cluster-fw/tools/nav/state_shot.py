# -*- coding: utf-8 -*-
"""state_shot.py URL OUT.png [scale] — кадр дисплея из /api/state сервера эмулятора в PNG (зеркально, как на странице)."""
import base64
import json
import os
import sys
import urllib.request

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))   # fbpng.py лежит рядом
import fbpng  # noqa: E402
from PIL import Image  # noqa: E402

s = json.load(urllib.request.urlopen(sys.argv[1] + "/api/state", timeout=10))
im = fbpng.to_image(base64.b64decode(s["fb"]), base64.b64decode(s["pal"]))
k = int(sys.argv[3]) if len(sys.argv) > 3 else 2
im.resize((im.width * k, im.height * k), Image.LANCZOS).save(sys.argv[2])
print("t=%.1f с, state %s, display %s, error %s → %s" % (s["t"], s["state"], s["display"], s["error"], sys.argv[2]))
