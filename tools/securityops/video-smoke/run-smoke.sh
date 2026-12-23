#!/bin/bash
# Generate a new synthetic AVI and validate the actual IPED thumbnail maker.
set -euo pipefail
base="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
app="$(realpath -- "${1:?usage: run-smoke.sh IPED_APP}")"
: "${JAVA_HOME:?set JAVA_HOME to the candidate JDK}"
ffmpeg="$(command -v ffmpeg)"
mplayer="$(command -v mplayer)"
work="$(mktemp -d "${TMPDIR:-/tmp}/iped-video-smoke.XXXXXXXX")"
printf 'Test output retained at %s\n' "$work"
mkdir "$work/home"
export HOME="$work/home"
"$ffmpeg" -nostdin -n -hide_banner -loglevel error \
    -f lavfi -i testsrc2=size=160x120:rate=12 -t 12 -c:v mpeg4 -q:v 5 \
    -threads 1 -map_metadata -1 -fflags +bitexact -flags:v +bitexact \
    "$work/synthetic-video.avi" </dev/null
chmod 444 "$work/synthetic-video.avi"
(cd "$work" && sha256sum synthetic-video.avi > original.sha256)
# Ensure the first invocation has already created its isolated config.
"$mplayer" </dev/null >"$work/mplayer-version.log" 2>&1
"${JAVA_HOME}/bin/javac" -cp "$app/lib/*" -d "$work" "$base/VideoSmoke.java"
"${JAVA_HOME}/bin/java" -Djava.awt.headless=true -cp "$work:$app/lib/*" \
    VideoSmoke "$mplayer" "$work/synthetic-video.avi" "$work" </dev/null
(cd "$work" && sha256sum -c original.sha256)
