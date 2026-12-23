import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.time.Instant;
import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;
import org.apache.tika.extractor.EmbeddedDocumentExtractor;
import org.apache.tika.metadata.*;
import org.apache.tika.parser.ParseContext;
import org.geotools.geojson.feature.FeatureJSON;
import org.locationtech.jts.geom.LineString;
import iped.geo.parsers.GeofileParser;
import iped.properties.ExtraProperties;

public class GeoParserAcceptance {
    record Embedded(Metadata data, String content) {}
    private static void check(boolean value, String msg) {
        if (!value) throw new AssertionError(msg);
    }
    private static List<Embedded> parse(String name, String mime) throws Exception {
        Path path = Path.of("fixtures", name);
        var data = new Metadata();
        var pc = new ParseContext();
        List<Embedded> results = new ArrayList<>();
        pc.set(EmbeddedDocumentExtractor.class, new EmbeddedDocumentExtractor() {
            public boolean shouldParseEmbedded(Metadata m) { return true; }
            public void parseEmbedded(InputStream s, ContentHandler h, Metadata m, boolean out)
                throws IOException { results.add(new Embedded(m, new String(s.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8))); }
        });
        data.set(TikaCoreProperties.RESOURCE_NAME_KEY, name);
        data.set("Indexer-Content-Type", mime);
        try (var stream = Files.newInputStream(path)) {
            new GeofileParser().parse(stream, new DefaultHandler(), data, pc);
        }
        return results;
    }
    public static void main(String[] args) throws Exception {
        var kml = parse("places.kml", GeofileParser.KML_MIME.toString());
        check(kml.size() == 3, "KML: expected point, folder, line; got " + kml);
        var point = kml.get(0);
        check("origem".equals(point.data.get(TikaCoreProperties.TITLE)), "KML point title");
        check("-29.2;-51.1".equals(point.data.get(ExtraProperties.LOCATIONS)), "KML point coords");
        check(point.content.contains("POINT"), "KML point body");
        var group = kml.get(1);
        var line = kml.get(2);
        check("grupo".equals(group.data.get(TikaCoreProperties.TITLE)), "KML folder name");
        String parent = group.data.get(ExtraProperties.ITEM_VIRTUAL_ID);
        check(parent != null && parent.equals(line.data.get(ExtraProperties.PARENT_VIRTUAL_ID)), "KML folder/child relation");
        String json = line.data.get(GeofileParser.FEATURE_STRING);
        check(json != null && new FeatureJSON().readFeature(new StringReader(json)).getDefaultGeometry() instanceof LineString, "KML embedded GeoJSON line");
        var gpx = parse("walk.gpx", GeofileParser.GPX_MIME.toString());
        check(gpx.size() == 1, "GPX: expected waypoint; got " + gpx);
        var gps = gpx.get(0).data;
        check("ponto sintético".equals(gps.get(TikaCoreProperties.TITLE)), "GPX title");
        check("-29.2;-51.1".equals(gps.get(ExtraProperties.LOCATIONS)), "GPX location");
        check("123.0".equals(gps.get(Metadata.ALTITUDE)), "GPX altitude " + gps.get(Metadata.ALTITUDE));
        check(gps.getDate(TikaCoreProperties.MODIFIED) != null &&
            Instant.parse("2026-12-20T12:00:00Z").equals(gps.getDate(TikaCoreProperties.MODIFIED).toInstant()), "GPX timestamp " + gps);
        System.out.println("IPED_GEOFILE_KML_GPX_PASS");
    }
}
