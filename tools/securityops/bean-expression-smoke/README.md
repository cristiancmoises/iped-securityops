# Bean metadata template isolation

The bean metadata mapper now substitutes direct scalar JavaBean properties
in literal templates, in one pass. It no longer uses Spring Expression
Language (SpEL). The four built-in conditional transformations in Ares,
PartMet and Shareaza use typed callbacks, with the original null/boolean
and MD5/SHA-1 fallback behavior. The escaped evidence path in Shareaza
album associations remains literal data.

For plugin developers, `registerTransformationMapping` still accepts
literal strings and direct `${property}` placeholders. Arbitrary
expressions, arithmetic, navigation and method/type references are no
longer evaluated; unresolved placeholders remain literal. Use
`registerComputedMetadata` for trusted conditional calculations. This is
an intentional narrowing of the old expression API.

Run the synthetic check against a candidate JAR with its runtime
dependencies, excluding old Spring JARs (Java 17 was used in this lab):

```sh
javac -encoding UTF-8 -cp "/path/to/new-parser.jar:/path/to/spring-free-libs/*" -d /path/to/test-classes BeanExpressionSmoke.java
java -cp "/path/to/test-classes:/path/to/new-parser.jar:/path/to/spring-free-libs/*" iped.parsers.shareaza.BeanExpressionSmoke
```

The 2026-12-23 CT167 synthetic test covers null and scalar metadata,
literal placeholders, rejected arithmetic/type/property traversal,
malformed templates, album indexes/path, computed metadata titles and
the actual conditional registration in all three affected parsers.
It uses fabricated beans and hashes, not evidence from real people.

The former direct Spring Expression 5.3.39 dependency was removed from
the parser POM. The previous read-only context was not a complete
dependency fix; the subsequent official [Spring advisories](https://spring.io/security/cve-2026-41852/)
include risks even in restricted evaluation contexts. Removal of this
application path does not establish that the assembled app and every
transitive dependency are free of Spring or all advisories. Complete
P2P file-format, index, GUI and native Guix validation remain necessary.

After migrating the conditional registrations, all six modules built
offline with the existing laboratory Tika and Telegram pins, and the nine
targeted RawStringParser tests passed (zero failures, errors or skips).
The same synthetic test passed against the Maven-produced JAR without
old Spring JARs or patched-class overrides. Inspection of all 587 class
files found no constant-pool references to `org/springframework/`.
Parser JAR SHA-256:
`c11199613f18f67f54fd244c826e1464224bacf1f1c5b47eb675ffb9b6d45bc0`.

The isolated 2026-12-23 runtime copy intentionally omitted the old
`spring-core` and `spring-expression` JARs and contained the exact
source-built parser hash above. The synthetic segmented E01 indexed
29 items, zero parsing exceptions, I/O read errors or timeouts; the
marker was found and the original 12 SHA-256 checks passed. The GUI
opened in a private Xvfb session and selected the marker. A report
generated from that synthetic selection was encrypted using Zupt
5.2.12 PQ recipient mode (VaptVupt codec level 7), restored and verified
against all 1,244 original report-file SHA-256 values and the exact
relative path list. The source report and all 12 evidence hashes
remained unchanged. No production installation, real evidence, or
network access was used.

A separate bytecode scan of other libraries still found Spring references
in CXF 3.5.2 and JSONIC 1.2.11. The tested flow passed without the two
old Spring JARs; other optional integration paths remain unqualified.
Auxiliary parser availability and JPEG2000 preview are not established
by this regression.

Five already qualified lab utilities (sccainfo, rifiuti2, rifiuti-vista,
evtxexport, evtexport) initially failed discovery because they were not
on the GUI PATH. A broad library-path change restored their discovery
but broke ImageMagick. A third, isolated GUI run used per-executable
wrappers with the utilities' own library path instead; five tool startup
errors and the ImageMagick startup error were absent, and the marker was
selected again. SuperFetch (agdbinfo) and JPEG2000 remained uncovered.
The smoke harness calls System.exit after selection; a JavaFX
RejectedExecutionException during shutdown was observed in the third
run. This is not a clean-close or full preview qualification.
