# Commons Lang 2 migration (partial)

The Apache Commons Lang [3.18.0 release notes](https://commons.apache.org/proper/commons-lang/changes.html)
identify the iterative ClassUtils change for CVE-2025-48924. The candidate
already manages 3.18.0. The current upstream release is newer (3.22.0);
this patch uses the existing offline-qualified 3.18.0 to isolate the API
migration rather than mixing an independent version upgrade.

Run the legacy/new API comparison in the isolated lab using only the
explicit pre-existing Lang 2.6, Lang3 3.18.0 and Commons Text 1.10.0 JARs:

```sh
javac -encoding UTF-8 -cp "$LANG2:$LANG3:$TEXT" LangSemantics.java
java -cp ".:$LANG2:$LANG3:$TEXT" LangSemantics
```

Observed 2026-12-23 in CT167: comparison passed for byte slices, indices,
primitive/object arrays, blank detection, paths, JavaScript string escaping
(including Unicode and special characters), and operating-system detection.
Fifteen of sixteen migrated source files were independently compiled
against the current candidate classpath without legacy Lang2. 32 produced
classes have no legacy Lang2 constant-pool references. GeofileParser still
requires the older GeoTools/JTS API, unavailable in this worker; it remains
unchanged and its old dependency is now explicitly declared only in the
Geo module. Do not remove the legacy JAR from the full runtime before the
remaining module is rebuilt. Some older prebuilt app classes also need a
full rebuild; this is not a CVE-closure claim.

The earlier qualified Tika/Telegram private offline overlays were kept for
a six-module Maven reactor. Nine RawStringParser tests passed. The new
parser JAR SHA-256:
`7e43e432d3aa5ec4928f5a9add0dc2553d59317777b5180d46222f785c4b253a`.
All class files in this JAR were checked for legacy Lang2 references.
A broad upstream test attempt invoked a downloader, which failed on the
offline CT; that run was stopped and the targeted synthetic suite was used
instead. No network or source dependency checks were relaxed.

A copy of the runtime using the new parser indexed 29 items from the
read-only synthetic multi-segment E01, with zero parser exceptions, read
errors or timeouts; the indexed marker and all 12 original image/segment
hashes were verified. This proves the tested parser regression, not a full
application rebuild, production deployment or remediation of every
transitive dependency.

## Runtime closure check (Java 17, 2026-12-28)

The previous source migration was verified against the actual private
Geo-enabled application overlay. A read-only scan of 469 JARs and
117,461 class entries found legacy Commons Lang 2 references in 11
distinct IPED classes (six application, three engine, two Geo), including
duplicate application classes in the launcher and search JAR. The
Commons Lang 2.6 JAR was still present. No other JAR in this scanned
classpath contained the legacy package marker outside its own
definitions. The scan was a class-byte check, not a reachability analysis.

The already-migrated ten source files at
`dac918e4b8e550e1be9e591ce4463c00ac9e4031` were compiled twice on Java 17,
with UTF-8 explicitly selected, generating 18 byte-identical classes.
Four independent overlay JARs replaced only corresponding class entries;
all other entries and original JAR SHA-256 digests were checked unchanged.
A private classpath omitted Commons Lang 2.6 and the superseded JARs.
The JVM confirmed the legacy ArrayUtils class was absent and linked
all 11 affected classes from the new overlays without initialization.

This closes the observed stale-bytecode gap for the scoped linkage test.
It does **not** establish complete runtime compatibility, all reflection
paths, or a vulnerability-free dependency closure. Repeat full indexing,
GUI map and Zupt report export with the new classpath before removing
the dependency in a complete packaged build. No binaries or private
forensic data are published here.

### Offline indexing and map follow-up

A new private CT167 application copy incorporated the four rebuilt JARs
and omitted Commons Lang 2.6. The original runtime remained unchanged.
The full IPED indexing run on two synthetic KML/GPX files recorded seven
named items, including the recognized KML and GPX types, with zero parsing
exceptions and read errors. Both SHA-256 fixtures matched before and
after. JVM class-load logs confirmed the new engine and Geo JARs and
GeoTools 35.2, with no observed legacy Commons Lang 2 class loads.
The existing Java 17 compatibility warning and missing optional DBX
parser warning were retained; they are not covered by this Geo test.

The GUI opened a separate copy of that same generated index under Xvfb.
The offline Map dock initialized Leaflet 1.9.4, found three GPS items,
requested eight synthetic grid tiles over loopback (HTTP 200), and
exited zero. The GUI class-load logs likewise contained no legacy
Commons Lang 2 class loads, and the two original fixture hashes remained
unchanged. This qualifies the specific index/map path, not the full
package or arbitrary evidence formats. Zupt export with this exact
combination and the complete native Guix build remain pending.

### Completed report and Zupt round-trip

The same no-Lang-2 private application generated an actual HTML report
for a bookmarked synthetic KML item. An initial report replay exposed
the harness's unavailable fastmode profile and a relocated case whose
relative evidence paths no longer resolved; both attempts were retained.
A fresh case with its original relative input layout and the hardened
profile completed with one exported item, zero parsing exceptions and
zero read errors. Both original KML/GPX hashes and the copied inputs
were unchanged.

Inside the offline CT167 laboratory, Zupt 5.2.12 (one thread, disposable
PQ recipient) sealed the completed report of 1,151 files and
280,649,684 bytes. The archive was 258,625,042 bytes. Independent
restoration and sorted SHA-256 manifests matched all 1,151 source files;
the source report and both original evidence hashes were checked again.

A fresh GUI run with the same updated application/case and actual
export menu selected the completed report and recipient, confirmed the
operation, and exited zero after the expected fail-closed dialog.
Bubblewrap's namespace creation was denied in this CT. No archive was
created by the GUI, and no isolation setting was weakened. The
independent CLI round-trip above is a laboratory test; it is not a
successful automatic GUI export or evidence that the production broker
is ready. Automated isolated handoff and the complete native Guix
build remain pending.
