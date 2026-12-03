package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategyPort;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public final class ExcelReportExporter implements ReportExportStrategyPort {

  @Override
  public String formatName() {
    return "EXCEL";
  }

  @Override
  public String fileExtension() {
    return "xlsx";
  }

  @Override
  public Path export(
      final String reportTitle,
      final List<String> headers,
      final List<List<String>> rows,
      final Path outputDirectory) {
    try {
      final Path target = ReportFileHelper.prepareTargetFile(outputDirectory, reportTitle, fileExtension());
      try (Workbook workbook = new XSSFWorkbook();
          OutputStream out = Files.newOutputStream(target)) {
        final Sheet sheet = workbook.createSheet("Reporte CEA 29");

        final Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        final CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFont(headerFont);

        final Row titleRow = sheet.createRow(0);
        final Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Concesionario CEA 29 - " + reportTitle);
        titleCell.setCellStyle(headerStyle);

        final Row headerRow = sheet.createRow(2);
        for (int col = 0; col < headers.size(); col++) {
          final Cell cell = headerRow.createCell(col);
          cell.setCellValue(headers.get(col));
          cell.setCellStyle(headerStyle);
        }

        for (int rowIdx = 0; rowIdx < rows.size(); rowIdx++) {
          final Row excelRow = sheet.createRow(rowIdx + 3);
          final List<String> values = rows.get(rowIdx);
          for (int col = 0; col < headers.size(); col++) {
            excelRow.createCell(col).setCellValue(col < values.size() ? values.get(col) : "");
          }
        }

        for (int col = 0; col < headers.size(); col++) {
          sheet.autoSizeColumn(col);
        }

        workbook.write(out);
      }
      return target;
    } catch (final IOException ex) {
      throw new IllegalStateException("Error al exportar reporte Excel (.xlsx): " + ex.getMessage(), ex);
    }
  }
}