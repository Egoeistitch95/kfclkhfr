#!/usr/bin/env python3
"""Textures for the machinery items: the tow rope icon. The car trailer's mesh, texture and icon come from gen_trailer.py.

Plain Python, no imaging library: writes PNGs directly. Run from the repository root.
"""
import math
import os
import struct
import zlib

ITEM = "src/main/resources/assets/golfgti/textures/item"


def png(path, w, h, px):
    raw = b"".join(b"\x00" + b"".join(bytes(px[y][x]) for x in range(w)) for y in range(h))

    def chunk(tag, data):
        body = tag + data
        return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)

    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def blank(w, h):
    return [[(0, 0, 0, 0)] * w for _ in range(h)]


def rope_icon():
    px = blank(16, 16)
    # A coil of rope seen from the front, with a hook hanging from its end
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.0)
            if 3.0 <= d <= 6.6:
                twist = (x + y) % 3
                px[y][x] = [(196, 160, 96, 255), (168, 132, 72, 255), (132, 100, 52, 255)][twist]
    for y in range(11, 16):
        px[y][12] = (150, 150, 158, 255)
    px[15][11] = (150, 150, 158, 255)
    px[15][10] = (110, 110, 120, 255)
    return px


if __name__ == "__main__":
    png(f"{ITEM}/tow_rope.png", 16, 16, rope_icon())
    print("machinery textures written")
