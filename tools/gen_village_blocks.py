"""The furniture and the people of the village car shop and garage.

Writes, for the nine blocks (dealership sign, price board, key cabinet, showroom tile, tyre stack, tool chest,
oil drum, traffic cone, roller shutter): textures, block and item models, blockstates, loot tables and recipes;
for the two shopkeepers (car dealer, garage mechanic): their skins and spawn egg models; and the names of all
of them in both language files.

Models are drawn facing north; faces without a "uv" take the part of the texture they lie over, so each
texture is painted where its box stands. The boxes that can be walked into are repeated in Village.java.

Needs Pillow:  python3 tools/gen_village_blocks.py
"""
import json
import os
import random

from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources")
ASSETS = os.path.join(ROOT, "assets", "golfgti")
DATA = os.path.join(ROOT, "data", "golfgti")
SIDES = ("north", "south", "east", "west")


def write_json(obj, *path):
    p = os.path.join(*path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def save(img, *path):
    p = os.path.join(ASSETS, "textures", *path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p)


def shade(colour, by):
    return tuple(max(0, min(255, c + by)) for c in colour[:3]) + (255,)


def canvas(base, spread, seed, size=16):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (size, size))
    for x in range(size):
        for y in range(size):
            img.putpixel((x, y), shade(base, rnd.randint(-spread, spread)))
    return img


def rect(img, x0, y0, x1, y1, colour, spread=0, seed=1):
    """Fills x0..x1, y0..y1 inclusive."""
    rnd = random.Random(seed)
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            img.putpixel((x, y), shade(colour, rnd.randint(-spread, spread) if spread else 0))


# ---------------------------------------------------------------- models

def element(box, faces, shade_faces=True):
    """box = (x0, y0, z0, x1, y1, z1); faces = {side: texture or (texture, uv)}."""
    out = {"from": list(box[:3]), "to": list(box[3:]), "faces": {}}
    if not shade_faces:
        out["shade"] = False
    for side, tex in faces.items():
        if isinstance(tex, tuple):
            out["faces"][side] = {"uv": list(tex[1]), "texture": "#" + tex[0]}
        else:
            out["faces"][side] = {"texture": "#" + tex}
    return out


def faces(side="side", up="top", down=None, **over):
    f = {s: side for s in SIDES}
    f["up"] = up
    f["down"] = down or up
    f.update(over)
    return {k: v for k, v in f.items() if v}


def model(name, textures, elements, particle=None):
    tex = {k: "golfgti:block/" + v for k, v in textures.items()}
    tex["particle"] = "golfgti:block/" + (particle or next(iter(textures.values())))
    write_json({"parent": "minecraft:block/block", "textures": tex, "elements": elements}, ASSETS, "models", "block", name + ".json")


def facing_state(name):
    write_json({"variants": {"facing=" + side: dict({"model": "golfgti:block/" + name}, **({"y": y} if y else {}))
                             for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}},
               ASSETS, "blockstates", name + ".json")


def block_item(name):
    write_json({"parent": "golfgti:block/" + name}, ASSETS, "models", "item", name + ".json")


def loot(name, entry=None):
    entry = entry or {"type": "minecraft:item", "name": "golfgti:" + name}
    write_json({"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [entry],
                                                     "conditions": [{"condition": "minecraft:survives_explosion"}]}]},
               DATA, "loot_table", "blocks", name + ".json")


def recipe(name, pattern, key, count=1):
    write_json({"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                "key": {k: {"item": "minecraft:" + v} for k, v in key.items()},
                "result": {"id": "golfgti:" + name, "count": count}}, DATA, "recipe", name + ".json")


# ---------------------------------------------------------------- the car shop

def dealership_sign():
    """A lit board three blocks wide, hung by its middle block: CARS in white on blue, with a red flash."""
    # 128x128 sheet: the board is 48x10 model units, drawn at two pixels a unit in the top-left 96x20
    img = Image.new("RGBA", (128, 128), (20, 24, 40, 255))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 95, 19], fill=(24, 60, 150, 255))
    d.rectangle([0, 0, 95, 19], outline=(230, 230, 235, 255))
    d.rectangle([2, 2, 93, 17], outline=(14, 36, 100, 255))
    # letters on a 5x7 grid, two pixels a cell
    font = {"C": ["01110", "10001", "10000", "10000", "10000", "10001", "01110"],
            "A": ["01110", "10001", "10001", "11111", "10001", "10001", "10001"],
            "R": ["11110", "10001", "10001", "11110", "10100", "10010", "10001"],
            "S": ["01111", "10000", "10000", "01110", "00001", "00001", "11110"]}
    x = 30
    for ch in "CARS":
        for row, bits in enumerate(font[ch]):
            for col, bit in enumerate(bits):
                if bit == "1":
                    d.rectangle([x + col * 2, 3 + row * 2, x + col * 2 + 1, 4 + row * 2], fill=(250, 250, 250, 255))
        x += 12
    # a little car either side of the word
    for cx in (8, 78):
        d.rectangle([cx, 9, cx + 13, 12], fill=(200, 30, 40, 255))
        d.rectangle([cx + 3, 6, cx + 10, 9], fill=(200, 30, 40, 255))
        d.rectangle([cx + 4, 7, cx + 6, 8], fill=(170, 210, 240, 255))
        d.rectangle([cx + 8, 7, cx + 9, 8], fill=(170, 210, 240, 255))
        for wx in (cx + 2, cx + 10):
            d.rectangle([wx, 12, wx + 2, 14], fill=(15, 15, 18, 255))
    # the casing: a strip of dark metal below the board
    d.rectangle([0, 24, 127, 39], fill=(38, 42, 54, 255))
    save(img, "block", "dealership_sign.png")
    casing = ("all", [0, 3, 12, 3.75])
    end = ("all", [0, 3, 0.75, 4.25])
    model("dealership_sign", {"all": "dealership_sign"}, [element(
        (-16, 3, 13, 32, 13, 16),
        {"north": ("all", [0, 0, 12, 2.5]), "south": ("all", [0, 3, 12, 4.25]), "east": end, "west": end, "up": casing, "down": casing},
        shade_faces=False)])
    facing_state("dealership_sign")
    # in the hand it is its middle third, flat
    icon = img.crop((30, 0, 62, 20)).resize((16, 10), Image.NEAREST)
    item = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    item.paste(icon, (0, 3))
    save(item, "item", "dealership_sign.png")
    write_json({"parent": "minecraft:item/generated", "textures": {"layer0": "golfgti:item/dealership_sign"}}, ASSETS, "models", "item", "dealership_sign.json")
    loot("dealership_sign")
    recipe("dealership_sign", ["GGG", "BRW", "III"], {"G": "glass_pane", "B": "blue_dye", "R": "glowstone_dust", "W": "white_dye", "I": "iron_nugget"})


def price_board():
    """A price card on a stand beside a car on show."""
    board = canvas((236, 236, 228), 3, 11)
    # the card covers x 2..13, y 4..14 of the model: columns 2..13, rows 1..11 of the texture
    rect(board, 2, 1, 13, 11, (240, 240, 232), 2, 3)
    for x in range(2, 14):
        board.putpixel((x, 1), (200, 30, 40, 255)); board.putpixel((x, 2), (200, 30, 40, 255))
        board.putpixel((x, 11), (60, 60, 66, 255))
    for x in (2, 13):
        for y in range(1, 12):
            board.putpixel((x, y), (60, 60, 66, 255))
    for y, cols in ((4, (4, 5, 6, 7, 8)), (6, (4, 5, 6, 7, 8, 9, 10)), (8, (4, 5, 6))):  # lines of print
        for x in cols:
            board.putpixel((x, y), (70, 70, 80, 255))
    for x, y in ((9, 8), (10, 8), (11, 8), (10, 9), (10, 7)):  # an emerald for the price
        board.putpixel((x, y), (30, 170, 80, 255))
    save(board, "block", "price_board.png")
    metal = canvas((70, 72, 80), 5, 12)
    save(metal, "block", "price_board_stand.png")
    stand = faces("stand", "stand")
    model("price_board", {"board": "price_board", "stand": "price_board_stand"}, [
        element((3, 0, 6, 13, 1, 10), stand),
        element((4, 1, 7.5, 5, 4, 8.5), stand),
        element((11, 1, 7.5, 12, 4, 8.5), stand),
        element((2, 4, 7, 14, 15, 9), faces("stand", "stand", north="board", south="board")),
    ])
    facing_state("price_board")
    block_item("price_board")
    loot("price_board")
    recipe("price_board", ["PPP", "PKP", " S "], {"P": "paper", "K": "black_dye", "S": "stick"})


def key_cabinet():
    """The steel cabinet on the wall behind the desk, its door open on rows of keys."""
    front = canvas((150, 154, 162), 4, 21)
    rect(front, 3, 3, 12, 12, (52, 54, 62), 3, 2)      # the inside (the box covers 3..12 both ways)
    for x in range(3, 13):
        front.putpixel((x, 3), (190, 194, 200, 255)); front.putpixel((x, 12), (110, 114, 122, 255))
    for y in range(3, 13):
        front.putpixel((3, y), (190, 194, 200, 255)); front.putpixel((12, y), (110, 114, 122, 255))
    tags = [(200, 30, 40), (240, 200, 40), (40, 110, 200), (40, 160, 80)]
    for row, y in enumerate((5, 8)):
        for i, x in enumerate((5, 7, 9, 11)):
            front.putpixel((x, y), (214, 176, 60, 255))                       # the key
            front.putpixel((x, y + 1), (214, 176, 60, 255))
            front.putpixel((x, y + 2), tags[(i + row) % 4] + (255,))          # its tag
    save(front, "block", "key_cabinet_front.png")
    save(canvas((132, 136, 146), 5, 22), "block", "key_cabinet_side.png")
    model("key_cabinet", {"front": "key_cabinet_front", "side": "key_cabinet_side"},
          [element((3, 3, 12, 13, 13, 16), faces("side", "side", north="front"))], particle="key_cabinet_side")
    facing_state("key_cabinet")
    block_item("key_cabinet")
    loot("key_cabinet")
    recipe("key_cabinet", ["III", "IHI", "III"], {"I": "iron_nugget", "H": "tripwire_hook"})


def showroom_tile():
    """Polished chequered floor."""
    img = Image.new("RGBA", (16, 16))
    rnd = random.Random(31)
    for x in range(16):
        for y in range(16):
            light = (x // 8 + y // 8) % 2 == 0
            base = (232, 232, 228) if light else (46, 48, 56)
            edge = x % 8 == 0 or y % 8 == 0
            img.putpixel((x, y), shade(base, rnd.randint(-3, 3) - (14 if edge and light else 0) + (10 if edge and not light else 0)))
    for x, y in ((2, 2), (3, 2), (2, 3), (10, 10), (11, 10), (10, 11)):  # a gleam
        img.putpixel((x, y), (255, 255, 255, 255))
    save(img, "block", "showroom_tile.png")
    write_json({"parent": "minecraft:block/cube_all", "textures": {"all": "golfgti:block/showroom_tile"}}, ASSETS, "models", "block", "showroom_tile.json")
    write_json({"variants": {"": {"model": "golfgti:block/showroom_tile"}}}, ASSETS, "blockstates", "showroom_tile.json")
    block_item("showroom_tile")
    loot("showroom_tile")
    recipe("showroom_tile", ["WG", "GW"], {"W": "white_concrete", "G": "gray_concrete"}, 4)


# ---------------------------------------------------------------- the garage

def tyre_stack():
    """One to three tyres lying flat."""
    top = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(41)
    for x in range(16):
        for y in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if r < 3.2:
                c = (12, 12, 14)          # the hole
            elif r < 4.4:
                c = (84, 86, 92)          # bead
            elif r < 6.2:
                c = (40, 40, 44)          # sidewall
            else:
                c = (26, 26, 30)          # shoulder
            top.putpixel((x, y), shade(c, rnd.randint(-4, 4)))
    for x, y in ((7, 3), (8, 3), (7, 12), (8, 12)):  # lettering on the sidewall
        top.putpixel((x, y), (120, 120, 126, 255))
    save(top, "block", "tyre_stack_top.png")
    side = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            tyre_row = (15 - y) % 5          # rows from the ground up, five to a tyre
            c = (30, 30, 34) if tyre_row in (1, 2, 3) else (20, 20, 23)
            if tyre_row in (1, 3) and x % 3 == 0:
                c = (12, 12, 14)             # tread blocks
            if y == 0:
                c = (20, 20, 23)
            side.putpixel((x, y), shade(c, rnd.randint(-3, 3)))
    save(side, "block", "tyre_stack_side.png")
    variants = {}
    for n in (1, 2, 3):
        els = []
        for i in range(n):
            y0, y1 = i * 5, i * 5 + 5
            f = faces("side", "top")
            els.append(element((3, y0, 1, 13, y1, 15), f))
            els.append(element((1, y0, 3, 3, y1, 13), {k: v for k, v in f.items() if k != "east"}))
            els.append(element((13, y0, 3, 15, y1, 13), {k: v for k, v in f.items() if k != "west"}))
        model("tyre_stack_%d" % n, {"side": "tyre_stack_side", "top": "tyre_stack_top"}, els)
        variants["tyres=%d" % n] = {"model": "golfgti:block/tyre_stack_%d" % n}
    write_json({"variants": variants}, ASSETS, "blockstates", "tyre_stack.json")
    write_json({"parent": "golfgti:block/tyre_stack_2"}, ASSETS, "models", "item", "tyre_stack.json")
    counts = [{"function": "minecraft:set_count", "count": n, "add": False,
               "conditions": [{"condition": "minecraft:block_state_property", "block": "golfgti:tyre_stack", "properties": {"tyres": str(n)}}]}
              for n in (2, 3)]
    loot("tyre_stack", {"type": "minecraft:item", "name": "golfgti:tyre_stack", "functions": counts})
    recipe("tyre_stack", [" K ", "K K", " K "], {"K": "dried_kelp"}, 2)


def tool_chest():
    """A red roller cabinet: five drawers, a worktop with a spanner left on it, castors."""
    front = canvas((178, 28, 34), 5, 51)
    for y in (2, 5, 8, 11):                       # drawer gaps (rows 1..13 are the cabinet, 14..15 the castors)
        for x in range(1, 15):
            front.putpixel((x, y), (96, 12, 18, 255))
    for y in (3, 6, 9, 12):                       # bright handles
        for x in range(4, 12):
            front.putpixel((x, y), (206, 208, 214, 255))
    rect(front, 0, 14, 15, 15, (24, 24, 28))
    for x in (2, 3, 12, 13):
        front.putpixel((x, 14), (70, 72, 78, 255)); front.putpixel((x, 15), (40, 40, 46, 255))
    front.putpixel((13, 1), (240, 200, 40, 255))  # the lock
    save(front, "block", "tool_chest_front.png")
    side = canvas((164, 24, 30), 5, 52)
    for x in range(16):
        side.putpixel((x, 1), (206, 60, 66, 255))
    rect(side, 0, 14, 15, 15, (24, 24, 28))
    save(side, "block", "tool_chest_side.png")
    top = canvas((44, 46, 52), 4, 53)             # a rubber mat
    for x in range(3, 12):
        top.putpixel((x, 7), (200, 202, 208, 255))  # the spanner
    for x, y in ((2, 6), (2, 8), (12, 6), (12, 8), (3, 6), (11, 8)):
        top.putpixel((x, y), (200, 202, 208, 255))
    save(top, "block", "tool_chest_top.png")
    tex = {"front": "tool_chest_front", "side": "tool_chest_side", "top": "tool_chest_top"}
    castor = faces("side", "side")
    model("tool_chest", tex, [
        element((1, 2, 3, 15, 15, 14), faces("side", "top", "side", north="front")),
        element((2, 0, 4, 4, 2, 6), castor), element((12, 0, 4, 14, 2, 6), castor),
        element((2, 0, 11, 4, 2, 13), castor), element((12, 0, 11, 14, 2, 13), castor),
    ], particle="tool_chest_side")
    facing_state("tool_chest")
    block_item("tool_chest")
    loot("tool_chest")
    recipe("tool_chest", ["RRR", "ICI", "I I"], {"R": "red_dye", "I": "iron_ingot", "C": "chest"})


def oil_drum():
    """A blue steel drum with rolled hoops and a yellow label."""
    side = canvas((30, 78, 150), 5, 61)
    for y in (0, 5, 10, 15):                      # hoops
        for x in range(16):
            side.putpixel((x, y), shade((22, 58, 118), 0))
            if y + 1 < 16:
                side.putpixel((x, y + 1), shade((52, 104, 180), 0))
    rect(side, 5, 7, 10, 9, (236, 196, 40))       # the label, on the faces that span the middle
    for x in (6, 8):
        side.putpixel((x, 8), (40, 40, 44, 255))
    for x, y in ((3, 12), (3, 13), (12, 3)):      # rust
        side.putpixel((x, y), (120, 70, 40, 255))
    save(side, "block", "oil_drum_side.png")
    top = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(62)
    for x in range(16):
        for y in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            c = (22, 58, 118) if r > 5.2 else (40, 92, 168)
            top.putpixel((x, y), shade(c, rnd.randint(-4, 4)))
    for x, y in ((5, 5), (6, 5), (5, 6), (6, 6)):  # the bung
        top.putpixel((x, y), (190, 192, 198, 255))
    top.putpixel((10, 10), (190, 192, 198, 255))
    save(top, "block", "oil_drum_top.png")
    f = faces("side", "top")
    no = lambda *drop: {k: v for k, v in f.items() if k not in drop}
    model("oil_drum", {"side": "oil_drum_side", "top": "oil_drum_top"}, [
        element((5, 0, 2, 11, 16, 14), f),
        element((3, 0, 3, 5, 16, 13), no("east")), element((11, 0, 3, 13, 16, 13), no("west")),
        element((2, 0, 5, 3, 16, 11), no("east")), element((13, 0, 5, 14, 16, 11), no("west")),
    ])
    facing_state("oil_drum")
    block_item("oil_drum")
    loot("oil_drum")
    recipe("oil_drum", ["IBI", "I I", "III"], {"I": "iron_ingot", "B": "blue_dye"}, 2)


def traffic_cone():
    """An orange cone with a white band on a black foot."""
    img = canvas((238, 110, 24), 6, 71)
    for x in range(16):
        img.putpixel((x, 15), (22, 22, 26, 255))          # the foot (y 0..1 of the model)
        for y in (8, 9, 10):                               # the band, y 5..8
            img.putpixel((x, y), (244, 244, 240, 255))
    save(img, "block", "traffic_cone.png")
    foot = canvas((22, 22, 26), 3, 72)
    rect(foot, 5, 5, 10, 10, (238, 110, 24), 5, 73)
    save(foot, "block", "traffic_cone_foot.png")
    tex = {"cone": "traffic_cone", "foot": "traffic_cone_foot"}
    cone = faces("cone", "cone")
    model("traffic_cone", tex, [
        element((3, 0, 3, 13, 1, 13), faces("cone", "foot")),
        element((5, 1, 5, 11, 4, 11), cone), element((6, 4, 6, 10, 8, 10), cone),
        element((7, 8, 7, 9, 12, 9), cone), element((7.5, 12, 7.5, 8.5, 14, 8.5), cone),
    ])
    facing_state("traffic_cone")
    block_item("traffic_cone")
    loot("traffic_cone")
    recipe("traffic_cone", [" O ", "OWO"], {"O": "orange_wool", "W": "white_wool"}, 4)


def roller_shutter():
    """Slats of a garage door: a thin sheet across the opening."""
    img = Image.new("RGBA", (16, 16))
    rnd = random.Random(81)
    for x in range(16):
        for y in range(16):
            c = {0: (196, 200, 208), 1: (168, 172, 180), 2: (150, 154, 162), 3: (104, 108, 116)}[y % 4]
            img.putpixel((x, y), shade(c, rnd.randint(-3, 3)))
    save(img, "block", "roller_shutter.png")
    model("roller_shutter", {"all": "roller_shutter"}, [element((0, 0, 7, 16, 16, 9), faces("all", "all"))])
    facing_state("roller_shutter")
    block_item("roller_shutter")
    loot("roller_shutter")
    recipe("roller_shutter", ["NNN", "III", "NNN"], {"N": "iron_nugget", "I": "iron_ingot"}, 8)


# ---------------------------------------------------------------- the shopkeepers

class Skin:
    """A 64x64 sheet painted box by box, in the layout the model unwraps its boxes to."""

    def __init__(self, seed):
        self.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        self.rnd = random.Random(seed)

    def face_rects(self, u, v, w, h, d):
        return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
                "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}

    def box(self, u, v, w, h, d, colour, spread=5):
        for x0, y0, fw, fh in self.face_rects(u, v, w, h, d).values():
            for x in range(x0, x0 + fw):
                for y in range(y0, y0 + fh):
                    self.img.putpixel((x, y), shade(colour, self.rnd.randint(-spread, spread)))

    def on(self, u, v, w, h, d, face, x0, y0, x1, y1, colour, spread=3):
        """Paints columns x0..x1, rows y0..y1 (inclusive, from the face's top-left) of one face of a box."""
        fx, fy, fw, fh = self.face_rects(u, v, w, h, d)[face]
        for x in range(max(0, x0), min(fw - 1, x1) + 1):
            for y in range(max(0, y0), min(fh - 1, y1) + 1):
                self.img.putpixel((fx + x, fy + y), (0, 0, 0, 0) if colour is None else shade(colour, self.rnd.randint(-spread, spread) if spread else 0))

    def band(self, u, v, w, h, d, y0, y1, colour, spread=3):
        """The same rows on all four upright faces."""
        for face in ("front", "back", "left", "right"):
            self.on(u, v, w, h, d, face, 0, y0, 99, y1, colour, spread)


HEAD, LEG, BODY, ARM = (0, 0, 8, 8, 8), (0, 16, 4, 12, 4), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4)


def face_of(s, skin, hair, eye, moustache=None):
    s.box(*HEAD, skin, 4)
    s.on(*HEAD, "front", 1, 4, 2, 4, (250, 250, 250), 0); s.on(*HEAD, "front", 5, 4, 6, 4, (250, 250, 250), 0)
    s.on(*HEAD, "front", 2, 4, 2, 4, eye, 0); s.on(*HEAD, "front", 5, 4, 5, 4, eye, 0)
    s.on(*HEAD, "front", 1, 3, 2, 3, hair, 2); s.on(*HEAD, "front", 5, 3, 6, 3, hair, 2)      # brows
    s.on(*HEAD, "front", 3, 5, 4, 5, shade(skin, -24), 2)                                      # nose
    s.on(*HEAD, "front", 3, 6, 4, 6, moustache or shade(skin, -50), 2)                         # mouth


def car_dealer():
    s = Skin("car_dealer")
    skin, hair, suit, shirt, tie = (226, 178, 140), (44, 32, 26), (30, 42, 78), (240, 240, 240), (180, 30, 40)
    face_of(s, skin, hair, (60, 90, 140), moustache=hair)
    s.on(*HEAD, "top", 0, 0, 7, 7, hair); s.on(*HEAD, "back", 0, 0, 7, 5, hair)               # slicked-back hair
    s.on(*HEAD, "front", 0, 0, 7, 1, hair); s.on(*HEAD, "front", 0, 2, 0, 2, hair); s.on(*HEAD, "front", 7, 2, 7, 2, hair)
    for side in ("left", "right"):
        s.on(*HEAD, side, 0, 0, 7, 2, hair); s.on(*HEAD, side, 3, 3, 7, 4, hair)
    # body: suit, shirt front
    s.box(*BODY, suit)
    s.on(*BODY, "front", 2, 0, 5, 9, shirt)
    for y in range(8):                                                                         # shirt buttons
        if y % 3 == 2:
            s.on(*BODY, "front", 3, y, 3, y, (190, 190, 196), 0)
    s.on(*BODY, "front", 0, 10, 7, 10, (20, 20, 24)); s.on(*BODY, "front", 3, 10, 4, 10, (214, 176, 60), 0)  # belt, buckle
    s.band(*BODY, 11, 11, (38, 40, 48))
    s.box(*ARM, suit)
    s.band(*ARM, 9, 9, shirt); s.band(*ARM, 10, 11, skin); s.on(*ARM, "bottom", 0, 0, 3, 3, skin)
    s.box(*LEG, (38, 40, 48))
    s.band(*LEG, 10, 11, (16, 16, 18)); s.on(*LEG, "bottom", 0, 0, 3, 3, (16, 16, 18))
    # jacket (0,32): open at the front in a V over the shirt, a pocket square, buttons
    J = (0, 32, 8, 12, 4)
    s.box(*J, suit)
    for y in range(12):
        half = 2 if y < 3 else (1 if y < 8 else 0)
        if half:
            s.on(*J, "front", 4 - half, y, 3 + half, y, None)
    for y in range(8):                                                                         # lapel edges
        half = 2 if y < 3 else 1
        s.on(*J, "front", 3 - half, y, 3 - half, y, shade(suit, 22), 0); s.on(*J, "front", 4 + half, y, 4 + half, y, shade(suit, 22), 0)
    s.on(*J, "front", 6, 2, 6, 2, (240, 240, 240), 0)
    s.on(*J, "front", 4, 9, 4, 9, (214, 176, 60), 0)
    s.on(*J, "top", 2, 0, 5, 3, None)                                                          # the neck
    # tie (26,32) and clipboard (34,32)
    T = (26, 32, 2, 7, 1)
    s.box(*T, tie, 4)
    s.on(*T, "front", 0, 0, 1, 0, shade(tie, -40), 0)
    C = (34, 32, 4, 5, 1)
    s.box(*C, (150, 110, 70), 4)
    s.on(*C, "front", 0, 1, 3, 4, (244, 244, 236), 2); s.on(*C, "front", 1, 0, 2, 0, (170, 172, 180), 0)
    s.on(*C, "front", 1, 2, 2, 2, (90, 90, 100), 0); s.on(*C, "front", 1, 3, 3, 3, (90, 90, 100), 0)
    save(s.img, "entity", "npc", "car_dealer.png")


def garage_mechanic():
    s = Skin("garage_mechanic")
    skin, hair, overall, shirt, cap = (206, 158, 120), (90, 60, 36), (36, 84, 160), (200, 200, 196), (240, 140, 30)
    grease = (40, 36, 34)
    face_of(s, skin, hair, (70, 50, 30))
    s.on(*HEAD, "front", 2, 7, 5, 7, shade(hair, -10)); s.on(*HEAD, "front", 6, 5, 6, 5, grease, 0)   # stubble, a smear
    s.on(*HEAD, "top", 0, 0, 7, 7, cap)                                                               # the cap
    for side in ("front", "back", "left", "right"):
        s.on(*HEAD, side, 0, 0, 7, 1, cap)
    s.on(*HEAD, "front", 3, 0, 4, 1, (250, 250, 250), 0)                                              # its badge
    s.on(*HEAD, "back", 0, 2, 7, 4, hair)
    for side in ("left", "right"):
        s.on(*HEAD, side, 2, 2, 7, 3, hair)
    # body: shirt, with the bib and braces of the overalls over it
    s.box(*BODY, shirt)
    s.band(*BODY, 6, 11, overall)
    s.on(*BODY, "front", 2, 2, 5, 5, overall); s.on(*BODY, "front", 1, 0, 1, 5, overall); s.on(*BODY, "front", 6, 0, 6, 5, overall)
    s.on(*BODY, "back", 1, 0, 1, 5, overall); s.on(*BODY, "back", 6, 0, 6, 5, overall)
    s.on(*BODY, "front", 2, 2, 2, 2, (214, 176, 60), 0); s.on(*BODY, "front", 5, 2, 5, 2, (214, 176, 60), 0)   # buckles
    s.on(*BODY, "front", 3, 3, 4, 4, shade(overall, -22))                                            # bib pocket
    s.on(*BODY, "front", 5, 8, 6, 9, grease, 4); s.on(*BODY, "front", 1, 7, 1, 7, grease, 4)
    s.box(*ARM, shirt)
    s.band(*ARM, 4, 4, shade(shirt, -30)); s.band(*ARM, 5, 11, skin)                                 # sleeves rolled up
    s.on(*ARM, "bottom", 0, 0, 3, 3, skin); s.on(*ARM, "front", 1, 8, 2, 8, grease, 4)
    s.band(*ARM, 10, 11, (70, 60, 50))                                                               # work gloves
    s.box(*LEG, overall)
    s.on(*LEG, "front", 1, 3, 2, 4, shade(overall, -22)); s.on(*LEG, "front", 2, 7, 3, 7, grease, 4)
    s.band(*LEG, 9, 11, (70, 46, 28)); s.on(*LEG, "bottom", 0, 0, 3, 3, (50, 32, 20))                # boots
    s.box(0, 32, 8, 1, 3, cap, 4)                                                                    # cap peak
    s.box(0, 37, 9, 2, 5, (84, 56, 32), 4)                                                           # tool belt
    s.on(0, 37, 9, 2, 5, "front", 4, 0, 4, 1, (214, 176, 60), 0)
    s.box(30, 37, 2, 3, 1, (104, 70, 40), 4)                                                         # pouch
    s.box(0, 45, 1, 1, 7, (176, 180, 188), 4)                                                        # spanner
    s.box(18, 45, 3, 2, 2, (200, 204, 212), 4)
    s.on(18, 45, 3, 2, 2, "front", 1, 0, 1, 1, (60, 62, 70), 0); s.on(18, 45, 3, 2, 2, "top", 1, 0, 1, 0, (60, 62, 70), 0)
    save(s.img, "entity", "npc", "garage_mechanic.png")


# ---------------------------------------------------------------- names

NAMES = {
    "block.golfgti.dealership_sign": ("Car Shop Sign", "Вывеска автосалона"),
    "block.golfgti.price_board": ("Price Board", "Стойка с ценником"),
    "block.golfgti.key_cabinet": ("Key Cabinet", "Шкафчик для ключей"),
    "block.golfgti.showroom_tile": ("Showroom Tile", "Плитка автосалона"),
    "block.golfgti.tyre_stack": ("Stack of Tyres", "Стопка покрышек"),
    "block.golfgti.tool_chest": ("Tool Chest", "Инструментальная тележка"),
    "block.golfgti.oil_drum": ("Oil Drum", "Бочка с маслом"),
    "block.golfgti.traffic_cone": ("Traffic Cone", "Дорожный конус"),
    "block.golfgti.roller_shutter": ("Roller Shutter", "Рольставни"),
    "entity.golfgti.car_dealer": ("Car Dealer", "Продавец автосалона"),
    "entity.golfgti.garage_mechanic": ("Garage Mechanic", "Автомеханик"),
    "item.golfgti.car_dealer_spawn_egg": ("Car Dealer Spawn Egg", "Яйцо призыва продавца автосалона"),
    "item.golfgti.garage_mechanic_spawn_egg": ("Garage Mechanic Spawn Egg", "Яйцо призыва автомеханика"),
    "entity.golfgti.hit_part": ("Vehicle", "Машина"),
    "entity.golfgti.car_trailer": ("Car Trailer", "Автомобильный прицеп"),
}


def names():
    for i, locale in enumerate(("en_us", "ru_ru")):
        p = os.path.join(ASSETS, "lang", locale + ".json")
        with open(p, encoding="utf-8") as f:
            lang = json.load(f)
        for key, value in NAMES.items():
            lang[key] = value[i]
        with open(p, "w", encoding="utf-8") as f:
            json.dump(lang, f, ensure_ascii=False, indent=2)
            f.write("\n")


def main():
    for build in (dealership_sign, price_board, key_cabinet, showroom_tile, tyre_stack, tool_chest, oil_drum, traffic_cone, roller_shutter,
                  car_dealer, garage_mechanic):
        build()
    for egg in ("car_dealer_spawn_egg", "garage_mechanic_spawn_egg"):
        write_json({"parent": "minecraft:item/template_spawn_egg"}, ASSETS, "models", "item", egg + ".json")
    names()
    print("village blocks and shopkeepers written")


if __name__ == "__main__":
    main()
