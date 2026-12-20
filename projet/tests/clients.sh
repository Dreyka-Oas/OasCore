#!/bin/sh
# In-game check of every demo jar, one after the other: clients.sh [version-loader]... (all when none is given)
here=$(dirname "$(readlink -f "$0")")
root=$here/../..
[ $# -gt 0 ] || set -- $(ls "$root"/build/demo | sed -E 's/oascore-demo-([a-z]+)-(.*)\.jar/\2-\1/' | sort -V)
for cell in "$@"; do
    timeout 900 python3 -I "$here/client.py" "${cell%-*}" "${cell##*-}" 2>&1 | tail -3
done
