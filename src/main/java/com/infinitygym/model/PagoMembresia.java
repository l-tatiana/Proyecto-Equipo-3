package com.infinitygym.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PagoMembresia extends EntidadBase {

    private int idPagoMembresia;
    private BigDecimal monto = BigDecimal.ZERO;
    private LocalDateTime fechaPago;
    private int periodoPago;
    private int idMetodoPago;
    private String metodoPagoDesc;
    private int idMembresia;
    private String tipoMembresiaDesc;
    private String nombreSocio;

    public int getIdPagoMembresia() { return idPagoMembresia; }
    public void setIdPagoMembresia(int idPagoMembresia) { this.idPagoMembresia = idPagoMembresia; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto != null ? monto : BigDecimal.ZERO; }

    public LocalDateTime getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDateTime fechaPago) { this.fechaPago = fechaPago; }

    public int getPeriodoPago() { return periodoPago; }
    public void setPeriodoPago(int periodoPago) { this.periodoPago = periodoPago; }

    public int getIdMetodoPago() { return idMetodoPago; }
    public void setIdMetodoPago(int idMetodoPago) { this.idMetodoPago = idMetodoPago; }

    public String getMetodoPagoDesc() { return metodoPagoDesc; }
    public void setMetodoPagoDesc(String metodoPagoDesc) { this.metodoPagoDesc = metodoPagoDesc; }

    public int getIdMembresia() { return idMembresia; }
    public void setIdMembresia(int idMembresia) { this.idMembresia = idMembresia; }

    public String getTipoMembresiaDesc() { return tipoMembresiaDesc; }
    public void setTipoMembresiaDesc(String tipoMembresiaDesc) { this.tipoMembresiaDesc = tipoMembresiaDesc; }

    public String getNombreSocio() { return nombreSocio; }
    public void setNombreSocio(String nombreSocio) { this.nombreSocio = nombreSocio; }
}
