# AppFreezer

An original, from-scratch Android app for freezing background apps without
root, inspired by the general concept popularized by tools like Brevent —
built with a modern Jetpack Compose UI. **This is not the Brevent app or its
source code**; every file here was written independently for this project.

## Features

- **Home dashboard** — activation status at a glance, quick links to the
  other screens.
- **Activation** — four ways to grant the one-time permission, pick whichever
  fits:
  - **USB** — a single `adb shell sh <path>` command that runs a bundled
    `exec.sh` script (same shape as Brevent's classic setup), or the
    individual `pm grant` commands if you'd rather type them out.
  - **Wireless** — pair over Wi-Fi (`adb pair` / `adb connect`, Android 11+)
    then run the same single command, no cable at all.
  - **OTG (2nd phone)** — connect a second Android phone over USB‑OTG and
    run the command from any WebUSB-capable ADB tool in its browser (bring
    your own site, or any existing one).
  - **Shizuku** — if you already run [Shizuku](https://shizuku.rikka.app),
    AppFreezer can request permission directly through it instead of a
    fresh ADB step.
- **Apps** — lists installed apps and lets you force-stop / restrict any of
  them once activation is complete (tries the local grant first, falls back
  to Shizuku automatically if that's what got activated).
- **Shell** — a small in-app terminal that runs ordinary shell commands, with
  an optional toggle to route them through Shizuku when it's available.

## Why the ADB step exists

Android reserves some permissions (like force-stopping other apps) for
privileged/system holders and won't show a normal runtime permission dialog
for them. The `adb` shell identity is allowed to grant these, so the
one-time setup step asks you to run a couple of `pm grant` commands
yourself, once, outside the app. The app never tries to acquire these
permissions on its own.

## Building

The project is a standard Gradle/Android Studio project.

```bash
# Open in Android Studio and hit Run, or from the command line:
gradle assembleDebug
```

No Gradle wrapper jar is bundled (binary files can't be generated in the
environment this project was scaffolded in) — either open it in Android
Studio (which will offer to regenerate the wrapper), or run
`gradle wrapper` once you have Gradle installed locally, or just use a
system-installed `gradle` as shown above.

### CI

`.github/workflows/build.yml` builds both a debug and an unsigned release
APK on every push and uploads them as workflow artifacts — download them
from the **Actions** tab of your repo after pushing.

## Pushing to your own GitHub repo

```bash
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/<you>/<repo>.git
git push -u origin main
```

## Disclaimer

For use on devices you own or are authorized to manage. Force-stopping or
restricting other apps only works after you've explicitly completed the
activation step yourself.
