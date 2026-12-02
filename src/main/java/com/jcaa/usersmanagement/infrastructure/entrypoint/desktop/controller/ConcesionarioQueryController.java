package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.ModeloExtraInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.RendimientoVendedorInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.ServicioOficialInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.VehiculoDisponibleInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.VentaConcesionarioInfo;
import com.jcaa.usersmanagement.application.service.ConcesionarioQueryService;

public final class ConcesionarioQueryController {
    private final ConcesionarioQueryService queryService;

  public ConcesionarioQueryController(final ConcesionarioQueryService queryService) {
    this.queryService = Objects.requireNonNull(queryService, "queryService must not be null");
  }

  public List<VehiculoDisponibleInfo> consultarVehiculosDisponiblesPorMarca(final String marca) {
    return queryService.consultarVehiculosDisponiblesPorMarca(marca);
  }

  public List<ModeloExtraInfo> consultarExtrasPorModelo(final String idModelo) {
    return queryService.consultarExtrasPorModelo(idModelo);
  }

  public List<VentaConcesionarioInfo> consultarVentasPorConcesionarioYFechas(
      final String idConcesionario, final LocalDate fechaInicio, final LocalDate fechaFin) {
    return queryService.consultarVentasPorConcesionarioYFechas(
        idConcesionario, fechaInicio, fechaFin);
  }

  public List<RendimientoVendedorInfo> consultarRendimientoVendedores(
      final String idConcesionario) {
    return queryService.consultarRendimientoVendedores(idConcesionario);
  }

  public List<ServicioOficialInfo> consultarServiciosOficiales(final String idConcesionario) {
    return queryService.consultarServiciosOficiales(idConcesionario);
  }
}
