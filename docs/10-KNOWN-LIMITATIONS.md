# 10 Known Limitations (public, plain language)

Version 0.2-draft | Date 2026-11-03 | Status: Draft | Last updated by: Stage 0 (checkpoint 2, merged)

This text is written for the people who will use LendSafe. It will change as each stage verifies what is true. Nothing here has been tested on a device yet.

## What LendSafe is
LendSafe helps you prepare to hand your phone to someone else. It uses Android's own features (guest user, screen pinning, work profile where your phone offers them), checks your settings, keeps a timer and keeps a record. It is not a safe, and it is not an antivirus.

## Who it protects you from
Curious friends, relatives, children, colleagues, customers, technicians and temporary staff who are not trying to break into your phone with special skills.

## Who it does not protect you from
Someone with physical access and technical skill, targeted attacks, malware already on your phone, or a damaged or modified operating system. Someone who knows your phone PIN, or has the phone in hand for long enough with the right skill, can get around anything LendSafe does.

## What each label means
- ENFORCED: Android itself stops it on this phone.
- PARTIAL: it lowers the risk but can be bypassed. The bypasses are listed beside the feature.
- NOT POSSIBLE: it cannot be done honestly on this phone. We will not pretend.

A "container" is a list of rules unless Android itself separates the apps and data (a guest user or a work profile). The app always tells you which one you have.

## Things LendSafe cannot do on an ordinary phone (current understanding)
- Stop someone from opening another app.
- Create a second copy of your existing apps with their existing data.
- Stop someone from uninstalling LendSafe, clearing its data, force-stopping it, or factory-resetting the phone.
- Block app installs, or see them while LendSafe is not running.
- Protect your clipboard, screenshots or notification content. It can only remind you to hide them.
- Detect malware. Any alert comes from what Android reports and is labelled "limited detection".
- Detect that someone is using your phone without permission. Android gives no such signal to an ordinary app.
- Stop someone from changing the clock. The timer does not depend on the clock, but the time stamps in the event log can still be wrong.
- Replace your phone's lock screen. LendSafe never holds the only key to your phone.
- Find, lock or wipe your phone remotely without the internet. Use your phone maker's or Google's service.

## If the phone restarts or the battery dies
The session timer is lost. The session ends and the phone returns to its own PIN screen. If your phone has a screen lock, whoever is holding it needs your PIN. If it has no screen lock, nothing protects it, so LendSafe will ask you to set one before lending (proposed, D-020).

## Things that depend on your phone brand
Some phone makers hide or remove Multiple users or Guest. Some stop background apps aggressively, which can stop LendSafe's timer. LendSafe will tell you what it found on your phone.

## Stronger protection (Business, managed phones)
On phones that a business sets up and owns, LendSafe can use Android's management features to lock a phone to chosen apps and block installs. This needs a factory-fresh phone and a setup process. It cannot be added to a customer's own phone.

## Liability wording
To be drafted with a lawyer (OQ-42). Placeholder: LendSafe reduces exposure but does not guarantee that data cannot be accessed.
