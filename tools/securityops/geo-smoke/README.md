# GeoTools 35.2 and Geo parser migration (experimental)

The interface and JTS import changes follow upstream IPED development
commit c288525e1502107b9840ca446c2a83de813b8892, adapted to this release.
GeoTools 35.2 requires Java 17. Replace the last direct Commons Lang 2 usage
with Commons Text 1.15.0's escapeEcmaScript (earlier semantic comparison in
commons-lang-smoke). Use HTTPS OSGeo and declare Java 17 for the Geo module.

The offline CT167 regression used the previously compiled and checksum
verified six GeoTools 35.2 JARs together with ImageN, jGridShift and a
private, pinned JTS 1.20.0 and dependency classpath. No GeoTools 19.2 or
Commons Lang 2 JAR was included. The baseline failed compilation on
the newer API; the revised parser compiled twice with Java 17. The first
runtime attempt identified a missing localization resource in the test
layout; the retry used the normal localization resource from this tree.

The real KML and GPX parser passed both runs, checking point coordinates,
altitude, timestamp, folder/child links and embedded line GeoJSON.
Both parser JARs were byte-identical:
`43cfc6f9b07e9afac18d6eff49f33538a151dd373640f1093da43c566144c4ae`.
Input SHA-256 values were checked before and after. Only synthetic
fixtures were used; the CT had loopback only.

For reproduction, use a reviewed private GeoTools 35.2/JTS 1.20.0/
ImageN 0.9.3 classpath, with Tika, IPED API, localization resources,
Commons Text 1.15.0 and dependencies. Compile the Geo parsers and
GeoParserAcceptance in Java 17; run with the fixture directory and
normal localization and GPX transform resources. No proprietary
PhotoDNA artifact is required for this scoped parser test.

This is not a complete Geo module Maven or native Guix build. The older
app candidate may still have transitive legacy dependencies. The full
application (including JavaFX/WebKit, Geo view, index and Zupt)
must be qualified on a compatible Java 17 runtime before distributing it.

## Application indexing regression

A fresh, isolated overlay of the existing private IPED application ran
on Temurin 17.0.21.1 in CT167 (loopback only). The overlay kept the
existing Geo JAR resources and UI classes, replaced the parser classes
with the previously validated source-built classes, and used only Commons
Text 1.15.0 (the older 1.10.0 link was retained outside the overlay).
It did not modify the prior candidate.

The full IPED processing log recorded seven indexed items from the two
synthetic KML/GPX files; no parser exception was observed. Lucene contained
both recognized document types and the embedded terms for point, folder,
line and origin. JVM class-loading logs confirmed the Geo parser from
the overlay JAR, GeoTools 35.2 and Commons Text 1.15.0. Both input SHA-256
values remained unchanged. The outer exit receipt was not captured;
the index itself, class origins and recorded hashes were checked
independently.

The earlier GUI/WebKit runs already used Java 17 with the qualified
private JavaFX/native WebKit combination. That evidence does not replace
a fresh integrated UI/Geo/Zupt acceptance test on this overlay.
The entire application has not been rebuilt from native Guix inputs.

## Offline map GUI

The Geo application initially failed to initialize Leaflet on the
loopback-only CT because the template loaded JavaScript and CSS from
external CDNs. The baseline opened the Map dock but reported
`L` missing and `track` undefined. The revised implementation embeds
the unmodified Leaflet 1.9.4 source distribution and its BSD license
(verified npm integrity and official published SRI), local CSS,
cluster CSS already in the tree, and data URI images. Google-specific
scripts remain conditional on explicit Google tile-provider selection;
the Google path was not tested and is not an offline feature.

The CT167 Xvfb probe used the real application/index from the previous
KML/GPX test, a fresh copied case, Java 17 and the prior patched JavaFX
WebKit. It provided synthetic grid tiles over loopback via tiles.py
(no geography, Internet or real evidence). The previous plugin did not
initialize. After replacing the Geo JAR in both the private app and its
copied case library, the probe reported Leaflet 1.9.4 and three mapped
items, observed HTTP 200 local tile requests, captured the Map view,
and exited 0. Both original input hashes remained intact. The
overlay JAR SHA-256 was
`1bcc59610f45210d4bbd9d71388eda5c2a29a9a4140e5844c18570fe1b6da682`.
No user profile or ISO was changed.

CtGeoGuiProbe.java is a regression probe to compile against the
candidate application classpath and the qualified JavaFX runtime.
Set the private test HOME's map tile URL to
`http://127.0.0.1:18767/{z}/{x}/{y}.png` and run tiles.py in the
isolated test namespace. Open a copy of the synthetic geo case under
Xvfb and start the probe as the application's previous GUI smoke test
does. The local fixture server is not a geographical basemap, and
production offline mapping still requires suitable authorized local
map tiles. The full native Guix build and integrated Zupt export remain
pending.
