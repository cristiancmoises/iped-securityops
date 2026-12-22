/* SPDX-License-Identifier: GPL-3.0-or-later */
package iped.app.ui;

import java.awt.Component;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

import javax.swing.JFileChooser;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Optional handoff of a completed HTML report to the configured Zupt export launcher. */
final class ZuptReportExport {
    private static final String LAUNCHER = "iped.zupt.exporter";
    private static final AtomicBoolean BUSY = new AtomicBoolean();
    private static final LinkOption NO_LINKS = LinkOption.NOFOLLOW_LINKS;

    private ZuptReportExport() {
    }

    static JMenuItem menuItem(Component owner, Function<String, String> text) {
        String path = System.getProperty(LAUNCHER, "");
        if (!"Linux".equals(System.getProperty("os.name")) || path.isBlank()) {
            return null;
        }
        Path launcher;
        try {
            launcher = Path.of(path);
            if (!launcher.isAbsolute() || !Files.isRegularFile(launcher) || !Files.isExecutable(launcher)) {
                return null;
            }
        } catch (InvalidPathException e) {
            return null;
        }
        JMenuItem item = new JMenuItem(text.apply("ZuptExport.Menu"));
        item.setEnabled(!BUSY.get());
        item.addActionListener(e -> selectAndExport(owner, launcher, item, text));
        return item;
    }

    static List<String> command(Path launcher, Path directory, Path recipient, Path output) throws IOException {
        if (!launcher.isAbsolute() || !Files.isRegularFile(launcher) || !Files.isExecutable(launcher)
                || !Files.isDirectory(directory, NO_LINKS) || !Files.isRegularFile(recipient, NO_LINKS)
                || output.getFileName() == null || !output.getFileName().toString().endsWith(".zupt")) {
            throw new IOException("Invalid export selection");
        }
        Path report = directory.toRealPath();
        Path markerDirectory = report.resolve("report");
        if (!Files.isRegularFile(report.resolve("report.htm"), NO_LINKS)
                || !Files.isDirectory(markerDirectory, NO_LINKS)
                || !Files.isRegularFile(markerDirectory.resolve("contents.htm"), NO_LINKS)) {
            throw new IOException("This is not a completed IPED HTML report directory");
        }
        Path key = recipient.toRealPath();
        Path dest = output.toAbsolutePath().getParent().toRealPath().resolve(output.getFileName());
        if (!Files.isDirectory(dest.getParent()) || dest.startsWith(report) || key.startsWith(report)
                || Files.exists(dest, NO_LINKS)) {
            throw new IOException("Select a new archive and a separate public key outside the report");
        }
        return List.of(launcher.toRealPath().toString(), "pack", "--producer", "iped",
                "--source", report.toString(), "--recipient", key.toString(), "--output", dest.toString());
    }

    enum ExportResult { SEALED, FAILED, ISOLATION_UNAVAILABLE }

    static ExportResult runExport(List<String> args, Path output) throws IOException, InterruptedException {
        Process child = new ProcessBuilder(args)
                .directory(Path.of(args.get(0)).getParent().toFile())
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try {
            child.getOutputStream().close();
            if (!child.waitFor(390, TimeUnit.SECONDS)) return ExportResult.FAILED;
            if (child.exitValue() == 4) return ExportResult.ISOLATION_UNAVAILABLE;
            return child.exitValue() == 0 && Files.isRegularFile(output, NO_LINKS)
                    ? ExportResult.SEALED : ExportResult.FAILED;
        } finally {
            if (child.isAlive()) {
                child.destroyForcibly();
            }
        }
    }

    private static void selectAndExport(Component owner, Path launcher, JMenuItem item, Function<String, String> text) {
        if (BUSY.get()) {
            return;
        }
        JFileChooser reportChooser = new JFileChooser();
        reportChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        reportChooser.setDialogTitle(text.apply("ZuptExport.Source"));
        if (reportChooser.showOpenDialog(owner) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        JFileChooser keyChooser = new JFileChooser();
        keyChooser.setDialogTitle(text.apply("ZuptExport.Recipient"));
        if (keyChooser.showOpenDialog(owner) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        JFileChooser save = new JFileChooser();
        save.setDialogTitle(text.apply("ZuptExport.Destination"));
        save.setFileFilter(new FileNameExtensionFilter("Zupt (*.zupt)", "zupt"));
        save.setSelectedFile(new java.io.File("iped-report.zupt"));
        if (save.showSaveDialog(owner) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        List<String> args;
        Path output;
        try {
            args = command(launcher, reportChooser.getSelectedFile().toPath(), keyChooser.getSelectedFile().toPath(),
                    save.getSelectedFile().toPath());
            output = Path.of(args.get(args.size() - 1));
        } catch (IOException | InvalidPathException e) {
            JOptionPane.showMessageDialog(owner, text.apply("ZuptExport.BadSelection"), item.getText(), JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(owner, text.apply("ZuptExport.Confirm"), item.getText(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION
                || !BUSY.compareAndSet(false, true)) {
            return;
        }
        item.setEnabled(false);
        new SwingWorker<ExportResult, Void>() {
            @Override
            protected ExportResult doInBackground() throws IOException, InterruptedException {
                return runExport(args, output);
            }

            @Override
            protected void done() {
                ExportResult result = ExportResult.FAILED;
                try {
                    result = get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException e) {
                    // Do not show raw paths or evidence text from the child.
                } finally {
                    BUSY.set(false);
                    item.setEnabled(true);
                }
                String key = "ZuptExport.Failed";
                if (result == ExportResult.SEALED) key = "ZuptExport.Sealed";
                if (result == ExportResult.ISOLATION_UNAVAILABLE) key = "ZuptExport.IsolationUnavailable";
                JOptionPane.showMessageDialog(owner, text.apply(key), item.getText(),
                        result == ExportResult.SEALED ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            }
        }.execute();
    }
}
