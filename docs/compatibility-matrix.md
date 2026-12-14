# Compatibility matrix

This is an evidence-tracking document, not a list of certified devices. The Infinix values below are based on Termux output supplied for the X6532C.

| Requirement | Upstream iDroid requirement | Infinix X6532C evidence | Status |
|---|---|---|---|
| Android process ABI | ARM64 | `ro.product.cpu.abilist=armeabi-v7a,armeabi` | **FAIL** — reported list is 32-bit only |
| CPU architecture / LSE | ARM64 with LSE atomics | CPU part `0xd03` (Cortex-A53); `atomics` absent from displayed feature list | **LIKELY FAIL** — CPU family lacks LSE; displayed 32-bit feature list is not a definitive probe |
| Kernel version | Linux 4.19+ with upstream PAC condition | Linux 5.10.246 | **VERSION PASS ONLY** — configuration/PAC condition unknown |
| Physical RAM | 6 GB minimum; 8 GB recommended; 4 GB experimental upstream | `MemTotal=3861912 kB` (~3.68 GiB) | **FAIL** |
| Free storage | About 50 GB | 13 GB available in shown filesystem; mount path is under emulated storage | **FAIL / verify /data** |
| Vulkan | Optional for basic rendering; needed for hardware acceleration path | Not measured | **UNKNOWN** |

## Status vocabulary

- **PASS:** directly verified against the upstream requirement.
- **FAIL:** directly verified to miss a mandatory requirement.
- **UNKNOWN:** evidence not yet collected.
- **LIKELY FAIL:** strong hardware-based negative indication, but the available probe is not conclusive.

## Conclusion

The current Android ABI list and physical RAM already make this device a no-go for running upstream iDroid as specified. The Cortex-A53/LSE result is an additional likely blocker. A successful Android APK build or a 32-bit `abiFilters` setting does not establish iDroid compatibility.
