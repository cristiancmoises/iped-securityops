# Experimental SuperFetch / agdbinfo qualification

The [official libagdb project](https://github.com/libyal/libagdb) describes
itself as experimental. No upstream tag or release was available on
2026-12-23. This laboratory run used the exact source commit
`c228bd260d0913a1c938bfef59091c8e202980fb`, version `20261223`.
The generated Git archive had SHA-256
`456d90a2db40daf593499f6e308d2edc3653d55c4faa05cab194eaf98e7a94ca`.
The library is LGPL-3.0-or-later and the source tree includes GPL tooling;
preserve its upstream licensing notices.

All 14 required local libyal sources (libbfio, libcdata, libcerror,
libcfile, libclocale, libcnotify, libcpath, libcsplit, libcthreads,
libfcache, libfdata, libfdatetime, libfwnt and libuna) were taken from
the official [libesedb experimental 20260704 release](https://github.com/libyal/libesedb/releases/tag/20260704)
tarball, which matched the publisher's asset SHA-256
`78f5e4cd11b551e673db270a9d40abf3c8ec8523b91939a9251ca80ee5a83bd1`.
The local source directories were extracted from that pinned tarball,
not downloaded by the floating upstream synchronization script.

With the exact source directories in the new working tree, the offline
CT used GCC 14.3, Autoconf 2.72, Automake 1.17, Libtool 2.4.7,
gettext-minimal 0.23.1, pkg-config 0.29.2 and Linux libre headers 6.12.17.
The Guix tool outputs were acquired from existing local store paths or
official substitutes. Their aclocal macro directories (Libtool, gettext
and pkg-config) were included in ACLOCAL_PATH; CPPFLAGS included the
matching Linux headers via -isystem. After generation, the laboratory
commands were:

```sh
autoreconf -vfi
./configure --prefix=/path/to/private-lab/prefix --disable-shared
make -j2
make -C tests -j2 check-build
```

No cleanup of prior build trees, download during the build, production
deployment or profile installation was performed. The experimental
agdbinfo executable SHA-256 was
`db3fdbdfa839ec47958efa227e4e564416db2824c807df8e039fc7ab84b3352e`.

## Synthetic acceptance results

Generate input files in a new directory (the script refuses overwrites):

```sh
python3 generate_fixture.py /path/to/new/fixtures
```

They are invented uncompressed type 0x0F databases, based on the upstream
[format documentation](https://github.com/libyal/libagdb/blob/main/documentation/Windows%20SuperFetch%20%28DB%29%20format.asciidoc).
No real evidence or third-party sample files were used.

| File | SHA-256 | Result |
|---|---|---|
| synthetic-empty.db | dbcde4e8df875523d953a46cc957735de63a0d999807cb8db5b7d46943d8c020 | opened, 0 sources |
| synthetic-source.db | 78d45333c1f9d7b718c3a639ad806469942834f393e33b89a61fcbe2c0ecf7c1 | opened, 1 source: SYNTH-TEST.EXE |
| synthetic-truncated.db | 29ba742339ebbb5e9e84701c64b5ad69ecfe4b9775f0ce7461b0c7be4f90cc0b | refused, exit 1 |

All three SHA-256 values remained identical. Fourteen selected upstream
unit executables passed offline: error, hash, io_handle, notify,
file_header, database_header, source_information, compressed_block,
compressed_file_header, file_information, volume_information,
tools_getopt, tools_output and tools_signal. These were run without
external input arguments; the complete upstream input-dependent suite
was not claimed.

## IPED integration proof

Copy the first two fixtures to AgEmpty.db and AgSynthetic.db in a new
read-only synthetic input directory. Include the source-built agdbinfo
executable in the private runner PATH. IPED already invokes agdbinfo in
ExternalParsers.xml; no detection rule was relaxed or disabled. Existing
Ag*.db filename detection recognized both files as
application/x-superfetch automatically. The CT167 candidate using Java 17
and the Spring-free parser indexed 3 items, including the parent folder,
with zero timeouts, parsing exceptions or I/O read errors. Lucene's
parent-block query found the executable marker in AgSynthetic.db; both
input SHA-256 values remained intact.

Compile and run the index verifier using the candidate runtime:

```sh
javac --release 17 -cp "/path/to/candidate/lib/*" -d /path/to/test-classes VerifyAgdbIndex.java
LC_ALL=C.UTF-8 java -cp "/path/to/test-classes:/path/to/candidate/lib/*" VerifyAgdbIndex /path/to/test-case/iped/index
```

The known filename glob remains; the historical disabled MAM signature
was not enabled. This is a scoped source-built and functional test of
the uncompressed fixture, **not** qualification of all SuperFetch
database types, a production release, or a completed native Guix package. A separately pinned, license-audited
declarative package and broader tests are still required.

## Compressed, literal-only synthetic acceptance

Generate four positive and four deliberately truncated files:

```sh
python3 generate_compressed_fixture.py /path/to/new/compressed
```

The MEMO fixture uses a LZNT1 compressed chunk of literal tokens; MEM0,
MEM\xb0 and MAM\x84 use an XPRESS Huffman codebook with literal symbols
only. The format-specific inner headers and entry sizes follow the
pinned upstream source. The four positive files each returned exit 0
and one source with the same agdbinfo executable. MEMO and MEM0 also
returned the invented executable name SYNTH-TEST.EXE. The two newer
formats did not expose an executable name for these minimal records.
All four truncated inputs returned exit 1. All eight hashes remained
identical. The generated positive hashes are:

| Input | SHA-256 |
|---|---|
| AgMemo.db | 55e86ba00b8aec74b34da345e37669fe528806691407242b445521532b9ad583 |
| AgMem0.db | 3f440d0f764815fca1b6fba810f3499e312812a18fcccd0966054992120bce71 |
| AgMemB0.db | 45a0c05f40395ba5ab2f13d333eaf0b4ab51e736a33d76d418839f512b7ebee5 |
| AgMam.db | 059b5bd2dc85463dae8e82c196085a067e90104316851442aa6973d3a4748659 |

In the offline CT167 candidate, processing the four positive files
under the Ag*.db names indexed five items (including their directory)
with zero parsing exceptions, I/O errors or timeouts. All four were
classified as application/x-superfetch; the two marker searches
returned the respective MEMO and MEM0 files. All original hashes
matched afterward. The standalone verifier passed against that index.

```sh
javac --release 17 -cp "/path/to/candidate/lib/*" -d /path/to/test-classes VerifyCompressedAgdbIndex.java
LC_ALL=C.UTF-8 java -cp "/path/to/test-classes:/path/to/candidate/lib/*" VerifyCompressedAgdbIndex /path/to/test-case/iped/index
```

A separate run renamed MEMO and MEM0 to VistaFixture.bin and
Win7Fixture.bin. The initial runner classified them as
application/octet-stream because its private validation profile had
`processFileSignatures = false`. A new isolated copy of that profile,
with only `processFileSignatures = true`, correctly classified both
by their existing magic signatures. Both marker searches and the
four original hashes passed; the run indexed five items with zero
timeouts, parsing exceptions or I/O read errors.

Use the same index verifier with the optional `--signature` argument
for the renamed inputs. Both verifier modes were tested against their
respective case indexes. Existing detection rules were not changed,
and MAM magic remains disabled; MEM\xb0 and MAM\x84 were identified
by their Ag*.db names. This small test does not cover backreferences,
multiple compressed chunks, real evidence, memory-leak qualification
or a complete Guix package.
