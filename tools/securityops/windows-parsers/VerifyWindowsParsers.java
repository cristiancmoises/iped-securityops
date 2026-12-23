import iped.parsers.external.ExternalParsersConfigReader;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import java.nio.file.*;
import java.util.*;
public class VerifyWindowsParsers {
 public static void main(String[] args) throws Exception {
  try(var xml=Files.newInputStream(Path.of(args[0]))) {
   var parsers=ExternalParsersConfigReader.read(xml);
   System.out.println("AVAILABLE_WIN_PARSERS "+parsers.stream().map(p->p.getParserName()).toList());
   for(int i=1;i<args.length;i+=3){
    String name=args[i];
    Path file=Path.of(args[i+1]);
    var parser=parsers.stream().filter(p->p.getParserName().equals(name)).findFirst().orElseThrow();
    var md=new Metadata();
    md.set(TikaCoreProperties.RESOURCE_NAME_KEY,file.getFileName().toString());
    var body=new BodyContentHandler(64*1024);
    try(var in=TikaInputStream.get(file)){
      parser.parse(in,body,md,new ParseContext());
    }
    var result=body.toString();
    if(!result.contains(args[i+2])) throw new AssertionError(name+" expected content absent: "+result);
    System.out.println("CT167_IPED_PARSER_FUNCTIONAL_PASS "+name);
   }
  }
 }
}
