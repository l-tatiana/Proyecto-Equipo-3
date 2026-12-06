package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.dao.ProductoVentaDAO;
import com.infinitygym.model.CatalogoItem;
import com.infinitygym.model.Producto;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.ReportePDFService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;

public class ProductosController implements Refrescable {

    @FXML private TextField txtBuscar, txtCodigo, txtNombre, txtPrecio, txtStock, txtStockMin;
    @FXML private ComboBox<CatalogoItem> cmbCategoria;
    @FXML private CheckBox chkMostrarInactivos;
    @FXML private Button btnGuardar, btnEstado;
    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, String> colCodigo, colNombre, colCategoria, colPrecio, colStock, colEstado;

    private final ProductoVentaDAO productoDAO = new ProductoVentaDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private Producto seleccionado;

    @FXML
    public void initialize() {
        MaterialIcons.configurarComboConIcono(cmbCategoria, desc -> MaterialIcons.crearIconoCategoriaProducto(desc, 16));
        MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.SAVE, 15, "#FFFFFF");
        actualizarBtnEstado(true);

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoriaNombre()));
        colCategoria.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoCategoriaProducto(desc, 16)));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getPrecio())));
        colStock.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStockActual() + " / mín " + c.getValue().getStockMinimo()));
        colStock.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Producto p = getTableView().getItems().get(getIndex());
                    Label lbl = new Label(item);
                    lbl.setGraphic(MaterialIcons.crearIcono(
                            p.isStockBajo() ? MaterialIcons.WARNING : MaterialIcons.INVENTORY,
                            13,
                            p.isStockBajo() ? "#FDE047" : "#E9D5FF"
                    ));
                    lbl.setGraphicTextGap(5);
                    lbl.getStyleClass().add(p.isStockBajo() ? "badge-warning" : "badge-info");
                    setGraphic(lbl);
                    setText(null);
                }
            }
        });
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            seleccionado = n;
            if (n != null) {
                txtCodigo.setText(n.getCodigo());
                txtNombre.setText(n.getNombre());
                txtPrecio.setText(n.getPrecio().toPlainString());
                txtStock.setText(String.valueOf(n.getStockActual()));
                txtStockMin.setText(String.valueOf(n.getStockMinimo()));
                cmbCategoria.getItems().stream()
                        .filter(cat -> cat.getId() == n.getIdCategoria())
                        .findFirst().ifPresent(cmbCategoria::setValue);
                btnGuardar.setText("Actualizar Producto");
                actualizarBtnEstado(n.isActivo());
            } else {
                handleLimpiar();
            }
        });

        cargarCategorias();
        cargarDatos();
    }

    @Override
    public void refrescarVista() {
        cargarCategorias();
        cargarDatos();
    }

    private void cargarCategorias() {
        try {
            cmbCategoria.setItems(FXCollections.observableArrayList(
                    catalogoDAO.listarSimple(CatalogoDAO.TipoCatalogoSimple.CATEGORIA_PRODUCTO, false)));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", "No se pudieron cargar categorías: " + e.getMessage());
        }
    }

    @FXML
    public void cargarDatos() {
        try {
            tblProductos.setItems(FXCollections.observableArrayList(
                    productoDAO.listarProductos(txtBuscar.getText(), chkMostrarInactivos.isSelected())));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            if (txtCodigo.getText().isBlank() || txtNombre.getText().isBlank() || cmbCategoria.getValue() == null) {
                AlertUtil.mostrarAdvertencia("Validación", "Código, nombre y categoría son obligatorios.");
                return;
            }
            Producto p = seleccionado != null ? seleccionado : new Producto();
            p.setCodigo(txtCodigo.getText().trim());
            p.setNombre(txtNombre.getText().trim());
            p.setIdCategoria(cmbCategoria.getValue().getId());
            p.setPrecio(new BigDecimal(txtPrecio.getText().trim()));
            p.setStockActual(Integer.parseInt(txtStock.getText().trim()));
            p.setStockMinimo(Integer.parseInt(txtStockMin.getText().trim()));

            if (seleccionado == null) {
                productoDAO.insertarProducto(p);
                AlertUtil.mostrarExito("Guardado", "Producto e inventario registrados.");
            } else {
                productoDAO.actualizarProducto(p);
                AlertUtil.mostrarExito("Actualizado", "Producto e inventario actualizados.");
            }
            handleLimpiar();
            cargarDatos();
        } catch (NumberFormatException e) {
            AlertUtil.mostrarAdvertencia("Formato inválido", "Verifica precio, stock actual y stock mínimo.");
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarEstado() {
        if (seleccionado == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona un producto.");
            return;
        }
        boolean activar = !seleccionado.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar " : "¿Eliminar lógicamente ") + seleccionado.getNombre() + "?")) {
            return;
        }
        try {
            productoDAO.cambiarEstadoProducto(seleccionado.getIdProducto(), activar);
            handleLimpiar();
            cargarDatos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        seleccionado = null;
        txtCodigo.clear();
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        txtStockMin.clear();
        cmbCategoria.setValue(null);
        tblProductos.getSelectionModel().clearSelection();
        btnGuardar.setText("Guardar Producto");
        actualizarBtnEstado(true);
    }

    @FXML
    private void handleExportarPdf() {
        ReportePDFService pdf = new ReportePDFService();
        ReportePDFService.exportarConDialogo("Inventario", "Reporte de Inventario",
                f -> pdf.generarReporteInventario(f, chkMostrarInactivos.isSelected()));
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
