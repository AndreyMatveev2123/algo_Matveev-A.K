#!/bin/sh
set -eu
cd "$(dirname "$0")/heroes"
work=$(mktemp -d /tmp/heroes.XXXXXXXX)
trap 'rm -f "$work/game"; rmdir "$work"' EXIT
ln -s "$PWD" "$work/game"
if [ "$(uname)" = Darwin ]; then
    set -- -XstartOnFirstThread
else
    set --
fi
java "$@" -Duser.dir="$work/game" -jar "Heroes Battle-1.0.0.jar"
