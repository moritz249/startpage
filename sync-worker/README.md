# Setting up Mono sync (one-time, about 10 minutes)

**Set up on 7 Dec 2026:** https://mono-sync.info249.workers.dev (KV namespace MONO, the owner's Cloudflare account). To change the worker: in the `sync-worker` folder run `npx.cmd wrangler deploy` (in PowerShell use `npx.cmd` instead of `npx`, because scripts are blocked).

The sync server is a Cloudflare Worker with KV storage. The free plan is plenty for you and a few friends
(KV: 100,000 reads and 1,000 writes per day).

The server only stores encrypted blobs. It never sees the sync code or the tasks.

## 1. Cloudflare account

Create one for free at https://dash.cloudflare.com/sign-up (you have to do this yourself).

## 2. Sign in and create the storage

In the `sync-worker` folder:

```powershell
npx wrangler login
```

```powershell
npx wrangler kv namespace create MONO
```

Put the printed `id` into `wrangler.toml` in place of `HIER_DIE_KV_ID_EINTRAGEN`.

## 3. Deploy

```powershell
npx wrangler deploy
```

At the end it prints the address, e.g. `https://mono-sync.YOURNAME.workers.dev`.

## 4. Put the address into the app

In `deploy/index.html`, set the default in the `const SYNC_URL = …` line to this address, bump `VERSION` in `deploy/sw.js`, push.
As long as `SYNC_URL` is empty, the app doesn't show the “Sync” section at all.

## How it works

- The app generates a random code (26 Base32 characters, about 130 bits). From it, it derives two things:
  - the **ID** for the server: SHA-256 of `mono-id:<code>`, as hex
  - the **key**: SHA-256 of `mono-key:<code>`, which it uses to encrypt with AES-GCM in the browser
    (a new 12-byte IV on every save; the server receives `base64(IV + ciphertext)`)
- The QR code link carries the code after `#sync=`. The browser never sends this part to a server.
- Synced are the tasks (Now, Next, Someday, Done list, colours, focus time, notes)
  and the timer including focus and break length (the most recent change wins). Custom themes only if turned on.
  Theme choice, size, font and the remaining settings stay per device.
- Each device also writes a small entry (name, type, last active) into the encrypted data, so the app can show
  “Connected devices”. The server still only sees the blob.
- Conflicts: every state has a number (`rev`). If another device has saved in the meantime (the server then answers
  with 409), the app first fetches that state, adds its own new tasks that are missing there to their section,
  merges the Done lists and saves again.
- The code in `deploy/index.html` is authoritative (sync section, `syncPayload` and `mergeSync`). Full specification:
  [docs/sync-format.md](../docs/sync-format.md).

## Notifications on the iPhone (Web Push)

An iPhone puts web apps to sleep in the background, so the worker sends the notification at the planned time. To switch it on for an
existing worker, deploy it once more (`npx wrangler deploy`). That is all: the Durable Object (`PUSH` in `wrangler.toml`, part of the
free plan) is created by the deployment, and the worker makes its own VAPID key pair on first use. Check:
`https://mono-sync.YOURNAME.workers.dev/push/key` must answer with a key. Until then the app works as before.

- The device sends its push address and a list of times with messages (`PUT /push/<id>`, random id per device). Every change replaces the list.
- The messages are encrypted on the device for its own browser (RFC 8291). The server knows the address and the times, not the text.
- As soon as nothing is planned, the address is deleted too.
- Limit: if a synced timer is paused on another device while Mono is closed on the iPhone, the iPhone still gets the notification.
- Don't delete the Durable Object: the key pair would change, and devices would only get notifications again after opening Mono.

## Testing without changing code

In the app's browser console: `localStorage.setItem('startpage-sync-url', 'https://mono-sync.YOURNAME.workers.dev')`
and reload. The “Sync” section then appears even without `SYNC_URL` set. Remove it again with
`localStorage.removeItem('startpage-sync-url')`.
