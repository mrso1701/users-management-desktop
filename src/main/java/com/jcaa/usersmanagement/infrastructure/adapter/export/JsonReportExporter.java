package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategyPort;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsonReportExporter implements ReportExportStrategyPort {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Override
    public String formatName() {
        return "JSON";
    }

    @Override
    public String fileExtension() {
        return "json";
    }

    @Override
    public Path export(
            final String reportTitle,
            final List<String> headers,
            final List<List<String>> rows,
            final Path outputDirectory) {
        try {
            final Path target = ReportFileHelper.prepareTargetFile(outputDirectory, reportTitle, fileExtension());
            final List<Map<String, String>> records = new ArrayList<>();
            for (final List<String> row : rows) {
                final Map<String, String> item = new LinkedHashMap<>();
                for (int i = 0; i < headers.size(); i++) {
                    item.put(headers.get(i), i < row.size() ? row.get(i) : "");
                }
                records.add(item);
            }
            final Map<String, Object> root = new LinkedHashMap<>();
            root.put("reporte", reportTitle);
            root.put("fechaGeneracion", LocalDateTime.now().toString());
            root.put("totalRegistros", rows.size());
            root.put("registros", records);

            Files.writeString(target, gson.toJson(root), StandardCharsets.UTF_8);
            return target;
        } catch (final IOException ex) {
            throw new IllegalStateException("Error al exportar reporte JSON: " + ex.getMessage(), ex);
        }
    }
}
