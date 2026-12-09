package com.infinitygym.util;

import com.infinitygym.model.PlanMembresia;
import com.infinitygym.model.Socio;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.text.Normalizer;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * Utilidad reutilizable para filtrado instantáneo en memoria de {@link ComboBox}
 * de miembros y membresías (nombre sin distinción de acentos/mayúsculas o número de identidad).
 */
public final class BuscadorComboUtil {

    private BuscadorComboUtil() {}

    /**
     * Controlador ligero de un ComboBox filtrable.
     */
    public static final class BuscadorCombo<T> {
        private final ObservableList<T> todos = FXCollections.observableArrayList();
        private final FilteredList<T> filtrados = new FilteredList<>(todos, item -> true);
        private final TextField txtFiltro;
        private final ComboBox<T> combo;
        private final Label lblCoincidencias;
        private final BiPredicate<T, String> predicado;
        private final BiPredicate<T, String> coincidenciaExacta;

        private BuscadorCombo(TextField txtFiltro,
                              ComboBox<T> combo,
                              Label lblCoincidencias,
                              BiPredicate<T, String> predicado,
                              BiPredicate<T, String> coincidenciaExacta) {
            this.txtFiltro = txtFiltro;
            this.combo = combo;
            this.lblCoincidencias = lblCoincidencias;
            this.predicado = predicado;
            this.coincidenciaExacta = coincidenciaExacta;

            if (combo != null) {
                combo.setItems(filtrados);
            }
            if (txtFiltro != null) {
                txtFiltro.textProperty().addListener((obs, o, n) -> aplicarFiltro(n));
            }
        }

        public void actualizarDatos(List<T> datos) {
            T previo = combo != null ? combo.getValue() : null;
            todos.setAll(datos != null ? datos : List.of());
            aplicarFiltro(txtFiltro != null ? txtFiltro.getText() : "");
            if (previo != null && combo != null && filtrados.contains(previo)) {
                combo.setValue(previo);
            }
        }

        public void limpiarFiltro() {
            if (txtFiltro != null && !txtFiltro.getText().isEmpty()) {
                txtFiltro.clear();
            } else {
                aplicarFiltro("");
            }
        }

        public ObservableList<T> getTodos() {
            return todos;
        }

        private void aplicarFiltro(String textoCrudo) {
            String texto = textoCrudo != null ? textoCrudo : "";
            String filtroNorm = normalizar(texto);

            filtrados.setPredicate(item -> filtroNorm.isEmpty() || predicado.test(item, texto));

            int total = todos.size();
            int encontrados = filtrados.size();
            actualizarEtiqueta(filtroNorm.isEmpty(), encontrados, total);

            if (combo == null) {
                return;
            }
            if (!filtroNorm.isEmpty()) {
                if (encontrados == 1) {
                    combo.setValue(filtrados.get(0));
                    return;
                }
                if (coincidenciaExacta != null) {
                    T exacto = filtrados.stream()
                            .filter(item -> coincidenciaExacta.test(item, texto))
                            .findFirst()
                            .orElse(null);
                    if (exacto != null) {
                        combo.setValue(exacto);
                        return;
                    }
                }
            }
            T actual = combo.getValue();
            if (actual != null && !filtrados.contains(actual)) {
                combo.setValue(null);
            }
        }

        private void actualizarEtiqueta(boolean sinFiltro, int encontrados, int total) {
            if (lblCoincidencias == null) {
                return;
            }
            if (sinFiltro) {
                lblCoincidencias.setText(total > 0 ? total + " reg." : "");
                lblCoincidencias.setStyle("-fx-text-fill: #A78BFA; -fx-font-size: 11px; -fx-font-weight: 600;");
            } else if (encontrados == 0) {
                lblCoincidencias.setText("Sin coincidencias");
                lblCoincidencias.setStyle("-fx-text-fill: #FCA5A5; -fx-font-size: 11px; -fx-font-weight: 600;");
            } else {
                lblCoincidencias.setText(encontrados + " de " + total);
                lblCoincidencias.setStyle("-fx-text-fill: #5EEAD4; -fx-font-size: 11px; -fx-font-weight: 600;");
            }
        }
    }

    /**
     * Configura búsqueda en vivo para un {@code ComboBox<Socio>} por nombre completo o identidad (con/sin guiones).
     */
    public static BuscadorCombo<Socio> paraMiembros(TextField txtFiltro, ComboBox<Socio> combo, Label lblCoincidencias) {
        BiPredicate<Socio, String> pred = (s, raw) -> {
            String filtroNorm = normalizar(raw);
            String filtroDigitos = soloDigitos(raw);
            String nombreNorm = normalizar(s.getNombreCompleto());
            String idNorm = normalizar(s.getNumIdentidad());
            String idDigitos = soloDigitos(s.getNumIdentidad());
            return nombreNorm.contains(filtroNorm)
                    || idNorm.contains(filtroNorm)
                    || (!filtroDigitos.isEmpty() && idDigitos.contains(filtroDigitos));
        };
        BiPredicate<Socio, String> exacta = (s, raw) -> {
            String filtroDigitos = soloDigitos(raw);
            return !filtroDigitos.isEmpty() && soloDigitos(s.getNumIdentidad()).equals(filtroDigitos);
        };
        return new BuscadorCombo<>(txtFiltro, combo, lblCoincidencias, pred, exacta);
    }

    /**
     * Configura búsqueda en vivo para un {@code ComboBox<PlanMembresia>} por miembro, nombre de plan o ID de membresía.
     */
    public static BuscadorCombo<PlanMembresia> paraMembresias(TextField txtFiltro, ComboBox<PlanMembresia> combo, Label lblCoincidencias) {
        BiPredicate<PlanMembresia, String> pred = (pm, raw) -> {
            String filtroNorm = normalizar(raw);
            String nombreNorm = normalizar(pm.getNombreSocio());
            String planNorm = normalizar(pm.getTipoMembresiaDesc());
            String idTexto = String.valueOf(pm.getIdMembresia());
            return nombreNorm.contains(filtroNorm)
                    || planNorm.contains(filtroNorm)
                    || idTexto.equals(filtroNorm.replace("#", ""));
        };
        return new BuscadorCombo<>(txtFiltro, combo, lblCoincidencias, pred, null);
    }

    private static String normalizar(String valor) {
        if (valor == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinAcentos.trim().toLowerCase();
    }

    private static String soloDigitos(String valor) {
        return valor != null ? valor.replaceAll("[^0-9]", "") : "";
    }
}
