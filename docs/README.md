# Mono – Dokumentation

Mono ist eine minimale Aufgaben-App: eine Aufgabe groß in der Mitte, Fokus-Timer, Board mit Jetzt · Als Nächstes · Irgendwann.
Kostenlos, ohne Konto, offline. [App öffnen](https://moritz249.github.io/startpage/) · [Info & Downloads](https://moritz249.github.io/startpage/info/)

## Seiten

| Seite | Worum es geht |
|---|---|
| [Architecture](architecture.md) (Englisch) | Bausteine, wie sie zusammenhängen, Ordner im Repo, Grundsätze |
| [Web-App](web-app.md) | `deploy/index.html` von innen: Abschnitte, gespeicherte Daten, Sprachen, Updates |
| [Gestaltung](gestaltung.md) | Regeln für Oberfläche und Texte, Themes, Barrierefreiheit |
| [Apps und Fokus-Sperre](apps.md) | Android, Windows, Chrome-Erweiterung und die Schnittstelle `MonoAndroid` |
| [Entwickeln und veröffentlichen](entwickeln.md) | Lokal starten, testen, Version hochzählen, Apps bauen, ausliefern |
| [Sync-Format](sync-format.md) | Verschlüsselung, Server-API, Inhalt und Zusammenführen, mit [Testdaten](sync-testdata.json) |
| [Native App (Entwurf)](native-app.md) (Englisch) | Geplante iPhone-App: Stack, Anforderungen, Klassendiagramme, Abläufe |

## Weitere Texte im Repo

| Datei | Inhalt |
|---|---|
| [README.md](../README.md) | Kurzvorstellung, Technik, Downloads (Englisch) |
| [THEMES.md](../THEMES.md) | Alle Themes mit Farbwerten und Schriften |
| [PROMPT.md](../PROMPT.md) | Änderungsprotokoll (neueste Stände oben) und kompletter Code zum Weitermachen; ältere Angaben gelten nur, wo kein neuerer Stand etwas anderes sagt |
| [android/EINRICHTEN.md](../android/EINRICHTEN.md) | Android-App installieren und als Geräteinhaber einrichten |
| [windows/EINRICHTEN.md](../windows/EINRICHTEN.md) | Windows-App und Helfer einrichten |
| [chrome/EINRICHTEN.md](../chrome/EINRICHTEN.md) | Mono als neuer Tab und kleines Fenster in Chrome und Edge |
| [sync-worker/README.md](../sync-worker/README.md) | Sync-Server einrichten und hochladen |

## Wo finde ich …

- **wie eine Funktion genau arbeitet:** im Code, `deploy/index.html`; die Abschnitte sind mit `/* ---------- Name ---------- */` überschrieben, siehe [Web-App](web-app.md#abschnitte-im-skript).
- **warum etwas so ist:** in [PROMPT.md](../PROMPT.md) beim jeweiligen Stand.
- **was gerade offen ist:** [PROMPT.md](../PROMPT.md) (Web-App) und [native-app.md](native-app.md#8-open-questions) (native App).
