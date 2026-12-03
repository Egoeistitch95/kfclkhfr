# What to carry into your own game program

**Start by separating “what is visible?” from “how should manual input feel?”** In a game you control, the most reliable place to implement stop or slowdown is your own camera/input update, before the proposed manual delta is committed. A screen detector produces evidence; it does not own the crosshair. If you can read the game's true hit regions during development, retain them as a hidden evaluation oracle rather than feeding them to the screen-based detector. If your program only sees frames and does not own the game's input loop, you can evaluate a virtual crosshair, but you cannot promise that a real game's crosshair stops from pixel observations alone. The [replay lab](../replay/README.md) implements and tests that virtual version.

## A small contract with a clear owner for each decision

1. **Observation:** one frame ID, capture time, frame dimensions, optional crop and display scale. Keep coordinates explicit: model-input pixels → unpadded crop pixels → original frame. Apply each transformation once. Incorrect letterbox reversal can make perfect model boxes look like bad aim, especially on widescreen clips.
2. **Detector:** emit boxes, class or color label, confidence *where meaningful*, provider and frame ID. A color match isn't a probability. Keep “highest-scoring class” distinct from “nearest eligible part”. Distinguish missing inference, invalid output and a valid frame with no detections; never interpret a load failure as permission to reuse the previous target.
3. **Policy:** explicitly choose color-only, model-only or corroborated mode. The lab confirms a model part if a matching color component center lands inside it in the same frame. It never falls back silently to color if a required model is missing. For an outline floating above the part, this contract may reject every true match. Inspect labeled examples before introducing a different association rule.
4. **Manual response:** the baseline is unmodified movement. Holding a sampled point, reducing gain, and adding a bounded correction are different policies, not three sensitivity presets. A missing target returns to baseline. Prefer a user-controlled release over an inescapable stop. Treat an identity switch or a display change as a reset, not a velocity measurement.
5. **Contact:** log separate “inside now”, “just entered”, and “left” events. Do not use the slowdown radius as the contact region. In your own game, decide whether events express UI feedback, scoring, or a game action separately. Log the reason for each decision so apparent false triggers can be replayed.

## Choose the settings by the error they address

| Observed symptom | Examine first | Why not just increase sensitivity? |
|---|---|---|
| Color detector lights up the HUD | Hue units, saturation floor, component area, and color-only vs corroborated results | Gain changes manual movement, not which pixels match. |
| Crosshair stops over the torso in head mode | Model class mapping and original-frame **part** labels | Neither higher confidence nor a smaller movement step creates head localization. |
| Correction oscillates between adjacent targets | Candidate identity, overlap, and selection switching | Extra smoothing can hide switches while adding lag. The lab reselects per frame; a persistent identity would require a separate evaluation. |
| Crosshair jumps on resize or non-square recording | Crop origin, padding reversal, pixel scaling, and input units | A stable offset on every frame usually indicates a transform error, not prediction failure. |
| Stop is frustrating or cannot be escaped | Check release and target-loss behavior; compare slowdown on the same trace | A literal stop deliberately discards manual movement while contact persists. |
| Slowdown feels different across resolutions | Decide whether the response radius is pixels, target-relative size, or a fraction of viewport | The reference uses pixels; copying a pixel setting between displays changes its meaning. |
| Snap feels stronger at high frame rates | Compare added displacement per second, not just per frame | The reference's per-frame cap is simple for recorded experiments; a time-based limit is preferable for variable-rate input. |

## How to decide if the feature is actually better

Use consented gameplay recordings with **independently reviewed** part and visibility labels. Split by match/session before tuning so near-identical adjacent frames never land in training and evaluation. Include empty scenes, HUD-only colors, different themes, partial occlusion, color highlight disabled, two adjacent characters, teammates, abrupt turns, menu transitions, changing scale and temporary capture loss. A model's own auto-labels are useful proposals for review, not an unbiased evaluation set.

* First run manual, color, model and corroborated policies on identical frames; record misses, wrong-class/part selections, false contact entries per minute, and target switches. Count a long false contact as both an event and a duration. Report false entries on empty clips separately. Confidence thresholds across different exports are not necessarily calibrated to each other.
* Then hold detection fixed and compare the four movement modes on identical manual deltas. Measure first-entry time, dwell, overshoot, added displacement vs baseline, and delay to regain manual control. Report an apparent lock that never releases as a failure, not high dwell quality. Replay deltas are a controlled experiment, not a usability study: users adapt their motion to what they feel.
* Time capture, preprocessing, inference, decode, policy, and frame age **at consumption**. Separate cold start from steady state; compare slow frames as well as the median. Dropping stale observations can be better than completing every inference in order. No timing targets or scores in this report are represented as measured results.
* Only after those comparisons, try the chosen policy in a permitted game build with an obvious off switch. Log mode, provider, class mapping, resolution, settings version and reason for a positive decision. Capture only what the test needs; avoid keeping desktop images or exporting unreviewed labels by default.

**Recommended first experiment:** validate the model-only part boxes; add color corroboration and measure what valid contacts you lose for the false entries you eliminate. Evaluate slowdown next because it retains manual control. Compare hard stop and snap against it rather than assuming that more automatic correction improves precision.
