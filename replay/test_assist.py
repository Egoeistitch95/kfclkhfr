import argparse
import tempfile
import unittest
from pathlib import Path

import numpy as np
from assist import Box, Model, color_boxes, run, step
from PIL import Image


class ReplayTest(unittest.TestCase):
    def test_color(self):
        image = Image.new("RGB", (5, 3))
        image.putpixel((0, 0), (255, 0, 6))
        image.putpixel((1, 0), (255, 2, 0))
        image.putpixel((4, 2), (255, 0, 0))
        self.assertEqual(
            color_boxes(image, "ff0000", (5, 0.1, 0.1), 2), [Box(0, 0, 2, 1)]
        )

    def test_modes(self):
        target = (Box(8, 8, 12, 12),)

        def move(p, d, mode, enabled=True, boxes=target):
            return step(p, d, boxes, (30, 30), mode, enabled, 10, 1, 0.25, 2)

        self.assertEqual(move((7, 10), (2, 0), "stop"), (9, 10))
        self.assertEqual(move((9, 10), (4, 0), "stop"), (9, 10))
        self.assertEqual(move((9, 10), (4, 0), "stop", False), (13, 10))
        self.assertEqual(move((2, 10), (4, 0), "slow"), (4.2, 10))
        self.assertEqual(move((2, 10), (4, 0), "snap"), (8, 10))
        self.assertEqual(move((8, 10), (1, 0), "snap"), (9, 10))
        self.assertEqual(move((8, 10), (-2, 0), "snap"), (6, 10))
        self.assertEqual(move((8, 10), (2, 0), "snap", boxes=[]), (10, 10))

    def test_trace(self):
        flags = {
            "clip": Path(__file__).parent / "example/clip.json",
            "classes": 1,
            "class_id": 0,
            "confidence": 0.5,
            "color": "ff0080",
            "tolerance": [8, 0.2, 0.2],
            "min_area": 4,
            "mode": "stop",
            "radius": 12,
            "dead_zone": 1,
            "min_gain": 0.25,
            "snap_cap": 2,
        }
        trace = list(run(argparse.Namespace(detector="color", **flags)))
        self.assertEqual([r["crosshair"][0] for r in trace], [16, 20, 24, 24, 24, 32])
        self.assertEqual([r["frame"] for r in trace if r["trigger_marker"]], [2])

    def test_model_and_confirmation(self):
        # A fixed-output graph tests decoding and geometry, not detector quality.
        import onnx
        from onnx import TensorProto as T
        from onnx import helper as H
        from onnx import numpy_helper

        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "fixture.onnx"
            boxes = np.array(
                [[[28, 28], [32, 32], [8, 8], [8, 8], [0.9, 0.7]]], dtype=np.float32
            )
            graph = H.make_graph(
                [
                    H.make_node(
                        "Constant", [], ["out"], value=numpy_helper.from_array(boxes)
                    )
                ],
                "fixture",
                [H.make_tensor_value_info("in", T.FLOAT, [1, 3, 64, 64])],
                [H.make_tensor_value_info("out", T.FLOAT, [1, 5, 2])],
            )
            onnx.save(
                H.make_model(
                    graph, ir_version=8, opset_imports=[H.make_opsetid("", 13)]
                ),
                path,
            )
            model = Model(path, 1, 0, 0.5, "raw", None)
            detected = model.detect(Image.new("RGB", (64, 32)))
            self.assertEqual(len(detected), 1)
            self.assertEqual(detected[0].center, (28, 16))
            flags = {
                "clip": Path(__file__).parent / "example/clip.json",
                "classes": 1,
                "class_id": 0,
                "confidence": 0.5,
                "tolerance": [8, 0.2, 0.2],
                "min_area": 4,
                "mode": "stop",
                "radius": 12,
                "dead_zone": 1,
                "min_gain": 0.25,
                "snap_cap": 2,
                "model": path,
                "layout": "raw",
                "size": None,
            }
            for detector, color, count in [
                ("model", "00ffff", 1),
                ("both", "00ffff", 0),
                ("both", "ff0080", 1),
            ]:
                rows = list(
                    run(argparse.Namespace(detector=detector, color=color, **flags))
                )
                self.assertTrue(all(r["candidates"] == count for r in rows))


if __name__ == "__main__":
    unittest.main()
