package iped.parsers.misc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.regex.Pattern;

import org.apache.tika.detect.Detector;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.mime.MediaType;

/** Recognizes named Windows Recycle Bin index files without consuming their stream. */
public final class RecycleBinDetector implements Detector {
    private static final long serialVersionUID = 1L;

    private static final Pattern MODERN_NAME = Pattern.compile("\\$I[A-Z0-9]{6}(?:\\..*)?", Pattern.CASE_INSENSITIVE);
    private static final MediaType MODERN = MediaType.application("x-recyclebin");
    private static final MediaType LEGACY = MediaType.application("x-info2");
    private static final int MAX_PATH_UNITS = 32768;

    @Override
    public MediaType detect(InputStream stream, Metadata metadata) throws IOException {
        String name = metadata.get(TikaCoreProperties.RESOURCE_NAME_KEY);
        if (stream == null || !stream.markSupported() || name == null) {
            return MediaType.OCTET_STREAM;
        }
        name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1);
        boolean legacy = "INFO2".equalsIgnoreCase(name);
        if (!legacy && !MODERN_NAME.matcher(name).matches()) {
            return MediaType.OCTET_STREAM;
        }
        stream.mark(28 + 2 * MAX_PATH_UNITS + 1);
        try {
            if (legacy) {
                byte[] header = stream.readNBytes(20);
                if (header.length == 20) {
                    ByteBuffer fields = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
                    // Only the Unicode variant is enabled; the ANSI variant needs a code page.
                    if ((fields.getInt(0) == 5 || fields.getInt(0) == 2)
                            && fields.getInt(12) == 800 && stream.readNBytes(800).length == 800) {
                        return LEGACY;
                    }
                }
            } else if (isModernIndex(stream)) {
                return MODERN;
            }
            return MediaType.OCTET_STREAM;
        } finally {
            stream.reset();
        }
    }

    private static boolean isModernIndex(InputStream stream) throws IOException {
        byte[] header = stream.readNBytes(24);
        if (header.length != 24) {
            return false;
        }
        ByteBuffer fields = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
        long version = fields.getLong(0);
        if (fields.getLong(16) <= 0 || (version != 1 && version != 2)) {
            return false;
        }
        int units = 260;
        if (version == 2) {
            byte[] count = stream.readNBytes(4);
            if (count.length != 4) {
                return false;
            }
            units = ByteBuffer.wrap(count).order(ByteOrder.LITTLE_ENDIAN).getInt();
        }
        if (units < 2 || units > MAX_PATH_UNITS) {
            return false;
        }
        byte[] path = stream.readNBytes(2 * units);
        if (path.length != 2 * units || stream.read() != -1) {
            return false;
        }
        for (int i = 0; i < path.length; i += 2) {
            if (path[i] == 0 && path[i + 1] == 0) {
                return i > 0 && (version == 1 || i == path.length - 2);
            }
        }
        return false;
    }
}
