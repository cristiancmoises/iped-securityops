# Offline external image converter smoke test

Run with an existing candidate distribution, its matching Java runtime,
trusted ImageMagick with TIFF and GIF delegates, and Python 3 inside
an unprivileged network-disabled laboratory:

```sh
JAVA_HOME=/path/to/jdk bash tools/securityops/image-smoke/run-smoke.sh /path/to/iped
```

The script creates a deterministic synthetic four-color PPM, derives TIFF
and GIF test fixtures, verifies their format signatures, and hashes them. The actual candidate
ExternalImageConverter must resize each image to 80x60 (from 160x120),
preserve the expected colors in both file and stream modes and identify
the original dimensions. Empty and invalid image inputs must return null.
The hashes are verified again. No user evidence, external images,
binary dependencies or production settings are included.

The tested legacy ImageMagick 6 implementation requires its separate
`identify` executable, not `convert identify`. The candidate also uses
the JDK PNG reader for the converter's explicitly requested PNG output,
avoiding a legacy ImageIO plugin's illegal access to JDK internals.
This does not modify the global ImageIO registry or add JVM module exports.
ImageMagick 7 and GraphicsMagick command branches are preserved, but are
not qualified by this ImageMagick 6 test. The tested ImageMagick output did not have a JPEG2000 delegate. Both
standalone JP2 and embedded PDF JPX require separate qualification.

For a completed case containing only the three synthetic rasters, compile
and run ImageIndexSmoke against its `iped/index`. It verifies the three
Lucene parent records and their stored thumbnail indicators. This is
separate from the direct external-converter test; normal indexing may
use an internal image reader instead.
