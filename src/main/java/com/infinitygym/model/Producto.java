package com.infinitygym.model;

import java.math.BigDecimal;

public class Producto extends EntidadBase {

    private int idProducto;
    private String codigo;
    private String nombre;
    private BigDecimal precio = BigDecimal.ZERO;
    private int idCategoria;
    private String categoriaNombre;
    private int stockActual;
    private int stockMinimo;

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio != null ? precio : BigDecimal.ZERO; }

    public int getIdCategoria() { return idCategoria; }
    public void setIdCategoria(int idCategoria) { this.idCategoria = idCategoria; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    public boolean isStockBajo() {
        return stockActual <= stockMinimo;
    }

    @Override
    public String toString() {
        return String.format("%s - %s ($%.2f | Stock: %d)", codigo, nombre, precio, stockActual);
    }
}
