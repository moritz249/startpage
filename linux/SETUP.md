# Mono for Fedora

A small window around the web app: own icon, own window, notifications through the desktop. The content comes from the website, so it stays up to date by itself. There is no focus lock.

## Install

Fedora 44 or newer (Workstation, KDE and others). Download the RPM from the [info page](https://moritz249.github.io/startpage/info/#download), then:

```bash
sudo dnf install ~/Downloads/mono-todo-*.noarch.rpm
```

The package is **not signed** yet, so `dnf` prints “skipped OpenPGP checks”. `rpm -i` refuses it on Fedora 45, and a double click may not work either. GitHub shows the SHA-256 of the file on the [release page](https://github.com/moritz249/startpage/releases); compare it with `sha256sum`.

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

## Building

```bash
sudo dnf install rpm-build desktop-file-utils appstream
bash linux/build.sh    # → linux/build/mono-todo-<version>-1.noarch.rpm
```
