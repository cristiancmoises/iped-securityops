import java.nio.file.Path;
import java.util.ArrayList;
import org.apache.lucene.index.*;
import org.apache.lucene.search.*;
import org.apache.lucene.store.FSDirectory;
public class VerifyWinIndexJoined {
 public static void main(String[] args) throws Exception {
  try(var ds=FSDirectory.open(Path.of(args[0]));var ix=DirectoryReader.open(ds)){
   var s=new IndexSearcher(ix);
   var pattern=new org.apache.lucene.search.join.ToParentBlockJoinQuery(new TermQuery(new Term("content",args[1])),new org.apache.lucene.search.join.QueryBitSetProducer(new FieldExistsQuery("id")),org.apache.lucene.search.join.ScoreMode.Total);
   var found=new ArrayList<String>();
   for(var hit:s.search(pattern,100).scoreDocs){
    var doc=s.doc(hit.doc);
    if(doc.get("name")!=null) found.add(doc.get("name"));
   }
   int passed=0;
   for(String name:args[2].split(",")){
    boolean ok=found.contains(name);
    System.out.println("INDEX_CONTENT "+name+"="+ok);
    if(ok) passed++;
   }
   if(passed!=args[2].split(",").length) System.exit(2);
  }
 }
}
