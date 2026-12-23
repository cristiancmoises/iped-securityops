import java.nio.file.Path;
import org.apache.lucene.index.*;
import org.apache.lucene.store.*;
public class ImageIndexSmoke {
 public static void main(String[] args)throws Exception{
  try(var d=FSDirectory.open(Path.of(args[0]));var r=DirectoryReader.open(d)){
   int found=0;
   for(int i=0;i<r.maxDoc();i++){
    var doc=r.document(i);var name=doc.get("name");
    if(name==null || !name.matches("pattern\\.(tiff|gif|ppm)"))continue;
    found++;
    System.out.println(name+" MIME="+doc.get("contentType")+" THUMB="+doc.get("hasThumb")+" EXTERNAL="+doc.get("externalThumb")+" PREVIEW="+doc.get("hasPreview"));
    if(!"true".equals(doc.get("hasThumb")))throw new AssertionError("Missing thumbnail "+name);
   }
   if(found!=3)throw new AssertionError("missing synthetic rasters");
  }
 }
}
