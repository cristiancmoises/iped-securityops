package iped.parsers.bittorrent;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.security.DigestInputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;

import com.dampcake.bencode.BencodeInputStream;
import com.dampcake.bencode.BencodeOutputStream;

import iped.parsers.util.Util;

/**
 * Helper class for decoding bencoded streams
 *
 * @author Fabio Melo Pfeifer <pfeifer.fmp@pf.gov.br>
 */
public class BencodedDict {

    private Map<String, Object> dict;
    private DateFormat df;
    private boolean incomplete;
    private byte[] rawInfoHash;

    public BencodedDict(InputStream is, DateFormat df) throws IOException {
        this(is, df, false);
    }

    public BencodedDict(InputStream is, DateFormat df, boolean canBeIncomplete) throws IOException {
        if (canBeIncomplete) {
            BencodedIncompleteInputStream bis = new BencodedIncompleteInputStream(is, StandardCharsets.UTF_8, true);
            dict = bis.readDictionary();
            this.incomplete = bis.isIncomplete();
            this.rawInfoHash = bis.getRawInfoHash();
        } else {
            StrictInfoInputStream bis = new StrictInfoInputStream(is);
            dict = bis.readDictionary();
            this.rawInfoHash = bis.rawInfoHash;
        }
        this.df = df;
    }

    private BencodedDict(Map<String, Object> dict, DateFormat df) {
        this.dict = dict;
        this.df = df;
    }

    public boolean containsKey(String key) {
        return dict.containsKey(key);
    }

    public Set<String> keySet() {
        return dict.keySet();
    }

    public String getDate(String key) {
        String resp = ""; //$NON-NLS-1$
        long num = getLong(key);
        if (num != 0) {
            Date date = new Date(num * 1000);
            resp = df.format(date);
        }
        return resp;
    }

    private Object getObject(String key) {
        if (dict.containsKey(key)) {
            return dict.get(key);
        }
        return null;
    }

    public long getLong(String key) {
        Object obj = getObject(key);
        if (obj == null || !(obj instanceof Long)) {
            return 0;
        }
        return (Long) obj;
    }

    public Long getLongNull(String key) {
        Object obj = getObject(key);
        if (obj == null || !(obj instanceof Long)) {
            return null;
        }
        return (Long) obj;
    }

    public String getString(String key) {
        Object obj = getObject(key);
        if (obj == null || !(obj instanceof ByteBuffer)) {
            return ""; //$NON-NLS-1$
        }
        ByteBuffer buffer = (ByteBuffer) obj;
        return getUnknownCharsetString(buffer.array());
    }

    public Map<String, Object> getDict() {
        return dict;
    }

    public BencodedDict getDict(String key) {
        Object obj = getObject(key);
        if (obj == null || !(obj instanceof Map)) {
            return null;
        }

        @SuppressWarnings("unchecked") //$NON-NLS-1$
        Map<String, Object> childDict = (Map<String, Object>) obj;
        return new BencodedDict(childDict, df);
    }

    public List<Object> getList(String key) {
        Object obj = getObject(key);
        if (obj == null || !(obj instanceof List)) {
            return null;
        }

        @SuppressWarnings("unchecked") //$NON-NLS-1$
        List<Object> theList = (List<Object>) obj;
        List<Object> resp = new ArrayList<>(theList.size());

        for (Object elem : theList) {
            if (elem instanceof Map) {
                @SuppressWarnings("unchecked") //$NON-NLS-1$
                Map<String, Object> childDict = (Map<String, Object>) elem;
                resp.add(new BencodedDict(childDict, df));
            } else if (elem instanceof ByteBuffer) {
                ByteBuffer buff = (ByteBuffer) elem;
                resp.add(getUnknownCharsetString(buff.array()));
            } else {
                resp.add(elem);
            }
        }

        return resp;
    }

    /**
     * Returns a list of all String objects in list. Ignore elements that are not
     * Strings.
     * 
     * @param key
     * @return
     */
    public List<String> getListOfStrings(String key) {
        List<String> resp = new ArrayList<>();
        List<Object> listOfObj = getList(key);
        if (listOfObj != null) {
            for (Object obj : listOfObj) {
                if (obj instanceof ByteBuffer) {
                    ByteBuffer buff = (ByteBuffer) obj;
                    resp.add(getUnknownCharsetString(buff.array()));
                } else if (obj instanceof String) {
                    resp.add((String) obj);
                }
            }
        }
        return resp;
    }

    public String getHexEncodedBytes(String key) {
        String resp = ""; //$NON-NLS-1$

        if (containsKey(key)) {
            Object objBuffer = getObject(key);
            if (objBuffer != null && objBuffer instanceof ByteBuffer) {
                ByteBuffer buffer = (ByteBuffer) objBuffer;
                resp = Hex.encodeHexString(buffer.array(), false);
            }
        }

        return resp;
    }

    String getTorrentInfoHash() {
        // Always hash original bytes, never a reconstructed dictionary.
        return rawInfoHash == null ? null : Hex.encodeHexString(rawInfoHash, false);
    }

    /**
     * Preserve strict decoding and exception semantics of BencodeInputStream.
     * With useBytes=true, readString is invoked only for dictionary keys.
     * The digest observes the stream below the decoder's pushback buffer.
     */
    private static final class StrictInfoInputStream extends BencodeInputStream {
        private final DigestInputStream source;
        private int depth;
        private boolean seenInfo;
        private boolean capturing;
        private byte[] rawInfoHash;

        StrictInfoInputStream(InputStream in) {
            this(new DigestInputStream(in, DigestUtils.getSha1Digest()));
        }

        private StrictInfoInputStream(DigestInputStream source) {
            super(source, StandardCharsets.UTF_8, true);
            this.source = source;
            source.on(false);
        }

        @Override
        public String readString() throws IOException {
            String key = super.readString();
            if (depth == 1) {
                // Any preceding non-dictionary info cannot yield a hash.
                source.on(false);
                capturing = false;
                if ("info".equals(key)) {
                    rawInfoHash = null;
                    if (!seenInfo) {
                        source.getMessageDigest().reset();
                        source.on(true);
                        capturing = true;
                    }
                    seenInfo = true;
                }
            }
            return key;
        }

        @Override
        public Map<String, Object> readDictionary() throws IOException {
            boolean top = depth == 0;
            boolean finishCapture = depth == 1 && capturing;
            depth++;
            try {
                Map<String, Object> result = super.readDictionary();
                if (finishCapture) {
                    rawInfoHash = source.getMessageDigest().digest();
                }
                if (top && !(result.get("info") instanceof Map)) {
                    rawInfoHash = null;
                }
                return result;
            } finally {
                depth--;
                if (finishCapture || top) {
                    source.on(false);
                    capturing = false;
                }
            }
        }
    }

    public byte[] getDictBytes() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (BencodeOutputStream bos = new BencodeOutputStream(baos)) {
            bos.writeDictionary(dict);
            return baos.toByteArray();
        } catch (IOException e) {
        }
        return null;
    }

    public byte[] getBytes(String key) {
        byte[] bytes = null;

        if (containsKey(key)) {
            Object objBuffer = getObject(key);
            if (objBuffer != null && objBuffer instanceof ByteBuffer) {
                ByteBuffer buffer = (ByteBuffer) objBuffer;
                bytes = buffer.array().clone();
            }
        }

        return bytes;
    }

    private String getUnknownCharsetString(byte[] data) {
        return Util.decodeUnknownCharset(data);
    }

    @Override
    public String toString() {
        return dict.toString();
    }

    public boolean isIncomplete() {
        return incomplete;
    }
}
