package com.infinitygym.util;

import com.infinitygym.model.UsuarioSesion;

import java.text.Normalizer;
import java.util.EnumSet;
import java.util.Set;

/**
 * Control de Acceso Basado en Roles (RBAC) para Infinity Gym.
 * Centraliza los permisos de cada rol (ADMIN/Administrador, RECEPCIONISTA, VENDEDOR, ENTRENADOR)
 * aplicando encapsulación y separación de responsabilidades en POO.
 */
public final class PermisosRol {

    public enum Modulo {
        DASHBOARD,
        MIEMBROS,
        MEMBRESIAS,
        ACCESO,
        PAGOS_MEMBRESIA,
        VENTAS_TIENDA,
        CLASES_HORARIOS,
        PERSONAL,
        CATALOGOS_ADMIN,
        PRODUCTOS_INVENTARIO,
        BITACORA,
        REPORTES
    }

    private static final Set<Modulo> PERMISOS_ADMIN = EnumSet.allOf(Modulo.class);

    private static final Set<Modulo> PERMISOS_RECEPCIONISTA = EnumSet.of(
            Modulo.DASHBOARD,
            Modulo.MIEMBROS,
            Modulo.MEMBRESIAS,
            Modulo.ACCESO,
            Modulo.PAGOS_MEMBRESIA,
            Modulo.VENTAS_TIENDA,
            Modulo.CLASES_HORARIOS,
            Modulo.REPORTES
    );

    private static final Set<Modulo> PERMISOS_VENDEDOR = EnumSet.of(
            Modulo.DASHBOARD,
            Modulo.VENTAS_TIENDA,
            Modulo.PRODUCTOS_INVENTARIO,
            Modulo.REPORTES
    );

    private static final Set<Modulo> PERMISOS_ENTRENADOR = EnumSet.of(
            Modulo.CLASES_HORARIOS,
            Modulo.MIEMBROS,
            Modulo.REPORTES
    );

    private PermisosRol() {}

    public static String getRolActual() {
        UsuarioSesion u = SessionManager.getInstancia().getUsuarioActual();
        return u != null && u.getRolDesc() != null ? u.getRolDesc() : "";
    }

    public static boolean puedeAcceder(Modulo modulo) {
        return puedeAcceder(getRolActual(), modulo);
    }

    public static boolean puedeAcceder(String rolDesc, Modulo modulo) {
        return obtenerPermisos(rolDesc).contains(modulo);
    }

    public static boolean puedeVerPagosOCaja() {
        return puedeAcceder(Modulo.PAGOS_MEMBRESIA) || puedeAcceder(Modulo.VENTAS_TIENDA);
    }

    public static boolean puedeVerAlgunCatalogo() {
        return puedeAcceder(Modulo.CATALOGOS_ADMIN) || puedeAcceder(Modulo.PRODUCTOS_INVENTARIO);
    }

    public static boolean esSoloLecturaMiembros() {
        String r = normalizar(getRolActual());
        return r.contains("ENTRENADOR") || r.contains("COACH");
    }

    public static boolean esAdmin() {
        String r = normalizar(getRolActual());
        return r.contains("ADMIN");
    }

    private static Set<Modulo> obtenerPermisos(String rolDesc) {
        String r = normalizar(rolDesc);
        if (r.contains("ADMIN")) {
            return PERMISOS_ADMIN;
        }
        if (r.contains("RECEPCION")) {
            return PERMISOS_RECEPCIONISTA;
        }
        if (r.contains("VENDEDOR") || r.contains("TIENDA") || r.contains("CAJERO")) {
            return PERMISOS_VENDEDOR;
        }
        if (r.contains("ENTRENADOR") || r.contains("COACH")) {
            return PERMISOS_ENTRENADOR;
        }
        // Rol desconocido: acceso mínimo seguro al dashboard
        return EnumSet.of(Modulo.DASHBOARD);
    }

    private static String normalizar(String texto) {
        if (texto == null) return "";
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinAcentos.trim().toUpperCase();
    }
}
