"""
The newest additions to the fleet, kept out of gen_fleet.py so that the two can change side by side:

  bus          Ikarus 260 city/intercity bus
  rally_car    Lancia Delta HF Integrale 16V
  motorbike    Honda CB750 (RC42-era four)

gen_fleet.py calls fleet(namespace) with its own globals; everything it draws with (box, cyl, loft, Panel, ...) is
borrowed from there so that the meshes share the fleet atlas and the exporter.
"""

from PIL import Image


ATLAS2 = "fleet2"
_STATE = {}


def _sync2():
    """The second atlas: its own art below the shelf, the fleet's shelf (materials, glass, lamp glow) copied above it."""
    G = _STATE["G"]
    _STATE["tex2"].paste(G.tex.crop((0, 0, G.ATLAS, G.PACK_Y0)), (0, 0))
    return _STATE["tex2"]


def hp(*a, **k):
    return _STATE["G"].hp(*a, **k)


def on_atlas2(fn):
    """Runs an art function with every high-resolution panel packed into the second atlas, which only these vehicles use."""
    def wrapped(v):
        G = _STATE["G"]
        saved, packed, orig_hp = [list(r) for r in G._FREE], G._PACKED[0], G.hp

        def hp2(*a, **k):
            p = orig_hp(*a, **k)
            commit = p.commit
            p.commit = lambda target=None: commit(_STATE["tex2"] if target is None else target)
            return p

        G._FREE[:] = _STATE["free"]
        G.hp = hp2
        try:
            fn(v)
        finally:
            _STATE["free"] = [list(r) for r in G._FREE]
            G._FREE[:] = saved
            G.hp, G._PACKED[0] = orig_hp, packed
    return wrapped


def _borrow(G):
    _STATE.update(G=G, tex2=Image.new("RGBA", (G.ATLAS, G.ATLAS_H), (0, 0, 0, 0)), free=[[2, G.PACK_Y0, G.ATLAS - 4, G.ATLAS_H - 2 - G.PACK_Y0]])
    G.ATLASES[ATLAS2] = _sync2
    globals().update({k: v for k, v in vars(G).items() if not k.startswith("__") and k not in globals()})


# ------------------------------------------------------------------- bus ----
def bus_seats():
    """The driver, then 39 passengers: ten rows of two-plus-two, all facing forward."""
    seats = [(0.60, 1.20, 4.10)]
    for row in range(10):
        z = 2.95 - 0.84 * row
        for x in (1.00, 0.60, -0.60, -1.00):
            seats.append((x, 1.20, z))
    return seats[:40]


def art_bus(v):
    A = {}
    A["lamp"] = lamp_rect(40, 16)
    A["lamp_sq"] = lamp_rect(18, 16)
    A["dest"] = Panel(64, 12, (14, 12, 10, 255))
    A["dest"].d.rectangle([1, 1, 62, 10], outline=(60, 40, 10, 255))
    A["dest"].d.text((4, 1), "260  CENTRUM", font=font(8), fill=(255, 176, 28, 255))
    A["dest"].commit()
    A["plate"] = plate("BC 26-04", w=56, h=13)
    A["name"] = text_panel("IKARUS", 18, (236, 236, 232, 255))
    A["ikarus"] = text_panel("260", 12, (236, 236, 232, 255))
    A["grille"] = Panel(64, 24, (24, 24, 26, 255))
    for y in range(3, 22, 3):
        A["grille"].d.line([2, y, 61, y], fill=(80, 82, 86, 255))
    A["grille"].commit()
    for name, col in (("bus_seat", (178, 84, 34, 255)), ("bus_seat_dark", (120, 54, 24, 255)), ("bus_floor", (58, 54, 48, 255)),
                      ("bus_pole", (230, 190, 38, 255)), ("bus_ceiling", (214, 214, 206, 255)), ("bus_stripe", (240, 240, 236, 255))):
        swatch(name, col)
    v["_A"] = A


def details_bus(v, B):
    A = v["_A"]
    W, zn, zt = v["W"], B.z_nose, B.z_tail
    f, r = zn + 0.006, zt - 0.006
    floor = v["floor"]
    # Front: air intake, lamps either side of it, the name, the route sign behind the screen
    zquad("body", -0.55, 0.55, 0.50, 0.95, f, A["grille"], 1)
    zquad("body", -0.30, 0.30, 0.98, 1.06, f, A["name"], 1)
    lamp("head", 0.78, 1.02, 0.60, 0.76, f, A["lamp"], 1)
    lamp("park", 0.78, 1.02, 0.80, 0.90, f, A["lamp"], 1)
    lamp("ind", 1.04, 1.18, 0.60, 0.76, f, A["lamp_sq"], 1)
    zquad("body", -0.62, 0.62, 2.50, 2.78, v["roof"][1][0] - 0.03, A["dest"], 1)
    beams(0.90, 0.68, f + 0.05)
    box("bumper_front", (-W, 0.28, zn - 0.02), (W, 0.46, zn + 0.12), "plastic")
    zquad("bumper_front", -0.30, 0.30, 0.30, 0.44, zn + 0.125, A["plate"], 1)
    # Rear: a solid engine cover over the glass, louvres, the lamp cluster in each corner, number plate
    box("body", (-W + 0.12, 1.05, zt), (W - 0.12, 2.80, zt + 0.21), "paint", skip=("z+",))
    zquad("body", -0.80, 0.80, 0.80, 1.55, r, P_LOUVRE, -1)
    lamp("brake", 0.95, 1.15, 0.62, 0.84, r, A["lamp_sq"], -1)
    lamp("ind", 0.95, 1.15, 0.88, 1.04, r, A["lamp_sq"], -1)
    lamp("rev", 0.70, 0.86, 0.62, 0.84, r, A["lamp_sq"], -1)
    box("bumper_rear", (-W, 0.28, zt - 0.14), (W, 0.46, zt + 0.02), "plastic")
    zquad("bumper_rear", -0.30, 0.30, 0.52, 0.65, zt - 0.145, A["plate"], -1)
    # Flanks: a white waist band, the name, a rubbing strip, repeaters, the middle door's shut lines
    side_strip(B, 1.12, 1.26, zn - 0.3, zt + 0.3, "bus_stripe", proud=0.008)
    side_strip(B, 0.46, 0.50, zn - 0.2, zt + 0.2, "black", proud=0.008)
    for sx in (1, -1):
        side_decal(B, "body", 1.6, 0.4, 0.62, 0.84, A["name"], sx)
        side_decal(B, "body", -2.0, -2.5, 0.62, 0.80, A["ikarus"], sx)
    for z0 in (0.05, 0.95):
        side_strip(B, 0.46, 2.35, z0, z0 + 0.012, "black", proud=0.010)
    # Roof hatches
    for z in (3.0, -0.5, -3.4):
        box("body", (-0.35, 2.87, z), (0.35, 2.93, z + 0.7), "box")
    # Interior: floor, ceiling, seats, poles
    zb = -5.2
    box("body", (-W + 0.05, floor - 0.04, zb), (W - 0.05, floor, 3.6), "bus_floor", skip=("y-",))
    box("body", (-W + 0.05, 2.78, zb), (W - 0.05, 2.80, 5.0), "bus_ceiling", skip=("y+",))
    for x, c, z in v["seats"][1:]:
        box("body", (x - 0.21, c - 0.07, z - 0.20), (x + 0.21, c, z + 0.20), "bus_seat")
        box("body", (x - 0.21, c, z - 0.27), (x + 0.21, c + 0.58, z - 0.20), "bus_seat_dark")
        if abs(x) > 0.8:
            box("body", (x - 0.21, floor, z - 0.18), (x + 0.21, c - 0.07, z + 0.18), "dark_steel")
        else:
            box("body", (x - 0.16, floor, z - 0.02), (x + 0.16, c - 0.07, z + 0.02), "dark_steel")
    for z in (2.5, 0.8, -0.9, -2.6, -4.3):
        for sx in (1, -1):
            rod("body", (sx * 0.34, floor, z), (sx * 0.34, 2.78, z), 0.022, "bus_pole", 6)
    for sx in (1, -1):
        rod("body", (sx * 0.34, 2.60, 3.0), (sx * 0.34, 2.60, -4.6), 0.018, "bus_pole", 6)
    exhaust_pipe(v, zt + 0.05, x=-0.90, y=0.50, r=0.06)
    # Under the floor: the tank and the battery box
    box("body", (-0.8, 0.50, zt + 0.9), (0.8, 0.75, zt + 2.3), "dark_steel")
    box("body", (0.5, 0.40, 0.9), (1.0, 0.80, 2.0), "steel")


def build_bus(v):
    B = loft(v)
    # The car interior is only built round the driver; the passengers' seats are the bus's own
    v.get("interior_fn", interior)(dict(v, seats=v["seats"][:1]), B)
    screen_and_wipers(v, B)
    mirrors(v, B)
    wheels(v)
    details_bus(v, B)
    return B


def bus_entry():
    return dict(
        id="bus", build=build_bus, art=art_bus,
        name="Ikarus 260", name_ru="Ikarus 260",
        tip="10.6 l Rába-MAN diesel · 192 PS · 11 m bus, 40 seats", tip_ru="10,6 л Rába-MAN дизель · 192 л.с. · автобус 11 м, 40 мест",
        W=1.25, sill=0.40, R=0.50, tw=0.28, track=0.93, track_rear=0.93, axles=[2.75, -2.75], twin=True, bonnet=False, crease=0.95,
        belt=[(5.45, 1.05), (-5.55, 1.05)], nose_lift=0.0, tail_lift=0.0, taper=0.04, taper_len=0.14, arch_gap=0.08, round=0.06, bow=0.04, bow_len=0.5,
        roof=[(5.35, 1.05), (5.30, 2.85), (-5.30, 2.90), (-5.40, 1.20)], tumble=0.02, crown=0.02,
        doors=(4.55, 3.65), seams=(), frame=0.9, tail=-5.55, steer_tilt=18.0, wheel_rim=0.24, wheel_spokes=2, handle_mat="black",
        seats=bus_seats(), floor=0.9, mirror_h=0.32, mirror_w=0.16, mirror_arm=0.14, mirror_up=0.25, lever_len=0.40, tunnel=0.25,
        dish=0.10, wheel=("steel", (200, 202, 204), 8), kmh_max=120, rpm_max=3000,
        spec=dict(mass=10300, idle=600, redline=2300, curve=[[0, 350], [600, 500], [1000, 650], [1400, 706], [1800, 640], [2100, 520], [2300, 150]],
                  ratios=[7.0, 4.05, 2.35, 1.40, 1.0], reverse=6.5, final_drive=4.8, tire=0.50, cd_a=6.5, turn=10.0,
                  drive="rear", share=0.62, tank=250, color=0xC8281E, trunk=6, litres=10.6, diesel=True, tough=3.0, box=(2.9, 3.4), extra=dict(passenger_doors=True)))


RECIPES = {
    "motorbike": ([" I ", "BPB", "RCR"], {"I": "iron_ingot", "B": "iron_block", "P": "piston", "R": "redstone_block", "C": "chain"}),
    "rally_car": (["IGI", "BPB", "DRD"], {"I": "iron_ingot", "G": "glass_pane", "B": "iron_block", "P": "piston", "D": "gold_ingot", "R": "redstone_block"}),
    "bus": (["GGG", "BPB", "BRB"], {"G": "glass", "B": "iron_block", "P": "piston", "R": "redstone_block"}),
}


def fleet(G):
    _borrow(G)
    return [bus_entry(), delta_entry(), bike_entry()]


VIEWS_DELTA = {
    "nose": ((1.9, 0.85, 3.7), (0.15, 0.55, 2.0), 30, 1.0),
    "nose_low": ((0.9, 0.5, 3.4), (0.0, 0.45, 2.1), 30, 0.0),
    "rear34": ((-2.2, 1.2, -4.6), (0, 0.65, -1.9), 30, 0.0),
    "tail": ((-0.7, 0.8, -3.9), (0, 0.6, -2.1), 30, 0.0),
    "top": ((0.01, 5.5, -0.2), (0, 0.5, -0.2), 30, 0.0),
    "wheel": ((3.1, 0.35, 1.24), (0.74, 0.3, 1.24), 18, 0.0),
    "side_door": ((3.2, 1.0, -0.2), (0.7, 0.75, -0.2), 28, 0.0),
    "dash": ((0.37, 1.05, -0.5), (0.0, 0.62, 0.1), 62, 0.0),
    "cabin_r": ((0.37, 1.05, -0.45), (-1.0, 0.55, -0.35), 70, 0.0),
    "cabin_l": ((-0.3, 1.0, -0.45), (1.0, 0.55, -0.25), 70, 0.0),
    "load": ((0.1, 1.0, -0.9), (0.0, 0.5, -2.0), 70, 0.0),
    "seats": ((1.3, 1.1, -1.0), (-0.1, 0.5, -0.4), 60, 0.0),
}


# ------------------------------------------------------------- rally car ----
DA = {}                   # the Delta's art
GOLD, GOLD_HI, GOLD_LO = (214, 176, 84, 255), (246, 216, 130, 255), (140, 106, 42, 255)


def wheel_delta():
    """Five-spoke gold alloy with a slotted spoke face and the shield in its cap; the sidewall lettering runs round the rim."""
    p = hp(96, 96, (0, 0, 0, 0), 3)
    d = p.d
    c = 48
    d.ellipse([0, 0, 95, 95], fill=(24, 24, 25, 255))
    arc_text(p, c, c, 43.2, "PIRELLI P700-Z · 205/50 ZR 15 · TUBELESS", 3.5, (96, 96, 100, 255), -170, 6.0)
    arc_text(p, c, c, 37.2, "RADIAL · MADE IN ITALY", 2.6, (70, 70, 74, 255), 205, -7.2)
    circ(d, c, c, 33.4, fill=(36, 36, 38, 255))
    circ(d, c, c, 31.6, fill=GOLD_HI)
    circ(d, c, c, 30.4, fill=GOLD_LO)
    circ(d, c, c, 29.3, fill=(0, 0, 0, 0))
    n = 5
    for i in range(n):
        a0 = i * 2 * math.pi / n
        left, right = [], []
        for t in np.linspace(0, 1, 16):
            r = 11 + 18.6 * t
            ang = a0 + 0.18 * t
            hw = (8.2 - 3.2 * (1 - t) ** 2 - 2.6 * t) / r
            left.append((c + r * math.sin(ang - hw), c - r * math.cos(ang - hw)))
            right.append((c + r * math.sin(ang + hw), c - r * math.cos(ang + hw)))
        d.polygon(left + right[::-1], fill=GOLD)
        d.line(left, fill=GOLD_HI, width=0.7)
        d.line(right, fill=GOLD_LO, width=0.7)
        mid = [((l[0] + r_[0]) / 2, (l[1] + r_[1]) / 2) for l, r_ in zip(left, right)]
        d.line(mid[3:-3], fill=GOLD_LO, width=1.3)
        d.line(mid[3:-3], fill=GOLD_HI, width=0.35)
    circ(d, c, c, 13.6, fill=GOLD_LO)
    circ(d, c, c, 12.6, fill=GOLD)
    for i in range(5):
        a = i * 2 * math.pi / 5 + 0.3
        circ(d, c + 8.8 * math.sin(a), c - 8.8 * math.cos(a), 1.5, fill=(60, 62, 66, 255))
        circ(d, c + 8.8 * math.sin(a), c - 8.8 * math.cos(a), 0.85, fill=(168, 172, 178, 255))
    circ(d, c, c, 5.6, fill=(24, 24, 26, 255), outline=GOLD_HI, width=0.5)
    d.polygon([(c - 2.8, c - 3.4), (c + 2.8, c - 3.4), (c + 2.8, c + 0.8), (c, c + 3.6), (c - 2.8, c + 0.8)], fill=(230, 230, 224, 255))
    d.rectangle([c - 1.4, c - 3.0, c + 1.4, c + 0.4], fill=(24, 52, 118, 255))
    return p.commit()


def caliper_red(text):
    c = hp(20, 9, (192, 30, 36, 255), 8)
    c.d.rectangle([0, 0, 19, 8], outline=(112, 14, 18, 255), width=0.35)
    c.d.line([1, 6.8, 18, 6.8], fill=(130, 18, 22, 255), width=0.4)
    for x in (3.0, 17.0):
        circ(c.d, x, 2.6, 1.2, fill=(112, 14, 18, 255), outline=(220, 140, 140, 255), width=0.2)
    ptext(c, 10, 3.4, text, 2.6, (240, 236, 232, 255))
    return c.commit()


def brake_delta():
    brake_944(0.31, "rotor_d", "caliper_d", "rally_red")


@on_atlas2
def art_delta(v):
    A = DA
    for name, col in (("rally_blue", (24, 52, 118, 255)), ("rally_sky", (74, 140, 206, 255)), ("rally_red", (206, 34, 44, 255))):
        swatch(name, col)
    A["wheel"] = v["wheel"] = wheel_delta()
    v["tread"], v["brake_tex"] = tread_art(), well_art()
    ART["rotor_d"] = rotor_art(20, 5)
    ART["caliper_d"] = caliper_red("brembo")
    # Shield grille, 60 x 14 cm: black mesh in a thin bright frame with the shield at the top
    g = hp(60, 14, (14, 14, 16, 255), 4)
    for x in np.arange(2.0, 59, 1.8):
        g.d.line([x, 1.2, x, 12.8], fill=(54, 56, 60, 255), width=0.4)
    for y in np.arange(2.0, 13, 1.8):
        g.d.line([1.2, y, 58.8, y], fill=(40, 42, 46, 255), width=0.3)
    g.d.rectangle([0, 0, 59, 13], outline=CHR, width=1.0)
    g.d.polygon([(26, 0.6), (34, 0.6), (34, 5.2), (30, 8.2), (26, 5.2)], fill=(232, 232, 226, 255))
    g.d.rectangle([27.6, 1.6, 32.4, 4.6], fill=(24, 52, 118, 255))
    g.d.line([27.6, 3.1, 32.4, 3.1], fill=(206, 34, 44, 255), width=0.6)
    A["grille"] = g.commit()
    A["head"] = lamp_front_art(36, 15, "head")
    A["ind_f"] = lens_art(12, 7, (236, 148, 34, 255), "facet")
    A["ind_s"] = lens_art(14, 7, (236, 148, 34, 255), "facet")
    A["rep"] = lens_art(6, 3, (236, 148, 34, 255), "facet")
    A["fog"] = round_lens((244, 244, 236, 255), 12, 8)
    A["spot"] = head_round_art(17, 6)
    A["tail_amber"] = lens_art(10, 8, (236, 148, 34, 255), "rib")
    A["tail_red"] = lens_art(10, 16, (192, 28, 26, 255), "rib")
    A["tail_rev"] = lens_art(10, 8, (232, 232, 226, 255), "rib")
    A["plate_f"] = plate_art("TO 8V 2391", band=(24, 58, 150, 255))
    A["plate_r"] = plate_art("TO 8V 2391", band=(24, 58, 150, 255))
    A["rub"] = strip_art(120, 5, (22, 22, 24, 255), (10, 10, 11, 255), 1.6, (70, 72, 76, 255))
    A["apron"] = strip_art(100, 9, (12, 12, 14, 255), (58, 60, 64, 255), 2.0, (36, 36, 40, 255), across=True)
    A["scuttle"] = strip_art(124, 8, (20, 20, 22, 255), (6, 6, 7, 255), 1.4, (54, 54, 58, 255))
    h = hp(24, 8, (0, 0, 0, 0), 8)
    h.d.rectangle([0, 0, 23, 7], fill=(16, 16, 18, 255), outline=(60, 62, 66, 255), width=0.3)
    h.d.rectangle([2.0, 2.0, 21.0, 5.0], fill=(34, 34, 37, 255), outline=(8, 8, 9, 255), width=0.3)
    circ(h.d, 20.0, 6.0, 0.9, fill=(190, 194, 200, 255))
    A["handle"] = h.commit()
    fl = hp(16, 16, (0, 0, 0, 0), 5)
    fl.d.rectangle([0, 0, 15, 15], outline=(12, 12, 14, 255), width=0.4)
    fl.d.rectangle([12.4, 6.0, 13.6, 10.0], fill=(12, 12, 14, 255))
    A["flap"] = fl.commit()
    A["roundel"] = hp(18, 18, (0, 0, 0, 0), 5)
    A["roundel"].d.ellipse([0, 0, 17, 17], fill=(240, 240, 236, 255))
    ptext(A["roundel"], 9, 9.4, "1", 14, (20, 20, 22, 255))
    A["roundel"].commit()
    A["name"] = txt_panel("HF INTEGRALE", 60, 7, 5.0, (236, 236, 232, 255), 6)
    A["team"] = txt_panel("SAN REMO", 40, 8, 5.2, (240, 240, 236, 255), 6)
    cabin_art(A, dict(brand="LANCIA", dash=(24, 24, 28), card=(36, 36, 42), cloth=(52, 52, 62), cloth2=(34, 34, 42), carpet=(30, 30, 34),
                      head=(176, 176, 172), kmh=["0", "", "40", "", "80", "", "120", "", "160", "", "200", "", "240", ""],
                      rpm=["0", "1", "2", "3", "4", "5", "6", "7"], red=6, vents="square", radio="LANCIA  RADIO", heater="sliders", seat="pleat",
                      doors=(77, 70), switches=("LIGHTS", "FOG", "REAR"), seed=84, k=3))
    t = hp(110, 36, (30, 30, 34, 255), 2)
    _noise(t, (30, 30, 34), 6, 85)
    A["load"] = t.commit()
    t = hp(110, 40, (36, 36, 42, 255), 2)
    _noise(t, (36, 36, 42), 5, 86)
    t.d.rectangle([0, 0, 109, 4], fill=(22, 22, 26, 255))
    t.d.rectangle([34, 14, 76, 34], fill=(32, 32, 38, 255), outline=(22, 22, 26, 255), width=0.6)
    A["load_side"] = t.commit()
    t = hp(120, 40, (36, 36, 42, 255), 2)
    _noise(t, (36, 36, 42), 5, 87)
    t.d.rectangle([4, 4, 115, 35], outline=(22, 22, 26, 255), width=0.6)
    t.d.rectangle([50, 6, 70, 10], fill=(18, 18, 20, 255), outline=(90, 92, 96, 255), width=0.4)
    A["gate_in"] = t.commit()
    v["_A"] = A


def interior_delta(v, B):
    """Recaro buckets in an anthracite cabin; behind them the load space with its floor, trims and the tailgate's card."""
    A = DA
    z_cowl, z_header, z_rh, z_base = [p[0] for p in v["roof"]]
    C = cabin_fleet(v, B, A, dict(vinyl="vinyl_black", wall=False, load=True, seat_hw=0.225, gaiter_ring="black"))
    yl = C.floor + 0.04
    back, gate = C.back, v["hatch_z"] - 0.02
    xw = lambda z, y: B.skin(z, y) - 0.04
    zq = sorted({back, gate} | {z for z in B.zs if gate < z < back}, reverse=True)
    for za, zb in zip(zq, zq[1:]):
        ua, ub = (back - za) / (back - gate), (back - zb) / (back - gate)
        Q("body", [V(-xw(za, yl), yl, za), V(xw(za, yl), yl, za), V(xw(zb, yl), yl, zb), V(-xw(zb, yl), yl, zb)],
          [A["load"].uv(0, 1 - ua), A["load"].uv(1, 1 - ua), A["load"].uv(1, 1 - ub), A["load"].uv(0, 1 - ub)], (0, 1, 0))
        for sd in (1, -1):
            yt = lambda z: B.ring(z)[2][1] - 0.02
            fa_, fb_ = (ua, ub) if sd < 0 else (1 - ua, 1 - ub)
            Q("body", [V(sd * xw(za, yl), yl, za), V(sd * xw(zb, yl), yl, zb), V(sd * xw(zb, yt(zb)), yt(zb), zb), V(sd * xw(za, yt(za)), yt(za), za)],
              [A["load_side"].uv(fa_, 0), A["load_side"].uv(fb_, 0), A["load_side"].uv(fb_, 1), A["load_side"].uv(fa_, 1)], (-sd, 0, 0))
    ra = v["axles"][1]
    for sd in (1, -1):
        xa, xb = sorted((sd * (xw(ra, yl) + 0.01), sd * (xw(ra, yl) - 0.15)))
        box("body", (xa, yl, ra - 0.34), (xb, yl + 0.15, ra + 0.34), "black", skip=("y-",))
    xg = xw(gate, 0.7) - 0.02
    Q("hatch", [V(-xg, yl, gate), V(xg, yl, gate), V(xg, 0.90, gate), V(-xg, 0.90, gate)], A["gate_in"].corners(), (0, 0, 1))
    Q("body", [V(-xg, C.floor, gate - 0.005), V(xg, C.floor, gate - 0.005), V(xg, yl, gate - 0.005), V(-xg, yl, gate - 0.005)], MAT["black"], (0, 0, 1))
    # The parcel shelf's cover on its cassette, the full-size spare under the floor
    cyl("body", (0.0, 0.93, back - 0.04), 0, 0.03, 2 * xw(back, 0.9) - 0.06, 8, "black")
    cyl("body", (0.0, yl - 0.06, ra), 2, 0.26, 0.10, 16, "rubber")
    return C


def nose_delta(v, B):
    A = DA
    zn = B.z_nose
    f = zn + 0.006
    w = B.width(zn) + 0.03
    skin = lambda z, y: B.skin(z, y) + 0.004
    # Shield grille in its frame, the big rectangular lamps either side with black surrounds, wrapped indicators
    box("body", (-0.30, 0.50, zn - 0.02), (0.30, 0.66, zn + 0.022), "chrome", skip=("z-",), mats={"z+": A["grille"]})
    lamp("head", 0.34, 0.77, 0.545, 0.705, f, A["head"])
    for sx in (1, -1):
        xa, xb = sorted((sx * 0.335, sx * 0.785))
        box("body", (xa, 0.705, zn - 0.01), (xb, 0.725, zn + 0.014), "black")
        box("body", (xa, 0.525, zn - 0.01), (xb, 0.545, zn + 0.014), "black")
    side_lamp("ind", skin, zn - 0.005, zn - 0.14, 0.56, 0.68, A["ind_s"])
    side_lamp("ind", skin, 1.62, 1.55, 0.74, 0.77, A["rep"])
    beams(0.55, 0.625, f + 0.05)
    # Bumper cover in the body colour over a black valance with its intake, the plate, fogs and the amber lens
    fb = bumper("bumper_front", zn, w, 0.27, 0.46, 1, "paint", depth=0.12, wrap=0.28)
    zquad("bumper_front", -0.26, 0.26, 0.31, 0.42, fb + 0.004, A["plate_f"], 1)
    lamp("ind", 0.62, 0.80, 0.34, 0.41, fb + 0.002, A["ind_f"], part="bumper_front")
    zquad("bumper_front", -w + 0.03, w - 0.03, 0.435, 0.455, fb + 0.002, A["rub"], 1)
    box("bumper_front", (-w + 0.03, 0.16, zn - 0.05), (w - 0.03, 0.27, zn + 0.06), "black", mats={"z+": A["apron"]})
    round_lamp("none", 0.50, 0.335, fb + 0.012, 0.050, A["fog"], 1, part="bumper_front", depth=0.02)
    rod("bumper_front", (-0.42, 0.22, zn + 0.05), (-0.42, 0.22, zn + 0.20), 0.025, "rally_red", 6)
    # The rally lamp pod: four round spots on a bar in front of the nose
    box("body", (-0.58, 0.68, zn - 0.01), (0.58, 0.725, zn + 0.12), "black")
    for x in (0.14, 0.40):
        for sx in (1, -1):
            cyl("body", (sx * x, 0.80, zn + 0.075), 2, 0.092, 0.12, 12, "black")
        round_lamp("high", x, 0.80, zn + 0.136, 0.088, A["spot"], 1, part="body", depth=0.01)


def bonnet_delta(v, B):
    A = DA
    zn = B.z_nose
    z_cowl = v["roof"][0][0]
    # The power bulge: a raised centre panel with its sides, and the slatted vents let into it
    z0, z1 = zn - 0.45, z_cowl + 0.10
    zs = [z0 + (z1 - z0) * i / 6 for i in range(7)]
    for sx in (1, -1):
        for (xa, ha), (xb, hb) in (((0.0, 0.034), (0.25, 0.034)), ((0.25, 0.034), (0.33, 0.0))):
            for za, zb in zip(zs, zs[1:]):
                pts = [V(sx * xa, deck_y(B, za, xa) + ha, za), V(sx * xa, deck_y(B, zb, xa) + ha, zb), V(sx * xb, deck_y(B, zb, xb) + hb, zb), V(sx * xb, deck_y(B, za, xb) + hb, za)]
                paint("bonnet", pts, (0, 1, 0), lining=None)
        zq0, zq1 = z_cowl + 0.18, z_cowl + 0.62
        for k in range(5):
            za, zb = zq0 + (zq1 - zq0) * k / 5, zq0 + (zq1 - zq0) * (k + 0.55) / 5
            xa, xb = 0.07, 0.24
            Q("bonnet", [V(sx * xa, deck_y(B, za, xa) + 0.036, za), V(sx * xa, deck_y(B, zb, xa) + 0.036, zb), V(sx * xb, deck_y(B, zb, xb) + 0.036, zb), V(sx * xb, deck_y(B, za, xb) + 0.036, za)],
              MAT["black"], (0, 1, 0))
        # Washer jets, wiper spindles
        x, z = sx * 0.40, z_cowl + 0.22
        y = deck_y(B, z, x)
        box("bonnet", (x - 0.012, y, z - 0.008), (x + 0.012, y + 0.012, z + 0.008), "black")
    zc0, zc1 = z_cowl + 0.075, z_cowl + 0.012
    patch("body", lambda u, w_: V((u - 0.5) * 1.20, deck_y(B, zc0 + (zc1 - zc0) * w_, (u - 0.5) * 1.20) + 0.007, zc0 + (zc1 - zc0) * w_), 8, 1, A["scuttle"], (0, 1, 0))
    for x, y, z in ANCH["wipers"]:
        cyl("body", (x, y - 0.012, z), 1, 0.017, 0.03, 8, "black")


def flanks_delta(v, B):
    A = DA
    zn, zt = B.z_nose, B.z_tail
    d0, d1 = v["doors"]
    z_cowl, z_header, z_rh, z_base = [p[0] for p in v["roof"]]
    # Blistered arches: a wide painted flare round every wheel with the black lip inside it
    for a in B.arches:
        arch_lip(B, a, "paint", 0.085, 0.016)
        arch_lip(B, a, "black", 0.02, 0.019)
    side_strip(B, 0.585, 0.635, zn - 0.2, zt + 0.2, "black", proud=0.012, part="body")
    side_strip(B, 0.205, 0.30, B.arches[0] - B.Ra, B.arches[1] + B.Ra, "black", proud=0.018, part="body")
    # Livery: a blue, sky and red stripe along the sill, door roundels, the names
    for y0, y1, mat in ((0.30, 0.37, "rally_blue"), (0.37, 0.44, "rally_sky"), (0.44, 0.51, "rally_red")):
        side_strip(B, y0, y1, zn - 0.2, zt + 0.2, mat, proud=0.006)
    for sx in (1, -1):
        side_decal(B, "body", 0.30, -0.10, 0.70, 0.90, A["roundel"], sx)
        side_decal(B, "body", 0.62, -0.40, 0.535, 0.575, A["name"], sx)
        side_decal(B, "body", -1.0, -1.6, 0.86, 0.94, A["team"], sx)
    # Door handles, the black frames of the pillars, the A-pillar corners
    zh = d1 + 0.16
    yh = B.ring(zh)[2][1] - 0.15
    for i, sx in enumerate((1, -1)):
        side_decal(B, B.side_part(zh)[i], zh + 0.14, zh - 0.10, yh - 0.04, yh + 0.04, A["handle"], sx, proud=0.0035)
    glass_strip(B, d1 + 0.005, d1 - 0.085, 0.0, 1.0, "black", part=("body", "body"))
    glass_strip(B, d0 - 0.005, d0 - 0.055, 0.0, 1.0, "black")
    glass_strip(B, z_rh + 0.02, z_rh - 0.05, 0.0, 1.0, "black", part=("body", "body"))
    cuts = sorted({z_cowl, z_header} | {z for z in B.zs if z_header < z < z_cowl}, reverse=True)
    for za, zb in zip(cuts, cuts[1:]):
        for sx in (1, -1):
            pts = []
            for z in (za, zb):
                r = B.ring(z)
                a2, a3 = V(sx * r[2][0], r[2][1], z), V(sx * r[3][0], r[3][1], z)
                g = v.get("glass_top", 0.88) - 0.14 * (z - z_header) / (z_cowl - z_header)
                ga = a2 + (a3 - a2) * g
                ta = V(a3[0] * 0.9, a3[1] + B.crown(z) * 0.19, z)
                pts.append([bez(ga, a3, ta, k) + V(0, 0.004, 0) for k in (0.0, 0.45)])
            Q("body", [pts[0][0], pts[1][0], pts[1][1], pts[0][1]], MAT["black"], (sx, 1, 0))
    side_decal(B, "body", -1.42, -1.62, 0.70, 0.84, A["flap"], -1, proud=0.0062)
    # Aerial on the right rear wing
    ax, az = -0.66, -1.50
    ay = float(np.interp(az, [p[0] for p in v["belt"]][::-1], [p[1] for p in v["belt"]][::-1])) + 0.02
    cyl("body", (ax, ay + 0.01, az), 1, 0.012, 0.02, 8, "black")
    rod("body", (ax, ay + 0.02, az), (ax - 0.02, ay + 0.55, az - 0.16), 0.003, "steel", 4)
    for a in v["axles"]:
        mud_flap(B, a, w=0.20, drop=0.12)


def roof_delta(v, B):
    z_cowl, z_header, z_rh, z_base = [p[0] for p in v["roof"]]
    W = v["W"]
    # Drip rails along the roof, the two-tier spoiler on the tailgate's edge with its end plates, the stop lamp
    zr_ = sorted({z_header, z_rh} | {z for z in B.zs if z_rh < z < z_header}, reverse=True)
    for za, zb in zip(zr_, zr_[1:]):
        for sx in (1, -1):
            ra_, rb_ = B.ring(za)[3], B.ring(zb)[3]
            Q("body", [V(sx * (ra_[0] + 0.006), ra_[1] - 0.02, za), V(sx * (rb_[0] + 0.006), rb_[1] - 0.02, zb),
                       V(sx * (rb_[0] + 0.006), rb_[1] + 0.002, zb), V(sx * (ra_[0] + 0.006), ra_[1] + 0.002, za)], MAT["black"], (sx, 1, 0))
    top = roof_y(B, z_rh, 0.0)
    hw = B.ring(z_rh)[3][0] + 0.005
    zs = z_rh + 0.02
    sbox("hatch", (0.0, top + 0.012, zs + 0.02), (0.0, top + 0.040, zs - 0.26), hw, 0.012, "paint")
    sbox("hatch", (0.0, top + 0.070, zs - 0.02), (0.0, top + 0.115, zs - 0.30), hw * 0.98, 0.012, "paint")
    for sx in (1, -1):
        x = sx * (hw + 0.006)
        pts = [V(x, top - 0.01, zs + 0.03), V(x, top - 0.01, zs - 0.30), V(x, top + 0.150, zs - 0.31), V(x, top + 0.075, zs - 0.0)]
        Q("hatch", pts, MAT["black"], (sx, 0, 0))
        Q("hatch", pts[::-1], MAT["black"], (-sx, 0, 0))
    # Roof aerial base and the roof's sunroof-style panel seam
    box("body", (-0.30, top + 0.004, z_header - 0.12), (0.30, top + 0.010, z_rh + 0.28), "black")


def tail_delta(v, B):
    A = DA
    zt = B.z_tail
    r = zt - 0.006
    w = B.width(zt) + 0.03
    # Tall lamp clusters up the corners: indicator, stop, reverse; the plate in the bumper, a fog lamp, the tow eye
    lamp("ind", 0.60, 0.80, 0.80, 0.93, r, A["tail_amber"], -1)
    lamp("brake", 0.60, 0.80, 0.64, 0.80, r, A["tail_red"], -1)
    lamp("rev", 0.46, 0.60, 0.64, 0.74, r, A["tail_rev"], -1)
    rb = bumper("bumper_rear", zt, w, 0.27, 0.47, -1, "paint", depth=0.12, wrap=0.28)
    zquad("bumper_rear", -0.26, 0.26, 0.31, 0.42, rb - 0.004, A["plate_r"], -1)
    zquad("bumper_rear", -w + 0.03, w - 0.03, 0.435, 0.455, rb - 0.002, A["rub"], -1)
    box("bumper_rear", (-w + 0.03, 0.17, zt - 0.06), (w - 0.03, 0.27, zt + 0.05), "black")
    rod("bumper_rear", (0.42, 0.24, zt - 0.08), (0.42, 0.24, zt - 0.20), 0.025, "rally_red", 6)
    badge("hatch", -0.26, -0.04, 0.80, 0.86, r - 0.002, "LANCIA", -1, 4.4)
    badge("hatch", 0.20, 0.48, 0.82, 0.88, r - 0.002, "integrale", -1, 3.6)
    zquad("hatch", -0.045, 0.045, 0.90, 0.94, r, "black", -1)
    # Rear wiper on the screen, its arm and blade
    cyl("hatch", (0.0, 1.05, zt + 0.02), 2, 0.012, 0.03, 8, "black")
    rod("hatch", (0.0, 1.05, zt + 0.04), (0.38, 1.18, zt + 0.12), 0.006, "black", 4)


def under_delta(v, B):
    zn, zt = B.z_nose, B.z_tail
    za, zb = v["axles"]
    exhaust_pipe(v, zt + 0.03, x=-0.40, y=0.20, r=0.04)
    box("body", (-0.50, 0.12, zn - 0.5), (0.50, 0.15, zn - 0.05), "dark_steel")
    # Front subframe with its wishbones and the engine's sump, the gearbox and the propshaft, the rear axle's beam and the tank
    box("body", (-0.44, 0.13, za - 0.3), (0.44, 0.19, za + 0.2), "dark_steel", skip=("y+",))
    box("body", (-0.20, 0.14, za - 0.65), (0.20, 0.30, za - 0.05), "steel", skip=("y+",))
    cyl("body", (0, 0.20, za - 0.85), 2, 0.05, 1.5, 8, "dark_steel", caps=False)
    for sx in (1, -1):
        rod("body", (sx * 0.28, 0.18, za + 0.2), (sx * 0.68, 0.20, za), 0.016, "dark_steel", 5)
        rod("body", (sx * 0.28, 0.18, za - 0.25), (sx * 0.68, 0.20, za), 0.016, "dark_steel", 5)
        rod("body", (sx * 0.62, 0.30, zb), (sx * 0.62, 0.52, zb), 0.02, "steel", 5)
        damper((sx * 0.60, 0.22, zb + 0.04), (sx * 0.58, 0.52, zb + 0.02))
        coil_spring(sx * 0.52, 0.22, 0.46, zb - 0.08, 0.07)
    box("body", (-0.42, 0.20, zb - 0.30), (0.42, 0.26, zb + 0.30), "dark_steel", skip=("y+",))
    box("body", (-0.32, 0.19, zt + 0.35), (0.32, 0.27, zt + 1.00), "black", skip=("y+",))
    silencer((-0.40, 0.18, zt + 0.55), 0.075, 0.5)


def details_delta(v, B):
    """Lancia Delta HF Integrale 16V in rally trim: shield grille, wide lamps, the power-bulge bonnet, flared arches, roof spoiler, roll cage."""
    nose_delta(v, B)
    bonnet_delta(v, B)
    flanks_delta(v, B)
    roof_delta(v, B)
    tail_delta(v, B)
    under_delta(v, B)
    # Roll cage: main hoop, front hoops up the screen pillars, roof and door bars, rear stays
    cage = "steel"
    zm = -0.58
    for sx in (1, -1):
        rod("body", (sx * 0.70, 0.30, zm), (sx * 0.70, 1.20, zm), 0.022, cage, 6)
        rod("body", (sx * 0.70, 0.40, 0.46), (sx * 0.62, 1.24, -0.02), 0.022, cage, 6)
        rod("body", (sx * 0.62, 1.24, -0.02), (sx * 0.70, 1.20, zm), 0.022, cage, 6)
        rod("body", (sx * 0.72, 0.50, 0.38), (sx * 0.72, 0.84, -0.50), 0.020, cage, 6)
        rod("body", (sx * 0.72, 0.84, 0.38), (sx * 0.72, 0.50, -0.50), 0.020, cage, 6)
        rod("body", (sx * 0.70, 1.20, zm), (sx * 0.64, 0.32, -1.35), 0.022, cage, 6)
    rod("body", (-0.70, 1.20, zm), (0.70, 1.20, zm), 0.022, cage, 6)
    rod("body", (-0.62, 1.24, -0.02), (0.62, 1.24, -0.02), 0.022, cage, 6)
    rod("body", (-0.70, 0.84, zm), (0.70, 0.60, zm), 0.018, cage, 6)
    rod("body", (0.70, 0.84, zm), (-0.70, 0.60, zm), 0.018, cage, 6)


def delta_entry():
    return dict(
        id="rally_car", build=car, details=details_delta, art=art_delta, interior_fn=interior_delta, mirrors_fn=mirrors_190e, brake_fn=brake_delta,
        polar_wall=True, atlas=ATLAS2,
        name="Lancia Delta HF Integrale", name_ru="Lancia Delta HF Integrale",
        tip="2.0 l 16V turbo · 210 PS · permanent 4WD, gravel specialist", tip_ru="2,0 л 16V турбо · 210 л.с. · постоянный полный привод, король гравия",
        W=0.885, sill=0.15, R=0.31, tw=0.205, track=0.745, track_rear=0.735, axles=[1.24, -1.24], taper=0.06, taper_len=0.30, crease=0.50, arch_gap=0.09,
        round=0.05, bow=0.06, bow_rear=0.05, rake_rear=0.05, crown=0.04, deck_crown=0.03, dish=0.12,
        belt=[(1.97, 0.62), (1.30, 0.72), (0.62, 0.90), (-1.00, 0.98), (-1.78, 0.98), (-1.98, 0.94)],
        roof=[(0.62, 0.90), (0.12, 1.34), (-1.00, 1.32), (-1.78, 0.98)], tumble=0.12,
        doors=(0.50, -0.55), hatch_z=-1.00, handle_mat="black",
        seats=[(0.38, 0.35, -0.20), (-0.38, 0.35, -0.20)],
        kmh_max=260, rpm_max=7000, views=VIEWS_DELTA,
        spec=dict(mass=1230, idle=900, redline=6700, curve=[[0, 110], [1000, 150], [2000, 210], [3000, 290], [3500, 298], [4500, 285], [5750, 262], [6700, 215], [7000, 120]],
                  ratios=[3.909, 2.238, 1.520, 1.156, 0.911], reverse=3.55, final_drive=3.5, tire=0.31, cd_a=0.66, turn=5.2,
                  drive="all", share=1.0, tank=55, color=0xF0EFEA, trunk=2, litres=2.0, diesel=False, box=(1.9, 1.45), offroad=0.0,
                  cuts=[0.70, -0.78, 1.08, 1.46],
                  extra=dict(loose_grip=0.8, anti_lag=True)))


# ------------------------------------------------------------ motorbike ----
HEAD = (0.0, 0.98, 0.50)
RAKE = 71.0       # the steering axis, in degrees from the horizontal measured as the renderer tilts it


def tube(part, secs, mat="paint", chamfer=0.4, caps=True):
    """A tapered tube lofted through sections of (z, half width, bottom, top), the corners cut off: tank, seat, tail, mudguards."""
    def ring(z, hw, y0, y1):
        c = chamfer * min(hw, (y1 - y0) / 2)
        return [V(-hw + c, y0, z), V(hw - c, y0, z), V(hw, y0 + c, z), V(hw, y1 - c, z), V(hw - c, y1, z), V(-hw + c, y1, z), V(-hw, y1 - c, z), V(-hw, y0 + c, z)]

    rings = [ring(*s) for s in secs]
    for ra, rb, sa, sb in zip(rings, rings[1:], secs, secs[1:]):
        ym = (sa[2] + sa[3] + sb[2] + sb[3]) / 4
        for i in range(8):
            j = (i + 1) % 8
            face(part, [ra[i], ra[j], rb[j], rb[i]], mat, lambda c, ym=ym: V(c[0], c[1] - ym, 0))
    if caps:
        for p, sgn in ((rings[0], -1), (rings[-1], 1)):
            for quad in ((p[7], p[0], p[1], p[2]), (p[7], p[2], p[3], p[6]), (p[6], p[3], p[4], p[5])):
                face(part, list(quad), mat, (0, 0, sgn))


TANK = [(0.56, 0.07), (0.44, 0.125), (0.22, 0.16), (0.02, 0.15), (-0.10, 0.12)]


def tank_hw(z):
    """Half width of the tank at z, between the sections it was lofted through."""
    for (za, wa), (zb, wb) in zip(TANK, TANK[1:]):
        if zb <= z <= za:
            return wb + (wa - wb) * (z - zb) / (za - zb)
    return TANK[-1][1]


def to_steering(q):
    """The steering head's own frame: the renderer turns the part about the axis along which it is tilted."""
    d = np.array(q, float) - np.array(HEAD)
    t = math.radians(RAKE)
    return V(d[0], d[1] * math.cos(t) + d[2] * math.sin(t), -d[1] * math.sin(t) + d[2] * math.cos(t))


def art_bike(v):
    A = {}
    A["plate"] = plate("MB 750", w=40, h=13)
    A["honda"] = text_panel("HONDA", 16, (236, 236, 232, 255))
    A["cb"] = text_panel("CB750", 12, (236, 236, 232, 255))
    for name, col in (("bike_seat", (30, 30, 33, 255)), ("bike_gold", (196, 152, 52, 255))):
        swatch(name, col)
    v["_A"] = A


def single_beam(x, yl, z0, low=8.0, high=18.0):
    """One headlamp beam on the centre line, as beams() draws for a pair."""
    uv = [P_BEAM.uv(0.47, 0), P_BEAM.uv(0.53, 0), P_BEAM.uv(1, 1), P_BEAM.uv(0, 1)]
    for part, length, spread, drop in (("beam_low", low, 1.2, yl - 0.09), ("beam_high", high, 2.0, yl - 0.24)):
        Q(part, [V(x - 0.07, yl, z0), V(x + 0.07, yl, z0), V(x + spread, yl - drop, z0 + length), V(x - spread, yl - drop, z0 + length)], uv, (0, 1, 0))
        Q(part, [V(x, yl - 0.05, z0), V(x, yl + 0.05, z0), V(x, yl - drop + 0.9, z0 + length), V(x, yl - drop - 0.2, z0 + length)], uv, (1, 0, 0))


def build_bike(v):
    R, zf, zr = v["R"], v["axles"][0], v["axles"][1]
    A = v["_A"]
    # Wheels: a slim one in front, a fatter one behind; the anchors are in pairs so that both faces show spokes
    build_wheel("wheel", R, 0.11, v["wheel"], dish=0.10, rr=R * 0.62)
    build_wheel("wheel_bare", R, 0.11, v["wheel"], tyre=False, dish=0.10, rr=R * 0.62)
    build_wheel("tyre", R, 0.11, v["wheel"], rim=False, dish=0.10, rr=R * 0.62)
    build_wheel("wheel_rear", R, 0.145, v["wheel"], dish=0.10, rr=R * 0.62)
    cyl("brake", (-0.02, 0, 0), 0, R * 0.52, 0.03, 14, "steel")
    cyl("brake", (0.02, 0, 0), 0, R * 0.2, 0.08, 10, "dark_steel")
    ANCH["wheels"] = [(0.001, R, zf), (-0.001, R, zf), (0.001, R, zr), (-0.001, R, zr)]
    ANCH["wheel_radius"] = R
    ANCH["kmh_max"] = 200.0
    ANCH["rpm_max"] = 10000.0

    # Tank, seat, tail, side covers
    tube("body", [(0.56, 0.07, 0.86, 0.945), (0.44, 0.125, 0.80, 0.985), (0.22, 0.16, 0.775, 1.00), (0.02, 0.15, 0.775, 0.975), (-0.10, 0.12, 0.78, 0.94)])
    tube("body", [(-0.06, 0.125, 0.775, 0.835), (-0.30, 0.165, 0.755, 0.84), (-0.62, 0.155, 0.775, 0.855), (-0.80, 0.105, 0.80, 0.86)], "bike_seat", 0.3)
    tube("body", [(-0.60, 0.115, 0.72, 0.80), (-0.82, 0.095, 0.72, 0.83), (-1.00, 0.070, 0.70, 0.80)], "paint")
    for sx in (1, -1):
        box("body", (min(sx * 0.115, sx * 0.17), 0.52, -0.52), (max(sx * 0.115, sx * 0.17), 0.76, -0.10), "paint")
        # The name on each side of the tank
        z0, z1, y0, y1 = 0.40, 0.06, 0.870, 0.930
        n = 10
        for i in range(n):
            za, zb = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
            ua, ub = (i / n, (i + 1) / n) if sx > 0 else (1 - i / n, 1 - (i + 1) / n)
            xa, xb = sx * (tank_hw(za) + 0.004), sx * (tank_hw(zb) + 0.004)
            Q("body", [V(xa, y0, za), V(xb, y0, zb), V(xb, y1, zb), V(xa, y1, za)],
              [A["honda"].uv(ua, 0), A["honda"].uv(ub, 0), A["honda"].uv(ub, 1), A["honda"].uv(ua, 1)], (sx, 0, 0))
        c = A["cb"].corners()
        Q("body", [V(sx * 0.17, 0.60, -0.14), V(sx * 0.17, 0.60, -0.40), V(sx * 0.17, 0.68, -0.40), V(sx * 0.17, 0.68, -0.14)], c if sx > 0 else [c[1], c[0], c[3], c[2]], (sx, 0, 0))

    # The engine: crankcase, four cylinders under a finned head, cam cover, carburettors
    box("body", (-0.19, 0.22, -0.24), (0.19, 0.42, 0.22), "alu")
    box("body", (-0.20, 0.42, 0.00), (0.20, 0.60, 0.22), "dark_steel")
    for k in range(6):
        y = 0.43 + k * 0.028
        box("body", (-0.205, y, -0.005), (0.205, y + 0.012, 0.225), "black")
    box("body", (-0.20, 0.60, 0.01), (0.20, 0.70, 0.20), "dark_steel")
    box("body", (-0.19, 0.70, 0.03), (0.19, 0.735, 0.18), "alu")
    box("body", (-0.15, 0.52, -0.16), (0.15, 0.72, -0.02), "black")
    box("body", (-0.14, 0.30, -0.28), (0.14, 0.46, -0.20), "dark_steel")
    # Frame: cradle round the engine, spine under the tank, the rear loop
    for sx in (1, -1):
        x = sx * 0.095
        rod("body", (x, 0.97, 0.50), (x, 0.80, -0.38), 0.018, "black", 6)
        rod("body", (x, 0.95, 0.48), (x, 0.32, 0.36), 0.018, "black", 6)
        rod("body", (x, 0.32, 0.36), (x, 0.26, -0.36), 0.018, "black", 6)
        rod("body", (x, 0.26, -0.36), (x, 0.42, -0.42), 0.018, "black", 6)
        rod("body", (x, 0.80, -0.38), (x, 0.80, -0.92), 0.016, "black", 6)
        rod("body", (x, 0.42, -0.42), (x, 0.74, -0.58), 0.016, "black", 6)
        # Swing arm, shock absorber with its spring, foot rests
        rod("body", (sx * 0.115, 0.40, -0.40), (sx * 0.115, R, zr), 0.024, "alu", 6)
        rod("body", (sx * 0.16, 0.74, -0.46), (sx * 0.15, 0.36, -0.66), 0.012, "chrome", 6)
        rod("body", (sx * 0.159, 0.70, -0.475), (sx * 0.154, 0.50, -0.58), 0.026, "black", 8)
        rod("body", (sx * 0.12, 0.36, -0.12), (sx * 0.26, 0.36, -0.12), 0.012, "steel", 6)
        rod("body", (sx * 0.12, 0.40, -0.58), (sx * 0.24, 0.40, -0.58), 0.010, "steel", 6)
        box("body", (min(sx * 0.26, sx * 0.31), 0.345, -0.15), (max(sx * 0.26, sx * 0.31), 0.375, -0.09), "rubber")
    # Final drive: a chain on the left, the sprocket on the wheel
    cyl("body", (0.12, R, zr), 0, 0.085, 0.012, 14, "dark_steel")
    cyl("body", (0.12, 0.34, -0.26), 0, 0.035, 0.012, 10, "dark_steel")
    rod("body", (0.12, R + 0.085, zr), (0.12, 0.375, -0.26), 0.007, "black", 5)
    rod("body", (0.12, R - 0.085, zr), (0.12, 0.305, -0.26), 0.007, "black", 5)
    # Rear mudguard, number plate, grab rail, side stand
    tube("body", [(-0.58, 0.075, 0.655, 0.67), (-0.78, 0.075, 0.665, 0.68), (-0.92, 0.075, 0.60, 0.615), (-1.00, 0.07, 0.52, 0.535)], "black", 0.2, False)
    zquad("body", -0.10, 0.10, 0.49, 0.58, -1.012, A["plate"], -1)
    rod("body", (0.14, 0.835, -0.30), (0.14, 0.86, -0.80), 0.010, "chrome", 5)
    rod("body", (-0.14, 0.835, -0.30), (-0.14, 0.86, -0.80), 0.010, "chrome", 5)
    rod("body", (0.14, 0.86, -0.80), (-0.14, 0.86, -0.80), 0.010, "chrome", 5)
    rod("body", (0.10, 0.36, -0.10), (0.30, 0.06, -0.14), 0.010, "steel", 5)

    # Four pipes into a silencer on the right
    for i, x in enumerate((-0.15, -0.05, 0.05, 0.15)):
        rod("body", (x, 0.60, 0.205), (x, 0.50, 0.26), 0.016, "chrome", 6)
        rod("body", (x, 0.50, 0.26), (-0.17 + i * 0.01, 0.26, 0.20), 0.016, "chrome", 6)
    rod("body", (-0.17, 0.26, 0.20), (-0.20, 0.26, 0.10), 0.030, "chrome", 8)
    exhaust_pipe(v, -0.98, x=-0.20, y=0.265, r=0.045)

    # Lamps: head, indicators, tail
    cyl("body", (0.0, 0.93, 0.635), 2, 0.095, 0.14, 14, "black", caps=False)
    zquad("body", -0.08, 0.08, 0.85, 1.01, 0.706, P_ROUND_WHITE, 1)
    for name, col in OVERLAYS["head"]:
        zquad(name, -0.08, 0.08, 0.85, 1.01, 0.710, RGLOW[col], 1)
    single_beam(0.0, 0.93, 0.72)
    for sx in (1, -1):
        rod("body", (sx * 0.19, 1.04, 0.45), (sx * 0.23, 0.92, 0.60), 0.007, "black", 5)
        lamp("ind", 0.20, 0.26, 0.885, 0.945, 0.605, P_ROUND_AMBER, 1, round_=True, sides=(sx,))
        rod("body", (sx * 0.08, 0.76, -0.98), (sx * 0.14, 0.74, -1.00), 0.007, "black", 5)
        lamp("ind", 0.13, 0.18, 0.715, 0.765, -1.004, P_ROUND_AMBER, -1, round_=True, sides=(sx,))
    lamp("brake", 0.0, 0.05, 0.70, 0.76, -1.008, P_ROUND_RED, -1, round_=True)
    lamp("rev", 0.0, 0.0, 0.0, 0.0, -1.0, P_ROUND_WHITE, -1, round_=True, sides=())

    # Mirrors on stalks above the bars
    for sx, name in ((1, "mirror_l"), (-1, "mirror_r")):
        rod(name, (sx * 0.30, 1.06, 0.44), (sx * 0.37, 1.14, 0.40), 0.007, "black", 5)
        box(name, (min(sx * 0.33, sx * 0.41), 1.13, 0.36), (max(sx * 0.33, sx * 0.41), 1.19, 0.41), "black", skip=("z-",))
        xa, xb = sx * 0.405, sx * 0.335
        Q(name + "_glass", [V(xa, 1.137, 0.357), V(xb, 1.137, 0.357), V(xb, 1.183, 0.357), V(xa, 1.183, 0.357)],
          [P_MIRROR.uv(0, 0), P_MIRROR.uv(1, 0), P_MIRROR.uv(1, 1), P_MIRROR.uv(0, 1)], (0, 0, -1))

    # What the rider turns: bars, instruments, fork legs, front mudguard, in the steering head's own frame
    XF[0] = to_steering
    try:
        for sx in (1, -1):
            x = sx * 0.10
            rod("steering", (x, 0.98, 0.50), (x, 0.60, 0.625), 0.022, "chrome", 8)
            rod("steering", (x, 0.64, 0.62), (x, R, zf), 0.028, "alu", 8)
            box("steering", (min(sx * 0.07, sx * 0.13), R - 0.035, zf - 0.035), (max(sx * 0.07, sx * 0.13), R + 0.035, zf + 0.035), "dark_steel")
            rod("steering", (sx * 0.02, 1.00, 0.48), (sx * 0.15, 1.06, 0.47), 0.011, "black", 6)
            rod("steering", (sx * 0.15, 1.06, 0.47), (sx * 0.34, 1.05, 0.40), 0.011, "black", 6)
            cyl("steering", (sx * 0.33, 1.05, 0.405), 0, 0.017, 0.12, 8, "rubber")
            rod("steering", (sx * 0.28, 1.05, 0.44), (sx * 0.39, 1.045, 0.53), 0.006, "black", 5)
            cyl("steering", (sx * 0.07, 1.03, 0.58), 1, 0.048, 0.06, 12, "black", cap_mat="white")
        box("steering", (-0.115, 0.955, 0.455), (0.115, 0.995, 0.545), "alu")
        sections = []
        for t in (165, 140, 115, 90, 65, 40, 22):
            sections.append((zf + 0.345 * math.cos(math.radians(t)), 0.07, R + 0.345 * math.sin(math.radians(t)) - 0.006, R + 0.345 * math.sin(math.radians(t)) + 0.006))
        tube("steering", sections, "chrome", 0.2, False)
    finally:
        XF[0] = None
    ANCH["steering"] = HEAD
    ANCH["steering_tilt"] = RAKE
    return None


def bike_entry():
    return dict(
        id="motorbike", build=build_bike, art=art_bike,
        name="Honda CB750", name_ru="Honda CB750",
        tip="0.75 l inline four · 73 PS · 5-speed, leans into corners; rider and pillion", tip_ru="0,75 л рядная «четвёрка» · 73 л.с. · 5 передач, наклоняется в поворотах; водитель и пассажир",
        W=0.2, sill=0.2, R=0.31, tw=0.12, track=0.04, axles=[0.73, -0.73], roof=[(0.6, 1.0), (0.5, 1.2), (-0.5, 1.2), (-0.6, 1.0)],
        seats=[(0.0, 0.84, -0.10), (0.0, 0.855, -0.66)],
        wheel=("spokes", (206, 208, 214), 5), kmh_max=200, rpm_max=10000,
        spec=dict(mass=250, idle=1100, redline=9000, curve=[[0, 35], [1200, 48], [3000, 58], [5000, 63], [7000, 64], [8500, 58], [9000, 50], [9800, 25]],
                  ratios=[2.55, 1.82, 1.42, 1.15, 0.95], reverse=2.6, final_drive=5.7, tire=0.31, cd_a=0.42, turn=2.8,
                  drive="rear", share=0.65, tank=18, color=0xB81C20, trunk=1, litres=0.75, diesel=False, tough=0.6, box=(0.8, 1.25),
                  nose=1.10, half_width=0.42,
                  extra=dict(bike=True, roll_pivot=0.5, headroom=2.4)))
