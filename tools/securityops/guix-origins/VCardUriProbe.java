import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;
import ezvcard.Ezvcard;
import ezvcard.VCard;
import iped.parsers.vcard.VCardParser;
import iped.properties.ExtraProperties;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;

public class VCardUriProbe {
 static int checks;
 static void check(boolean value,String desc) {if (!value) throw new AssertionError(desc); checks++;}
 public static void main(String[] args) throws Exception {
  String v3 = String.join("\r\n","BEGIN:VCARD","VERSION:3.0","N:Teste;Segurança;;;","FN:Segurança Teste","EMAIL:synthetic@example.invalid","TEL;TYPE=WORK:+1-202-555-0100","ORG:Security Ops;Laboratório","NOTE:linha\\nsegunda & <b>teste</b>","END:VCARD","");
  String v4 = String.join("\r\n","BEGIN:VCARD","VERSION:4.0","N:Segundo;Contato;;;","FN:Contato Segundo","EMAIL:second@example.invalid","TEL;VALUE=uri:tel:+1-202-555-0149;ext=321","TEL;VALUE=uri:tel:5550101;phone-context=example.invalid","NOTE:Controle sintético","END:VCARD","");
  String all=v3+v4;
  List<VCard> cards=Ezvcard.parse(all).all();
  check(cards.size()==2,"two cards");
  check(cards.get(0).getFormattedName().getValue().equals("Segurança Teste"),"Unicode");
  check(cards.get(0).getEmails().get(0).getValue().equals("synthetic@example.invalid"),"email");
  check(cards.get(0).getTelephoneNumbers().get(0).getText().equals("+1-202-555-0100"),"v3 phone");
  check(cards.get(1).getTelephoneNumbers().get(0).getUri().toString().equals("tel:+1-202-555-0149;ext=321"),"v4 URI");
  check(cards.get(1).getTelephoneNumbers().get(1).getUri().toString().equals("tel:5550101;phone-context=example.invalid"),"local phone context");
  check(cards.get(0).getNotes().get(0).getValue().contains("\nsegunda"),"escaped newline");
  String serialized=Ezvcard.write(cards).go();
  check(Ezvcard.parse(serialized).all().size()==2,"roundtrip");
  Metadata metadata=new Metadata();
  BodyContentHandler handler=new BodyContentHandler(-1);
  new VCardParser().parse(new ByteArrayInputStream(all.getBytes(StandardCharsets.UTF_8)),handler,metadata,new ParseContext());
  check(Arrays.asList(metadata.getValues(ExtraProperties.USER_NAME)).contains("Segurança Teste"),"IPED name");
  check(Arrays.asList(metadata.getValues(ExtraProperties.USER_NAME)).contains("Contato Segundo"),"IPED second name");
  check(Arrays.asList(metadata.getValues(ExtraProperties.USER_EMAIL)).contains("synthetic@example.invalid"),"IPED email");
  check(Arrays.asList(metadata.getValues(ExtraProperties.USER_EMAIL)).contains("second@example.invalid"),"IPED second email");
  check(Arrays.asList(metadata.getValues(ExtraProperties.USER_PHONE)).contains("+1-202-555-0100"),"IPED v3 phone");
  check(handler.toString().contains("Segurança Teste"),"IPED body");
  check(Arrays.asList(metadata.getValues(ExtraProperties.USER_NOTES)).stream().anyMatch(n->n.contains("segunda")),"IPED note");
  StringWriter out=new StringWriter(); PrintWriter writer=new PrintWriter(out);
  VCardParser.printHtmlFromString(writer,all);writer.flush();
  check(out.toString().contains("Segurança Teste"),"report Unicode");
  boolean phoneFound=Arrays.stream(metadata.getValues(ExtraProperties.USER_PHONE)).filter(Objects::nonNull).anyMatch(n->n.contains("202-555-0149"));
  System.out.println("IPED_VCARD4_URI_PHONE="+phoneFound);
  System.out.println("PASS "+checks+" synthetic checks");
  if (args.length>0 && args[0].equals("--require-uri")) {
   check(Arrays.asList(metadata.getValues(ExtraProperties.USER_PHONE)).contains("tel:+1-202-555-0149;ext=321"),"IPED v4 URI with extension");
   check(Arrays.asList(metadata.getValues(ExtraProperties.USER_PHONE)).contains("tel:5550101;phone-context=example.invalid"),"IPED local context");
   check(out.toString().contains("tel:+1-202-555-0149;ext=321"),"HTML URI with extension");
   check(out.toString().contains("tel:5550101;phone-context=example.invalid"),"HTML URI local context");
   check(Arrays.stream(metadata.getValues(ExtraProperties.USER_PHONE)).noneMatch(Objects::isNull),"no null phones");
   System.out.println("URI regression PASS "+checks);
  }
 }
}
