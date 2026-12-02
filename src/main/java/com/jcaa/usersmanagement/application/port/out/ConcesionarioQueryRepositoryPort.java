package com.jcaa.usersmanagement.application.port.out;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ConcesionarioQueryRepositoryPort {

    record VehiculoDisponibleInfo(
            String numeroBastidor,
            String marca,
            String nombreModelo,
            BigDecimal precioBase,
            String ubicacionActual,
            String estado) {
    }

    record ModeloExtraInfo(
            String idModelo,
            String marca,
            String nombreModelo,
            String nombreExtra,
            BigDecimal precioExtra,
            boolean esEstandar) {
    }

    record VentaConcesionarioInfo(
            String idVenta,
            String numeroBastidor,
            String marca,
            String nombreModelo,
            String vendedor,
            String nifCliente,
            BigDecimal precioFinal,
            String metodoPago,
            LocalDate fechaEntrega,
            String origen) {
    }

    record RendimientoVendedorInfo(
            String nifVendedor,
            String nombreCompleto,
            String nombreConcesionario,
            int totalVentas,
            BigDecimal ingresosTotales) {
    }

    record ServicioOficialInfo(
            String nifServicio,
            String nombreTienda,
            String direccionServicio,
            String nombreConcesionario) {
    }

    List<VehiculoDisponibleInfo> findVehiculosDisponiblesByMarca(String marca);

    List<ModeloExtraInfo> findExtrasByModelo(String idModelo);

    List<VentaConcesionarioInfo> findVentasByConcesionarioAndFechas(
            String idConcesionario, LocalDate fechaInicio, LocalDate fechaFin);

    List<RendimientoVendedorInfo> findRendimientoVendedoresByConcesionario(String idConcesionario);

    List<ServicioOficialInfo> findServiciosOficialesByConcesionario(String idConcesionario);
}