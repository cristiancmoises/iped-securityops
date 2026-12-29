package iped.parsers.vcard;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.junit.Test;

import iped.properties.ExtraProperties;

public class VCardUriRegressionTest {
    private static final String GLOBAL = "tel:+1-202-555-0149;ext=321";
    private static final String LOCAL = "tel:5550101;phone-context=example.invalid";
    private static final String TEXT = "+1-202-555-0100";
    private static final String CARDS = String.join("\r\n",
            "BEGIN:VCARD", "VERSION:3.0", "FN:Security Ops Test", "TEL;TYPE=WORK:" + TEXT, "END:VCARD",
            "BEGIN:VCARD", "VERSION:4.0", "FN:Contato Sintético",
            "TEL;VALUE=uri:" + GLOBAL, "TEL;VALUE=uri:" + LOCAL, "END:VCARD", "");

    @Test
    public void preservesTextAndUriPhonesInMetadata() throws Exception {
        Metadata metadata = new Metadata();
        new VCardParser().parse(new ByteArrayInputStream(CARDS.getBytes(StandardCharsets.UTF_8)),
                new BodyContentHandler(-1), metadata, new ParseContext());
        assertArrayEquals(new String[] { TEXT, GLOBAL, LOCAL }, metadata.getValues(ExtraProperties.USER_PHONE));
    }

    @Test
    public void preservesUriParametersInGeneratedReport() {
        StringWriter output = new StringWriter();
        PrintWriter writer = new PrintWriter(output);
        VCardParser.printHtmlFromString(writer, CARDS);
        writer.flush();
        String html = output.toString();
        assertTrue(html.contains(TEXT));
        assertTrue(html.contains(GLOBAL));
        assertTrue(html.contains(LOCAL));
    }
}
