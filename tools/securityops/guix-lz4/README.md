# Experimental Guix LZ4 Java/JNI package

The x86_64-linux candidate uses the pinned upstream Java source,
exact LZ4 C submodule archive, and MVEL 2.6.0.Final template
generator as a SHA-256-pinned build-only bootstrap input. No
Maven dependency resolution or network access is required by the
build script. The generator emits 16 sources, 62 Java sources
compile to Java 7 bytecode, and the Java 9 multi-release variant
is compiled separately. Five native translation units compile
with the upstream hardening flags, including explicit Linux UAPI
headers. Both Java and C license texts remain in the JAR and are
installed separately by the Guix candidate.

The manual manifest preserves the automatic module name and
multi-release attribute, not the upstream OSGi release metadata.
The candidate is intentionally restricted to Linux amd64; other
platforms and Java 7 runtime operation have not been qualified.
The existing upstream native fast-decoder deprecation warning
remains; the synthetic test uses the safe decoder.

In the repository root, evaluate (do not build):

```sh
guix build --no-substitutes -d -f tools/securityops/guix-lz4/package.scm
```

On 2026-12-23 the same script ran twice in CT167 with no network,
JDK Temurin 17.0.21.1+2, Guix GCC 14.3.0 and Linux UAPI 6.12.17.
Both outputs reproduced the exact earlier integrated runtime:

- JAR: 2ff45444edd41ae905dd1cbe3116ab70d70fe514c1170a8c2dc2552f5b94e965
- JNI: 8ed2affb3abad71ace17ac210d551aada34d29d1f45a7a371a8cdbd1d9cfa3e3

JAR validation passed on both builds. Native/safe cross-decoding,
high compression and native/safe XXHash32/64 passed with the
embedded library. The JVM's native load log identifies the
extracted JNI file; the extracted file's SHA-256 matches the
compiled library. The original 12 synthetic images/segments
remained byte-identical by SHA-256.

Two Guix derivation evaluations produced the same path:
`/gnu/store/sjdp6k57hpaiyl465kjdvq298bi7vi33-java-lz4-iped-1.16.0.drv`.
The Guix recipe selects OpenJDK 17.0.10 (different from the CT
pilot); no actual Guix build was performed, and no package was
installed or distributed. The full source-only generator closure
and upstream test-suite coverage remain open.
