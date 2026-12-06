package com.infinitygym.model;

public class ClaseGimnasio extends EntidadBase {

    private int idClase;
    private String nombre;
    private String descripcion;
    private int duracionMin;

    public ClaseGimnasio() {}

    public ClaseGimnasio(int idClase, String nombre, String descripcion, int duracionMin, int estado) {
        this.idClase = idClase;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.duracionMin = duracionMin;
        this.estado = estado;
    }

    public int getIdClase() { return idClase; }
    public void setIdClase(int idClase) { this.idClase = idClase; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getDuracionMin() { return duracionMin; }
    public void setDuracionMin(int duracionMin) { this.duracionMin = duracionMin; }

    @Override
    public String toString() {
        return nombre + " (" + duracionMin + " min)";
    }
}
