# Native LZ4 source-build smoke test

Use the source-built Linux x86-64 lz4-java 1.16.0 JAR, not a vendor
JAR on the same classpath. The test covers native/safe cross-decoding,
native high compression, XXHash32 and XXHash64 equality, native load
and preservation of synthetic input.

```sh
javac -cp "$LZ4_JAR" -d "$TEST_CLASSES" NativeLz4Smoke.java
java -Djava.io.tmpdir="$FRESH_TEST_TMP" \
     -Djava.library.path="$NATIVE_DIR" -Xlog:library=debug \
     -cp "$TEST_CLASSES:$LZ4_JAR" NativeLz4Smoke
```

For the bundled-library test use an empty native library search
directory and a separate fresh test temporary directory;
`LZ4JAVA_KEEP_TEMP_JNI_LIB=true` retains the extracted library for
SHA-256 comparison. Both tests were executed on Java 17, CT167.
The upstream Maven packaging and complete upstream test suite
were not reproduced by this smoke test.
