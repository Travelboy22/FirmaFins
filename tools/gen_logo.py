"""Draws the Firma Fins logo (mod list and CurseForge avatar): one oak flipper over rippled water, 80 x 80 scaled 5x.

Usage: python tools/gen_logo.py <out.png> [<copy.png> ...]
"""
import sys
from PIL import Image

W = 80
img = Image.new("RGBA", (W, W), (0, 0, 0, 255))
p = img.load()
# water: deep blue to lighter at the top, with ripple lines
for y in range(W):
    t = y / (W - 1)
    base = (int(40 + 30 * (1 - t)), int(96 + 40 * (1 - t)), int(150 + 40 * (1 - t)))
    for x in range(W):
        c = base
        if (y % 9 == 4 and (x + y * 3) % 14 < 8):
            c = tuple(min(255, v + 34) for v in base)
        p[x, y] = c + (255,)

OAK = [(70, 48, 26), (128, 92, 52), (168, 126, 74), (196, 156, 98), (222, 188, 128)]
LEATHER = [(62, 38, 22), (92, 58, 33), (122, 80, 46)]
FIN = [
    "OO O OO", "OLWLWLO", "OWLWLWO", "OLWRWLO", "OWLRLWO", " OWRWO ", " OLRLO ", " OWRWO ", " OLRLO ", " OWRWO ",
    " SsssS ", " sDDDs ", " sDDDs ", " SsTsS ", "  SSS  ",
]
col = {"O": OAK[0], "W": OAK[2], "L": OAK[3], "R": OAK[4], "S": LEATHER[0], "s": LEATHER[2], "D": (34, 22, 14), "T": (196, 170, 120)}
S = 5  # each template pixel is a 5 x 5 block of the 80 px canvas
x0, y0 = (W - 7 * S) // 2, (W - 15 * S) // 2 + 1
for y, row in enumerate(FIN):
    for x, ch in enumerate(row):
        if ch == " ":
            continue
        for dx in range(S):
            for dy in range(S):
                # a 1 px darker shadow along the lower-right edge of each block gives the blade some depth
                c = col[ch]
                if (dx == S - 1 or dy == S - 1) and ch in "WLR":
                    c = tuple(max(0, v - 18) for v in c)
                p[x0 + x * S + dx, y0 + y * S + dy] = c + (255,)

big = img.resize((400, 400), Image.NEAREST)
for out in sys.argv[1:]:
    big.save(out)
