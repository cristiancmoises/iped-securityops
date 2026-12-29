import java.nio.file.*;
import java.io.*;
import java.util.*;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import net.dongliu.apk.parser.ApkFile;
import net.dongliu.apk.parser.ByteArrayApkFile;
import net.dongliu.apk.parser.bean.ApkMeta;
import iped.parsers.apk.APKParser;
import static j2html.TagCreator.*;

public class NativeReportApkProbe {
  static int checks;
  static void check(boolean v,String n) {if (!v) throw new AssertionError(n); checks++;}
  public static void main(String[] args) throws Exception {
    String h=div().withTitle("\"<&").with(table(tr(td("Teste & <script>"),td("Segurança")))).render();
    check(h.contains("Teste &amp; &lt;script&gt;"),"text escaped");
    check(h.contains("&quot;&lt;&amp;"),"attribute escaped");
    check(h.contains("Segurança"),"Unicode");
    check(!h.contains("<script>"),"no executable markup");
    check(h.contains("<table><tr><td>"),"structure");
    byte[] b=Files.readAllBytes(Paths.get(args[0]));
    try(ApkFile f=new ApkFile(new File(args[0])); ByteArrayApkFile m=new ByteArrayApkFile(b)) {
      ApkMeta a=f.getApkMeta(), c=m.getApkMeta();
      check("org.securityops.synthetic".equals(a.getPackageName()),"package");
      check(a.getPackageName().equals(c.getPackageName()),"readers agree");
      check("1.0-test".equals(a.getVersionName()),"version");
      check(a.getUsesPermissions().contains("android.permission.INTERNET"),"permission");
      check(f.getManifestXml().equals(m.getManifestXml()),"manifest identical");
      check(f.getManifestXml().contains("Segurança"),"manifest Unicode");
      check(Arrays.equals(f.getFileData("assets/marker.txt"),"SECOPS-SYNTHETIC".getBytes("UTF-8")),"marker");
      check(m.getFileData("missing")==null,"absent");
      check(f.getAllIcons().isEmpty(),"no phantom icons");
    }
    Metadata metadata=new Metadata();
    BodyContentHandler body=new BodyContentHandler(-1);
    new APKParser().parse(new ByteArrayInputStream(b),body,metadata,new ParseContext());
    String s=body.toString();
    check(s.contains("org.securityops.synthetic"),"IPED package");
    check(s.contains("1.0-test"),"IPED version");
    check(s.contains("android.permission.INTERNET"),"IPED permission");
    check(s.contains("Segurança"),"IPED Unicode");
    check("application/vnd.android.package-archive".equals(metadata.get("Content-Type")),"IPED MIME");
    try(ApkFile f=new ApkFile(new File(args[1]))) {
      boolean rejected=false;
      try{f.getApkMeta();}catch(RuntimeException|IOException ex){rejected=true;}
      check(rejected,"missing manifest rejected");
    }
    System.out.println("PASS "+checks+" synthetic report/APK checks");
  }
}
