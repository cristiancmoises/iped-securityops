# Windows external parser qualification

This is a **synthetic, offline laboratory test**, not a claim of native
Guix packaging or production readiness. No evidence from real users or
third-party devices is included. The four tiny binary fixtures were
constructed with fictional timestamps, file paths, event source and
computer name (LabSynthetic / LAB-HOST / CT167 markers).

Run in an unprivileged, network-disabled test environment with a candidate
IPED distribution, its matching Java runtime, and the following tools on
the confined PATH:

| Command | Tested version | Functional coverage |
| --- | --- | --- |
| sccainfo | 20200717 | Prefetch v17 filename |
| rifiuti-vista | 0.8.2 | Recycle Bin v2 index |
| rifiuti2 | 0.8.2 | legacy INFO2 index |
| evtexport | 20200926 | legacy EVT event source |
| evtxexport | 20240504 | command availability only |

The test does not download or install software, or modify the IPED
configuration. Set JAVA_HOME and PATH in the isolated environment:

```sh
bash tools/securityops/windows-parsers/run-smoke.sh /path/to/iped
```

The program invokes each configured IPED ExternalParser with a synthetic
fixture, asserts the expected marker in parsed text, and checks the fixture
manifest before and after. Test output is in a new temporary directory.
The inclusion of evtxexport on PATH is not functional EVTX validation;
a synthetic, structurally valid EVTX case remains necessary.

The CT laboratory used previously recorded Debian packages, extracted into a
separate test directory after rechecking their SHA-256 manifest, not installed
into the host or distributed here. Helper wrappers set their own library
search path; the JVM does not inherit the helpers' library directory. The
source recipes, exact native Guix closure and end-to-end GUI acceptance remain
to be qualified. Do not use the laboratory Debian versions as a release pin.

The index probes additionally check actual Lucene parent records, not merely
process exit status. The E01 test is separate from this small direct smoke
test and requires the corresponding synthetic image.
