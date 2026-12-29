import com.dampcake.bencode.BencodeInputStream;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
public class BencodeShortReadTest {
    private static BencodeInputStream input(String value) {
        return new BencodeInputStream(new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8)));
    }
    @Test(expected=EOFException.class) public void truncatedStringIsNotPadded() throws IOException {
        input("7:abc").readString();
    }
    @Test(expected=EOFException.class) public void emptyPayloadDoesNotInventBytes() throws IOException {
        input("2:").readStringBytes();
    }
    @Test public void shortUnderlyingReadsAreCompleted() throws IOException {
        ByteArrayInputStream stream=new ByteArrayInputStream("5:hello".getBytes(StandardCharsets.UTF_8)) {
            @Override public synchronized int read(byte[] b,int off,int len) {
                return super.read(b,off,Math.min(len,1));
            }
        };
        assertEquals("hello",new BencodeInputStream(stream).readString());
    }
    @Test public void validStringDoesNotConsumeNextToken() throws IOException {
        BencodeInputStream in=input("5:hello1:x");
        assertEquals("hello",in.readString()); assertEquals("x",in.readString());
    }
    @Test public void emptyStringIsValid() throws IOException {
        assertEquals("",input("0:").readString());
    }
}
