package com.infinitygym.dao;

import com.infinitygym.util.ConexionBD;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * DAO dedicado a la persistencia y consulta de fotografías de perfil en la tabla 'persona'
 * mediante procedimientos almacenados aditivos (sql/03_foto_perfil.sql).
 * Incluye autoinstalación idempotente si la BD aún no tiene la columna o los SPs.
 */
public class PersonaFotoDAO {

    public record DatosFotoEmpleado(String numIdentidad, String rutaFoto) {}

    private static volatile boolean esquemaVerificado = false;
    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    /**
     * Garantiza de forma idempotente que la columna persona_foto y los 4 SPs de foto
     * existan en proyecto_gimnasio_bd sin alterar ningún SP previo.
     */
    public void asegurarEsquemaFoto() throws SQLException {
        if (esquemaVerificado) {
            return;
        }
        synchronized (PersonaFotoDAO.class) {
            if (esquemaVerificado) {
                return;
            }
            try (Connection conn = ConexionBD.getInstancia().getConexion();
                 Statement st = conn.createStatement()) {

                boolean existeColumna = false;
                try (ResultSet rs = st.executeQuery(
                        "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'persona' AND COLUMN_NAME = 'persona_foto'")) {
                    if (rs.next()) {
                        existeColumna = rs.getInt(1) > 0;
                    }
                }
                if (!existeColumna) {
                    st.execute("ALTER TABLE `persona` ADD COLUMN `persona_foto` VARCHAR(255) NULL DEFAULT NULL AFTER `persona_correo`");
                }

                int spCount = 0;
                try (ResultSet rs = st.executeQuery(
                        "SELECT COUNT(*) FROM information_schema.ROUTINES " +
                        "WHERE ROUTINE_SCHEMA = DATABASE() AND ROUTINE_TYPE = 'PROCEDURE' " +
                        "AND ROUTINE_NAME IN ('sp_persona_actualizar_foto','sp_persona_obtener_foto','sp_empleado_obtener_foto','sp_persona_listar_fotos')")) {
                    if (rs.next()) {
                        spCount = rs.getInt(1);
                    }
                }

                if (spCount < 4) {
                    st.execute("DROP PROCEDURE IF EXISTS `sp_persona_actualizar_foto`");
                    st.execute("""
                            CREATE PROCEDURE `sp_persona_actualizar_foto`(
                                IN p_num_identidad VARCHAR(15),
                                IN p_foto_path VARCHAR(255)
                            )
                            BEGIN
                                UPDATE persona
                                SET persona_foto = NULLIF(TRIM(p_foto_path), '')
                                WHERE num_identidad = TRIM(p_num_identidad);
                            END
                            """);

                    st.execute("DROP PROCEDURE IF EXISTS `sp_persona_obtener_foto`");
                    st.execute("""
                            CREATE PROCEDURE `sp_persona_obtener_foto`(
                                IN p_num_identidad VARCHAR(15)
                            )
                            BEGIN
                                SELECT num_identidad, persona_foto
                                FROM persona
                                WHERE num_identidad = TRIM(p_num_identidad)
                                LIMIT 1;
                            END
                            """);

                    st.execute("DROP PROCEDURE IF EXISTS `sp_empleado_obtener_foto`");
                    st.execute("""
                            CREATE PROCEDURE `sp_empleado_obtener_foto`(
                                IN p_id_empleado INT
                            )
                            BEGIN
                                SELECT e.num_identidad, p.persona_foto
                                FROM empleado e
                                INNER JOIN persona p ON e.num_identidad = p.num_identidad
                                WHERE e.id_empleado = p_id_empleado
                                LIMIT 1;
                            END
                            """);

                    st.execute("DROP PROCEDURE IF EXISTS `sp_persona_listar_fotos`");
                    st.execute("""
                            CREATE PROCEDURE `sp_persona_listar_fotos`()
                            BEGIN
                                SELECT num_identidad, persona_foto
                                FROM persona
                                WHERE persona_foto IS NOT NULL
                                  AND TRIM(persona_foto) <> '';
                            END
                            """);
                }

                esquemaVerificado = true;
            }
        }
    }

    /**
     * Actualiza o limpia (si rutaFoto es null/vacío) la foto de una persona por su número de identidad.
     */
    public void actualizarFoto(String numIdentidad, String rutaFoto) throws SQLException {
        if (numIdentidad == null || numIdentidad.isBlank()) {
            throw new SQLException("No se puede actualizar la foto sin número de identidad.");
        }
        asegurarEsquemaFoto();
        String sql = "{CALL sp_persona_actualizar_foto(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, numIdentidad.trim());
            if (rutaFoto != null && !rutaFoto.isBlank()) {
                cs.setString(2, rutaFoto.trim());
            } else {
                cs.setNull(2, Types.VARCHAR);
            }
            cs.execute();
            bitacoraDAO.registrar("persona", "UPDATE_FOTO",
                    (rutaFoto != null && !rutaFoto.isBlank() ? "Foto actualizada" : "Foto eliminada")
                            + " para identidad " + numIdentidad.trim());
        } catch (SQLException e) {
            if (esProcedimientoFaltante(e)) {
                esquemaVerificado = false;
                throw new SQLException(
                        "Faltan los procedimientos de foto de perfil en MySQL. Ejecuta sql/03_foto_perfil.sql en proyecto_gimnasio_bd.",
                        e);
            }
            throw e;
        }
    }

    /**
     * Obtiene la ruta de foto de una persona por número de identidad.
     */
    public Optional<String> obtenerFoto(String numIdentidad) {
        if (numIdentidad == null || numIdentidad.isBlank()) {
            return Optional.empty();
        }
        String sql = "{CALL sp_persona_obtener_foto(?)}";
        try {
            asegurarEsquemaFoto();
            try (Connection conn = ConexionBD.getInstancia().getConexion();
                 CallableStatement cs = conn.prepareCall(sql)) {
                cs.setString(1, numIdentidad.trim());
                try (ResultSet rs = cs.executeQuery()) {
                    if (rs.next()) {
                        String foto = rs.getString("persona_foto");
                        if (foto != null && !foto.isBlank()) {
                            return Optional.of(foto.trim());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            registrarAdvertenciaMigracionSiAplica("sp_persona_obtener_foto", e);
        }
        return Optional.empty();
    }

    /**
     * Obtiene identidad y ruta de foto a partir de id_empleado (usado en Login y TopBar).
     */
    public Optional<DatosFotoEmpleado> obtenerDatosFotoEmpleado(int idEmpleado) {
        String sql = "{CALL sp_empleado_obtener_foto(?)}";
        try {
            asegurarEsquemaFoto();
            try (Connection conn = ConexionBD.getInstancia().getConexion();
                 CallableStatement cs = conn.prepareCall(sql)) {
                cs.setInt(1, idEmpleado);
                try (ResultSet rs = cs.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(new DatosFotoEmpleado(
                                rs.getString("num_identidad"),
                                rs.getString("persona_foto")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            registrarAdvertenciaMigracionSiAplica("sp_empleado_obtener_foto", e);
        }
        return Optional.empty();
    }

    /**
     * Devuelve un mapa num_identidad -> persona_foto en una sola consulta para enriquecer listados.
     */
    public Map<String, String> listarMapaFotos() {
        Map<String, String> mapa = new HashMap<>();
        String sql = "{CALL sp_persona_listar_fotos()}";
        try {
            asegurarEsquemaFoto();
            try (Connection conn = ConexionBD.getInstancia().getConexion();
                 CallableStatement cs = conn.prepareCall(sql);
                 ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("num_identidad");
                    String foto = rs.getString("persona_foto");
                    if (id != null && foto != null && !foto.isBlank()) {
                        mapa.put(id.trim(), foto.trim());
                    }
                }
            }
        } catch (SQLException e) {
            registrarAdvertenciaMigracionSiAplica("sp_persona_listar_fotos", e);
        }
        return mapa;
    }

    private boolean esProcedimientoFaltante(SQLException e) {
        int code = e.getErrorCode();
        String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
        return code == 1305 || msg.contains("does not exist") || msg.contains("no existe");
    }

    private void registrarAdvertenciaMigracionSiAplica(String sp, SQLException e) {
        if (esProcedimientoFaltante(e)) {
            System.err.println("[Aviso FotoPerfil] Procedimiento " + sp
                    + " no encontrado. Ejecuta sql/03_foto_perfil.sql para habilitar fotos de perfil.");
        } else {
            System.err.println("[Aviso FotoPerfil] Error consultando " + sp + ": " + e.getMessage());
        }
    }
}
