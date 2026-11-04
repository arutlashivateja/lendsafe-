# 01 Feature Register

Version 0.2-draft | Date 2026-11-03 | Status: Draft | Last updated by: Stage 0 (checkpoint 2, merged)

Labels are PRELIMINARY until the open items in 19 are closed. "n/a" means interface or design only, with no OS enforcement claim. Evidence codes are defined in 00. Rule: nothing from section B is built until approved by ID in a stage plan (E5). The Approval column in section B is an addition to the constitution's column list (D-010).

## A. Core features
| ID | Name | Ed | Platform | Tier | Label (prelim) | Priority | Target | Offline | Notes / limits | Decision |
|---|---|---|---|---|---|---|---|---|---|---|
| F01 | Onboarding with plain-language capabilities | Both | Android | A,B | n/a | Must | 0.1 | Works offline | Must state the threat-model exclusions and the tier this device achieved | D-001 |
| F02 | Owner authentication | Both | Android | A,B | ENFORCED for access to LendSafe only (M, P) | Must | 0.1 | Works offline | Only as strong as the device lock. A borrower who knows the device PIN, or whose fingerprint or face is already enrolled, passes. Adding a new fingerprint needs the PIN (M). Authenticator combinations on Android 11: OQ-23 | D-001 |
| F03 | Dashboard | Both | Android | A,B | n/a | Must | 0.1 | Works offline | Must never imply live protection | |
| F04 | Container management | Both | Android | A,B | Policy ENFORCED in-app only. Isolation NOT POSSIBLE by LendSafe alone; isolation comes only from an OS feature (L01, L02, E8) | Must | 0.1 | Works offline | App picker should use scoped launcher-intent queries, not QUERY_ALL_PACKAGES (OQ-11). UI must never blur policy and isolation | D-003, D-018 |
| F05 | Lending Mode / session | Both | Android | A | PARTIAL: monotonic timer, reminders, guided native isolation, proposed N22 guided screen pinning, proposed E9 force-lock at expiry. Blocking launches NOT POSSIBLE (L03) | Must | 0.2 | Works offline | Timer restarts from zero at reboot (elapsedRealtime), so session state must survive and fail safe (N06). Proposed precondition: refuse to start if no screen lock is set (D-020). "End session" on Tier A is defined in D-008 | D-003, D-008, D-015, D-019, D-020 |
| F05 | Lending Mode / session | Both | Android | B | ENFORCED per OEM: lock task mode, package suspension (V-DOC lock task, P) | Must | 0.6 to 0.8 | Works offline | Needs Device Owner: factory-fresh device, no accounts, no secondary users (V-2nd, OQ-20) | D-003 |
| F06 | Security levels 1 to 4 | Both | Android | A | Level 1: PARTIAL (log LendSafe's own events). Levels 2 to 4: NOT POSSIBLE as specified (E2). Reopened in part by E9: a lock action at session end may be PARTIAL, but there is no detection trigger on Tier A | Must (per tier) | 0.3 | Works offline | No reliable signal for borrower actions on Tier A | D-003, D-019 |
| F06 | Security levels 1 to 4 | Both | Android | B | ENFORCED where a DPC policy exists (suspend, restrictions, lockNow) (M, P). Sound and alerts PARTIAL | Must (per tier) | 0.6 to 0.8 | Works offline | OQ-19 | D-003 |
| F07 | Security monitoring | Both | Android | A | PARTIAL at best: package events after the fact, only while the app is alive. No install blocking (L04) | Should | 0.3 | Works offline | Package visibility limits since Android 11 (V-DOC). No antivirus claims (L06). OQ-18 | D-018 |
| F07 | Security monitoring | Both | Android | B | Blocking unknown sources ENFORCED (M). Observation PARTIAL | Should | 0.6 to 0.8 | Works offline | OQ-19 | |
| F08 | Event history | Both | Android | A,B | PARTIAL: edits detectable (N04). Deletion by Clear Data or uninstall not preventable on Tier A | Must | 0.3 | Works offline | Local, encrypted, exportable. Time stamps are untrusted if the clock was changed | |
| F09 | Emergency recovery | Both | Android | A,B | ENFORCED by design, to be proven at the Stage 1 gate | Must | 0.1 (recovery code), 0.2 (failsafe) | Works offline | LendSafe is never the only way back in. Tier A never holds the device lock | |
| F10 | Settings and device protection checklist | Both | Android | A,B | ENFORCED as a read-only check. Individual reads: OQ-16, OQ-17. Global "unknown sources" flag NOT POSSIBLE on Android 8+ (it is per app) | Must | 0.1 | Works offline | Informs, does not guarantee | |
| F11 | Laptop support | Both | Windows | A,B | Not researched. Deferred (OQ-60) | Could | v1.2 | Works offline | Windows comes after Android 1.0 (constitution section 9) | D-001 |

## B. Proposed features (none approved)
| ID | Name | Ed | Tier | Label (prelim) | Proposed priority | Target | Notes | Approval |
|---|---|---|---|---|---|---|---|---|
| N01 | Exposure Check | Both | A,B | PARTIAL (informs only) | Should | 0.2 | Reads: OQ-16, OQ-17. Must hard-fail if no screen lock is set (D-020) | Proposed |
| N02 | Pre-Lend checklist / guided setup wizard | Both | A,B | n/a (guidance) | Should | 0.2 | Likely the core of Tier A value | Proposed |
| N03 | Session receipt | Both | A,B | PARTIAL (only what is observable) | Should | 0.3 | | Proposed |
| N04 | Tamper-evident hash-chained log | Both | A,B | PARTIAL | Should | 0.3 | Detects edits, cannot stop deletion or root | Proposed |
| N05 | Offline recovery code + encrypted backup | Both | A,B | ENFORCED (design) | Must | 0.1 | Supports F09. Recovery code moves to 0.1 | Proposed |
| N06 | Auto-expiry and failsafe ladder | Both | A,B | A: PARTIAL. B: ENFORCED | Must | 0.2 | Supports F05 and F09. Reboot and battery-death behavior defined per tier (OQ-24) | Proposed |
| N07 | Borrower-facing session screen | Both | A,B | n/a (UI) | Should | 0.2 | | Proposed |
| N08 | Localization (EN, HI, TE) + accessibility | Both | A,B | n/a (UI) | Should | 0.1 framework | Strings later | Proposed |
| N09 | Session scheduling | Both | A,B | PARTIAL (OEM background kill, Realme documented) | Could | later | | Proposed |
| N10 | Quick profiles / templates | P | A | n/a (policy templates) | Could | 0.5+ | | Proposed |
| N11 | Kids mode presets | P | A | PARTIAL | Could | 0.5+ | Child-data law needs a lawyer (OQ-40) | Proposed |
| N12 | Repair-shop handover mode (redefined, E1) | B | A (customer-owned device) | n/a: consent, intake and receipt workflow. NO enforcement claim | Should | 0.7 | Optional local-only condition photos. DPDP review first (OQ-40) | Proposed |
| N13 | QR / zero-touch enrollment guide + compatibility checker | B | B | n/a (guidance) | Must for Business | 0.6 | Device Owner normally needs a factory-fresh device. Android 12+ needs a different provisioning intent for managed devices (V-DOC) | Proposed |
| N14 | Role-based policy templates | B | B | ENFORCED (per OEM) | Should | 0.7 | | Proposed |
| N15 | Local admin tool | B | B | n/a | Should | 0.7 | Offline-first, exports signed policy files | Proposed |
| N16 | Signed audit reports | B | B | PARTIAL | Could | 0.8 | | Proposed |
| N17 | Multi-admin roles + admin audit trail | B | B | PARTIAL | Could | 0.8 | | Proposed |
| N18 | Device inventory and health view | B | B | PARTIAL | Could | 0.8 | Import-based, no cloud | Proposed |
| N19 | Tamper and unenroll alerts | B | B | PARTIAL (VERIFY) | Should | 0.7 | | Proposed |
| N20 | Offline license token | B | A,B | n/a | Should | 0.8 | | Proposed |
| N21 | Privacy-safe support bundle | Both | A,B | n/a | Should | 0.8 | No content, no personal data | Proposed |
| N22 | Guided screen pinning (new, proposed by Claude) | Both | A | PARTIAL: owner pins the borrowed app using Android's own feature. LendSafe guides and checks, it cannot pin other apps | Should | 0.2 | Exit by gesture. PIN-before-unpin only helps if a device lock is set. Pinning ends at reboot (V-2nd). Patch-level exposure to CVE-2021-0472 (V-2nd, OQ-14) | Proposed (D-015) |

## C. Pre-declared constraints (updated by Stage 0 research)
| ID | Constraint | Label | Alternative | Stage 0 note |
|---|---|---|---|---|
| L01 | Isolated duplicate app instances on ordinary Android | NOT POSSIBLE via a normal API for the owner's existing apps and data | Guest or secondary user; work profile; Private Space; Tier B managed profile | E8 proposes PARTIAL wording for a LendSafe-owned work profile. Private Space needs Android 15+ and is not on the Android 11 test phone (V-DOC, AOSP) |
| L02 | Multiple containers with independent app data on an ordinary phone | NOT POSSIBLE | Containers are policies | Unchanged |
| L03 | Reliable app-launch blocking without Device Owner | NOT POSSIBLE | Native isolation (Tier A) or Tier B | Unchanged. Screen pinning is user-exitable |
| L04 | Intercept APK installs without management control | NOT POSSIBLE | Observe after the fact, Tier B blocks unknown sources | OQ-18 |
| L05 | Direct Play Protect integration | NOT POSSIBLE | Display status if exposed, advise enabling | OQ-22 |
| L06 | Credible antivirus engine alone | NOT REALISTIC | Bundled reputation rules, labeled limited detection | Unchanged |
| L07 | Prevent uninstall on Tier A | NOT POSSIBLE | Tier B | An active device admin adds friction only (OQ-12) |
| L08 | Control other apps on iOS | NOT POSSIBLE | Family Controls / supervised MDM | Deferred to v2.0 |
| L09 | Drive OEM Secure Folder / Second Space programmatically | NOT POSSIBLE | Instructions only | Realme documents Multiple users on some models, not all (V-DOC) |
| L10 | Stop clock change on Tier A | NOT POSSIBLE | Monotonic timers, Tier B locks time settings | Unchanged |
| L11 | Defend against disk or external-boot attacks on laptops | NOT POSSIBLE at app level | Check and recommend encryption and boot protection | Deferred to v1.2 |
| L12 | Remote lock, find or wipe without a server | NOT POSSIBLE offline | Point to the OS service | Unchanged |

## D. Stage 0 Gate status for Must features
| Feature | Prelim label | Open items | Gate-ready |
|---|---|---|---|
| F01 | n/a | none | Yes |
| F02 | ENFORCED (access only) | OQ-23 | No |
| F03 | n/a | none | Yes |
| F04 | Policy ENFORCED, isolation NOT POSSIBLE alone | OQ-11 | No |
| F05 | A PARTIAL, B ENFORCED | OQ-10, 12, 13, 14, 15, 20, 24 | No |
| F06 | per tier | OQ-12, 19 | No |
| F08 | PARTIAL | none blocking | Yes (label decided) |
| F09 | ENFORCED by design | proof at Stage 1 | Yes (label decided) |
| F10 | ENFORCED as check | OQ-16, 17 | No |

Result: 4 of 9 Must features are gate-ready. The Stage 0 Gate has NOT passed. Step A closes OQ-10, 14, 15, 16, 17. Step B closes OQ-11, 12, 13, 23, 24. A spare phone or emulator closes OQ-20. OQ-19 is a documentation check I can do.

## E. Recommended minimal Tier A core (for the owner to confirm)
F01, F02, F03, F04 (as policy), F05 with N22 (guided pinning), N01 (Exposure Check), N02 (checklist), N06 (expiry and failsafe), N03 (receipt), F08, F09, F10. Add E9 force-lock only if the probe confirms it. Everything else waits for the Stage 7 pilot results. If neither pinning nor force-lock works on the Realme and a second brand, Tier A is a checklist-and-timer app and the scope should be reconsidered before Stage 2 (R-01).
