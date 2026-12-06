package com.infinitygym.model;

import java.time.LocalDate;

/**
 * Superclase abstracta Persona (heredada por Socio y Empleado).
 */
public abstract class Persona extends EntidadBase {

    protected String numIdentidad;
    protected String nombres;
    protected String apellidos;
    protected LocalDate fechaNacimiento;
    protected String telefono;
    protected String correo;
    protected int idSexo;
    protected String sexoDesc;
    protected String rutaFoto;

    public String getNumIdentidad() { return numIdentidad; }
    public void setNumIdentidad(String numIdentidad) { this.numIdentidad = numIdentidad; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public int getIdSexo() { return idSexo; }
    public void setIdSexo(int idSexo) { this.idSexo = idSexo; }

    public String getSexoDesc() { return sexoDesc; }
    public void setSexoDesc(String sexoDesc) { this.sexoDesc = sexoDesc; }

    public String getRutaFoto() { return rutaFoto; }
    public void setRutaFoto(String rutaFoto) { this.rutaFoto = rutaFoto; }

    /** Alias de compatibilidad para código existente que usa getFoto/setFoto. */
    public String getFoto() { return rutaFoto; }
    public void setFoto(String foto) { this.rutaFoto = foto; }

    public String getNombreCompleto() {
        return ((nombres != null ? nombres : "") + " " + (apellidos != null ? apellidos : "")).trim();
    }
}
