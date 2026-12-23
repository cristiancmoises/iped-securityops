#!/bin/sh
# Offline build of the pinned source JAR, with stable resource ordering.
set -eu
export LC_ALL=C TZ=UTC
test "$#" = 3
source_jar=$1
output_jar=$2
classpath=$3
case "$source_jar:$output_jar" in /*:/*) ;; *) exit 2;; esac
test ! -e "$output_jar"
mkdir source classes
(cd source && jar xf "$source_jar")
find source -type f -name '*.java' | sort > sources.list
test -s sources.list
javac --release 11 -encoding UTF-8 -classpath "$classpath" -d classes @sources.list
(
  cd source
  find . -type f ! -name '*.java' ! -path './META-INF/MANIFEST.MF' -print |
    sort | while IFS= read -r resource; do
      mkdir -p "../classes/$(dirname "$resource")"
      cp "$resource" "../classes/$resource"
    done
)
test -s classes/LICENSE
test -s classes/LICENSE-LGPL
test -s classes/LICENSE-EPL
(
  cd classes
  find . -type f | sort > ../entries.list
  jar --create --file "$output_jar" --date=2025-01-01T00:00:00Z @../entries.list
)
jar --validate --file "$output_jar"
