# Offline JDBC connection-pool compatibility smoke test

Compile with Java 11 or newer and an explicit classpath containing the
c3p0, mchange-commons-java, H2, SQLite JDBC and SLF4J API JARs used by
the candidate. Run with the same classpath plus the compiled test
class. The test creates only in-memory synthetic databases; it checks
a prepared insert, rollback, three subsequent queries, reuse of one
pooled connection, explicit pool closure and the two dependency pins.

For the candidate use the documented restrictive setting:
`-Dcom.mchange.v2.reflect.byNameInstantiation.enforceWhitelist=true`.
This is a compatibility smoke test, not a test of an exploit or a
claim that every IPED database workflow has been tested.
