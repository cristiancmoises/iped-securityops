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
