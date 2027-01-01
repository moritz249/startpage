#!/bin/bash
# Signs linux/build/*.rpm with the key in MONO_FEDORA_KEY (repository secret, private key as ASCII armor) and checks the
# result against the public key in deploy/download/mono-fedora.asc. Used by .github/workflows/fedora.yml in a throwaway
# container as root: it imports the public key into the container's RPM. Needs: dnf install rpm-sign gnupg2
set -euo pipefail
cd "$(dirname "$0")/.."
public=deploy/download/mono-fedora.asc
[ -n "${MONO_FEDORA_KEY:-}" ] || { echo "::error::Repository secret MONO_FEDORA_KEY is missing"; exit 1; }
GNUPGHOME=$(mktemp -d) && export GNUPGHOME
trap 'gpgconf --kill all; rm -rf "$GNUPGHOME"' EXIT
gpg --batch --quiet --import <<< "$MONO_FEDORA_KEY" || { echo "::error::MONO_FEDORA_KEY is not a usable key"; exit 1; }
unset MONO_FEDORA_KEY
fingerprint() { awk -F: '/^fpr/ { print $10; exit }'; }
key=$(gpg --list-secret-keys --with-colons | fingerprint)
[ -n "$key" ] || { echo "::error::MONO_FEDORA_KEY holds no private key"; exit 1; }
echo "Key $key, public part:"
gpg --armor --export "$key"
[ -f "$public" ] || { echo "::error::$public is missing: commit the public part above"; exit 1; }
[ "$(gpg --show-keys --with-colons "$public" | fingerprint)" = "$key" ] || { echo "::error::$public belongs to another key"; exit 1; }
for doc in linux/SETUP.md linux/RELEASE.md; do
  grep -q "$key" $doc || { echo "::error::$doc does not name the fingerprint $key"; exit 1; }
done

rpmsign --define "_openpgp_sign_id $key" --define "_gpg_name $key" --addsign linux/build/*.rpm
rpmkeys --import "$public"
rpmkeys -Kv linux/build/*.rpm
rpmkeys -Kv linux/build/*.rpm | grep -qi "signature, key.*$key: OK"
dnf -y --setopt=localpkg_gpgcheck=1 install ./linux/build/*.rpm   # refuses a package with a missing or wrong signature
