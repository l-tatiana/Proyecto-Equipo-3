package com.infinitygym.dao;

import com.infinitygym.model.CatalogoItem;
import com.infinitygym.model.ClaseGimnasio;
import com.infinitygym.model.TipoMembresia;
import com.infinitygym.util.ConexionBD;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO centralizado para todos los catálogos del sistema usando exclusivamente Procedimientos Almacenados
 * y eliminado lógico (estado = 0 / reactivación estado = 1).
 */
public class CatalogoDAO {

    public enum TipoCatalogoSimple {
        SEXO("sexo", "sp_sexo_listar", "sp_sexo_insertar", "sp_sexo_actualizar", "sp_sexo_cambiar_estado", "id_sexo", "sexo_desc"),
        ROL("rol", "sp_rol_listar", "sp_rol_insertar", "sp_rol_actualizar", "sp_rol_cambiar_estado", "id_rol", "rol_desc"),
        METODO_PAGO("metodo_pago", "sp_metodo_pago_listar", "sp_metodo_pago_insertar", "sp_metodo_pago_actualizar", "sp_metodo_pago_cambiar_estado", "id_metodo_pago", "metodo_pago_desc"),
        CATEGORIA_PRODUCTO("categoria_producto", "sp_categoria_producto_listar", "sp_categoria_producto_insertar", "sp_categoria_producto_actualizar", "sp_categoria_producto_cambiar_estado", "id_categoria_producto", "categoria_producto_nombre");

        public final String tabla;
        public final String spListar;
        public final String spInsertar;
        public final String spActualizar;
        public final String spCambiarEstado;
        public final String colId;
        public final String colDesc;

        TipoCatalogoSimple(String tabla, String spListar, String spInsertar, String spActualizar,
                           String spCambiarEstado, String colId, String colDesc) {
            this.tabla = tabla;
            this.spListar = spListar;
            this.spInsertar = spInsertar;
            this.spActualizar = spActualizar;
            this.spCambiarEstado = spCambiarEstado;
            this.colId = colId;
            this.colDesc = colDesc;
        }
    }

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    // ==================== CATÁLOGOS SIMPLES ====================

    public List<CatalogoItem> listarSimple(TipoCatalogoSimple tipo, boolean incluirInactivos) throws SQLException {
        List<CatalogoItem> lista = new ArrayList<>();
        String sql = "{CALL " + tipo.spListar + "(?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(new CatalogoItem(
                            rs.getInt(tipo.colId),
                            rs.getString(tipo.colDesc),
                            rs.getInt("estado")
                    ));
                }
            }
        }
        return lista;
    }

    public int insertarSimple(TipoCatalogoSimple tipo, String descripcion) throws SQLException {
        String sql = "{CALL " + tipo.spInsertar + "(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, descripcion);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(2);
            bitacoraDAO.registrar(tipo.tabla, "INSERT", "Nuevo registro #" + id + ": " + descripcion);
            return id;
        }
    }

    public void actualizarSimple(TipoCatalogoSimple tipo, int id, String descripcion) throws SQLException {
        String sql = "{CALL " + tipo.spActualizar + "(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.setString(2, descripcion);
            cs.execute();
            bitacoraDAO.registrar(tipo.tabla, "UPDATE", "Actualizado registro #" + id + ": " + descripcion);
        }
    }

    public void cambiarEstadoSimple(TipoCatalogoSimple tipo, int id, boolean activar) throws SQLException {
        String sql = "{CALL " + tipo.spCambiarEstado + "(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar(tipo.tabla, activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    (activar ? "Reactivado" : "Desactivado lógicamente") + " registro #" + id);
        }
    }

    // ==================== TIPOS DE MEMBRESÍA ====================

    public List<TipoMembresia> listarTiposMembresia(boolean incluirInactivos) throws SQLException {
        List<TipoMembresia> lista = new ArrayList<>();
        String sql = "{CALL sp_tipo_membresia_listar(?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(new TipoMembresia(
                            rs.getInt("id_tipo_membresia"),
                            rs.getString("tipo_membresia_desc"),
                            rs.getInt("tipo_membresia_duracion_dias"),
                            rs.getBigDecimal("tipo_membresia_precio"),
                            rs.getBigDecimal("tipo_membresia_descuento"),
                            rs.getInt("estado")
                    ));
                }
            }
        }
        return lista;
    }

    public int insertarTipoMembresia(String desc, int duracionDias, BigDecimal precio, BigDecimal descuento) throws SQLException {
        String sql = "{CALL sp_tipo_membresia_insertar(?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, desc);
            cs.setInt(2, duracionDias);
            cs.setBigDecimal(3, precio);
            cs.setBigDecimal(4, descuento != null ? descuento : BigDecimal.ZERO);
            cs.registerOutParameter(5, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(5);
            bitacoraDAO.registrar("tipo_membresia", "INSERT", "Tipo membresía #" + id + ": " + desc);
            return id;
        }
    }

    public void actualizarTipoMembresia(int id, String desc, int duracionDias, BigDecimal precio, BigDecimal descuento) throws SQLException {
        String sql = "{CALL sp_tipo_membresia_actualizar(?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.setString(2, desc);
            cs.setInt(3, duracionDias);
            cs.setBigDecimal(4, precio);
            cs.setBigDecimal(5, descuento != null ? descuento : BigDecimal.ZERO);
            cs.execute();
            bitacoraDAO.registrar("tipo_membresia", "UPDATE", "Actualizado tipo membresía #" + id + ": " + desc);
        }
    }

    public void cambiarEstadoTipoMembresia(int id, boolean activar) throws SQLException {
        String sql = "{CALL sp_tipo_membresia_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("tipo_membresia", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    "Cambio estado tipo_membresia #" + id + " -> " + (activar ? 1 : 0));
        }
    }

    // ==================== CATÁLOGO DE CLASES ====================

    public List<ClaseGimnasio> listarClases(boolean incluirInactivos) throws SQLException {
        List<ClaseGimnasio> lista = new ArrayList<>();
        String sql = "{CALL sp_clase_listar(?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ClaseGimnasio(
                            rs.getInt("id_clase"),
                            rs.getString("clase_nombre"),
                            rs.getString("clase_descripcion"),
                            rs.getInt("clase_duracion_min"),
                            rs.getInt("estado")
                    ));
                }
            }
        }
        return lista;
    }

    public int insertarClase(String nombre, String descripcion, int duracionMin) throws SQLException {
        String sql = "{CALL sp_clase_insertar(?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, nombre);
            cs.setString(2, descripcion);
            cs.setInt(3, duracionMin);
            cs.registerOutParameter(4, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(4);
            bitacoraDAO.registrar("clase", "INSERT", "Clase #" + id + ": " + nombre);
            return id;
        }
    }

    public void actualizarClase(int id, String nombre, String descripcion, int duracionMin) throws SQLException {
        String sql = "{CALL sp_clase_actualizar(?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.setString(2, nombre);
            cs.setString(3, descripcion);
            cs.setInt(4, duracionMin);
            cs.execute();
            bitacoraDAO.registrar("clase", "UPDATE", "Actualizada clase #" + id + ": " + nombre);
        }
    }

    public void cambiarEstadoClase(int id, boolean activar) throws SQLException {
        String sql = "{CALL sp_clase_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("clase", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    "Cambio estado clase #" + id + " -> " + (activar ? 1 : 0));
        }
    }
}
