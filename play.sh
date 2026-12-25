#!/bin/sh
set -eu
cd "$(dirname "$0")"
if [ ! -f "heroes/Heroes Battle-1.0.0.jar" ]; then
    echo "Распакуйте игру Heroes Battle 1.0.0 в каталог heroes." >&2
    exit 1
fi
if ! cmp -s dist/obf.jar heroes/jars/obf.jar; then
    echo "Установите текущий модуль по инструкции из README.md." >&2
    exit 1
fi
if [ "$(uname)" = Darwin ]; then
    set -- -XstartOnFirstThread
    if home=$(/usr/libexec/java_home 2>/dev/null); then
        PATH="$home/bin:$PATH"
    fi
else
    set --
fi
version=$(java -XshowSettings:properties -version 2>&1 | awk '/java.specification.version =/ {print $3}')
if ! [ "${version:-0}" -ge 20 ] 2>/dev/null; then
    echo "Для игры нужна Java 20 или новее. Для сборки достаточно JDK 17." >&2
    exit 1
fi
cd heroes
work=$(mktemp -d /tmp/heroes.XXXXXXXX)
trap 'rm -f "$work/game"; rmdir "$work"' EXIT
ln -s "$PWD" "$work/game"
java "$@" -Duser.dir="$work/game" -jar "Heroes Battle-1.0.0.jar"
