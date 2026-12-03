package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategyPort;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class PdfReportExporter implements ReportExportStrategyPort {

  @Override
  public String formatName() {
    return "PDF";
  }

  @Override
  public String fileExtension() {
    return "pdf";
  }

  @Override
  public Path export(
      final String reportTitle,
      final List<String> headers,
      final List<List<String>> rows,
      final Path outputDirectory) {
    try {
      final Path target = ReportFileHelper.prepareTargetFile(outputDirectory, reportTitle, fileExtension());
      final Document document = new Document(PageSize.A4.rotate());
      try (OutputStream out = Files.newOutputStream(target)) {
        PdfWriter.getInstance(document, out);
        document.open();

        final Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY);
        final Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);
        final Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        final Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);

        document.add(new Paragraph("Concesionario CEA 29 — " + reportTitle, titleFont));
        document.add(
            new Paragraph(
                "Generado: "
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    + " | Total de registros: "
                    + rows.size(),
                metaFont));
        document.add(new Paragraph(" "));

        final PdfPTable table = new PdfPTable(headers.size());
        table.setWidthPercentage(100);

        for (final String header : headers) {
          final PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
          cell.setBackgroundColor(new Color(45, 62, 80));
          cell.setPadding(5);
          table.addCell(cell);
        }

        for (final List<String> row : rows) {
          for (int col = 0; col < headers.size(); col++) {
            final String val = col < row.size() ? row.get(col) : "";
            final PdfPCell cell = new PdfPCell(new Phrase(val, cellFont));
            cell.setPadding(4);
            table.addCell(cell);
          }
        }

        document.add(table);
        document.close();
      }
      return target;
    } catch (final IOException | DocumentException ex) {
      throw new IllegalStateException("Error al exportar reporte PDF: " + ex.getMessage(), ex);
    }
  }
}