"""Offline analysis of a virtual crosshair on recorded game frames."""

import argparse
import colorsys
import json
import math
from dataclasses import dataclass
from pathlib import Path

import numpy as np
from PIL import Image


@dataclass(frozen=True)
class Box:
    left: float
    top: float
    right: float
    bottom: float
    score: float = 1.0

    @property
    def center(self):
        return ((self.left + self.right) / 2, (self.top + self.bottom) / 2)

    def contains(self, p):
        return self.left <= p[0] < self.right and self.top <= p[1] < self.bottom

    def iou(self, other):
        w = max(0, min(self.right, other.right) - max(self.left, other.left))
        h = max(0, min(self.bottom, other.bottom) - max(self.top, other.top))

        def area(b):
            return (b.right - b.left) * (b.bottom - b.top)

        return w * h / (area(self) + area(other) - w * h)


def color_boxes(image, rgb, tolerance, min_area):
    # Hue is circular. For a near-neutral reference only brightness and saturation matter.
    h, s, v = colorsys.rgb_to_hsv(*(x / 255 for x in bytes.fromhex(rgb)))
    pixels = np.asarray(image.convert("HSV"), dtype=float) / 255
    diff = np.abs(pixels - [h, s, v])
    dh = np.minimum(diff[:, :, 0], 1 - diff[:, :, 0])
    mask = (
        ((dh <= tolerance[0] / 360) | (s < 0.05))
        & (diff[:, :, 1] <= tolerance[1])
        & (diff[:, :, 2] <= tolerance[2])
    )
    rows, cols = mask.shape
    boxes = []
    for y, x in zip(*np.nonzero(mask)):
        if not mask[y, x]:
            continue
        stack = [(x, y)]
        mask[y, x] = False
        left = right = x
        top = bottom = y
        count = 0
        while stack:
            u, v = stack.pop()
            count += 1
            left, right = min(u, left), max(u, right)
            top, bottom = min(v, top), max(v, bottom)
            for i, j in ((u - 1, v), (u + 1, v), (u, v - 1), (u, v + 1)):
                if 0 <= i < cols and 0 <= j < rows and mask[j, i]:
                    mask[j, i] = False
                    stack.append((i, j))
        if count >= min_area:
            boxes.append(Box(int(left), int(top), int(right) + 1, int(bottom) + 1))
    return boxes


class Model:
    def __init__(self, path, classes, class_id, confidence, layout, size):
        import onnxruntime as ort

        self.session = ort.InferenceSession(
            str(path), providers=["CPUExecutionProvider"]
        )
        inputs, outputs = self.session.get_inputs(), self.session.get_outputs()
        if len(inputs) != 1 or len(outputs) != 1:
            raise ValueError("Expected one image input and one raw detection output")
        item = inputs[0]
        if item.type != "tensor(float)" or len(item.shape) != 4:
            raise ValueError("Expected float32 [batch,3,H,W] input")
        batch, channels, h, w = item.shape
        if (type(batch) is int and batch != 1) or channels != 3:
            raise ValueError("Expected RGB and batch size one")
        self.h, self.w = (v if type(v) is int else size for v in (h, w))
        if not all(type(v) is int and v > 0 for v in (self.h, self.w)):
            raise ValueError("Set --size for dynamic spatial dimensions")
        self.name, self.layout = item.name, layout
        self.classes, self.class_id, self.confidence = classes, class_id, confidence

    def detect(self, image):
        w, h = image.size
        scale = min(self.w / w, self.h / h)
        rw, rh = max(1, round(w * scale)), max(1, round(h * scale))
        px, py = (self.w - rw) // 2, (self.h - rh) // 2
        canvas = Image.new("RGB", (self.w, self.h), (114, 114, 114))
        canvas.paste(
            image.convert("RGB").resize((rw, rh), Image.Resampling.BILINEAR), (px, py)
        )
        tensor = np.ascontiguousarray(
            np.asarray(canvas, dtype=np.float32).transpose(2, 0, 1)[None] / 255
        )
        (out,) = self.session.run(None, {self.name: tensor})
        boxes = []
        if self.layout == "raw":
            if out.ndim != 3 or out.shape[:2] != (1, 4 + self.classes):
                raise ValueError(f"Expected raw [1,4+classes,N], got {out.shape}")
            rows = out[0].T
        else:
            if out.ndim != 3 or out.shape[0] != 1 or out.shape[2] != 6:
                raise ValueError(f"Expected end-to-end [1,N,6], got {out.shape}")
            rows = out[0]
        for row in rows:
            if not np.isfinite(row).all():
                continue
            if self.layout == "raw":
                scores = row[4:]
                cls = scores.argmax()
                conf = scores[cls]
                cx, cy, bw, bh = row[:4]
                x1, y1, x2, y2 = cx - bw / 2, cy - bh / 2, cx + bw / 2, cy + bh / 2
            else:
                x1, y1, x2, y2, conf, cls = row
            if cls != self.class_id or not self.confidence <= conf <= 1:
                continue
            box = Box(
                max(0.0, (x1 - px) * w / rw),
                max(0.0, (y1 - py) * h / rh),
                min(w, (x2 - px) * w / rw),
                min(h, (y2 - py) * h / rh),
                float(conf),
            )
            if box.left < box.right and box.top < box.bottom:
                boxes.append(box)
        if self.layout != "raw":
            return boxes
        keep = []
        for box in sorted(boxes, key=lambda b: -b.score):
            if all(box.iou(old) <= 0.45 for old in keep):
                keep.append(box)
        return keep


def point(p, size):
    return tuple(float(np.clip(v, 0, bound - 1)) for v, bound in zip(p, size))


def step(p, delta, boxes, size, mode, enabled, radius, dead_zone, gain, cap):
    q = point((p[0] + delta[0], p[1] + delta[1]), size)
    if not enabled or not boxes:
        return q
    if mode == "stop":
        return p if any(b.contains(p) for b in boxes) else q
    target = min(boxes, key=lambda b: math.dist(q, b.center)).center
    d = math.dist(q, target)
    if mode == "slow" and d < radius:
        factor = gain + (1 - gain) * d / radius
        return point((a + (b - a) * factor for a, b in zip(p, q)), size)
    if mode == "snap" and dead_zone < d < radius and d < math.dist(p, target):
        factor = min(1.0, cap / d)
        return point((a + (b - a) * factor for a, b in zip(q, target)), size)
    return q


def run(args):
    clip = json.loads(args.clip.read_text())
    model = (
        Model(
            args.model,
            args.classes,
            args.class_id,
            args.confidence,
            args.layout,
            args.size,
        )
        if args.detector != "color"
        else None
    )
    p = tuple(clip["start"])
    contact = False
    size = None
    for i, frame in enumerate(clip["frames"]):
        with Image.open(args.clip.parent / frame["image"]) as image:
            if size is not None and image.size != size:
                raise ValueError("Replay frame size changed")
            size = image.size
            if not (0 <= p[0] < size[0] and 0 <= p[1] < size[1]):
                raise ValueError("Start outside frame")
            colors = (
                color_boxes(image, args.color, args.tolerance, args.min_area)
                if args.detector != "model"
                else []
            )
            models = model.detect(image) if model else []
        if args.detector == "both":
            boxes = [m for m in models if any(m.contains(c.center) for c in colors)]
        else:
            boxes = colors if args.detector == "color" else models
        delta = frame["delta"]
        if len(delta) != 2 or not all(math.isfinite(v) for v in delta):
            raise ValueError("Expected two finite movement deltas")
        p = step(
            p,
            delta,
            boxes,
            size,
            args.mode,
            frame.get("assist", True),
            args.radius,
            args.dead_zone,
            args.min_gain,
            args.snap_cap,
        )
        hit = any(b.contains(p) for b in boxes)
        yield {
            "frame": i,
            "candidates": len(boxes),
            "crosshair": p,
            "contact": hit,
            "trigger_marker": hit and not contact,
        }
        contact = hit


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("clip", type=Path)
    parser.add_argument(
        "--mode", choices=["manual", "stop", "slow", "snap"], default="manual"
    )
    parser.add_argument(
        "--detector", choices=["color", "model", "both"], default="color"
    )
    parser.add_argument("--color", default="ff0080", help="six hex digits")
    parser.add_argument(
        "--tolerance",
        nargs=3,
        type=float,
        default=[8, 0.2, 0.2],
        metavar=("DEGREES", "SAT", "VALUE"),
    )
    parser.add_argument("--min-area", type=int, default=4)
    parser.add_argument("--model", type=Path)
    parser.add_argument("--layout", choices=["raw", "xyxy"], default="raw")
    parser.add_argument("--size", type=int, help="side length for dynamic input axes")
    parser.add_argument("--classes", type=int, default=1)
    parser.add_argument("--class-id", type=int, default=0)
    parser.add_argument("--confidence", type=float, default=0.5)
    parser.add_argument("--radius", type=float, default=12)
    parser.add_argument("--dead-zone", type=float, default=1)
    parser.add_argument("--min-gain", type=float, default=0.25)
    parser.add_argument("--snap-cap", type=float, default=2)
    args = parser.parse_args()
    if args.detector != "color" and not args.model:
        parser.error("model and both require --model")
    if not (
        0 <= args.class_id < args.classes
        and 0 <= args.confidence <= 1
        and 0 <= args.dead_zone < args.radius
        and 0 <= args.min_gain <= 1
        and 0 <= args.snap_cap < math.inf
    ):
        parser.error("invalid class, confidence, radius, gain or cap")
    if not (
        len(args.color) == 6
        and all(c in "0123456789abcdefABCDEF" for c in args.color)
        and args.min_area > 0
        and all(0 <= t <= maximum for t, maximum in zip(args.tolerance, [180, 1, 1]))
    ):
        parser.error("invalid color, area or tolerance")
    for record in run(args):
        print(json.dumps(record))


if __name__ == "__main__":
    main()
