import java.nio.file.*;
import org.apache.lucene.index.*;
import org.apache.lucene.store.*;
public class InspectWinIndex{
 public static void main(String[] args)throws Exception{
 try(var ds=FSDirectory.open(Path.of(args[0])); var r=DirectoryReader.open(ds)){
  for(int i=0;i<r.maxDoc();i++){
   var x=r.document(i);System.out.println("DOC "+x.get("name")+" TYPE "+x.get("contentType"));
  }
  var terms=MultiTerms.getTerms(r,"content");
  if(terms!=null){var it=terms.iterator(); for(var term=it.next();term!=null;term=it.next()) System.out.println("TERM "+term.utf8ToString());}
 }
 }
}
