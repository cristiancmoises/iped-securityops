# Source origins for the native Guix dependency work

These are fixed-output **source origins**, not complete packages, a
binary repository, or a claim of an offline source build. Evaluate
individually with `guix build --no-substitutes -d -f FILE.scm`.
Each definition evaluated twice to the same derivation in the tested
Guix revision.

- c3p0 0.15.1 and mchange-commons-java 0.7.1: Maven Central source JARs,
  verified against published SHA-1 sidecars (SHA-256 unavailable), then
  pinned by Guix SHA-256. ZIP CRC checks passed; they contain 150 and
  517 Java source files respectively, and upstream LGPL/EPL licenses.
- LZ4 Java 1.16.0: upstream release tag points to
  `2ad243ba626e6f01170e46cfafaada79c0069110`. The immutable commit
  archive matched every file of the tag archive (142 files).
- The LZ4 Java source JAR lacks the native C submodule; the official
  Git tree identifies the exact submodule as
  `aa4647fad575d01a874aaaadcdbe8e6a40e072f5`. Its separate origin
  contains the C sources and license. The eventual native recipe
  must include this separate origin at build time, not fetch it
  from the network.

Next: build these sources with declaratively pinned build tools and
dependencies, verify license notices and native JNI linkage, then
repeat the synthetic tests using the resulting packages. This folder
does not replace the prior JavaFX origin or the still-incomplete IPED
engine dependency closure. No binaries or profiles were installed.
