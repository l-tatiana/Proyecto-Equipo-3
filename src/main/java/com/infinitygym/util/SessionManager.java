package com.infinitygym.util;

import com.infinitygym.model.UsuarioSesion;

/**
 * Mantiene la sesión activa del usuario autenticado durante la ejecución.
 */
public final class SessionManager {

    private static SessionManager instancia;
    private UsuarioSesion usuarioActual;

    private SessionManager() {}

    public static synchronized SessionManager getInstancia() {
        if (instancia == null) {
            instancia = new SessionManager();
        }
        return instancia;
    }

    public void iniciarSesion(UsuarioSesion usuario) {
        this.usuarioActual = usuario;
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
    }

    public UsuarioSesion getUsuarioActual() {
        return usuarioActual;
    }

    public int getIdUsuarioActual() {
        return usuarioActual != null ? usuarioActual.getIdUsuario() : 1;
    }

    public int getIdEmpleadoActual() {
        return usuarioActual != null ? usuarioActual.getIdEmpleado() : 1;
    }

    public boolean haySesionActiva() {
        return usuarioActual != null;
    }
}
