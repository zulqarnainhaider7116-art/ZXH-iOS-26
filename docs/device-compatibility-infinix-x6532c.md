# Device compatibility investigation: Infinix Smart 9 HD (X6532C)

## Scope

This document assesses whether the reported Infinix Smart 9 HD can run upstream iDroid. It does not promise a port or iOS installation.

## Reported device profile

- Model: Infinix X6532C (Smart 9 HD)
- Android: 14 / XOS 14 (user-reported)
- SoC: MediaTek Helio G50 (user-reported)
- CPU part: `0xd03`, identifying Cortex-A53
- Android process ABI list: `armeabi-v7a,armeabi` (32-bit only in the reported property)
- Kernel: Linux `5.10.246-android12-9-00016-g101c234ed89f-ab15260231`
- Physical memory reported by kernel: `MemTotal: 3861912 kB` (about 3.68 GiB)
- Currently available memory: `930116 kB` (about 0.89 GiB)
- Storage command output: 52 GB filesystem, 39 GB used, 13 GB available; the reported mount path is `/storage/emulated/0/Android/obb`, so confirm `df -h /data` separately.
- The reported extra 4 GB memory expansion is not equivalent to physical RAM.

## Upstream requirements to check

Upstream iDroid README currently lists:
1. ARM64 CPU with LSE atomics.
2. Linux kernel 4.19+ with the upstream documented pointer-authentication condition.
3. 6 GB RAM minimum for iOS, 8 GB recommended; upstream describes 4 GB as experimental.
4. About 50 GB free storage.
5. Vulkan is optional for basic rendering but hardware Vulkan rendering has additional requirements.

## Assessment from the submitted Termux output

**Current result: NO-GO for this device as currently exposed by Android.**

| Gate | Evidence | Result |
|---|---|---|
| Android ARM64 process ABI | `ro.product.cpu.abilist=armeabi-v7a,armeabi` | **FAIL** — only 32-bit ABIs are advertised |
| CPU/LSE | CPU part `0xd03` (Cortex-A53); displayed Features omit `atomics` | **LIKELY FAIL** — Cortex-A53 does not implement ARMv8.1 LSE; the 32-bit `/proc/cpuinfo` view alone is not a definitive feature probe |
| Kernel version | Linux 5.10.246 | **VERSION PASS ONLY** — version exceeds 4.19; kernel configuration and the upstream PAC condition remain unverified |
| Physical RAM | 3,861,912 kB, about 3.68 GiB | **FAIL** against the 6 GB minimum (upstream labels 4 GB experimental) |
| Free storage | 13 GB available in the shown filesystem | **FAIL** against the approximately 50 GB target; verify the actual `/data` filesystem |
| Vulkan | Not measured | UNKNOWN |

The ABI result is decisive for the current Android userspace: the device advertises no 64-bit Android app ABI. This is not repaired by compiling an APK with `armeabi-v7a`. A 32-bit APK cannot add ARM64 execution or LSE instructions to the hardware.

The CPU feature output is from a 32-bit Android kernel/userspace view. Absence of the `atomics` token there is not, by itself, a conclusive architectural probe; however, the reported Cortex-A53 core is a strong negative indicator for LSE.

## Optional follow-up probes

These commands can clarify the remaining facts, but they are not expected to reverse the 32-bit ABI and RAM blockers:

```sh
printf '\n== ABI properties ==\n'
getprop ro.product.cpu.abilist
getprop ro.product.cpu.abilist32
getprop ro.product.cpu.abilist64

printf '\n== Kernel ==\n'
uname -m
uname -a

printf '\n== Actual /data storage ==\n'
df -h /data
```

Some Android builds restrict parts of `/proc/cpuinfo`; missing output is not proof that a CPU feature is absent. If available, compare with an ADB shell capture and the SoC/CPU documentation.

## Safety and next steps

- Do not attempt to flash a boot image, replace the kernel, unlock/modify partitions, or install an alleged iOS ROM based on this research.
- Do not present the existing Android launcher scaffold as an iDroid runtime.
- Keep the project as a compatibility research fork/scaffold unless a genuinely compatible ARM64/LSE device is available.
- A 32-bit ABI setting, virtual RAM expansion, or a newer Android version cannot substitute for the required CPU architecture, LSE, physical RAM, and storage.
