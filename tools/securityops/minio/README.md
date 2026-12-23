# MinIO 8.6.0 defensive compatibility candidate

The IPED engine currently pins 8.3.8. Upstream
[GHSA-h7rh-xfpj-hpcm / CVE-2025-59952](https://github.com/minio/minio-java/security/advisories/GHSA-h7rh-xfpj-hpcm)
identifies 8.6.0 as the first fixed version. The upstream stable
9.0.4 is available, but the 9.x series changes the SDK substantially;
8.6.0 is the first qualification target, not the latest release.
No vulnerability reproduction was performed.

On 2026-12-23 the official Maven source and distribution JARs
passed their SHA-1 sidecars and were recorded by SHA-256:

- minio-8.6.0.jar: 295b5aec09e39ac4456a94577763477b025c3861d1dde0d23af8223432c80a77
- minio-8.6.0-sources.jar: 9fd0a3174508760082c8a205133d907f908edf6c800a3dc2c9ad5f94a3484ddc
- spotbugs-annotations-4.8.6.jar: 4548b74a815ed44f5480ca4f06204a8b00809dc7e5f6a825a9edf18f40377b65
- upstream Apache-2.0 LICENSE from release 8.6.0:
  c6596eb7be8581c18be736c846fb9173b69eccf6ef94c5135893ec56bd92ba08

The source archive contains 265 Java files but no complete license
file. The official release's license was retained separately in
both source-build JARs. The explicitly pinned Guix source origin
in `../guix-origins/minio.scm` evaluated twice to the same path:
`/gnu/store/51z216yz0z0sspg538j9pvpnrqqgjwrj-minio-8.6.0-sources.jar.drv`.

The isolated candidate classpath uses Guava 33.8.0-jre and the
existing Jackson 2.18.11 BOM, not MinIO's default Jackson 2.19.1.
From the upstream Maven POMs, the following new binary inputs were
verified against official checksums; these are candidate test
inputs, not a complete resolution of the IPED Maven reactor.

| Input | SHA-256 |
|---|---|
| okhttp-jvm 5.1.0 | a6aac7f15d3c2c3cbd2af7ecf56f97407164a604b2db879529950e31cea699b2 |
| okio-jvm 3.15.0 | 483dc383b1049d220892322a0d6a4308425f09bb05b48c43d4eaa9ff82b1cd16 |
| kotlin-stdlib 2.2.0 | 65d12d85a3b865c160db9147851712a64b10dadd68b22eea22a95bf8a8670dca |
| annotations 13.0 | ace2a10dc8e2d5fd34925ecac03e4988b2c0f851650c94b8cef49ba1bd111478 |
| bcprov-jdk18on 1.81 | 249f396412b0c0ce67f25c8197da757b241b8be3ec4199386c00704a2457459b |
| commons-compress 1.28.0 | e1522945218456f3649a39bc4afd70ce4bd466221519dba7d378f2141a4642ca |
| commons-codec 1.18.0 | ba005f304cef92a3dede24a38ad5ac9b8afccf0d8f75839d6c1338634cf7f6e4 |
| snappy-java 1.1.10.7 | 4c766cb3f855415ee734b2392949a0b6f12a60879334a74518deaf6270d32e36 |

In the unprivileged, loopback-only CT167, the original IPED
MinIOTask.java compiled against this classpath, producing six
classes. The first source build failed on missing compile-only
SpotBugs annotations; the upstream build.gradle specifies 4.8.6.
With that exact input, two compilations targeting Java 8 produced
382 classes and byte-identical JARs:
77772234249ccae3b28b4fbea0a028569cddeae9b16ce1e38cb4341eb23673ba.

The included MinioLoopbackSmoke.java passed on the vendor and
source-built candidates (vendor MinIO excluded from the latter):
creation and existence of a synthetic bucket, exact object upload,
stat size, full and range downloads, and unchanged input SHA-256.
The real MinIOTask class also loaded. The harness closes the client
and stops its own loopback server. All 12 original synthetic
evidence SHA-256 checks passed. No real S3 service, production
credentials, external network or exploit was used. Duplicate SLF4J
binding warnings were observed in the existing candidate classpath;
the test exited normally after explicitly closing the client.

## Remaining integration gates

8.6.0 changes shared OkHttp/Okio/Kotlin, BouncyCastle, compression
and codec dependencies. Its Kotlin multiplatform OkHttp metadata
requires the JVM implementation in the Maven-resolved closure.
The existing POM directly pins older BouncyCastle PKIX and
commons-compress; mixed BouncyCastle families or duplicate old
JVM classes must not be accepted by a full runtime build. Qualify
the shared dependencies, including PKIX and evidence parser tests,
before changing the integrated MinIO pin. The source-build test
uses a deliberately selected classpath with old MinIO/OkHttp/Okio/
Kotlin/provider/compression/codec/snappy JARs excluded. This is
not proof of a complete resolved Maven or Guix build, TLS or
real S3 compatibility, or full IPED/GUI integration. The production
POM and runtime remain unchanged; no binary release was made.
