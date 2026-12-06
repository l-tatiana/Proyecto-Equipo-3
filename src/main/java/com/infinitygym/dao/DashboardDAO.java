package com.infinitygym.dao;

import com.infinitygym.model.Acceso;
import com.infinitygym.model.DashboardResumen;
import com.infinitygym.util.ConexionBD;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardDAO {

    private final PersonaFotoDAO personaFotoDAO = new PersonaFotoDAO();

    public DashboardResumen obtenerKPIs() throws SQLException {
        DashboardResumen resumen = new DashboardResumen();
        String sql = "{CALL sp_dashboard_kpis()}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            if (rs.next()) {
                resumen.setMiembrosActivos(rs.getInt("miembros_activos"));
                resumen.setMiembrosTotal(rs.getInt("miembros_total"));
                resumen.setNuevosMesActual(rs.getInt("nuevos_mes_actual"));
                resumen.setNuevosMesAnterior(rs.getInt("nuevos_mes_anterior"));
                resumen.setIngresosMesActual(rs.getBigDecimal("ingresos_mes_actual"));
                resumen.setIngresosMesAnterior(rs.getBigDecimal("ingresos_mes_anterior"));
                resumen.setCheckinsHoy(rs.getInt("checkins_hoy"));
                resumen.setMembresiasExpirando(rs.getInt("membresias_expirando"));
                resumen.setMembresiasActivas(rs.getInt("membresias_activas"));
                resumen.setStockBajo(rs.getInt("stock_bajo"));
            }
        }
        return resumen;
    }

    public List<DashboardResumen.PuntoCrecimiento> obtenerCrecimientoMensual() throws SQLException {
        List<DashboardResumen.PuntoCrecimiento> puntos = new ArrayList<>();
        String sql = "{CALL sp_dashboard_crecimiento_mensual()}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                puntos.add(new DashboardResumen.PuntoCrecimiento(
                        rs.getString("mes_etiqueta"),
                        rs.getInt("nuevos_miembros"),
                        rs.getInt("pagos_membresias")
                ));
            }
        }
        return puntos;
    }

    public List<DashboardResumen.IngresoBarra> obtenerIngresosBarras() throws SQLException {
        List<DashboardResumen.IngresoBarra> barras = new ArrayList<>();
        String sql = "{CALL sp_dashboard_ingresos_barras()}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                barras.add(new DashboardResumen.IngresoBarra(
                        rs.getString("mes_etiqueta"),
                        rs.getDouble("ingresos_membresias"),
                        rs.getDouble("ingresos_ventas")
                ));
            }
        }
        return barras;
    }

    public List<Acceso> obtenerCheckinsRecientes(int limite) throws SQLException {
        List<Acceso> lista = new ArrayList<>();
        Map<String, String> mapaFotos = personaFotoDAO.listarMapaFotos();
        String sql = "{CALL sp_dashboard_checkins_recientes(?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, limite);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Acceso a = new Acceso();
                    a.setIdAcceso(rs.getInt("id_acceso"));
                    Timestamp ts = rs.getTimestamp("acceso_fecha_hora");
                    if (ts != null) a.setFechaHora(ts.toLocalDateTime());
                    a.setResultado(rs.getString("acceso_resultado"));
                    a.setMotivo(rs.getString("acceso_motivo"));
                    a.setIdSocio(rs.getInt("id_socio"));
                    a.setNumIdentidad(rs.getString("num_identidad"));
                    a.setNombreSocio(rs.getString("nombre_socio"));
                    a.setTipoMembresia(rs.getString("tipo_membresia"));
                    if (a.getNumIdentidad() != null) {
                        a.setFotoSocio(mapaFotos.get(a.getNumIdentidad().trim()));
                    }
                    lista.add(a);
                }
            }
        }
        return lista;
    }
}
