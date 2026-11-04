# 02 Capability Matrix (Android first)

Version 0.2-draft | Date 2026-11-03 | Status: Draft | Last updated by: Stage 0 (checkpoint 2, merged)

Evidence codes are defined in 00 (V-DOC, V-2nd, M, P). Labels are preliminary. Windows, macOS and iOS are intentionally not researched in Stage 0.

## Android (Tier A = ordinary device, Tier B = Device Owner / Profile Owner)
| Capability (OS feature) | Tier A | Tier B | Evidence | Main bypass / limit |
|---|---|---|---|---|
| Owner authentication (BiometricPrompt + Keystore) | ENFORCED for LendSafe access only | Same | M, P (OQ-23) | Borrower knows the device PIN, or a fingerprint or face is already enrolled. Adding one needs the PIN (M) |
| Timer in own app (SystemClock.elapsedRealtime) | PARTIAL: clock changes do not affect it, but it restarts from zero at reboot and the process can be killed | Same, plus time settings lockable (M) | M, P | Reboot, force-stop, OEM battery killers (Realme documented, V-2nd, dontkillmyapp.com: no developer-side fix known) |
| Session restore after reboot (boot broadcast) | PARTIAL: reliability on Realme unknown | Same | M, P (OQ-24) | OEM auto-launch and background settings can block it (Realme support page, V-DOC) |
| App picker: scoped `<queries>` for MAIN + LAUNCHER apps | OK, likely lists launchable apps without QUERY_ALL_PACKAGES | Same | V-DOC (package visibility limits since Android 11, Play policy page), M (exact mechanism), P (OQ-11) | Apps with no launcher activity are not listed |
| QUERY_ALL_PACKAGES | Allowed in APK builds. On Play needs a declaration and a permitted use | Same | V-DOC | Play's listed permitted uses are device search, antivirus, file managers and browsers. LendSafe is not an obvious fit |
| Lock task mode (allowlisted apps; home, recents, notifications hidden) | NOT POSSIBLE: only DPC-allowlisted apps get it. Otherwise startLockTask() becomes screen pinning | ENFORCED: DPC calls setLockTaskPackages(). setLockTaskFeatures() on Android 9+ | V-DOC | Needs Device Owner (or an affiliated profile owner). Factory reset, safe mode, ADB unless restricted |
| Screen pinning (user-initiated) | PARTIAL: owner pins the borrowed app by hand. LendSafe can guide and check, not pin other apps | Superseded by lock task | V-DOC (pinning vs lock task distinction), V-2nd (exit gesture, PIN-before-unpin, restart ends pinning, CVE-2021-0472), P (OQ-14) | Exit by gesture. Without a device lock anyone can unpin. Links inside the pinned app can open other apps (V-2nd). Unpatched builds may have a PIN bypass (V-2nd) |
| Multiple users / Guest user | PARTIAL: guided only, OEM dependent. Realme UI 2.0+: Settings > Users & accounts > Multiple users, "not all models", up to 3 users + 1 guest, calls and SMS off by default for non-owners, switching from the notification shade, not the lock screen | Device Owner often restricts adding users. Creating users may need the DPC (V-2nd) | V-DOC (Realme support), P (OQ-10) | Any user can update apps for all users (Realme doc). Whether switching back needs the owner's credential: OQ-10 |
| Work profile created by LendSafe as Profile Owner | PARTIAL: isolates only apps installed inside it (fresh installs with separate data, V-2nd). Does not hide the personal side. Needs device support (encryption, OEM) | ENFORCED as one managed profile | V-DOC (provisioning docs describe profile-owner provisioning by intent), M (ACTION_PROVISION_MANAGED_PROFILE, isProvisioningAllowed), V-2nd (Shelter, Island, Insular), P (OQ-13). Android 12+ behavior for third-party DPC-first provisioning: VERIFY | Borrower can leave the profile and use the personal side |
| Pause a work profile (quiet mode) | NOT POSSIBLE for LendSafe itself. Callable only by the foreground default launcher or an app holding MANAGE_USERS or MODIFY_QUIET_MODE. The user can pause it through launcher or OEM UI (P) | Same unless a DPC route exists (VERIFY) | V-DOC (API reference mirror) | When paused, apps in the profile do not run or notify (V-DOC). Resuming may ask for a credential |
| Force-lock via an ordinary device admin (lockNow) | PARTIAL candidate: caller needs an active device admin that declared the force-lock policy, not Device Owner. After the call the device must be unlocked with PIN, pattern or password. If no lock type is set it only sleeps | ENFORCED | V-DOC (AOSP javadoc commit, Android version of that commit unknown), P (OQ-12), M (deprecation status of device-admin policies on Android 11) | Owner must activate the admin in Settings. The user can deactivate it there. It gives an action (lock), not a trigger (no way to detect unauthorized access) |
| Suspend or hide packages, user restrictions | NOT POSSIBLE | ENFORCED per OEM | V-2nd, M (OQ-19) | ADB, safe mode, factory reset unless restricted |
| Prevent uninstall of LendSafe | NOT POSSIBLE (an active device admin adds friction only, OQ-12) | ENFORCED | M | |
| Block unknown sources | NOT POSSIBLE | ENFORCED | M | Per-app setting on Android 8+ |
| Block safe boot, factory reset, ADB, time change | NOT POSSIBLE | ENFORCED per OEM | M, P | |
| Device Owner via ADB (`dpm set-device-owner`) | n/a | Works only with no accounts and no secondary users, including cloned apps or kids space. A SIM-added hidden account blocked it in one community report. One DO only | V-2nd (several consistent sources), P (OQ-20) | A testing route, not a production method. Factory reset removes it. Do not run on the daily phone (D-016) |
| Device Owner enrollment for production | n/a | QR, NFC or zero-touch at first setup. On Android 12+ the managed-device intent changed: the DPC must handle ACTION_GET_PROVISIONING_MODE and ACTION_ADMIN_POLICY_COMPLIANCE | V-DOC (Android 12 work page, Korean edition), V-2nd | Factory-fresh device normally required |
| Install and permission observation | PARTIAL: package-added events only while the app is alive, after the fact | Tier B can block unknown sources and installs | V-DOC (visibility limits), M, P (OQ-18) | A killed app sees nothing |
| Read protection status (screen lock, encryption, ADB, developer options) | ENFORCED as read-only checks | Same | M, P (OQ-16, OQ-17) | Lock-screen notification preview setting is OEM specific |
| Hash-chained event log | PARTIAL | PARTIAL | design | Clear Data or uninstall wipes it on Tier A |
| Screenshot block on LendSafe's own windows (FLAG_SECURE) | Own screens only. NOT POSSIBLE for other apps | Same | M | |
| Clipboard clear | PARTIAL | PARTIAL | M, VERIFY (OQ-21) | Android 10+ limits background clipboard access |
| Play Protect status | VERIFY | VERIFY | OQ-22 | Do not claim integration (L05) |
| Accessibility or overlay soft guard (Tier C) | Not planned | | V-DOC (Play Accessibility API policy) | Bypassable, Play policy risk |
| Scheduling (AlarmManager, WorkManager) | PARTIAL | PARTIAL | M, V-DOC (Realme background settings), P | Realme: per-app battery management, power saving modes can disrupt background work |
| Distribution: unverified APK sideload | Works today | Same | V-DOC (Google developer verification FAQ, read 2026-11-03) | See D-014 |

## Developer verification facts (V-DOC, Google FAQ, read 2026-11-03)
- Full Distribution account: US$25 fee. Limited Distribution account: no fee, no ID check, up to 20 devices, announced for August 2026 (confirm it is live).
- 30 Sep 2026 deadline applies only to participating stores in select regions. Other stores and direct sideloading are not yet affected.
- Global rollout in 2027. ADB installs stay allowed. An advanced install flow for unverified apps was announced for August 2026.
- The FAQ does not name India. Other (secondary) sources list the first wave as Brazil, Indonesia, Singapore and Thailand.

## Other platforms (deferred)
| Platform | Mechanisms to evaluate | State |
|---|---|---|
| Windows | Standard and guest accounts, Assigned Access, AppLocker, Home vs Pro limits | VERIFY at v1.2 (OQ-60) |
| macOS | Standard accounts, Screen Time, MDM | VERIFY at v1.3 |
| iOS | Screen Time / Family Controls (entitlement, opaque app picker), supervised MDM | VERIFY at v2.0. Install monitoring and malware detection NOT POSSIBLE |

## Sources used in Stage 0
- AOSP javadoc commit for DevicePolicyManager.lockNow() (caller requirement, strong auth after lock, no-lock case)
- UserManager.requestQuietModeEnabled reference (API reference mirror: callers, API levels, effect on a work profile)
- Android lock task and COSU documentation mirrors; Android provisioning documentation; Android 12 work page (Korean edition)
- Device Owner via ADB: Android source comments, testing-setup docs, vendor MDM guides, community reports
- Google Play Help: QUERY_ALL_PACKAGES, restricted permissions, Accessibility API policy
- Google developer verification FAQ (Android Developer Console help and developer.android.com)
- Android Open Source Project: Private Space
- realme support pages (Multiple users, background activity); dontkillmyapp.com (realme)
- Screen pinning behavior: MDM vendor guides (ManageEngine, Hexnode) and CVE-2021-0472 listings. Vendor sources are secondary
