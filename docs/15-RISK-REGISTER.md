# 15 Risk Register

Version 0.2-draft | Date 2026-11-03 | Status: Draft | Last updated by: Stage 0 (checkpoint 2, merged)

Likelihood (L) and impact (I): H, M, L. Judgment, not measured.

| ID | Risk | L | I | Mitigation | Owner |
|---|---|---|---|---|---|
| R-01 | Tier A is too thin to stand alone: no launch blocking, no detection trigger, OEM-dependent isolation | H | H | Verify pinning and force-lock on the Realme and one more brand before Stage 2. If neither works, Personal is a checklist-and-timer app: reconsider scope. Validate with real users early | Claude / Owner |
| R-02 | No market for Tier B among small buyers. Listed prices of Hexnode, 42Gears, Scalefusion, Miradore, Esper run roughly US$1 to 8 per device per month, often with kiosk tools included (aggregator data, OQ-51) | H | H | Discovery interviews. Do not build Business before the W3 thresholds are met. Differentiate on offline use, handover record and simplicity. Be willing to stop | Owner |
| R-03 | Play policy blocks QUERY_ALL_PACKAGES, device-admin or DPC use, or accessibility use | M | H | Scoped queries (D-018). No Tier C. A direct-distribution option for Business. Device-admin policy on Play not yet researched (OQ-31) | Claude |
| R-04 | Google developer verification (global 2027) blocks installs from unregistered developers. Advanced flow and ADB remain | M | M | Register a developer identity early (D-014). While the budget is zero use the free Limited account (up to 20 devices). A Full account (US$25) needs funding (D-014, D-022) | Owner |
| R-05 | Signing key loss or leak | L | H | Generate the release keystore once, back it up offline in two places before the first APK, record custody in the Decision Log. Play App Signing carry-over: OQ-32 | Owner |
| R-06 | OEM background killing breaks timers and the failsafe (Realme documented, no developer-side fix known) | H | H | Persist session state, restore after reboot (OQ-24), failsafe ladder (N06), tell the owner to exempt the app, test on 3+ brands | Claude |
| R-07 | Owner lockout | M | H | Never the only way back in. Recovery code (N05). Device PIN as the final fallback. Lockout test is a gate at Stages 1 and 3 | Claude |
| R-08 | Overclaiming in wording or UI | M | H | Honesty Contract. Every label reviewed in each stage report. Unverified claims are marked VERIFY, not NOT POSSIBLE (checkpoint 1 got this wrong for lockNow) | Claude |
| R-09 | One test phone, one brand | H | M | Borrow family phones for Tier A. Buy one used spare for Tier B (OQ-04). Gates need 3 brands, then 4 | Owner |
| R-10 | The workspace cannot compile Android code. Confirmed 2026-11-03: it has Java and Gradle but no Android SDK, and Google's SDK and Maven hosts are blocked. The probe build is untested until its first GitHub run | H | M | Builds run on GitHub Actions (free) or Android Studio (D-023). Every "tested" claim comes from the owner's runs. Send me build errors and I fix them | Owner / Claude |
| R-11 | Solo burnout and runway, budget undecided (OQ-01) | M | H | Lean path. Milestone-based spending. Interviews before build | Owner |
| R-12 | DPDP obligations land 13 May 2027 for Business customers. Schools hold children's data. Sources differ by a day on some dates | M | M | Local-only design. Lawyer review before N11 and N12 and before the first pilot (OQ-40) | Owner |
| R-13 | Customer-owned repair devices cannot be enforced | H | M | N12 is a consent and receipt workflow with no enforcement claim (D-002) | Claude |
| R-14 | A security bug in LendSafe itself (bypass, log tamper, credential flaw) | M | H | Incident-response plan (E7). Security review per release. Signed builds | Claude |
| R-15 | Liability if a borrower accesses data despite a PARTIAL label | L | H | Liability wording drafted with a lawyer (OQ-42). Labels visible in the UI | Owner |
| R-16 | Screen pinning bypass CVE-2021-0472 may affect an unpatched Android 11 phone | M | L | Check the security patch level (OQ-14). Never present pinning as ENFORCED on Tier A | Claude |
| R-17 | USB debugging left on after probing creates exposure | M | M | Turn it off after each probe. Revoke USB debugging authorizations | Owner |
| R-18 | Free native features and app-lock apps may make Personal redundant (guest user, screen pinning, Private Space, app-lock apps such as Lockdown Pro, V-2nd) | M | H | Competitor and native-feature check (OQ-53). Focus on guidance, Exposure Check, expiry and receipt. Personal is the credibility product (E3) | Claude |
| R-19 | Device Owner may not behave on Realme / ColorOS as on stock Android | M | M | Emulator first, then a spare phone (D-016, OQ-20) | Owner |
| R-20 | The Stage 5 beta (20+ users, 5 brands) exceeds a Limited Distribution account's 20-device cap | M | M | At zero budget a 20-user beta fits the Limited cap exactly. A larger beta needs a Full account (US$25) (D-014) | Owner |
| R-21 | Documentation diverges or is lost: two sets already diverged once, and there is no repository (OQ-06) | M | M | One private Git repository. This merged set is the single source (D-021) | Owner |
| R-22 | Zero budget (D-022) blocks the independent audit, legal review, Play Console, a Full developer account and purchased test phones. Under the constitution Business cannot be called production 1.0 without the audit, and Tier B on real hardware is limited to phones you already own or can borrow and factory-reset | H | M | Business stays pilot-grade 0.x (D-025). Device Owner tests on the emulator first (D-016). Block N11, N12 and school pilots with children's data until a lawyer has looked. Ask early pilot customers whether they would fund an audit | Owner |

## Running budget
No figures yet. Known from V-DOC: Google Full Distribution account US$25, Play registration US$25 (the FAQ calls it "similar", confirm the current Play fee). Other categories: test devices, code signing, legal, audit, design. Scenarios: Lean (used test phones, family testing, no audit), Standard (adds Play account and lawyer hours), Full (constitution as written, including the audit). The owner set the budget to zero on 2026-11-03 (D-022), which is below Lean.

## Map from checkpoint-1 IDs
R-01 -> R-01. R-02 -> R-02. R-03 -> R-13. R-04 -> R-04. R-05 -> R-03. R-06 -> R-05. R-07 -> R-06. R-08 -> R-19. R-09 -> R-09 and R-11. R-10 -> R-12. R-11 -> R-08. R-12 -> R-18.
