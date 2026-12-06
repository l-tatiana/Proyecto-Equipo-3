package com.infinitygym.model;

/**
 * Clase abstracta base para entidades que soportan eliminado lógico (estado = 1 Activo, 0 Inactivo).
 * Demuestra herencia, abstracción y encapsulación en POO.
 */
public abstract class EntidadBase {

    protected int estado = 1;

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public boolean isActivo() {
        return estado == 1;
    }

    public String getEstadoTexto() {
        return isActivo() ? "Activo" : "Inactivo";
    }
}
