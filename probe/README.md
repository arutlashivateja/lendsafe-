# LendSafe Probe: how to get it, install it and run it (zero budget)

This is a throwaway test app, not LendSafe itself. It answers the open questions in `docs/19-OPEN-QUESTIONS.md` that need a real phone: OQ-11, 12, 13, 15, 17, 21, 23 and 24, and parts of 10, 14 and 16. It has no INTERNET permission, so it cannot send anything anywhere. Its report lists no app names, accounts or personal content.

**Honest status:** I could not compile this here (the workspace has no Android SDK and cannot reach Google's servers). The first build on GitHub may fail on a small mistake. That is expected. If it does, copy the error text and send it to me and I will fix it.

## Part 1. Get the APK for free, without installing anything

You need a free GitHub account. Private repositories and a monthly allowance of free build minutes are included in the free plan (the allowance was 2,000 minutes a month at the time of writing, VERIFY). One build uses about 5 to 10 minutes.

1. Go to github.com, sign up if needed, then create a **New repository**. Name it `lendsafe`. Choose **Private**. Create it.
2. Unzip the file I sent you. On the new repository page choose **Add file > Upload files**. Drag in everything inside the unzipped folder: `.github`, `docs`, `probe`, `ci-fallback`, `.gitignore` and `README.md`. Wait for the upload to finish, then press **Commit changes**.
3. If the `.github` folder did not upload (some browsers skip it): choose **Add file > Create new file**, type the name `.github/workflows/build-probe.yml`, paste the text from `ci-fallback/build-probe.yml`, and commit.
4. Open the **Actions** tab. If GitHub asks, enable workflows. A run called `build-probe` starts by itself.
5. Wait for a green tick. If you see a red cross, open the run, copy the red error text and send it to me.
6. Open the finished run, scroll to **Artifacts**, and download `lendsafe-probe-apk`. Unzip it. The file inside is `app-debug.apk`.

Fallback if you prefer: install Android Studio (free, large download), open the `probe` folder, let it sync, and press Run with your phone connected by USB.

## Part 2. Install on the Realme

1. Copy `app-debug.apk` to the phone (USB cable file transfer is simplest).
2. Open it from the Files app. When Android asks, allow **Install unknown apps** for that Files app. Turn this off again afterwards.
3. If Play Protect warns that the app is unknown, choose **More details > Install anyway**. It is unknown because it is a test build you made yourself.
4. Open **LendSafe Probe** once. Opening it once matters: until then Android does not deliver the boot broadcast to it.

## Part 3. Run the tests (about 30 minutes of attention, plus one overnight)

Send me what is asked in each step. Use button 2 ("Copy report") and paste the report into the chat.

1. **Baseline.** Press Refresh, then Copy report. Paste it. This alone answers several questions.
2. **Force-lock (OQ-12).** Press "activate device admin" and accept. Press "LOCK NOW". The screen locks. Unlock it and tell me: did fingerprint or face work, or only the PIN? Then open Settings > Security (or search "device admin") and see whether you can deactivate LendSafe Probe there without entering the PIN. Then press "deactivate device admin" in the app.
3. **Screen pinning (OQ-14).** First turn on Screen pinning and "ask for PIN before unpinning" in Settings. Press "try startLockTask()". Describe the dialog. Try to leave the app by gesture. Try to open notifications. Unpin with and without the PIN. Press Refresh and copy the report.
4. **Unlock prompt (OQ-23).** Press "Biometric or PIN prompt test". Try your fingerprint, then cancel, then try the PIN. Copy the report.
5. **Reboot test (OQ-24).** Press "start a test session", then restart the phone. After you unlock it, open the app and copy the report. It tells us whether the boot broadcast arrived and whether the elapsed-time timer broke.
6. **Overnight heartbeat (OQ-15).** Press "Heartbeat service: start". Leave the phone with the screen off for 8 hours, plugged in or not (tell me which). In the morning open the app and copy the report.
7. **Second phone.** Repeat steps 1 to 5 on any borrowed phone of a different brand. One brand is not enough for any gate.

## Part 4. Clean up

Uninstall LendSafe Probe. Turn off "Install unknown apps" for the Files app. Turn off USB debugging if it is still on.

## Notes
- The APK is signed with a temporary debug key. Each new build has a different key, so uninstall the old probe before installing a new one.
- It targets Android 13 (API 33) on purpose, so it behaves like an older app for some new Android rules. That is fine for a probe.
- No third-party libraries are used.
