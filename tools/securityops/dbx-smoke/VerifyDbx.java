import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.apache.tika.extractor.EmbeddedDocumentExtractor;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.mime.MediaType;
import org.apache.tika.parser.ParseContext;
import org.xml.sax.ContentHandler;
import org.xml.sax.helpers.DefaultHandler;
import iped.parsers.mail.OutlookDBXParser;

public final class VerifyDbx {
    public static void main(String[] args) throws Exception {
        for (int i=0;i<args.length;i++) {
            var path=Path.of(args[i]);
            var parser=new OutlookDBXParser();
            var context=new ParseContext();
            if (!parser.getSupportedTypes(context).contains(MediaType.application("outlook-dbx")))
                throw new AssertionError("DBX parser unavailable");
            var children=new ArrayList<String>();
            var titles=new ArrayList<String>();
            context.set(EmbeddedDocumentExtractor.class,new EmbeddedDocumentExtractor(){
                public boolean shouldParseEmbedded(Metadata m){return true;}
                public void parseEmbedded(InputStream in,ContentHandler h,Metadata m,boolean html) throws IOException{
                    if(!"message/rfc822".equals(m.get(Metadata.CONTENT_TYPE)))throw new AssertionError("wrong child MIME");
                    children.add(new String(in.readAllBytes(),StandardCharsets.UTF_8));
                    titles.add(m.get(TikaCoreProperties.TITLE));
                }
            });
            var m=new Metadata();
            m.set(TikaCoreProperties.RESOURCE_NAME_KEY,path.getFileName().toString());
            try(var in=Files.newInputStream(path)){parser.parse(in,new DefaultHandler(),m,context);}
            if(i==0 && (children.size()!=1 || !children.get(0).contains("DBX_SYNTHETIC_MARKER_2026") || !titles.get(0).equals("DBX synthetic subject")))
                throw new AssertionError("wrong positive: "+children+" "+titles);
            if(i==1 && !children.isEmpty())throw new AssertionError("unexpected children");
            System.out.println(path.getFileName()+": children="+children.size());
        }
        System.out.println("DBX_SOURCE_BUILT_PARSER_PASS");
    }
}
