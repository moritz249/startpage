# Ideas and research

[← Documentation](README.md)

As of 12 Dec 2026. Ideas that are recorded but not scheduled, and the research behind Mono's core features.
Apart from routines, nothing here is implemented yet. Planning for the native app is in [native-app.md](native-app.md).

## 1. Routines

Prompted by the app *Routinery* (12 Dec 2026). **In the web app since 18 Dec 2026** (version 77): Routines tab on the
iPhone, “Routines” in the board header and on the home screen (once there is one), key R; run view step by step with its
own timer; synced ([sync-format.md](sync-format.md#5-payload)). The Kotlin core merges them; the native apps don't show them yet.

- **Part of Mono, not a separate app.** Mono stays simple; routines are optional. Anyone who creates none sees nothing of them.
- **A routine is a task with steps**, optionally with a duration per step. Unlike a normal task it does not disappear when
  completed; it stays to be used again.
- **Its own Routines tab**, separate from the board (board = one-off tasks, routines = recurring). The tab is the library:
  build your own routines, perhaps start from templates.
- **Running one:** start it in the tab → it runs step by step in the large focus view, with the timer.
- **A fixed trigger** (“after getting up”) when creating a routine, see the research below. **No strict streaks** that drop to
  zero after one missed day.
- **Routines are synced** (decided 12 Dec 2026). The [sync format](sync-format.md) has to be extended so that older
  clients (web or app without routines) don't destroy the data.

**Compatibility (being solved):** the web app used to build its payload from a fixed list of fields and would have
deleted `routines` from the server on its next save. Since 13 Dec 2026 ([PR #4](https://github.com/moritz249/startpage/pull/4))
it keeps unknown fields, sends them back unchanged and writes a version field `v`
([sync-format.md](sync-format.md#5-payload)). Installed PWAs only pick this up after their next update, so routines
should ship some time after that.

Open: do routines belong in the iPhone MVP, or after it?

## 2. Ideas from the research

- **“I'll continue here” note.** When the Now task is switched without being completed, optionally note one line on where to
  pick up. Basis: ready-to-resume plans reduce attention residue (Leroy & Glomb).
- **“Keep going in flow” option for the timer.** Instead of a forced break at the end of a focus phase, allow continuing.
  Basis: mixed results on fixed Pomodoro breaks (Biwer et al. 2023, Smits et al. 2025).
- **Optional “when” for Next/Someday.** A rough plan for an open task removes the intrusive thoughts it causes
  (Masicampo & Baumeister 2011).

## 3. Research

Summary: the three core ideas (offload thoughts, one thing at a time, block distractions) are well supported. For the timer
the picture is mixed, so it stays flexible. There is no study of an app exactly like Mono; many studies are lab or small field
studies, so the numbers should not be over-interpreted.

| Mono feature | What the research says | Consequence for the design |
|---|---|---|
| **Thoughts into the backlog** | Unfinished tasks cause intrusive thoughts and worse performance on other tasks (Zeigarnik effect). A concrete plan for the unfinished task removes this (Masicampo & Baumeister 2011). | Writing it down already helps; a rough plan (when/how) helps most. Next/Someday point that way; maybe add an optional “when”. |
| **One thing, large** | After switching tasks, “attention residue” remains, especially from unfinished tasks, and the next task suffers (Leroy 2009). A short ready-to-resume plan at an interruption reduces it (Leroy & Glomb). | Confirms “only one thing”. New idea: the “I'll continue here” note. |
| **Focus timer** | Fixed Pomodoro breaks: better mood, same amount done in less time (Biwer et al. 2023). Another study: faster fatigue and falling motivation, but the same total performance (Smits et al. 2025). Criticism: it can interrupt flow. | Keep the timer with adjustable lengths; maybe a “keep going in flow” option instead of a forced break. |
| **Focus lock** | Blocking software: longer focus and higher self-rated productivity, especially against social media (Mark, Iqbal & Czerwinski 2017). RCT: two weeks without mobile internet → less use, better well-being, but only a quarter kept it up (PNAS Nexus 2025). | The lock makes sense, but voluntary and rather short (tied to a focus session), not too strict. |
| **Routines** | If-then plans have a medium to large effect on reaching goals (meta-analysis, 94 tests, d = 0.65; Gollwitzer & Sheeran 2006). Habits take 66 days on average (18–254); one missed day hardly matters (Lally et al. 2010). | Routines with a fixed trigger. No strict streaks. |

### Sources

- Masicampo & Baumeister 2011, *Consider it done!* – https://pubmed.ncbi.nlm.nih.gov/21688924/
- Leroy 2009, attention residue – https://ideas.repec.org/a/eee/jobhdp/v109y2009i2p168-181.html
- Leroy & Glomb, ready-to-resume plan – https://www.washington.edu/news/?p=56143
- Biwer et al. 2023, Pomodoro vs. self-chosen breaks – https://pubmed.ncbi.nlm.nih.gov/36859717/
- Smits et al. 2025, Pomodoro, Flowtime and self-regulated breaks – https://pmc.ncbi.nlm.nih.gov/articles/PMC12292963/
- Mark, Iqbal & Czerwinski 2017, blocking distractions – https://www.microsoft.com/en-us/research/?p=452322
- PNAS Nexus 2025, blocking mobile internet (RCT) – https://academic.oup.com/pnasnexus/article/4/2/pgaf017/8016017
- Gollwitzer & Sheeran 2006, meta-analysis of implementation intentions – https://kops.uni-konstanz.de/entities/publication/2e749bfb-8533-437c-8203-7e788c910c5f
- Lally et al. 2010, habit formation – https://bps.org.uk/research-digest/how-form-habit
