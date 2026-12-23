# Experimental Internet Explorer cache parser qualification

The [libmsiecf 20260525 alpha release](https://github.com/libyal/libmsiecf/releases/tag/20260525)
was the latest published upstream release on 2026-12-23, not a stable
release. The exact tag resolves to commit
`a35f0da3418bd11c61453397b51ab46577a49ef0`. The upstream
`libmsiecf-alpha-20260525.tar.gz` asset matched the published SHA-256:

`b8f84d10b4fb9dfa5926711903e163198d673fa3619c5dc321228a48e4b6701f`

The tarball contains the source dependencies and its generated configure
script. Preserve upstream LGPL-3.0-or-later source notices, AUTHORS,
COPYING and COPYING.LESSER and dependency license notices. This
laboratory build was performed offline in CT167 as an unprivileged user
with existing Guix GCC 14.3, GNU Make 4.4.1, pkg-config 0.29.2 and
Linux libre headers 6.12.17. Set CPPFLAGS to include the corresponding
Linux headers with -isystem and run:

```sh
./configure --prefix=/path/to/private-lab/prefix --disable-shared
make -j2
```

No profile was installed. The tested msiecfexport executable SHA-256:

`5f7cecca76ad03163a3d8831b4f2d52f7900058ff2122744033181972c7dbd0f`

## Synthetic fixtures

```sh
python3 generate_fixture.py /path/to/new/fixtures
```

The generator uses the [pinned format specification](https://github.com/libyal/libmsiecf/blob/a35f0da3418bd11c61453397b51ab46577a49ef0/documentation/MSIE%20Cache%20File%20%28index.dat%29%20format.asciidoc).
Inputs are invented version 5.2 cache files with an allocation bitmap and
one 32-block hash table. The positive fixture has a single URL record
with reserved-domain marker `http://synthetic.invalid/iped-cache-marker`.
No real browser records were accessed, and no URL was contacted.

| Input | SHA-256 | msiecfexport -m all |
|---|---|---|
| synthetic-empty.dat | 626276cdd7147882a18e5e7349945d2e67c91dd6a0cb4ad1505bac2f229fd620 | exit 0, zero items |
| synthetic-url.dat | 8f0c9fc0381a3ce93d52b53a06ba1fee8444cac5500a4facb5892a2d12172014 | exit 0, one URL and expected marker |
| synthetic-truncated.dat | 4625deada9af7efca9da6d60f041607c752e8b9b356a3056fae1eaebdf0dc123 | exit 1, header rejected |

All three hashes matched after inspection. Twelve selected upstream
unit executables compiled and passed offline without external evidence:
allocation_table, cache_directory_table, directory_descriptor, error,
file_header, hash_table, io_handle, item_descriptor, notify,
property_type, tools_output and tools_signal. This is not the full
upstream input-dependent test suite.

## IPED integration

Place the positive and empty fixtures in a new read-only directory as
index.dat and empty-cache.dat. Use the source-built msiecfexport in the
private IPED runner PATH. Keep signature processing enabled; no MIME
or parser detection rule was changed. The actual IPED candidate
classified both files as application/x-msie-cache and indexed three
items including the directory, with zero parsing exceptions, I/O read
errors or timeouts. Its IndexDatParser ran and the Lucene parent-block
query found the marker only for index.dat. Both hashes matched afterward.

```sh
javac --release 17 -cp "/path/to/candidate/lib/*" -d /path/to/test-classes VerifyMsiecfIndex.java
LC_ALL=C.UTF-8 java -cp "/path/to/test-classes:/path/to/candidate/lib/*" VerifyMsiecfIndex /path/to/test-case/iped/index
```

This is a scoped functional test of an alpha library, not a native
declarative Guix package or production readiness claim. Version 4.7,
deleted-record recovery, large/tricky cache structures and additional
security qualification remain untested.
