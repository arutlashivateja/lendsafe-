# 06 Threat Model

Version 0.2-draft | Date 2026-11-03 | Status: Draft | Last updated by: Stage 0 (checkpoint 2, merged). Full STRIDE analysis is due in Stage 1

## Statement (must appear in onboarding, the "What is enforced" screen, docs and store listings)
LendSafe defends against curious friends, relatives, children, colleagues, customers, technicians and temporary staff acting without special skill. It does NOT defend against a determined attacker with physical access and technical skill (boot attacks, disk extraction, hardware exploits), targeted or nation-state attacks, malware already on the device, or a compromised OS.

## Assets
Owner's apps and data, files, accounts and logins, notification content, saved passwords, clipboard, browsing history, LendSafe configuration and owner credential, the event log.

## Attackers
| Attacker | Capability | In scope |
|---|---|---|
| Curious borrower | Taps around, opens Settings, reads notifications | Yes |
| Child | Same, with less judgment | Yes |
| Technician / staff | Knows common tricks, may know Settings | Yes |
| Borrower who knows the device PIN | Passes any LendSafe control | Partly (label PARTIAL) |
| Skilled attacker with physical access | ADB, boot attacks, disk extraction | No |
| Malware already on device | | No |

## Bypass checklist: HYPOTHESES, none tested yet (Android 11 test phone)
"Pinned" means the owner pinned the borrowed app with Android's screen pinning (N22). "Guest" means a guest or secondary user where the phone offers one. Every "(P)" is a probe item.

| Surface | Tier A, same user, nothing enabled | Tier A, pinned (N22) or Guest | Tier B |
|---|---|---|---|
| Recents screen | Exposed | Pinned: hidden or disabled (P). Guest: separate user | Hidden in lock task (V-DOC) |
| Split-screen | Exposed | Pinned: blocked (P). Guest: separate | Blocked in lock task |
| Notification shade / quick settings | Exposed. Owner must hide content first (N01) | Pinned: differs from lock task (P). Guest: separate user, but the owner's lock-screen previews still show on the owner's user | Hidden or restricted per lock task features (V-DOC) |
| Share sheet / file picker | Exposed | Pinned: links inside the pinned app can open other apps (V-2nd). Guest: separate | Limited to allowlisted apps |
| Clipboard | Exposed. LendSafe can only advise clearing | Same | Same |
| Screenshots / screen recording | Not controllable by LendSafe | Same | VERIFY |
| Saved browser passwords, signed-in accounts | Exposed | Guest: separate user | Allowlisted apps only |
| Settings app | Reachable | Pinned: blocked until unpinned (P). Guest: reachable inside that user | Blocked in lock task |
| USB / ADB | Reachable if the owner left it on (N01 can detect) | Same | Restrictable (M) |
| Safe mode | Not controllable | Same | Restrictable (VERIFY) |
| Factory reset | Possible via Settings | Pinned: blocked until unpinned. Guest: reachable (Realme: guest mode cannot be removed, V-DOC) | Restrictable (VERIFY) |
| Force-stop / uninstall LendSafe | NOT preventable | Pinned: blocked until unpinned | Preventable |
| Date / time change | Mitigated by elapsedRealtime. Clock-based log time stamps are untrusted | Same | Lockable (VERIFY) |
| Battery saver / OEM task killers | Service may die. Session state must be persisted | Same | Partly mitigable |
| Reboot / power-off | Timer restarts from zero. Pinning ends (V-2nd). With a screen lock set the phone returns to the PIN screen, so the borrower is locked out. Without a lock it is exposed | Same | Lock task persistence: VERIFY |
| No screen lock set | Everything above is exposed. Force-lock only sleeps the screen (V-DOC) | Pinned: unpin needs no PIN | n/a. D-020 proposes refusing to lend in this state |
| Borrower knows the device PIN | Passes owner auth, unpin and unlock | Same | Same |
| Fingerprint or face already enrolled | Passes LendSafe owner auth. Adding a new one needs the PIN (M) | Same | Same |
| Deactivating LendSafe's device admin (only if E9 is adopted) | Friction, not prevention | Same | n/a |
| Any user updating apps for all users (Realme multi-user) | n/a | Exposure note (V-DOC) | Controlled |
| Switching users | n/a | Realme: switching is via the notification shade, not the lock screen (V-DOC). Whether switching back needs the owner's credential: OQ-10 | Controlled |
| External boot media | Laptops only | | Laptops only |

## Stage 1 to do
Full STRIDE table per component. Credential and recovery design with a proof the owner cannot be locked out. Malicious backup file and malicious policy file (Business). Rollback and downgrade of policy and log formats. Incident-response plan for LendSafe's own vulnerabilities (E7).
