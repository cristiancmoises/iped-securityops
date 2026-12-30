import freemarker.template.*;
import java.io.*;
import java.util.*;
class ParserQualification {
  static Configuration cfg=new Configuration(Configuration.VERSION_2_3_30);
  static int tests=0;
  static void expect(String id,String body, String wanted) throws Exception {
    Map<String,Object> m=new HashMap<>(); m.put("name","SecurityOps"); m.put("rows",Arrays.asList("a","b","c"));
    Template t=new Template(id,new StringReader(body),cfg);
    StringWriter w=new StringWriter(); t.process(m,w);
    if(!wanted.equals(w.toString())) throw new AssertionError(id+" got "+w);
    System.out.println("PASS "+id); tests++;
  }
  static void reject(String id,String body) throws Exception {
    try { new Template(id,new StringReader(body),cfg); } catch (freemarker.core.ParseException e) {System.out.println("PASS "+id);tests++;return;}
    throw new AssertionError(id+" accepted");
  }
  public static void main(String[] args) throws Exception {
    cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
    cfg.setLogTemplateExceptions(false);
    cfg.setNumberFormat("computer");
    expect("interpolation","Hello ${name}!","Hello SecurityOps!");
    expect("arithmetic","${(2+3)*4}","20");
    expect("list","<#list rows as r>${r}<#sep>,</#sep></#list>","a,b,c");
    expect("conditional","<#if name?has_content>yes<#else>no</#if>","yes");
    expect("macro","<#macro msg x>[${x}]</#macro><@msg x=name/>","[SecurityOps]");
    expect("assign","<#assign x=42>${x}","42");
    expect("escape","<#ftl output_format=\"HTML\">${\"<tag>\"}","&lt;tag&gt;");
    expect("default","${missing!\"none\"}","none");
    reject("unclosed-if","<#if true>yes");
    reject("bad-interpolation","${(}");
    reject("malformed-list","<#list rows as>bad</#list>");
    reject("bad-directive","<#unknown>");
    System.out.println("TESTS="+tests);
    System.err.println("Parser source: "+Class.forName("freemarker.core.FMParser").getProtectionDomain().getCodeSource().getLocation());
  }
}
