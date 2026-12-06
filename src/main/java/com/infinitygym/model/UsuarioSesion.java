package com.infinitygym.model;

public class UsuarioSesion {

    private int idUsuario;
    private String usuarioNombre;
    private int idEmpleado;
    private int idRol;
    private String rolDesc;
    private String nombreCompleto;
    private String correo;
    private String numIdentidad;
    private String foto;

    public String getNumIdentidad() { return numIdentidad; }
    public void setNumIdentidad(String numIdentidad) { this.numIdentidad = numIdentidad; }

    public String getRutaFoto() { return foto; }
    public void setRutaFoto(String rutaFoto) { this.foto = rutaFoto; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    public int getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(int idEmpleado) { this.idEmpleado = idEmpleado; }

    public int getIdRol() { return idRol; }
    public void setIdRol(int idRol) { this.idRol = idRol; }

    public String getRolDesc() { return rolDesc; }
    public void setRolDesc(String rolDesc) { this.rolDesc = rolDesc; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getIniciales() {
        if (nombreCompleto == null || nombreCompleto.isBlank()) return "AD";
        String[] parts = nombreCompleto.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
