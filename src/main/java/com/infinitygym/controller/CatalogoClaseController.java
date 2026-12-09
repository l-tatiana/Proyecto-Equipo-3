package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.model.ClaseGimnasio;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.ValidacionUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class CatalogoClaseController implements Refrescable {

    @FXML private CheckBox chkMostrarInactivos;
    @FXML private TextField txtNombre, txtDescripcion, txtDuracion;
    @FXML private Button btnGuardar, btnEstado;
    @FXML private TableView<ClaseGimnasio> tblClases;
    @FXML private TableColumn<ClaseGimnasio, Number> colId, colDuracion;
    @FXML private TableColumn<ClaseGimnasio, String> colNombre, colDescripcion, colEstado;

    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private ClaseGimnasio seleccionada;

    @FXML
    public void initialize() {
        MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.SAVE, 15, "#FFFFFF");
        actualizarBtnEstado(true);

        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdClase()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colNombre.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                nombre -> MaterialIcons.crearIconoClase(nombre, 16)));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colDuracion.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getDuracionMin()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblClases.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            seleccionada = n;
            if (n != null) {
                txtNombre.setText(n.getNombre());
                txtDescripcion.setText(n.getDescripcion());
                txtDuracion.setText(String.valueOf(n.getDuracionMin()));
                btnGuardar.setText("Actualizar Clase");
                actualizarBtnEstado(n.isActivo());
            } else {
                handleLimpiar();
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
            tblClases.setItems(FXCollections.observableArrayList(
                    catalogoDAO.listarClases(chkMostrarInactivos.isSelected())));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            String nombre = txtNombre.getText().trim();
            String desc = txtDescripcion.getText().trim();
            if (nombre.isEmpty() || desc.isEmpty()) {
                AlertUtil.mostrarAdvertencia("Validación", "Nombre y descripción son obligatorios.");
                return;
            }
            if (!ValidacionUtil.contieneLetras(nombre) || ValidacionUtil.excedeLongitud(nombre, 50)) {
                AlertUtil.mostrarAdvertencia("Nombre inválido",
                        "El nombre de la clase debe contener letras y máximo 50 caracteres.");
                return;
            }
            if (ValidacionUtil.excedeLongitud(desc, 200)) {
                AlertUtil.mostrarAdvertencia("Descripción demasiado larga",
                        "La descripción no puede superar 200 caracteres.");
                return;
            }
            int min = Integer.parseInt(txtDuracion.getText().trim());
            if (min <= 0 || min > 600) {
                AlertUtil.mostrarAdvertencia("Duración inválida",
                        "La duración debe estar entre 1 y 600 minutos.");
                return;
            }
            if (seleccionada == null) {
                catalogoDAO.insertarClase(nombre, desc, min);
                AlertUtil.mostrarExito("Guardado", "Clase registrada correctamente.");
            } else {
                catalogoDAO.actualizarClase(seleccionada.getIdClase(), nombre, desc, min);
                AlertUtil.mostrarExito("Actualizado", "Clase actualizada correctamente.");
            }
            handleLimpiar();
            cargarDatos();
        } catch (NumberFormatException e) {
            AlertUtil.mostrarAdvertencia("Formato inválido", "La duración debe ser un número entero.");
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarEstado() {
        if (seleccionada == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona una clase.");
            return;
        }
        boolean activar = !seleccionada.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar " : "¿Eliminar lógicamente ") + seleccionada.getNombre() + "?")) {
            return;
        }
        try {
            catalogoDAO.cambiarEstadoClase(seleccionada.getIdClase(), activar);
            handleLimpiar();
            cargarDatos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        seleccionada = null;
        txtNombre.clear();
        txtDescripcion.clear();
        txtDuracion.clear();
        tblClases.getSelectionModel().clearSelection();
        btnGuardar.setText("Guardar Clase");
        actualizarBtnEstado(true);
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
