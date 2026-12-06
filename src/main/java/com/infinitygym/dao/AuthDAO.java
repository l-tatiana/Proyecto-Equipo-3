package com.infinitygym.dao;

import com.infinitygym.model.UsuarioSesion;
import com.infinitygym.util.ConexionBD;
import com.infinitygym.util.PasswordUtil;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class AuthDAO {

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();
    private final PersonaFotoDAO personaFotoDAO = new PersonaFotoDAO();

    public Optional<UsuarioSesion> autenticar(String usuarioNombre, String passwordPlano) throws SQLException {
        String sql = "{CALL sp_usuario_autenticar(?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, usuarioNombre.trim());
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    String hashAlmacenado = rs.getString("usuario_contrasena");
                    if (PasswordUtil.verifyPassword(passwordPlano, hashAlmacenado)) {
                        UsuarioSesion sesion = new UsuarioSesion();
                        sesion.setIdUsuario(rs.getInt("id_usuario"));
                        sesion.setUsuarioNombre(rs.getString("usuario_nombre"));
                        sesion.setIdEmpleado(rs.getInt("id_empleado"));
                        sesion.setIdRol(rs.getInt("id_rol"));
                        sesion.setRolDesc(rs.getString("rol_desc"));
                        sesion.setNombreCompleto(rs.getString("nombre_completo"));
                        sesion.setCorreo(rs.getString("persona_correo"));

                        personaFotoDAO.obtenerDatosFotoEmpleado(sesion.getIdEmpleado()).ifPresent(datos -> {
                            sesion.setNumIdentidad(datos.numIdentidad());
                            sesion.setRutaFoto(datos.rutaFoto());
                        });

                        bitacoraDAO.registrar("usuario", "LOGIN",
                                "Inicio de sesión exitoso de " + sesion.getUsuarioNombre(),
                                sesion.getIdUsuario());
                        return Optional.of(sesion);
                    }
                }
            }
        }
        return Optional.empty();
    }
}
