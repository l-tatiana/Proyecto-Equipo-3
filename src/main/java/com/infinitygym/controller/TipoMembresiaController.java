package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.model.TipoMembresia;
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

import java.math.BigDecimal;
import java.sql.SQLException;

public class TipoMembresiaController implements Refrescable {

    @FXML private CheckBox chkMostrarInactivos;
    @FXML private TextField txtDescripcion, txtDuracion, txtPrecio, txtDescuento;
    @FXML private Button btnGuardar, btnEstado;
    @FXML private TableView<TipoMembresia> tblTipos;
    @FXML private TableColumn<TipoMembresia, Number> colId, colDuracion;
    @FXML private TableColumn<TipoMembresia, String> colDesc, colPrecio, colDescuento, colFinal, colEstado;

    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private TipoMembresia seleccionado;

    @FXML
    public void initialize() {
        MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.SAVE, 15, "#FFFFFF");
        actualizarBtnEstado(true);

        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdTipoMembresia()));
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colDesc.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoMembresia(desc, 16)));
        colDuracion.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getDuracionDias()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getPrecio())));
        colDescuento.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getDescuento())));
        colFinal.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getPrecioFinal())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblTipos.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            seleccionado = n;
            if (n != null) {
                txtDescripcion.setText(n.getDescripcion());
                txtDuracion.setText(String.valueOf(n.getDuracionDias()));
                txtPrecio.setText(n.getPrecio().toPlainString());
                txtDescuento.setText(n.getDescuento().toPlainString());
                btnGuardar.setText("Actualizar Plan");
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
            tblTipos.setItems(FXCollections.observableArrayList(
                    catalogoDAO.listarTiposMembresia(chkMostrarInactivos.isSelected())));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            String desc = txtDescripcion.getText().trim();
            if (desc.isEmpty() || !ValidacionUtil.contieneLetras(desc) || ValidacionUtil.excedeLongitud(desc, 50)) {
                AlertUtil.mostrarAdvertencia("Validación",
                        "Ingresa un nombre de plan válido (con letras y máximo 50 caracteres).");
                return;
            }
            int dias = Integer.parseInt(txtDuracion.getText().trim());
            BigDecimal precio = new BigDecimal(txtPrecio.getText().trim());
            BigDecimal descMonto = txtDescuento.getText().trim().isEmpty()
                    ? BigDecimal.ZERO : new BigDecimal(txtDescuento.getText().trim());

            if (dias <= 0) {
                AlertUtil.mostrarAdvertencia("Duración inválida", "La duración debe ser mayor a 0 días.");
                return;
            }
            if (!ValidacionUtil.esMontoValido(precio, false)) {
                AlertUtil.mostrarAdvertencia("Precio inválido",
                        "El precio del plan debe ser mayor a $0.00 y no superar $99,999,999.99.");
                return;
            }
            if (!ValidacionUtil.esMontoValido(descMonto, true) || descMonto.compareTo(precio) > 0) {
                AlertUtil.mostrarAdvertencia("Descuento inválido",
                        "El descuento debe ser mayor o igual a $0.00 y no puede superar el precio del plan.");
                return;
            }

            if (seleccionado == null) {
                catalogoDAO.insertarTipoMembresia(desc, dias, precio, descMonto);
                AlertUtil.mostrarExito("Guardado", "Tipo de membresía creado correctamente.");
            } else {
                catalogoDAO.actualizarTipoMembresia(seleccionado.getIdTipoMembresia(), desc, dias, precio, descMonto);
                AlertUtil.mostrarExito("Actualizado", "Tipo de membresía actualizado correctamente.");
            }
            handleLimpiar();
            cargarDatos();
        } catch (NumberFormatException e) {
            AlertUtil.mostrarAdvertencia("Formato inválido", "Verifica que duración, precio y descuento sean números válidos.");
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarEstado() {
        if (seleccionado == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona un plan de la tabla.");
            return;
        }
        boolean activar = !seleccionado.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar " : "¿Eliminar lógicamente ") + seleccionado.getDescripcion() + "?")) {
            return;
        }
        try {
            catalogoDAO.cambiarEstadoTipoMembresia(seleccionado.getIdTipoMembresia(), activar);
            handleLimpiar();
            cargarDatos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        seleccionado = null;
        txtDescripcion.clear();
        txtDuracion.clear();
        txtPrecio.clear();
        txtDescuento.setText("0.00");
        tblTipos.getSelectionModel().clearSelection();
        btnGuardar.setText("Guardar Plan");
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
