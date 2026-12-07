package com.infinitygym.util;

/**
 * Utilidades de validación y estandarización de formatos de entrada.
 */
public final class ValidacionUtil {

    private ValidacionUtil() {}

    /**
     * Valida y estandariza un número de identidad hondureño de 13 dígitos
     * al formato {@code XXXX-XXXX-XXXXX}.
     *
     * @param raw texto ingresado (con o sin guiones/espacios)
     * @return identidad formateada o {@code null} si no tiene exactamente 13 dígitos
     */
    public static String normalizarIdentidad(String raw) {
        if (raw == null) {
            return null;
        }
        String soloDigitos = raw.trim().replace("-", "").replace(" ", "");
        if (!soloDigitos.matches("\\d{13}")) {
            return null;
        }
        return soloDigitos.substring(0, 4) + "-"
                + soloDigitos.substring(4, 8) + "-"
                + soloDigitos.substring(8, 13);
    }
}
