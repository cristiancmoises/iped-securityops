# JPEG2000 / PDF JPX: free-codec pilot

The original optional [JAI JPEG2000 plugin](https://github.com/jai-imageio/jai-imageio-jpeg2000)
includes the JJ2000 license that the upstream project identifies as
incompatible with GPL. It is not bundled or fetched by this test.

[OpenJPEG 2.5.4](https://github.com/uclouvain/openjpeg/releases/tag/v2.5.4)
uses BSD-2-Clause. The official annotated tag object
`bbbe3a092256511ec9056a7ad204f9db42a87264`, pointing to
`6c4a29b00211eb0430fa0e5e890f1ce5c80f409f`, was verified by GitHub's
official tag API and compared with an upstream clone. A Git archive
generated with `git archive --format=tar.gz --prefix=openjpeg-2.5.4/ HEAD`
had SHA-256
`8abee8b69e92ee65e897c62e21f53194db27afd328147449aa6ea086f4b830a2`.
No upstream binaries are redistributed here.

Build in an unprivileged offline lab using CMake 3.31.10, GNU Make
4.4.1, GCC 14.3.0 and Linux UAPI headers 6.12.17 already available from
Guix. Set the compiler, include paths and PATH to verified store outputs.
The script is not a complete Guix derivation; it is a source-build replay
using a pinned local toolchain and no downloaded build-time dependencies.

```sh
bash build-openjpeg.sh /path/to/openjpeg-2.5.4 /path/to/new-build
python3 run-smoke.py --openjpeg-bin /path/to/new-build/bin --poppler-bin /path/to/poppler/bin
```

The smoke test generates all fixtures, verifies JP2/J2K signatures, lossless
RGB recovery and SHA-256, then creates a minimal PDF containing the actual
JP2 bytes in a JPXDecode stream. Poppler must extract that exact stream
and render a valid color-pattern page. Only synthetic data is processed.

The `PdfBaseline.java` probe is separate: compile it against the candidate
IPED libraries and run it with the synthetic PDF. It checks a colored
pixel in the actual PDFBox renderer. Exit 2 means the image did not render.
That is the current known baseline; the native interoperability results
do not yet repair PDFBox or the IPED standalone image viewer.

A production integration needs an isolated bounded decoder adapter,
explicit resource/time limits, metadata and pixel checks, correct PDF
color handling, an offline source-derived Guix closure, and regression
tests on both standalone and embedded JPX. Do not globally register an
unqualified reader or relax the sandbox. The native codec/tool versions
and this synthetic test are not an assertion of complete format or security
coverage.
