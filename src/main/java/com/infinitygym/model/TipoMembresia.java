package com.infinitygym.model;

import java.math.BigDecimal;

public class TipoMembresia extends EntidadBase {

    private int idTipoMembresia;
    private String descripcion;
    private int duracionDias;
    private BigDecimal precio = BigDecimal.ZERO;
    private BigDecimal descuento = BigDecimal.ZERO;

    public TipoMembresia() {}

    public TipoMembresia(int idTipoMembresia, String descripcion, int duracionDias,
                         BigDecimal precio, BigDecimal descuento, int estado) {
        this.idTipoMembresia = idTipoMembresia;
        this.descripcion = descripcion;
        this.duracionDias = duracionDias;
        this.precio = precio != null ? precio : BigDecimal.ZERO;
        this.descuento = descuento != null ? descuento : BigDecimal.ZERO;
        this.estado = estado;
    }

    public int getIdTipoMembresia() { return idTipoMembresia; }
    public void setIdTipoMembresia(int idTipoMembresia) { this.idTipoMembresia = idTipoMembresia; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getDuracionDias() { return duracionDias; }
    public void setDuracionDias(int duracionDias) { this.duracionDias = duracionDias; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio != null ? precio : BigDecimal.ZERO; }

    public BigDecimal getDescuento() { return descuento; }
    public void setDescuento(BigDecimal descuento) { this.descuento = descuento != null ? descuento : BigDecimal.ZERO; }

    public BigDecimal getPrecioFinal() {
        BigDecimal total = precio.subtract(descuento);
        return total.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : total;
    }

    @Override
    public String toString() {
        return String.format("%s (%d días - $%.2f)", descripcion, duracionDias, getPrecioFinal());
    }
}
