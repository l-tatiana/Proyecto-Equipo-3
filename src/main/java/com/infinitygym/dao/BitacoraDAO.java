package com.infinitygym.dao;

import com.infinitygym.model.BitacoraAuditoria;
import com.infinitygym.util.ConexionBD;
import com.infinitygym.util.SessionManager;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class BitacoraDAO {

    public void registrar(String tabla, String accion, String descripcion) {
        int idUsuario = SessionManager.getInstancia().getIdUsuarioActual();
        registrar(tabla, accion, descripcion, idUsuario);
    }

    public void registrar(String tabla, String accion, String descripcion, int idUsuario) {
        String sql = "{CALL sp_bitacora_registrar(?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, tabla);
            cs.setString(2, accion);
            cs.setString(3, descripcion);
            cs.setInt(4, idUsuario);
            cs.execute();
        } catch (SQLException e) {
            System.err.println("Aviso: no se pudo registrar en bitácora: " + e.getMessage());
        }
    }

    public List<BitacoraAuditoria> listar(String filtro, int limite) throws SQLException {
        List<BitacoraAuditoria> lista = new ArrayList<>();
        String sql = "{CALL sp_bitacora_listar(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, filtro != null ? filtro : "");
            cs.setInt(2, limite);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    BitacoraAuditoria b = new BitacoraAuditoria();
                    b.setIdBitacora(rs.getInt("id_bitacora_auditoria"));
                    b.setTablaAfectada(rs.getString("bitacora_auditoria_tabla_afectada"));
                    b.setAccion(rs.getString("bitacora_auditoria_accion"));
                    b.setDescripcion(rs.getString("bitacora_auditoria_descripcion"));
                    Timestamp ts = rs.getTimestamp("bitacora_auditoria_fecha_hora");
                    if (ts != null) b.setFechaHora(ts.toLocalDateTime());
                    b.setIdUsuario(rs.getInt("id_usuario"));
                    b.setUsuarioNombre(rs.getString("usuario_nombre"));
                    b.setEmpleadoNombre(rs.getString("empleado_nombre"));
                    lista.add(b);
                }
            }
        }
        return lista;
    }
}
