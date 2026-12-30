import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.commons.logging.impl.NoOpLog;
import org.apache.commons.logging.impl.SimpleLog;
import org.apache.commons.logging.impl.Jdk14Logger;
import org.apache.commons.logging.impl.WeakHashtable;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class CommonsLoggingCoreQualification {
  private static void require(boolean ok, String msg) {
    if (!ok) throw new AssertionError(msg);
  }
  public static void main(String[] args) throws Exception {
    String actual = LogFactory.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath();
    require(actual.endsWith(args[0] + "/"), "unexpected source");
    LogFactory f = LogFactory.getFactory();
    Log a = f.getInstance("qualification"), b = f.getInstance("qualification");
    require(a == b, "factory cache");
    require(a instanceof Jdk14Logger, "JDK-only backend discovery");
    LogFactory.releaseAll();
    require(LogFactory.getFactory() != f, "factory release");
    NoOpLog noop = new NoOpLog("unlogged");
    require(!noop.isTraceEnabled() && !noop.isFatalEnabled(), "no-op log");
    noop.error("no-op", new RuntimeException("synthetic"));
    SimpleLog simple = new SimpleLog("qualification-simple");
    simple.setLevel(SimpleLog.LOG_LEVEL_WARN);
    require(simple.isWarnEnabled() && !simple.isInfoEnabled(), "simple levels");
    simple.setLevel(SimpleLog.LOG_LEVEL_OFF);
    require(!simple.isFatalEnabled(), "simple disabled");
    Logger.getLogger("qualification-jdk").setLevel(Level.OFF);
    require(!new Jdk14Logger("qualification-jdk").isErrorEnabled(), "JDK levels");
    WeakHashtable table = new WeakHashtable();
    String key = new String("synthetic");
    table.put(key, "value");
    require("value".equals(table.get(key)) && table.containsKey(key), "weak table lookup");
    require("value".equals(table.remove(key)) && table.isEmpty(), "weak table removal");
    System.out.println("COMMONS_LOGGING_CORE_9_PASS");
  }
}
