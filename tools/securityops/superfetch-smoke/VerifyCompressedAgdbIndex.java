import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import org.apache.lucene.index.*;
import org.apache.lucene.search.*;
import org.apache.lucene.search.join.*;
import org.apache.lucene.store.FSDirectory;

public final class VerifyCompressedAgdbIndex {
    public static void main(String[] args) throws Exception {
        boolean signature = args.length == 2 && "--signature".equals(args[1]);
        String memo = signature ? "VistaFixture.bin" : "AgMemo.db";
        String mem0 = signature ? "Win7Fixture.bin" : "AgMem0.db";
        Set<String> expected = Set.of(memo, mem0, "AgMemB0.db", "AgMam.db");
        try (var dir = FSDirectory.open(Path.of(args[0]));
             var reader = DirectoryReader.open(dir)) {
            var recognised = new HashSet<String>();
            for (int n = 0; n < reader.maxDoc(); n++) {
                var doc = reader.document(n);
                if ("application/x-superfetch".equals(doc.get("contentType")))
                    recognised.add(doc.get("name"));
            }
            if (!recognised.containsAll(expected))
                throw new AssertionError("Missing expected SuperFetch MIME: " + recognised);
            var searcher = new IndexSearcher(reader);
            var query = new ToParentBlockJoinQuery(
                new TermQuery(new Term("content", "synth")),
                new QueryBitSetProducer(new FieldExistsQuery("id")),
                org.apache.lucene.search.join.ScoreMode.Total);
            var markerFiles = new HashSet<String>();
            for (var hit : searcher.search(query, 100).scoreDocs)
                markerFiles.add(searcher.doc(hit.doc).get("name"));
            if (!markerFiles.containsAll(Set.of(memo, mem0)))
                throw new AssertionError("Missing executable marker: " + markerFiles);
            System.out.println("IPED_AGDB_COMPRESSED_INDEX_PASS");
        }
    }
}
