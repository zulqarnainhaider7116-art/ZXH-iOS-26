# ZXH-iOS-26

**ZXH OFFICIAL · Powered By ZULQARNAIN X HAIDER**

A GPL-compliant research workspace for investigating whether the upstream [iDroid](https://github.com/tiann/iDroid) project can run on additional Android hardware, with a documented device-compatibility study for the Infinix Smart 9 HD (X6532C).

> **Important status:** This repository is a research scaffold, not a completed iDroid port or a working iOS runtime. It does not claim 32-bit iOS execution. Building an armeabi-v7a APK would not make iDroid's ARM64/LSE execution requirements work on a 32-bit-only Android userspace.

## Upstream project

- Project: https://github.com/tiann/iDroid
- Upstream license: GPL-3.0-or-later (check each upstream file for its own SPDX notice).
- iDroid's upstream README specifies an ARM64 CPU with LSE atomics, Linux-kernel requirements, at least 6 GB RAM (8 GB recommended; 4 GB described as experimental), and about 50 GB free storage.
- This repository is independently named and is not affiliated with Apple, Google, or the upstream maintainers.

No Apple firmware, IPSW, proprietary Apple code, or decrypted iOS components are included here. Firmware acquisition and use remain subject to Apple's terms and applicable law.

## Research target: Infinix Smart 9 HD (X6532C)

The owner supplied these Termux measurements:

| Item | Observed value | Assessment |
|---|---|---|
| Android process ABI list | `armeabi-v7a,armeabi` | **32-bit only; ARM64 Android app ABI not advertised** |
| CPU part | `0xd03` (Cortex-A53) | Strong indication LSE is unavailable |
| CPU feature string | No `atomics` token in displayed list | Not a conclusive LSE probe because this is a 32-bit view |
| Kernel | Linux 5.10.246 | Version exceeds 4.19; kernel config/PAC condition still unknown |
| Physical RAM | `MemTotal=3861912 kB` (~3.68 GiB) | Below 6 GB minimum |
| Available RAM at test | `930116 kB` (~0.89 GiB) | Snapshot only; varies over time |
| Storage | 13 GB available in shown filesystem | Below ~50 GB target; verify `df -h /data` |
| Vulkan | Not measured | Unknown |

**Current compatibility verdict: NO-GO for this phone.** The reported Android ABI list exposes only 32-bit application ABIs, and physical RAM is below the stated minimum. Cortex-A53 is also a strong negative indicator for the required ARMv8.1 LSE atomics. The kernel version alone passes the version threshold, but that does not offset the other blockers.

See [device compatibility notes](docs/device-compatibility-infinix-x6532c.md) and the [compatibility matrix](docs/compatibility-matrix.md).

## Why a 32-bit rebuild is not a compatibility fix

Android's ABI setting controls the architecture of an Android app process; it does not translate a 32-bit CPU/userspace into ARM64, add LSE instructions, or replace iDroid's kernel/ABI assumptions. A 32-bit-only device therefore cannot be made compatible by changing Gradle `abiFilters` or compiling an APK for `armeabi-v7a`.

## Repository contents

- `app/`: existing Android app scaffold retained from the initial ZXH project.
- `docs/`: compatibility research and reproducible test plan.
- `LICENSE`: GNU GPL version 3 text for GPL-covered project material.
- `UPSTREAM.md`: attribution and source-import rules.

The app scaffold is not an iDroid guest runtime. Do not advertise it as one.

## Build / test

The existing Android app scaffold can be built using Android Studio or the repository's GitHub Actions workflow, if configured. A successful APK build only proves that the Android app compiles; it does **not** prove iDroid hardware compatibility.

## License and attribution

GPL-3.0-or-later applies to GPL-covered material in this repository. Preserve upstream copyright, license, SPDX, and trademark notices when importing or modifying iDroid code. Files with other upstream licenses retain those licenses; do not assume every file is GPL. See [UPSTREAM.md](UPSTREAM.md).

**Brand Always ZXH-OFFICIAL**
