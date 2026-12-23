# Experimental Guix recipes for the IPED JDBC dependencies

The packages in `packages.scm` use the pinned upstream source JARs
for mchange-commons-java 0.7.1 and c3p0 0.15.1. They compile
offline with Java 11 target bytecode, preserve all non-source
resources except the source archive's manifest, and install both
upstream license texts and the license notice. The output contains
no copies of bootstrap JARs. The upstream license notice offers a
choice of LGPL-2.1-or-later or EPL-1.0.

From the repository root, evaluate without building:

```sh
guix build --no-substitutes -d -f tools/securityops/guix-jdbc/packages.scm
```

The dedicated `build-jar.sh` requires a fresh working directory
and absolute source and output paths. It requires JDK 17, coreutils,
findutils and an explicit compiler classpath; it does not download
anything. Java source and JAR file order are stable, and the JAR
timestamp is fixed. The Guix recipe pins the compiler classpath
(Config 1.3.4, Log4j API/core/1.2 compatibility bridge 2.25.6,
SLF4J API 1.7.25) as explicit hash-checked bootstrap inputs. The
compatibility bridge is not a legacy Log4j 1 implementation. These
bootstrap artifacts are not themselves compiled by this recipe;
a wholly source-built dependency closure is still a separate task.

The script ran twice on 2026-12-23 in a loopback-only unprivileged
CT with Temurin 17.0.21.1+2; the Guix derivations instead select
the current channel's OpenJDK 17.0.10, so their output hashes have
not been asserted. Both pilot pairs were byte-identical to each
other and to the earlier integrated runtime:

- mchange-commons-java: 1b5eb8164ec7c2c5f32b788b812c307252dae1fd67604394dc09c39c14b55a9e
- c3p0: a863dd9204c188771ba6f870ae4b5c8bfd17aac93c6d38872cfd518daca62b5d

H2 and SQLite synthetic connection-pool smoke tests passed using
the newly compiled pair with the strict reflection whitelist.
The 12 original synthetic evidence SHA-256 checks passed. The
first script trial failed because the Log4j core compiler JAR
was missing; the corrected explicit classpath passed twice.

Two Guix derivation evaluations returned identical paths:

- /gnu/store/wm325rpai635k4p5lfpixm504q0spwzx-java-mchange-commons-java-iped-0.7.1.drv
- /gnu/store/v1jlkl9bkmxjb44d2j7r090cnf42zma9-java-c3p0-iped-0.15.1.drv

Channel Guix commit: deb6b7c54babe7d5f0fc2af0752308db7d0e52a6.
These are evaluated candidates, not built or installed Guix
packages. The isolated CT has no Guix daemon; no laptop build
or package installation was started. No binaries published.
