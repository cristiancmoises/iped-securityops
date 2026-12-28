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

## Declared dependency baseline (2026-12-28)

Run the offline source inventory from the repository root:

```sh
python3 -B tools/securityops/guix-origins/direct_dependency_inventory.py .
python3 -B tools/securityops/guix-origins/test_direct_dependency_inventory.py
```

The scanner follows local reactor modules and local parent metadata, resolves
local version properties and explicit dependency management, and records
managed imports, declared scopes, optional flags and profiles. It does **not**
resolve external BOM contents, activate Maven profiles, traverse transitive
dependencies, verify source archives, or grant a redistribution license.
Unconfirmed external artifacts remain unreviewed.

On the current candidate, two runs in the isolated CT produced identical JSON
(SHA-256 `8441f496123018199aaf93fae6f4d730d5105be25a58ade9f7b4a3ed5bd1476c`):
178 declarations, including 162 direct and 16 managed declarations; 128
distinct direct coordinates, of which 117 are external. All declared direct
versions resolved locally (153 explicit, 9 local dependency-management
references). This is a starting point, not a complete effective Maven BOM.
The PhotoDNA API is marked for manual license review, not silently substituted
or removed. Upstream [documents restricted availability of PhotoDNA](https://github.com/sepinf-inc/IPED/blob/master/iped-app/resources/config/IPEDConfig.txt);
no license to redistribute its API or implementation was established here.

The companion cache-metadata audit takes the preceding JSON and one or more
explicit local Maven cache roots, without contacting Maven Central:

```sh
python3 -B tools/securityops/guix-origins/direct_dependency_inventory.py . > declared.json
python3 -B tools/securityops/guix-origins/cached_source_inventory.py declared.json /path/to/local/repository
python3 -B tools/securityops/guix-origins/test_cached_source_inventory.py
```

Two CT runs against three existing qualification caches returned identical JSON
(SHA-256 `44301a8d9e547c17b2753db7fdfb05505266b58a08c5e297b5b6a85507bccdcc`).
Of 117 external direct coordinates, 98 had local POMs and binary files, 18
had no POM in those caches, and the one restricted PhotoDNA coordinate was
not opened. 62 POMs contained explicit license names; no POM hash conflicts
were observed. No source JARs were present in those three Maven cache roots.
This does not mean source archives elsewhere are unavailable: separately
pinned sources and their actual license texts still need to be reconciled.
Neither binary presence nor a POM license label establishes redistribution
rights. The audit deliberately does not inspect or retrieve restricted
artifacts.

## First effective offline dependency tree

Expanding the read-only cache inventory to ten previously qualified cache and
input roots recovered seven additional POMs and binary files: 105 of 117
external direct coordinates had local metadata, 11 remained absent, one
was excluded for manual license review. 69 POMs contained license names.
Two inventories were identical (SHA-256
`c48eac793231b1d33c639162874c04f294069fd7456cf3090d5d74626d4e118f`).
There were no source JARs in those roots; separate native-source origins are
still required.

On the isolated CT, the exact current project POMs were copied to a fresh
working directory, and Maven Dependency Plugin 3.8.1 was run twice offline
with Java 17 and the already qualified local repository:

```sh
mvn -o -B -ntp -C -pl iped-parsers/iped-parsers-impl -am \
  org.apache.maven.plugins:maven-dependency-plugin:3.8.1:tree
```

All six selected reactor modules (parent, API, utilities, parsers parent,
java-dbf and parser implementation) returned success. The normalized
dependency lines were identical, 132 entries and 84 distinct resolved
coordinates (112 compile entries, 20 test entries), SHA-256
`4d0fee17407df645abbc5aeea8cbb5f88c211d910aeaa9409bdff0e7564da546`.
This is the effective dependency tree for the selected reactor, not the
complete IPED engine/app. The engine was not selected; no PhotoDNA
dependencies appeared in the tree. No software was compiled or installed,
and no binary or source license is inferred from dependency resolution.
