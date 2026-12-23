package iped.parsers.shareaza;
import java.lang.reflect.Method;
import iped.parsers.util.BeanMetadataExtraction;
public final class BeanExpressionSmoke {
 public static final class Bean {
  public String getName(){return "${hash}";}
  public String getHash(){return "testhash";}
  public boolean isShared(){return true;}
  public Boolean getSent(){return null;}
  public String getSha1(){return "syntheticsha1";}
  public String getMd5(){return null;}
 }
 static void eq(String expected,String actual) {
  if(!expected.equals(actual))throw new AssertionError("expected="+expected+" actual="+actual);
 }
 public static void main(String[] args)throws Exception {
  var b=new BeanMetadataExtraction("p2p:", "application/x-fixture");
  Method p=BeanMetadataExtraction.class.getDeclaredMethod("parseQuery",String.class,Object.class);
  p.setAccessible(true); Bean bean=new Bean();
  java.util.function.Function<String,String> eval=s->{try{return (String)p.invoke(b,s,bean);}catch(Exception e){throw new RuntimeException(e);}};
  eq("sha-1:testhash",eval.apply("sha-1:${hash}"));
  eq("testhash",eval.apply("${shared ? hash : null}"));
  eq("",eval.apply("${sent != null && sent ? hash : null}"));
  eq("sha-1:syntheticsha1",eval.apply("${sha1 != null ? \"sha-1:\" + sha1 : null}"));
  eq("syntheticsha1",eval.apply("${shared != null && shared ? (md5 != null ? md5 : sha1) : null}"));
  eq("${hash}-testhash",eval.apply("${name}-${hash}"));
  eq("${T(java.lang.String).valueOf(42)}",eval.apply("${T(java.lang.String).valueOf(42)}"));
  eq("literal ${unfinished",eval.apply("literal ${unfinished"));
  AlbumFolder folder=new AlbumFolder();
  folder.getAlbumFileIndexes().add(1);folder.getAlbumFileIndexes().add(5);
  eq("path:\"fixture-${name}\" && p2p\\:index:(1,5)",ShareazaLibraryDatParser.albumLinkedItemsQuery("fixture-${name}",folder));
  var context = new org.apache.tika.parser.ParseContext();
  var capture = new java.util.ArrayList<org.apache.tika.metadata.Metadata>();
  context.set(org.apache.tika.extractor.EmbeddedDocumentExtractor.class,
    new org.apache.tika.extractor.EmbeddedDocumentExtractor() {
      public boolean shouldParseEmbedded(org.apache.tika.metadata.Metadata m){return true;}
      public void parseEmbedded(java.io.InputStream stream,org.xml.sax.ContentHandler h,
           org.apache.tika.metadata.Metadata m,boolean html){capture.add(m);}
    });
  b.registerTransformationMapping(Bean.class, "linked-template", "sha-1:${hash}");
  b.registerComputedMetadata(Bean.class, "computed", x -> x.getName());
  b.registerComputedMetadata(Bean.class, "name", x -> "computed-" + x.getName());
  b.extractEmbedded(1, context,new org.apache.tika.metadata.Metadata(),new org.xml.sax.helpers.DefaultHandler(),bean);
  if(capture.size()!=1)throw new AssertionError("unexpected metadata count "+capture.size());
  var m=capture.get(0);
  eq("sha-1:testhash",m.get("linked-template"));
  eq("${hash}",m.get("computed"));
  eq("computed-${hash}",m.get(org.apache.tika.metadata.TikaCoreProperties.TITLE));
  System.out.println("BEAN_EXPRESSION_SYNTHETIC_PASS");
 }
}
