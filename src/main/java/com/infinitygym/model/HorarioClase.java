package com.infinitygym.model;

import java.time.LocalTime;

public class HorarioClase extends EntidadBase {

    private int idHorarioClase;
    private String diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int cupoMaximo;
    private int idEntrenador;
    private String nombreEntrenador;
    private int idClase;
    private String claseNombre;
    private int inscritosActuales;

    public int getIdHorarioClase() { return idHorarioClase; }
    public void setIdHorarioClase(int idHorarioClase) { this.idHorarioClase = idHorarioClase; }

    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }

    public int getCupoMaximo() { return cupoMaximo; }
    public void setCupoMaximo(int cupoMaximo) { this.cupoMaximo = cupoMaximo; }

    public int getIdEntrenador() { return idEntrenador; }
    public void setIdEntrenador(int idEntrenador) { this.idEntrenador = idEntrenador; }

    public String getNombreEntrenador() { return nombreEntrenador; }
    public void setNombreEntrenador(String nombreEntrenador) { this.nombreEntrenador = nombreEntrenador; }

    public int getIdClase() { return idClase; }
    public void setIdClase(int idClase) { this.idClase = idClase; }

    public String getClaseNombre() { return claseNombre; }
    public void setClaseNombre(String claseNombre) { this.claseNombre = claseNombre; }

    public int getInscritosActuales() { return inscritosActuales; }
    public void setInscritosActuales(int inscritosActuales) { this.inscritosActuales = inscritosActuales; }

    public String getCupoResumen() {
        return inscritosActuales + " / " + cupoMaximo;
    }

    @Override
    public String toString() {
        return claseNombre + " - " + diaSemana + " " + horaInicio + " (" + getCupoResumen() + ")";
    }
}
