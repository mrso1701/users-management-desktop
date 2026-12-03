package com.jcaa.usersmanagement.infrastructure.adapter.export;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class ReportFileHelper {
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ReportFileHelper() {
    }

    static Path prepareTargetFile(
            final Path outputDirectory, final String reportTitle, final String extension)
            throws IOException {
        Files.createDirectories(outputDirectory);
        final String normalized = Normalizer.normalize(reportTitle, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
        final String fileName = normalized + "_" + LocalDateTime.now().format(FILE_TS) + "." + extension;
        return outputDirectory.resolve(fileName);
    }
}
