package com.infinitygym.model;

/**
 * Modelo reutilizable para catálogos simples (sexo, rol, metodo_pago, categoria_producto).
 */
public class CatalogoItem extends EntidadBase {

    private int id;
    private String descripcion;

    public CatalogoItem() {}

    public CatalogoItem(int id, String descripcion, int estado) {
        this.id = id;
        this.descripcion = descripcion;
        this.estado = estado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    @Override
    public String toString() {
        return descripcion != null ? descripcion : "";
    }
}
