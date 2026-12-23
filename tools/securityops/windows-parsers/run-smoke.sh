#!/bin/bash
# Run only against the synthetic fixtures bundled with this directory.
set -euo pipefail
base="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
app="$(realpath -- "${1:?usage: run-smoke.sh IPED_APP}")"
: "${JAVA_HOME:?set JAVA_HOME to the candidate JDK}"
test -r "$app/conf/ExternalParsers.xml"
for tool in sccainfo rifiuti-vista rifiuti2 evtxexport evtexport; do
    command -v "$tool" >/dev/null
done
work="$(mktemp -d "${TMPDIR:-/tmp}/iped-windows-smoke.XXXXXXXX")"
printf 'Temporary test output retained at %s\n' "$work"
(cd "$base/acceptance-input-v2" && sha256sum -c "$base/acceptance-v2.sha256")
"${JAVA_HOME}/bin/javac" -cp "$app/lib/*" -d "$work" "$base/VerifyWindowsParsers.java"
f="$base/acceptance-input-v2"
"${JAVA_HOME}/bin/java" -cp "$work:$app/lib/*" VerifyWindowsParsers \
    "$app/conf/ExternalParsers.xml" \
    PrefetchParser "$f/CT167SYNTH.EXE-167ABC00.pf" CT167SYNTH.EXE \
    RecycleBinParser "$f/"'$I167ABC' CT167_RECYCLE_MARKER \
    RecycleInfo2Parser "$f/INFO2" CT167_INFO2_MARKER \
    EvtLogParser "$f/ct167-synthetic.evt" CT167_EVT_MARKER
(cd "$f" && sha256sum -c "$base/acceptance-v2.sha256")
