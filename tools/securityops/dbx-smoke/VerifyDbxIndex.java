import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import org.apache.lucene.index.*;
import org.apache.lucene.search.*;
import org.apache.lucene.search.join.*;
import org.apache.lucene.store.FSDirectory;

public final class VerifyDbxIndex {
    public static void main(String[] args) throws Exception {
        try (var dir = FSDirectory.open(Path.of(args[0]));
             var reader = DirectoryReader.open(dir)) {
            var recognised = new HashSet<String>();
            int mails = 0;
            for (int n = 0; n < reader.maxDoc(); n++) {
                var doc = reader.document(n);
                if ("application/outlook-dbx".equals(doc.get("contentType")))
                    recognised.add(doc.get("name"));
                if ("message/rfc822".equals(doc.get("contentType")) &&
                    "DBX synthetic subject".equals(doc.get("name")))
                    mails++;
            }
            if (!recognised.containsAll(Set.of("positive.dbx", "empty.dbx")) || mails != 1)
                throw new AssertionError("Unexpected MIME or message count " + recognised + " " + mails);
            var searcher = new IndexSearcher(reader);
            var query = new ToParentBlockJoinQuery(
                new TermQuery(new Term("content", "marker")),
                new QueryBitSetProducer(new FieldExistsQuery("id")),
                org.apache.lucene.search.join.ScoreMode.Total);
            var found = new HashSet<String>();
            for (var hit : searcher.search(query, 100).scoreDocs)
                found.add(searcher.doc(hit.doc).get("name"));
            if (!found.contains("DBX synthetic subject") || found.contains("empty.dbx"))
                throw new AssertionError("Unexpected mail marker result: " + found);
            System.out.println("IPED_DBX_SYNTHETIC_MAIL_INDEX_PASS");
        }
    }
}
