package iped.app.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class ZuptReportExportSmoke {
    private static void rejected(RunnableWithIo action) throws IOException {
        try {
            action.run();
        } catch (IOException expected) {
            return;
        }
        throw new AssertionError("Unsafe input was accepted");
    }

    @FunctionalInterface
    private interface RunnableWithIo {
        void run() throws IOException;
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toRealPath();
        Path launcher = Path.of(args[1]);
        Path source = Files.createDirectory(root.resolve("Relatório;$(no-shell)"));
        Path recipient = Files.writeString(root.resolve("public key.pub"), "test public key");
        Path output = root.resolve("output file.zupt");
        rejected(() -> ZuptReportExport.command(launcher, source, recipient, output));
        Files.writeString(source.resolve("report.htm"), "Report");
        Files.createDirectory(source.resolve("report"));
        Files.writeString(source.resolve("report/contents.htm"), "Contents");
        List<String> cmd = ZuptReportExport.command(launcher, source, recipient, output);
        if (!cmd.equals(List.of(launcher.toRealPath().toString(), "pack", "--producer", "iped",
                "--source", source.toString(), "--recipient", recipient.toString(), "--output", output.toString()))) {
            throw new AssertionError("Unexpected argv");
        }
        rejected(() -> ZuptReportExport.command(launcher, source, recipient, source.resolve("inside.zupt")));
        rejected(() -> ZuptReportExport.command(launcher, source, recipient, root.resolve("plaintext.zip")));
        rejected(() -> ZuptReportExport.command(launcher, source, recipient, recipient));
        Path linked = Files.createSymbolicLink(root.resolve("linked-directory"), source);
        rejected(() -> ZuptReportExport.command(launcher, linked, recipient, output));
        Path markerLink = Files.createDirectory(root.resolve("linked-marker"));
        Files.createSymbolicLink(markerLink.resolve("report.htm"), source.resolve("report.htm"));
        Files.createSymbolicLink(markerLink.resolve("report"), source.resolve("report"));
        rejected(() -> ZuptReportExport.command(launcher, markerLink, recipient, output));
        Files.writeString(output, "preserve me");
        rejected(() -> ZuptReportExport.command(launcher, source, recipient, output));
        if (!Files.readString(output).equals("preserve me")) {
            throw new AssertionError("Existing output changed");
        }
        System.clearProperty("iped.zupt.exporter");
        if (ZuptReportExport.menuItem(null, key -> key) != null) {
            throw new AssertionError("Optional menu visible without opt-in");
        }
        System.setProperty("iped.zupt.exporter", launcher.toString());
        javax.swing.JMenuItem menu = ZuptReportExport.menuItem(null, key -> key);
        if (menu == null || !menu.getText().equals("ZuptExport.Menu")) {
            throw new AssertionError("Configured menu not available");
        }
        System.out.println("IPED_ZUPT_MENU_INPUTS_PASS");
        Path blocked = root.resolve("blocked.zupt");
        if (ZuptReportExport.runExport(List.of("/bin/sh", "-c", "exit 4"), blocked)
                != ZuptReportExport.ExportResult.ISOLATION_UNAVAILABLE || Files.exists(blocked)) {
            throw new AssertionError("Missing isolation-specific failure");
        }
        System.out.println("IPED_ZUPT_ISOLATION_FAILURE_PASS");
        if (args.length == 4) {
            Path archive = root.resolve("synthetic-ip ed.zupt");
            List<String> real = ZuptReportExport.command(launcher, Path.of(args[2]), Path.of(args[3]), archive);
            if (ZuptReportExport.runExport(real, archive) != ZuptReportExport.ExportResult.SEALED) throw new AssertionError("Zupt export failed");
            if (!Files.isRegularFile(archive)) throw new AssertionError("Missing archive");
            System.out.println("IPED_ZUPT_REAL_EXPORT_PASS");
        }
    }
}
