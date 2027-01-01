# Mono sync: format

[← Documentation](README.md)

As of 10 Dec 2026. Describes how the web app (`deploy/index.html`, sync section) talks to the worker (`sync-worker/`).
Any additional client (e.g. the native iPhone app) has to reproduce exactly this, so that all devices share the same data.

The code is authoritative. Verifiable examples are in [`sync-testdata.json`](sync-testdata.json), generated with the web app's
actual functions:

```powershell
node tests/sync-testdata.mjs --check
```

This checks the test data against the current code. After changing the sync code, regenerate it with `node tests/sync-testdata.mjs`.

The test data is the contract between the web app (JavaScript) and the native core (`shared/`, Kotlin): the web app stays
JavaScript and is not built on the core (decided 14 Dec 2026). CI checks both sides:
[`web.yml`](../.github/workflows/web.yml) runs `--check` when `deploy/index.html` changes, [`core.yml`](../.github/workflows/core.yml) runs
`:shared:jvmTest` against the core when `shared/` or the test data changes.

## 1. Code

- 26 characters from the alphabet `0123456789abcdefghjkmnpqrstvwxyz` (lowercase Crockford Base32, without i, l, o, u).
  Generated from 26 random bytes, using the lower 5 bits of each, so about 130 bits.
- Displayed in groups of four: `0123 4567 89ab cdef ghjk mnpq rs`.
- **Normalising input** (`normCode`), in this order: lowercase, `o`→`0`, `i` and `l`→`1`, `u`→`v`,
  then drop everything not in the alphabet. A code is valid only with exactly 26 characters.
- Input field: if the input contains `#sync=`, only the part after it counts.
- **Link / QR code:** `https://moritz249.github.io/startpage/#sync=<code>`. The part after `#` is never sent to a server.

## 2. ID and key

| | Computation | Form |
|---|---|---|
| Server ID | SHA-256 of UTF-8 `mono-id:<code>` | 64 hex characters, lowercase |
| Key | SHA-256 of UTF-8 `mono-key:<code>` | 32 raw bytes, used as an AES-256-GCM key |

`<code>` is always the normalised form (26 characters, no spaces).

## 3. Encryption

- AES-256-GCM, a new random 12-byte IV on every save, 16-byte tag (WebCrypto default), no additional data (AAD).
- Plaintext: the payload (section 5) as a JSON string, UTF-8.
- Transmitted as `base64( IV[12] ‖ ciphertext ‖ tag[16] )`, standard Base64 with `+/` and `=` padding.

## 4. Server API

Address: `https://mono-sync.info249.workers.dev`

| Request | Response |
|---|---|
| `GET /v1/<id>` | `200 { "rev": n, "data": "<base64>" }`; nothing stored yet: `{ "rev": 0, "data": null }` |
| `PUT /v1/<id>` with `{ "base": n, "data": "<base64>" }` | `200 { "rev": n+1 }` if `base` is the current revision; otherwise `409` with the server's `{ rev, data }` |
| `DELETE /v1/<id>` | `204` (when switching to a new code, the old one is deleted; also “Delete data from the server” in the web app) |

- At most 512 KB per blob (otherwise `413`); unused blobs expire after one year.
- A client with a known `rev` > 0 that gets `rev` 0 back: the blob was deleted or has expired. The web app then uploads nothing and disconnects once
  the server has said so for three minutes (KV may lag behind for about a minute). The native core does the same (`SyncEngine.GONE_MS`).
- CORS only allows the web app and `localhost:8080`. This only affects browsers; a native app sends no `Origin`.
- The server knows neither the code nor the content, only the ID and the encrypted blob.

## 5. Payload

```json
{
  "v": 1,
  "now": ["Write proposal"],
  "backlog": ["Prepare taxes"],
  "later": ["Learn Japanese"],
  "doneText": null,
  "history": [{ "t": "Answer emails", "at": 1765350000000, "ms": 1500000 }],
  "colors": { "Write proposal": "red" },
  "icons": { "Write proposal": "file-text" },
  "spent": { "Write proposal": 900000 },
  "notes": { "Write proposal": "- prices from 2026" },
  "timer": { "mode": "focus", "running": true, "endsAt": 1765353600000, "left": null, "task": "Write proposal", "at": 1765352100000 },
  "focusMin": 25,
  "breakMin": 5
}
```

| Field | Meaning |
|---|---|
| `v` | Payload format version, currently `1`. Missing means `0` (web app before 13.12.2026). |
| `now`, `backlog`, `later` | Now, Next, Someday: lists of task texts in display order. `now` has at most 3 entries (`MAX_NOW`), `now[0]` is the large task. |
| `doneText` | Task just completed, shown during the short pause, otherwise `null` |
| `history` | Done list, newest first, at most 300. `t` text, `at` timestamp (ms since 1970), `ms` elapsed focus time, omitted if 0 |
| `historyDel` | When the Done list was last cleared (ms since 1970). Since 22.12.2026 (web app version 128); missing means never. |
| `colors` | text → `red`, `orange`, `yellow`, `green`, `blue` or `purple` |
| `shades` | text → `pink`, `brown`, `lime`, `teal`, `indigo` or `gray`: the exact colour where it is none of the six. Since 01.01.2027 (web app version 188); missing means none. `colors` then holds the closest of the six (`red`, `orange`, `yellow`, `green`, `blue`; for `gray` no entry), so clients that only know those show that one. A shade counts only while `colors` still has its base; otherwise another client chose a new colour and the shade is dropped. Clients that don’t know the field pass it on unchanged. |
| `icons` | text → icon name from [Lucide](https://lucide.dev/icons/) (e.g. `house`, `receipt`). Drawn in the task colour. A client that doesn't know a name keeps it and doesn't draw it. Since 18.12.2026 (web app version 82); missing means no icons. |
| `spent` | text → elapsed focus time in ms (open tasks only; on completion it moves to `history[].ms`) |
| `notes` | text → note (at most 2000 characters, empty ones are dropped). Plain text; the iPhone app reads and writes `- ` at the start of a line as a list, `**bold**`, `__underlined__` and `~~struck through~~` within a line. Apps that don’t know this show the marks. Since 01.01.2027 the web app (version 180) also reads and writes `- [ ] ` (open step) and `- [x] ` (done step), `# ` headings, `1. `, `*italic*` and `[text](https://…)`; the iPhone and Android app show these as text for now and keep them |
| `due` | text → `{ "d": "2026-12-24", "r": "09:00" }`: due date and, optionally, the time of a reminder on that day. Local time without a time zone. Since 23.12.2026 (web app version 134); missing means no task has a date. Which reminders were already shown is not synced. The Kotlin core doesn’t show it, only passes it on, and moves it along when a task is renamed. |
| `timer` | `mode` `focus`/`break`; `running`; `endsAt` end time in ms (0 when paused); `left` remaining ms when paused, or `null`; `task` text of the task at start; `at` time of the last change |
| `focusMin`, `breakMin` | Focus and break length in minutes |
| `devices` | Connected devices: random device id (16 hex characters) → `{ "name", "kind", "app", "seen", "out"? }`. See below. |
| `routines`, `routinesDel` | Routines and deleted routine IDs, see below. Only present once a device has used routines. |
| `look` | The look shared by all devices (selected theme and its choices), see below. Since 22.12.2026 (web app version 129). |
| `themes`, `themesDel` | Custom themes and deleted theme IDs, once a device has any. Optional in a theme since web version 152: `bgs` (concrete theme → background `#rrggbb`) and `look.icons` (`off`, `emoji`, `shapes`). Other clients may ignore them for now, but must send them back unchanged when writing. |

**Important:**
- **The task text is the key.** There are no IDs. `colors`, `icons`, `spent`, `notes` and `timer.task` refer to tasks by text;
  duplicate texts don't exist, and renaming means: old task gone, new task added.
- All times are milliseconds since 1970 (UTC), like `Date.now()`.
- The order of fields in the JSON doesn't matter to other clients.
- **Unknown fields are sent back unchanged.** A client keeps every field it doesn't know (e.g. `routines` from a newer
  app) and writes it back with its next upload. The web app keeps them in `sync.extra`, not in its state.
- **Version `v`:** a client writes its own `v`. If the server payload has a higher `v` than the client knows, the client
  still reads it but doesn't upload anymore and asks to update (it could otherwise lose meaning it doesn't know about).
  Raise `v` only for changes old clients can't handle safely; a new field alone doesn't need it.
- Web apps installed before 13.12.2026 still drop unknown fields until they update themselves.

**Connected devices (`devices`, since 14.12.2026, web app version 74):**

```json
"devices": {
  "3f9a0c1e7b2d4a65": { "name": "Windows · Chrome", "kind": "desktop", "app": "web", "seen": 1765352100000 },
  "8c1d2e3f4a5b6c7d": { "name": "iPhone · App", "kind": "phone", "app": "web", "seen": 1765263600000, "out": 1765350000000 }
}
```

- Every device creates a random id once (kept locally, in the web app under `mono-device`) and writes its own entry:
  `name` (automatic like `Windows · Chrome`, can be renamed, at most 40 characters), `kind` `phone`/`tablet`/`desktop`,
  `app` (`web`; a native client writes e.g. `android` or `ios`), `seen` = last active.
- `seen` is refreshed with every upload, otherwise at most every 6 hours, so that a device that only reads doesn't cause
  a write every 20 seconds (the free KV plan allows 1,000 writes per day).
- **Remove:** another device sets `out` (time) on the entry. A device that finds `out` on its own entry in the server
  payload disconnects itself (its tasks stay), and uses a new device id if it connects again. “Turn off” sets `out` on
  the own entry first. This only works with the device's cooperation: whoever has the code can always reconnect,
  only “New code” really locks others out (the new code starts with an empty device list).
- Entries not seen for 180 days and removed entries after 30 days are dropped by the web app when it writes.
- The list is only for display; nothing else depends on it. A client that doesn't know `devices` just sends it back unchanged.
- The Kotlin core does the same (`mono/sync/Devices.kt`): the Android app writes its own entry (`app: "android"`, the phone's name),
  lists the devices under Sync, removes others and signs itself out when it was removed.
- Not synced: sizes, layout, emoji, background motion, language and the remaining settings.

**Look (`look`, since 22.12.2026, web app version 129):**

```json
"look": { "at": 1765352100000, "theme": "nord", "mode": "auto", "wallpaper": "berge", "font": "Theme", "accents": { "nord": "#ff0000" } }
```

- `theme` = theme tile (e.g. `papier`, `nord`) or the `id` of a custom theme from `themes`; for a custom theme only `at` and `theme` are there.
- `variant` (only themes with several styles), `mode` `auto`/`light`/`dark`, `wallpaper` (`null` = none), `font`, `accents` (concrete
  theme → `#rrggbb`; missing = the theme's colour).
- `at` = time of the choice. The newer one wins as a whole. `1` = chosen before looks were synced. A new choice is always at least
  `at` of the known look + 1, so that a device whose clock is behind can still change it.
- On by default; Appearance → “Same on all devices” turns it off for one device. That device then sends `look`, `themes` and
  `themesDel` back unchanged. Turned back on, it takes over the shared look.
- **Just connected:** a look already on the server wins, even over a newer local one. A device that still has the look it came with doesn't upload one.
- A theme a client doesn't know is ignored when shown and sent back unchanged.
- The Android app only passes `look` on; it keeps its own theme.

**Routines (`routines`, `routinesDel`, since 18.12.2026, web app version 77):**

```json
"routines": [
  { "id": "mj8k2f1xa9c3", "name": "Morning", "when": "After getting up", "steps": [{ "t": "Drink water", "min": 1 }, { "t": "Plan the day", "min": 0 }], "at": 1765352100000, "last": 1765350000000 }
],
"routinesDel": ["mj7a0b2c4d5e"]
```

- A routine is a recurring sequence of steps. Unlike a task it has an `id` (random, the web app uses base-36 time + 4 characters)
  and stays after it is completed.
- `name` at most 80 characters, `when` optional trigger (“after getting up”, at most 80), `steps[].t` at most 200 characters,
  `steps[].min` minutes 0–720 (`0` = step without a timer). `at` = last change; `last` = last completed (optional, no streaks).
- `src` (optional): `{ "t": title, "u": https link }` when the routine was made from a template with a source.
- Since 19.12.2026 (web app version 84), all optional: `icon` (Lucide name, same set as task icons), `color` (`red`, `orange`,
  `yellow`, `green`, `blue`, `purple`), `days` (weekdays as in JavaScript `getDay()`, `0` = Sunday), `time` (`"HH:MM"`),
  `steps[].icon`, `steps[].opt` (`1` = optional, left out in the short version) and `log` (last 30 completions:
  `{ "at": ms, "ms": total duration, "s": [[step text, ms actually taken], …], "short"?: 1 }`). Unknown icon/colour names are ignored when shown.
- Since 01.01.2027 (web app version 188): `shade` next to `color`, same rule as `shades` for tasks.
- Readers should be tolerant: a step may also be a plain string (= `{ "t": …, "min": 0 }`).
- `routinesDel`: IDs of deleted routines, so they don't come back from another device (the web app keeps the last 200).
- Both fields are only written once a device has used routines. A payload without them leaves the local routines alone
  (protection against clients that didn't keep unknown fields yet).
- Which routine is running right now and at which step is not synced (device only).
- `v` stays `1`: clients from 13.12.2026 on keep the fields unchanged.

## 6. Flow and conflicts

Each device stores `{ code, rev, last, at }` locally: `rev` is the last known server revision, `last` the payload of that revision.

1. `GET`. If the server's `rev` is greater than the local one:
   decrypt; if something changed locally since `last`, merge (`mergeSync`, see below), otherwise take the server state.
   Then set `rev` and `last` to the server state.
2. If the local payload differs from `last`: `PUT` with `base = rev`.
   On `200`, store the new `rev` and `last`. On `409`, continue at step 1 with the server state that came with it, at most 3 attempts.

**Merging** (`mergeSync(remote, local, base)`, the result replaces the local state). `base` is `last`, the server state this
device last knew; it is missing only when the device has just connected:

- The server state is the starting point. With `base`, what changed locally since then is carried over; where both sides
  changed the same thing, the server's version stays.
- Tasks open in `base` but no longer open locally (completed, deleted, renamed) are removed. Tasks open in `base` but no longer
  open on the server are not added again.
- If `now`, `backlog` and `later` are the same on the server as in `base`, they are taken from the local state as they are. Otherwise
  tasks that changed their section only locally move to the end of the new one.
- `colors`, `shades`, `icons`, `spent`, `notes`, `due` per task, and `doneText`: a value changed only locally is carried over (`spent`: the higher one).
- Every other local task in `now`, `backlog`, `later` that is neither open on the server nor newly in its `history` is appended to its
  section (to `now` only if it has fewer than 3, otherwise to `backlog`), together with its colour, time, note and due date.
- Without `base`, tasks the server has and the device doesn't are therefore kept.
- `history`: union, duplicates are equal in `t` and `at`; sorted by `at` descending, at most 300.
  Entries from `base` that are gone locally (task brought back) are dropped, unless the local list is full.
- `historyDel`: the side that changed it since `base` counts, otherwise the later time; entries in `history` with `at` up to then are dropped, so a cleared list doesn't come back from another device.
- `timer`: if the local `timer.at` is newer, the local `timer`, `focusMin` and `breakMin` win.
- `devices`: union by device id, the entry with the newer `seen` wins, `out` sticks (the later time counts), sorted by id.
- `look`: the one with the newer `at` wins as a whole, the server's if equal.
- `themes`: union by `id`, newer `at` wins, deleted IDs are dropped.
- `routines` (only if the local payload has `routines` or `routinesDel`): `routinesDel` is the union (server first),
  `routines` the union by `id`, newer `at` wins, deleted IDs are dropped, sorted by `id`.

**When applying** a state, the web app trims `now` to 3 (the extra ones go to the front of `backlog`).

**When the web app syncs:** 1.5 seconds after every change, on start, when returning to the tab, when the network comes back,
and every 20 seconds while the tab is visible.

## 7. Test data

[`sync-testdata.json`](sync-testdata.json) contains:

- `codes`: code → display form, link, server ID, key as hex
- `normalize`: input → normalised code
- `blocks`: code, plaintext and a blob encrypted with it. A new client must be able to decrypt it, and its own blobs must
  decrypt in the web app.
- `merge`: cases with `remote`, `local`, sometimes `base`, and the result of `mergeSync`

The blobs contain a random IV and therefore change when regenerated; `--check` only decrypts them.
