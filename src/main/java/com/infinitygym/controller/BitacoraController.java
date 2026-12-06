package com.infinitygym.controller;

import com.infinitygym.dao.BitacoraDAO;
import com.infinitygym.model.BitacoraAuditoria;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.ReportePDFService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class BitacoraController implements Refrescable {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML private TextField txtBuscar;
    @FXML private TableView<BitacoraAuditoria> tblBitacora;
    @FXML private TableColumn<BitacoraAuditoria, Number> colId;
    @FXML private TableColumn<BitacoraAuditoria, String> colFecha, colUsuario, colTabla, colAccion, colDescripcion;

    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdBitacora()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaHora() != null ? c.getValue().getFechaHora().format(FMT) : "—"));
        colFecha.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.CLOCK, 14, "#93C5FD")));
        colUsuario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsuarioNombre()));
        colUsuario.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.STAFF, 15, "#C4B5FD")));
        colTabla.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTablaAfectada()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colAccion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccion()));
        colAccion.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label pill = new Label(item);
                    String up = item.toUpperCase();
                    if (up.contains("ELIMINADO")) {
                        pill.getStyleClass().add("badge-inactive");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.DELETE, 13, "#FCA5A5"));
                    } else if (up.contains("LOGIN") || up.contains("LOGOUT")) {
                        pill.getStyleClass().add("badge-active");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.LOGIN_KEY, 13, "#5EEAD4"));
                    } else if (up.contains("REACTIVAR")) {
                        pill.getStyleClass().add("badge-active");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.RESTORE, 13, "#5EEAD4"));
                    } else if (up.contains("INSERT")) {
                        pill.getStyleClass().add("badge-active");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.ADD, 13, "#5EEAD4"));
                    } else if (up.contains("UPDATE")) {
                        pill.getStyleClass().add("badge-warning");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.EDIT, 13, "#FDE047"));
                    } else if (up.contains("CHECK")) {
                        pill.getStyleClass().add("badge-info");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.CHECK_IN, 13, "#E9D5FF"));
                    } else {
                        pill.getStyleClass().add("badge-info");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.AUDIT, 13, "#E9D5FF"));
                    }
                    pill.setGraphicTextGap(5);
                    setGraphic(pill);
                    setText(null);
                }
            }
        });

        cargarDatos();
    }

    @Override
    public void refrescarVista() {
        cargarDatos();
    }

    @FXML
    public void cargarDatos() {
        try {
            tblBitacora.setItems(FXCollections.observableArrayList(
                    bitacoraDAO.listar(txtBuscar.getText(), 250)));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleExportarPdf() {
        ReportePDFService pdf = new ReportePDFService();
        ReportePDFService.exportarConDialogo("Bitacora_Auditoria", "Bitácora de Auditoría",
                pdf::generarReporteBitacora);
    }
}
