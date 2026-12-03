#!/usr/bin/env python3
"""
A rally stage built by a command, like the race tracks: stand where the middle of the site should be and run

    /function golfgti:rally_stage     Pine Ridge, a gravel stage over a wooded hill

Where the circuits are flat, wide and paved, this is none of those: a seven-block gravel road that climbs a ridge by
three hairpins, runs along the top over a jump, comes down through the trees and crosses a ford before the finish.
It is one lap from the start arch round to the start arch, timed by the same blocks as the circuits.

The hill is made for the cars. A block-high step taken at speed throws a car (CarPhysics.vault), so the road never
rises by more than half a block at a time, and never sooner than four blocks after the last rise: slabs laid on the
gravel. A car reads the ground half a block under its feet, so on a slab it still finds the gravel underneath and
the whole road is loose going. Downhill the road may drop as it likes, which is what the jump is.

The ground beside the road is at the road's own height and falls away or rises to the hill's own shape further out.

Run from the repository root: python3 tools/gen_rally.py   (needs numpy and Pillow; reads gen_tracks.py)
"""
import math
import os
import random

import numpy as np
from PIL import Image

import gen_tracks
from gen_tracks import LINE, SECTOR, STEP, TILE, Site, trace

HW = 3.5            # half the width of the road
SHOULDER = 2.0      # coarse dirt beside it, at the road's height
BLEND = 16.0        # over this distance the ground goes from the road's height to the hill's
RISE = 4.0          # blocks of road between one half-block rise and the next
FORD_HALF = 11      # how far the stream reaches to either side of the road

GRAVEL = "minecraft:gravel"
SLAB = "minecraft:andesite_slab[type=bottom]"
WET_SLAB = "minecraft:andesite_slab[type=bottom,waterlogged=true]"
DIRT = "minecraft:dirt"
COARSE = "minecraft:coarse_dirt"
GRASS = "minecraft:grass_block"
STONE = "minecraft:stone"
WATER = "minecraft:water"
HAY = "minecraft:hay_block"
LOG = "minecraft:spruce_log"
LEAVES = "minecraft:spruce_leaves[persistent=true]"
WHITE = "minecraft:white_concrete"
RED = "minecraft:red_concrete"
PAVING = "minecraft:light_gray_concrete"

# The stage, driven clockwise from the start arch, heading west. A fourth entry names a corner; a fifth is what the
# road does there: ("climb", blocks) or ("fall", blocks) spread over the segment, "jump", "ford".
PINE_RIDGE = [
    ("s", 60, None, None),
    ("r", 34, 55, "FOREST"),
    ("s", 30, None, "ford"),
    ("l", 26, 50, None),
    ("s", 24, None, None),
    ("r", 22, 85, "QUARRY"),
    ("s", None, None, ("climb", 1.5)),
    ("r", 10, 172, "HAIRPIN 1", ("climb", 1.5)),
    ("s", 44, None, ("climb", 1.5)),
    ("l", 10, 172, "HAIRPIN 2", ("climb", 1.5)),
    ("s", 44, None, ("climb", 1.5)),
    ("r", 10, 172, "HAIRPIN 3", ("climb", 1.0)),
    ("s", 44, None, ("climb", 0.5)),
    ("l", 14, 82, "SUMMIT"),
    ("s", 76, None, "jump"),
    ("r", 38, 70, "RIDGE", ("fall", 2.0)),
    ("l", 24, 40, "ESSES", ("fall", 1.0)),
    ("s", 14, None, None),
    ("r", 24, 40, None, ("fall", 1.0)),
    ("s", None, None, ("fall", 2.0)),
    ("r", 26, 60, "LARCHES", ("fall", 1.5)),
    ("s", 30, None, None),
    ("r", 24, 50, "LAST"),
    ("s", 56, None, None),
]


def lengths(segments, solved):
    """The length of every segment, with the solved straights filled in in the order they come."""
    free = iter(solved.values())
    out = []
    for seg in segments:
        if seg[0] == "s":
            out.append(seg[1] if seg[1] is not None else next(free))
        else:
            out.append(math.radians(seg[2]) * seg[1])
    return out


class Stage(Site):
    def __init__(self, name, title, segments, trees, seed):
        self.name, self.title = name, title
        self.world = {}
        self.segments = segments
        samples, self.names, self.solved = trace([s[:4] if s[0] != "s" else s[:2] for s in segments])
        lo, hi = samples[:, :2].min(0), samples[:, :2].max(0)
        margin = 40
        self.nx = int(math.ceil((hi[0] - lo[0] + 2 * margin) / TILE)) * TILE
        self.nz = int(math.ceil((hi[1] - lo[1] + 2 * margin) / TILE)) * TILE
        self.hx, self.hz = self.nx // 2, self.nz // 2
        shift = -(lo + hi) / 2
        shift[1] = round(shift[1]) + 0.5
        shift[0] = round(shift[0])
        self.X, self.Z = samples[:, 0] + shift[0], samples[:, 1] + shift[1]
        self.TH, self.K = samples[:, 2], samples[:, 3]
        self.n = len(samples)
        self.length = self.n * STEP
        self.rng = random.Random(seed)
        self.reserved = set()
        self.arrival = "You are beside the start arch; the line under it times the stage."
        self.raster()
        self.profile()
        self.ground()
        self.road()
        self.timing()
        self.furniture()
        self.trees(trees)
        i = self.n - int(14 / STEP)
        self.spawn = self.at(i, 9)

    # ------------------------------------------------------------ heights
    def profile(self):
        """The road's height at every sample, in half blocks: what the segments ask for, made into steps the cars can take."""
        bounds = np.concatenate([[0.0], np.cumsum(lengths(self.segments, self.solved))])
        s = np.arange(self.n) * STEP
        h = np.zeros(self.n)
        level = 0.0
        self.ford, self.jump = None, None
        for k, seg in enumerate(self.segments):
            what = seg[4] if len(seg) > 4 else seg[3] if seg[0] == "s" else None
            a, b = bounds[k], bounds[k + 1]
            inside = (s >= a) & (s < b)
            t = (s[inside] - a) / max(1e-6, b - a)
            if isinstance(what, tuple):
                change = what[1] if what[0] == "climb" else -what[1]
                # No steeper than the cars can take, whatever the segment asks for
                if what[0] == "climb":
                    change = min(change, (b - a) / RISE * 0.5)
                h[inside] = level + change * t
                level += change
                continue
            h[inside] = level
            if what == "jump":
                # A ramp of a block, then nothing under the wheels: the road beyond lies a block and a half lower
                lip = a + (b - a) * 0.45
                ramp = (s >= lip - 2 * RISE) & (s < lip)
                h[ramp] = level + 1.0 * (s[ramp] - (lip - 2 * RISE)) / (2 * RISE)
                after = (s >= lip) & (s < b)
                h[after] = level - 1.5
                level -= 1.5
                self.jump = lip
            elif what == "ford":
                mid = (a + b) / 2
                self.ford = (mid - 5, mid + 5)
        assert abs(level) < 1e-6, "the stage must come back down to where it started (it ends %.1f up)" % level
        h2 = np.round(h * 2).astype(int)
        if self.ford:
            lo, hi = self.ford
            h2[(s >= lo - RISE) & (s < hi + RISE)] -= 1
            h2[(s >= lo) & (s < hi)] -= 1
        # Going up, one half block at a time and four blocks of road between them
        last = -1e9
        for i in range(1, self.n):
            if h2[i] > h2[i - 1]:
                if h2[i] - h2[i - 1] > 1 or s[i] - last < RISE - 1e-6:
                    h2[i] = h2[i - 1] if s[i] - last < RISE - 1e-6 else h2[i - 1] + 1
                if h2[i] > h2[i - 1]:
                    last = s[i]
        assert h2[-1] == h2[0] == 0
        self.h2 = h2
        self.top = int(h2.max()) // 2

    def hill(self, gx, gz):
        """The shape of the hill away from the road, in blocks."""
        x, z = gx - self.hx, gz - self.hz
        return 2.2 + 1.8 * np.sin(x / 31.0 + 1.0) * np.cos(z / 23.0) + 1.4 * np.sin((x + z) / 47.0) + 0.9 * np.cos((x - 2 * z) / 19.0)

    def ground(self):
        """How high the ground stands in every column, in blocks, and which columns are the stream."""
        gx, gz = np.meshgrid(np.arange(self.nx), np.arange(self.nz), indexing="ij")
        near = self.h2[self.idx] // 2
        hill = np.clip(self.hill(gx, gz), 0, None)
        # The hill carries the road: under and beside it the ground is the road's, further out the hill's own, and a
        # hill that stands higher than the road is cut back so that the road is not walled in
        w = np.clip((self.dist - (HW + SHOULDER)) / BLEND, 0, 1)
        w = w * w * (3 - 2 * w)
        self.T = np.round((1 - w) * near + w * hill).astype(int)
        s = self.idx * STEP
        self.stream = np.zeros((self.nx, self.nz), dtype=bool)
        if self.ford:
            lo, hi = self.ford
            self.stream = (s >= lo) & (s < hi) & (self.dist <= FORD_HALF)
            self.T[self.stream] = -1
        # Nothing but the stream lies below the level the site is built on
        self.T[~self.stream & (self.T < 0) & (self.dist > HW)] = 0
        # Level ground beside the start for the service park
        th = self.TH[self.idx]
        right = self.right & ((self.idx > self.n - int(34 / STEP)) | (self.idx < int(6 / STEP))) & (self.dist < 26)
        self.T[right] = 0
        self.park = right & (self.dist > HW + SHOULDER + 1) & (self.dist < 22)

    def column(self, x, z, top, surface):
        if top < 0:
            # The stream bed lies below what the site is built on: stone under it, or its gravel falls into any cave
            self.world[(x, top - 1, z)] = STONE
        for y in range(min(0, top), top + 1):
            self.world[(x, y, z)] = surface if y == top else DIRT if y >= top - 3 else STONE

    def road(self):
        for gx in range(self.nx):
            for gz in range(self.nz):
                d, i = self.dist[gx, gz], self.idx[gx, gz]
                x, z = gx - self.hx, gz - self.hz
                top = int(self.T[gx, gz])
                if d <= HW:
                    h2 = int(self.h2[i])
                    top = h2 // 2
                    self.T[gx, gz] = top
                    self.column(x, z, top, GRAVEL)
                    if h2 % 2:
                        self.world[(x, top + 1, z)] = WET_SLAB if top < 0 else SLAB
                    elif top < 0:
                        self.world[(x, 0, z)] = WATER
                    self.reserved.add((x, z))
                elif self.stream[gx, gz]:
                    self.column(x, z, -1, GRAVEL if (gx * 7 + gz * 13) % 5 else "minecraft:mossy_cobblestone")
                    self.world[(x, 0, z)] = WATER
                    self.reserved.add((x, z))
                elif d <= HW + SHOULDER:
                    self.column(x, z, top, COARSE)
                    self.reserved.add((x, z))
                elif self.park[gx, gz]:
                    self.column(x, z, top, PAVING)
                    self.reserved.add((x, z))
                else:
                    self.column(x, z, top, GRASS)

    def timing(self):
        """The start line under the arch and two sector bands, each on a level stretch and four blocks deep."""
        def band(i0, block, half):
            for gx in range(self.nx):
                for gz in range(self.nz):
                    i = self.idx[gx, gz]
                    if self.dist[gx, gz] <= half and min((i - i0) % self.n, (i0 - i) % self.n) < 2 / STEP:
                        self.world[(gx - self.hx, int(self.T[gx, gz]), gz - self.hz)] = block

        def level(i0):
            """The nearest place where the road is flat and has no slab on it for six blocks."""
            for off in sorted(range(-400, 400), key=abs):
                run = self.h2[np.arange(i0 + off - int(3 / STEP), i0 + off + int(3 / STEP)) % self.n]
                if run.min() == run.max() and run[0] % 2 == 0 and run[0] >= 0:
                    return (i0 + off) % self.n
            raise AssertionError("no level road for a sector band")

        band(0, LINE, HW)
        self.sectors = [level(self.n // 3), level(2 * self.n // 3)]
        for i in self.sectors:
            band(i, SECTOR, HW)

    def furniture(self):
        # The start arch: two posts and a banner over the line
        for side in (-1, 1):
            x, z = self.at(0, side * (HW + 1.2))
            for y in range(1, 6):
                self.world[(x, y, z)] = WHITE if y % 2 else RED
            self.reserved.add((x, z))
        for k in range(-int(HW + 1), int(HW + 2)):
            x, z = self.at(0, k)
            for y in (6, 7):
                self.world[(x, y, z)] = RED if (k + y) % 2 else WHITE
        # Service tents on the paved park: a white roof on four posts
        for n in range(3):
            i = self.n - int((8 + n * 9) / STEP)
            cx, cz = self.at(i, 14)
            for dx in (-2, 2):
                for dz in (-2, 2):
                    for y in (1, 2, 3):
                        self.world[(cx + dx, y, cz + dz)] = "minecraft:oak_fence"
            for dx in range(-3, 4):
                for dz in range(-3, 4):
                    self.world[(cx + dx, 4, cz + dz)] = "minecraft:white_wool" if (n + dx // 2) % 2 else "minecraft:red_wool"
                    self.reserved.add((cx + dx, cz + dz))
        # Straw bales round the outside of the tight corners, and at the foot of the jump's landing
        for i in range(0, self.n, int(2 / STEP)):
            k = self.K[i]
            if abs(k) < 1 / 16.0:
                continue
            for off in (HW + SHOULDER + 0.6,):
                x, z = self.at(i, -off if k > 0 else off)
                gx, gz = x + self.hx, z + self.hz
                if 0 <= gx < self.nx and 0 <= gz < self.nz and (x, 0, z) in self.world and not self.stream[gx, gz]:
                    self.world[(x, int(self.T[gx, gz]) + 1, z)] = HAY + ("[axis=x]" if (i // 4) % 2 else "[axis=z]")
                    self.reserved.add((x, z))

    def trees(self, count):
        """Spruces, right up to the road's edge."""
        planted = 0
        for _ in range(count * 6):
            if planted == count:
                break
            gx, gz = self.rng.randrange(3, self.nx - 3), self.rng.randrange(3, self.nz - 3)
            x, z = gx - self.hx, gz - self.hz
            if self.dist[gx, gz] < HW + SHOULDER + 1.5 or self.stream[gx, gz] or self.park[gx, gz]:
                continue
            if any((x + a, z + b) in self.reserved for a in range(-2, 3) for b in range(-2, 3)):
                continue
            top = int(self.T[gx, gz])
            tall = self.rng.randint(5, 8)
            if top + tall + 2 >= gen_tracks.TOP - 1:
                continue
            for y in range(1, tall + 1):
                self.world[(x, top + y, z)] = LOG
            for y in range(2, tall + 2):
                r = 2 if (tall + 1 - y) % 2 == 0 and y < tall else 1 if y <= tall else 0
                for a in range(-r, r + 1):
                    for b in range(-r, r + 1):
                        if (a or b or y > tall) and abs(a) + abs(b) <= r + (1 if r == 2 else 0) and (x + a, top + y, z + b) not in self.world:
                            self.world[(x + a, top + y, z + b)] = LEAVES
            self.world[(x, top + tall + 1, z)] = LEAVES
            self.reserved.add((x, z))
            planted += 1
        self.planted = planted

    def plan(self, scale=2):
        """The stage from above: the highest block of every column, lighter the higher it stands."""
        colours = {GRAVEL: (150, 144, 138), SLAB: (166, 162, 158), WET_SLAB: (120, 150, 190), COARSE: (120, 92, 62), GRASS: (96, 142, 72), WATER: (60, 110, 200),
                   HAY: (214, 180, 40), LOG: (30, 74, 44), LEAVES: (30, 74, 44), WHITE: (236, 236, 236), RED: (200, 40, 40), PAVING: (150, 150, 150),
                   LINE: (255, 255, 255), SECTOR: (240, 150, 40)}
        tops = {}
        for (x, y, z), block in self.world.items():
            if (x, z) not in tops or y > tops[(x, z)][0]:
                tops[(x, z)] = (y, block)
        img = Image.new("RGB", (self.nx, self.nz), (96, 142, 72))
        px = img.load()
        for (x, z), (y, block) in tops.items():
            base = colours.get(block, (200, 200, 200))
            ground = int(self.T[x + self.hx, z + self.hz])
            f = 0.78 + 0.05 * max(-1, min(9, ground))
            px[x + self.hx, z + self.hz] = tuple(min(255, int(c * f)) for c in base)
        img = img.resize((self.nx * scale, self.nz * scale), Image.NEAREST)
        os.makedirs("docs", exist_ok=True)
        img.save(os.path.join("docs", "track_%s.png" % self.name))


def main():
    stage = Stage("rally_stage", "Pine Ridge rally stage", PINE_RIDGE, trees=1500, seed=11)
    stage.write()
    stage.plan()
    climbs = int((np.diff(stage.h2) > 0).sum())
    print("rally_stage: road from %d to %d blocks up, %d half-block rises, jump at %d, ford at %d-%d, sectors at %s, %d trees"
          % (stage.h2.min() // 2, stage.top, climbs, stage.jump, stage.ford[0], stage.ford[1], [int(i * STEP) for i in stage.sectors], stage.planted))


if __name__ == "__main__":
    main()
