package com.infinitygym.dao;

import com.infinitygym.model.Socio;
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

public class SocioDAO {

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();
    private final PersonaFotoDAO personaFotoDAO = new PersonaFotoDAO();

    public List<Socio> listar(String filtro, boolean incluirInactivos) throws SQLException {
        List<Socio> lista = new ArrayList<>();
        Map<String, String> mapaFotos = personaFotoDAO.listarMapaFotos();
        String sql = "{CALL sp_socio_listar(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, filtro != null ? filtro : "");
            cs.setInt(2, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Socio s = new Socio();
                    s.setIdSocio(rs.getInt("id_socio"));
                    Timestamp reg = rs.getTimestamp("socio_fecha_registro");
                    if (reg != null) s.setFechaRegistro(reg.toLocalDateTime());
                    s.setEstado(rs.getInt("estado"));
                    s.setNumIdentidad(rs.getString("num_identidad"));
                    s.setNombres(rs.getString("persona_nombres"));
                    s.setApellidos(rs.getString("persona_apellidos"));
                    Date fn = rs.getDate("persona_fecha_nacimiento");
                    if (fn != null) s.setFechaNacimiento(fn.toLocalDate());
                    s.setTelefono(rs.getString("persona_telefono"));
                    s.setCorreo(rs.getString("persona_correo"));
                    s.setIdSexo(rs.getInt("id_sexo"));
                    s.setSexoDesc(rs.getString("sexo_desc"));
                    int idHist = rs.getInt("id_historial");
                    if (!rs.wasNull()) s.setIdHistorial(idHist);
                    s.setTipoSangre(rs.getString("historial_tipo_sangre"));
                    s.setAlergias(rs.getString("historial_alergias"));
                    s.setLesiones(rs.getString("historial_lesiones"));
                    if (s.getNumIdentidad() != null) {
                        s.setRutaFoto(mapaFotos.get(s.getNumIdentidad().trim()));
                    }
                    lista.add(s);
                }
            }
        }
        return lista;
    }

    public int insertar(Socio s) throws SQLException {
        String sql = "{CALL sp_socio_insertar(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, s.getNumIdentidad());
            cs.setString(2, s.getNombres());
            cs.setString(3, s.getApellidos());
            if (s.getFechaNacimiento() != null) {
                cs.setDate(4, Date.valueOf(s.getFechaNacimiento()));
            } else {
                cs.setNull(4, Types.DATE);
            }
            cs.setString(5, s.getTelefono());
            cs.setString(6, s.getCorreo());
            cs.setInt(7, s.getIdSexo());
            cs.setString(8, s.getTipoSangre());
            cs.setString(9, s.getAlergias());
            cs.setString(10, s.getLesiones());
            cs.registerOutParameter(11, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(11);
            if (s.getRutaFoto() != null && !s.getRutaFoto().isBlank()) {
                personaFotoDAO.actualizarFoto(s.getNumIdentidad(), s.getRutaFoto());
            }
            bitacoraDAO.registrar("socio", "INSERT", "Nuevo socio #" + id + ": " + s.getNombreCompleto());
            return id;
        }
    }

    public void actualizar(Socio s) throws SQLException {
        String sql = "{CALL sp_socio_actualizar(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, s.getIdSocio());
            cs.setString(2, s.getNumIdentidad());
            cs.setString(3, s.getNombres());
            cs.setString(4, s.getApellidos());
            if (s.getFechaNacimiento() != null) {
                cs.setDate(5, Date.valueOf(s.getFechaNacimiento()));
            } else {
                cs.setNull(5, Types.DATE);
            }
            cs.setString(6, s.getTelefono());
            cs.setString(7, s.getCorreo());
            cs.setInt(8, s.getIdSexo());
            cs.setString(9, s.getTipoSangre());
            cs.setString(10, s.getAlergias());
            cs.setString(11, s.getLesiones());
            cs.execute();
            if (s.getRutaFoto() != null && !s.getRutaFoto().isBlank()) {
                personaFotoDAO.actualizarFoto(s.getNumIdentidad(), s.getRutaFoto());
            }
            bitacoraDAO.registrar("socio", "UPDATE", "Actualizado socio #" + s.getIdSocio() + ": " + s.getNombreCompleto());
        }
    }

    public void actualizarFoto(String numIdentidad, String rutaFoto) throws SQLException {
        personaFotoDAO.actualizarFoto(numIdentidad, rutaFoto);
    }

    public void cambiarEstado(int idSocio, boolean activar) throws SQLException {
        String sql = "{CALL sp_socio_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idSocio);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("socio", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    (activar ? "Reactivado" : "Eliminado lógicamente") + " socio #" + idSocio);
        }
    }
}
