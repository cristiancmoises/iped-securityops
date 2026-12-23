import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import org.apache.lucene.index.*;
import org.apache.lucene.search.*;
import org.apache.lucene.search.join.*;
import org.apache.lucene.store.FSDirectory;

public final class VerifyMsiecfIndex {
    public static void main(String[] args) throws Exception {
        try (var dir = FSDirectory.open(Path.of(args[0]));
             var reader = DirectoryReader.open(dir)) {
            var recognised = new HashSet<String>();
            for (int n = 0; n < reader.maxDoc(); n++) {
                var doc = reader.document(n);
                if ("application/x-msie-cache".equals(doc.get("contentType")))
                    recognised.add(doc.get("name"));
            }
            if (!recognised.containsAll(Set.of("index.dat", "empty-cache.dat")))
                throw new AssertionError("Missing cache MIME: " + recognised);
            var searcher = new IndexSearcher(reader);
            var query = new ToParentBlockJoinQuery(
                new TermQuery(new Term("content", "marker")),
                new QueryBitSetProducer(new FieldExistsQuery("id")),
                org.apache.lucene.search.join.ScoreMode.Total);
            var found = new HashSet<String>();
            for (var hit : searcher.search(query, 100).scoreDocs)
                found.add(searcher.doc(hit.doc).get("name"));
            if (!found.contains("index.dat") || found.contains("empty-cache.dat"))
                throw new AssertionError("Unexpected marker result: " + found);
            System.out.println("IPED_MSIECF_SYNTHETIC_INDEX_PASS");
        }
    }
}
