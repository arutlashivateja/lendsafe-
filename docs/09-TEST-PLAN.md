# 09 Test Plan

Version 0.2 | Date 2026-11-03 | Status: Draft | Last updated by: Stage 0 (checkpoint 2, merged)

Status of testing: nothing has been run on a device yet. Stage 0 so far is research and documents only.

## Devices on hand
| Device | Android | Notes |
|---|---|---|
| Realme phone (model not yet known, OQ-02) | 11 | Owner's daily phone. Read-only probing only. No Device Owner tests (D-016) |
| HP Windows laptop (edition unknown, OQ-03) | n/a | ADB host. Windows work is v1.2 |
| Android Studio emulator (no accounts) | to choose | For Device Owner tests first (D-016). Needs hardware virtualization enabled, VERIFY |

## Gates that need more devices
Stage 2 gate: 3 real brands. Stage 6 gate: 4 brands. Stage 5: 20 beta users across 5 OEM brands. One phone is not enough for any of these.

## Stage 0 test activities
1. Step A probe (stage0/W2-PROBE-CHECKLIST.md): read-only, closes OQ-02, 10, 14, 15, 16, 17, 33.
2. Step B probe app (written, untested until its first GitHub build, D-023, D-024): closes OQ-11, 12, 13, 18, 23, 24.
3. Device Owner on emulator, then spare phone: OQ-20.

## What this plan does not cover yet
Other brands, other Android versions, Tier B enrollment on real hardware, accessibility, battery, upgrade and backup scenarios from the constitution section 13. These are added in Stage 1.
