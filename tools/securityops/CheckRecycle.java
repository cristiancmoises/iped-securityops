package iped.engine.task;

import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import org.apache.tika.detect.DefaultDetector;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;

public class CheckRecycle {
    static final String MODERN="application/x-recyclebin", LEGACY="application/x-info2";
    static int failures;
    static void check(String caseName, byte[] data, String name, String expected) throws Exception {
        var md = new Metadata();
        md.set(TikaCoreProperties.RESOURCE_NAME_KEY, name);
        try (var in = org.apache.tika.io.TikaInputStream.get(data)) { 
        var actual = SignatureTask.detectSignature(new DefaultDetector(),in,md).toString();
        if (in.getPosition() != 0) throw new AssertionError("Consumed stream: " + caseName);
        boolean ok = expected == null ? !MODERN.equals(actual) && !LEGACY.equals(actual) : expected.equals(actual);
        System.out.println(caseName + " " + actual + " " + (ok ? "PASS" : "FAIL"));
        if (!ok) failures++; }
    }
    public static void main(String[] args) throws Exception {
        byte[] path = ("C:\\Labs\\synthetic.txt" + '\0').getBytes(StandardCharsets.UTF_16LE);
        byte[] modern = ByteBuffer.allocate(28 + path.length).order(ByteOrder.LITTLE_ENDIAN)
            .putLong(2).putLong(167420).putLong(133801632000000000L).putInt(path.length / 2).put(path).array();
        byte[] legacy = new byte[820];
        ByteBuffer.wrap(legacy).order(ByteOrder.LITTLE_ENDIAN).putInt(0, 5).putInt(12, 800)
            .position(300).put(path);
        byte[] strictV1=new byte[544];
        var b=ByteBuffer.wrap(strictV1).order(ByteOrder.LITTLE_ENDIAN);
        b.putLong(1).putLong(17).putLong(133801632000000000L)
            .put("C:\\synthetic\\V1_MARKER.txt".getBytes(StandardCharsets.UTF_16LE));
        check("win10-v2",modern,"$I167ABC",MODERN);
        check("vista-v1",strictV1,"$I000001.txt",MODERN);
        check("xp-info2",legacy,"INFO2",LEGACY);
        check("case-insensitive",legacy,"info2",LEGACY);
        check("file-renamed",modern,"sample.dat",null);
        check("payload-name",modern,"$R167ABC",null);
        check("name-only", "ordinary content".getBytes(StandardCharsets.UTF_8),"$I167ABC",null);
        check("v2-short",java.util.Arrays.copyOf(modern,modern.length-2),"$I167ABC",null);
        check("v2-extra",java.util.Arrays.copyOf(modern,modern.length+2),"$I167ABC",null);
        var missingTerm=modern.clone(); missingTerm[missingTerm.length-2]=44;
        check("v2-unterminated",missingTerm,"$I167ABC",null);
        var wrongCount=modern.clone(); ByteBuffer.wrap(wrongCount).order(ByteOrder.LITTLE_ENDIAN).putInt(24,-1);
        check("v2-invalid-count",wrongCount,"$I167ABC",null);
        check("legacy-short",java.util.Arrays.copyOf(legacy,200),"INFO2",null);
        var wrongRecord=legacy.clone(); ByteBuffer.wrap(wrongRecord).order(ByteOrder.LITTLE_ENDIAN).putInt(12,400);
        check("legacy-wrong-record-size",wrongRecord,"INFO2",null);
        if (failures>0) throw new AssertionError(failures+" failed");
    }
}
