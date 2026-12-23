import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.zip.InflaterInputStream;
import javax.imageio.ImageIO;
import org.apache.lucene.index.*;
import org.apache.lucene.store.*;
public class VideoIndexSmoke {
 public static void main(String[] args) throws Exception {
  var caseDir=Path.of(args[0]).toAbsolutePath();
  int found=0;
  try(var dir=FSDirectory.open(caseDir.resolve("index"));var reader=DirectoryReader.open(dir)){
   for(int i=0;i<reader.maxDoc();i++){
    var doc=reader.document(i);
    if(!"synthetic-video.avi".equals(doc.get("name"))) continue;
    ++found;
    System.out.println("INDEX_VIDEO "+doc.get("contentType"));
    if(doc.get("contentType")==null || !doc.get("contentType").startsWith("video/")) throw new AssertionError("Incorrect media type");
    for(var field:doc.getFields()) if(field.name().toLowerCase().matches(".*(duration|framerate|width|height|preview|thumb).*"))
      System.out.println(field.name()+"="+field.stringValue());
   }
   if(found!=1) throw new AssertionError("Expected exactly one video parent");
  }
  String url="jdbc:h2:file:"+caseDir.resolve("previews")+";IFEXISTS=TRUE;ACCESS_MODE_DATA=r";
  try(var db=DriverManager.getConnection(url); var st=db.createStatement();var rows=st.executeQuery("SELECT data FROM previews")){
   if(!rows.next()) throw new AssertionError("No stored preview");
   var image=ImageIO.read(new InflaterInputStream(rows.getBinaryStream(1)));
   if(image==null || image.getWidth()<300 || image.getHeight()<200) throw new AssertionError("Preview missing or invalid");
   long colored=0; for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){int rgb=image.getRGB(x,y); int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;if(Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>40)colored++;}
   if(colored<1000 || rows.next()) throw new AssertionError("Unexpected preview rows or colors");
   System.out.println("INDEX_VIDEO_PREVIEW_PASS "+image.getWidth()+"x"+image.getHeight()+" colored="+colored);
  }
 }
}
