package com.jcaa.usersmanagement.application.port.out;

import java.util.List;
import java.nio.file.Path;

public interface ReportExportStrategyPort {
    String formatName();

    String fileExtension();

    Path export(String reportTitle, List<String> headers, List<List<String>> rows, Path outputDirectory);
}
