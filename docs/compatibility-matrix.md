# Compatibility matrix

This is an evidence-tracking document, not a list of certified devices.

| Requirement | Upstream iDroid requirement | Infinix X6532C status | Evidence needed |
|---|---|---|---|
| CPU architecture | ARM64 | Unverified at process ABI level | `ro.product.cpu.abilist`, `uname -m`, CPU info |
| LSE atomics | Required | Likely absent on Cortex-A53; unverified | CPU feature flags / vendor documentation |
| Kernel | Linux 4.19+ with upstream PAC condition | Unknown | `uname -a`, kernel config where available |
| Physical RAM | 6 GB minimum; 8 GB recommended | 4 GB reported | `MemTotal` and device specification |
| Free storage | About 50 GB | Unknown; 64 GB total reported | `df -h /data` |
| Vulkan | Optional; Android 11+ for hardware path | Android 14; GPU support unknown | Vulkan capability report |

## Status vocabulary

- **PASS:** directly verified against the upstream requirement.
- **FAIL:** directly verified to miss a mandatory requirement.
- **UNKNOWN:** evidence not yet collected.
- **LIKELY:** informed expectation that still needs device-level verification.

No device should be marked compatible based only on a successful Android APK build.
