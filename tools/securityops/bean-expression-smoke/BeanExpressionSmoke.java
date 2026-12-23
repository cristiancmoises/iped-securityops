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
 static org.apache.tika.metadata.Metadata capture(Object bean, Class<?> parser, String name) throws Exception {
  var mapper = new BeanMetadataExtraction("p2p:", "application/x-fixture");
  mapper.setNameProperty(name);
  Method register = parser.getDeclaredMethod("registerConditionalMetadata", BeanMetadataExtraction.class);
  register.setAccessible(true); register.invoke(null, mapper);
  var context = new org.apache.tika.parser.ParseContext();
  var captured = new java.util.ArrayList<org.apache.tika.metadata.Metadata>();
  context.set(org.apache.tika.extractor.EmbeddedDocumentExtractor.class,
    new org.apache.tika.extractor.EmbeddedDocumentExtractor() {
      public boolean shouldParseEmbedded(org.apache.tika.metadata.Metadata m){return true;}
      public void parseEmbedded(java.io.InputStream stream,org.xml.sax.ContentHandler h,
           org.apache.tika.metadata.Metadata m,boolean html){captured.add(m);}
    });
  mapper.extractEmbedded(1,context,new org.apache.tika.metadata.Metadata(),new org.xml.sax.helpers.DefaultHandler(),bean);
  return captured.stream().filter(m -> bean.getClass().getCanonicalName().equals(m.get("bean:className"))).findFirst().orElseThrow();
 }
 static void setLibraryField(LibraryFile file, String name, Object value) throws Exception {
  var field=LibraryFile.class.getDeclaredField(name); field.setAccessible(true); field.set(file,value);
 }
 static void typedConditions() throws Exception {
  var a=new iped.parsers.ares.AresEntry(); a.setTitle("synthetic"); a.setHash("synthetic-ares");
  final String shared=iped.properties.ExtraProperties.SHARED_HASHES;
  final String linked=iped.properties.ExtraProperties.LINKED_ITEMS;
  a.setShared(true);eq("synthetic-ares",capture(a,iped.parsers.ares.AresParser.class,"title").get(shared));
  a.setShared(false);eq("",capture(a,iped.parsers.ares.AresParser.class,"title").get(shared));
  var e=new iped.parsers.emule.KnownMetEntry(); e.setName("synthetic");e.setHash("synthetic-ed2k");
  eq("",capture(e,iped.parsers.emule.PartMetParser.class,"name").get(shared));
  e.setBytesTransfered(1);eq("synthetic-ed2k",capture(e,iped.parsers.emule.PartMetParser.class,"name").get(shared));
  var l=new LibraryFile(null);setLibraryField(l,"name","synthetic");setLibraryField(l,"sha1","synthetic-sha1");
  setLibraryField(l,"shared",Util.TRI_STATE_TRUE);
  eq("sha-1:synthetic-sha1",capture(l,ShareazaLibraryDatParser.class,"name").get(linked));
  eq("synthetic-sha1",capture(l,ShareazaLibraryDatParser.class,"name").get(shared));
  setLibraryField(l,"md5","synthetic-md5");eq("synthetic-md5",capture(l,ShareazaLibraryDatParser.class,"name").get(shared));
  setLibraryField(l,"shared",Util.TRI_STATE_FALSE);eq("",capture(l,ShareazaLibraryDatParser.class,"name").get(shared));
  setLibraryField(l,"sha1",null);eq("",capture(l,ShareazaLibraryDatParser.class,"name").get(linked));
 }
 public static void main(String[] args)throws Exception {
  var b=new BeanMetadataExtraction("p2p:", "application/x-fixture");
  Method p=BeanMetadataExtraction.class.getDeclaredMethod("parseQuery",String.class,Object.class);
  p.setAccessible(true); Bean bean=new Bean();
  java.util.function.Function<String,String> eval=s->{try{return (String)p.invoke(b,s,bean);}catch(Exception e){throw new RuntimeException(e);}};
  eq("sha-1:testhash",eval.apply("sha-1:${hash}"));
  eq("${1+1}",eval.apply("${1+1}"));
  eq("${class}",eval.apply("${class}"));
  eq("${shared ? hash : null}",eval.apply("${shared ? hash : null}"));
  eq("${sent.unknown}",eval.apply("${sent.unknown}"));
  eq("",eval.apply("${sent}"));
  eq("syntheticsha1",eval.apply("${sha1}"));
  eq("",eval.apply("${md5}"));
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
  typedConditions();
  System.out.println("BEAN_EXPRESSION_SYNTHETIC_PASS");
 }
}
