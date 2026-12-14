# ZXH-iOS-26

**ZXH OFFICIAL · Powered By ZULQARNAIN X HAIDER**

A GPL-compliant research workspace for investigating whether the upstream [iDroid](https://github.com/tiann/iDroid) project can run on additional Android hardware, with a documented device-compatibility study for the Infinix Smart 9 HD (X6532C).

> **Important status:** This repository is a research scaffold, not a completed iDroid port or a working iOS runtime. It does not claim 32-bit iOS execution. Building an armeabi-v7a APK would not make iDroid's ARM64-only execution model work on a 32-bit CPU.

## Upstream project

- Project: https://github.com/tiann/iDroid
- Upstream license: GPL-3.0-or-later (check each upstream file for its own SPDX notice).
- iDroid's upstream README currently specifies an ARM64 CPU with LSE atomics, Linux-kernel requirements, at least 6 GB RAM (8 GB recommended), and about 50 GB free storage.
- This repository is independently named and is not affiliated with Apple, Google, or the upstream maintainers.

No Apple firmware, IPSW, proprietary Apple code, or decrypted iOS components are included here. Firmware acquisition and use remain subject to Apple's terms and applicable law.

## Research target: Infinix Smart 9 HD (X6532C)

| Item | Reported device information | Research status |
|---|---|---|
| Android | Android 14 / XOS 14 | User-reported |
| SoC | MediaTek Helio G50 | User-reported; verify exact board |
| CPU | Cortex-A53 family | Verify with runtime CPU feature probe |
| ABI | 32-bit vs 64-bit process support | Not yet measured on device |
| RAM | 4 GB physical + virtual expansion | User-reported; virtual RAM is not equivalent to physical RAM |
| Storage | 64 GB total | User-reported; free space not measured |
| Kernel | Exact release/config unknown | Must collect from device |
| LSE atomics | Not established by marketing specs | Must inspect CPU feature flags; Cortex-A53 implementations generally lack ARMv8.1 LSE |

See [device compatibility notes](docs/device-compatibility-infinix-x6532c.md) and the [compatibility matrix](docs/compatibility-matrix.md).

## Why a 32-bit rebuild is not a compatibility fix

Upstream iDroid is designed around native ARM64 iOS processes and explicitly requires LSE atomics. Android's 32-bit ABI setting controls the architecture of an Android app process; it does not translate a 32-bit CPU into ARM64, add LSE instructions, or replace iDroid's kernel/ABI assumptions. A 32-bit-only device therefore cannot be made compatible by changing Gradle `abiFilters` or compiling an APK for `armeabi-v7a`.

The current device profile is a **no-go for running upstream iDroid unless hardware probes contradict the assumptions**. The safe next step is to collect exact CPU, ABI, kernel, memory, and storage data, then compare it with upstream requirements.

## Repository contents

- `app/`: existing Android app scaffold retained from the initial ZXH project.
- `docs/`: compatibility research and reproducible test plan.
- `LICENSE`: GNU GPL version 3 text for GPL-covered project material.
- `UPSTREAM.md`: attribution and source-import rules.

The app scaffold is not an iDroid guest runtime. Do not advertise it as one.

## Build / test

The existing Android app scaffold can be built using Android Studio or the repository's GitHub Actions workflow, if configured. A successful APK build only proves that the Android app compiles; it does **not** prove iDroid hardware compatibility.

For device data collection, run the commands in [docs/device-compatibility-infinix-x6532c.md](docs/device-compatibility-infinix-x6532c.md) from Termux or ADB and attach the unedited output to a research issue.

## License and attribution

GPL-3.0-or-later applies to GPL-covered material in this repository. Preserve upstream copyright, license, SPDX, and trademark notices when importing or modifying iDroid code. Files with other upstream licenses retain those licenses; do not assume every file is GPL. See [UPSTREAM.md](UPSTREAM.md).

**Brand Always ZXH-OFFICIAL**
