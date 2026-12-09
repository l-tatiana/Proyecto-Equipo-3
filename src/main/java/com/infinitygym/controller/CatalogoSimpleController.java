package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.model.CatalogoItem;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.ValidacionUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.sql.SQLException;

public class CatalogoSimpleController implements Refrescable {

    @FXML private Label lblTituloForm;
    @FXML private CheckBox chkMostrarInactivos;
    @FXML private TextField txtDescripcion;
    @FXML private Button btnGuardar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnEstado;
    @FXML private TableView<CatalogoItem> tblCatalogo;
    @FXML private TableColumn<CatalogoItem, Number> colId;
    @FXML private TableColumn<CatalogoItem, String> colDescripcion;
    @FXML private TableColumn<CatalogoItem, String> colEstado;

    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private CatalogoDAO.TipoCatalogoSimple tipoActual;
    private CatalogoItem seleccionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colDescripcion.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Node icono = crearIconoSegunCatalogo(item);
                    Label lbl = new Label(item);
                    lbl.setStyle("-fx-text-fill: #F5F3FF; -fx-font-weight: 600;");
                    HBox box = new HBox(10, icono, lbl);
                    box.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(box);
                    setText(null);
                }
            }
        });
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colEstado.setCellFactory(col -> crearCeldaEstado());

        MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.SAVE, 15, "#FFFFFF");
        MaterialIcons.aplicarIconoBoton(btnLimpiar, MaterialIcons.CLEAR, 14, "#E6E0F8");
        actualizarBotonEstado(true);

        tblCatalogo.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            seleccionado = newV;
            if (newV != null) {
                txtDescripcion.setText(newV.getDescripcion());
                btnGuardar.setText("Actualizar");
                MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.EDIT, 15, "#FFFFFF");
                actualizarBotonEstado(newV.isActivo());
            } else {
                handleLimpiar();
            }
        });
    }

    public void configurarCatalogo(CatalogoDAO.TipoCatalogoSimple tipo, String titulo) {
        this.tipoActual = tipo;
        lblTituloForm.setText(titulo);
        aplicarIconoTituloCatalogo(tipo);
        handleLimpiar();
        cargarDatos();
    }

    private void aplicarIconoTituloCatalogo(CatalogoDAO.TipoCatalogoSimple tipo) {
        if (tipo == null) return;
        switch (tipo) {
            case SEXO -> MaterialIcons.aplicarIconoLabel(lblTituloForm, MaterialIcons.GENDER, 20, "#C084FC");
            case ROL -> MaterialIcons.aplicarIconoLabel(lblTituloForm, MaterialIcons.ROLE, 20, "#F5B041");
            case METODO_PAGO -> MaterialIcons.aplicarIconoLabel(lblTituloForm, MaterialIcons.PAYMENT_METHOD, 20, "#34D399");
            case CATEGORIA_PRODUCTO -> MaterialIcons.aplicarIconoLabel(lblTituloForm, MaterialIcons.CATEGORY, 20, "#38BDF8");
        }
    }

    private Node crearIconoSegunCatalogo(String texto) {
        if (tipoActual == null) {
            return MaterialIcons.crearIcono(MaterialIcons.TAG, 17, "#C084FC");
        }
        return switch (tipoActual) {
            case SEXO -> MaterialIcons.crearIconoSexo(texto, 18);
            case ROL -> MaterialIcons.crearIconoRol(texto, 18);
            case METODO_PAGO -> MaterialIcons.crearIconoMetodoPago(texto, 18);
            case CATEGORIA_PRODUCTO -> MaterialIcons.crearIconoCategoriaProducto(texto, 18);
        };
    }

    @Override
    public void refrescarVista() {
        cargarDatos();
    }

    @FXML
    public void cargarDatos() {
        if (tipoActual == null) return;
        try {
            var lista = catalogoDAO.listarSimple(tipoActual, chkMostrarInactivos.isSelected());
            tblCatalogo.setItems(FXCollections.observableArrayList(lista));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", "No se pudo cargar el catálogo: " + e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        String desc = txtDescripcion.getText() != null ? txtDescripcion.getText().trim() : "";
        if (desc.isEmpty() || !ValidacionUtil.contieneLetras(desc)) {
            AlertUtil.mostrarAdvertencia("Validación", "Ingresa una descripción válida con letras.");
            return;
        }
        int maxLen = obtenerLongitudMaxima(tipoActual);
        if (ValidacionUtil.excedeLongitud(desc, maxLen)) {
            AlertUtil.mostrarAdvertencia("Texto demasiado largo",
                    "La descripción para este catálogo no puede superar " + maxLen + " caracteres.");
            return;
        }
        try {
            if (seleccionado == null) {
                catalogoDAO.insertarSimple(tipoActual, desc);
                AlertUtil.mostrarExito("Registrado", "Registro agregado exitosamente mediante procedimiento almacenado.");
            } else {
                catalogoDAO.actualizarSimple(tipoActual, seleccionado.getId(), desc);
                AlertUtil.mostrarExito("Actualizado", "Registro actualizado correctamente.");
            }
            handleLimpiar();
            cargarDatos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error al guardar", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarEstado() {
        if (seleccionado == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona un registro de la tabla.");
            return;
        }
        boolean reactivar = !seleccionado.isActivo();
        String accion = reactivar ? "reactivar" : "eliminar lógicamente (desactivar)";
        if (!AlertUtil.confirmar("Confirmar acción", "¿Deseas " + accion + " '" + seleccionado.getDescripcion() + "'?")) {
            return;
        }
        try {
            catalogoDAO.cambiarEstadoSimple(tipoActual, seleccionado.getId(), reactivar);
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
        tblCatalogo.getSelectionModel().clearSelection();
        btnGuardar.setText("Guardar");
        MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.SAVE, 15, "#FFFFFF");
        actualizarBotonEstado(true);
    }

    private int obtenerLongitudMaxima(CatalogoDAO.TipoCatalogoSimple tipo) {
        if (tipo == null) return 40;
        return switch (tipo) {
            case SEXO -> 9;
            case METODO_PAGO -> 15;
            case ROL -> 20;
            case CATEGORIA_PRODUCTO -> 40;
        };
    }

    private void actualizarBotonEstado(boolean esActivo) {
        btnEstado.getStyleClass().removeAll("btn-danger", "btn-success");
        if (esActivo) {
            btnEstado.setText("Eliminar (Lógico)");
            btnEstado.getStyleClass().add("btn-danger");
            MaterialIcons.aplicarIconoBoton(btnEstado, MaterialIcons.DELETE, 15, "#FCA5A5");
        } else {
            btnEstado.setText("Reactivar");
            btnEstado.getStyleClass().add("btn-success");
            MaterialIcons.aplicarIconoBoton(btnEstado, MaterialIcons.RESTORE, 15, "#5EEAD4");
        }
    }

    public static <T> TableCell<T, String> crearCeldaEstado() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    boolean activo = "Activo".equalsIgnoreCase(item);
                    Label pill = new Label(item);
                    pill.setGraphic(MaterialIcons.crearIcono(
                            activo ? MaterialIcons.CHECK_CIRCLE : MaterialIcons.BLOCK_DENIED,
                            13,
                            activo ? "#5EEAD4" : "#FCA5A5"
                    ));
                    pill.setGraphicTextGap(5);
                    pill.getStyleClass().add(activo ? "badge-active" : "badge-inactive");
                    setGraphic(pill);
                    setText(null);
                }
            }
        };
    }
}
