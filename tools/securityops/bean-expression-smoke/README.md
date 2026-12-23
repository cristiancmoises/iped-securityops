# Bean metadata expression isolation

The bean metadata mapper now uses read-only Spring data binding instead
of a general evaluation context. Built-in property and conditional
expressions retain their behavior, but unrestricted type references,
constructor calls and arbitrary method expressions are intentionally not
supported. A parser can register a typed metadata callback for trusted
code instead. The Shareaza album association uses a typed callback and
formats the escaped evidence path as literal data. Replacement occurs in
one pass: inserted values are not interpreted as new placeholders.

Run this synthetic check with an offline candidate parser JAR and its
runtime dependencies (Java 17):

```sh
javac -encoding UTF-8 -cp "/path/to/candidate/lib/*" -d /path/to/test-classes BeanExpressionSmoke.java
java -cp "/path/to/test-classes:/path/to/candidate/lib/*" iped.parsers.shareaza.BeanExpressionSmoke
```

Validated 2026-12-23 with the modified classes in CT167: ordinary
and conditional metadata, null handling, a literal placeholder in a
property, rejected unrestricted type evaluation, a malformed placeholder
preserved literally, synthetic album indexes/path and actual
`extractEmbedded` callback values/title. No real evidence is used.

The Spring Expression library itself is still the pinned 5.3.39.
This change narrows evaluation capability in this application path;
it is not a declaration that all dependency advisories are remediated.
Full P2P parser format regression and the eventual dependency upgrade
remain separate acceptance steps.

The six-module offline Maven reactor passed and 9 targeted
RawStringParser tests passed without failure or skip. The parser JAR
SHA-256 was `4b4e49af9390156b0faf155ec0c52b44ee0686bbefccaa98a4c73155f221da90`.
The same synthetic check passed again using the Maven-produced JAR
(not a class override).
