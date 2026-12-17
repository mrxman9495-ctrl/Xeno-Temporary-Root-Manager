# XENO TEMPORARY ROOT & KERNEL MANAGER

Premium black/neon-blue Android root research & kernel management app by XENO Technology.
Package `com.xeno.temproot`, distinct shield+lightning logo.

## Module 1 — Temporary Root Engine
- Device scanner: manufacturer/model/Android/kernel/architecture/security patch/SELinux/verified boot
- Root compatibility analysis (GKI detection, bootloader state)
- DirtyFrag: **informational only — no exploit code, no attempt**
- Temporary root capability assessment (honest, device-specific; unsupported clearly labelled)
- Existing root verification via real `su -c id` (uid=0 only)

## Module 2 — Kernel Manager
- Kernel dashboard, KernelSU/Magisk/APatch detection & compatibility
- Superuser grant list where readable (best-effort), module list via root shell/ksud paths
- Diagnostics + copyable report, manufacturer compatibility profiles, official source links

## Honest limits
- No fake root, no universal exploit claims, no boot partition modification.
- Temporary root is NOT available on every device; it depends on exact device + kernel support in official KernelSU/APatch builds.
- Module/superuser management depends on the installed root manager's interfaces; full grant editing stays in the official manager.
