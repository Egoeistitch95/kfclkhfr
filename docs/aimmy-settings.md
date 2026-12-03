# Aimmy settings, UI, and persistence audit

**Repository:** [Babyhamsta/Aimmy](https://github.com/Babyhamsta/Aimmy)  
**Audited source revision:** [`e79b0d0846e6a8f0346871a4e629574997ca7f86`](https://github.com/Babyhamsta/Aimmy/commit/e79b0d0846e6a8f0346871a4e629574997ca7f86) (2026-11-30, “Improve aiming precision and capture timing”).  
This is a source-code audit of the Windows settings/UI and configuration design at that exact revision. Values below are code defaults before any existing local config overrides them; they are not a claim about a fresh or customized installation. The overview image is marketing context, not a specification of settings implemented in this revision.

## 1. Product/UI structure and platform

Aimmy is a Windows desktop application built with WPF and `net8.0-windows`. The project references ONNX Runtime DirectML and Vortice Direct3D/DXGI packages, alongside WPF UI libraries and Newtonsoft.Json. The audited settings surface is constructed in code-behind as reusable title/toggle/slider/dropdown/key/color controls, rather than being a single declarative settings schema. The UI is split into an Aim menu and a Settings menu; the former holds aim, prediction, trigger, FOV, and detection-overlay panels, while the latter holds model, general settings, display/capture, and theme controls. [Project target and packages](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Aimmy2.csproj#L20-L90) · [Aim panels](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L155-L615) · [Settings panels](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/SettingsMenuControl.xaml.cs#L145-L285)

The settings pages use scrollable, two-column stacks. Sections can be collapsed independently; their visibility state is held separately from operational toggles. Model class options are populated from the selected model, and the Target Class control appears only when the model has multiple classes. Image-size changes are applied asynchronously; the image-size control is hidden for static models. Prediction and sticky-lock controls are conditionally shown based on their related mode/toggle. [Menu layout and dynamic controls](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/SettingsMenuControl.xaml#L1-L30) · [Dynamic model/class controls](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/SettingsMenuControl.xaml.cs#L145-L225) · [Conditional aim controls](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/MainWindow.xaml.cs#L1022-L1125)

## 2. Default state catalog

The defaults are declared in a central static `Dictionary` of maps keyed by the visible setting names. Values are dynamically typed; the names are also the persistence keys, so spelling changes have compatibility consequences. `AimSettings` supplies typed accessors and performs selected conversions/validation. [Default maps](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/Dictionary.cs#L14-L125) · [Typed accessors](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/AimSettings.cs#L1-L85)

### 2.1 Sliders and numeric values

“UI range” is the range assigned to the corresponding slider where the setting is currently surfaced. A dash means no slider range is declared in the inspected UI; a default is not evidence of a UI control. “Unit” is only stated where the code gives one or a meaningful conversion. The source dictionary supplies defaults; code constants listed by name resolve to values shown here.

| Setting | Default | UI range / unit | Notes |
|---|---:|---|---|
| Suggested Model | empty | — | Profile metadata, not a normal slider. Saved profiles can add a suggested `.onnx` model name and optional downloadable-model annotation. |
| AI FPS Limit | 0 | 0–240 FPS, step 5 | 0 is formatted as **Unlimited**; accessor rounds and floors at zero. |
| FOV Size | 640 | 10–640, “Size” | UI calls this detection-area size; no physical unit is declared. |
| Dynamic FOV Size | 200 | 10–640, “Size” | Alternate size selected while the dynamic-FOV key is held. |
| Mouse Sensitivity (+/−) | 0.80 | 0.01–1.00, step .01 | UI tooltip: lower is faster/snappier, higher slower/smoother. Warnings appear at ≥.98 and ≤.10. |
| Mouse Jitter | 4 | 0–15, step 1 | UI exposes this as a jitter amount; no physical unit is given. |
| Sticky Aim Threshold | 50 | 0–100 px | Matching distance relative to the previous/expected target location. |
| Sticky Aim Grace | 150 | 0–500 ms | Default comes from `StickyAimSelector.DefaultGraceMilliseconds`; briefly retain a missing target. |
| Lock Strictness | 2.0 | 1.2–3.5 | Default `StickyAimSelector.DefaultMaxMatchCost`; lower means a closer position/size match. Tooltip calls 1.6 strict, 2.0 balanced, 2.6 loose. |
| Lock Rescue Confidence | 0.50 | 0.25–1.00 | Ratio/percentage of AI Minimum Confidence for retaining an existing lock; 1.0 disables rescue. Display formatter shows percent with two decimals. |
| NMS IoU Threshold | 0.55 | Not surfaced in the inspected UI; accessor clamps to .35–.75 | Internal prediction-filter setting; default comes from `PredictionFilter.DefaultNmsIou`. It is persisted with sliders. |
| Y Offset (Up/Down) | 0 | −150–150 px | Negative moves up, positive down; hidden while Y percentage adjustment is enabled. |
| Y Offset (%) | 50 | 0–100% | Relative to target-box height; shown when Y percentage adjustment is enabled. |
| X Offset (Left/Right) | 0 | −150–150 px | Negative moves left, positive right; hidden while X percentage adjustment is enabled. |
| X Offset (%) | 50 | 0–100% | Relative to target-box width; shown when X percentage adjustment is enabled. |
| EMA Smoothening | 0.5 | 0.01–1.00, step .01 | Smoothing amount is a slider sharing a key with the EMA enable toggle. |
| Kalman Lead Time | 0.10 | 0.02–0.30 seconds, step .01 | Shown for the Kalman method. |
| WiseTheFox Lead Time | 0.15 | 0.02–0.30 seconds, step .01 | Shown for the wisethef0x EMA prediction method. |
| Shalloe Lead Multiplier | 3.0 | 1–10 frames, step .5 | Shown for Shall0e’s prediction method. |
| Auto Trigger Delay | 0.1 | 0.01–1 second | Accessor converts seconds to integer milliseconds (default 100 ms). UI tooltip defines it as the minimum interval between completed single click and next click. |
| AI Minimum Confidence | 45 | 1–100% | The typed accessor converts the percentage to a 0–1 fraction (default .45). UI warns at ≥95 and ≤35. |
| AI Confidence Font Size | 20 | 1–30, “Size” | Text-size value; no physical unit declared. |
| Corner Radius | 0 | 0–100, “Radius” | 0 produces square detection-box corners. |
| Border Thickness | 1 | 0.1–10, “Thickness” | Slider tick frequency .1; keyboard/button step is 1. |
| Opacity | 1 | 0–1 | 0 is invisible, 1 solid. |

The time/percentage conversions and strictness/IoU bounds are in `AimSettings`; the remaining ranges and units above are from the control declarations. Sticky lock constants resolve to 150 ms and 2.0, and NMS IoU to .55. [Slider defaults](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/Dictionary.cs#L22-L49) · [Aim slider definitions](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L194-L420) · [Trigger/FOV/ESP slider definitions](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L428-L612) · [Model sliders](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/SettingsMenuControl.xaml.cs#L150-L225) · [Constants](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/AILogic/StickyAimSelector.cs#L8-L13) · [NMS constant](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/AILogic/PredictionFilter.cs#L8-L15)

### 2.2 Keybinds

| Setting | Default |
|---|---|
| Aim Keybind | `Right` |
| Second Aim Keybind | `LMenu` |
| Dynamic FOV Keybind | `Left` |
| Emergency Stop Keybind | `Delete` |
| Model Switch Keybind | `OemPipe` |

The UI captures a new key when a keybind control is clicked and writes the selected key into `bindingSettings`. The main key activates aim assist when held; the second is described as an alternate aim key; dynamic FOV uses a hold key; model switching is gated by its enable toggle. [Key defaults](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/Dictionary.cs#L14-L21) · [Key capture behavior](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L765-L805)

### 2.3 Toggles

These are the declared source defaults, including a few retained/legacy keys that have no active control in the inspected UI. A stored key should not be interpreted as a working UI feature unless it is wired into the current UI and runtime.

| Toggle | Default | UI / behavior in this revision |
|---|---:|---|
| Aim Assist | off | Requires a loaded model; enable is reverted with a warning if no model is loaded. |
| Sticky Aim | off | Shows its four related sliders when enabled. |
| Constant AI Tracking | off | Tracks without holding the aim key; enabling requires a model and also enables Aim Assist. |
| Predictions | off | Enables prediction; method-specific lead controls appear for selected method. |
| EMA Smoothening | off | Enables movement smoothing; separate amount slider. |
| Enable Model Switch Keybind | on | Gates model-switch hotkey. |
| Auto Trigger | off | Separate click/hold behavior plus Cursor Check, Spray Mode, and delay settings. |
| FOV | off | UI calls this the FOV overlay/detection-region display toggle. |
| Dynamic FOV | off | Switches to the alternate FOV size while its key is held. |
| Third Person Support | off | Adjusts the FOV location for third-person camera games per tooltip. |
| Masking | off | Present in default map, but no current settings control found. |
| Show Detected Player | off | Draw target boxes. |
| Cursor Check | off | Requires cursor inside selected box for click/spray conditions, per tooltip. |
| Spray Mode | off | Holds button while current detection satisfies trigger conditions, per tooltip. |
| Show FOV | on | Retained map key; current menu uses `FOV`, not this distinct key. No current control found for `Show FOV`. |
| Show AI Confidence | off | Shows confidence text/percentage on detections. |
| Show Tracers | off | Draws tracer lines; origin is configurable. |
| Collect Data While Playing | off | Saves detection screenshots for training, per tooltip. |
| Auto Label Data | off | Automatically labels collected images, per tooltip. |
| LG HUB Mouse Movement | off | Stored default, but movement backend is selected through the Mouse Movement Method dropdown. |
| Mouse Background Effect | on | Enables the UI mouse-following background effect. |
| Debug Mode | off | Shows troubleshooting information. |
| UI TopMost | off | Keeps app window above other windows. |
| StreamGuard | off | UI labels this as a screen-recording/stream visibility option and says it appears in the system tray; mechanism details are intentionally outside this settings audit. |
| X Axis Percentage Adjustment | off | Switches from pixel X offset to percentage X offset. |
| Y Axis Percentage Adjustment | off | Switches from pixel Y offset to percentage Y offset. |

`Only When Held` is commented out in both the defaults and the current control builder; it is not an active setting in this revision. [Toggle defaults](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/Dictionary.cs#L52-L81) · [Aim toggles and tooltips](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L155-L195) · [Trigger/FOV/ESP toggles](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L428-L555) · [Settings toggles](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/SettingsMenuControl.xaml.cs#L211-L280)

### 2.4 Dropdowns, colors, and other state

| State map | Defaults | UI notes |
|---|---|---|
| Dropdowns | Prediction Method: `Kalman Filter`; Detection Area Type: `Closest to Center Screen`; Aiming Boundaries Alignment: `Center`; Mouse Movement Method: `Mouse Event`; Screen Capture Method: `DirectX`; Tracer Position: `Bottom`; Movement Path: `Cubic Bezier`; Image Size: `640`; Target Class: `Best Confidence` | Movement choices: Mouse Event, SendInput, LG HUB, Razer Synapse, ddxoft. Movement paths: Cubic Bezier, Exponential, Linear, Perlin Noise. Detection prioritization: closest to center or mouse. Aim point: center, top, bottom. Prediction: Kalman Filter, Shall0e’s Prediction, wisethef0x’s EMA Prediction. Image-size choices: 640, 512, 416, 320, 256, 160. Model class dropdown adds model-provided classes and `Best Confidence`. Capture methods: DirectX and GDI+. |
| Colors | FOV `#FF8080FF`; detected player `#FF00FFFF`; theme `#FF722ED1` | Stored as ARGB strings. Color-picker changes update the in-memory state and the corresponding overlay/theme. |
| File locations | ddxoft DLL Location: empty | Separate path map; no regular settings control is declared in the inspected controls. |
| Minimize state | Every declared panel defaults expanded (`false`) | Stored independently from toggles. Keys cover Aim Assist, Aim Config, Predictions, Auto Trigger, FOV Config, ESP Config, Model Settings, Settings Menu, X/Y Percentage Adjustment, Theme Settings, and Screen Settings. |

The exact `FOV Style` dropdown offers Circle and Rectangle but is not a key in the default dropdown map; therefore this source does not provide a dictionary-level default for it. `SelectedDisplay` is added dynamically by display selection, not declared as a source default. NMS IoU is in the map but has no slider in the current UI. [Dropdown/color/file/minimize defaults](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/Dictionary.cs#L84-L125) · [Dropdown choices](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L235-L305) · [FOV and ESP controls](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L445-L615) · [Model/display choices](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/SettingsMenuControl.xaml.cs#L150-L285)

## 3. What each UI area does

### Aim and target selection

- **Aim Assist:** toggle and primary/alternate keybinds. Enabling without a loaded model is refused. The UI describes the primary key as a hold-to-activate key.
- **Constant AI Tracking:** removes the hold-key requirement; enabling it with a model also forces Aim Assist on.
- **Sticky Aim:** holds selection on an existing target rather than switching immediately; exposes matching threshold, grace period, lock strictness, and rescue-confidence controls.
- **Aim Config:** chooses pointer-input backend, movement path, target-prioritization rule, and detected-box aim alignment, then adjusts sensitivity/jitter and per-axis offsets. The percentage-mode toggles swap the visible percentage controls for pixel offsets.
- Backend choices that require a device/driver are attempted when selected. If LG HUB, Razer Synapse, or ddxoft initialization fails, the code resets the selection to Mouse Event. [Aim section code](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L155-L365)

### Prediction and trigger controls

- **Predictions:** toggle plus a method selector. Only the matching lead-time slider is shown. EMA smoothing has a separate enable toggle and amount slider.
- **Auto Trigger:** toggles Auto Trigger, Cursor Check, and Spray Mode plus a delay slider. The UI says the click behavior requires the primary aim binding and a selected target in FOV; Cursor Check further requires the cursor to be inside the selected detection box. This is a label-level summary, not a full description of input timing logic.
- **FOV Config:** FOV display, dynamic-size toggle/key, third-person adjustment, circle/rectangle style, ARGB color picker, base size, and alternate size.
- **ESP Config:** detected-target boxes, confidence text, tracers and tracer origin, box color, font size, corner radius, border thickness, and opacity.

The screenshot’s “anti-recoil” claim does not correspond to a control in the inspected current settings UI/default map. The current UI likewise describes Auto Trigger rather than exposing a separate “trigger mode” selector. [Prediction and trigger sections](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L367-L444) · [FOV and ESP sections](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs#L445-L615)

### Model, general, and screen settings

- **Model Settings:** image size, AI FPS cap, target class, confidence threshold, model-switch enable/hotkey, emergency-stop hotkey, and a performance-helper button. Image size is hidden for static models; classes are model-provided and the control is only relevant for multi-class models.
- **General settings:** data collection and auto-labeling, mouse background effect, always-on-top, debug mode, and a Save Config dialog.
- **Screen settings:** DirectX or GDI+ capture, StreamGuard toggle, and display selector/refresh controls. DirectX is described as faster; GDI+ as compatible with more systems.
- The separate Model menu is where models/config files are presented/managed; the settings audit only records its connections to the settings and saved-profile model suggestion.

[Model/general/screen control definitions](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/SettingsMenuControl.xaml.cs#L145-L285)

## 4. Persistence and config format

### Files and lifecycle

At startup, the app creates relative directories `bin`, `bin\configs`, `bin\labels`, and `bin\models`. Before building the menu controls, it loads independent state maps from `bin\minimize.cfg`, `binding.cfg`, `colors.cfg`, `filelocations.cfg`, `dropdown.cfg`, and `toggles.cfg`; then it loads the default profile from `bin\configs\Default.cfg` into slider and dropdown state. On window close, it writes the combined slider/dropdown map back to `Default.cfg` and writes each independent map to its corresponding `bin\*.cfg`; the theme color is refreshed from the live theme before saving. [Startup order and paths](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/MainWindow.xaml.cs#L75-L90) · [State loading](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/MainWindow.xaml.cs#L195-L219) · [Close/save path](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/MainWindow.xaml.cs#L581-L648)

### Reusable profiles

The Save Config dialog writes `bin\configs\<name>.cfg` as indented JSON with a `.cfg` extension. It combines slider settings and dropdown settings, excludes `Screen Capture Method`, and optionally writes a suggested model as `<name>.onnx` plus the downloadable-model annotation. If the path already exists, the dialog asks before replacing it. Loading a profile reads its sliders and dropdowns and can surface the suggested model. Profiles do not contain toggles, keybinds, colors, file locations, or panel-collapse state; those belong to separate app-level files. [Profile writer](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Visuality/ConfigSaver.xaml.cs#L71-L107) · [Profile loading](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/MainWindow.xaml.cs#L984-L1058)

### Serialization rules and compatibility

`SaveDictionary` serializes the supplied map with Newtonsoft.Json and `Formatting.Indented`; it does not use a typed versioned schema. Loading is strict by default: only keys already present in the destination map are assigned, so unknown keys from future/other configs are ignored. With `strict: false`, unknown entries are inserted. Missing files are created from the current in-memory defaults. The loader recognizes three old `Movement Path` values (`Adaptive`, `Precision`, `Smooth Acceleration`) and maps them to `Cubic Bezier`. For malformed/unreadable input it attempts to rewrite the file from defaults; if that recovery write itself fails, it shows an error. Selected slider values are normalized by `LoadConfig`/`AimSettings` (notably lock strictness, rescue confidence, and NMS IoU). [Serializer and migration behavior](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/SaveDictionary.cs#L11-L108) · [Profile normalization](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/MainWindow.xaml.cs#L976-L1005) · [Typed conversion/clamps](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/AimSettings.cs#L10-L84)

### Design implications for a settings system

- The source uses string labels as storage identifiers and distributes presentation metadata (range, step, formatter, tooltip, visibility) through UI builder calls. This is compact but makes renaming labels or using the same label for unrelated data risky; the EMA toggle and slider, for example, intentionally share a name while living in different maps.
- Operational settings, hotkeys, colors, UI layout, and reusable profiles have different persistence scopes. This separation lets profiles change sliders/dropdowns without replacing global input bindings or visual preferences.
- Unknown-key filtering and a small explicit migration make old profiles relatively tolerant, but there is no schema version, typed profile model, atomic write, or general migration registry in this path. A parse failure’s fallback write can replace a broken file with defaults.
- The configured default is a baseline, not necessarily what a user sees: startup state files and `Default.cfg` override in-memory values, and a model can change the available image-size/class controls.

## 5. Source map

All links in this document point at the immutable audited SHA above. Main implementation sources are [`Dictionary.cs`](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/Dictionary.cs), [`AimSettings.cs`](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/AimSettings.cs), [`AimMenuControl.xaml.cs`](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/AimMenuControl.xaml.cs), [`SettingsMenuControl.xaml.cs`](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/UISections/SettingsMenuControl.xaml.cs), [`MainWindow.xaml.cs`](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/MainWindow.xaml.cs), [`SaveDictionary.cs`](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Class/SaveDictionary.cs), [`ConfigSaver.xaml.cs`](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Visuality/ConfigSaver.xaml.cs), and [`Aimmy2.csproj`](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/Aimmy2/Aimmy2.csproj).
