package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.ModeloExtraInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.RendimientoVendedorInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.ServicioOficialInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.VehiculoDisponibleInfo;
import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort.VentaConcesionarioInfo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConcesionarioQueryRepositoryMySQLTest {
    private Connection connection;
    private PreparedStatement preparedStatement;
    private ResultSet resultSet;
    private ConcesionarioQueryRepositoryMySQL repository;

    @BeforeEach
    void setUp() throws Exception {
        connection = mock(Connection.class);
        preparedStatement = mock(PreparedStatement.class);
        resultSet = mock(ResultSet.class);

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);

        repository = new ConcesionarioQueryRepositoryMySQL(() -> connection);
    }

    @Test
    void shouldReturnAvailableVehiclesByBrand() throws Exception {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("numero_bastidor")).thenReturn("1HGCM82633A123456");
        when(resultSet.getString("marca")).thenReturn("Toyota");
        when(resultSet.getString("nombre_modelo")).thenReturn("Corolla Cross");
        when(resultSet.getBigDecimal("precio_base")).thenReturn(new BigDecimal("125000000.00"));
        when(resultSet.getString("ubicacion_actual")).thenReturn("CONC-01");
        when(resultSet.getString("estado")).thenReturn("DISPONIBLE");

        final List<VehiculoDisponibleInfo> result = repository.findVehiculosDisponiblesByMarca("Toyota");

        verify(preparedStatement).setString(1, "Toyota");
        assertEquals(1, result.size());
        assertEquals("1HGCM82633A123456", result.get(0).numeroBastidor());
        assertEquals("Toyota", result.get(0).marca());
    }

    @Test
    void shouldReturnExtrasByModel() throws Exception {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("id_modelo")).thenReturn("MOD-01");
        when(resultSet.getString("marca")).thenReturn("Toyota");
        when(resultSet.getString("nombre_modelo")).thenReturn("Corolla Cross");
        when(resultSet.getString("nombre_extra")).thenReturn("Aire Acondicionado Dual");
        when(resultSet.getBigDecimal("precio_extra")).thenReturn(new BigDecimal("2500000.00"));
        when(resultSet.getBoolean("es_estandar")).thenReturn(true);

        final List<ModeloExtraInfo> result = repository.findExtrasByModelo("MOD-01");

        verify(preparedStatement).setString(1, "MOD-01");
        assertEquals(1, result.size());
        assertTrue(result.get(0).esEstandar());
    }

    @Test
    void shouldReturnSalesByDealershipAndDateRange() throws Exception {
        final LocalDate inicio = LocalDate.of(2026, 10, 1);
        final LocalDate fin = LocalDate.of(2026, 11, 30);

        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("id_venta")).thenReturn("VTA-001");
        when(resultSet.getString("numero_bastidor")).thenReturn("3VWFE21C04M000001");
        when(resultSet.getString("marca")).thenReturn("Mazda");
        when(resultSet.getString("nombre_modelo")).thenReturn("CX-30");
        when(resultSet.getString("vendedor")).thenReturn("Carlos Mendoza");
        when(resultSet.getString("nif_cliente")).thenReturn("73100200");
        when(resultSet.getBigDecimal("precio_final")).thenReturn(new BigDecimal("136800000.00"));
        when(resultSet.getString("metodo_pago")).thenReturn("FINANCIADO");
        when(resultSet.getDate("fecha_entrega")).thenReturn(Date.valueOf("2026-10-15"));
        when(resultSet.getString("origen")).thenReturn("CONCESIONARIO");

        final List<VentaConcesionarioInfo> result = repository.findVentasByConcesionarioAndFechas("CONC-01", inicio,
                fin);

        verify(preparedStatement).setString(1, "CONC-01");
        verify(preparedStatement).setDate(2, Date.valueOf(inicio));
        verify(preparedStatement).setDate(3, Date.valueOf(fin));
        assertEquals(1, result.size());
        assertEquals("VTA-001", result.get(0).idVenta());
    }

    @Test
    void shouldReturnSalespersonPerformanceByDealership() throws Exception {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("nif_vendedor")).thenReturn("1047400111");
        when(resultSet.getString("nombre_completo")).thenReturn("Carlos Mendoza");
        when(resultSet.getString("nombre_concesionario")).thenReturn("AutoCaribe Cartagena");
        when(resultSet.getInt("total_ventas")).thenReturn(1);
        when(resultSet.getBigDecimal("ingresos_totales")).thenReturn(new BigDecimal("136800000.00"));

        final List<RendimientoVendedorInfo> result = repository.findRendimientoVendedoresByConcesionario("CONC-01");

        verify(preparedStatement).setString(1, "CONC-01");
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).totalVentas());
    }

    @Test
    void shouldReturnOfficialServicesByDealership() throws Exception {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("nif_servicio")).thenReturn("SERV-01");
        when(resultSet.getString("nombre_tienda")).thenReturn("Taller Oficial Bocagrande");
        when(resultSet.getString("direccion_servicio")).thenReturn("Cra. 3 #8-15, Cartagena");
        when(resultSet.getString("nombre_concesionario")).thenReturn("AutoCaribe Cartagena");

        final List<ServicioOficialInfo> result = repository.findServiciosOficialesByConcesionario("CONC-01");

        verify(preparedStatement).setString(1, "CONC-01");
        assertEquals(1, result.size());
        assertEquals("SERV-01", result.get(0).nifServicio());
    }
}
