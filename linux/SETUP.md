# Mono for Fedora

A small window around the web app: own icon, own window, notifications through the desktop. The content comes from the website, so it stays up to date by itself. There is no focus lock.

## Install

Fedora 44 or newer (Workstation, KDE and others). Download the RPM from the [info page](https://moritz249.github.io/startpage/info/#download), then:

```bash
sudo dnf install ~/Downloads/mono-todo-*.noarch.rpm
```

For a local file, `dnf` prints “skipped OpenPGP checks” even though the package is signed. To have the signature checked, use the next section.

## Check the signature

From 0.1.1 on, every package is signed. Import the public key once, then check the file:

```bash
sudo rpmkeys --import https://moritz249.github.io/startpage/download/mono-fedora.asc
rpmkeys -Kv ~/Downloads/mono-todo-*.noarch.rpm
```

It is genuine if the line with the signature ends in `OK` and shows this fingerprint (upper or lower case):

```
@FINGERPRINT@
```

`NOT OK` or `NOKEY` means: don't install it. To let `dnf` check while installing, so that it refuses anything else:

```bash
sudo dnf install --setopt=localpkg_gpgcheck=1 ~/Downloads/mono-todo-*.noarch.rpm
```

The signature shows that the file comes from this project's release build and was not changed afterwards. Importing the key means that your system accepts packages signed with it; remove it with `sudo rpmkeys --delete <fingerprint>`.

Start **Mono** from the app overview, or `mono-todo` in a terminal.

## Good to know

- **Tasks:** the app has its own storage and starts empty. Bring your tasks over with Options → Sync.
- **Offline:** the first start needs the internet, after that Mono also works without.
- **Updates:** the content updates itself. A new package is only needed when the window itself changes; install it the same way.
- **Full screen:** F11 or the button in the title bar, on and off. In full screen, move the pointer to the top edge for the button.
- **Keys:** Ctrl+Q quit, Ctrl+R reload, Ctrl + / − / 0 zoom.
- **When the window is closed,** there are no reminders and no sound.

## Remove

```bash
sudo dnf remove mono-todo
rm -r ~/.local/share/mono-todo ~/.cache/mono-todo   # also deletes the tasks stored in the app
```

## Signing key

The private key exists only as the repository secret `MONO_FEDORA_KEY`; [`sign.sh`](sign.sh) uses it in the release build. The public part is `deploy/download/mono-fedora.asc`. A new key needs all three changed: the secret, that file and the fingerprint above. Everyone then has to import the new one.

## Building

```bash
sudo dnf install rpm-build desktop-file-utils appstream
bash linux/build.sh    # → linux/build/mono-todo-<version>-1.noarch.rpm
```
