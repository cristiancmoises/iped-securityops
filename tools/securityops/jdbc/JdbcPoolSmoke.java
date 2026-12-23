import com.mchange.v2.c3p0.ComboPooledDataSource;
import java.sql.*;
import java.nio.file.Path;
public final class JdbcPoolSmoke {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static void trial(String driver, String url) throws Exception {
        ComboPooledDataSource ds = new ComboPooledDataSource();
        try {
            ds.setDriverClass(driver);
            ds.setJdbcUrl(url);
            ds.setMinPoolSize(1);
            ds.setInitialPoolSize(1);
            ds.setMaxPoolSize(1);
            ds.setAcquireIncrement(1);
            ds.setCheckoutTimeout(5000);
            try (Connection c = ds.getConnection();
                 Statement s = c.createStatement()) {
                s.executeUpdate("CREATE TABLE synthetic (id INTEGER PRIMARY KEY, marker VARCHAR(80))");
                try (PreparedStatement p = c.prepareStatement("INSERT INTO synthetic VALUES (?, ?)")) {
                    p.setInt(1, 1);
                    p.setString(2, "SECURITYOPS_SYNTHETIC");
                    check(p.executeUpdate() == 1, "insert");
                }
                c.setAutoCommit(false);
                s.executeUpdate("INSERT INTO synthetic VALUES (2, 'rollback')");
                c.rollback();
                c.setAutoCommit(true);
            }
            for (int i = 0; i < 3; i++) {
                try (Connection c = ds.getConnection();
                     PreparedStatement p = c.prepareStatement("SELECT marker FROM synthetic ORDER BY id");
                     ResultSet rs = p.executeQuery()) {
                    check(rs.next() && "SECURITYOPS_SYNTHETIC".equals(rs.getString(1)), "marker");
                    check(!rs.next(), "rollback");
                }
            }
            check(ds.getNumConnectionsDefaultUser() == 1, "pool reuse");
        } finally {
            ds.close();
        }
        System.out.println("JDBC_POOL_PASS " + driver);
    }
    public static void main(String[] args) throws Exception {
        trial("org.h2.Driver", "jdbc:h2:mem:synthetic;DB_CLOSE_DELAY=-1");
        trial("org.sqlite.JDBC", "jdbc:sqlite::memory:");
        String c3p0 = Path.of(ComboPooledDataSource.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getFileName().toString();
        String mchange = Path.of(Class.forName("com.mchange.v2.log.MLog").getProtectionDomain().getCodeSource().getLocation().toURI()).getFileName().toString();
        System.out.println("JDBC_POOL_JARS " + c3p0 + " " + mchange);
        check(c3p0.equals("c3p0-0.15.1.jar") && mchange.equals("mchange-commons-java-0.7.1.jar"), "dependency pin");
        System.out.println("JDBC_POOL_PIN_PASS");
    }
}
