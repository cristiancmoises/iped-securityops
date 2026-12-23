# BouncyCastle 1.87 compatibility candidate

The existing IPED candidate has a mixture of old jdk15on provider
1.69 and PKIX, Util and Mail 1.70. MinIO 8.6.0 expects a jdk18on
provider. [Bouncy Castle 1.87](https://www.bouncycastle.org/resources/new-release-bouncy-castle-java-1-87/)
is an official stable release and includes further security fixes
beyond the 1.84 release. The four modules must be qualified together,
not layered over the old provider family.

On 2026-12-23, the four official Maven binary and source artifacts
matched their upstream SHA-1 sidecars, passed ZIP CRC verification
and were recorded with SHA-256:

| Artifact | SHA-256 |
|---|---|
| bcprov-jdk18on-1.87.jar | 12d2d3dd82a9ec15e92ec7c7943ee64f6097c6dc12c07e984f1693b77565b9aa |
| bcprov-jdk18on-1.87-sources.jar | 80f01e81d834fef90f50d1c63d5f5cb9b0fc9d5a71b6e8b105e47c88349a15db |
| bcpkix-jdk18on-1.87.jar | a44be2660d72ed88673372b8cc2d53a25a5aaf27122fb803ed93f07147536aa1 |
| bcpkix-jdk18on-1.87-sources.jar | 7fc110673a24b6b43565d723bc42f5b03a31049555493158e8a308b632a69477 |
| bcutil-jdk18on-1.87.jar | af46dd381553fdc466cd0c18f8bf2144c7dbcb7337eee3e16cab15e96613ddf0 |
| bcutil-jdk18on-1.87-sources.jar | 764043f9d808b5504abef712b252cd0edb27439a84a1372ffbca5cea6adfb563 |
| bcmail-jdk18on-1.87.jar | a509fc35602bd3a4fbf9e276c5c3c1581516eba8f225c297b731c0bd99b15264 |
| bcmail-jdk18on-1.87-sources.jar | a4e187a50e2e6ae0ea6536435bf5213e89920e8407ebf5c1d051f0faff900610 |

The four Guix source origins under `../guix-origins` evaluated
twice to the same respective paths. This does not establish
source compilation or authorize distribution of the binaries.

## Source compatibility and synthetic tests

The unmodified CertificateParser failed compilation on the two
removed ASN1TaggedObject.getObject() calls. A superficial replacement
compiled but missed a synthetic nested OtherName value. A probe of
the JDK certificate provider found that standard OtherName values
had two explicit context-tag-0 wrappers; the synthetic nested
case had three. The included candidate patch bounds unwrapping
to three explicit context-tag-0 wrappers, using the new
getExplicitBaseObject API; it also avoids reporting no alternative
names when an actual value was collected. The old 1.69 API does
not have these new methods, so this patch must not be applied
without the aligned dependency change.

In CT167, with the old four provider-family JARs excluded,
CertificateParser, LinkExtractor and EthereumAddressValidatorService
compiled against the aligned 1.87 family. The harness
BcCertificateSmoke.java passed six real IPED certificate parser
calls (DER, PEM, PKCS7, standard and nested synthetic OtherName),
including the correct subject and value, no contradictory absence
claim, and SHA-256 preservation. Synthetic CMS signing and verification,
HMAC comparison with JCA, and the public EIP-55 test vector passed.
The source-built MinIO 8.6.0 loopback operations passed again with
the four 1.87 modules, with the old provider family excluded.
All 12 source synthetic evidence hashes remained intact; the CT
had approximately 3.7 GiB free.

The patch is retained as a historical candidate reference; the
validation branch now incorporates it together with the coordinated
Maven POM change. See [the Maven consumer graph results](../../../docs/JACKSON-VALIDATION.md)
for the offline Linux laboratory build, focused tests, graph limitations
and explicit unresolved engine dependencies. Full source-only
BouncyCastle build and Guix qualification remain pending. No change to
production runtime, cryptography settings or original evidence;
no binary release.
