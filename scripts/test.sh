#!/bin/sh
set -eu

if command -v mvn >/dev/null 2>&1; then
    maven_cmd=$(command -v mvn)
else
    maven_cmd=
    for candidate in "$HOME"/.m2/wrapper/dists/*/*/*/bin/mvn; do
        if [ -x "$candidate" ]; then
            maven_cmd=$candidate
            break
        fi
    done
fi

if [ -z "$maven_cmd" ]; then
    echo 'Maven is required. Install Maven 3.8+ and rerun this script.' >&2
    exit 1
fi

"$maven_cmd" --batch-mode verify
java -cp target/classes app.Main
