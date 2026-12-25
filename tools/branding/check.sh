#!/bin/sh
# SPDX-License-Identifier: Apache-2.0
# Brand check for Firestrike Mail: the app's copies of the brand export must match the
# firestrike-branding repository at the commit in tools/branding/PIN.
#   1. marke.py abgleichen app-firestrike/src/main/res/values/firestrike.xml --streng
#   2. every file of exporte/android/symbol/ is byte-identical in app-firestrike/src/main/res/
#   3. the raster symbol exporte/raster/site-icon-512.png is byte-identical in its three app copies
# Usage: tools/branding/check.sh [BRANDING_CHECKOUT]
#   Without an argument the pinned commit is fetched into a temporary directory.
#   PYTHON (default python3) selects the interpreter.
set -eu

here=$(cd "$(dirname "$0")" && pwd)
root=$(cd "$here/../.." && pwd)
py=${PYTHON:-python3}
url=https://github.com/Celestial0579/firestrike-branding.git
res=app-firestrike/src/main/res

pin=$(tr -d ' \r\n' < "$here/PIN")
case "$pin" in
    *[!0-9a-f]* | "") echo "branding: PIN is not a lowercase hex commit id" >&2; exit 2 ;;
esac
if [ "${#pin}" -ne 40 ]; then
    echo "branding: PIN must be a full 40-character commit id" >&2
    exit 2
fi

if [ $# -ge 1 ]; then
    src=$1
else
    tmp=$(mktemp -d)
    trap 'rm -rf "$tmp"' EXIT INT TERM
    src=$tmp/branding
    git init -q "$src"
    git -C "$src" fetch -q --depth 1 "$url" "$pin"
    git -C "$src" -c advice.detachedHead=false checkout -q FETCH_HEAD
fi

head=$(git --no-optional-locks -C "$src" rev-parse HEAD)
if [ "$head" != "$pin" ]; then
    echo "branding: checkout is at $head, PIN is $pin" >&2
    exit 1
fi
if [ -n "$(git --no-optional-locks -C "$src" status --porcelain)" ]; then
    echo "branding: checkout $src has local changes" >&2
    exit 1
fi

status=0
"$py" "$src/werkzeuge/marke.py" abgleichen "$root/$res/values/firestrike.xml" --streng || status=1

export_dir=$src/exporte/android
if ! cmp -s "$export_dir/values/firestrike.xml" "$root/$res/values/firestrike.xml"; then
    echo "branding: $res/values/firestrike.xml differs from the export" >&2
    status=1
fi
files=$(cd "$export_dir/symbol" && find . -type f | sort)
if [ -z "$files" ]; then
    echo "branding: export has no symbol files" >&2
    status=1
fi
for f in $files; do
    f=${f#./}
    if ! cmp -s "$export_dir/symbol/$f" "$root/$res/$f"; then
        echo "branding: $res/$f differs from exporte/android/symbol/$f" >&2
        status=1
    fi
done

raster=$src/exporte/raster/site-icon-512.png
for copy in "$res/drawable-nodpi/fs_app_logo.png" "$res/mipmap-nodpi/fs_symbol.png" \
    "app-firestrike/theme/src/commonMain/composeResources/drawable/firestrike_symbol.png"; do
    if ! cmp -s "$raster" "$root/$copy"; then
        echo "branding: $copy differs from exporte/raster/site-icon-512.png" >&2
        status=1
    fi
done

if [ "$status" -eq 0 ]; then
    echo "branding: OK (firestrike-branding @ $pin)"
fi
exit "$status"
