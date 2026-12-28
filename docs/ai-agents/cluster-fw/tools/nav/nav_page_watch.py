# -*- coding: utf-8 -*-
"""nav_page_watch.py — после перезапуска прошивки на тестовом сервере снимать кадр каждые 2 с и сохранять кадр при каждом
изменении верхней части экрана (без строки часов/пробега). usage: nav_page_watch.py OUTDIR SECONDS [restart=1|0]"""
import base64
import hashlib
import json
import os
import sys
import time
import urllib.request

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))   # fbpng.py лежит рядом
import fbpng  # noqa: E402

out, seconds = sys.argv[1], float(sys.argv[2])
restart = (sys.argv[3] != "0") if len(sys.argv) > 3 else True
API = os.environ.get("STAND_URL", "http://127.0.0.1:8765")
os.makedirs(out, exist_ok=True)
if restart:
    req = urllib.request.Request(API + "/api/cmd", data=json.dumps({"restart": True}).encode(),
                                 headers={"Content-Type": "application/json"})
    urllib.request.urlopen(req, timeout=5).read()
t0 = time.time()
last = None
n = 0
while time.time() - t0 < seconds:
    st = json.load(urllib.request.urlopen(API + "/api/state", timeout=10))
    if not st.get("ready") or not st.get("fb"):
        time.sleep(0.5)
        continue
    im = fbpng.to_image(base64.b64decode(st["fb"]), base64.b64decode(st["pal"]))
    h = hashlib.md5(im.crop((0, 0, 400, 196)).tobytes()).hexdigest()[:10]
    if h != last:
        p = os.path.join(out, "%05.1f_%s.png" % (time.time() - t0, h))
        im.save(p)
        print("%6.1f с  t=%d  кадр %s  speed=%s idle=%s" % (time.time() - t0, st["t"], h, st.get("emu_speed"), st.get("idle")), flush=True)
        last = h
        n += 1
    time.sleep(2.0)
print("кадров-состояний:", n, flush=True)
