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
| [`tests/checks.js`](../tests/checks.js) | Open the app, open the browser console, paste the whole file | Contrast in every theme (light and dark), exactly one coloured next step, touch targets, flows (add, note, move, complete), custom themes. Restores everything at the end |
| [`tests/sync-testdata.mjs`](../tests/sync-testdata.mjs) | `node tests/sync-testdata.mjs --check` | Sync format and merge against [`sync-testdata.json`](sync-testdata.json) |

Run `checks.js` twice: at iPhone width with touch, and on desktop. Record the result (e.g. “284/284”) in the entry in
[PROMPT.md](../PROMPT.md).

## Release

1. Make the changes in `deploy/`.
2. **Bump `VERSION` in `deploy/sw.js`**, otherwise installed apps won't notice the update.
3. Run the tests.
4. Add a new entry at the top of [PROMPT.md](../PROMPT.md): what, why, what was tested and what wasn't.
5. Commit and push to `main`. [`pages.yml`](../.github/workflows/pages.yml) publishes `deploy/` automatically.

Before committing, look at every changed hunk: several sessions sometimes work on `deploy/index.html` at the same time.

## Building and shipping the apps

```powershell
bash android/build.sh    # → android/build/Mono.apk (needs Android SDK and Java)
```

```powershell
bash windows/build.sh    # → windows/build/Mono/ (needs only Windows and Node)
```

1. Bump the version: Android `versionCode` and `versionName` in `android/AndroidManifest.xml`; for Windows, `Helper.Version` in `MonoLock.cs` when the helper changes (triggers one new UAC prompt).
2. Build.
3. Copy `Mono.apk` to `deploy/download/`; zip the Windows folder there as `Mono-Windows.zip`.
4. Update the version and size of the downloads on the info page (`deploy/info/index.html`).
5. Bump `VERSION` in `deploy/sw.js` and release as above.

## Sync server

Setup and deployment: [sync-worker/README.md](../sync-worker/README.md). After changing the sync code in `deploy/index.html`, run
`node tests/sync-testdata.mjs --check`; if it fails and the change is intended, regenerate the test data and update
[sync-format.md](sync-format.md).

## Commits

- Commit messages in English; the first line says what changes for users.
- Code comments in English too; UI texts stay in `I18N.de` / `I18N.en`.
- Commit only the changes that belong to the task; drafts and other people's files stay out.
