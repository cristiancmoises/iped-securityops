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
