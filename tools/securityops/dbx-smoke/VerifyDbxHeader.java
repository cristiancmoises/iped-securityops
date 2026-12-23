import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.apache.tika.exception.TikaException;
import org.apache.tika.extractor.EmbeddedDocumentExtractor;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.mime.MediaType;
import org.apache.tika.parser.ParseContext;
import org.xml.sax.ContentHandler;
import org.xml.sax.helpers.DefaultHandler;
import iped.parsers.mail.OutlookDBXParser;
import net.sf.oereader.OEReader;

public final class VerifyDbxHeader {
    public static void main(String[] args) throws Exception {
        List<String> failures = new ArrayList<>();
        try { new OEReader().close(); } catch (RuntimeException ex) { failures.add("close on unopened reader"); }
        for (String arg : args) {
            Path path = Path.of(arg);
            OutlookDBXParser parser = new OutlookDBXParser();
            ParseContext context = new ParseContext();
            if (!parser.getSupportedTypes(context).contains(MediaType.application("outlook-dbx")))
                throw new AssertionError("DBX parser missing");
            EmbeddedDocumentExtractor original = new EmbeddedDocumentExtractor() {
                public boolean shouldParseEmbedded(Metadata m) { return true; }
                public void parseEmbedded(InputStream in, ContentHandler h, Metadata m, boolean html) {
                    failures.add("unexpected extracted child from " + path.getFileName());
                }
            };
            context.set(EmbeddedDocumentExtractor.class, original);
            Metadata metadata = new Metadata();
            metadata.set(TikaCoreProperties.RESOURCE_NAME_KEY, path.getFileName().toString());
            boolean rejected = false;
            try (InputStream in = Files.newInputStream(path)) {
                parser.parse(in, new DefaultHandler(), metadata, context);
            } catch (TikaException | IOException expected) { rejected = true; }
            if (!rejected) failures.add("accepted invalid header " + path.getFileName());
            if (context.get(EmbeddedDocumentExtractor.class) != original) failures.add("extractor context leaked: " + path.getFileName());
            ParseContext absent = new ParseContext();
            OutlookDBXParser parser2 = new OutlookDBXParser();
            parser2.getSupportedTypes(absent);
            try (InputStream in = Files.newInputStream(path)) {
                parser2.parse(in, new DefaultHandler(), new Metadata(), absent);
            } catch (TikaException | IOException expected) { }
            if (absent.get(EmbeddedDocumentExtractor.class) != null) failures.add("absent extractor changed: " + path.getFileName());
            System.out.println(path.getFileName() + " rejected=" + rejected);
        }
        if (!failures.isEmpty()) throw new AssertionError(String.join("; ", failures));
        System.out.println("DBX_INVALID_HEADER_AND_CONTEXT_PASS");
    }
}
