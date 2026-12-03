# Screen-based game assistance: source audit and replay lab

**Main finding:** RN_AI_cpp's Colorbot and Triggerbot are not two independent detectors. Color is one selectable *producer of boxes*. Triggerbot is a *consumer of the selected box*. Choosing Color does not run the model alongside it. Aimmy makes another important distinction: a reported detection, a retained target, its displayed rectangle, and an input action are different things. Preserve those boundaries in your program so a failure can be attributed to the right stage.

## Reading order

1. [Aimmy architecture and runtime](docs/aimmy-engine.md) — frame acquisition, inference, selection, prediction, overlays, input, benchmarking and collection.
2. [Aimmy settings reference](docs/aimmy-settings.md) — declared defaults, UI ranges, dependencies, persistence, legacy keys and discrepancies.
3. [Aimmy code map](docs/aimmy-index.md) and [C# declaration navigator](docs/aimmy-declarations.md) — start with a feature, find its owner, then jump to the pinned declaration. Includes the desktop shell, updates, store, packaging and repository tooling, not just the detector.
4. [Screenshot cross-check](docs/feature-check.md) — what each advertised item maps to and what the source does **not** establish.
5. [RN_AI_cpp: Colorbot and Triggerbot](docs/rn-color-trigger.md) — color encoding, morphology, configuration, target selection, trigger scope, other producers, and discrepancies between README and implementation.
6. [Design and evaluation plan](docs/design.md) and [working replay example](replay/README.md) — stop, slow and bounded snap evaluated against identical manual input, with color-only, model-only or same-frame corroborated detection.

## Scope and provenance

Audited public snapshots: [Babyhamsta/Aimmy at e79b0d0](https://github.com/Babyhamsta/Aimmy/tree/e79b0d0846e6a8f0346871a4e629574997ca7f86) and [ReksarGames/RN_AI_cpp at d1657d1](https://github.com/ReksarGames/RN_AI_cpp/tree/d1657d1f741ca399a6935a5d99ac8e673b8acae7). Evidence is static analysis of tracked application and configuration sources unless explicitly marked as a replay test or model inference. Neither upstream Windows application was executed. No measurement of GPU speed, accuracy, compatibility across games, or quality of the model catalog is inferred from filenames, advertising or a synthetic test. External documentation and download services can change independently of these revisions.

This repository contains original analysis and an independent Python replay implementation, not forks of the upstream projects, model weights, vendor binaries, or game recordings. Aimmy is **source-available, not permissively licensed**: see its [PolyForm Noncommercial terms](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/LICENSE) and [maintainers' explanation](https://github.com/Babyhamsta/Aimmy/blob/e79b0d0846e6a8f0346871a4e629574997ca7f86/SourceAvailable.md). RN_AI_cpp's [MIT license](https://github.com/ReksarGames/RN_AI_cpp/blob/d1657d1f741ca399a6935a5d99ac8e673b8acae7/LICENSE) requires preservation of its notice when reusing substantial portions. Check each model, dataset, library and peripheral SDK separately before redistribution or commercial use. Use consented game footage and environments where assistance is allowed.
