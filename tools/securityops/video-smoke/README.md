# Offline video thumbnail smoke test

Run this only in a disposable, network-disabled laboratory with an existing
candidate distribution and trusted `mplayer`, `ffmpeg` and Java on PATH.
Set JAVA_HOME and pass the path to the candidate application.

```sh
bash tools/securityops/video-smoke/run-smoke.sh /path/to/iped
```

The test creates a fresh 12-second synthetic color-pattern AVI (160x120,
12 fps, MPEG-4) and records the hash. It calls IPED's real
`VideoThumbsMaker` from the candidate engine, checks the metadata and
the generated 2x2 contact sheet (dimensions and nontrivial colored pixels),
and verifies the original SHA-256. The program prints the actual class
origin. No external video or binary dependency is supplied here.

The test was performed with the existing Guix MPlayer 1.5 output and
its FFmpeg 5.1.10 dependency, in an isolated CT. These are the versions
of the exercised laboratory artifacts, not a package version recommendation
or assurance of latest upstream security fixes. The normal IPED video
task and this direct engine-level test are distinct.

For a completed **single synthetic video case**, also compile and run
`VideoIndexSmoke` against the case's `iped/` directory. It opens the
Lucene index, checks the video parent and decompresses its stored H2
preview in read-only mode. Do not point it at a real case: it expects
exactly one generated preview.
