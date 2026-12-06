package com.infinitygym.dao;

import com.infinitygym.model.CatalogoItem;
import com.infinitygym.model.Empleado;
import com.infinitygym.util.ConexionBD;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PersonalDAO {

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();
    private final PersonaFotoDAO personaFotoDAO = new PersonaFotoDAO();

    public List<Empleado> listarEmpleados(String filtro, boolean incluirInactivos) throws SQLException {
        List<Empleado> lista = new ArrayList<>();
        Map<String, String> mapaFotos = personaFotoDAO.listarMapaFotos();
        String sql = "{CALL sp_empleado_listar(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, filtro != null ? filtro : "");
            cs.setInt(2, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Empleado e = new Empleado();
                    e.setIdEmpleado(rs.getInt("id_empleado"));
                    Timestamp fc = rs.getTimestamp("empleado_fecha_contratacion");
                    if (fc != null) e.setFechaContratacion(fc.toLocalDateTime());
                    e.setIdRol(rs.getInt("id_rol"));
                    e.setRolDesc(rs.getString("rol_desc"));
                    e.setNumIdentidad(rs.getString("num_identidad"));
                    e.setNombres(rs.getString("persona_nombres"));
                    e.setApellidos(rs.getString("persona_apellidos"));
                    Date fn = rs.getDate("persona_fecha_nacimiento");
                    if (fn != null) e.setFechaNacimiento(fn.toLocalDate());
                    e.setTelefono(rs.getString("persona_telefono"));
                    e.setCorreo(rs.getString("persona_correo"));
                    e.setIdSexo(rs.getInt("id_sexo"));
                    e.setSexoDesc(rs.getString("sexo_desc"));
                    int idEnt = rs.getInt("id_entrenador");
                    if (!rs.wasNull()) e.setIdEntrenador(idEnt);
                    e.setEspecialidad(rs.getString("entrenador_especialidad"));
                    int idUsu = rs.getInt("id_usuario");
                    if (!rs.wasNull()) e.setIdUsuario(idUsu);
                    e.setUsuarioNombre(rs.getString("usuario_nombre"));
                    e.setEstado(rs.getInt("estado"));
                    if (e.getNumIdentidad() != null) {
                        e.setRutaFoto(mapaFotos.get(e.getNumIdentidad().trim()));
                    }
                    lista.add(e);
                }
            }
        }
        return lista;
    }

    public int insertarEmpleado(Empleado e, String passwordHash) throws SQLException {
        String sql = "{CALL sp_empleado_insertar(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, e.getNumIdentidad());
            cs.setString(2, e.getNombres());
            cs.setString(3, e.getApellidos());
            if (e.getFechaNacimiento() != null) {
                cs.setDate(4, Date.valueOf(e.getFechaNacimiento()));
            } else {
                cs.setNull(4, Types.DATE);
            }
            cs.setString(5, e.getTelefono());
            cs.setString(6, e.getCorreo());
            cs.setInt(7, e.getIdSexo());
            cs.setInt(8, e.getIdRol());
            cs.setString(9, e.getEspecialidad());
            cs.setString(10, e.getUsuarioNombre());
            cs.setString(11, passwordHash);
            cs.registerOutParameter(12, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(12);
            if (e.getRutaFoto() != null && !e.getRutaFoto().isBlank()) {
                personaFotoDAO.actualizarFoto(e.getNumIdentidad(), e.getRutaFoto());
            }
            bitacoraDAO.registrar("empleado", "INSERT", "Nuevo empleado #" + id + ": " + e.getNombreCompleto());
            return id;
        }
    }

    public void actualizarEmpleado(Empleado e, String passwordHashOpcional) throws SQLException {
        String sql = "{CALL sp_empleado_actualizar(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, e.getIdEmpleado());
            cs.setString(2, e.getNumIdentidad());
            cs.setString(3, e.getNombres());
            cs.setString(4, e.getApellidos());
            if (e.getFechaNacimiento() != null) {
                cs.setDate(5, Date.valueOf(e.getFechaNacimiento()));
            } else {
                cs.setNull(5, Types.DATE);
            }
            cs.setString(6, e.getTelefono());
            cs.setString(7, e.getCorreo());
            cs.setInt(8, e.getIdSexo());
            cs.setInt(9, e.getIdRol());
            cs.setString(10, e.getEspecialidad());
            cs.setString(11, e.getUsuarioNombre());
            cs.setString(12, passwordHashOpcional);
            cs.execute();
            if (e.getRutaFoto() != null && !e.getRutaFoto().isBlank()) {
                personaFotoDAO.actualizarFoto(e.getNumIdentidad(), e.getRutaFoto());
            }
            bitacoraDAO.registrar("empleado", "UPDATE", "Actualizado empleado #" + e.getIdEmpleado() + ": " + e.getNombreCompleto());
        }
    }

    public void actualizarFoto(String numIdentidad, String rutaFoto) throws SQLException {
        personaFotoDAO.actualizarFoto(numIdentidad, rutaFoto);
    }

    public void cambiarEstadoEmpleado(int idEmpleado, boolean activar) throws SQLException {
        String sql = "{CALL sp_empleado_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idEmpleado);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("empleado", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    "Cambio estado empleado #" + idEmpleado + " -> " + (activar ? 1 : 0));
        }
    }

    public List<CatalogoItem> listarEntrenadoresActivos() throws SQLException {
        List<CatalogoItem> lista = new ArrayList<>();
        String sql = "{CALL sp_entrenador_listar_activos()}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                String label = rs.getString("nombre_entrenador") + " (" + rs.getString("entrenador_especialidad") + ")";
                lista.add(new CatalogoItem(rs.getInt("id_entrenador"), label, 1));
            }
        }
        return lista;
    }
}
