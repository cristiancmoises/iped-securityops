#!/bin/sh
# Build the pinned Linux amd64 Java/JNI LZ4 candidate offline.
set -eu
export LC_ALL=C TZ=UTC SOURCE_DATE_EPOCH=0
test "$#" = 4
java_src=$1
native_src=$2
mvel=$3
out=$4
: "${JAVA_HOME:?set JAVA_HOME to JDK 17}"
: "${LINUX_UAPI:?set LINUX_UAPI to Linux UAPI include directory}"
test "$(uname -m)" = x86_64
test ! -e "$out"
case "$java_src:$native_src:$mvel:$out" in /*:/*:/*:/*) ;; *) exit 2;; esac
test -r "$LINUX_UAPI/linux/limits.h"
tar -xzf "$java_src" --strip-components=1
mkdir -p src/lz4 generated classes obj
tar -xzf "$native_src" --strip-components=1 -C src/lz4
(cd src/build/source_templates && "$JAVA_HOME/bin/java" -Dout.dir=../../../generated -cp "$mvel" org.mvel2.sh.Main ../gen_sources.mvel)
find generated src/java src/java-unsafe -type f -name '*.java' | sort > sources.list
test "$(wc -l < sources.list)" -eq 62
"$JAVA_HOME/bin/javac" -source 7 -target 7 -g -encoding UTF-8 -d classes @sources.list
mkdir -p classes/META-INF/versions/9
find src/java9 -type f -name '*.java' | sort > sources9.list
"$JAVA_HOME/bin/javac" --release 9 -g -encoding UTF-8 -cp classes -d classes/META-INF/versions/9 @sources9.list

flags="-march=x86-64 -mtune=generic -Wa,-mbranches-within-32B-boundaries -O2 -fno-omit-frame-pointer -fstack-protector-strong -fstack-clash-protection -Wformat -Werror=format-security -fPIC"
for src in src/jni/net_jpountz_lz4_LZ4JNI.c src/jni/net_jpountz_xxhash_XXHashJNI.c src/lz4/lib/lz4.c src/lz4/lib/lz4hc.c src/lz4/lib/xxhash.c; do
  name=$(basename "$src" .c)
  extra=
  test "$name" != xxhash || extra=-fno-tree-vectorize
  "${CC:-gcc}" $flags $extra -Isrc/lz4/lib -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/linux" -isystem "$LINUX_UAPI" -c "$src" -o "obj/$name.o"
done
native_dir=classes/net/jpountz/util/linux/amd64
mkdir -p "$native_dir"
"${CC:-gcc}" -shared obj/net_jpountz_lz4_LZ4JNI.o obj/net_jpountz_xxhash_XXHashJNI.o obj/lz4.o obj/lz4hc.o obj/xxhash.o -o "$native_dir/liblz4-java.so"
cp LICENSE.txt classes/LICENSE.txt
cp src/lz4/lib/LICENSE classes/LICENSE-lz4.txt
cat > manifest.mf <<'MF'
Manifest-Version: 1.0
Automatic-Module-Name: org.lz4.java
Multi-Release: true
Implementation-Version: 1.16.0

MF
(
 cd classes
 find . -type f | sort > ../entries.list
 "$JAVA_HOME/bin/jar" --create --file "$out" --manifest ../manifest.mf --date=1980-01-01T00:00:02Z @../entries.list
)
"$JAVA_HOME/bin/jar" --validate --file "$out"
