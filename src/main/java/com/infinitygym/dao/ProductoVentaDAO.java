package com.infinitygym.dao;

import com.infinitygym.model.Producto;
import com.infinitygym.model.Venta;
import com.infinitygym.util.ConexionBD;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductoVentaDAO {

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    public List<Producto> listarProductos(String filtro, boolean incluirInactivos) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "{CALL sp_producto_listar(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, filtro != null ? filtro : "");
            cs.setInt(2, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Producto p = new Producto();
                    p.setIdProducto(rs.getInt("id_producto"));
                    p.setCodigo(rs.getString("producto_codigo"));
                    p.setNombre(rs.getString("producto_nombre"));
                    p.setPrecio(rs.getBigDecimal("producto_precio"));
                    p.setIdCategoria(rs.getInt("id_categoria_producto"));
                    p.setCategoriaNombre(rs.getString("categoria_producto_nombre"));
                    p.setStockActual(rs.getInt("stock_actual"));
                    p.setStockMinimo(rs.getInt("stock_minimo"));
                    p.setEstado(rs.getInt("estado"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    public int insertarProducto(Producto p) throws SQLException {
        String sql = "{CALL sp_producto_insertar(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, p.getCodigo());
            cs.setString(2, p.getNombre());
            cs.setBigDecimal(3, p.getPrecio());
            cs.setInt(4, p.getIdCategoria());
            cs.setInt(5, p.getStockActual());
            cs.setInt(6, p.getStockMinimo());
            cs.registerOutParameter(7, Types.INTEGER);
            cs.execute();
            int id = cs.getInt(7);
            bitacoraDAO.registrar("producto", "INSERT", "Producto #" + id + ": " + p.getNombre());
            return id;
        }
    }

    public void actualizarProducto(Producto p) throws SQLException {
        String sql = "{CALL sp_producto_actualizar(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, p.getIdProducto());
            cs.setString(2, p.getCodigo());
            cs.setString(3, p.getNombre());
            cs.setBigDecimal(4, p.getPrecio());
            cs.setInt(5, p.getIdCategoria());
            cs.setInt(6, p.getStockActual());
            cs.setInt(7, p.getStockMinimo());
            cs.execute();
            bitacoraDAO.registrar("producto", "UPDATE", "Actualizado producto #" + p.getIdProducto() + ": " + p.getNombre());
        }
    }

    public void cambiarEstadoProducto(int idProducto, boolean activar) throws SQLException {
        String sql = "{CALL sp_producto_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idProducto);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("producto", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    "Cambio estado producto #" + idProducto + " -> " + (activar ? 1 : 0));
        }
    }

    // ==================== VENTAS ====================

    public List<Venta> listarVentas(String filtro, boolean incluirInactivos) throws SQLException {
        List<Venta> lista = new ArrayList<>();
        String sql = "{CALL sp_venta_listar(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, filtro != null ? filtro : "");
            cs.setInt(2, incluirInactivos ? 1 : 0);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Venta v = new Venta();
                    v.setIdVenta(rs.getInt("id_venta"));
                    Timestamp ts = rs.getTimestamp("venta_fecha_hora");
                    if (ts != null) v.setFechaHora(ts.toLocalDateTime());
                    v.setTotal(rs.getBigDecimal("venta_total"));
                    v.setIdEmpleado(rs.getInt("id_empleado"));
                    v.setNombreEmpleado(rs.getString("nombre_empleado"));
                    v.setIdMetodoPago(rs.getInt("id_metodo_pago"));
                    v.setMetodoPagoDesc(rs.getString("metodo_pago_desc"));
                    int idSocio = rs.getInt("id_socio");
                    if (!rs.wasNull()) v.setIdSocio(idSocio);
                    v.setNombreSocio(rs.getString("nombre_socio"));
                    v.setEstado(rs.getInt("estado"));
                    lista.add(v);
                }
            }
        }
        return lista;
    }

    public int registrarVentaSimple(int idEmpleado, int idMetodoPago, Integer idSocio, int idProducto, int cantidad) throws SQLException {
        String sql = "{CALL sp_venta_registrar_simple(?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idEmpleado);
            cs.setInt(2, idMetodoPago);
            cs.setInt(3, idSocio != null ? idSocio : 0);
            cs.setInt(4, idProducto);
            cs.setInt(5, cantidad);
            cs.registerOutParameter(6, Types.INTEGER);
            cs.execute();
            int idVenta = cs.getInt(6);
            bitacoraDAO.registrar("venta", "INSERT", "Venta #" + idVenta + " (Producto #" + idProducto + " x" + cantidad + ")");
            return idVenta;
        }
    }

    public void cambiarEstadoVenta(int idVenta, boolean activar) throws SQLException {
        String sql = "{CALL sp_venta_cambiar_estado(?, ?)}";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idVenta);
            cs.setInt(2, activar ? 1 : 0);
            cs.execute();
            bitacoraDAO.registrar("venta", activar ? "REACTIVAR" : "ELIMINADO_LOGICO",
                    "Cambio estado venta #" + idVenta + " -> " + (activar ? 1 : 0));
        }
    }
}
