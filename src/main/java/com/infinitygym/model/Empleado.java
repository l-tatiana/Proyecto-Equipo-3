package com.infinitygym.model;

import java.time.LocalDateTime;

/**
 * Entidad Empleado que hereda de Persona, con datos opcionales de Entrenador y Usuario del sistema.
 */
public class Empleado extends Persona {

    private int idEmpleado;
    private LocalDateTime fechaContratacion;
    private int idRol;
    private String rolDesc;
    private Integer idEntrenador;
    private String especialidad;
    private Integer idUsuario;
    private String usuarioNombre;

    public int getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(int idEmpleado) { this.idEmpleado = idEmpleado; }

    public LocalDateTime getFechaContratacion() { return fechaContratacion; }
    public void setFechaContratacion(LocalDateTime fechaContratacion) { this.fechaContratacion = fechaContratacion; }

    public int getIdRol() { return idRol; }
    public void setIdRol(int idRol) { this.idRol = idRol; }

    public String getRolDesc() { return rolDesc; }
    public void setRolDesc(String rolDesc) { this.rolDesc = rolDesc; }

    public Integer getIdEntrenador() { return idEntrenador; }
    public void setIdEntrenador(Integer idEntrenador) { this.idEntrenador = idEntrenador; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    @Override
    public String toString() {
        return getNombreCompleto() + (rolDesc != null ? " - " + rolDesc : "");
    }
}
