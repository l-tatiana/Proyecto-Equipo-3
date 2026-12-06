package com.infinitygym.model;

import java.time.LocalDateTime;

/**
 * Entidad Socio (Miembro del gimnasio) que hereda de Persona e incluye datos de historial médico.
 */
public class Socio extends Persona {

    private int idSocio;
    private LocalDateTime fechaRegistro;
    private Integer idHistorial;
    private String tipoSangre;
    private String alergias;
    private String lesiones;

    public int getIdSocio() { return idSocio; }
    public void setIdSocio(int idSocio) { this.idSocio = idSocio; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public Integer getIdHistorial() { return idHistorial; }
    public void setIdHistorial(Integer idHistorial) { this.idHistorial = idHistorial; }

    public String getTipoSangre() { return tipoSangre; }
    public void setTipoSangre(String tipoSangre) { this.tipoSangre = tipoSangre; }

    public String getAlergias() { return alergias; }
    public void setAlergias(String alergias) { this.alergias = alergias; }

    public String getLesiones() { return lesiones; }
    public void setLesiones(String lesiones) { this.lesiones = lesiones; }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + numIdentidad + ")";
    }
}
