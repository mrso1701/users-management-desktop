package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.ConcesionarioQueryRepositoryPort;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ConcesionarioQueryRepositoryMySQL implements ConcesionarioQueryRepositoryPort {

    @FunctionalInterface
    interface ConnectionSupplier {
        Connection get() throws SQLException;
    }

    private static final String SQL_VEHICULOS_DISPONIBLES_POR_MARCA = """
            SELECT v.numero_bastidor, m.marca, m.nombre_modelo, m.precio_base, v.ubicacion_actual, v.estado
            FROM vehiculos v
            INNER JOIN modelos m ON v.id_modelo = m.id_modelo
            WHERE v.estado = 'DISPONIBLE' AND UPPER(m.marca) = UPPER(?)
            ORDER BY m.precio_base ASC
            """;

    private static final String SQL_EXTRAS_POR_MODELO = """
            SELECT m.id_modelo, m.marca, m.nombre_modelo, e.nombre_extra, e.precio_extra, me.es_estandar
            FROM modelos m
            INNER JOIN modelo_extra me ON m.id_modelo = me.id_modelo
            INNER JOIN extras e ON me.id_extra = e.id_extra
            WHERE m.id_modelo = ?
            ORDER BY me.es_estandar DESC, e.nombre_extra ASC
            """;

    private static final String SQL_VENTAS_POR_CONCESIONARIO_Y_FECHAS = """
            SELECT vt.id_venta, vt.numero_bastidor, m.marca, m.nombre_modelo,
                   vd.nombre_completo AS vendedor, vt.nif_cliente, vt.precio_final,
                   vt.metodo_pago, vt.fecha_entrega, vt.origen
            FROM ventas vt
            INNER JOIN vendedores vd ON vt.nif_vendedor = vd.nif_vendedor
            INNER JOIN vehiculos vh ON vt.numero_bastidor = vh.numero_bastidor
            INNER JOIN modelos m ON vh.id_modelo = m.id_modelo
            WHERE vd.id_concesionario = ?
              AND vt.fecha_entrega BETWEEN ? AND ?
            ORDER BY vt.fecha_entrega DESC
            """;

    private static final String SQL_RENDIMIENTO_VENDEDORES = """
            SELECT vd.nif_vendedor, vd.nombre_completo, c.nombre_concesionario,
                   COUNT(vt.id_venta) AS total_ventas,
                   COALESCE(SUM(vt.precio_final), 0.00) AS ingresos_totales
            FROM vendedores vd
            INNER JOIN concesionarios c ON vd.id_concesionario = c.id_concesionario
            LEFT JOIN ventas vt ON vd.nif_vendedor = vt.nif_vendedor
            WHERE c.id_concesionario = ?
            GROUP BY vd.nif_vendedor, vd.nombre_completo, c.nombre_concesionario
            ORDER BY ingresos_totales DESC
            """;

    private static final String SQL_SERVICIOS_OFICIALES = """
            SELECT so.nif_servicio, so.nombre_tienda, so.direccion AS direccion_servicio,
                   c.nombre_concesionario
            FROM servicios_oficiales so
            INNER JOIN concesionarios c ON so.id_concesionario = c.id_concesionario
            WHERE c.id_concesionario = ?
            ORDER BY so.nombre_tienda ASC
            """;

    private final ConnectionSupplier connectionSupplier;

    public ConcesionarioQueryRepositoryMySQL(final DatabaseConfig config) {
        Objects.requireNonNull(config, "config must not be null");
        this.connectionSupplier = () -> DatabaseConnectionFactory.createConnection(config);
    }

    // Package-private: constructor para pruebas unitarias con conexiones simuladas
    ConcesionarioQueryRepositoryMySQL(final ConnectionSupplier connectionSupplier) {
        this.connectionSupplier = Objects.requireNonNull(connectionSupplier, "connectionSupplier must not be null");
    }

    @Override
    public List<VehiculoDisponibleInfo> findVehiculosDisponiblesByMarca(final String marca) {
        final List<VehiculoDisponibleInfo> resultados = new ArrayList<>();
        try (Connection conn = connectionSupplier.get();
                PreparedStatement stmt = conn.prepareStatement(SQL_VEHICULOS_DISPONIBLES_POR_MARCA)) {
            stmt.setString(1, marca);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultados.add(
                            new VehiculoDisponibleInfo(
                                    rs.getString("numero_bastidor"),
                                    rs.getString("marca"),
                                    rs.getString("nombre_modelo"),
                                    rs.getBigDecimal("precio_base"),
                                    rs.getString("ubicacion_actual"),
                                    rs.getString("estado")));
                }
            }
            return resultados;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Error ejecutando consulta 1 (vehículos por marca)", ex);
        }
    }

    @Override
    public List<ModeloExtraInfo> findExtrasByModelo(final String idModelo) {
        final List<ModeloExtraInfo> resultados = new ArrayList<>();
        try (Connection conn = connectionSupplier.get();
                PreparedStatement stmt = conn.prepareStatement(SQL_EXTRAS_POR_MODELO)) {
            stmt.setString(1, idModelo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultados.add(
                            new ModeloExtraInfo(
                                    rs.getString("id_modelo"),
                                    rs.getString("marca"),
                                    rs.getString("nombre_modelo"),
                                    rs.getString("nombre_extra"),
                                    rs.getBigDecimal("precio_extra"),
                                    rs.getBoolean("es_estandar")));
                }
            }
            return resultados;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Error ejecutando consulta 2 (extras por modelo)", ex);
        }
    }

    @Override
    public List<VentaConcesionarioInfo> findVentasByConcesionarioAndFechas(
            final String idConcesionario, final LocalDate fechaInicio, final LocalDate fechaFin) {
        final List<VentaConcesionarioInfo> resultados = new ArrayList<>();
        try (Connection conn = connectionSupplier.get();
                PreparedStatement stmt = conn.prepareStatement(SQL_VENTAS_POR_CONCESIONARIO_Y_FECHAS)) {
            stmt.setString(1, idConcesionario);
            stmt.setDate(2, Date.valueOf(fechaInicio));
            stmt.setDate(3, Date.valueOf(fechaFin));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    final Date fechaEntrega = rs.getDate("fecha_entrega");
                    resultados.add(
                            new VentaConcesionarioInfo(
                                    rs.getString("id_venta"),
                                    rs.getString("numero_bastidor"),
                                    rs.getString("marca"),
                                    rs.getString("nombre_modelo"),
                                    rs.getString("vendedor"),
                                    rs.getString("nif_cliente"),
                                    rs.getBigDecimal("precio_final"),
                                    rs.getString("metodo_pago"),
                                    fechaEntrega != null ? fechaEntrega.toLocalDate() : null,
                                    rs.getString("origen")));
                }
            }
            return resultados;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Error ejecutando consulta 3 (ventas por concesionario)", ex);
        }
    }

    @Override
    public List<RendimientoVendedorInfo> findRendimientoVendedoresByConcesionario(
            final String idConcesionario) {
        final List<RendimientoVendedorInfo> resultados = new ArrayList<>();
        try (Connection conn = connectionSupplier.get();
                PreparedStatement stmt = conn.prepareStatement(SQL_RENDIMIENTO_VENDEDORES)) {
            stmt.setString(1, idConcesionario);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultados.add(
                            new RendimientoVendedorInfo(
                                    rs.getString("nif_vendedor"),
                                    rs.getString("nombre_completo"),
                                    rs.getString("nombre_concesionario"),
                                    rs.getInt("total_ventas"),
                                    rs.getBigDecimal("ingresos_totales")));
                }
            }
            return resultados;
        } catch (final SQLException ex) {
            throw new IllegalStateException(
                    "Error ejecutando consulta 4 (rendimiento de vendedores)", ex);
        }
    }

    @Override
    public List<ServicioOficialInfo> findServiciosOficialesByConcesionario(
            final String idConcesionario) {
        final List<ServicioOficialInfo> resultados = new ArrayList<>();
        try (Connection conn = connectionSupplier.get();
                PreparedStatement stmt = conn.prepareStatement(SQL_SERVICIOS_OFICIALES)) {
            stmt.setString(1, idConcesionario);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultados.add(
                            new ServicioOficialInfo(
                                    rs.getString("nif_servicio"),
                                    rs.getString("nombre_tienda"),
                                    rs.getString("direccion_servicio"),
                                    rs.getString("nombre_concesionario")));
                }
            }
            return resultados;
        } catch (final SQLException ex) {
            throw new IllegalStateException("Error ejecutando consulta 5 (servicios oficiales)", ex);
        }
    }
}