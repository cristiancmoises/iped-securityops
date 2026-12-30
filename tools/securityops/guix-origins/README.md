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

## Reconciled pinned source archives

The effective six-module tree contains three Bouncy Castle 1.87 coordinates
and LZ4 Java 1.16.0. Six independently retained source archives were
rechecked in the isolated CT against the existing Guix fixed-output hashes
(including the separate BC utility and LZ4 native inputs). All six matched;
ZIP CRC checks passed on the four source JARs. The following source counts
are archive member counts, not compiled class counts.

| Source input | Java/C/C++/header files | SHA-256 |
| --- | ---: | --- |
| bcmail-jdk18on 1.87 | 41 | `a4e187a50e2e6ae0ea6536435bf5213e89920e8407ebf5c1d051f0faff900610` |
| bcpkix-jdk18on 1.87 | 855 | `7fc110673a24b6b43565d723bc42f5b03a31049555493158e8a308b632a69477` |
| bcprov-jdk18on 1.87 | 3129 | `80f01e81d834fef90f50d1c63d5f5cb9b0fc9d5a71b6e8b105e47c88349a15db` |
| bcutil-jdk18on 1.87 | 593 | `764043f9d808b5504abef712b252cd0edb27439a84a1372ffbca5cea6adfb563` |
| LZ4 Java 1.16.0 | 74 | `1920990fc768fc5959b46026bdf4f68d78b7e7e122d8c90ec4ec56b02ad81376` |
| Pinned LZ4 native submodule | 80 | `d3690dcdd05d0f6762e1494379f323cad6bc161e1fd0bff16ee3592cb4bd1ecb` |

The four Bouncy Castle archives include identical MIT license texts (SHA-256
`0e01f1549c9022f406392ac2947d32223b7c2e977d21ea2f8c182fdeb4dae5fd`).
The LZ4 Java root license is Apache-2.0 (SHA-256
`cfc7749b96f63bd31c3c42b5c471bf756814053e847c10f3eb003417bc523d30`).
The separate LZ4 native archive explicitly distinguishes the BSD-2-Clause
library from GPL-2.0-or-later components outside the library unless otherwise
specified; the package must retain applicable notices and account for the
actual source subset it compiles. No license has been inferred from a binary
or Maven metadata label alone.

Four of the 84 resolved coordinates thus match exact reviewed source origins
in this particular reconciliation. BC utility and LZ4 native are additional
build inputs, not two additional matches in the recorded effective tree.
The other 80 coordinates remain to be reconciled in this pass, including
the local reactor coordinates; this count is not the number of packages
still needing a new Guix recipe. No native build, new artifact download,
PhotoDNA inspection, or public binary distribution took place in this check.

## DBX and Jep source origins

Two further exact coordinates in the selected reactor have fixed-output
origins, with package builds still pending:

- `net.sf:java-dbx:1.1-p6` (test scope): the official annotated tag
  `1.1-p6` still dereferences to
  `7fc3ca566c2f57b82f574aacf05104862e89328c`. The immutable commit
  archive SHA-256 is
  `9dd797f661c39f65a9fb6c1a5e7be6946a9857a16ded6233da4ccfc4e8831b2c`.
  Its 13 regular files (11 Java sources) matched the previously qualified
  CT167 Git archive by sorted per-file SHA-256; its compressed archive
  differs because of the archive generator. The DBX adapter contains the
  GPL-3.0-or-later notice, but the archive lacks a standalone license file.
  Preserve all notices and include the applicable license/corresponding
  sources; the source-built DBX tests are documented separately in
  [dbx-smoke](../dbx-smoke/README.md).
- `black.ninia:jep:4.0.3` (compile scope): upstream tag `v4.0.3`
  resolves to `ea9493b07637f939a8e0099a5f54a5aba1790940`. The official
  commit archive SHA-256
  `93720152c0a12a0647a5a2899f6e3c63fc97eda040f2c8e7e3ddc73b715f5ce3`
  matched the source copy retained in CT167 byte for byte. Its POM
  confirms the exact coordinate and its included zlib/libpng license
  text SHA-256 is
  `c2bc7dc0ccce3a0091dd3b6b522b8cbab35d65b85c89d019c90edc42fb39fd11`.
  The archive contains 255 Java/C/header/Python source files. JNI,
  CPython and complete native packaging requirements remain separate.

Both new origin definitions evaluated twice to identical Guix derivations.
This extends the source-origin reconciliation to six of the 84 effective
coordinates, plus the two separate native/utility inputs described above.
No new native compilation, installed package or binary publication is
claimed by this step.

## Telegram decoder source identity

The official upstream fork's annotated tag `1.0.14` dereferences to
`1410ac070194a239cbf183edef402040f6b78f2f`. The exact commit archive
SHA-256 `477175b78d68d7853c83126d88e93f67115eb1d821e0ba24e443ed5f072f41fd`
was independently confirmed on the isolated CT. It contains 74 regular
files, including 65 Java source files. The parent POM declares
`dpf.ap:telegram-decoder:1.0.14`, with API and implementation modules.
The effective tree also contains JitPack-style aliases under
`com.github.sepinf-inc.telegram-decoder`. The source relationship is
established by the official fork/tag and module POMs; native Maven alias
mapping and binary equivalence have not yet been qualified.

The API module includes the Apache-2.0 license (SHA-256
`cfc7749b96f63bd31c3c42b5c471bf756814053e847c10f3eb003417bc523d30`);
the implementation includes the GPLv3 license (SHA-256
`3972dc9744f6499f0f9b2dbf76696f2ae9b23dde66d6af86c9dfb36986`).
Preserve the separate licensing and notices in the eventual package.
The new fixed-output origin evaluated twice to the same derivation.
No Java compilation or distribution was performed.

The cached Java PST POM for `0.9.5-20210209-p1` instead points to an
older upstream Java PST tag. It is not evidence of the exact patched
source. The PNG reader's cached POM lacks usable SCM and license
metadata, and the candidate's custom Tika p1 version remains to be
reconciled. Do not substitute arbitrary newer releases for these pins.

## PNG reader source identity

The official IPED fork [sepinf-inc/png-reader](https://github.com/sepinf-inc/png-reader)
has no release tag for this coordinate, but its immutable commit
`c3814c667f11d2c2fdc87a5b6d625b61681d151a` contains a POM declaring
exactly `github.sepinf:png-reader:jdk11+28-p1`. IPED introduced this
dependency at `f90306801c50ce473a7b415220312b4b2c5c2e2b` (issue #827).
The codeload archive SHA-256 is
`66a7feb0eddaf80dae7c5f5fcc267cb31cebec852aabb631b53586df5b7cfac3`,
independently verified after transfer to CT167. It contains eight regular
files, four Java sources and the ImageIO SPI registration descriptor.
All four Java headers identify GPL-2.0-only with the Oracle Classpath
exception; keep their original notices and supply the applicable GPL and
Classpath exception texts in any eventual redistribution (the fork
archive lacks a standalone license file). The fixed-output source origin
evaluated twice to the same Guix derivation, with no compilation or new
binary distribution. Exact cached JAR equivalence and Java module-access
requirements remain to be tested.

For PST, the fork history includes the February 9, 2021 changes
`b3f1b362f559c365495f6b7a74bd98288634dab0` and
`c1d1ff71a25e2436a4b18b89360980353b47e9c0`. At the latter commit the
POM still declares `0.9.5-SNAPSHOT`, not
`0.9.5-20210209-p1`. IPED changed that coordinate on April 30, 2021 at
`b5294b02e9bfb4f0a4f6217f6fbdf5e9a978e816`. No matching upstream tag
was found; this is provenance context, not a verified exact origin.
IPED's Tika change `09235403f1044c940bd73bf6f9db7af10efbd858` identifies
the EML detection workaround TIKA-3771; the exact custom p1 artifact
source remains unverified. Do not replace either custom pin without
matching its sources and behavior.

### PNG cached artifact and license checks

The official OpenJDK annotated tag `jdk-11+28` dereferences to
`da75f3c4ad5bdf25167a3ed80e51f567ab3dbd01`. The complete [license
file](https://github.com/openjdk/jdk/blob/da75f3c4ad5bdf25167a3ed80e51f567ab3dbd01/LICENSE)
from that commit and tag matched byte for byte, including the Classpath
exception; its SHA-256 is
`4b9abebc4338048a7c2dc184e9f800deb349366bdf28eb23c2677a77b4c87726`.
The exact text is preserved in
[png-reader-OPENJDK-LICENSE](png-reader-OPENJDK-LICENSE) and was verified
in CT167 as a proposed licensing input for the eventual package.
Preserve each Java header as well.

Both retained cached JARs have identical SHA-256
`b4717d95fa77d71e58ab13e85002222bc8d405c1aa316b7e1734907269054f35`
(47,378 bytes), valid ZIP CRCs and five Java 8 class files (major 52).
The four named Java sources match their corresponding class entries; the
fifth, `PNGImageDataEnumeration`, is declared in `PNGImageReader.java`.
The ImageIO service registration is byte-identical to the source
descriptor. This confirms structural agreement, not compiler output
equivalence or parser behavior. A native compile and image fixture tests
remain pending; do not redistribute the cached JAR as a source build.

### PNG reader: isolated source compilation and runtime parity (2026-12-29)

The exact archived source above was verified by SHA-256, then compiled
twice in CT167 with the retained Temurin JDK 17.0.21.1 using
`javac -source 8 -target 8 -encoding UTF-8` (one logical CPU, 256 MiB
heap, unprivileged account, no external dependencies downloaded). The
five class files and SPI descriptor had identical SHA-256 manifests
between the two builds. All class files target Java 8 (major 52).
The cached JAR classes differ byte-for-byte from these new classes;
`javap -p -s` nevertheless reports identical method/field descriptors
and declarations for all five classes. This is not a claim of JAR
binary equivalence or a completed Guix-native package derivation.

The [synthetic fixture](../image-smoke/PngProbe.java) loaded the actual
`png2` ImageIO provider from each independent build and from the cached
JAR on JDK 17. The JVM required exports of
`java.desktop/com.sun.imageio.plugins.common` and
`java.desktop/sun.awt.image` to unnamed modules. All three runs
produced identical output (SHA-256
`12a3acf8e1c753cb33a862c7bbf581934bc19ff336e1ca5c4e96c6171fc31f6a`):
18 pixel-exact cases (RGB, ARGB, grayscale, indexed and binary; sizes
1x1, 17x13 and 64x33), seven truncated-header cases rejected, and one
invalid-signature case rejected. No real evidence was processed. These
are bounded fixture checks, not an exhaustive PNG fuzz audit. Keep the
license texts and source notices described above; full native package
integration and whole-IPED requalification remain pending.

## Bencode, OpenJSON and Vinnie source pins (2026-12-29)

Three additional effective parser dependencies were matched to their exact
upstream tags and main POM coordinates. The immutable commit archives
were independently SHA-256 checked in CT167:

| Coordinate | Commit | Archive SHA-256 |
| --- | --- | --- |
| com.dampcake:bencode:1.4.1 | 7aae33c17824f3ac54f2469448ad99db6199861b | fc3b1b2bb6306f0db1528fa39df32aa5525edaeff0288225addcca0f790fc287 |
| com.github.openjson:openjson:1.0.12 | f968008a140414cd9a2505a071b2121688c07ea5 | 2c6dd4e1ad22d52fffdd2cfb66830d523112b5c52ca080e19c7cea09488f7803 |
| com.github.mangstadt:vinnie:2.0.2 | 406f6cfcf87e8b03b50ab249fe4c4a5df36a7b2c | 9e668bec276deb2c22ac0c366073e02b49b1557bcc0cec41efdd5dbfa97145c5 |

The Bencode source archive includes Apache-2.0 LICENSE; OpenJSON includes
Apache-2.0 LICENSE.txt and Android Open Source Project NOTICE. The Vinnie
archive's LICENSES contains MIT for Vinnie and Apache-2.0 for incorporated
Commons Codec code. Preserve these files and original source notices.
All three Guix fixed-output origins evaluated twice to identical
derivations. The complete Guix binary packages remain pending.

Two bounded JDK 17 source compilations per library (`--release 8`,
UTF-8, no downloaded compile dependencies) produced identical manifests.
The class-entry sets exactly matched their cached JARs: Bencode 9,
OpenJSON 9 and Vinnie 27. The original cached class major versions
were 52, 50 and 49 respectively, so this is not a byte-equivalence or
historical target-version claim. With explicit UTF-8 at runtime, both
builds passed all 100 selected upstream Bencode tests (JUnit 4.13.1),
188 OpenJSON tests (JUnit 4.12), and 33 Vinnie tests (JUnit 4.12).
Three Vinnie test classes use Mockito 1.10.19 and were not run; its exact
test dependency was unavailable in the selected cache.

### Bencode exact-length stream fix

The initial Bencode suite under the CT's unavailable locale failed
`testDecodeStringMultiByteCodePoints`: the fixture's implicit
`String.getBytes()` emitted fewer bytes than its declared length.
Explicit UTF-8 fixes that test's encoding. The underlying reader also
had an independent correctness problem: it discarded the result of a
single `read(bytes)`, thereby padding a truncated payload with zeroes
or returning corrupt data on a legitimate short read.

[BencodeShortReadTest.java](BencodeShortReadTest.java) reproduced three
failures in both the source build and the exact cached JAR: two truncated
payloads accepted, and a valid input read in one-byte chunks corrupted.
The two valid controls passed. The isolated
[bencode-short-read.patch](bencode-short-read.patch) uses
`DataInputStream.readFully` to complete reads or throw EOFException,
without changing the public API. Both patched compilations had identical
class manifests and passed all 100 upstream tests plus five regression
cases (105 each, UTF-8). The unmodified source archives and cached JAR
were preserved; the patch is not yet applied to the IPED runtime. This
addresses short-read integrity, not limits on declared allocation size,
nesting depth, or complete parser hardening.

### IPED TorrentFileParser runtime regression (2026-12-29)

[TorrentStrictProbe.java](TorrentStrictProbe.java) exercises the real
`TorrentFileParser.parse` entry point of the isolated Maven-aligned IPED
candidate on JDK 17 in CT167. It generates an entirely synthetic torrent,
validates its filename, recomputed info SHA-1 and the exact piece bytes in
the parsed text. It sets `IgnoreCorruptedCarved` for the strict path,
tests seven different read chunk limits, one ordinary recovery-path control
and four truncated inputs. No torrent client, network access or real
evidence is involved.

The original cached Bencode 1.4.1 JAR passed 7 of 12 cases: strict reads
limited to 1, 2, 3, 7 and 11 bytes failed with TikaException even though
the input was valid. Both independently compiled exact-read candidates
passed all 12 cases, including unchanged output and all four truncation
rejections. Runtime class origins were verified separately; the patched
classes were placed first on the classpath, without replacing any
existing JAR. This validates the strict-parser integration in a bounded
probe, not the behavior of all fragmented reads in the distinct incomplete
carving reader, nor a deployed IPED/Guix package.

To replay, compile the probe against the isolated candidate's library
classpath. Run with UTF-8, a bounded JVM and the selected Bencode class
directory first on the classpath; the program reports the actual Bencode
class origin and exits nonzero on a failing case.

### Incomplete carving reader: preserve actual bytes (2026-12-29)

The separate IPED `BencodedIncompleteInputStream` also assumed one bulk
read was enough. Unlike the strict Bencode reader, it must retain the
bytes actually recovered from an incomplete carved record. Immediate EOF
after a valid length caused an invalid array range (0 to -1); short reads
on valid input produced false incomplete markers and lost data.

[TorrentRecoveryExtendedProbe.java](TorrentRecoveryExtendedProbe.java)
reproduced 16 failures out of 26 controls against the original
Maven-aligned IPED parser candidate and patched strict Bencode classes.
It exercises the actual recovery reader and TorrentFileParser, including
seven fragmentation sizes, complete and partial strings, immediate EOF,
zero-length strings, and streams that return zero once on a bulk read.

The isolated fix accumulates actual bytes until the declared string
length or EOF, falls back to a single-byte read for a zero return, and
marks genuinely incomplete payloads without manufacturing padding.
Two independent JDK 17 compilations of the corrected IPED reader
(`--release 11`) produced identical class manifests. Each passed all 26
extended recovery controls, 12 strict-parser controls, and the three
existing BitTorrent file/resume parser tests (JUnit 4.13.2 runtime).
The tests were run in CT167 with candidate classes before the preserved
runtime jars. No evidence files or existing jars were changed.

This is a scoped short-read/EOF correction; limits on declared allocation
size, more general malformed structure handling, full native Maven/Guix
builds, and full application regression remain separate gates.

### Incomplete dictionary structure (2026-12-29)

The recovery reader returned a partial dictionary without marking it
incomplete if an outer or nested closing delimiter was absent or an
invalid value was caught. The real TorrentFileParser consequently
omitted its incomplete-evidence warning in these situations.

[TorrentStructureProbe.java](TorrentStructureProbe.java) exercised 12
dictionary controls and four actual TorrentFileParser cases on the
previous short-read-corrected reader. Ten of 16 failed because of the
missing incomplete flag. The fix marks dictionary EOF and caught value
failures, stops consuming tokens once incomplete, and retains recovered
entries. It preserves the complete-input behavior and the existing
partial-payload recovery policy.

Two independently compiled JDK 17 candidates (release 11) in CT167 had
identical class manifests. Each passed 16 structure controls, 26 previous
recovery controls, 12 strict-parser controls, and all three selected
upstream torrent/resume tests (57 per build). The runtime class origins
were checked; existing runtime jars were not replaced. This verifies
the incomplete warning and preserved recovered filename/prefix on the
tested fixtures; it does not validate info-hash provenance for arbitrary
malformed dictionaries, allocation limits, or the full IPED package.

### Raw info-hash provenance on the recovery path (2026-12-29)

[BEP 3](https://bittorrent.org/beps/bep_0003.html) specifies SHA-1 of
the original encoded info value; re-encoding is equivalent only when
the decoder completely validates the encoding. The previous recovery
path could report the same reconstructed digest for distinct original
bytes, a truncated dictionary, or ambiguous duplicate info keys.

[TorrentRawInfoHashProbe.java](TorrentRawInfoHashProbe.java) reproduced
nine failures out of 14 synthetic cases against the existing parser.
The fix captures the original top-level info value via a digest below
the pushback layer, with no extra payload buffer. A fully recovered info
dictionary retains its exact digest even if an outer delimiter or
trailer is malformed (the existing incomplete warning remains).
Incomplete info dictionaries and duplicate top-level info keys do not
produce a torrent-info-hash metadata field. Other recovered fields,
including the filename and pieces, remain available. A raw digest of
a noncanonical encoding is evidence of those bytes, not an assertion
that the torrent is valid or that its content is authenticated.

Two independent native JDK 17 compilations of the three affected IPED
classes (`--release 11`) in CT167 produced identical class manifests.
Each passed 14 new raw-hash controls, 16 structure, 26 extended recovery,
12 strict and three existing upstream torrent/resume tests (71 per
build). Existing JARs and fixtures were preserved. This is deliberately
scoped to the default recovery reader; the separate strict decoder
retains the previous re-encoding logic and still needs its own raw
provenance/canonical validation. Allocation and nesting limits and the
full native application build are separate work.

### Raw info-hash provenance on the strict path (2026-12-29)

[TorrentStrictRawInfoHashProbe.java](TorrentStrictRawInfoHashProbe.java)
reproduced seven failures out of eleven synthetic strict-parser cases:
unsorted dictionaries, leading-zero number or length encodings, and
duplicate top-level info keys resulted in a reconstructed rather than
original digest. The strict BencodeInputStream remains responsible for
parsing, including rejecting truncated input. A private subclass records
original bytes below its pushback buffer only for the first top-level
info value, finalizes the digest on completion of the corresponding
dictionary, and suppresses ambiguous duplicate info values. With byte
values enabled, readString is used by the underlying decoder for keys.
This change does not relax strict decoding or assert that accepted
noncanonical torrents are valid.

Two independent native JDK 17 compilations (release 11) in CT167 produced
identical class manifests. Each passed 11 strict raw-hash, 14 recovery
raw-hash, 16 structure, 26 extended recovery, 12 existing strict-parser
(including four truncated rejection cases), and three upstream
torrent/resume tests: 82 checks per build. The candidate classes preceded
the preserved runtime JARs and the previously patched Bencode classes.
Full Maven/Guix build and allocation/nesting bounds are separate gates.

### Native dd-plist and JSON-java source qualification (2026-12-29)

Two further coordinates from the effective parser dependency tree:

| Maven dependency | Immutable upstream commit | Source SHA-256 | Declared license |
| --- | --- | --- | --- |
| com.googlecode.plist:dd-plist:1.26 | `6a36a4e94f5c5b1877e5a4409e7937125dc03db0` (tag v1.26.0) | `e51afe5b8bf328e20b9eb186dfc383a3514385e5864213e9dbe9065dc72c14b9` | MIT; source LICENSE.txt |
| org.json:json:20250517 | `24fafcffebf2f217fe7aa2d60438019893a0a509` (tag 20250517) | `e4af703c6569a03295e520e81b6fc882a97ea194d3f2b8372f417a189fa142f6` | Public Domain; source LICENSE |

The tagged POMs have the exact Maven coordinates, not merely matching
artifact names. The archives were independently hashed after transfer to
CT167. Both source-origin derivations were evaluated twice with identical
derivation paths. No proprietary components were obtained.

The two libraries were compiled independently twice in CT167 using JDK17
`--release 8`, UTF-8, one active processor and a bounded JVM. The class
manifests were identical between native builds (25 dd-plist and 31
JSON-java class files). The class sets and major version 52 match the
preserved runtime JARs; the class bytes do not match the cached compiler
outputs. Public member signatures from javap match, with a single
anonymous class final-modifier difference in each library.

Each build passed 497 upstream JSON-java tests from 14 independent test
classes and four actual IPED SafariPlistParserTest cases with the
candidate classes first in the runtime classpath. Five upstream JSON
test classes depending on unavailable exact Mockito/JSONPath test
dependencies were excluded explicitly. The first JSON run had two
fixture-path failures, resolved by running from the upstream repository
working directory rather than altering tests. The dd-plist upstream
JUnit 5 suite has not been executed; its exact test runner was not
available in the selected caches. The original runtime JARs were not
modified, and complete native Guix packaging remains pending.

Source origins: [dd-plist](dd-plist.scm) and [JSON-java](json-java.scm).

### Native j2html and APK parser source qualification (2026-12-29)

| Effective Maven dependency | Immutable tag and upstream commit | Source SHA-256 | Declared license |
| --- | --- | --- | --- |
| com.j2html:j2html:1.6.0 | j2html-1.6.0, `dcc7258c8ea8d5036108e49dc00f1e30a4e6d088` | `2650d0cb67f03d7442eb8c608bd7af4e685c9151ff8073a3b8810d316ec3d6e1` | Apache-2.0 |
| net.dongliu:apk-parser:2.6.10 | v2.6.10, `e10eeb198d028c49e09a0fca6a25bdb3998a282c` | `dc10316734de49f4ec6eaf68d74aeaa410c2b93afbaa68d15a8915b3f4025e5b` | BSD-2-Clause |

Both tagged POMs identify the expected Maven coordinates. Source licenses
were inspected and both archives verified after transfer to CT167.
Two independent native JDK17 builds, release 8 for j2html and release 7
for apk-parser, produced identical class/resource manifests. The
275 and 159 class sets and major versions match the existing runtime
JARs, not their exact class bytes. j2html public signatures match;
apk-parser has only two anonymous-class final-modifier differences
in the javap comparison. APK compilation used the already-aligned IPED
BC 1.87 and jsr305 3.0.2 runtime, not the older optional versions in
the upstream POM.

Each build passed 85 non-benchmark upstream j2html tests (JUnit 4.13.1,
Hamcrest 3.0 in place of unavailable hamcrest-library 1.3) and the
upstream apk-parser BuffersTest (JUnit 4.12, Hamcrest core 1.3).
The benchmark and comparison tests and APK tests based on upstream
third-party application/signature fixtures were not executed.

The reproducible [synthetic APK generator](make-synthetic-apks.py)
creates a minimal Android binary XML manifest and an archive missing
its manifest; no third-party APK is used. The [integration probe](NativeReportApkProbe.java)
passed 20 checks per build, including HTML text/attribute escaping,
Unicode and tag structure, file and memory APK readers, package/version,
permissions and manifest comparison, absence of icons, and the actual
IPED APKParser's extracted body and MIME type. The missing-manifest
control was rejected and both fixture hashes remained unchanged.
Full signature verification, real-world APK corpus, full dependency
closure, and Guix application integration are separate gates.

The [j2html](j2html.scm) and [apk-parser](apk-parser.scm) fixed-output
source origins evaluated twice to identical derivation paths.

### ez-vcard source and vCard 4.0 telephone provenance (2026-12-29)

- Exact coordinate `com.googlecode.ez-vcard:ez-vcard:0.10.6`, upstream
  tag 0.10.6 commit `e5f0603945dc364abc95ab64a4cde3e98cf03a25`,
  source SHA-256
  `b6a32f9ebead89077688d6af93b9accdddcf02ffc436d0db7bc604f1eb16f605`.
  Upstream BSD-2-Clause license and embedded Apache-2.0 Commons Codec
  source notices retained. Fixed-output [origin](ez-vcard.scm) evaluated
  twice identically.
- Two native JDK17 `--release 7` builds in CT167 generated identical
  278-class and seven-resource manifests, following POM resource
  substitutions. Runtime JAR's class set is identical but uses Java 5
  bytecode; the native build uses Java 7. javap differences include
  anonymous class modifiers, compiler bridge methods and the aligned
  Jackson exception declaration. No claim of byte-identical cached JAR
  or complete ABI parity. Source-native Vinnie 2.0.2, cached jsoup
  1.13.1, FreeMarker 2.3.30 and the IPED-aligned Jackson 2.18.11
  were used for this bounded compilation; complete native closure
  remains pending.
- Each native build passed 85 selected upstream utility tests, using
  exact JUnit 4.12 and Hamcrest core 1.3. Full upstream suite (including
  unavailable mock/XML/equality test dependencies) not qualified.
- Synthetic v3/v4 cards reproduced missing URI-valued telephone
  metadata and absent numbers in `printHtmlFromString`. Normal
  text numbers are still preserved. `telephoneValue` returns text
  when present and otherwise the tel URI, including extension and
  local phone-context. The two actual JUnit regressions were red on
  the original parser and green on each of two independent native
  candidate compilations (release 11, identical class manifests).
  The additional [VCardUriProbe](VCardUriProbe.java) passed 21
  synthetic checks per candidate when invoked with `--require-uri`.
  No personal contact fixture is needed for this test. The existing
  FreeMarker rendering template and original runtime JARs were
  preserved. Full Guix/GUI and Zupt integration gates remain.

### TwelveMonkeys 3.8.2 source qualification (2026-12-29)

The offline effective Maven tree identifies the exact 3.8.2 coordinates
for common-lang, common-io, common-image, imageio-core, imageio-metadata,
and imageio-tiff. The upstream `twelvemonkeys-3.8.2` tag resolves to
`447ef6b8eb4864d4a68a25472bd03f9cac33d4bb`, archive SHA-256
`896b7980e9b41ead67555f00dd8af3e600bbb8c6e3beee0ccf426b9ed9e4f413`.
The BSD-3-Clause [source origin](twelvemonkeys.scm) evaluated twice to
identical derivations. Upstream license and notices remain in the source.

Five modules (common-lang, common-io, imageio-core, imageio-metadata,
imageio-tiff) compiled twice in CT167 with JDK17 `--release 8` and
identical class/resource manifests (329 classes; same class names as
cached 3.8.2 JARs). `--release 7` failed because XMPReader uses secure
XMLConstants external-access controls introduced in Java 8; the controls
were retained. The reference common-image 3.8.2 JAR was a bounded compile
and runtime input because optional provided JMagick 6.2.4 source has not
been qualified. Full six-module native closure is therefore pending.

Both builds passed 256 selected upstream JUnit tests (one ignored in each,
JUnit 4.13.2/Hamcrest 3.0). TIFFStreamMetadataTest requires unavailable
Mockito and was excluded after a compile attempt. Other upstream tests
and their dependencies remain unqualified. The synthetic
[TwelveMonkeysTiffProbe](TwelveMonkeysTiffProbe.java) passed 33 controls
per build: independent JDK TIFF writer LZW/PackBits/Deflate, native
LZW writer, multipage count, pixel equivalence, dimensions, metadata,
truncated input rejection, and original input hash preservation.
No third-party fixture or personal data used. No runtime downgrade:
the aligned IPED runtime currently uses imageio-tiff 3.10.1; the tests
above qualify the separate declared 3.8.2 closure only. Full IPED native
build and GUI/export validation remain independent gates.

#### Common-image and JMagick compile-only closure (2026-12-29)

The historical [JMagick homepage](https://javabog.dk/jmagick/old_website/www.yeo.id.au/jmagick/)
links two release archives, 6.2.4-0 and 6.2.4-1. Both contain LGPL-2.1
license text. The fixed [6.2.4-0 origin](jmagick-6.2.4-0.scm) has SHA-256
`7cf77647f23aea96af0b883871b609f115fe377adee82900efd2e3750b884bc4`;
the [6.2.4-1 origin](jmagick-6.2.4-1.scm) has SHA-256
`f701e7d8e6c3b98d6b5fd9df9ad01e5271b805506b9a0685f9a9d3d5ee7e5a70`.
The Maven 6.2.4 reference JAR matched Maven Central's published SHA-1
and has SHA-256
`aace9941b54908cd7cef5a2985bc3d4d5971a5b5bf64ab7e00c032cf5953b697`.
All 39 Java sources under src/magick are byte-identical between the two
historical archives. Java-only compilation with JDK17 --release 7
produced 41 classes; all 36 reference classes have identical public
signature/descriptor/constant output. Five additional classes are
present (MapMode, MontageMode, QuantumTypes, StorageType, TimerState).
The exact historical Maven packaging variant remains unidentified.
No native ImageMagick/JNI library was built, loaded or installed.

With each source-built Java interface as a **provided compile-only**
input, common-image 3.8.2 produced 51 classes, matching the reference
class set. Both class/resource manifests are identical. The three
downstream imageio modules were then rebuilt against native common-image
and native common-lang/common-io, with no cached TwelveMonkeys JARs.
Both rebuilt output manifests matched byte-for-byte. The four common-image
upstream test classes passed 78 tests per build (two ignored); the
previous 256 selected upstream tests (one ignored) and 33 synthetic TIFF
checks passed per rebuilt variant. Runtime test classpaths intentionally
excluded JMagick entirely. This qualifies the bounded six-module pure
Java path; native JNI functionality, exact Maven provenance and full
Guix/IPED integration are separate pending gates. No runtime downgrade
or feature removal is authorized.

### jsoup 1.13.1 and FreeMarker 2.3.30 reference origins (2026-12-30)

The exact historical Maven artifacts were located in the preserved offline
test cache. These are reference dependencies only, not proposed current
secure production versions.

The [jsoup source origin](jsoup.scm) fixes the upstream annotated tag
`jsoup-1.13.1` (tag object `66a943b971ffb7c0cd8efbba5195a25cf5028893`,
peeled commit `dcf3c8ba5a0963260999f463ee80b6a787928bb9`), archive SHA-256
`6a779f68f676fd3805842f7b31feec420adc3dd0d299486566e58a2cb0d71e8a`.
MIT license retained. Two JDK 17.0.21.1 compilations using `--release 7`
produced identical manifests of 249 classes. All 244 cached JAR classes
matched the native public/protected javap signatures; the five additional
classes are example programs, not included in the cached release.
The binary JAR SHA-256 is
`e2b99c0d2fa39f69f27efb1c0016390713feb2f2e02d8ea7f1c36b780271598a`.
Each build passed 177 selected upstream JUnit 4.12 tests for tokenization,
selectors, elements, entities and cleaning, without network calls or
test-file removal. Full upstream integration and security tests and
actual IPED integration remain pending; no binary replacement was made.

The [FreeMarker source origin](freemarker.scm) fixes the Apache archive
SHA-256 `81ddec2da274a8e3a211647c2c7bcf1087afb22e24e652eb178ddf05ffd8f6ad`.
SHA-512 matches Apache's published checksum, and the detached OpenPGP
signature verified against the official project KEYS file (signer
`13AC2213964ABE1D1C147C0E1939A2520BAB1D90`; no independent web-of-trust
claim). Apache-2.0 license and NOTICE retained. The source includes the
JavaCC grammar but lacks generated parser classes, and the historical
Ant/Ivy build requires dependency resolution and removes its generated
temporary directories. A native no-deletion build path and the complete
dependency closure are not yet qualified. No runtime changes were made.

### JavaCC 6.1.2 and FreeMarker parser source qualification (2026-12-30)

FreeMarker 2.3.30's Ivy descriptor fixes JavaCC 6.1.2. The
[JavaCC source origin](javacc-6.1.2.scm) is the Maven Central source JAR,
SHA-256 `e0ce1a4303ad3b7428e7670dd9d0d0c8e7e782af98cbd53c8843729b9b15bc0b`.
The JavaCC binary reference SHA-256 is
`ed0c5c960961cfeb431382cf0152827b01156747db3792d1bf93e81e32c204ab`;
POM SHA-256
`75312ead6a8cd339ba014b030cdb2cffbb2a5beff8518a4d01ecdcce38cd8e02`.
All three matched the published Maven Central SHA-1 checksums (not an
independent signature verification). The source archive contains the BSD
license, Java sources and generated Java sources, but also embedded
bootstrap and JUnit JARs. The source-only build selected 157 Java files
and resources from `src/main/{java,generated-sources,resources}` plus
version.properties and retained the license; neither embedded JAR was
used. Two JDK 17 builds with `--release 7` produced 179 identical classes.
Self-bootstrap from the grammar itself is not yet qualified.

Both source-built JavaCCs generated all seven FreeMarker parser Java
files from the authenticated FreeMarker `FTL.jj` with zero errors and
two upstream lookahead warnings. The seven generated file hashes matched
the Maven binary JavaCC reference exactly. Applying FreeMarker's six
literal Ant replacements without running its deletion targets, and
using its original ParseException and TokenMgrError source files,
produced two identical builds of 11 parser classes. Two replacement
tokens are absent in these exact generated files and are no-ops, as
with Ant's literal replacement semantics. All 11 public/protected ABI
outputs match the historical FreeMarker JAR. The reference FreeMarker
JAR remained a compile-time and runtime dependency for the rest of the
library; this is a parser qualification, not a fully native FreeMarker
build.

[ParserQualification.java](ParserQualification.java) passed all 12
synthetic checks with the reference and each native parser classpath,
including interpolation, list/macro/conditional parsing, arithmetic,
HTML output escaping, and four malformed inputs. CodeSource confirmed
the two rebuilt parser locations. No existing data, files, or runtime
versions were removed or replaced. Full FreeMarker dependency closure
and IPED integration still need qualification.

### Historical FreeMarker dependency origin inventory (2026-12-30)

The authenticated FreeMarker Ivy descriptor declares 38 direct entries
across build, optional feature, parser, documentation and test
configurations. Five exact binary/POM pairs were already in the three
preserved test caches; no exact source JAR was present in them. The
base compilation path requires 13 declared artifacts. Maven Central
provided the 13 base POMs and eight exact source archives. Their
published SHA-1 checksums and fixed SHA-256 digests were verified;
this is integrity evidence, not independent signature verification.
The source archives contain no embedded executable archives or classes.
Source header indicators include Apache, BSD-like and MIT-like text;
missing standalone LICENSE/NOTICE and unclassified headers require
review before distribution. Verified historical source origins:

- [jaxen:jaxen:1.0-FCS](freemarker-dep-jaxen-1.0-FCS.scm): SHA-256 `299a886cc05dae6c9e738a77f3c09a8e972a7b31f3480d80389e35c2e189d999`.
- [saxpath:saxpath:1.0-FCS](freemarker-dep-saxpath-1.0-FCS.scm): SHA-256 `2177b43d45b3ddbebb5f9a94f6558b12119409e12f515f7184c6870929d6fa50`.
- [xalan:xalan:2.7.0](freemarker-dep-xalan-2.7.0.scm): SHA-256 `c73fdbdd69b0acd4491bf17a3fdb9ed46976e6dc4c953bfa6b63f55bbbf61259`.
- [ant:ant:1.6.5](freemarker-dep-ant-1.6.5.scm): SHA-256 `45369155a1ecca333ae193761094cba1fe279bdf537ed70d2bb968b7c7797ce2`.
- [org.slf4j:slf4j-api:1.6.1](freemarker-dep-slf4j-api-1.6.1.scm): SHA-256 `6bd676f38c1610603303b1d3214d6e25e062232fdd06597f0f91fa7724ff9e54`.
- [org.slf4j:log4j-over-slf4j:1.6.1](freemarker-dep-log4j-over-slf4j-1.6.1.scm): SHA-256 `72bc3584786f74178b6345dedf0cf880b1f0103928db869d2a6ef714af7709ec`.
- [org.slf4j:jcl-over-slf4j:1.6.1](freemarker-dep-jcl-over-slf4j-1.6.1.scm): SHA-256 `390205a6fb2437b2bb2b339ef73c22b597e53a467ba7b174b347328b612ec427`.
- [commons-logging:commons-logging:1.1.1](freemarker-dep-commons-logging-1.1.1.scm): SHA-256 `c0cd87375336fd41e1721159534ac2124190a2085d7fd44b6f0ad0a501696ca7`.

The exact dom4j 1.3, JDOM 1.0b8, Rhino 1.6R1 and Avalon LogKit
2.0 source JARs were not available at those Maven coordinates.
JRebel SDK 1.2.2 is metadata-only pending license review; no SDK
binary or source was fetched. The JSP and Jython version-specific
modules remain separate qualification targets. The reference
FreeMarker JAR contains 1,202 classes, including four RMI static
stubs. JDK 17 does not provide rmic; a source-compatible bootstrapping
route must preserve this historical interface or explicitly qualify
a modern compatible replacement. No stubs or optional features
were removed from the current runtime. No native full FreeMarker
build or runtime downgrade has been made.

### Historical upstream archive follow-up (2026-12-30)

Three missing Maven source-JAR coordinates have upstream source
candidates. These are archival inputs, not approved runtime packages.

- [dom4j 1.3](freemarker-dep-dom4j-1.3.scm): upstream Git tag
  `dom4j-1-3`, commit `d5d58c802b6d66d84c4986975532ff6920807a0e`,
  323 Java files; source archive SHA-256
  `af64c8e767627b44ce065153673d7cdf78a78dfe0366185502047f91dcfe73fb`.
  License and Aelfred2 notices present. Native build and exact API
  comparison with the Maven binary are outstanding.
- [JDOM Beta 8](freemarker-dep-jdom-b8.scm): official
  [archive](https://jdom.org/dist/binary/archive/), SHA-256
  `df4572f6ca41d991fd233464428b188d533cfce543512122291a07d626be5a9f`,
  contains 58 Java files and a license. Its bundled JDOM JAR and the
  Maven reference have 53 identical class names, but zero class files
  match byte-for-byte. This is a source candidate, not proof of Maven
  binary provenance. Embedded legacy JARs must not be used in a native
  source build.
- [Rhino 1.6R1](freemarker-dep-rhino-1.6R1.scm): upstream tag
  `Rhino1_6R1_RELEASE` at
  `adee519f290001d251592f67e8ee84279e31ebaa`. All 154 Java files
  matched the official historical Mozilla release ZIP, and its included
  js.jar matched the Maven reference byte-for-byte. Historical headers
  include Netscape Public License 1.1; review exact license terms and
  XMLBeans closure rather than applying modern Rhino license assumptions.
  No embedded JAR was executed or accepted as a build input.

Apache's Avalon archive lists 2.0.dev-0, which is not the exact
LogKit 2.0 coordinate; that origin remains unresolved. JRebel SDK
remains metadata-only. The three Maven reference JAR checksums matched
published SHA-1 data. No independently verified signature is claimed
for these archival origins. No downgrade, runtime replacement or
distribution of archived binaries was performed.

### Native SLF4J and Saxpath historical dependency checks

JDK 17 compiled the exact Maven source archives with `--release 7`
and ISO-8859-1 source encoding (one original non-ASCII SLF4J comment;
the source files were not changed). Two independent builds yielded
identical 26 SLF4J and 16 Saxpath class files. The upstream SLF4J
`v_1.6.1` tag at `990f24180a7fe18040a851a71f6fab06a4f18604`
contains the same 26 Java files after CRLF/LF normalization, and an
explicit MIT license. The three compile-time dummy binder classes
were retained in the build evidence but excluded from the 23-class
runtime selection, consistent with the upstream package. Saxpath
retained all 16 classes and the original source license notices.

Normalized protected/public API descriptors show zero removed
members in either artifact. SLF4J contains one additional
`MarkerIgnoringBase.getName()` synthetic bridge emitted by the
modern compiler (ACC_PUBLIC, ACC_BRIDGE, ACC_SYNTHETIC); Saxpath has
identical member sets, despite method declaration order differences.
The Maven reference JARs matched published SHA-1 before static
comparison; those JARs were not used in the native compilation or
functional test. The native classpath passed five synthetic checks:
message formatting, marker name, no-binding NOP fallback, valid
XPath event parsing and rejection of malformed XPath.

Separately, JDOM Beta 8's upstream archive and Maven binary share
53 class names. Static javap comparison found 52 identical ordered
API blocks and one discrepancy: the Maven `ContentList` explicitly
implements List and Cloneable in addition to Serializable, unlike
the archive class. Historical source code is a candidate only, not
proven identical to the Maven binary.

[Source-based functional test](Slf4jSaxpathQualification.java) is
provided for reproducibility. No full native FreeMarker build,
runtime downgrade or replacement of current IPED dependencies was
performed. These historical pins are not a vulnerability-remediation
claim.

### Historical Commons Logging 1.1.1 core reconstruction

The [Apache source archive](freemarker-dep-commons-logging-1.1.1-apache.scm)
has SHA-256
`b49a79fa78ebfae15dc46ae6f0144fee6b94ab608a25518c54609d3419909eb2`.
All 14 Java files match the Maven source JAR byte-for-byte. The Apache
upstream tag `commons-logging-1.1.1` (peeled commit
`a4f4ec12f83e9d78e2a5dd24186ed004db463048`) matches all 14 after CRLF/LF
and SVN keyword normalization. Apache License 2.0 and NOTICE files
match after line-ending normalization. The historic DSA/SHA-1 detached
signature could not be validated using the retrieved KEYS file
(NO_PUBKEY); no signature-authentication claim is made.

Two source-only JDK 17 `--release 7` builds of the ten JDK-only source
files produced 24 identical class files. Static javap protected/public
descriptors match the corresponding 24 reference JAR classes exactly
(reference SHA-256
`ce6f913cad1f0db3aad70186d65c5bc7ffcc9a99e3fe8e0b137312819f7c362f`,
published Maven SHA-1 verified). The reference JAR was not executed or
used in compilation. Nine functional controls and one code-source
control passed with both independent native outputs (JDK logger
selection, factory cache/release, NOP/simple/JDK level checks, and
weak table lookup/removal). See
[CommonsLoggingCoreQualification.java](CommonsLoggingCoreQualification.java).

The four optional adapters remain outstanding: AvalonLogger,
Log4JLogger, LogKitLogger, and ServletContextCleaner. No full Commons
Logging replacement, IPED runtime downgrade, or vulnerability remediation
is implied by this historical qualification.

### Historical Jaxen 1.0-FCS official release provenance

The [original release archive](freemarker-dep-jaxen-1.0-FCS-upstream.scm)
is listed by the upstream [SourceForge project](https://sourceforge.net/projects/jaxen/files/jaxen/1-0-FCS/)
as released on 26 April 2002. SHA-256:
`ceb6997465e9de4efe6b4e8f0c421c12bd115b764f9633b9c8b80b95e3b76377`.
All 169 Java files are identical byte-for-byte to the Maven source JAR,
SHA-256 `299a886cc05dae6c9e738a77f3c09a8e972a7b31f3480d80389e35c2e189d999`.
The native Guix origin derivation was evaluated twice with identical output;
no package build or runtime downgrade was performed.

The original LICENSE (SHA-256
`f3a21d0cf90e76d4b6877f3580e63846ab57754c8bb9b10bdf29584f9a38767e`)
and all source headers retain the historical redistribution conditions,
copyright, disclaimer, and project-name restrictions. This is not the
same claim as applying the current release's license retroactively.

The source inventory separates 157 core/DOM classes from 12 optional
dom4j, JDOM and Electric XML adapter sources. The core/DOM source code
references SAXPath but not those three optional adapters after comments
are removed. The release archive contains bundled historic JARs, including
EXML for which no separate embedded license notice was located. None of
these JARs was executed, used as a build input or republished. Optional
adapters remain outside a source-only native core candidate until exact
free-source provenance and licensing are established.

[Audit script](JaxenSourceAudit.py) and [result](jaxen-source-audit.json)
record the archive/source comparison. No functional native Jaxen
qualification or vulnerability-remediation claim is made yet.
