package iped.parsers.browsers.firefox;

import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import net.jpountz.lz4.LZ4Factory;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.junit.Test;
import iped.utils.RandomFilterInputStream;

public class Lz4RuntimeSyntheticTest {
    @Test
    public void intendedDependencyIsLoaded() {
        String source = LZ4Factory.class.getProtectionDomain().getCodeSource()
            .getLocation().toString();
        assertTrue(source, source.contains("lz4-java-1.16.0.jar"));
    }
    @Test
    public void syntheticFirefoxSessionPreservesInput() throws Exception {
        String json = "{\"tabs\":[{\"entries\":[{\"url\":\"https://example.invalid/synthetic\",\"title\":\"Synthetic marker\"}]}],\"cookies\":[]}";
        byte[] input = json.getBytes(StandardCharsets.UTF_8);
        byte[] block = LZ4Factory.safeInstance().fastCompressor().compress(input);
        ByteBuffer frame = ByteBuffer.allocate(12 + block.length).order(ByteOrder.LITTLE_ENDIAN);
        frame.put(new byte[] {'m','o','z','L','z','4','0',0});
        frame.putInt(input.length).put(block);
        byte[] bytes=frame.array();
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] before=sha.digest(bytes);
        BodyContentHandler handler=new BodyContentHandler();
        new FirefoxSavedSessionParser().parse(new ByteArrayInputStream(bytes),handler,new Metadata(),new ParseContext());
        assertTrue(handler.toString().contains("Synthetic marker"));
        assertTrue(handler.toString().contains("https://example.invalid/synthetic"));
        assertArrayEquals(before,sha.digest(bytes));
    }
    @Test
    public void repetitiveStreamIsPreserved() throws Exception {
        byte[] input=new byte[48*1024];
        Arrays.fill(input,(byte)'A');
        try (RandomFilterInputStream stream=new RandomFilterInputStream(new ByteArrayInputStream(input))) {
            assertArrayEquals(input,stream.readAllBytes());
            assertNotNull(stream.getCompressRatio());
            assertTrue(stream.getCompressRatio() < 1.0);
        }
    }
}
