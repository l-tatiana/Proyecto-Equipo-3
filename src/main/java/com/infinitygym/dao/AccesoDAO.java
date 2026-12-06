package com.infinitygym.dao;

import com.infinitygym.model.Acceso;
import com.infinitygym.util.ConexionBD;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AccesoDAO {

    public record ResultadoAcceso(String resultado, String motivo) {}

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();
    private final PersonaFotoDAO personaFotoDAO = new PersonaFotoDAO();

    public ResultadoAcceso registrarAcceso(int idSocio, String motivoManual) throws SQLException {
        String sql = "{CALL sp_acceso_registrar(?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idSocio);
            cs.setString(2, motivoManual != null ? motivoManual : "");
            cs.registerOutParameter(3, Types.VARCHAR);
            cs.registerOutParameter(4, Types.VARCHAR);
            cs.execute();
            String res = cs.getString(3);
            String mot = cs.getString(4);
            bitacoraDAO.registrar("acceso", "CHECK_IN",
                    "Check-in socio #" + idSocio + " -> " + res + " (" + mot + ")");
            return new ResultadoAcceso(res, mot);
        }
    }

    public List<Acceso> listar(String filtro, int limite) throws SQLException {
        List<Acceso> lista = new ArrayList<>();
        Map<String, String> mapaFotos = personaFotoDAO.listarMapaFotos();
        String sql = "{CALL sp_acceso_listar(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, filtro != null ? filtro : "");
            cs.setInt(2, limite);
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
