# Mono as an Android app with a real focus lock

The app shows Mono (the page at moritz249.github.io/startpage). In the settings under **Timer → Lock during focus** you choose **Off**, **Distracting sites** or **Whole device**. With “Whole device”, pressing Play asks for confirmation. After “Lock”, the phone is locked until the focus time is over:

- only the task, progress bar and minutes, black and dimmed
- “+ New task” works, the board and settings don't
- no Home, no app switching, no notifications, no power menu
- no internet (Wi-Fi and mobile data go nowhere)
- restarting doesn't help: Mono comes back locked right away; safe mode is disabled
- at the end it rings and vibrates, then everything is free again; you start the break yourself
- “Whole device” applies to one round, then the choice switches back

## Block distracting sites only

Milder, and without the device owner setup: Settings → Timer → Lock during focus → **Distracting sites**. During every focus time, YouTube, Twitch, Netflix, Prime Video, Instagram, TikTok, X, Reddit and the like are blocked, in the browser and in apps (you choose which sites below, including your own such as spiegel.de); otherwise the phone works normally. Pausing does not lift the block; it ends with the focus time.

The first time, Android asks whether Mono may set up a VPN: “OK”. A short “Distracting sites blocked until …” then appears at the bottom. The VPN only answers name lookups (DNS); all other traffic goes straight to the network as usual. If you have set a fixed “Private DNS” in the settings, it bypasses the block.

## Install

Copy `android/build/Mono.apk` to the phone and tap it (the first time, confirm “Allow from this source”).

Without further setup, Mono can only lock via “screen pinning”, which can be undone. On Android, an app can only truly lock as **device owner**. That is set up once over a USB cable.

## One-time device owner setup (Pixel)

1. **Remove all accounts from the phone** (Settings → Passwords, passkeys & accounts → each account → Remove account). Android only allows a device owner when there are no accounts. Photos, apps and data stay; only the sign-in is removed. Add the accounts back in step 6.
2. **Turn on USB debugging:** Settings → About phone → tap “Build number” 7 times. Then Settings → System → Developer options → USB debugging on.
3. Connect the phone to the PC with a cable and confirm “Allow USB debugging” on the phone.
4. On the PC (PowerShell, in the `Startpage` folder; skip the first command if the app is already installed):
   ```
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r android\build\Mono.apk
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell dpm set-device-owner app.mono.android/.AdminReceiver
   ```
   Expected response: `Success: Device owner set to package app.mono.android`
5. Open Mono → Settings → Timer → Lock during focus → “Whole device”.
6. Add your accounts back. USB debugging can be turned off again.

Your launcher (e.g. Zen Detox) stays your home screen. Only during a lock is Mono the home screen; afterwards yours comes back automatically.

## What still works

- **Emergency calls:** On the lock screen (screen off and on again), “Emergency call” stays available.
- **Hard restart:** Holding the power button for a long time always forces a restart (no app can prevent that). Mono is locked again right afterwards until the time is up.
- **Calls and SMS** use the mobile network, not the internet. Calls can ring, but you can't get to the phone app.
- **Real airplane mode:** No app on Android may turn it on, not even as device owner. Instead, all internet traffic is blocked.

## Removing the setup

In Mono: Settings → Timer → “Remove lock from device” (only visible when set up and not currently locked). The app can then be uninstalled normally. During a lock this is deliberately not possible.

## Building

```
bash android/build.sh
```
Needs only the Android SDK (build-tools, platforms) and Java, no Gradle. Output: `android/build/Mono.apk`. To update, tap the new APK or run `adb install -r android\build\Mono.apk`; the device owner stays.
