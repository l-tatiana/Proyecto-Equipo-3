package com.infinitygym.dao;

import com.infinitygym.model.HorarioClase;
import com.infinitygym.model.InscripcionClase;
import com.infinitygym.util.ConexionBD;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ClaseHorarioDAO {

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    public List<HorarioClase> listarHorarios(boolean incluirInactivos) throws SQLException {
        List<HorarioClase> lista = new ArrayList<>();
        String sql = "{CALL sp_horario_clase_listar(?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    HorarioClase hc = new HorarioClase();
                    hc.setIdHorarioClase(rs.getInt("id_horario_clase"));
                    hc.setDiaSemana(rs.getString("horario_clase_dia_semana"));
                    Time hi = rs.getTime("horario_clase_hora_inicio");
                    Time hf = rs.getTime("horario_clase_hora_fin");
                    if (hi != null) hc.setHoraInicio(hi.toLocalTime());
                    if (hf != null) hc.setHoraFin(hf.toLocalTime());
                    hc.setCupoMaximo(rs.getInt("horario_clase_cupo_maximo"));
                    hc.setIdEntrenador(rs.getInt("id_entrenador"));
                    hc.setNombreEntrenador(rs.getString("nombre_entrenador"));
                    hc.setIdClase(rs.getInt("id_clase"));
                    hc.setClaseNombre(rs.getString("clase_nombre"));
                    hc.setInscritosActuales(rs.getInt("inscritos_actuales"));
                    hc.setEstado(rs.getInt("estado"));
                    lista.add(hc);
                }
            }
        }
        return lista;
    }

    public int insertarHorario(HorarioClase hc) throws SQLException {
        String sql = "{CALL sp_horario_clase_insertar(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, hc.getDiaSemana());
            cs.setTime(2, Time.valueOf(hc.getHoraInicio()));
            cs.setTime(3, Time.valueOf(hc.getHoraFin()));
            cs.setInt(4, hc.getCupoMaximo());
            cs.setInt(5, hc.getIdEntrenador());
            cs.setInt(6, hc.getIdClase());
            cs.registerOutParameter(7, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(7);
            bitacoraDAO.registrar("horario_clase", "INSERT", "Horario #" + id + " creado (" + hc.getDiaSemana() + ")");
            return id;
        }
    }

    public void actualizarHorario(HorarioClase hc) throws SQLException {
        String sql = "{CALL sp_horario_clase_actualizar(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, hc.getIdHorarioClase());
            cs.setString(2, hc.getDiaSemana());
            cs.setTime(3, Time.valueOf(hc.getHoraInicio()));
            cs.setTime(4, Time.valueOf(hc.getHoraFin()));
            cs.setInt(5, hc.getCupoMaximo());
            cs.setInt(6, hc.getIdEntrenador());
            cs.setInt(7, hc.getIdClase());
            cs.execute();
            bitacoraDAO.registrar("horario_clase", "UPDATE", "Horario #" + hc.getIdHorarioClase() + " actualizado");
        }
    }

    public void cambiarEstadoHorario(int idHorario, boolean activar) throws SQLException {
        String sql = "{CALL sp_horario_clase_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idHorario);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("horario_clase", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    "Cambio estado horario_clase #" + idHorario + " -> " + (activar ? 1 : 0));
        }
    }

    public List<InscripcionClase> listarInscripciones(boolean incluirInactivos) throws SQLException {
        List<InscripcionClase> lista = new ArrayList<>();
        String sql = "{CALL sp_inscripcion_clase_listar(?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    InscripcionClase ic = new InscripcionClase();
                    ic.setIdInscripcionClase(rs.getInt("id_inscripcion_clase"));
                    Date d = rs.getDate("inscripcion_clase_fecha_inscripcion");
                    if (d != null) ic.setFechaInscripcion(d.toLocalDate());
                    ic.setIdHorarioClase(rs.getInt("id_horario_clase"));
                    ic.setHorarioDesc(rs.getString("horario_desc"));
                    ic.setIdSocio(rs.getInt("id_socio"));
                    ic.setNombreSocio(rs.getString("nombre_socio"));
                    ic.setEstado(rs.getInt("estado"));
                    lista.add(ic);
                }
            }
        }
        return lista;
    }

    public int insertarInscripcion(int idHorario, int idSocio) throws SQLException {
        String sql = "{CALL sp_inscripcion_clase_insertar(?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idHorario);
            cs.setInt(2, idSocio);
            cs.registerOutParameter(3, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(3);
            bitacoraDAO.registrar("inscripcion_clase", "INSERT", "Inscripción #" + id + " socio #" + idSocio + " en horario #" + idHorario);
            return id;
        }
    }

    public void cambiarEstadoInscripcion(int idInscripcion, boolean activar) throws SQLException {
        String sql = "{CALL sp_inscripcion_clase_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idInscripcion);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("inscripcion_clase", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    "Cambio estado inscripcion_clase #" + idInscripcion + " -> " + (activar ? 1 : 0));
        }
    }
}
