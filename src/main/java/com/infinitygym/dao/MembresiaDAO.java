package com.infinitygym.dao;

import com.infinitygym.model.PagoMembresia;
import com.infinitygym.model.PlanMembresia;
import com.infinitygym.util.ConexionBD;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MembresiaDAO {

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    public List<PlanMembresia> listarPlanes(String filtro, boolean incluirInactivos) throws SQLException {
        List<PlanMembresia> lista = new ArrayList<>();
        String sql = "{CALL sp_plan_membresia_listar(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, filtro != null ? filtro : "");
            cs.setInt(2, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    PlanMembresia pm = new PlanMembresia();
                    pm.setIdMembresia(rs.getInt("id_membresia"));
                    pm.setIdTipoMembresia(rs.getInt("id_tipo_membresia"));
                    pm.setTipoMembresiaDesc(rs.getString("tipo_membresia_desc"));
                    pm.setPrecio(rs.getBigDecimal("tipo_membresia_precio"));
                    pm.setDescuento(rs.getBigDecimal("tipo_membresia_descuento"));
                    Date fi = rs.getDate("membresia_fecha_inicio");
                    Date ff = rs.getDate("membresia_fecha_fin");
                    if (fi != null) pm.setFechaInicio(fi.toLocalDate());
                    if (ff != null) pm.setFechaFin(ff.toLocalDate());
                    pm.setIdSocio(rs.getInt("id_socio"));
                    pm.setNumIdentidad(rs.getString("num_identidad"));
                    pm.setNombreSocio(rs.getString("nombre_socio"));
                    pm.setEstado(rs.getInt("estado"));
                    pm.setDiasRestantes(rs.getInt("dias_restantes"));
                    pm.setPagada(rs.getInt("pagada") == 1);
                    lista.add(pm);
                }
            }
        }
        return lista;
    }

    public int insertarPlan(int idTipoMembresia, LocalDate fechaInicio, LocalDate fechaFin, int idSocio) throws SQLException {
        String sql = "{CALL sp_plan_membresia_insertar(?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idTipoMembresia);
            cs.setDate(2, Date.valueOf(fechaInicio));
            if (fechaFin != null) {
                cs.setDate(3, Date.valueOf(fechaFin));
            } else {
                cs.setNull(3, Types.DATE);
            }
            cs.setInt(4, idSocio);
            cs.registerOutParameter(5, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(5);
            bitacoraDAO.registrar("plan_membresia", "INSERT", "Plan membresía #" + id + " asignado a socio #" + idSocio);
            return id;
        }
    }

    public void actualizarPlan(int idMembresia, int idTipoMembresia, LocalDate fechaInicio, LocalDate fechaFin, int idSocio) throws SQLException {
        String sql = "{CALL sp_plan_membresia_actualizar(?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idMembresia);
            cs.setInt(2, idTipoMembresia);
            cs.setDate(3, Date.valueOf(fechaInicio));
            cs.setDate(4, Date.valueOf(fechaFin));
            cs.setInt(5, idSocio);
            cs.execute();
            bitacoraDAO.registrar("plan_membresia", "UPDATE", "Actualizado plan membresía #" + idMembresia);
        }
    }

    public void renovarPlan(int idMembresia, int idTipoMembresia) throws SQLException {
        String sql = "{CALL sp_plan_membresia_renovar(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idMembresia);
            cs.setInt(2, idTipoMembresia);
            cs.execute();
            bitacoraDAO.registrar("plan_membresia", "RENOVAR",
                    "Renovado plan membresía #" + idMembresia + " con tipo #" + idTipoMembresia);
        }
    }

    public void cambiarEstadoPlan(int idMembresia, boolean activar) throws SQLException {
        String sql = "{CALL sp_plan_membresia_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idMembresia);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("plan_membresia", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    "Cambio estado plan_membresia #" + idMembresia + " -> " + (activar ? 1 : 0));
        }
    }

    // ==================== PAGOS DE MEMBRESÍA ====================

    public List<PagoMembresia> listarPagos(String filtro, boolean incluirInactivos) throws SQLException {
        List<PagoMembresia> lista = new ArrayList<>();
        String sql = "{CALL sp_pago_membresia_listar(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, filtro != null ? filtro : "");
            cs.setInt(2, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    PagoMembresia pg = new PagoMembresia();
                    pg.setIdPagoMembresia(rs.getInt("id_pago_membresia"));
                    pg.setMonto(rs.getBigDecimal("pago_membresia_monto"));
                    Timestamp ts = rs.getTimestamp("pago_membresia_fecha_pago");
                    if (ts != null) pg.setFechaPago(ts.toLocalDateTime());
                    pg.setPeriodoPago(rs.getInt("pago_membresia_periodo_pago"));
                    pg.setIdMetodoPago(rs.getInt("id_metodo_pago"));
                    pg.setMetodoPagoDesc(rs.getString("metodo_pago_desc"));
                    pg.setIdMembresia(rs.getInt("id_membresia"));
                    pg.setTipoMembresiaDesc(rs.getString("tipo_membresia_desc"));
                    pg.setNombreSocio(rs.getString("nombre_socio"));
                    pg.setEstado(rs.getInt("estado"));
                    lista.add(pg);
                }
            }
        }
        return lista;
    }

    public int insertarPago(BigDecimal monto, int periodoPago, int idMetodoPago, int idMembresia) throws SQLException {
        String sql = "{CALL sp_pago_membresia_insertar(?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setBigDecimal(1, monto);
            cs.setInt(2, periodoPago);
            cs.setInt(3, idMetodoPago);
            cs.setInt(4, idMembresia);
            cs.registerOutParameter(5, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(5);
            bitacoraDAO.registrar("pago_membresia", "INSERT", "Pago #" + id + " por $" + monto + " (Membresía #" + idMembresia + ")");
            return id;
        }
    }

    public void cambiarEstadoPago(int idPago, boolean activar) throws SQLException {
        String sql = "{CALL sp_pago_membresia_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idPago);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("pago_membresia", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    "Cambio estado pago_membresia #" + idPago + " -> " + (activar ? 1 : 0));
        }
    }
}
