# Development and release

[← Documentation](README.md)

## Run locally

Any static server on `deploy/` will do:

```powershell
npx serve deploy
```

To test sync against a different server, in the browser console:
`localStorage.setItem('startpage-sync-url', 'https://…')`, then reload; remove it with `localStorage.removeItem('startpage-sync-url')`.

## Testing

| Check | How | What it checks |
|---|---|---|
| [`tests/checks.js`](../tests/checks.js) | `node tests/run.mjs` | Contrast in every theme (light and dark), exactly one coloured next step, touch targets, flows (add, note, move, complete), custom themes. Restores everything at the end |
| [`tests/sync-testdata.mjs`](../tests/sync-testdata.mjs) | `node tests/sync-testdata.mjs --check` | Sync format and merge against [`sync-testdata.json`](sync-testdata.json) |
| Native core ([`shared/`](../shared)) | `./gradlew :shared:jvmTest` (Windows: `gradlew.bat :shared:jvmTest`), needs JDK 17+ | Board, timer, merge, sync engine, HTTP client, storage, and every case in `sync-testdata.json`. Runs in CI ([`core.yml`](../.github/workflows/core.yml)) |
| Native Android ([`androidApp/`](../androidApp)) | `./gradlew :androidApp:testDebugUnitTest`, needs the Android SDK | Logic, lock limits, import from the shell, and screens rendered on the JVM (screenshots in `androidApp/build/screenshots`). Runs in CI |

**While Mono is in alpha** (Mo, 1 Jan 2027: fewer tests):

- **Once, before pushing:** `node tests/run.mjs` (about 20 seconds). It runs `checks.js` as a phone and as a desktop at the same time, in four
  themes, plus the quick comparisons, and prints only errors. Don't write a runner of your own.
- **After changes to colours, themes or fonts:** `node tests/run.mjs --all` checks every theme (about 40 seconds).
- **After merging `main`:** run it again only if `deploy/index.html` had conflicts or both sides changed it.
- **New checks** only for bugs that happened or for data that could get lost, not for every new feature.
- **Native apps** are tested in CI, only when their own code or data changes.

Record the result in the entry in [PROMPT.md](../PROMPT.md).

## Release

1. Make the changes in `deploy/`.
2. **Bump `VERSION` in `deploy/sw.js`**, otherwise installed apps won't notice the update.
3. Run `node tests/run.mjs`.
4. Add a new entry at the top of [PROMPT.md](../PROMPT.md): what, why, what was tested and what wasn't.
5. Commit and push to `main`. [`pages.yml`](../.github/workflows/pages.yml) publishes `deploy/` automatically.

Before committing, look at every changed hunk: several sessions sometimes work on `deploy/index.html` at the same time.

## Version number

The web app shows “Alpha 0.2 (183)” under Settings → General; a tap opens “What’s new”.

| Part | Where | When it changes |
|---|---|---|
| Alpha 0.2 | `RELEASE` in `deploy/index.html` | 0.3, 0.4 … with each larger round of new things. Rewrite `newsList` (German and English) at the same time |
| 183 | `VERSION` in `deploy/sw.js` | every change to shipped files |

“Beta” starts when other people test, 1.0 is the first finished version.

## Building and shipping the apps

```powershell
bash android/build.sh    # → android/build/Mono.apk (needs Android SDK and Java)
```

```powershell
bash windows/build.sh    # → windows/build/Mono/ (needs only Windows and Node)
```

```bash
bash linux/build.sh      # → linux/build/mono-todo-….rpm (on Fedora; released by CI, see apps.md#fedora)
```

1. Bump the version: Android `versionCode` and `versionName` in `android/AndroidManifest.xml`; for Windows, `Helper.Version` in `MonoLock.cs` when the helper changes (triggers one new UAC prompt).
2. Build.
3. Copy `Mono.apk` to `deploy/download/` (the file stays reachable, but the info page and the README only offer the native alpha); zip the Windows folder there as `Mono-Windows.zip`.
4. Run `node tests/release-links.mjs`: it writes versions, sizes, dates and the Android alpha link into the info page and the README (CI checks it with `--check`).
5. Bump `VERSION` in `deploy/sw.js` and release as above.

## Sync server

Setup and deployment: [sync-worker/README.md](../sync-worker/README.md). After changing the sync code in `deploy/index.html`, run
`node tests/sync-testdata.mjs --check`; if it fails and the change is intended, regenerate the test data and update
[sync-format.md](sync-format.md).

## Native core

The core for the native apps lives in [`shared/`](../shared) (Kotlin Multiplatform, see [native-app.md](native-app.md)).

```powershell
./gradlew :shared:jvmTest                                         # tests on the JVM
./gradlew :shared:syncTool --args="--url <test worker> show <code>"   # sync like a new device; also add/done <code> <text>
```

Use the sync tool only against a separate test worker, not with real data. On Linux, the iOS parts can be compiled (not linked) with
`./gradlew :shared:compileKotlinIosArm64 -Pkotlin.native.enableKlibsCrossCompilation=true`; building the framework for Xcode needs a Mac.

The native Android app is built from the same Gradle project; commands in [androidApp/README.md](../androidApp/README.md). Gradle needs
the Android SDK then (`ANDROID_HOME` or `sdk.dir` in `local.properties`); without it, run only the `:shared:` tasks.

When the sync code in the web app changes, the core has to follow: regenerate the test data, then `./gradlew :shared:jvmTest` shows what no
longer matches.

## Commits

- Commit messages in English; the first line says what changes for users.
- Code comments in English too; UI texts stay in `I18N.de` / `I18N.en`.
- Commit only the changes that belong to the task; drafts and other people's files stay out.
