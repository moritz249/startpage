# Mono for Windows with a focus lock

`windows/build/Mono/` contains the app: **MonoLock.exe** and three WebView2 files from Microsoft. Copy the folder to a permanent place (e.g. `C:\Users\<you>\Mono`) and start `MonoLock.exe`; you can also pin a shortcut to Start or the taskbar. Nothing to install: .NET Framework 4.8 and the WebView2 runtime are already part of Windows 11.

On first start, Windows SmartScreen may warn (“Windows protected your PC”) because the app is not signed: “More info” → “Run anyway”.

## Lock during focus

Settings → Timer → **Lock during focus**, three options:

- **Off**
- **Distracting sites:** during every focus time, YouTube, Twitch, Netflix, Prime Video, Instagram, TikTok, X, Reddit and the like are blocked, in every browser and app. You choose which sites below (highlighted = blocked); add your own sites such as spiegel.de in the field below that. Otherwise the PC works completely normally, and Mono stays a normal window. Pausing does not lift the block; it ends with the focus time. A short “Distracting sites blocked until …” appears at the bottom, or a message that it didn't work.
- **Whole device:** applies only to the next focus, Play asks first. Until the focus time is over:
  - only the task, progress bar and minutes, black; other screens black
  - “+ New task” works, the board and settings don't
  - Windows key, Alt+Tab, Alt+F4, Ctrl+Esc and Ctrl+Shift+Esc do nothing; Mono always stays in front
  - Ctrl+Alt+Del: Task Manager, Sign out, Change a password, Switch user and Shut down are hidden
  - no internet (firewall rule “MonoLock Fokus”)
  - restarting doesn't help: after signing in, Mono comes back locked right away, with the remaining time
  - changing the clock doesn't help: the remaining time runs on a stopwatch
  - at the end an alarm sounds, then everything is back to normal; the choice switches back

## Allow once (helper)

Blocking sites (`hosts` file) and the internet block need admin rights. So the first time, Windows asks once, even if your account is not an admin and you confirm with a separate admin account. Mono then sets up a small helper:

- a copy of Mono in `C:\Program Files\MonoLock` (only an admin can change anything there)
- a task “MonoLockHelper” that starts at boot with system rights and waits in the background
- Mono only writes the end time of the lock to `C:\ProgramData\MonoLock`; the helper adds the `hosts` entries or the firewall rule and removes them again at the end

After that, Windows doesn't ask again. If you decline, “Whole device” still locks, but internet and user switching stay open; “Distracting sites” then blocks nothing.

**Remove the helper** (PowerShell as administrator):
```
schtasks /end /tn MonoLockHelper; schtasks /delete /f /tn MonoLockHelper
Remove-Item -Recurse "C:\Program Files\MonoLock", "C:\ProgramData\MonoLock"
```

## What still works

- **Ctrl+Alt+Del** cannot be disabled by any app. What remains there is “Lock” and “Cancel”; after unlocking, Mono is in front again.
- **Holding the power button** forces a restart. Mono is locked again right afterwards.
- **With enough effort** (safe mode, another admin account), the admin of their own PC can always get out. Quitting on a whim doesn't work.
- If Windows Firewall is turned off, the internet block has no effect.

## If something gets stuck

Mono cleans up leftovers itself on the next start (policies, autostart). The helper removes the `hosts` entries and the firewall rule as soon as the time is up, after 3 hours at the latest, and cleans up at boot.

## Building

```
bash windows/build.sh
```
Needs only Windows (the built-in C# compiler) and Node for the icon. Downloads WebView2 from NuGet the first time. Output: `windows/build/Mono/`.
