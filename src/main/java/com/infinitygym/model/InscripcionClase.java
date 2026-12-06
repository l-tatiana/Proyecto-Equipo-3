package com.infinitygym.model;

import java.time.LocalDate;

public class InscripcionClase extends EntidadBase {

    private int idInscripcionClase;
    private LocalDate fechaInscripcion;
    private int idHorarioClase;
    private String horarioDesc;
    private int idSocio;
    private String nombreSocio;

    public int getIdInscripcionClase() { return idInscripcionClase; }
    public void setIdInscripcionClase(int idInscripcionClase) { this.idInscripcionClase = idInscripcionClase; }

    public LocalDate getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(LocalDate fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }

    public int getIdHorarioClase() { return idHorarioClase; }
    public void setIdHorarioClase(int idHorarioClase) { this.idHorarioClase = idHorarioClase; }

    public String getHorarioDesc() { return horarioDesc; }
    public void setHorarioDesc(String horarioDesc) { this.horarioDesc = horarioDesc; }

    public int getIdSocio() { return idSocio; }
    public void setIdSocio(int idSocio) { this.idSocio = idSocio; }

    public String getNombreSocio() { return nombreSocio; }
    public void setNombreSocio(String nombreSocio) { this.nombreSocio = nombreSocio; }
}
