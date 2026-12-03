package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.ModeloExtraInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.RendimientoVendedorInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.ServicioOficialInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.VehiculoDisponibleInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.VentaConcesionarioInfo;
import com.jcaa.usersmanagement.application.service.ReportExportAndNotifyService.ExportExecutionResult;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.exception.PersistenceException;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ConcesionarioQueryController;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ConcesionarioReportesCli {
    private static final String BORDER = "  ==========================================";

    private final ConcesionarioQueryController controller;
    private final ConsoleIO console;

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            final int option = console.readInt("\n  Seleccione una consulta: ");
            try {
                switch (option) {
                    case 1 -> handleVehiculosPorMarca();
                    case 2 -> handleExtrasPorModelo();
                    case 3 -> handleVentasPorConcesionarioYFechas();
                    case 4 -> handleRendimientoVendedores();
                    case 5 -> handleServiciosOficiales();
                    case 0 -> running = false;
                    default -> console.println("  Opción inválida. Intente de nuevo.");
                }
            } catch (final PersistenceException ex) {
                console.println("\n  [ERROR DE CONEXIÓN] La base de datos remota no responde: " + ex.getMessage());
                console.println("  Volviendo al menú de reportes...\n");
            }
        }
    }

    private void printMenu() {
        console.println();
        console.println(BORDER);
        console.println("    Consultas y Reportes SQL - CEA 29");
        console.println(BORDER);
        console.println("    [1] Vehículos disponibles por marca");
        console.println("    [2] Equipamiento y extras por modelo");
        console.println("    [3] Ventas por concesionario y rango de fechas");
        console.println("    [4] Rendimiento e ingresos por vendedor");
        console.println("    [5] Servicios oficiales asociados a concesionario");
        console.println("    [0] Volver al menú principal");
        console.println(BORDER);
    }

    private void handleVehiculosPorMarca() {
        final String marca = console.readRequired("  Marca (ej. Toyota, Ford, Mazda): ");
        final List<VehiculoDisponibleInfo> lista = controller.consultarVehiculosDisponiblesPorMarca(marca);
        if (lista.isEmpty()) {
            console.println("  No se encontraron vehículos disponibles para la marca indicada.");
            return;
        }
        console.println("\n  --- Vehículos Disponibles (" + lista.size() + ") ---");
        for (final VehiculoDisponibleInfo item : lista) {
            console.printf(
                    "  Bastidor: %s | %s %s | Precio base: $%s | Ubicación: %s | Estado: %s%n",
                    item.numeroBastidor(),
                    item.marca(),
                    item.nombreModelo(),
                    item.precioBase(),
                    item.ubicacionActual(),
                    item.estado());
        }
        final List<String> headers = List.of("Bastidor", "Marca", "Modelo", "Precio Base", "Ubicación", "Estado");
        final List<List<String>> rows = lista.stream()
                .map(
                        i -> List.of(
                                i.numeroBastidor(),
                                i.marca(),
                                i.nombreModelo(),
                                String.valueOf(i.precioBase()),
                                i.ubicacionActual(),
                                i.estado()))
                .toList();
        promptExportAndNotification("Vehiculos Disponibles - " + marca, headers, rows);
    }

    private void handleExtrasPorModelo() {
        final String idModelo = console.readRequired("  ID del modelo (ej. MOD-001): ");
        final List<ModeloExtraInfo> lista = controller.consultarExtrasPorModelo(idModelo);
        if (lista.isEmpty()) {
            console.println("  No se encontraron extras registrados para ese modelo.");
            return;
        }
        console.println("\n  --- Extras del Modelo (" + lista.size() + ") ---");
        for (final ModeloExtraInfo item : lista) {
            final String tipo = item.esEstandar() ? "DE SERIE" : "OPCIONAL";
            console.printf(
                    "  [%s] %s %s -> Extra: %s | Precio: $%s | Tipo: %s%n",
                    item.idModelo(),
                    item.marca(),
                    item.nombreModelo(),
                    item.nombreExtra(),
                    item.precioExtra(),
                    tipo);
        }
        final List<String> headers = List.of("ID Modelo", "Marca", "Modelo", "Extra", "Precio Extra", "Tipo");
        final List<List<String>> rows = lista.stream()
                .map(
                        i -> List.of(
                                i.idModelo(),
                                i.marca(),
                                i.nombreModelo(),
                                i.nombreExtra(),
                                String.valueOf(i.precioExtra()),
                                i.esEstandar() ? "DE SERIE" : "OPCIONAL"))
                .toList();
        promptExportAndNotification("Equipamiento y Extras - " + idModelo, headers, rows);
    }

    private void handleVentasPorConcesionarioYFechas() {
        final String idConcesionario = console.readRequired("  ID del concesionario (ej. CONC-01): ");
        final String inicioStr = console.readRequired("  Fecha inicio (YYYY-MM-DD, ej. 2026-01-01): ");
        final String finStr = console.readRequired("  Fecha fin (YYYY-MM-DD, ej. 2026-12-31): ");
        try {
            final LocalDate fechaInicio = LocalDate.parse(inicioStr);
            final LocalDate fechaFin = LocalDate.parse(finStr);
            final List<VentaConcesionarioInfo> lista = controller
                    .consultarVentasPorConcesionarioYFechas(idConcesionario, fechaInicio, fechaFin);
            if (lista.isEmpty()) {
                console.println("  No hay ventas registradas en ese concesionario y rango de fechas.");
                return;
            }
            console.println("\n  --- Ventas Registradas (" + lista.size() + ") ---");
            for (final VentaConcesionarioInfo item : lista) {
                console.printf(
                        "  Venta #%s | Fecha: %s | %s %s (%s) | Vendedor: %s | Cliente: %s | Total: $%s (%s - %s)%n",
                        item.idVenta(),
                        item.fechaEntrega(),
                        item.marca(),
                        item.nombreModelo(),
                        item.numeroBastidor(),
                        item.vendedor(),
                        item.nifCliente(),
                        item.precioFinal(),
                        item.metodoPago(),
                        item.origen());
            }
            final List<String> headers = List.of(
                    "ID Venta",
                    "Fecha Entrega",
                    "Marca",
                    "Modelo",
                    "Bastidor",
                    "Vendedor",
                    "NIF Cliente",
                    "Precio Final",
                    "Método Pago",
                    "Origen");
            final List<List<String>> rows = lista.stream()
                    .map(
                            i -> List.of(
                                    String.valueOf(i.idVenta()),
                                    String.valueOf(i.fechaEntrega()),
                                    i.marca(),
                                    i.nombreModelo(),
                                    i.numeroBastidor(),
                                    i.vendedor(),
                                    i.nifCliente(),
                                    String.valueOf(i.precioFinal()),
                                    i.metodoPago(),
                                    i.origen()))
                    .toList();
            promptExportAndNotification("Ventas Concesionario - " + idConcesionario, headers, rows);
        } catch (final DateTimeParseException ex) {
            console.println("  Formato de fecha inválido. Use YYYY-MM-DD (ejemplo: 2026-05-15).");
        }
    }

    private void handleRendimientoVendedores() {
        final String idConcesionario = console.readRequired("  ID del concesionario (ej. CONC-01): ");
        final List<RendimientoVendedorInfo> lista = controller.consultarRendimientoVendedores(idConcesionario);
        if (lista.isEmpty()) {
            console.println("  No se encontraron vendedores para ese concesionario.");
            return;
        }
        console.println("\n  --- Rendimiento de Vendedores (" + lista.size() + ") ---");
        for (final RendimientoVendedorInfo item : lista) {
            console.printf(
                    "  Vendedor: %s (NIF: %s) | Concesionario: %s | Ventas: %d | Ingresos: $%s%n",
                    item.nombreCompleto(),
                    item.nifVendedor(),
                    item.nombreConcesionario(),
                    item.totalVentas(),
                    item.ingresosTotales());
        }
        final List<String> headers = List.of("NIF Vendedor", "Nombre Completo", "Concesionario", "Total Ventas",
                "Ingresos Totales");
        final List<List<String>> rows = lista.stream()
                .map(
                        i -> List.of(
                                i.nifVendedor(),
                                i.nombreCompleto(),
                                i.nombreConcesionario(),
                                String.valueOf(i.totalVentas()),
                                String.valueOf(i.ingresosTotales())))
                .toList();
        promptExportAndNotification("Rendimiento Vendedores - " + idConcesionario, headers, rows);
    }

    private void handleServiciosOficiales() {
        final String idConcesionario = console.readRequired("  ID del concesionario (ej. CONC-01): ");
        final List<ServicioOficialInfo> lista = controller.consultarServiciosOficiales(idConcesionario);
        if (lista.isEmpty()) {
            console.println("  No se encontraron servicios oficiales asociados a ese concesionario.");
            return;
        }
        console.println("\n  --- Servicios Oficiales (" + lista.size() + ") ---");
        for (final ServicioOficialInfo item : lista) {
            console.printf(
                    "  NIF: %s | Tienda: %s | Dirección: %s | Concesionario: %s%n",
                    item.nifServicio(),
                    item.nombreTienda(),
                    item.direccionServicio(),
                    item.nombreConcesionario());
        }
        final List<String> headers = List.of("NIF Servicio", "Nombre Tienda", "Dirección", "Concesionario");
        final List<List<String>> rows = lista.stream()
                .map(
                        i -> List.of(
                                i.nifServicio(),
                                i.nombreTienda(),
                                i.direccionServicio(),
                                i.nombreConcesionario()))
                .toList();
        promptExportAndNotification("Servicios Oficiales - " + idConcesionario, headers, rows);
    }

    private void promptExportAndNotification(
            final String queryName, final List<String> headers, final List<List<String>> rows) {
        console.println("\n  ¿Desea exportar estos resultados?");
        console.println("    [1] JSON (.json)");
        console.println("    [2] Excel (.xlsx)");
        console.println("    [3] PDF (.pdf)");
        console.println("    [0] No exportar");
        final int formatOption = console.readInt("  Seleccione formato: ");
        final String format = switch (formatOption) {
            case 1 -> "JSON";
            case 2 -> "EXCEL";
            case 3 -> "PDF";
            default -> null;
        };
        if (format == null) {
            return;
        }

        console.println("\n  ¿Desea enviar notificación por correo electrónico?");
        console.println("    [1] Sí, ingresar correo destinatario");
        console.println("    [2] No, solo guardar archivo");
        final int notifyOption = console.readInt("  Seleccione opción: ");
        final String email = (notifyOption == 1)
                ? console.readRequired("  Correo electrónico destinatario: ")
                : null;

        try {
            final ExportExecutionResult result = controller.exportarYNotificar(queryName, format, headers, rows, email);
            console.println("\n  --- Estado de Exportación ---");
            console.println("  [OK] Archivo generado (" + result.format() + "): "
        + result.filePath().toAbsolutePath());
            console.println("  --- Estado de Notificación SMTP ---");
            if (result.emailSent()) {
                console.println("  [OK] " + result.emailStatusMessage());
            } else {
                console.println("  [AVISO] " + result.emailStatusMessage());
            }
        } catch (final RuntimeException ex) {
            console.println("  [ERROR] No se pudo completar la exportación: " + ex.getMessage());
        }
    }
}
