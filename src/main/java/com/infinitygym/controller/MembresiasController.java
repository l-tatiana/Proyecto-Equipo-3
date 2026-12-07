package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.dao.MembresiaDAO;
import com.infinitygym.dao.SocioDAO;
import com.infinitygym.model.PlanMembresia;
import com.infinitygym.model.Socio;
import com.infinitygym.model.TipoMembresia;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.ReportePDFService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;

public class MembresiasController implements Refrescable {

    @FXML private TextField txtBuscar;
    @FXML private CheckBox chkMostrarInactivos;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private ComboBox<TipoMembresia> cmbTipoMembresia;
    @FXML private DatePicker dpFechaInicio, dpFechaFin;
    @FXML private Button btnGuardar, btnRenovar, btnEstado;

    @FXML private TableView<PlanMembresia> tblMembresias;
    @FXML private TableColumn<PlanMembresia, Number> colId;
    @FXML private TableColumn<PlanMembresia, String> colSocio, colPlan, colInicio, colFin, colVigencia, colEstado;

    private final MembresiaDAO membresiaDAO = new MembresiaDAO();
    private final SocioDAO socioDAO = new SocioDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private PlanMembresia seleccionada;

    @FXML
    public void initialize() {
        dpFechaInicio.setValue(LocalDate.now());
        MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.SAVE, 15, "#FFFFFF");
        MaterialIcons.aplicarIconoBoton(btnRenovar, MaterialIcons.REFRESH, 15, "#5EEAD4");
        btnRenovar.setDisable(true);
        actualizarBtnEstado(true);

        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdMembresia()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreSocio()));
        colSocio.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.STAFF, 15, "#C084FC")));
        colPlan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoMembresiaDesc()));
        colPlan.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoMembresia(desc, 16)));
        colInicio.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaInicio() != null ? c.getValue().getFechaInicio().toString() : "—"));
        colInicio.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.CALENDAR, 14, "#93C5FD")));
        colFin.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaFin() != null ? c.getValue().getFechaFin().toString() : "—"));
        colFin.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.CALENDAR, 14, "#F5B041")));
        colVigencia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVigenciaTexto()));
        colVigencia.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label pill = new Label(item);
                    if (item.startsWith("Vigente")) {
                        pill.getStyleClass().add("badge-active");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.CHECK_CIRCLE, 13, "#5EEAD4"));
                    } else if (item.startsWith("Por vencer")) {
                        pill.getStyleClass().add("badge-warning");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.WARNING, 13, "#FDE047"));
                    } else {
                        pill.getStyleClass().add("badge-inactive");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.BLOCK_DENIED, 13, "#FCA5A5"));
                    }
                    pill.setGraphicTextGap(5);
                    setGraphic(pill);
                    setText(null);
                }
            }
        });
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblMembresias.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            seleccionada = n;
            if (n != null) {
                cmbSocio.getItems().stream().filter(s -> s.getIdSocio() == n.getIdSocio()).findFirst().ifPresent(cmbSocio::setValue);
                cmbTipoMembresia.getItems().stream().filter(t -> t.getIdTipoMembresia() == n.getIdTipoMembresia()).findFirst().ifPresent(cmbTipoMembresia::setValue);
                dpFechaInicio.setValue(n.getFechaInicio());
                dpFechaFin.setValue(n.getFechaFin());
                btnGuardar.setText("Actualizar Membresía");
                btnRenovar.setDisable(false);
                actualizarBtnEstado(n.isActivo());
            } else {
                handleLimpiar();
            }
        });

        cargarCombos();
        cargarDatos();
    }

    @Override
    public void refrescarVista() {
        cargarCombos();
        cargarDatos();
    }

    private void cargarCombos() {
        try {
            cmbSocio.setItems(FXCollections.observableArrayList(socioDAO.listar("", false)));
            cmbTipoMembresia.setItems(FXCollections.observableArrayList(catalogoDAO.listarTiposMembresia(false)));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", "No se pudieron cargar socios o tipos de membresía: " + e.getMessage());
        }
    }

    @FXML
    private void recalcularFechaFin() {
        TipoMembresia tipo = cmbTipoMembresia.getValue();
        LocalDate inicio = dpFechaInicio.getValue();
        if (tipo != null && inicio != null) {
            dpFechaFin.setValue(inicio.plusDays(tipo.getDuracionDias()));
        }
    }

    @FXML
    public void cargarDatos() {
        try {
            tblMembresias.setItems(FXCollections.observableArrayList(
                    membresiaDAO.listarPlanes(txtBuscar.getText(), chkMostrarInactivos.isSelected())));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        if (cmbSocio.getValue() == null || cmbTipoMembresia.getValue() == null || dpFechaInicio.getValue() == null) {
            AlertUtil.mostrarAdvertencia("Validación", "Selecciona socio, tipo de membresía y fecha de inicio.");
            return;
        }
        try {
            LocalDate inicio = dpFechaInicio.getValue();
            LocalDate fin = dpFechaFin.getValue() != null
                    ? dpFechaFin.getValue()
                    : inicio.plusDays(cmbTipoMembresia.getValue().getDuracionDias());

            if (seleccionada == null) {
                int idSocio = cmbSocio.getValue().getIdSocio();
                TipoMembresia tipo = cmbTipoMembresia.getValue();
                PlanMembresia activaExistente = membresiaDAO.listarPlanes("", false).stream()
                        .filter(pm -> pm.getIdSocio() == idSocio && pm.isActivo() && pm.getDiasRestantes() >= 0)
                        .findFirst()
                        .orElse(null);

                if (activaExistente != null) {
                    if (activaExistente.getDiasRestantes() <= 7) {
                        boolean renovar = AlertUtil.confirmar("Membresía por vencer",
                                "El socio " + cmbSocio.getValue().getNombreCompleto()
                                        + " ya tiene la membresía \"" + activaExistente.getTipoMembresiaDesc()
                                        + "\" por vencer el " + activaExistente.getFechaFin()
                                        + " (" + activaExistente.getDiasRestantes() + " días).\n\n"
                                        + "¿Deseas renovarla con el plan \"" + tipo.getDescripcion()
                                        + "\" en lugar de asignar otra?");
                        if (renovar) {
                            membresiaDAO.renovarPlan(activaExistente.getIdMembresia(), tipo.getIdTipoMembresia());
                            AlertUtil.mostrarExito("Renovada", "La membresía fue renovada correctamente.");
                            handleLimpiar();
                            cargarDatos();
                        }
                    } else {
                        AlertUtil.mostrarAdvertencia("Membresía activa existente",
                                "El socio " + cmbSocio.getValue().getNombreCompleto()
                                        + " ya tiene una membresía activa (\"" + activaExistente.getTipoMembresiaDesc()
                                        + "\", vence el " + activaExistente.getFechaFin() + ").\n\n"
                                        + "No se pueden asignar dos membresías activas a la misma persona.");
                    }
                    return;
                }

                membresiaDAO.insertarPlan(tipo.getIdTipoMembresia(), inicio, fin, idSocio);
                AlertUtil.mostrarExito("Registrada", "Plan de membresía asignado correctamente.");
            } else {
                membresiaDAO.actualizarPlan(seleccionada.getIdMembresia(), cmbTipoMembresia.getValue().getIdTipoMembresia(), inicio, fin, cmbSocio.getValue().getIdSocio());
                AlertUtil.mostrarExito("Actualizada", "Plan de membresía actualizado.");
            }
            handleLimpiar();
            cargarDatos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleRenovar() {
        if (seleccionada == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona en la tabla la membresía que deseas renovar.");
            return;
        }
        TipoMembresia tipo = cmbTipoMembresia.getValue() != null
                ? cmbTipoMembresia.getValue()
                : cmbTipoMembresia.getItems().stream()
                        .filter(t -> t.getIdTipoMembresia() == seleccionada.getIdTipoMembresia())
                        .findFirst()
                        .orElse(null);
        if (tipo == null) {
            AlertUtil.mostrarAdvertencia("Validación", "Selecciona el tipo de membresía para renovar.");
            return;
        }

        String detalle;
        if (seleccionada.isActivo() && seleccionada.getDiasRestantes() > 7) {
            detalle = "La membresía de " + seleccionada.getNombreSocio() + " aún tiene "
                    + seleccionada.getDiasRestantes() + " días vigentes (vence el " + seleccionada.getFechaFin() + ").\n"
                    + "¿Deseas renovarla de todos modos sumando " + tipo.getDuracionDias()
                    + " días con el plan \"" + tipo.getDescripcion() + "\"?";
        } else if (seleccionada.isActivo() && seleccionada.getDiasRestantes() >= 0) {
            detalle = "¿Renovar la membresía de " + seleccionada.getNombreSocio()
                    + " (por vencer el " + seleccionada.getFechaFin() + ") sumando "
                    + tipo.getDuracionDias() + " días con el plan \"" + tipo.getDescripcion() + "\"?";
        } else {
            detalle = "¿Renovar la membresía de " + seleccionada.getNombreSocio()
                    + " a partir de hoy por " + tipo.getDuracionDias()
                    + " días con el plan \"" + tipo.getDescripcion() + "\"?";
        }

        if (!AlertUtil.confirmar("Renovar Membresía", detalle)) {
            return;
        }
        try {
            membresiaDAO.renovarPlan(seleccionada.getIdMembresia(), tipo.getIdTipoMembresia());
            AlertUtil.mostrarExito("Renovada", "Membresía #" + seleccionada.getIdMembresia() + " renovada correctamente.");
            handleLimpiar();
            cargarDatos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarEstado() {
        if (seleccionada == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona una membresía.");
            return;
        }
        boolean activar = !seleccionada.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar " : "¿Eliminar lógicamente ") + "membresía #" + seleccionada.getIdMembresia() + "?")) {
            return;
        }
        try {
            membresiaDAO.cambiarEstadoPlan(seleccionada.getIdMembresia(), activar);
            handleLimpiar();
            cargarDatos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        seleccionada = null;
        cmbSocio.setValue(null);
        cmbTipoMembresia.setValue(null);
        dpFechaInicio.setValue(LocalDate.now());
        dpFechaFin.setValue(null);
        tblMembresias.getSelectionModel().clearSelection();
        btnGuardar.setText("Asignar Membresía");
        btnRenovar.setDisable(true);
        actualizarBtnEstado(true);
    }

    @FXML
    private void handleExportarPdf() {
        ReportePDFService pdf = new ReportePDFService();
        ReportePDFService.exportarConDialogo("Membresias", "Reporte de Membresías",
                f -> pdf.generarReporteMembresias(f, chkMostrarInactivos.isSelected()));
    }

    private void actualizarBtnEstado(boolean activo) {
        btnEstado.getStyleClass().removeAll("btn-danger", "btn-success");
        btnEstado.setText(activo ? "Eliminar (Lógico)" : "Reactivar");
        btnEstado.getStyleClass().add(activo ? "btn-danger" : "btn-success");
        MaterialIcons.aplicarIconoBoton(btnEstado,
                activo ? MaterialIcons.DELETE : MaterialIcons.RESTORE,
                15,
                activo ? "#FCA5A5" : "#5EEAD4");
    }
}
