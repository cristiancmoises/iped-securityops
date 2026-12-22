# IPED + Zupt | Security Ops

**Experimental digital forensics fork with an optional post-quantum report export workflow.**

[Português (Brasil)](README.pt-BR.md) · [Installation and configuration](docs/INSTALL.md) · [Validation and limitations](tools/securityops/VALIDATION.md) · [Original IPED documentation](docs/UPSTREAM-README.md)

This independent fork builds on [IPED 4.3.1](https://github.com/sepinf-inc/IPED/tree/4.3.1), the open-source digital evidence processor and indexer developed by Brazilian Federal Police forensic specialists. The upstream commit history, attribution, license and third-party notices are preserved. This project is not an official IPED release or endorsed by its maintainers.

## What is new?

- **Optional Zupt export:** a context-menu action to seal a completed HTML report directory. Normal IPED analysis and report generation remain unchanged.
- **Hybrid post-quantum encryption:** Zupt uses ML-KEM-1024 + X25519 and an authenticated archive format. The report export includes a SHA-256 manifest for independent restore verification.
- **Fail-closed isolation:** the Linux launcher checks Bubblewrap before staging. If isolation is unavailable, the export refuses to run; it never falls back to unsandboxed execution.
- **Evidence preservation:** no original acquisition formats are changed. Output must be new and outside the source report directory; symlinks and unsafe inputs are rejected.
- **Signature detection:** additional structural detection for named Windows Recycle Bin index files (`$I` and Unicode INFO2), with synthetic positive and negative tests.
- **Reproducibility:** ongoing work towards native GNU Guix packaging and an offline build. This source-only development branch is not a completed native package.

## See the integration

Screenshots captured from a working experimental IPED instance with synthetic data, in a controlled offline lab. In these tests, the Zupt worker was isolated and transfer was operator-mediated.

| IPED in the lab | Optional Zupt export |
| --- | --- |
| ![IPED displaying a synthetic forensic case](docs/screenshots/01-iped-caso-sintetico.png) | ![IPED context menu with Export completed report with Zupt selected](docs/screenshots/02-menu-exportar-zupt.png) |
| Confirmation of report and recipient | Archive sealed |
| ![IPED confirms report export and recipient key](docs/screenshots/03-confirmacao-zupt.png) | ![IPED reports the Zupt archive was sealed](docs/screenshots/04-arquivo-cifrado.png) |

## Validation results

The controlled full-report pilot used Zupt 5.2.12 with VaptVupt level 7:

| Metric | Observed result |
| --- | ---: |
| Report files | 1,158 |
| Source report bytes | 278,733,767 (265.8 MiB) |
| Encrypted archive bytes | 257,075,821 (245.2 MiB) |
| Restored report files matching their SHA-256 manifest | 1,158 / 1,158 |
| Original synthetic RAW/E01 hashes unchanged | 12 / 12 |
| Synthetic signature-detection checks | 13 / 13 |

Java 11-compatible GUI command smoke checks and an isolation-refusal regression also passed. The full report was exported and independently restored in the controlled lab; the published source does not yet include an automatic inter-container transport. These results are acceptance evidence, **not** a general compression benchmark or production qualification.

## Get started

Clone the full source history from any of the official fork mirrors:

```sh
git clone https://git.securityops.com.br/cristiancmoises/iped-securityops.git
cd iped-securityops
```

See the [installation guide](docs/INSTALL.md) for the upstream-compatible source-build path, the optional export configuration, a synthetic-case workflow and restore verification. Read the known limits before running any test. The native Guix recipe, full offline build and production qualification remain under development; no prebuilt release is provided.

## Project mirrors

- [Forgejo (canonical source)](https://git.securityops.com.br/cristiancmoises/iped-securityops)
- [Codeberg](https://codeberg.org/berkeley/iped-securityops)
- [GitHub](https://github.com/cristiancmoises/iped-securityops)

## License and attribution

GPL-3.0-or-later, as specified in [LICENSE.txt](LICENSE.txt), with the original additional permissions and [third-party notices](ThirdParty.txt). All original contributions and history remain attributed to the upstream authors. The Zupt integration is an independent experimental addition; Zupt is an optional external tool and remains governed by its own license. Only process data you are authorized to analyze, and maintain a separate forensic record of acquisition and custody.
