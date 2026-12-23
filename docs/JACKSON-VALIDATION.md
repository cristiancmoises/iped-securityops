# Jackson 2.18.11 validation candidate

This branch is a source-only candidate for dependency hardening, **not a
release or a production-ready Guix package**. It preserves the entire
upstream and SecurityOps fork history. The stable/default branch is unchanged.

## Validation on 2026-12-22

- Maven 3.10.3, OpenJDK 17, offline, isolated unprivileged Linux container.
  The test reactor included API, Utils and Parsers. The lab additionally
  used previously built candidate Tika (2.4.0-securityops.1) and Telegram
  Decoder API coordinates; those overlays and their complete declarative
  dependency recipes are not shipped by this branch.
- 432 parser source files and 70 test source files compiled. Nine
  `RawStringParserTest` tests passed without failures, errors or skips.
  The focused test was rerun successfully before recording this candidate.
  This was not the complete test suite.
- In two separate source trees with a fixed Maven output timestamp, the
  candidate API, Utils and Parsers JARs matched byte for byte. These are
  observed SHA-256 values, not downloadable artifacts from this branch:

  | Module | SHA-256 |
  | --- | --- |
  | iped-api | `0f345979fc7b9aefcd5dd6c274e1059b007ac37755dd1983ccf40bb226948efb` |
  | iped-utils | `b8c78ce4ebe3feb2c49bab3b90bd5845007c13959cafccf5559be7745c6c0ed8` |
  | iped-parsers-impl | `e346fafb5f0e181f5f6481c0d276e0acd02c3e47511d4801ce6b09c498b0cdc4` |

- Eight focused synthetic Java checks covered JSON, CBOR, Smile, YAML,
  Firefox session parsing and input integrity, with the newly compiled
  parser using Jackson 2.18.11.
- A separate mixed-binary runtime candidate indexed 29 synthetic E01
  items without parsing, read or timeout errors. The GUI opened a
  synthetic marker, an HTML report was generated, and Zupt 5.2.12
  restored 1,158 files with matching SHA-256 hashes. The 12 synthetic
  source images/segments were unchanged. This is not a test of a fully
  rebuilt package or the final GUI export action.

## Remaining gates

The full engine compile reached 13 of 14 reactor projects with lab-only
Linux and dependency overlays. The remaining unresolved artifact at
that step was `br.dpf:photodna-api:1.0`; no redistribution authorization
was established, no restricted API or implementation is supplied, and
the detection code is unchanged. Other dependencies and the full
reproducible Guix build remain to be audited. The complete application,
GUI export path, integrity tests and dependency scan must pass on the
final build before release. Do not infer that dependency advisories
have been resolved from this limited validation.

Upstream Jackson release information:
https://github.com/FasterXML/jackson/wiki/Jackson-Release-2.18.11

## Integrated runtime follow-up

A new isolated offline Linux runtime used the three source-built JARs
listed above, Jackson 2.18.11 and the verified Apache Log4j LTS 2.25.6
binary distribution. The remaining application modules were from the
previous private test runtime, not rebuilt as part of this test.

- The E01 case indexed 29 synthetic items, with zero parsing exceptions,
  I/O read errors or timeouts. The synthetic marker was found in the
  index. JVM class-loading logs confirmed use of all three rebuilt
  modules and Log4j 2.25.6; no Log4j Core 2.17.1 classes were loaded during
  indexing.
- A new HTML report was created from a synthetic bookmark. Zupt 5.2.12
  sealed and restored it; all 1,251 restored files matched the original
  report SHA-256 manifest. All 12 original synthetic image files/segments
  also matched their baseline SHA-256 hashes.
- The graphical test initially failed with SIGSEGV in the native
  JavaFX WebKit library (URLLoaderBase.twkDidFinishLoading). A fresh run
  of the previous runtime also hit a native WebKit SIGSEGV after finding
  the marker. The current candidate subsequently found the marker and
  exited successfully in a fresh copy. This indicates an unresolved
  intermittent graphical/native failure, not a verified regression
  attributable solely to the new JSON/logging libraries.

The successful report restoration was a command-line Zupt test, not
the final isolated GUI export action. The native GUI failure requires
further investigation before release. Log4j 2.25.6 in this experiment
was a verified binary overlay; it is not yet a reproducible source
dependency change in this branch. The full Guix package remains
unqualified.

### Native preview stability follow-up

The previous GUI harness exited immediately after selecting its synthetic
marker. To separate native WebKit loading from the application lifecycle,
a minimal JavaFX WebView loaded a local synthetic HTML fixture five times
in each of five independent JVM processes, with JavaScript disabled.
The DOM was checked after each load and the JavaFX stage was closed
normally. All 25 loads and all five normal shutdowns completed.

The integrated IPED candidate was then opened twice on the same isolated
synthetic case. Each run located and selected the marker, stayed open
for six seconds and dispatched the normal window-closing event. Both
processes exited with status zero. The 12 original synthetic RAW/E01
files still matched their SHA-256 manifest.

This is a limited repeatability result, not proof that the native
SIGSEGV is fixed. No application code, runtime isolation, or parser
settings were changed for this experiment. The earlier crashes remain
release blockers until their cause is understood and broader GUI and
export tests pass. External parser runtime dependencies and the fully
source-built JavaFX runtime also remain pending.

## Declarative Log4j dependency follow-up

The parent Maven POM now declares Log4j 2.25.6 for API, Core, Web and
the SLF4J 1.x binding. This supersedes the temporary binary-only overlay
described in the earlier runtime follow-up.

The Apache distribution SHA-512 and individual JAR hashes were checked.
All four JARs also matched Maven Central's published SHA-1 values.
The four published module POMs differed from their embedded POMs only
by the Gradle metadata comment. Six Log4j POMs and ten parent/BOM POMs
were verified against published checksums and transferred to the
isolated Maven repository with SHA-256 verification. This provides
offline dependency resolution for the tested reactor; it is not yet
a from-source Guix build of Log4j or the full dependency closure.

In a fresh source tree without prior build outputs, disconnected from
the network, Maven compiled the API, Utils and Parsers reactor and its
70 test sources. Nine focused RawStringParserTest tests passed with
no errors, failures or skips. The test classpath contained all four
Log4j 2.25.6 JARs and Jackson Core, Databind and Annotations 2.18.11;
no earlier Log4j JAR was present. The same reactor was packaged offline
and the three generated application JARs matched the SHA-256 values
recorded above. The test did not qualify the full application, all
parser tests, dependency advisory scan, or final GUI export path.

Upstream release information:
https://logging.apache.org/log4j/2.x/download.html

## Paired normal-close repeatability (2026-12-23 UTC)

Three fresh processes of the previous lab runtime and three of the
source-module/Jackson/Log4j candidate ran sequentially in the same
unprivileged, network-disconnected Linux laboratory. Each started with
a fresh writable user home, the same Java 17 and JavaFX binaries, an
isolated Xvfb display, software rendering and the same application
launch policy. The previous and current pre-indexed cases came from
the same synthetic evidence; their generated FileList.csv files were
not byte-identical, but the selected marker had identical size,
MD5 and SHA-1 in both. This is a paired application smoke test, not a
controlled benchmark or a proof of identical index output.

Each process located and selected the synthetic marker, waited six
seconds, and dispatched the ordinary window-closing event. The results
were:

| Runtime | Fresh processes | Marker selected | Normal close | Exit 0 | New JVM fatal logs |
| --- | ---: | ---: | ---: | ---: | ---: |
| Previous lab runtime | 3 | 3 | 3 | 3 | 0 |
| Source-module/Jackson/Log4j candidate | 3 | 3 | 3 | 3 | 0 |

Process output and a separate JVM fatal-error file pattern were retained
per run. All 12 original synthetic RAW/E01 files or segments matched
their original SHA-256 manifest before and after the six runs.

These results add six integrated GUI process runs to the earlier two,
not six new Zupt exports. No source code, parser feature, isolation
setting or JavaFX dependency was changed. The earlier SIGSEGV remains
unexplained and the final isolated GUI export, complete native package
and broader application regression tests remain outstanding.

## Guava JRE dependency follow-up

The parser implementation now declares Guava 33.8.0-jre instead of
32.0.1-jre. The upstream 33.7.2 and 33.8.0 release notes describe
collection hardening for CVE-2026-102554 and CVE-2026-118042,
respectively. The JRE artifact is retained; the Android variant is not
substituted. This change does not imply that cluster-wide or default
branch vulnerability reports have been resolved.

Seventeen Maven artifacts (including dependency POMs and parent POMs)
were obtained from Maven Central, verified against the published SHA-256
or SHA-1 where SHA-256 was unavailable, and transferred to the offline
lab using a SHA-256 manifest. Existing artifacts were byte-compared
before reuse.

A fresh offline parser reactor compiled 432 production sources and 71
test sources, including a temporary synthetic validation test. With
the old dependency, the runtime version assertion failed as expected
while the two synthetic browser model tests passed. After updating the
declaration, nine RawStringParserTest checks plus all three synthetic
validation checks passed (12 tests, zero failures, errors or skips).
The runtime assertion and Surefire classpath confirmed the sole resolved
Guava JAR was 33.8.0-jre. The synthetic model checks exercised null title
handling, title and visit count preservation, and UTC timestamp
formatting. No real browser histories or exploit payloads were used.

The same offline reactor packaged successfully. SHA-256:

- API: 0f345979fc7b9aefcd5dd6c274e1059b007ac37755dd1983ccf40bb226948efb
- Utils: b8c78ce4ebe3feb2c49bab3b90bd5845007c13959cafccf5559be7745c6c0ed8
- Parsers: 210100e0bf82557a8d0330b43d3b1ec4f8d21291cc4c51a92a89825d68f86da0

All 12 previously verified synthetic RAW/E01 hashes remained unchanged.
The complete application runtime, full parser test suite, Guix closure,
final GUI export and advisory rescan are still outstanding. No new
release or installer is qualified by this focused test.

Upstream: https://github.com/google/guava/releases/tag/v33.8.0
and https://github.com/google/guava/security/advisories/GHSA-xxph-c9ww-hj94

## Guava integrated offline indexing smoke test

The source-built parser module identified above was used with the
existing isolated Jackson 2.18.11 / Log4j 2.25.6 candidate. In a separate
laboratory runtime, both application classpath manifests were aligned
to Guava 33.8.0-jre, failureaccess 1.0.3, jspecify 1.0.1,
error_prone_annotations 2.52.0 and j2objc-annotations 3.1.
The established listenablefuture artifact remained unchanged.
A first run stopped because a verified dependency was not readable
by the unprivileged runtime user; a fresh lab runtime copied the
verified inputs without weakening the source directory permissions.
The earlier attempts and artifacts were preserved.

Under the existing unprivileged, loopback-only CT167 configuration:

- The E01 synthetic image indexed successfully (exit 0, 29 items,
  1,081,375 bytes processed).
- The existing index inspection confirmed the synthetic marker file.
- Class loading logs recorded 376 classes from Guava 33.8.0-jre
  and 217 classes from the rebuilt parser JAR. No class was recorded
  from Guava 32.0.1-jre.
- Processing statistics recorded zero parsing exceptions, timeouts
  and ignored items.
- All 12 original synthetic RAW/E01 hashes passed before and after
  processing.

The test ran against a mixed laboratory runtime, not a complete native
Guix build. No additional HTML report, GUI export or Zupt round trip
was attempted on this candidate: the test left less than 2 GiB of
available storage in the dedicated 24 GiB CT. The previous separate
Zupt and GUI results remain evidence for their earlier candidates
only. No assertion is made that the intermittent WebKit failure has
been fixed.

### Guava report and encrypted restoration follow-up

After the dedicated offline CT167 disk was expanded to 40 GiB,
the same candidate generated an HTML report from the newly indexed
synthetic E01 case. The report contained the selected synthetic
marker, and process exit status was 0. Class loading logs recorded
315 classes from Guava 33.8.0-jre and none from 32.0.1-jre.

Zupt 5.2.12 was invoked locally through its CLI with a fresh
test-only post-quantum recipient, using the established hybrid
recipient mode. Source and restored directory counts were both
1,251 regular files, and every SHA-256 in the source manifest
matched both the original report and restored report. All 12
synthetic RAW/E01 input hashes also matched again. The encrypted
archive SHA-256 was
ffaec38fa6cc82e0c9a1ec1ed3f0ca7dcfb2a0bf827730848b6841bb38c2aa09.

The container remained unprivileged and loopback-only throughout.
Approximately 16 GiB of space remained after the test. This validates
the HTML report and CLI archive round trip for this updated laboratory
candidate. It is not a new GUI export test, a complete native Guix
build, a release approval, or a fix for the intermittent WebKit crash.

### Guava graphical lifecycle follow-up

The updated E01 case was copied to a separate lab directory.
Using the existing offline Xvfb harness, three fresh Java processes
with independent user homes selected the synthetic marker and
requested normal window closure. The initial additional run showed
the marker and close events, but its exit status was lost because
the class-log collector exited early when no old Guava classes
were found. It is not counted in the three verified runs.

| Run | Exit | Marker | Normal close | JVM fatal logs | Guava 33.8.0 classes | Old Guava classes | JavaFX shutdown NPEs |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 2 | 0 | 1 | 1 | 0 | 252 | 0 | 5 |
| 3 | 0 | 1 | 1 | 0 | 252 | 0 | 5 |
| 4 | 0 | 1 | 1 | 0 | 252 | 0 | 6 |

All 12 synthetic source hashes passed again after the runs.
This verifies the selected UI lifecycle in the Guava runtime; it
does not establish a clean shutdown. JavaFX reported
NullPointerException from GlassScene.updateSceneState after window
closure in each run. The same signature was present in all six
earlier baseline and Jackson/Log4j comparison logs (3 to 9 instances
per run). Both this shutdown exception and the earlier native WebKit
failure require further investigation. No sandbox setting was
relaxed and no GUI-mediated Zupt export was attempted.

### Isolated JavaFX scene-disposal backport (JDK-8255248)

The shutdown stack traces led to an asynchronous embedded-scene
pixel-scale callback calling GlassScene.updateSceneState after dispose
had set sceneState to null. The upstream OpenJFX fix
[33abf5d4](https://github.com/openjdk/jfx/commit/33abf5d4b3d2b90f66581c4e25c542adf285fadd)
includes a guard for this exact condition, along with separate JFXPanel
changes. The official Liberica 11.0.33.1+5 full source archive was
verified against the published SHA-256. Its original GlassScene source
contains the unguarded update call. Only the upstream GlassScene guard
was backported in an isolated laboratory class overlay.

The standalone test in tools/securityops/javafx reproduced the same
exception without IPED. With the original source compiled separately,
three ordinary disposal runs returned zero exceptions; all three
explicit detach runs returned six uncaught exceptions each and exit 2.
With the guard, three ordinary and three explicit detach runs returned
exit 0 and zero uncaught exceptions. Class loading logs confirmed the
corresponding compiled class was selected in all 12 runs.

Three additional integrated IPED GUI runs (Guava candidate, new copy
of the synthetic E01 case) selected the marker and closed normally,
with exit 0, no JVM fatal logs and zero sceneState shutdown exceptions
in each run. The guarded class loaded in all three. All 12 input
SHA-256 checks still passed. This supports the specific scene-disposal
fix. It does not establish that the distinct intermittent native
WebKit crash is fixed. The complete upstream JFXPanel changes,
native JavaFX/Guix package build and broader regression suite remain
pending. The lab class overlay is not a production installation.

### Source-built WebKit integration and declarative Guix origin

The source-built WebKit library retained from the earlier isolated
native build was transferred into the offline CT with SHA-256
9ae90a11c667f5decc19dcfc1389c1b50692a13031658e2f660bf8ba5e68dbca.
This is distinct from the existing vendor library (SHA-256
d2f7b98c19bc4d4bdfeba4d5367b36fb42d104df10c94fed3d05c64db7b1ce67).
The original library was retained. Dynamic dependency inspection found
no missing libraries in the configured test environment.

Five fresh WebView processes each loaded the inert local HTML fixture
five times with JavaScript disabled and closed normally (25 successful
DOM checks, five exit 0). JVM native load logs confirmed the
source-built WebKit library in every process.

Three further fresh IPED GUI processes used the Guava/Jackson/Log4j
candidate, the tested GlassScene guard and this source-built WebKit
library. Each selected the synthetic marker and closed normally with
exit 0; no fatal JVM log or sceneState shutdown exception occurred.
Class and native library logs confirmed both candidate components were
loaded in all three runs. The 12 source hashes remained unchanged.
These limited runs do not prove the earlier intermittent crash has
been eliminated. The CT remained unprivileged and loopback-only.

A declarative source origin in `tools/securityops/javafx/guix-source.scm`
now pins the verified full Liberica source archive and the tested
GlassScene patch, with patch flags targeting the `openjfx` subtree.
Two Guix derivation-only evaluations returned the same derivation and
its inputs referenced the intended patch. The full source repack,
JavaFX build, Guix package closure and GUI-mediated Zupt export remain
unqualified. No package installation or public binary distribution was
performed.

### LZ4 maintained dependency migration

The deprecated net.jpountz.lz4:lz4:1.3 coordinate used by iped-utils
was migrated to the maintained at.yawk.lz4:lz4-java:1.16.0
([release](https://github.com/yawkat/lz4-java/releases/tag/v1.16.0)).
The original LZ4 Java repository is archived. The maintained fork
contains fixes described in the advisories for
[CVE-2025-12183](https://github.com/advisories/GHSA-vqf4-7m7x-wgfc)
and [CVE-2025-66566](https://github.com/yawkat/lz4-java/security/advisories/GHSA-cmp6-m4wj-q63q).
This migration does not assert that every runtime dependency is
free of vulnerabilities.

The POM and JAR were obtained from Maven Central, verified against
published SHA-256 hashes, and transferred to the offline lab.
SHA-256 of the JAR:
512cb85a9a0bc75c3b59ae469dd31506505924b48531a0ed3e1ba271cb2aee1e.

A fresh offline parser reactor ran the nine RawStringParserTest checks,
three existing synthetic Guava checks and three new Lz4RuntimeSyntheticTest
checks. Two new checks exercise the actual Firefox session parser
with generated JSON/LZ4 containing only a synthetic marker and an
example.invalid URL, and the RandomFilterInputStream with a generated
48 KiB repetitive stream. The input SHA-256 was preserved.
With the original dependency, only the version pin assertion failed
(15 tests, one expected failure). With the new coordinate, all 15
passed, with zero failures, errors or skips. The resolved runtime
test classpath contained only lz4-java-1.16.0.jar, not lz4-1.3.jar.

Offline reactor packaging succeeded. The rebuilt Utils JAR SHA-256
was 3393882dd31679b76e972936f30305cdf146f6dacaa069d4aebf05d8caf6257e;
API and Parsers JAR hashes matched the previous Guava source build.
All 12 synthetic image hashes passed again.

### LZ4 integrated offline runtime and report restoration

A separate assembled candidate used the verified rebuilt Utils JAR and
LZ4 1.16.0, with both executable and search application manifests
updated and ZIP integrity checked. The earlier runtime was preserved.
The unprivileged, loopback-only CT indexed the synthetic E01 case:
29 items, 1,081,375 bytes, zero parsing exceptions, I/O read errors,
timeouts or ignored items. The expected marker was found in the index.
The class-load logs for indexing and report generation contained 54
LZ4 class-load entries from the new JAR and none from lz4-1.3.jar.

The selected synthetic item was exported to an HTML report and archived
and restored with Zupt 5.2.12 using a fresh test recipient. All 1,251
report files matched their SHA-256 manifest and the restored file count
matched. The encrypted test archive SHA-256 was
4c08a5524ab645f74ac7a676fd82e476a4ef207369297a247536fa2c0d319cf1.
All 12 original synthetic images/segments matched their hashes again.

Existing startup notices about optional external parsers and JPEG2000
remain; this test does not qualify those components.

Three further fresh GUI processes opened a separate copy of the newly
indexed synthetic case. The copied case's search application JAR
matched the assembled runtime by SHA-256. Each selected the expected
marker and closed normally with exit 0. Every process loaded both the
source-built WebKit and the patched GlassScene class; each logged 20
LZ4 class loads from 1.16.0 and none from the previous JAR. No fatal JVM
log or shutdown NullPointerException occurred. All 12 original
synthetic image hashes remained identical.

These limited cycles are not evidence that the earlier intermittent
native WebKit crash is eliminated. GUI-mediated Zupt export, full
source-native Guix packaging and the broader regression suite remain
pending. No evidence outside the synthetic fixture was used and no
binary was published.

### JDBC connection-pool dependency update

The engine declared c3p0 0.9.5.5 and mchange-commons-java 0.2.20.
The upstream [c3p0 advisory](https://github.com/swaldman/c3p0/security/advisories/GHSA-5476-xc4j-rqcv)
and [mchange advisory](https://github.com/swaldman/mchange-commons-java/security/advisories/GHSA-h84g-69h7-mw6v)
describe security issues in older versions. Maven Central metadata
listed c3p0 0.15.1 and mchange-commons-java 0.7.1 as the current stable
versions at the time of testing; the c3p0 POM explicitly requires 0.7.1.
The downloaded JARs and POMs matched the published Maven Central SHA-1
sidecars (SHA-256 sidecars were unavailable). The received files were
also verified by SHA-256 on transfer into the offline lab:

- c3p0 JAR: a517025613dd0b47642c90e3fd17876103cc7cd315ce3cfd43658033c9cde48d
- mchange JAR: dcb2bf773e2072caae33bb17858b06e95f850bea2652b30102c4f02e9b63a2d9

The source audit found the dependencies in the engine POM but no
direct Java imports of c3p0 or mchange. The standalone compatibility
harness in `tools/securityops/jdbc` ran in the loopback-only CT with
the candidate's H2 2.3.232 and SQLite JDBC 3.49.1.0. Both drivers
passed prepared inserts, rollback, repeated queries and pool reuse
with the original pair; the original failed only the new version
pin. The new pair passed both drivers and the pin. The same test also
passed with the upstream documented
`com.mchange.v2.reflect.byNameInstantiation.enforceWhitelist=true`
setting. The setting was scoped to that test JVM; runtime integration
with that setting remains pending. No exploit reproduction was
performed and the 12 original synthetic image hashes passed.

These results support updating the declared versions. The full
engine reactor and assembled runtime have not yet been rebuilt or
tested with these pins; the previously noted PhotoDNA licensing
blocker remains. No binary distribution or production approval is
implied.

### JDBC integrated runtime, report and GUI regression

A separate assembled runtime replaced only the two JDBC pool JARs;
both application manifests were updated and ZIP CRC verified. The old
runtime was retained. The restrictive whitelist setting was enabled
only in the test JVMs, not in any installed profile.

On the unprivileged, loopback-only CT, E01 indexing completed with 29
items, 1,081,375 bytes, zero parse exceptions, I/O read errors,
timeouts or ignored items, and the expected synthetic marker.
The HTML report was generated and encrypted/restored with Zupt
5.2.12 and a fresh test recipient. All 1,251 report files matched
their SHA-256 manifest and restored count. Archive SHA-256:
b2a51e03a9cac85a5b4ad6a84fc21e6161b58eb86b784bb3d74f1f669be45c5c.
The index and report JVM class logs contained 484 c3p0 0.15.1 and
475 mchange 0.7.1 class-load entries; neither old version was loaded.

Three further fresh GUI runs selected the expected marker and closed
normally (all exit 0), with the source-built WebKit and patched
GlassScene loaded, no JVM fatal log or shutdown NPE. Their c3p0 class
load counts were 242, 242 and 243; mchange counts were 238 each.
Neither old library was loaded. All 12 original synthetic images
remained unchanged by SHA-256.

This qualifies the tested assembled runtime paths, not the full
source-built engine or Guix closure. The prior intermittent native
WebKit crash is not considered conclusively resolved. GUI-mediated
Zupt export and the full engine source build remain pending.

### Declarative native source inputs and remaining gates

The new `tools/securityops/guix-origins` directory pins source origins
for c3p0 0.15.1, mchange-commons-java 0.7.1, LZ4 Java 1.16.0, and
the exact upstream LZ4 C submodule. The four Guix derivation-only
evaluations repeated identically. Source JAR integrity, license
entries, Java source counts, and the full LZ4 tag/commit archive
file parity were checked. No source compilation or package closure
is implied by these evaluations.

For the engine, the 4.3.1 POM declares `br.dpf:photodna-api:1.0`
as a regular build dependency, without a separate Maven profile.
The [upstream README](https://github.com/sepinf-inc/IPED/blob/master/README.md)
describes PhotoDNA availability for law enforcement, and the
[official application configuration](https://github.com/sepinf-inc/IPED/blob/master/iped-app/resources/config/IPEDConfig.txt)
describes access to the library as conditional on usage rights.
This confirms that runtime optionality does not establish public
redistribution rights for the required build artifact. No public
license for that artifact has been verified. No detection code was
changed, substituted or disabled; a complete redistributable
source-native engine remains gated on a documented upstream
solution or authorized artifact with a verified license.

The GUI exporter's Bubblewrap isolation probe remains fail-closed.
The existing isolated CT does not support the required nested user
namespace. A successful CLI round trip is not a substitute for the
GUI export path. An isolated VM with a functioning supported
namespace environment is a separate potential qualification
environment; no CT permissions were relaxed.

### JDBC pair built offline from upstream source JARs

On 2026-12-23, the pinned source JARs were transferred to CT167
and their SHA-256 values were verified again. Both projects were
compiled twice in separate directories as an unprivileged user,
with the existing JDK 17 compiler targeting Java 11 (`--release 11`).
The compiler classpath was explicit: Typesafe Config 1.3.4,
Log4j 2.25.6 API/core and the official Log4j 1.2 API compatibility
bridge, and SLF4J 1.7.25. No legacy Log4j 1.x implementation was
included. The two additional Maven Central input JARs were checked
against their published SHA-1 sidecars, then recorded by SHA-256:

- config-1.3.4.jar:
  8aa8931d8143154f86d393d4a85cfa207a884f16469cdf314dc8d6abba3f1438
- log4j-1.2-api-2.25.6.jar:
  95c05328baf62c783b34151df28a23416de871d5cc0170647a6513001f9c46b7

Source paths and JAR entries were sorted with LC_ALL=C. Non-Java
resources and license files were copied, except the upstream source
JAR manifest; the generated JAR used the JDK manifest and a fixed
entry timestamp of 2025-01-01T00:00:00Z. The two outputs compared
byte-for-byte, with these SHA-256 values:

- c3p0-0.15.1.jar:
  a863dd9204c188771ba6f870ae4b5c8bfd17aac93c6d38872cfd518daca62b5d
- mchange-commons-java-0.7.1.jar:
  1b5eb8164ec7c2c5f32b788b812c307252dae1fd67604394dc09c39c14b55a9e

The c3p0 class-name inventory matched the vendor JAR. The mchange
output lacked seven vendor synthetic/anonymous class entries
(all named with a `$1` suffix); this is an inventory difference,
not a claim of byte-equivalence to the upstream binary. The source
licenses were retained. The H2/SQLite pool smoke harness passed
with the strict whitelist property and the new source-built JARs.
The first test emitted the expected missing SLF4J binding warning;
the rerun with the existing official Log4j SLF4J binding had no
such warning and passed both drivers and the version pin again.

This is an offline source build of two libraries, not a Guix
package or the complete IPED engine. Config and Log4j bridge
were verified binary build inputs, not source-built in this step.
Integrated index/report/GUI regression using this exact pair
remains pending. PhotoDNA redistribution and GUI-export isolation
gates remain unchanged. No candidate was published as a binary
or installed in the laptop profile.

### Integrated regression with the source-compiled JDBC libraries

The 2026-12-23 follow-up used a separate assembled candidate on
CT167 with the exact two source-built JDBC JARs above. The reference
runtime and the previous test output were retained. Both JARs
passed ZIP CRC and SHA-256 checks before use. The full index and
report JVMs used the strict whitelist property. Neither optional
compile-only input (Typesafe Config and Log4j compatibility bridge)
was added to this assembled runtime, as the tested path did not
require them.

E01 indexing of the synthetic corpus completed with 29 items,
1,081,375 bytes, zero parsing exceptions, I/O read errors,
timeouts or ignored items; marker.txt was found. The report was
generated and encrypted/restored with Zupt 5.2.12 with a fresh
synthetic test recipient. All 1,251 original report files and
1,251 restored files matched the manifest by SHA-256; archive
SHA-256:
ed2e0a04478110f073cbb551488828c8ac5ba33568dc43a0ee4364fe1c0de083.

The index and report JVM logs showed 484 c3p0 and 475 mchange
class-load entries from the newly assembled runtime, no old
versions. Both JAR hashes also matched in the generated case
and the separate GUI case. Three fresh GUI runs selected the
synthetic marker and closed normally (exit 0, no fatal logs,
no shutdown NPE); source WebKit and patched GlassScene were loaded.
Each GUI run loaded 242 c3p0 and 238 mchange class entries from
the verified case JARs, with no old versions. The original
12 synthetic image/segment SHA-256 checks passed again.

Static javap inspection of the seven vendor-only mchange $1
class entries found ACC_SYNTHETIC on all seven. This clarifies the
inventory difference without asserting byte equivalence with
the vendor artifact.

These results validate the exercised runtime paths using the
source-compiled pair. They do not establish coverage of all
external parsers (startup still reported unavailable external
parser tools and JPEG2000 support), full offline Guix package
reproducibility, or elimination of the earlier intermittent
WebKit crash. PhotoDNA licensing and the fail-closed GUI exporter
remain unresolved. No installation, release or main-branch change.

### LZ4 Java and native JNI compiled from pinned sources offline

On 2026-12-23, the upstream immutable Java source archive and exact
LZ4 C submodule archive pinned in `tools/securityops/guix-origins`
were verified again by SHA-256. The POM declares MVEL 2.6.0.Final
(not the obsolete version mentioned in its header comment).
The official Maven Central build-only MVEL JAR matched its SHA-1
sidecar and was recorded by SHA-256:
45bb53ed93cea4d5803152278d1a56b60d5eb08d2accd673894b0066f65f2529.

The unprivileged, loopback-only CT used JDK 17, GCC 14.3.0 and
Linux UAPI headers 6.12.17 already imported from Guix. The initial
C build reached LZ4 and failed on the absent linux/limits.h include
path; the next two clean builds explicitly included the existing
UAPI header directory. The upstream MVEL generator emitted 16
Java sources; 62 Java sources compiled with -source 7 -target 7
using JDK 17, and the Java 9 multi-release variant compiled with
--release 9. The five upstream native translation units (two JNI
files, lz4.c, lz4hc.c and xxhash.c) compiled using the upstream
Linux x86-64 flags including the successful assembler JCC
alignment option, stack protection and stack-clash protection.
The native LZ4 and XXHash symbols were linked into the shared
library; the JAR retained the Java and native license texts,
automatic module name and multi-release manifest. Only the Linux
amd64 JNI resource was built in this pilot.

Two independent builds produced byte-identical JAR and shared
library outputs (ordered entries, fixed timestamp):

- lz4-java-1.16.0.jar:
  2ff45444edd41ae905dd1cbe3116ab70d70fe514c1170a8c2dc2552f5b94e965
- liblz4-java.so:
  8ed2affb3abad71ace17ac210d551aada34d29d1f45a7a371a8cdbd1d9cfa3e3

The shared library's dynamic dependencies resolved. The new
`tools/securityops/lz4/NativeLz4Smoke.java` passed with the
explicit source-built library and again with the library
extracted from the source-built JAR. The extracted library matched
the shared-library SHA-256, and the JVM log confirmed its actual
load. Native/safe cross-decoding, high compression, native versus
safe XXHash32/64 and synthetic input preservation passed.
The existing three IPED LZ4 integration tests also passed
(Firefox synthetic session, repetitive stream, version pin),
with the source-built JAR first and the vendor JAR excluded.
All 12 original synthetic image/segment SHA-256 checks passed.

This is a platform-specific source-build pilot with a manual
JAR manifest, not the upstream Maven/OSGi release build or a
fully declarative Guix package; Java 7 runtime compatibility
was not tested. The compiler emitted a deprecation warning for
the existing upstream fast-decompression API; the smoke test
uses the safe decoder. No attack reproduction, full upstream test
suite or integrated IPED report/GUI regression with this exact
JAR is claimed. No binaries were published.

### Integrated source-built LZ4 regression (2026-12-23)

A separate runtime in the loopback-only CT167 replaced only the
vendor LZ4 JAR with the verified source-built JAR above. The
embedded JNI entry and JAR archive CRC passed verification;
the generated case and the independent GUI case copy retained
the exact source-built JAR SHA-256. The JDBC whitelist remained
enabled. No previous runtime, test or original evidence was
modified.

The synthetic E01 indexed 29 items (1,081,375 bytes), with zero
timeouts, parsing exceptions, I/O read errors or ignored items.
The index marker was found. JVM logs recorded 27 classes from the
candidate LZ4 JAR and an actual load of the extracted native LZ4
library; the report JVM independently recorded 27 such classes
and a native library load. The extracted JNI file was not retained
by the IPED temporary-directory lifecycle, so the embedded entry
hash and native load log, not a post-run file hash, are the
integrated evidence. The independent source-build smoke test
above did verify the extracted library hash.

Zupt 5.2.12 encrypted and restored the HTML report: exactly 1,251
files on both sides, with every SHA-256 matching. The synthetic
archive SHA-256 was
c99fffaf3d037417e2cdcec661e299170196fc7a5ea4649f765ac153a24eeb33.
Three isolated GUI launches found the marker, closed normally,
loaded the source-built WebKit library and loaded 20 classes from
LZ4 per run. No fatal JVM log or NullPointerException was observed.
All 12 original synthetic images/segments passed SHA-256 checks
after indexing, report generation and each GUI launch.

This validates the exercised runtime paths, not every parser or
a complete native Guix package. The intermittent WebKit failure
is not proven eliminated; the GUI export sandbox remains fail-closed
in this CT. CT167 ended with 3.8 GiB free, so no further large
runtime copies were initiated. PhotoDNA redistribution permission
and the complete declarative build remain unresolved. No binary
release, main-branch change or laptop installation.

### Declarative JDBC package candidates (2026-12-23)

The experimental Guix recipes and reusable offline build script
are in [tools/securityops/guix-jdbc](../tools/securityops/guix-jdbc/README.md).
Two independent script executions in CT167 reproduced both
previously integrated JAR hashes, and H2/SQLite pool smoke tests
passed with the strict reflection whitelist. All 12 original
evidence hashes remained intact. Two Guix derivation evaluations
matched; there was no Guix package build. The recipe still uses
explicit checksum-pinned bootstrap compiler JARs, so a complete
source-only dependency closure and actual isolated Guix build
remain pending.

### Declarative LZ4 Java/JNI package candidate (2026-12-23)

The [LZ4 Guix candidate](../tools/securityops/guix-lz4/README.md)
includes the reusable offline build script and immutable origins.
Two independent script executions in CT167 reproduced the earlier
JAR and JNI library hashes exactly; the embedded native load,
safe decoding, high compression, XXHash32/64 and 12 original
synthetic evidence hashes passed. Two Guix derivation evaluations
matched. These are isolated script and derivation checks, not an
actual Guix build or proof of a full source-only dependency
closure. No binary publication or laptop installation.

### MinIO security update candidate (2026-12-23)

[MinIO 8.6.0](../tools/securityops/minio/README.md), the first fixed
version for GHSA-h7rh-xfpj-hpcm, passed offline source compilation
and normal synthetic S3 loopback operations. Two JARs built from
265 Java source files matched byte-for-byte; the actual IPED
MinIOTask compiled and loaded with the candidate, and all original
evidence hashes remained intact. Shared BouncyCastle, OkHttp and
Kotlin dependency alignment is still required before applying
the integrated POM change. No exploit reproduction or external
S3 service was used. No release.

### BouncyCastle 1.87 compatibility candidate (2026-12-23)

The [aligned 1.87 candidate and patch](../tools/securityops/bouncycastle/README.md)
passed the real IPED certificate parser for six synthetic DER, PEM
and PKCS7 cases with standard and nested OtherName values, CMS
verification, HMAC and an EIP-55 test vector. Source-built MinIO
loopback operations passed against the aligned four-module family.
All original synthetic evidence hashes remained intact. The
source compatibility patch needs the corresponding Maven
dependency alignment; the existing POM/runtime remains unchanged.

### Combined MinIO, BouncyCastle and compression runtime (2026-12-23)

With the explicitly authorized enlargement of CT167 to 64 GiB,
a separate candidate runtime was assembled from the preceding
LZ4/JDBC/Jackson/Log4j/Guava runtime. The source-built MinIO 8.6.0
JAR and four aligned BouncyCastle 1.87 JARs replaced the older
copies; OkHttp JVM 5.1.0, Okio JVM 3.15.0, Kotlin stdlib 2.2.0,
Commons Compress 1.28.0, Codec 1.19.0, IO 2.20.0 and Snappy
1.1.10.7 were selected. Commons Compress's published POM requires
Codec 1.19.0 and IO 2.20.0; both artifacts matched their official
Maven SHA-1 sidecars, with SHA-256:
- commons-codec-1.19.0.jar:
  5c3881e4f556855e9c532927ee0c9dfde94cc66760d5805c031a59887070af5f
- commons-io-2.20.0.jar:
  df90bba0fe3cb586b7f164e78fe8f8f4da3f2dd5c27fa645f888100ccc25dd72

The new candidate's unsigned launcher and search-app manifests
were rewritten for the updated library names; the preceding
runtime was not altered. The certificate patch was compiled
and inserted into the candidate parser JAR only
(SHA-256 9fc9281fc9f50d375b43ce374172300b6d1e7fd2fec212665245f3776bcf33a8).
Packaged CertificateParser and MinIO probes passed using only
the candidate runtime, with the expected class-load paths.

The E01 run indexed 29 items, 1,081,375 processed bytes, with
zero timeouts, parsing exceptions, I/O read errors, or ignored
items; the marker was found. The HTML report and Zupt 5.2.12
round trip restored exactly 1,250 files, each matching SHA-256
(archive SHA-256
094805b5cb9b0b529121d1c4495e412021d2cc0ec68132939a271f4a992c137b).
The previous report had 1,251 files; a file-name comparison
showed only 13 replaced old library files versus 12 new ones
(the separate obsolete Kotlin stdlib-common was not needed).
No report content path was missing by that comparison.

Three GUI cycles opened the marker and closed normally, loading
the source-built WebKit. No fatal JVM log or shutdown
NullPointerException was observed. JVM class logs across index,
report, packaged probes and all three GUI runs had zero loads
from the 13 replaced old JARs; the generated index, report, and
GUI case library inventories contained the 12 new JARs and
none of the 13 old JARs. Packaged MinIO probes loaded the new
client, OkHttp, Okio, Kotlin and BC classes; the E01, report and
GUI loaded the new BC provider, compression, Codec and IO
classes. All 12 original synthetic evidence hashes passed.
The container remained unprivileged and loopback-only, with
24 GiB free after these tests.

This validates the exercised combined runtime paths, not a
complete Maven/Guix dependency resolution, all parsers, real S3
services, or production readiness. The experimental POM alignment,
source-only closure, PhotoDNA licensing and the fail-closed GUI
export sandbox remain pending. No production install or release.

### Maven consumer graph (23 December 2026)

The candidate POMs now manage the tested BC 1.87 jdk18on family,
OkHttp JVM 5.1.0 / Okio JVM 3.15.0 / Kotlin 2.2.0, Commons Compress
1.28.0 / Codec 1.19.0 / IO 2.20.0 / Lang3 3.18.0, Snappy 1.1.10.7
and Guava 33.8.0-jre. MinIO is pinned to 8.6.0, with its
multiplatform OkHttp marker excluded and the JVM implementation declared.
Legacy BC transitive dependencies from Tika, ICEpdf and Neo4j are excluded;
the parser explicitly uses the coherent jdk18on family. The CertificateParser
bounded explicit OtherName decoder change is applied together with these
POMs, not against the old API.

In a fresh source tree with no copied targets and a separate Maven repository,
in the network-disabled CT167, the Linux laboratory variant (previously
qualified Tika/Telegram and viewer compatibility artifacts) passed:

- Dependency tree for all 16 reactor projects, including engine, geo and app;
  no jdk15on BC, old OkHttp/Okio artifacts or Kotlin stdlib-common entries.
- Six-project offline Maven package: 432 parser sources and 72 test sources
  compiled from scratch. Nine focused RawStringParser tests passed.
- Six synthetic certificate cases (DER, PEM, PKCS7, ordinary and nested
  OtherName), CMS verification, HMAC and public EIP55 vector passed using
  the newly built parser JAR; JVM class load confirmed its exact origin.
- Engine compile reached 13 successful reactor projects. The engine remains
  blocked by missing PhotoDNA API, Microsoft speech SDK and Google cloud
  speech SDK. The latter two are external provided APIs, not part of the
  offline candidate qualification. The full tree also warns of unavailable
  GeoTools 19.2 artifacts. A successful dependency tree is not a successful
  build: missing metadata limits the resolved graph. No PhotoDNA workaround
  or restricted binary was introduced.

Maven output hashes from the fresh package run:

| Artifact | SHA-256 |
| --- | --- |
| iped-api | `0f345979fc7b9aefcd5dd6c274e1059b007ac37755dd1983ccf40bb226948efb` |
| iped-utils | `e260f21adfacb44e9cc5418535ce8c3eca759dfe1e9fe7a15b499c873a820473` |
| iped-parsers-impl | `f818468952171187832cf499e7b21b70f6e018f660c6d5634ad32de4343358c6` |

All 12 original synthetic evidence files again matched the SHA-256 manifest.

These are candidate outputs, not a repeat-build proof or Guix substitute.
The previously validated runtime did use source-built MinIO, whereas Maven
resolution used verified upstream JAR/POM inputs. Full source-only closure,
license clearance, full native package and final integrated GUI / Zupt
acceptance remain open. Neither the default branch nor a release is promoted.

### Independent Maven replay and integrated runtime (23 December 2026)

A second fresh source tree, excluding all previous Maven target directories,
built the six-project parser reactor offline. API, Utils and Parsers
JARs compared byte-for-byte equal to the three recorded SHA-256 values.
Each JAR retained its prior runtime entry inventory (36, 3,480 and 654
non-directory entries respectively). The JARs were installed only into a
new isolated candidate copy, retaining source-built MinIO 8.6.0 and the
previously qualified BC/OkHttp/compression closure.

- A synthetic E01 case indexed 29 items (1,081,375 bytes), with zero
  parsing exceptions, read errors, timeouts and ignored items; the marker
  was found in the actual index.
- A report selected the marker, processed four items and was encrypted
  with Zupt 5.2.12. All 1,250 files in the restored report and the source
  report matched their SHA-256 manifest. Encrypted archive SHA-256:
  `09da03a9c5488318347bef21903ff880ca4e21caa4996236c0b5bcf1ad2b6030`.
- Three independent Xvfb sessions displayed the case marker and closed
  via a normal window event with no JVM fatal-error file.
- All three JAR hashes matched across runtime, indexed case, report and
  GUI copy. JVM class-loading logs confirmed actual use of all three
  JARs in indexing, reporting and each GUI cycle; zero loads from the
  checked legacy dependency families. All twelve original synthetic
  evidence files retained their original SHA-256.

These results qualify the tested local workflow, not every parser or
production readiness. The same startup warnings as the control identify
unavailable MPlayer, sccainfo, rifiuti-vista, rifiuti2, evtxexport,
evtexport, agdbinfo, msiecfexport and DBX helper; JPEG2000 preview is
also incomplete. Zero parsing exceptions for this sample does not clear
those missing capabilities. The GUI and CLI report encryption tests are
separate; the fail-closed GUI exporter is not relaxed. Complete
source-only Guix packaging, PhotoDNA licensing, optional external SDKs,
GeoTools, native helper coverage and the remaining dependency advisories
still require qualification.

### External Windows helpers replay (23 December 2026)

Previously qualified Debian laboratory packages were recovered in the same
offline CT167, rather than silently omitted from the candidate's PATH.
All eleven package SHA-256 entries verified before fresh extraction; the
five helper executables compared byte-for-byte against their prior
extractions. Per-helper launchers confined their library search paths.
No OS package was installed. The actual current candidate JARs and
ExternalParsers.xml passed four direct marker checks: Prefetch, Recycle
Bin v2, INFO2 and legacy EVT. All four fixtures retained their SHA-256
before and after; the public replay test is in
`tools/securityops/windows-parsers/`. EVTX is availability-only.

The normal loose-file case indexed five items with zero parsing exceptions,
timeouts and read errors. Prefetch and EVT markers were found in their actual
Lucene parent records; the two loose Recycle Bin inputs still fell back to
raw-string parsing. The four-segment synthetic E01 case, using the existing
Windows-validation profile, automatically typed both Recycle Bin versions and
INFO2; it found six expected index markers, including the plain-text decoy.
The first run logged one exception from the test-only JEP LabMarker plugin
rejecting that decoy. In a fresh candidate copy the artificial fixture plugin
was placed outside the parser directory (preserved), without changing any
real parser or detection. The independent replay indexed 20 items, all
six marker searches passed, the decoy remained text/plain, and parsing
exceptions, timeouts and read errors were zero. RAW and all four E01
segments, and the six synthetic source files, matched their original
SHA-256. No current profile or system installation was changed.

This is a laboratory binary-dependency replay, not Guix packaging or
complete Windows evidence coverage. MPlayer, SuperFetch/agdbinfo,
msiecfexport, DBX and JPEG2000 remain incomplete, along with a synthetic
EVTX functional case. Other gates from previous sections remain open.

### Video thumbnail qualification (23 December 2026)

The existing laptop Guix MPlayer 1.5 output, linked with FFmpeg 5.1.10,
had 210 runtime store requisites. Sixty absent paths (approximately
294 MB) were copied into the offline CT167 without overwriting existing
paths. All 210 trees compared equal to the source using SHA-256 of file
content, paths, executable bits and symbolic-link targets (manifest
SHA-256 `9d2deebb05cab68c7cb2a46ffca891cdad12e623bbf8edcb6e7f885d687ca706`).
This is a local runtime copy, not a Guix archive import, a build-farm
substitute or a source-only package. No host profile was changed.

The reproducible synthetic video smoke test in
`tools/securityops/video-smoke/` generated a 12-second 160x120 MPEG-4 AVI
at 12 fps. IPED's actual engine VideoThumbsMaker from the candidate JAR
produced a 328x248 colored contact sheet and identified the correct video
dimensions, duration and frame rate. An independent invocation of the
published test script also passed. The default IPED processing profile
activated its real VideoThumbTask, reported one video processed and
indexed two items (root plus the video), with zero parsing exceptions,
read errors, and timeouts. The Lucene record was video/x-msvideo with
hasPreview=true and hasThumb=true, 160x120, 12.0 seconds and 12.0 fps.
Opening the H2 preview database read-only and decoding its actual
stored JPEG yielded a 1292x1214 colored image. The original AVI SHA-256
`4df1e7b6e528cf26dce16af5685ef5a923c549ff0f385989bbc25ab9aed6ae32`
remained intact.

MPlayer availability and this exercised video path are now qualified for
the laboratory candidate. Other codecs, malformed media, ImageMagick,
EVTX functional coverage, SuperFetch, Internet Explorer cache, DBX,
JPEG2000 and complete Guix packaging remain open. No claim of current
MPlayer/FFmpeg security maintenance or of production readiness.

### External image conversion correction (23 December 2026)

The existing Guix ImageMagick 6.9.13-5 output was already present in CT167.
All 78 requisites had identical content/tree SHA-256 to the local Guix
store, with no copy or installation (manifest
`a581f9bf336f64638a259f51294e21587f9d66e83fa70a8379afd09d7f53cd7d`).
The baseline actual Utils JAR returned a null converted image and raised
NullPointerException identifying the dimensions of a synthetic TIFF.
Direct inspection identified two independent defects: fallback invoked
`convert identify` instead of the legacy `identify` executable, and the
registered legacy png2 ImageIO reader failed with IllegalAccessError
against JDK internals. The conversion command itself emitted a valid
80x60 PNG. The candidate now selects the appropriate identify command,
checks the exit result and uses bounded subprocess waits, and decodes
the converter's PNG output with the platform PNG reader, without new
JVM exports or global reader-registry changes.

Two independent offline Maven builds of parent, API and Utils produced
byte-identical Utils JARs, SHA-256
`6cc1a7a76f5b0f4f34d76af5503758ee4bd9ff9b09af45feef18a9108ca0c964`.
Class-load traces confirmed actual use of this JAR in the integrated
runtime. The direct public smoke test generated real TIFF and GIF
fixtures (checked signatures), read both file and stream modes, verified
80x60 scaled color pixels and identified the original 160x120 size.
Invalid and empty data returned null. All synthetic input hashes passed.
The default IPED profile indexed four items (root and TIFF/GIF/PPM),
with three correctly typed thumbnail-bearing parent records and zero
exceptions, read errors or timeouts. Internal image readers may have
produced these indexed thumbs; the direct test specifically exercises
the external converter.

The original attempted JP2 fixture was actually PPM because the
installed ImageMagick lacks a JPEG2000 delegate. It is not counted as
JPEG2000 support. Standalone JP2 and embedded JPX in PDF remain open.
The ImageMagick 7 and GraphicsMagick branches have not been functionally
retested. These are focused CT tests, not current dependency security
certification, full runtime qualification or Guix packaging.

### Free-codec JPEG2000 / JPX feasibility (23 December 2026)

The upstream [JAI JPEG2000 project](https://github.com/jai-imageio/jai-imageio-jpeg2000)
separates its non-GPL-compatible JJ2000 license. It was not added to the
GPL candidate. The official BSD-2-Clause [OpenJPEG 2.5.4 release](https://github.com/uclouvain/openjpeg/releases/tag/v2.5.4)
annotated tag was independently matched against the verified upstream
tag API and checkout. Three offline source builds with the same Guix
CMake 3.31.10 / GCC 14.3.0 / Make 4.4.1 / UAPI 6.12.17 inputs produced
identical five executables. The upstream sparse array test and small
DWT check passed. The verified CMake 35-path closure (five paths absent
and copied without overwrite) had manifest SHA-256
`949300d96b5837461a4b52a27854ddff646d8adfa7d84a2c9536fb1311dbcb47`.
All 54 paths of the existing Poppler 26.07.0 closure matched the local
store, manifest SHA-256
`4402514f1943a88e23889eeb8ec97cd0f98ecbb9c4c900595139b61128e4d6c1`.

OpenJPEG executables, SHA-256:

| Output | SHA-256 |
| --- | --- |
| opj_compress | `426ba2e9bd6d812e3fc0f94e449eb1348f785d950e208fd5022c296b82c4145c` |
| opj_decompress | `dfbdb537da3a2db8ccece3c5f300460c894dd5e2d5c941dc2ef03852468dbfb8` |
| opj_dump | `5a2d36bbbc473120923cb0146b195d6f28abb9f06ac328c22110cab1d62c1064` |
| test_sparse_array | `eee9673ef4ef118a9201b6609fe0c8c8cc588c632e7aaccfe06a08f7872d98fa` |
| bench_dwt | `044fb0808d29a4044a149a29e4f5598c07bebf0e9789831de753296592d732ad` |

The public test in `tools/securityops/jpeg2000-smoke/` encoded real JP2
and raw J2K from a synthetic colored pattern, verified the magic bytes,
decoded both losslessly with pixel-for-pixel equality, created a
minimal PDF with an actual JPXDecode stream and verified the exact
embedded JP2 extraction and colored page render through Poppler.
All four original inputs retained their SHA-256 before/after.

**Not yet an integrated IPED fix:** the candidate PDFBox renderer still
reported its missing JAI plugin and did not render the required colored
pixel in that exact PDF (probe exit 2). OpenJPEG 2.5.4 itself and PDF JPX
native interoperability are qualified for these cases only. The next
gate is a bounded, isolated decoder adapter plus IPED-level standalone
and embedded JPX regression tests. Neither JAI's restricted plugin nor
the native helper has been installed in the host or production IPED.

### 2026-12-23: restricted JPEG2000 PDF renderer proof

Using the verified source-built OpenJPEG 2.5.4 CLI, an opt-in test ImageIO
reader made PDFBox 2.0.27 render the same synthetic JPX PDF that previously
failed. Direct pixel comparison and region/subsampling passed; the actual
IPED PDFToThumb class rendered correct four-color 160×120 and 80×60
thumbnails. Five malformed or unsupported input classes failed before
decoder launch. SHA-256 of the three original synthetic JP2/J2K/PDF files
was preserved. See [the reproducible lab proof](../tools/securityops/jpeg2000-smoke/README.md).
No auto-registration or production parser changes: only single-tile
8-bit sRGB JP2 is qualified in this test, not other JPX variants. Native
sandbox, aggregate limits, license-audited Guix closure and complete
index/GUI regressions remain open.

### 2026-12-23: partial Commons Lang 2 API migration

Fifteen of sixteen direct source consumers migrated to the existing Lang3
3.18.0 / Commons Text APIs and compiled without the legacy library.
Comparison of the concrete utility methods passed; 32 rebuilt classes and
the offline Maven-built parser JAR contained no legacy Lang2 class
references. Six Maven modules and nine targeted synthetic tests passed;
an E01 regression indexed 29 items without parser/read errors or timeouts,
marker and all 12 original hashes unchanged. GeofileParser and the
prebuilt app/runtime dependency remain until the GeoTools compatibility
and full build are qualified. Therefore CVE-2025-48924 is not yet closed
for the complete application. See [test details](../tools/securityops/commons-lang-smoke/README.md).
Landlock ABI query returned EOPNOTSUPP in the existing CT; the experimental
JPEG2000 reader remains test-only with no security policy changes.

### 2026-12-23: constrained bean metadata transformations

The experimental parser now treats Shareaza album paths as literal data,
uses read-only property binding for existing metadata templates, and does
one-pass substitution. Synthetic tests verified ordinary and conditional
queries, null handling, literal values, rejection of unrestricted type
evaluation, and the real embedded metadata callback flow. Six Maven
modules and nine targeted tests passed offline; the check also passed
against the source-built parser JAR. See
[reproduction and limitations](../tools/securityops/bean-expression-smoke/README.md).
Spring Expression 5.3.39 remains a dependency, so this defense-in-depth
change is not a full dependency-advisory closure or production-readiness
claim.

### 2026-12-23: remove SpEL from bean metadata mapping

The follow-up replaces the direct Spring Expression dependency with
literal scalar-property templates and typed conditional registrations.
Ares, PartMet and Shareaza synthetic metadata captured from the real
callbacks preserved the shared/sent conditions, null handling, MD5/SHA-1
fallback and linked-hash behavior. Arbitrary expressions and property
traversal remain literal, including evidence values containing template
syntax. The compatibility API still accepts direct property placeholders;
plugin-specific conditional expressions must migrate to trusted callbacks.

Six modules and nine targeted tests passed offline. The synthetic test
passed against the Maven-built parser without Spring JARs; inspection of
all 587 class entries found no Spring class references. See
[reproduction and limitations](../tools/securityops/bean-expression-smoke/README.md).
This supersedes the earlier read-only SpEL approach, but does not yet
qualify the assembled application, transitive runtime dependencies, full
file-format regressions, GUI or Guix build.

### 2026-12-23: runtime and Zupt regression without Spring JARs

A private offline runtime copy containing the source-built parser omitted
both old Spring JARs. The synthetic E01 indexed 29 items with zero
parsing exceptions, read errors or timeouts; the marker was present.
The GUI selected the marker and reporting generated a valid HTML report.
Zupt 5.2.12 encrypted and restored all 1,244 report files; every SHA-256
matched, the exact relative-path lists matched, and the original 12
synthetic images/segments remained intact. The prior runtime was not
modified. CXF and JSONIC still contain Spring class references in
untested paths. The scope is limited to this validated forensic flow;
auxiliary parsers and full native Guix build remain separate gates.

### 2026-12-23: SuperFetch external parser source proof

The experimental libagdb/agdbinfo 20261223 source commit and all 14
dependencies were pinned and built offline. Fourteen input-free upstream
unit executables passed. Two invented uncompressed databases were accepted,
including the synthetic executable name; a truncated copy was rejected;
all original hashes matched. Existing SuperFetch filename detection and
the external parser indexed both positive inputs as application/x-superfetch,
with 3 items including the parent, zero timeouts, parser exceptions or
read errors, and a successful Lucene search for the marker.
[Reproduction, source pins and limitations](../tools/securityops/superfetch-smoke/README.md).
The upstream source is experimental and the MAM signature and compressed
formats remain unqualified; no release or Guix package is claimed.
