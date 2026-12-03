# Try the three policies on the same recorded input

This is an independent reference implementation for evaluating a game feature, not code extracted from either project. It reads screen **images** and recorded manual deltas and writes a virtual crosshair and event markers to stdout. It does not read the live desktop, install a driver, suppress physical motion, or send input to a game. There is no target application in the destination repository to integrate it with. All coordinates are in the original game's frame pixels, not desktop or model pixels.

From the repository root, using Python 3.10+:

```sh
python -m venv .venv
# Activate .venv with your shell's standard activation command, then:
python -m pip install -r replay/requirements.txt
python replay/assist.py replay/example/clip.json --mode stop
python replay/assist.py replay/example/clip.json --mode slow
python replay/assist.py replay/example/clip.json --mode snap
python replay/assist.py replay/example/clip.json --mode manual
```

The included 64 × 32 screen image is deliberately unambiguous: one magenta marker, no HUD. With stop, the virtual crosshair moves from x=12 to 16, 20, then 24. Frame 2 logs entry; the next two deltas leave it at 24. Frame 5 disables assistance and moves to 32, just outside the marker. The same movement trace is the control for all the other modes. This makes it possible to distinguish a policy change from the user moving differently.

## What each mode actually means

* **Stop on contact**: accept manual motion until the point is inside a selected-class box. Then ignore subsequent deltas while it remains inside a current box and assist is enabled. A per-frame `"assist": false` gives immediate manual escape. This is a hold on the current point, not automatic tracking of a moving box. A coarse frame step can cross a narrow box without ever landing in it.
* **Slow nearby**: use the distance from the proposed manual endpoint to the nearest box center. Outside the radius, movement is unmodified. Inside, scale the manual delta by a gain that rises linearly from the minimum at the center to one at the rim. This mode never invents motion at rest. Radius is measured from the center, not from the edge of a body box.
* **Small snap**: only add a correction if the proposed motion reduced the distance to the selected center, ended inside the radius, and remained outside the dead zone. Limit the added distance to the snap cap or the remaining distance, whichever is smaller. No drift when the user is still; no correction inside the dead zone. The cap is per replay frame, so compare clips at the same sampling rate.
* **Manual**: no assist displacement. Still produces detector and contact data, so it is a useful baseline.

`--dead-zone` suppresses only small snap corrections. It is **not** a color exclusion zone, a trigger radius, or a guarantee that the user's own motion stops. Contact is a half-open box test on the resulting crosshair. A positive `trigger_marker` is an **entry edge**, not a repeated event or a button action. Back-to-back contacts with different boxes without an intervening miss have one entry. This policy differs intentionally from both upstream programs.

## Detection contracts

Use your own recorded game frames at constant dimensions. The JSON format is shown in [the example](example/clip.json); image paths are relative to the manifest. `start` and `delta` are [x,y], positive right/down, one sample per frame. Run `--help` for all settings.

* **Color** (default): choose `--color RRGGBB` and `--tolerance H S V` (hue distance in degrees; S/V fractions). `--min-area` counts matching pixels in a four-connected component, not box area. Dark/neutral graphics and HUDs can cause false positives. Purely disconnected edges become separate candidates. A near-neutral reference ignores hue.
* **Model**: supply an ONNX detection export whose **class meaning, tensor layout and units you know**. Accepts one float32 NCHW RGB image, batch one; resize with aspect ratio preserved, pad with 114, divide by 255. Fixed sizes come from the file; use `--size` in input pixels for symbolic spatial axes. Raw layout expects `[1,4+C,N]` with center/width/height in input pixels and per-class probabilities; set the actual `--classes C`. It retains predictions whose winning class equals `--class-id`, rejects low scores, maps coordinates back out of the letterbox, and suppresses duplicates at IoU > 0.45. End-to-end layout (`--layout xyxy`) expects `[1,N,6]` with corners in input pixels, probability, class ID; it treats those rows as final. Unsupported: segmentation, pose, normalized coordinates, objectness-times-class heads, int8/fp16 inputs, and arbitrary outputs renamed “YOLO”. [Export documentation](https://docs.ultralytics.com/modes/export/) distinguishes export options; inspect the actual file, not just the model family.
* **Both**: require a retained color component's center inside a retained model box **from the same frame**. Use that model box for assistance and contact. This is corroboration, not a union or probability average. It will miss valid model detections if the game's highlight is off. Conversely, a matching HUD decoration inside a wrong box can still confirm it.

A body-only export does not identify a head. For the requested head-specific behavior, use a game model with a validated separate head class or labeled game-part boxes. Do not silently rename the upper fraction of every body box “head”. For a color-only evaluation, the marker must identify the part itself.

Example with a compatible locally supplied game detector (weights not included):
```sh
python replay/assist.py replay/example/clip.json --mode slow --detector both \
  --model /path/to/sunxds_0.5.6.onnx --layout xyxy --size 320 --classes 11 --class-id 7
```

## Evidence and limits

* The RN model [sunxds_0.5.6.onnx](https://github.com/ReksarGames/RN_AI_cpp/blob/d1657d1f741ca399a6935a5d99ac8e673b8acae7/RN_AI_cpp/models/sunxds_0.5.6.onnx) reports **YOLOv10s**, dynamic input, 11 classes, class 7 “head”, and AGPL-3.0 in its metadata. At 320 square its actual CPU output was `[1,300,6]`, **not** raw YOLOv8 format. On the example clip the model ran on each frame and returned no qualifying class-7 detections, as expected for a geometric marker. This is compatibility evidence, not accuracy evidence. The repository's MIT license for code does not establish an MIT license for this model.
* Tests use an independent constant-output ONNX fixture to check **positive** box decoding, aspect-ratio reversal, duplicate suppression and color corroboration. It is not a trained detector. Hue wraparound, noise area, all three movement policies, manual escape, no detection and entry-edge behavior are checked separately. To reproduce: `python -m pip install onnx && python -m unittest discover -s replay -v`.
* No pretrained weights are redistributed. No Windows capture, real-time performance, hardware compatibility, or usability claim is implied by the tests. This tool is for replay analysis; Python connected-component traversal is intentionally simple rather than optimized for high-resolution live frames.
