**Alpha zum Ausprobieren:** Mono als eigenes Fenster für Fedora 44 und neuer.

**Installieren:** RPM herunterladen, dann im Terminal:

```
sudo dnf install ~/Downloads/mono-todo-*.noarch.rpm
```

**Neu in 0.1.1:** Das Paket ist signiert. So prüfst du es vor dem Installieren:

```
sudo rpmkeys --import https://moritz249.github.io/startpage/download/mono-fedora.asc
rpmkeys -Kv ~/Downloads/mono-todo-*.noarch.rpm
```

Echt ist es, wenn die Zeile mit der Signatur mit `OK` endet und diesen Fingerabdruck zeigt: `@FINGERPRINT@`. 

**Ebenfalls neu:** Vollbild mit F11 oder dem Knopf in der Titelleiste. Im Vollbild führt der Mauszeiger am oberen Rand zum Knopf „Vollbild beenden“.

- Die Inhalte kommen von der Website und bleiben von selbst aktuell
- Die App hat einen eigenen Speicher und startet leer. Aufgaben kommen über Optionen → Sync hinein
- Nach dem ersten Start auch offline
- Keine Fokus-Sperre

**Bitte testen:** Benachrichtigung und Ton am Ende einer Fokuszeit, Symbol in der App-Übersicht, Aussehen der Titelleiste.

[Anleitung (Englisch)](https://github.com/moritz249/startpage/blob/main/linux/SETUP.md)
