#!/usr/bin/env bash
# Baut windows/build/Mono/ (MonoLock.exe + WebView2-Dateien) mit dem C#-Compiler, der in Windows steckt.
# Aufruf (Git Bash): bash windows/build.sh
set -euo pipefail
cd "$(dirname "$0")"

CSC=/c/Windows/Microsoft.NET/Framework64/v4.0.30319/csc.exe
WV2=1.0.4370.26
OUT=build/Mono

# WebView2 (Microsoft, NuGet) – nur beim ersten Mal holen
if [ ! -f lib/WebView2Loader.dll ]; then
  echo "WebView2 $WV2 holen"
  T=$(mktemp -d)
  curl -sSL -o "$T/wv2.zip" "https://api.nuget.org/v3-flatcontainer/microsoft.web.webview2/$WV2/microsoft.web.webview2.$WV2.nupkg"
  unzip -q "$T/wv2.zip" -d "$T/x"
  mkdir -p lib
  cp "$T/x/lib/net462/Microsoft.Web.WebView2.Core.dll" "$T/x/lib/net462/Microsoft.Web.WebView2.WinForms.dll" "$T/x/runtimes/win-x64/native/WebView2Loader.dll" lib/
  rm -rf "$T"
fi

rm -rf build && mkdir -p "$OUT"

# Symbol: die PNG-Icons von Mono in eine .ico packen
node -e '
const fs = require("fs");
const pngs = ["../deploy/icons/favicon-32.png", "../deploy/icons/icon-192.png"].map(f => fs.readFileSync(f));
const head = Buffer.alloc(6 + 16 * pngs.length); head.writeUInt16LE(0, 0); head.writeUInt16LE(1, 2); head.writeUInt16LE(pngs.length, 4);
let off = head.length;
pngs.forEach((p, i) => { const w = p.readUInt32BE(16), o = 6 + 16 * i;
  head[o] = w >= 256 ? 0 : w; head[o + 1] = w >= 256 ? 0 : w; head.writeUInt16LE(1, o + 4); head.writeUInt16LE(32, o + 6);
  head.writeUInt32LE(p.length, o + 8); head.writeUInt32LE(off, o + 12); off += p.length; });
fs.writeFileSync("build/mono.ico", Buffer.concat([head, ...pngs]));'

MSYS_NO_PATHCONV=1 "$CSC" -nologo -target:winexe -platform:x64 -optimize+ -codepage:65001 \
  -out:"$OUT/MonoLock.exe" -win32manifest:app.manifest -win32icon:build/mono.ico \
  -r:lib/Microsoft.Web.WebView2.Core.dll -r:lib/Microsoft.Web.WebView2.WinForms.dll \
  -r:System.Windows.Forms.dll -r:System.Drawing.dll \
  MonoLock.cs

cp lib/*.dll "$OUT/"
echo "Fertig: windows/build/Mono/MonoLock.exe"
