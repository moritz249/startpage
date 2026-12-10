# Mono als Android-App mit echter Fokus-Sperre

Die App zeigt Mono (die Seite unter moritz249.github.io/startpage). In den Optionen unter **Timer → Sperre im Fokus** wählst du **Aus**, **Ablenkende Seiten** oder **Ganzes Gerät**. Bei „Ganzes Gerät“ kommt beim Druck auf Play eine Sicherheitsabfrage. Nach „Sperren“ ist das Handy bis zum Ende der Fokuszeit gesperrt:

- nur Aufgabe, Fortschrittsbalken und Minuten, schwarz und gedimmt
- „+ Neue Aufgabe“ geht, Board und Optionen nicht
- kein Home, kein App-Wechsel, keine Benachrichtigungen, kein Ein/Aus-Menü
- kein Internet (WLAN und mobile Daten laufen ins Leere)
- Neustart hilft nicht: Mono startet danach sofort wieder gesperrt; der abgesicherte Modus ist aus
- am Ende klingelt und vibriert es, danach ist alles wieder frei; die Pause startest du selbst
- „Ganzes Gerät“ gilt für einen Durchgang, danach springt die Auswahl zurück

## Nur ablenkende Seiten sperren

Milder und ohne Einrichtung als Geräteinhaber: Optionen → Timer → Sperre im Fokus → **Ablenkende Seiten**. Dann sind während jeder Fokuszeit YouTube, Twitch, Netflix, Prime Video, Instagram, TikTok, X, Reddit und Co. gesperrt, im Browser und in den Apps (welche Seiten, wählst du darunter selbst aus, auch eigene wie spiegel.de); das Handy bleibt sonst normal benutzbar. Anhalten hebt die Sperre nicht auf, sie endet mit der Fokuszeit.

Beim ersten Mal fragt Android, ob Mono ein VPN einrichten darf: „OK“. Unten erscheint dann kurz „Ablenkende Seiten gesperrt bis …“. Das VPN beantwortet nur die Namensauflösung (DNS), der übrige Verkehr geht wie immer direkt ins Netz. Wer in den Einstellungen ein festes „Privates DNS“ eingetragen hat, umgeht die Sperre.

## Installieren

`android/build/Mono.apk` aufs Handy kopieren und antippen (beim ersten Mal „Installation aus dieser Quelle erlauben“ bestätigen).

Ohne weitere Einrichtung sperrt Mono nur per „Bildschirm anheften“, das man wieder aufheben kann. Echt sperren kann eine App auf Android nur als **Geräteinhaber**. Das wird einmal per USB-Kabel eingerichtet.

## Einmalige Einrichtung als Geräteinhaber (Pixel)

1. **Alle Konten vom Handy entfernen** (Einstellungen → Passwörter, Passkeys und Konten → jedes Konto → Konto entfernen). Android erlaubt den Geräteinhaber nur ohne Konten. Fotos, Apps und Daten bleiben, nur die Anmeldung ist weg. Konten danach in Schritt 6 wieder hinzufügen.
2. **USB-Debugging an:** Einstellungen → Über das Telefon → 7× auf „Build-Nummer“ tippen. Dann Einstellungen → System → Entwickleroptionen → USB-Debugging an.
3. Handy per Kabel an den PC, auf dem Handy „USB-Debugging zulassen“ bestätigen.
4. Am PC (PowerShell, im Ordner `Startpage`; den ersten Befehl kannst du weglassen, wenn die App schon installiert ist):
   ```
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r android\build\Mono.apk
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell dpm set-device-owner app.mono.android/.AdminReceiver
   ```
   Erwartete Antwort: `Success: Device owner set to package app.mono.android`
5. Mono öffnen → Optionen → Timer → Sperre im Fokus → „Ganzes Gerät“.
6. Konten wieder hinzufügen. USB-Debugging kann wieder aus.

Dein Launcher (z. B. Zen Detox) bleibt dein Startbildschirm. Nur während der Sperre ist Mono der Startbildschirm, danach automatisch wieder deiner.

## Was trotzdem bleibt

- **Notruf:** Auf dem Sperrbildschirm (Display aus und wieder an) bleibt „Notruf“ erreichbar.
- **Hartes Neustarten:** Ein-Taste sehr lange halten erzwingt immer einen Neustart (das kann keine App verhindern). Danach ist Mono aber sofort wieder gesperrt, bis die Zeit um ist.
- **Anrufe und SMS** laufen übers Mobilnetz, nicht übers Internet. Anrufe können klingeln, du kommst aber nicht an die Telefon-App.
- **Echter Flugmodus:** Den darf auf Android keine App einschalten, auch nicht als Geräteinhaber. Stattdessen wird jeder Internetverkehr blockiert.

## Einrichtung wieder entfernen

In Mono: Optionen → Timer → „Sperre vom Gerät entfernen“ (nur zu sehen, wenn eingerichtet und gerade nicht gesperrt). Danach lässt sich die App normal deinstallieren. Während einer Sperre geht das bewusst nicht.

## Neu bauen

```
bash android/build.sh
```
Braucht nur das Android SDK (build-tools, platforms) und Java, kein Gradle. Ergebnis: `android/build/Mono.apk`. Zum Aktualisieren die neue APK antippen oder `adb install -r android\build\Mono.apk`; der Geräteinhaber bleibt.
