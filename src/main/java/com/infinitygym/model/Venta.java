package com.infinitygym.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Venta extends EntidadBase {

    private int idVenta;
    private LocalDateTime fechaHora;
    private BigDecimal total = BigDecimal.ZERO;
    private int idEmpleado;
    private String nombreEmpleado;
    private int idMetodoPago;
    private String metodoPagoDesc;
    private Integer idSocio;
    private String nombreSocio;

    public int getIdVenta() { return idVenta; }
    public void setIdVenta(int idVenta) { this.idVenta = idVenta; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total != null ? total : BigDecimal.ZERO; }

    public int getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(int idEmpleado) { this.idEmpleado = idEmpleado; }

    public String getNombreEmpleado() { return nombreEmpleado; }
    public void setNombreEmpleado(String nombreEmpleado) { this.nombreEmpleado = nombreEmpleado; }

    public int getIdMetodoPago() { return idMetodoPago; }
    public void setIdMetodoPago(int idMetodoPago) { this.idMetodoPago = idMetodoPago; }

    public String getMetodoPagoDesc() { return metodoPagoDesc; }
    public void setMetodoPagoDesc(String metodoPagoDesc) { this.metodoPagoDesc = metodoPagoDesc; }

    public Integer getIdSocio() { return idSocio; }
    public void setIdSocio(Integer idSocio) { this.idSocio = idSocio; }

    public String getNombreSocio() { return nombreSocio; }
    public void setNombreSocio(String nombreSocio) { this.nombreSocio = nombreSocio; }
}
