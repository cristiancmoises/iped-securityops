#!/bin/bash
# Generate synthetic raster fixtures in a disposable offline laboratory.
set -euo pipefail
base="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
app="$(realpath -- "${1:?usage: run-smoke.sh IPED_APP}")"
: "${JAVA_HOME:?set JAVA_HOME to the candidate JDK}"
work="$(mktemp -d "${TMPDIR:-/tmp}/iped-image-smoke.XXXXXXXX")"
printf 'Test output retained at %s\n' "$work"
mkdir "$work/home" "$work/fixtures" "$work/classes"
export HOME="$work/home"
python3 - "$work/fixtures" <<'PY'
from pathlib import Path
import sys
d=Path(sys.argv[1])
w,h=160,120
rgb=bytearray()
for y in range(h):
    for x in range(w):
        rgb.extend((255 if x<80 else 0,255 if y<60 else 0,255 if x>=80 else 0))
(d/'pattern.ppm').write_bytes(f'P6\n{w} {h}\n255\n'.encode()+rgb)
PY
if command -v magick >/dev/null; then
    converter=(magick)
else
    converter=(convert)
fi
"${converter[@]}" "$work/fixtures/pattern.ppm" -compress LZW "$work/fixtures/pattern.tiff" </dev/null
"${converter[@]}" "$work/fixtures/pattern.ppm" "$work/fixtures/pattern.gif" </dev/null
python3 - "$work/fixtures" <<'PYMAGIC'
from pathlib import Path
import sys
d=Path(sys.argv[1])
assert (d/'pattern.tiff').read_bytes()[:4] in (b"II*\x00", b"MM\x00*")
assert (d/'pattern.gif').read_bytes()[:6] in (b"GIF87a", b"GIF89a")
assert (d/'pattern.ppm').read_bytes()[:2] == b"P6"
PYMAGIC
chmod 444 "$work/fixtures/"*
(cd "$work/fixtures" && sha256sum * > "$work/original.sha256")
"${JAVA_HOME}/bin/javac" -cp "$app/lib/*" -d "$work/classes" "$base/ImageSmoke.java" "$base/ImageNegative.java"
for file in pattern.tiff pattern.gif; do
    "${JAVA_HOME}/bin/java" -Djava.awt.headless=true -cp "$work/classes:$app/lib/*" \
        ImageSmoke "$work/fixtures/$file" </dev/null
done
"${JAVA_HOME}/bin/java" -Djava.awt.headless=true -cp "$work/classes:$app/lib/*" ImageNegative </dev/null
(cd "$work/fixtures" && sha256sum -c "$work/original.sha256")
