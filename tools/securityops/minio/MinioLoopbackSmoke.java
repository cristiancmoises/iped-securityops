import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.minio.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

public final class MinioLoopbackSmoke {
    private static final byte[] DATA = "IPED synthetic object marker\n".getBytes(StandardCharsets.UTF_8);
    private static final AtomicReference<byte[]> STORED = new AtomicReference<>();
    private static volatile boolean bucketExists;

    private static void respond(HttpExchange x, int status, byte[] body) throws IOException {
        x.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
        if (body.length > 0) x.getResponseBody().write(body);
    }

    private static void handle(HttpExchange x) throws IOException {
        try {
            String method = x.getRequestMethod(), path = x.getRequestURI().getPath();
            if (path.equals("/synthetic-bucket") || path.equals("/synthetic-bucket/")) {
                if (method.equals("PUT")) { bucketExists = true; respond(x, 200, new byte[0]); return; }
                if (method.equals("HEAD")) { respond(x, bucketExists ? 200 : 404, new byte[0]); return; }
            }
            if (path.equals("/synthetic-bucket/marker.txt")) {
                if (method.equals("PUT")) {
                    STORED.set(x.getRequestBody().readAllBytes());
                    x.getResponseHeaders().set("ETag", "\"synthetic-etag\"");
                    respond(x, 200, new byte[0]); return;
                }
                byte[] data = STORED.get();
                if (data == null) { respond(x, 404, new byte[0]); return; }
                x.getResponseHeaders().set("ETag", "\"synthetic-etag\"");
                x.getResponseHeaders().set("Last-Modified", "Wed, 23 Dec 2026 09:00:00 GMT");
                x.getResponseHeaders().set("Content-Type", "application/octet-stream");
                if (method.equals("HEAD")) {
                    x.getResponseHeaders().set("Content-Length", Integer.toString(data.length));
                    respond(x, 200, new byte[0]); return;
                }
                if (method.equals("GET")) {
                    String range = x.getRequestHeaders().getFirst("Range");
                    if ("bytes=2-6".equals(range)) {
                        x.getResponseHeaders().set("Content-Range", "bytes 2-6/" + data.length);
                        respond(x, 206, Arrays.copyOfRange(data, 2, 7)); return;
                    }
                    if (range == null) { respond(x, 200, data); return; }
                }
            }
            respond(x, 400, new byte[0]);
        } finally { x.close(); }
    }

    private static void require(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    public static void main(String[] args) throws Exception {
        byte[] before = MessageDigest.getInstance("SHA-256").digest(DATA);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", MinioLoopbackSmoke::handle);
        server.start();
        try (MinioClient client = MinioClient.builder()
                    .endpoint("http://127.0.0.1:" + server.getAddress().getPort())
                    .region("us-east-1").credentials("synthetic-access", "synthetic-only-key").build()) {
            client.setTimeout(5000, 5000, 5000);
            client.makeBucket(MakeBucketArgs.builder().bucket("synthetic-bucket").build());
            require(client.bucketExists(BucketExistsArgs.builder().bucket("synthetic-bucket").build()), "bucket");
            client.putObject(PutObjectArgs.builder().bucket("synthetic-bucket").object("marker.txt")
                    .stream(new ByteArrayInputStream(DATA), DATA.length, -1).build());
            require(Arrays.equals(STORED.get(), DATA), "upload bytes");
            require(client.statObject(StatObjectArgs.builder().bucket("synthetic-bucket").object("marker.txt").build()).size() == DATA.length, "stat size");
            try (GetObjectResponse in = client.getObject(GetObjectArgs.builder().bucket("synthetic-bucket").object("marker.txt").build())) {
                require(Arrays.equals(in.readAllBytes(), DATA), "download bytes");
            }
            try (GetObjectResponse in = client.getObject(GetObjectArgs.builder().bucket("synthetic-bucket").object("marker.txt").offset(2L).length(5L).build())) {
                require(Arrays.equals(in.readAllBytes(), Arrays.copyOfRange(DATA, 2, 7)), "range bytes");
            }
            require(Arrays.equals(before, MessageDigest.getInstance("SHA-256").digest(DATA)), "original unchanged");
            Class.forName("iped.engine.task.MinIOTask");
            System.out.println("MINIO_LOOPBACK_BUCKET_PUT_STAT_GET_RANGE_PASS");
        } finally { server.stop(0); }
    }
}
