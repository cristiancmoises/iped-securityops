#!/bin/bash
# OpenJPEG 2.5.4 laboratory build. Run offline with pinned compiler and
# CMake paths already supplied by the laboratory, not on the host.
set -euo pipefail
src="$(realpath -- "${1:?usage: build-openjpeg.sh OPENJPEG_SOURCE NEW_BUILD_DIR}")"
out="${2:?provide a new build directory}"
test ! -e "$out"
: "${CC:?set CC to compiler in verified build inputs}"
: "${CXX:?set CXX to matching compiler}"
export TZ=UTC LC_ALL=C SOURCE_DATE_EPOCH=1760000000
cmake -S "$src" -B "$out" -G "Unix Makefiles" \
  -DCMAKE_MAKE_PROGRAM="$(command -v make)" -DCMAKE_BUILD_TYPE=Release \
  -DBUILD_SHARED_LIBS=OFF -DBUILD_STATIC_LIBS=ON -DBUILD_CODEC=ON \
  -DBUILD_UNIT_TESTS=ON -DBUILD_TESTING=OFF -DBUILD_THIRDPARTY=OFF \
  -DBUILD_JPIP=OFF -DBUILD_VIEWER=OFF -DBUILD_JAVA=OFF \
  -DCMAKE_C_FLAGS="-ffile-prefix-map=$src=/src/openjpeg"
cmake --build "$out" --parallel 2
"$out/bin/test_sparse_array"
"$out/bin/bench_dwt" -size 128 -num_threads 2 -num_resolutions 3 -check
