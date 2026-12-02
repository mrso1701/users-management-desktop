package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.ModeloExtraInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.RendimientoVendedorInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.ServicioOficialInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.VehiculoDisponibleInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.VentaConcesionarioInfo;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ConcesionarioQueryService {

    private final ConcesionarioQueryRepositoryPort queryRepository;

    public ConcesionarioQueryService(final ConcesionarioQueryRepositoryPort queryRepository) {
        this.queryRepository = Objects.requireNonNull(queryRepository, "queryRepository must not be null");
    }

    public List<VehiculoDisponibleInfo> consultarVehiculosDisponiblesPorMarca(final String marca) {
        Objects.requireNonNull(marca, "marca must not be null");
        return queryRepository.findVehiculosDisponiblesByMarca(marca.trim());
    }

    public List<ModeloExtraInfo> consultarExtrasPorModelo(final String idModelo) {
        Objects.requireNonNull(idModelo, "idModelo must not be null");
        return queryRepository.findExtrasByModelo(idModelo.trim());
    }

    public List<VentaConcesionarioInfo> consultarVentasPorConcesionarioYFechas(
            final String idConcesionario, final LocalDate fechaInicio, final LocalDate fechaFin) {
        Objects.requireNonNull(idConcesionario, "idConcesionario must not be null");
        Objects.requireNonNull(fechaInicio, "fechaInicio must not be null");
        Objects.requireNonNull(fechaFin, "fechaFin must not be null");
        if (fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha fin");
        }
        return queryRepository.findVentasByConcesionarioAndFechas(
                idConcesionario.trim(), fechaInicio, fechaFin);
    }

    public List<RendimientoVendedorInfo> consultarRendimientoVendedores(final String idConcesionario) {
        Objects.requireNonNull(idConcesionario, "idConcesionario must not be null");
        return queryRepository.findRendimientoVendedoresByConcesionario(idConcesionario.trim());
    }

    public List<ServicioOficialInfo> consultarServiciosOficiales(final String idConcesionario) {
        Objects.requireNonNull(idConcesionario, "idConcesionario must not be null");
        return queryRepository.findServiciosOficialesByConcesionario(idConcesionario.trim());
    }
}