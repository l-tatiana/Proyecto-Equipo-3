package com.infinitygym.util;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Utilidades de validación y estandarización de formatos de entrada.
 */
public final class ValidacionUtil {

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_CON_LETRAS =
            Pattern.compile(".*\\p{L}.*");
    public static final BigDecimal MAX_DECIMAL_10_2 = new BigDecimal("99999999.99");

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

    /**
     * Valida y estandariza un teléfono de 8 dígitos al formato {@code XXXX-XXXX}
     * (9 caracteres, compatible con {@code persona_telefono VARCHAR(9)}).
     *
     * @param raw texto ingresado (con o sin guiones/espacios)
     * @return teléfono formateado o {@code null} si no tiene exactamente 8 dígitos
     */
    public static String normalizarTelefono(String raw) {
        if (raw == null) {
            return null;
        }
        String soloDigitos = raw.trim().replace("-", "").replace(" ", "");
        if (!soloDigitos.matches("\\d{8}")) {
            return null;
        }
        return soloDigitos.substring(0, 4) + "-" + soloDigitos.substring(4, 8);
    }

    /**
     * Valida formato estándar de correo electrónico y longitud máxima de 100 caracteres.
     */
    public static boolean esCorreoValido(String correo) {
        if (correo == null) {
            return false;
        }
        String limpio = correo.trim();
        return !limpio.isEmpty() && limpio.length() <= 100 && PATRON_CORREO.matcher(limpio).matches();
    }

    /**
     * Verifica que el texto contenga al menos una letra (rechaza valores puramente numéricos o símbolos).
     */
    public static boolean contieneLetras(String texto) {
        return texto != null && PATRON_CON_LETRAS.matcher(texto.trim()).matches();
    }

    /**
     * Verifica si el texto (sin espacios extremos) excede la longitud máxima permitida en BD.
     */
    public static boolean excedeLongitud(String texto, int max) {
        return texto != null && texto.trim().length() > max;
    }

    /**
     * Verifica que un monto decimal quepa dentro de {@code DECIMAL(10,2)} y sea positivo o cero según {@code permitirCero}.
     */
    public static boolean esMontoValido(BigDecimal monto, boolean permitirCero) {
        if (monto == null) {
            return false;
        }
        int cmpCero = monto.compareTo(BigDecimal.ZERO);
        if (permitirCero ? cmpCero < 0 : cmpCero <= 0) {
            return false;
        }
        return monto.compareTo(MAX_DECIMAL_10_2) <= 0;
    }

    /**
     * Aplica una máscara en tiempo real {@code XXXX-XXXX-XXXXX} (13 dígitos) a un campo de identidad.
     * Inserta automáticamente los guiones al completar los primeros 4 y 8 dígitos, admite pegar texto
     * sin guiones, bloquea caracteres no numéricos y maneja Backspace sin trabar el cursor.
     */
    public static void aplicarMascaraIdentidad(TextField campo) {
        aplicarMascaraDigitos(campo, 13, new int[]{4, 8});
    }

    /**
     * Aplica una máscara en tiempo real {@code XXXX-XXXX} (8 dígitos) a un campo de teléfono.
     */
    public static void aplicarMascaraTelefono(TextField campo) {
        aplicarMascaraDigitos(campo, 8, new int[]{4});
    }

    private static void aplicarMascaraDigitos(TextField campo, int maxDigitos, int[] posicionesGuion) {
        if (campo == null) {
            return;
        }
        campo.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.isContentChange()) {
                return change;
            }
            String controlNuevo = change.getControlNewText();
            if (controlNuevo.isEmpty()) {
                return change;
            }

            int caretNuevo = change.getCaretPosition();
            int digitosAntesCaret = contarDigitos(controlNuevo, caretNuevo);

            // Si el usuario borró un guion con Backspace, eliminar también el dígito previo para no trabar el borrado
            if (change.isDeleted() && !change.isAdded()) {
                String borrado = change.getControlText().substring(change.getRangeStart(), change.getRangeEnd());
                if ("-".equals(borrado) && digitosAntesCaret > 0) {
                    String soloDigitos = extraerDigitos(controlNuevo, maxDigitos);
                    int idxEliminar = Math.min(digitosAntesCaret - 1, soloDigitos.length() - 1);
                    if (idxEliminar >= 0) {
                        String sinDigito = soloDigitos.substring(0, idxEliminar) + soloDigitos.substring(idxEliminar + 1);
                        String formateado = formatearDigitos(sinDigito, posicionesGuion, false);
                        int nuevaPos = posicionTrasNDigitos(formateado, idxEliminar);
                        change.setRange(0, change.getControlText().length());
                        change.setText(formateado);
                        change.setCaretPosition(nuevaPos);
                        change.setAnchor(nuevaPos);
                        return change;
                    }
                }
            }

            String digitos = extraerDigitos(controlNuevo, maxDigitos);
            boolean agregandoAlFinal = change.isAdded() && !change.isDeleted()
                    && digitosAntesCaret >= digitos.length();
            String formateado = formatearDigitos(digitos, posicionesGuion, agregandoAlFinal);

            int nuevaPos = agregandoAlFinal
                    ? formateado.length()
                    : posicionTrasNDigitos(formateado, Math.min(digitosAntesCaret, digitos.length()));

            change.setRange(0, change.getControlText().length());
            change.setText(formateado);
            change.setCaretPosition(nuevaPos);
            change.setAnchor(nuevaPos);
            return change;
        }));
    }

    private static String extraerDigitos(String texto, int max) {
        StringBuilder sb = new StringBuilder(max);
        for (int i = 0; i < texto.length() && sb.length() < max; i++) {
            char c = texto.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static int contarDigitos(String texto, int hastaIndice) {
        int limite = Math.min(Math.max(hastaIndice, 0), texto.length());
        int conteo = 0;
        for (int i = 0; i < limite; i++) {
            char c = texto.charAt(i);
            if (c >= '0' && c <= '9') {
                conteo++;
            }
        }
        return conteo;
    }

    private static String formatearDigitos(String digitos, int[] posicionesGuion, boolean guionAlFinal) {
        StringBuilder sb = new StringBuilder(digitos.length() + posicionesGuion.length);
        int len = digitos.length();
        for (int i = 0; i < len; i++) {
            sb.append(digitos.charAt(i));
            int posicion = i + 1;
            for (int pg : posicionesGuion) {
                if (posicion == pg && (posicion < len || guionAlFinal)) {
                    sb.append('-');
                    break;
                }
            }
        }
        return sb.toString();
    }

    private static int posicionTrasNDigitos(String formateado, int nDigitos) {
        if (nDigitos <= 0) {
            return 0;
        }
        int vistos = 0;
        for (int i = 0; i < formateado.length(); i++) {
            char c = formateado.charAt(i);
            if (c >= '0' && c <= '9') {
                vistos++;
                if (vistos == nDigitos) {
                    return i + 1;
                }
            }
        }
        return formateado.length();
    }
}
