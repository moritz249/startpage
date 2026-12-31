#!/bin/bash
# Builds linux/build/mono-todo-<version>-1.noarch.rpm. Runs on Fedora; needs: dnf install rpm-build desktop-file-utils appstream
set -euo pipefail
cd "$(dirname "$0")"
top=$(mktemp -d)
trap 'rm -rf "$top"' EXIT
mkdir -p "$top/SOURCES" build
cp mono-todo *.desktop *.metainfo.xml ../deploy/icons/icon-512.png ../deploy/icons/icon-192.png ../LICENSE "$top/SOURCES/"
rpmbuild -bb --define "_topdir $top" --define "app_version $(cat version)" --define "app_date ${DATE:-$(date +%F)}" mono-todo.spec
cp "$top"/RPMS/noarch/*.rpm build/
ls -l build/
