# Forschung hinter Mono

[← Dokumentation](README.md)

Stand: 23.12.2026. Hier steht, auf welche Studien sich Mono stützt, wie sicher das ist und was daraus für die App folgt.
Diese Seite ist die einzige Stelle dafür. Ideen, die noch nicht eingeplant sind, stehen in [ideas.md](ideas.md) (Englisch).

## Das Wichtigste

1. **Ein konkreter Plan macht den Kopf frei.** Belegt ist der Plan (wann, wie), nicht das bloße Aufschreiben.
2. **Eine Sache gleichzeitig** ist gut begründet, stützt sich aber auf wenige Laborstudien.
3. **Beim Timer ist die Lage gemischt.** Deshalb bleibt er abschaltbar, und die Längen sind einstellbar.
4. **Ein verpasster Tag schadet einer Gewohnheit kaum.** Deshalb gibt es keine Streaks.
5. **Eine Studie zu Mono selbst oder einer App genau dieser Art kennen wir nicht.** Alle Folgerungen für die App sind
   unsere Übertragung, kein Studienergebnis.

## So liest du die Tabellen

| Sicherheit | Bedeutung |
|---|---|
| **gut** | Meta-Analyse oder mehrere Experimente zeigen in dieselbe Richtung |
| **mittel** | Einzelne Experimente oder große Beobachtungsstudien, mit klaren Lücken |
| **schwach** | Sehr kleine, einzelne oder widersprüchliche Studien |

Die Einstufung ist unsere eigene Einschätzung, keine offizielle Bewertung. Die Nummern [1] bis [22] führen zu den
[Quellen](#quellen).

## Kernfunktionen

| Funktion | Was die Forschung zeigt | Sicherheit | Grenzen | Folge für Mono |
|---|---|---|---|---|
| **Gedanken ins Board ablegen** | Unerledigte Ziele stören beim Lesen und bei anderen Aufgaben. Ein konkreter Plan hebt das auf [1]. | mittel | Untersucht wurde der Plan, nicht das Ablegen allein. | Umgesetzt: „Als Nächstes“ und „Irgendwann“, dazu Fälligkeitsdatum mit Erinnerung (Version 134) und Datum beim Tippen (Version 137). |
| **Eine Aufgabe groß** | Nach einem Wechsel hängen Gedanken an der alten Aufgabe fest, und die neue leidet, vor allem wenn die alte unfertig ist [2]. | mittel | Zwei Experimente, eine Autorin. | Umgesetzt: Start zeigt genau eine Aufgabe. |
| **Notiz beim Wechseln** | Wer beim Unterbrechen kurz plant, wie es später weitergeht, ist bei der nächsten Aufgabe besser bei der Sache [3]. | mittel | Vier Studien, zwei davon mit 66 und 44 Studierenden. Ob die unterbrochene Aufgabe danach besser läuft, wurde nicht getestet. | Umgesetzt: Beim Wechseln bietet Mono „Hier mach ich weiter“ an, freiwillig und nur nach mindestens einer Minute im Fokus (Version 140). |
| **Fokus-Timer** | Feste Pausen: weniger müde und abgelenkt, gleich viel geschafft in kürzerer Zeit [4]. Eine andere Studie: Müdigkeit steigt mit Pomodoro schneller, am Ende kein Unterschied bei Leistung oder Flow [5]. | schwach | 87 und 94 Studierende, ein Tag bzw. zwei Stunden. Die Ergebnisse widersprechen sich teilweise. | Umgesetzt: abschaltbar, Längen einstellbar, die Pause startet nie von selbst. |
| **Fokus-Sperre** | Mit Website-Blocker länger konzentriert und nach eigener Einschätzung produktiver [6]. Zwei Wochen ohne mobiles Internet: bessere Aufmerksamkeit, psychische Gesundheit und Wohlbefinden [7]. | mittel | [6]: 32 Personen, manche machten keine Pausen mehr und hatten mehr Stress. [7]: Nur 25,5 % hielten sich daran, die meisten waren schon vorher motiviert. | Umgesetzt: freiwillig und an die Fokuszeit gekoppelt. Pausen nicht wegsperren. |
| **Routinen mit Auslöser** | Wenn-dann-Pläne helfen, Ziele zu erreichen: d = 0,65 in 94 Tests [8]. Die neuere Auswertung mit 642 Tests findet je nach Ergebnis 0,27 bis 0,66 [9]. | gut | 0,65 liegt am oberen Ende. Am besten wirken echte Wenn-dann-Sätze und hohe Motivation. | Umgesetzt: Routinen haben ein „Wann“ („Nach dem Aufstehen“). |
| **Keine Streaks** | Bis etwas zur Gewohnheit wird, dauert es im Median 66 Tage (18 bis 254). Ein einzelner verpasster Tag hat keine längerfristigen Folgen [10]. | mittel | Das Modell passte nur bei 39 von 82 Personen gut. Viele verpasste Tage schaden durchaus. | Umgesetzt: kein Zähler, der auf null springt. |
| **Gut lesbare Schriften** | Schriften für Legasthenie wie OpenDyslexic verbessern Tempo und Genauigkeit beim Lesen im Schnitt nicht: g = −0,04 [22]. | gut | Untersucht wurden Kinder mit Legasthenie. Atkinson und Lexend sind nicht genannt, die Vorliebe Einzelner bleibt offen. | Umgesetzt: als freie Wahl, ohne Versprechen. Der i-Text nennt das Ergebnis. |

## Routine-Vorlagen

| Vorlage | Was die Forschung zeigt | Sicherheit | Grenzen |
|---|---|---|---|
| **Morgens** (Tageslicht) | Mehr Zeit draußen bei Tageslicht geht mit besserer Stimmung und besserem Schlaf einher [11]. | mittel | Beobachtung an über 400.000 Personen. Ein Zusammenhang, kein Beweis für die Ursache. |
| **Morgens** (wann und wo?) | Wenn-dann-Pläne, siehe oben [8][9]. | gut | – |
| **Kurze Pause** | Mehr Energie (d = 0,36) und weniger Müdigkeit (d = 0,35) [12]. | gut | Die Leistung steigt insgesamt nicht nachweisbar (d = 0,16). |
| **Bewegungsrunde** | Schon die halbe empfohlene Bewegungsmenge geht mit 18 % weniger Depressionsrisiko einher [13]. Gehen senkt depressive und ängstliche Symptome [14]. | mittel | [13] ist Beobachtung. In [14] ist Gehen besser als nichts tun, aber nicht besser als andere aktive Angebote. |
| **Durchatmen** | Atemübungen senken Stress leicht bis mittel (g = −0,35) [15]. Eine Übersicht rät von Einheiten unter 5 Minuten ab [16]. | mittel | Alle Stress-Studien in [15] hatten ein erhöhtes Verzerrungsrisiko. Mindestens 5 Minuten zu üben hing in [16] aber nicht nachweisbar mit der Wirkung zusammen. Die „6 Atemzüge pro Minute“ haben wir nicht einzeln belegt. |
| **Abend** (feste Zeit) | Frühe und regelmäßige Schlafzeiten gehen mit besserer Gesundheit einher [17]. | mittel | 41 Studien, Qualität der Belege „sehr niedrig“ bis „moderat“. |
| **Abend** (To-do-Liste für morgen) | Wer sie 5 Minuten lang schrieb, schlief etwa 9 Minuten schneller ein als mit einer Liste erledigter Dinge [18]. | schwach | 57 junge Erwachsene, eine Nacht im Schlaflabor. |
| **Abend** (drei gute Dinge) | Dankbarkeitsübungen heben das Wohlbefinden ein wenig (g = 0,19) [19]. | gut | Der Effekt ist klein, deshalb ist der Schritt optional. |

**Ohne Studie:** „Vor dem Fokus“, „Feierabend“ (Cal Newport) und „Wochenrückblick“ (David Allen, GTD) sind bewährte
Methoden. Die Abläufe nach Franklin, Ferriss, Huberman und Gates zeigen nur, was die Personen selbst beschreiben. Zum späten
Kaffee bei Huberman: Eine Übersicht findet keinen Beleg, dass Warten ein Nachmittagstief verhindert [20].

Die Minuten in den Vorlagen sind geschätzt, wo keine Studie eine Dauer nennt.

## Bei der Prüfung korrigiert

Am 23.12.2026 haben wir jede Quelle noch einmal gegen Abstract oder Volltext gelesen. Das hat sich gegenüber den alten Notizen geändert:

- **Zeigarnik-Effekt:** Früher stand er in den Notizen als Begründung fürs Ablegen. Eine Meta-Analyse von 2025 findet aber keinen
  Gedächtnisvorteil für unerledigte Aufgaben, nur die Neigung, sie wieder aufzunehmen [21]. Wir berufen uns deshalb nur noch auf [1].
- **„Ablegen allein hilft schon“** ist gestrichen. Das zeigt [1] nicht.
- **Blocker und Stress:** Dass manche mit Blocker mehr Stress hatten [6], fehlte bisher.
- **Wenn-dann-Pläne:** Die neuere und größere Auswertung [9] ist dazugekommen.

## Quellen

„Gelesen“ sagt, worauf sich die Angaben oben stützen. „Volltext“ heißt: in den relevanten Teilen, nicht Wort für Wort.

| Nr. | Quelle | Art | Gelesen |
|---|---|---|---|
| 1 | Masicampo & Baumeister 2011, [Consider it done!](https://pubmed.ncbi.nlm.nih.gov/21688924/) | Experimente | Abstract |
| 2 | Leroy 2009, [Why is it so hard to do my work?](https://ideas.repec.org/a/eee/jobhdp/v109y2009i2p168-181.html) | 2 Experimente | Abstract |
| 3 | Leroy & Glomb 2018, [Tasks Interrupted](https://ideas.repec.org/a/inm/ororsc/v29y2018i3p380-397.html) ([Bericht der Universität](https://www.washington.edu/news/?p=56143)) | 4 Studien | Abstract, Bericht |
| 4 | Biwer u. a. 2023, [Comparing “Pomodoro” breaks and self-regulated breaks](https://cris.maastrichtuniversity.nl/en/publications/understanding-effort-regulation-comparing-pomodoro-breaks-and-sel) | Experiment, n = 87 | Abstract |
| 5 | Smits u. a. 2025, [Self-Regulated, Pomodoro, and Flowtime Break-Taking](https://pmc.ncbi.nlm.nih.gov/articles/PMC12292963/) | Experiment, n = 94 | Volltext |
| 6 | Mark, Iqbal & Czerwinski 2017, [How Blocking Distractions Affects Workplace Focus](https://www.microsoft.com/en-us/research/?p=452322) | Feldstudie, n = 32 | Abstract |
| 7 | Castelo u. a. 2025, [Blocking mobile internet on smartphones](https://academic.oup.com/pnasnexus/article/4/2/pgaf017/8016017) | Randomisierte Studie, n = 467 | Volltext |
| 8 | Gollwitzer & Sheeran 2006, [Implementation intentions and goal achievement](https://kops.uni-konstanz.de/entities/publication/2e749bfb-8533-437c-8203-7e788c910c5f) | Meta-Analyse, 94 Tests | Abstract |
| 9 | Sheeran, Listrom & Gollwitzer 2024, [The when and how of planning](https://kops.uni-konstanz.de/handle/123456789/69905) | Meta-Analyse, 642 Tests | Abstract |
| 10 | Lally u. a. 2010, [How are habits formed](https://core.ac.uk/download/70653523.pdf) | Beobachtung über 84 Tage, n = 96 | Volltext |
| 11 | Burns u. a. 2021, [Time spent in outdoor light](https://pubmed.ncbi.nlm.nih.gov/34488088/) | Beobachtung, UK Biobank | Abstract |
| 12 | Albulescu u. a. 2022, [“Give me a break!”](https://doi.org/10.1371/journal.pone.0272460) | Meta-Analyse, n = 2.335 | Volltext |
| 13 | Pearce u. a. 2022, [Physical Activity and Risk of Depression](https://pubmed.ncbi.nlm.nih.gov/35416941/) | Meta-Analyse von Beobachtungsstudien, n = 191.130 | Volltext |
| 14 | Xu u. a. 2024, [The Effect of Walking on Depressive and Anxiety Symptoms](https://pmc.ncbi.nlm.nih.gov/articles/PMC11287235/) | Meta-Analyse, 75 randomisierte Studien | Volltext |
| 15 | Fincham u. a. 2023, [Effect of breathwork on stress and mental health](https://doi.org/10.1038/s41598-022-27247-y) | Meta-Analyse, 12 Studien zu Stress | Volltext |
| 16 | Bentley u. a. 2023, [Breathing Practices for Stress and Anxiety Reduction](https://pmc.ncbi.nlm.nih.gov/articles/PMC10741869/) | Systematische Übersicht, 58 Studien | Volltext |
| 17 | Chaput u. a. 2020, [Sleep timing, sleep consistency, and health in adults](https://pubmed.ncbi.nlm.nih.gov/33054339/) | Systematische Übersicht, 41 Studien | Abstract |
| 18 | Scullin u. a. 2018, [The Effects of Bedtime Writing on Difficulty Falling Asleep](https://pmc.ncbi.nlm.nih.gov/articles/PMC5758411/) | Experiment im Schlaflabor, n = 57 | Volltext |
| 19 | Choi u. a. 2025, [Gratitude interventions on well-being across cultures](https://doi.org/10.1073/pnas.2425193122) | Meta-Analyse, n = 24.804 | Abstract |
| 20 | Antonio u. a. 2024, [Common questions and misconceptions about caffeine](https://pmc.ncbi.nlm.nih.gov/articles/PMC10930107/) | Übersicht | Volltext |
| 21 | Ghibellini & Meier 2025, [Interruption, recall and resumption](https://ideas.repec.org/a/pal/palcom/v12y2025i1d10.1057_s41599-025-05000-w.html) | Meta-Analyse | Abstract |
| 22 | Azzarello u. a. 2026, [Does font improve reading in dyslexic children?](https://strathprints.strath.ac.uk/id/eprint/97732) | Meta-Analyse, 15 Studien, n = 688 | Abstract |

## Neue Erkenntnis eintragen

1. Quelle in der Quellen-Tabelle mit der nächsten Nummer anhängen und oben den Satz „[1] bis [22]“ anpassen. Bestehende Nummern nicht ändern.
2. Aussage, Sicherheit, Grenzen und Folge in die passende Tabelle schreiben, mit Nummer.
3. Nur eintragen, was im Abstract oder Volltext wirklich steht, und bei „Gelesen“ angeben, was davon gelesen wurde.
4. Widerspricht eine neue Studie einer alten, beide nennen und die Sicherheit anpassen.
