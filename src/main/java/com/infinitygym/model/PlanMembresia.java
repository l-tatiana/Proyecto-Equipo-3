package com.infinitygym.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PlanMembresia extends EntidadBase {

    private int idMembresia;
    private int idTipoMembresia;
    private String tipoMembresiaDesc;
    private BigDecimal precio = BigDecimal.ZERO;
    private BigDecimal descuento = BigDecimal.ZERO;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private int idSocio;
    private String numIdentidad;
    private String nombreSocio;
    private int diasRestantes;
    private boolean pagada = true;

    public int getIdMembresia() { return idMembresia; }
    public void setIdMembresia(int idMembresia) { this.idMembresia = idMembresia; }

    public int getIdTipoMembresia() { return idTipoMembresia; }
    public void setIdTipoMembresia(int idTipoMembresia) { this.idTipoMembresia = idTipoMembresia; }

    public String getTipoMembresiaDesc() { return tipoMembresiaDesc; }
    public void setTipoMembresiaDesc(String tipoMembresiaDesc) { this.tipoMembresiaDesc = tipoMembresiaDesc; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio != null ? precio : BigDecimal.ZERO; }

    public BigDecimal getDescuento() { return descuento; }
    public void setDescuento(BigDecimal descuento) { this.descuento = descuento != null ? descuento : BigDecimal.ZERO; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public int getIdSocio() { return idSocio; }
    public void setIdSocio(int idSocio) { this.idSocio = idSocio; }

    public String getNumIdentidad() { return numIdentidad; }
    public void setNumIdentidad(String numIdentidad) { this.numIdentidad = numIdentidad; }

    public String getNombreSocio() { return nombreSocio; }
    public void setNombreSocio(String nombreSocio) { this.nombreSocio = nombreSocio; }

    public int getDiasRestantes() { return diasRestantes; }
    public void setDiasRestantes(int diasRestantes) { this.diasRestantes = diasRestantes; }

    public boolean isPagada() { return pagada; }
    public void setPagada(boolean pagada) { this.pagada = pagada; }

    public String getVigenciaTexto() {
        if (!isActivo()) return "Inactiva";
        if (!pagada) return "Pendiente de pago";
        if (diasRestantes < 0) return "Vencida";
        if (diasRestantes <= 7) return "Por vencer (" + diasRestantes + "d)";
        return "Vigente (" + diasRestantes + "d)";
    }

    @Override
    public String toString() {
        String prefijo = (!pagada && isActivo()) ? "[PENDIENTE] " : "";
        return prefijo + "#" + idMembresia + " - " + nombreSocio + " (" + tipoMembresiaDesc + ")";
    }
}
