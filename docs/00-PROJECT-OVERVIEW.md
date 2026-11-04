# 00 Project Overview

Version 0.2-draft | Date 2026-11-03 | Status: Draft | Last updated by: Stage 0 (checkpoint 2, merged)

## Vision
LendSafe is a device-handover and privacy tool. It lets a person or organization hand a phone or laptop to someone else while limiting what that person can access, and keeps an honest record of what happened. It configures and uses the operating system's own isolation and restriction features and shows their status honestly. It is not a security product in its own right.

## Core promise (the only promise)
LendSafe configures and uses the OS's own isolation and restriction features, makes their status visible, and keeps an honest record. It does not provide protection beyond what the OS permits.

## Honesty labels
Every feature carries one label in the UI, docs and marketing: ENFORCED, PARTIAL (known bypasses listed), NOT POSSIBLE. A container is a POLICY unless an OS isolation feature backs it.

## Evidence codes (used in 01, 02, 06, 19)
| Code | Meaning |
|---|---|
| V-DOC | Read in an official Android, Google Play, Google developer or OEM support document |
| V-2nd | Seen only in a secondary source (blog, vendor guide, forum, GitHub). Likely, but confirm |
| M | API or setting name written from memory. Check the official reference before use |
| P | Needs an on-device probe on a real phone |

A label with no evidence code is a design decision, not a platform fact.

## Tiers
- Tier A (Guided): ordinary personal device, no special privileges, orchestrates native OS features.
- Tier B (Managed): Device Owner / Profile Owner (Android), Assigned Access or MDM (Windows). Real enforcement.
- Tier C (Soft guard): accessibility/overlay deterrence. Not security. Off by default. Needs explicit owner approval after a Play-policy risk explanation. Not planned.

## Editions
- Personal: free. Individuals, families, ordinary devices, mostly Tier A. Offline, no account. The paid Pro tier is deferred (E3). Personal is the credibility product, not the revenue source, until pilots say otherwise.
- Business: devices the business owns or controls (E1).

### Business segment order (amended, E1)
1. Schools and coaching institutes (institution-owned shared devices)
2. Loaner / rental / shift-handover fleets (retail, hospitality, field service, logistics, co-working, device rental)
3. Clinics with shared tablets (later, compliance-heavy)
4. Repair shops: consent + intake + receipt workflow only (N12). No enforcement claim, because the device belongs to the customer and the shop cannot make it a Device Owner.
5. BPOs, then banks/NBFC field agents (much later)

Honest note kept from the constitution: Business value depends on Tier B. If Tier B enrollment is too hard for a non-technical owner, the Business edition fails regardless of other features.

## Amendments to constitution v1.0
Approved by the owner on 2026-11-02 (all seven):
| ID | Amendment |
|---|---|
| E1 | Business targets owned-device segments first. Repair shop = N12 workflow only |
| E2 | Tier A = guided native isolation + Exposure Check + timer + receipt. Security levels 2-4 are Tier B only |
| E3 | Pro tier deferred |
| E4 | Customer discovery moved into Stage 0 (10 conversations before Stage 2) |
| E5 | N-items are approved by ID inside each stage plan |
| E6 | Solo docs path: 00, 01, 02, 03, 06, 10, 15, 19 full from Stage 0. The rest are stubs until their stage |
| E7 | Added: liability wording, incident-response plan for LendSafe's own bugs, definition of "end session" on Tier A |

Proposed, waiting for the owner (recommendations in 03-DECISION-LOG):

**E8, reworded (D-017).** Constitution L01/L02 say isolated app instances are NOT POSSIBLE on an ordinary phone. Stage 0 research shows that is too absolute. Proposed wording: NOT POSSIBLE to duplicate the owner's existing apps with their existing data. PARTIAL: LendSafe can ask Android to create a work profile that LendSafe owns, on devices that allow it, and apps installed inside hold separate copies and data. Limits: the personal side stays reachable, and LendSafe cannot pause the profile itself because quiet mode can only be requested by the foreground default launcher or privileged apps (V-DOC). Guest or secondary user stays the main lending isolation. Recommendation: approve the wording, but build nothing for work profiles until the Step B probe shows it works on the Realme and one more brand.

**E9, new (D-019).** E2 says levels 2-4 are Tier B only. The AOSP javadoc for `lockNow()` says the caller needs an active device admin that declared the force-lock policy, not Device Owner (V-DOC). If the probe confirms this on Android 11 / Realme, LendSafe could lock the screen at session end on Tier A (PARTIAL: the borrower can deactivate the admin in Settings). This gives LendSafe an action, not a trigger. Tier A still has no signal for "unauthorized access", so level 2 (alert on unauthorized access) stays NOT POSSIBLE. Recommendation: approve "verify first". E2 stays in force until the probe result (OQ-12) and you decide.

## Project parameters (from the owner)
Solo, full-time, Hyderabad, India. Reviews and runs everything produced (builds and tests on own devices). Devices: Realme phone (Android 11, model not yet known), HP Windows laptop (edition not yet known). Distribution: APK first, Google Play later. Stack: delegated to Claude. Budget: zero (D-022).

## Stack (approved by delegation, D-009; revisit if probe data contradicts)
Kotlin + Jetpack Compose, native Android. Android Keystore and BiometricPrompt for owner authentication. No analytics or ad SDKs. Minimal dependencies, pinned. minSdk 30 is the candidate (the Realme runs Android 11), final value after probe data. Windows and the admin tool are decided later (Stage 6 and v1.2).

## Platform order
Android Personal (Tier A) -> Android Business (Tier B) -> pilots -> Windows -> macOS (if demanded) -> iOS (if demanded).

## Current status
Stage 0: research and documents done. The Stage 0 Gate has NOT passed (see 01 section D). Waiting on: owner decisions D-014 to D-020 and D-025, Step A probe results, 10 discovery conversations, and the first GitHub build of the probe. Only the throwaway Step B probe app has been written (probe/, untested). No product code.

## Document set (solo path, E6)
| File | State |
|---|---|
| 00, 01, 02, 03, 06, 10, 15, 19 | Full draft, v0.2 |
| 08 Compliance, 16 Business playbook, 18 Glossary, 09 Test plan | Partial draft |
| stage0/ probe checklist, discovery kit, tracker, Stage 0 report, state summary | Stage 0 working documents |
| 04, 05, 07, 11, 12, 13, 14, 17 | Stubs, filled when their stage needs them |

## Zero-budget operating rules (D-022, D-023)
- Free tools only: a private GitHub repository and GitHub Actions to build APKs (monthly free allowance, VERIFY), Android Studio (optional), Gradle, Kotlin, the Android emulator, platform-tools, the JDK keytool for the release key. LendSafe uses no paid SDKs anyway.
- Test devices: your Realme, borrowed family phones, the emulator. Nothing is bought.
- Distribution: direct APK to people you know. Google's free Limited Distribution account (up to 20 devices) if the console offers it. No Play Console until funded.
- Deferred until funded: Play Console, Full developer account (US$25), lawyer, independent audit, a spare phone for Device Owner tests.
- Consequences already recorded: Business stays pilot-grade (D-025). N11, N12 and any school pilot with children's data stay blocked until a lawyer has looked (R-22).
- Any step that would cost money is flagged to you first. I will not assume a purchase.
