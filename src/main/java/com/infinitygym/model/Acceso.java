package com.infinitygym.model;

import java.time.LocalDateTime;

public class Acceso {

    private int idAcceso;
    private LocalDateTime fechaHora;
    private String resultado;
    private String motivo;
    private int idSocio;
    private String numIdentidad;
    private String nombreSocio;
    private String tipoMembresia;
    private String fotoSocio;

    public int getIdAcceso() { return idAcceso; }
    public void setIdAcceso(int idAcceso) { this.idAcceso = idAcceso; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public int getIdSocio() { return idSocio; }
    public void setIdSocio(int idSocio) { this.idSocio = idSocio; }

    public String getNumIdentidad() { return numIdentidad; }
    public void setNumIdentidad(String numIdentidad) { this.numIdentidad = numIdentidad; }

    public String getNombreSocio() { return nombreSocio; }
    public void setNombreSocio(String nombreSocio) { this.nombreSocio = nombreSocio; }

    public String getTipoMembresia() { return tipoMembresia; }
    public void setTipoMembresia(String tipoMembresia) { this.tipoMembresia = tipoMembresia; }

    public String getFotoSocio() { return fotoSocio; }
    public void setFotoSocio(String fotoSocio) { this.fotoSocio = fotoSocio; }
}
