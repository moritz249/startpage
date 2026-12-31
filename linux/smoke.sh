#!/bin/bash
# Starts the installed app on a virtual screen and checks that it keeps running and that the web app loaded
# (its service worker is then stored on disk). Used by .github/workflows/fedora.yml.
set -uo pipefail
XDG_RUNTIME_DIR=$(mktemp -d) && export XDG_RUNTIME_DIR DISPLAY=:9
Xvfb :9 -screen 0 1280x860x24 > /dev/null 2>&1 &
xvfb=$!
trap 'kill $xvfb' EXIT
sleep 2
dbus-run-session -- timeout 25 mono-todo > /tmp/mono.log 2>&1
code=$?
if [ $code -ne 124 ]; then echo "mono-todo ended by itself (exit code $code)"; cat /tmp/mono.log; exit 1; fi
if [ -z "$(find ~/.local/share/mono-todo/serviceworkers -type f 2> /dev/null)" ]; then
  echo "the web app did not load"; cat /tmp/mono.log; exit 1
fi
echo "mono-todo runs"
