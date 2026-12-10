#!/bin/sh
# Packs both extensions into deploy/download/Mono-Chrome.zip for the info page (folders Mono/ and Mono-Tab/).
# Run again after every change in chrome/, and update version and size on the info page's Chrome card.
set -e
cd "$(dirname "$0")"
out=../deploy/download/Mono-Chrome.zip
rm -f "$out"
if command -v zip >/dev/null 2>&1; then zip -qr -X "$out" Mono Mono-Tab
else /c/Windows/System32/tar.exe -a -cf "$out" Mono Mono-Tab   # Windows' own tar writes zip with forward slashes
fi
ls -l "$out"
