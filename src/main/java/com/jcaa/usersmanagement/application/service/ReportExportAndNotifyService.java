package com.jcaa.usersmanagement.application.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategyPort;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;

import java.nio.file.Path;

public final class ReportExportAndNotifyService {
        private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        private final Map<String, ReportExportStrategyPort> strategiesByFormat;
        private final EmailSenderPort emailSenderPort;
        private final Path outputDirectory;

        public ReportExportAndNotifyService(
                        final List<ReportExportStrategyPort> strategies,
                        final EmailSenderPort emailSenderPort,
                        final Path outputDirectory) {
                Objects.requireNonNull(strategies, "strategies must not be null");
                this.emailSenderPort = Objects.requireNonNull(emailSenderPort, "emailSenderPort must not be null");
                this.outputDirectory = Objects.requireNonNull(outputDirectory, "outputDirectory must not be null");
                this.strategiesByFormat = strategies.stream()
                                .collect(
                                                Collectors.toUnmodifiableMap(
                                                                s -> s.formatName().toUpperCase(Locale.ROOT), s -> s));
        }

        public ExportExecutionResult exportAndOptionallyNotify(
                        final String queryName,
                        final String format,
                        final List<String> headers,
                        final List<List<String>> rows,
                        final String recipientEmail) {

                final ReportExportStrategyPort strategy = strategiesByFormat.get(format.toUpperCase(Locale.ROOT));
                if (strategy == null) {
                        throw new IllegalArgumentException("Formato de exportación no soportado: " + format);
                }

                final LocalDateTime generatedAt = LocalDateTime.now();
                final Path exportedFile = strategy.export(queryName, headers, rows, outputDirectory);
                final int recordCount = rows.size();

                if (recipientEmail == null || recipientEmail.isBlank()) {
                        return new ExportExecutionResult(
                                        exportedFile,
                                        strategy.formatName(),
                                        recordCount,
                                        generatedAt,
                                        false,
                                        "Notificación por correo omitida por el usuario.");
                }

                try {
                        final String subject = "Reporte Generado CEA 29: " + queryName + " [" + strategy.formatName()
                                        + "]";
                        final String body = buildNotificationBody(
                                        queryName,
                                        generatedAt,
                                        strategy.formatName(),
                                        recordCount,
                                        exportedFile.getFileName().toString());
                        final EmailDestinationModel destination = new EmailDestinationModel(
                                        recipientEmail.trim(), "Destinatario Reporte CEA 29", subject, body);
                        emailSenderPort.sendWithAttachment(destination, exportedFile);
                        return new ExportExecutionResult(
                                        exportedFile,
                                        strategy.formatName(),
                                        recordCount,
                                        generatedAt,
                                        true,
                                        "Correo con reporte adjunto enviado exitosamente a " + recipientEmail.trim());
                } catch (final RuntimeException ex) {
                        return new ExportExecutionResult(
                                        exportedFile,
                                        strategy.formatName(),
                                        recordCount,
                                        generatedAt,
                                        false,
                                        "Archivo conservado, pero falló el envío SMTP: " + ex.getMessage());
                }
        }

        private String buildNotificationBody(
                        final String queryName,
                        final LocalDateTime generatedAt,
                        final String format,
                        final int recordCount,
                        final String fileName) {
                return """
                                <html>
                                  <body style="font-family: Arial, sans-serif; color: #222;">
                                    <h2>Notificación de Generación de Reporte — Concesionario CEA 29</h2>
                                    <p>Se ha generado un nuevo reporte desde el sistema de consola (adjunto a este correo):</p>
                                    <ul>
                                      <li><strong>Consulta:</strong> %s</li>
                                      <li><strong>Fecha y hora:</strong> %s</li>
                                      <li><strong>Formato:</strong> %s</li>
                                      <li><strong>Archivo adjunto:</strong> %s</li>
                                      <li><strong>Cantidad de registros:</strong> %d</li>
                                    </ul>
                                    <p style="font-size: 12px; color: #666;">
                                      Este mensaje es informativo y no incluye credenciales ni información confidencial.
                                    </p>
                                  </body>
                                </html>
                                """
                                .formatted(
                                                queryName, generatedAt.format(TIMESTAMP_FORMAT), format, fileName,
                                                recordCount);
        }

        public record ExportExecutionResult(
                        Path filePath,
                        String format,
                        int recordCount,
                        LocalDateTime generatedAt,
                        boolean emailSent,
                        String emailStatusMessage) {
        }
}
