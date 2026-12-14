# Device compatibility investigation: Infinix Smart 9 HD (X6532C)

## Scope

This document assesses whether the reported Infinix Smart 9 HD can run upstream iDroid. It does not promise a port or iOS installation.

## Reported profile

- Model: Infinix X6532C (Smart 9 HD)
- Android: 14 / XOS 14
- SoC: MediaTek Helio G50
- RAM: 4 GB physical; the reported extra 4 GB is memory expansion and must not be counted as equivalent physical RAM.
- Storage: 64 GB total; free space unknown.
- CPU core family: Cortex-A53 (verify on the actual device).
- Kernel release/configuration: unknown.
- Android process ABIs: unknown until measured.

## Upstream requirements to check

Upstream iDroid README currently lists:
1. ARM64 CPU with LSE atomics.
2. Linux kernel 4.19+ without pointer authentication, or the documented newer-kernel/PAC-control condition.
3. 6 GB RAM minimum for iOS, 8 GB recommended; 4 GB is experimental upstream.
4. About 50 GB free storage.
5. Vulkan is optional for basic rendering but hardware Vulkan rendering has additional requirements.

## Initial assessment

**Provisional no-go.** Cortex-A53 is an ARMv8-A core family and does not normally implement the ARMv8.1 LSE atomic extension required by upstream. This must be verified on the actual phone using kernel CPU feature reporting. If LSE is absent, changing the Android APK ABI to 32-bit cannot solve it: the guest execution model still requires ARM64/LSE.

The reported 4 GB physical RAM and 64 GB total storage also fall short of the upstream recommended profile; available free storage may be far below the approximately 50 GB requirement.

## Collect exact device facts

Run these in Termux and paste the complete output into a research issue:

```sh
printf '\n== Android release ==\n'
getprop ro.build.version.release
getprop ro.build.version.sdk

printf '\n== Model / board ==\n'
getprop ro.product.model
getprop ro.product.device
getprop ro.board.platform
getprop ro.hardware

printf '\n== Supported app ABIs ==\n'
getprop ro.product.cpu.abilist
getprop ro.product.cpu.abilist32
getprop ro.product.cpu.abilist64

printf '\n== Kernel ==\n'
uname -a
cat /proc/version

printf '\n== CPU info ==\n'
grep -m 8 -E '^(processor|model name|CPU architecture|Features|CPU part)' /proc/cpuinfo

printf '\n== Memory ==\n'
grep -E 'MemTotal|MemAvailable|SwapTotal|SwapFree' /proc/meminfo

printf '\n== Storage ==\n'
df -h /data
```

Some Android builds restrict parts of `/proc/cpuinfo`; missing output is not proof that a CPU feature is absent. If available, compare with an ADB shell capture and the SoC/CPU documentation.

## Pass/fail gates

- **CPU architecture:** must expose ARM64 execution for the host process and guest assumptions.
- **LSE:** must be confirmed by a trustworthy CPU feature source, not inferred from the Android version.
- **Kernel:** exact release and relevant configuration must satisfy upstream checks.
- **Memory:** record physical RAM separately from zRAM / virtual memory expansion.
- **Storage:** record actual free space on the filesystem used by iDroid.
- **GPU:** optional for CPU fallback; separately record Vulkan version and driver if testing acceleration.

Do not download firmware or attempt boot until all mandatory gates are understood. Never flash partitions as part of this investigation.
