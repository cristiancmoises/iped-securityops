import java.nio.file.Path;
import java.util.HashSet;
import org.apache.lucene.index.*;
import org.apache.lucene.search.*;
import org.apache.lucene.search.join.*;
import org.apache.lucene.store.FSDirectory;

public final class VerifyAgdbIndex {
    public static void main(String[] args) throws Exception {
        try (var dir = FSDirectory.open(Path.of(args[0]));
             var reader = DirectoryReader.open(dir)) {
            var recognised = new HashSet<String>();
            for (int n = 0; n < reader.maxDoc(); n++) {
                var doc = reader.document(n);
                if ("application/x-superfetch".equals(doc.get("contentType")))
                    recognised.add(doc.get("name"));
            }
            if (!recognised.contains("AgSynthetic.db") || !recognised.contains("AgEmpty.db"))
                throw new AssertionError("Synthetic file-name MIME detection failed");
            var searcher = new IndexSearcher(reader);
            var query = new ToParentBlockJoinQuery(
                new TermQuery(new Term("content", "synth")),
                new QueryBitSetProducer(new FieldExistsQuery("id")),
                org.apache.lucene.search.join.ScoreMode.Total);
            for (var hit : searcher.search(query, 100).scoreDocs) {
                if ("AgSynthetic.db".equals(searcher.doc(hit.doc).get("name"))) {
                    System.out.println("IPED_AGDB_SYNTHETIC_INDEX_PASS");
                    return;
                }
            }
            throw new AssertionError("Indexed executable marker absent");
        }
    }
}
