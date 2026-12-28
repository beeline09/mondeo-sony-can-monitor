"""Disassembles a range of the cluster image as big-endian ARM (or Thumb) with objdump.

usage: python3 -I be_dis.py <image> <base> <start> <length> [thumb]
"""
import os, subprocess, sys, tempfile
img, base, start, length = open(sys.argv[1], "rb").read(), int(sys.argv[2], 0), int(sys.argv[3], 0), int(sys.argv[4], 0)
tmp = tempfile.NamedTemporaryFile(delete=False, suffix=".bin")
tmp.write(img[start - base:start - base + length]); tmp.close()
args = ["/opt/homebrew/bin/arm-none-eabi-objdump", "-D", "-b", "binary", "-m", "arm", "-EB"]
if len(sys.argv) > 5:
    args += ["-M", "force-thumb"]
out = subprocess.run(args + ["--adjust-vma=%#x" % start, tmp.name], capture_output=True, text=True).stdout
os.unlink(tmp.name)
for l in out.splitlines():
    if ":\t" in l:
        print(l.split("\t", 1)[0].strip() + "  " + "\t".join(p.strip() for p in l.split("\t")[1:])[:100])
