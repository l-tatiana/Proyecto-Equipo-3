package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.dao.ProductoVentaDAO;
import com.infinitygym.model.CatalogoItem;
import com.infinitygym.model.MovimientoInventario;
import com.infinitygym.model.Producto;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.ReportePDFService;
import com.infinitygym.util.SessionManager;
import com.infinitygym.util.ValidacionUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class ProductosController implements Refrescable {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private Tab tabProductos, tabMovimientos;
    @FXML private TextField txtBuscar, txtCodigo, txtNombre, txtPrecio, txtStock, txtStockMin;
    @FXML private ComboBox<CatalogoItem> cmbCategoria;
    @FXML private CheckBox chkMostrarInactivos;
    @FXML private Button btnGuardar, btnEstado;
    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, String> colCodigo, colNombre, colCategoria, colPrecio, colStock, colEstado;

    // Tab 2: Movimientos y Ajuste de Stock
    @FXML private ComboBox<Producto> cmbProductoAjuste, cmbFiltroProductoMov;
    @FXML private ComboBox<String> cmbTipoMovimiento;
    @FXML private TextField txtCantidadAjuste, txtMotivoAjuste;
    @FXML private Button btnRegistrarAjuste;
    @FXML private TableView<MovimientoInventario> tblMovimientos;
    @FXML private TableColumn<MovimientoInventario, Number> colMovId, colMovCantidad;
    @FXML private TableColumn<MovimientoInventario, String> colMovFecha, colMovProducto, colMovTipo, colMovMotivo;

    private final ProductoVentaDAO productoDAO = new ProductoVentaDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private Producto seleccionado;

    @FXML
    public void initialize() {
        if (tabProductos != null) {
            tabProductos.setGraphic(MaterialIcons.crearIcono(MaterialIcons.INVENTORY, 16, "#F5B041"));
        }
        if (tabMovimientos != null) {
            tabMovimientos.setGraphic(MaterialIcons.crearIcono(MaterialIcons.REFRESH, 16, "#C084FC"));
        }
        MaterialIcons.configurarComboConIcono(cmbCategoria, desc -> MaterialIcons.crearIconoCategoriaProducto(desc, 16));
        MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.SAVE, 15, "#FFFFFF");
        if (btnRegistrarAjuste != null) {
            MaterialIcons.aplicarIconoBoton(btnRegistrarAjuste, MaterialIcons.SAVE, 15, "#FFFFFF");
        }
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

        configurarTablaMovimientos();
        cargarCategorias();
        cargarDatos();
        cargarMovimientos();
    }

    private void configurarTablaMovimientos() {
        if (cmbTipoMovimiento != null) {
            cmbTipoMovimiento.setItems(FXCollections.observableArrayList("ENTRADA", "SALIDA"));
            cmbTipoMovimiento.setValue("ENTRADA");
        }
        if (tblMovimientos == null) {
            return;
        }
        colMovId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdMovimiento()));
        colMovFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFecha() != null ? c.getValue().getFecha().format(FMT) : "—"));
        colMovProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductoNombre()));
        colMovCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()));
        colMovMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
        colMovTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMovTipo.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    boolean entrada = "ENTRADA".equalsIgnoreCase(item);
                    Label pill = new Label(item.toUpperCase());
                    pill.setGraphic(MaterialIcons.crearIcono(
                            entrada ? MaterialIcons.CHECK_CIRCLE : MaterialIcons.WARNING,
                            13,
                            entrada ? "#5EEAD4" : "#FCA5A5"
                    ));
                    pill.setGraphicTextGap(5);
                    pill.getStyleClass().add(entrada ? "badge-active" : "badge-inactive");
                    setGraphic(pill);
                    setText(null);
                }
            }
        });
    }

    @Override
    public void refrescarVista() {
        cargarCategorias();
        cargarDatos();
        cargarMovimientos();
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
            var lista = productoDAO.listarProductos(txtBuscar.getText(), chkMostrarInactivos.isSelected());
            tblProductos.setItems(FXCollections.observableArrayList(lista));
            var activos = FXCollections.observableArrayList(productoDAO.listarProductos("", false));
            if (cmbProductoAjuste != null) {
                Producto selAjuste = cmbProductoAjuste.getValue();
                cmbProductoAjuste.setItems(activos);
                if (selAjuste != null) {
                    activos.stream().filter(p -> p.getIdProducto() == selAjuste.getIdProducto())
                            .findFirst().ifPresent(cmbProductoAjuste::setValue);
                }
            }
            if (cmbFiltroProductoMov != null) {
                Producto selFiltro = cmbFiltroProductoMov.getValue();
                cmbFiltroProductoMov.setItems(activos);
                if (selFiltro != null) {
                    activos.stream().filter(p -> p.getIdProducto() == selFiltro.getIdProducto())
                            .findFirst().ifPresent(cmbFiltroProductoMov::setValue);
                }
            }
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    public void cargarMovimientos() {
        if (tblMovimientos == null) {
            return;
        }
        try {
            Producto filtro = cmbFiltroProductoMov != null ? cmbFiltroProductoMov.getValue() : null;
            Integer idProd = filtro != null ? filtro.getIdProducto() : null;
            tblMovimientos.setItems(FXCollections.observableArrayList(
                    productoDAO.listarMovimientosInventario(idProd)));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", "No se pudieron cargar los movimientos: " + e.getMessage());
        }
    }

    @FXML
    private void handleVerTodosMovimientos() {
        if (cmbFiltroProductoMov != null) {
            cmbFiltroProductoMov.setValue(null);
        }
        cargarMovimientos();
    }

    @FXML
    private void handleRegistrarAjuste() {
        if (cmbProductoAjuste.getValue() == null || cmbTipoMovimiento.getValue() == null
                || txtCantidadAjuste.getText().isBlank() || txtMotivoAjuste.getText().isBlank()) {
            AlertUtil.mostrarAdvertencia("Validación", "Selecciona producto, tipo, cantidad y motivo del ajuste.");
            return;
        }
        String motivo = txtMotivoAjuste.getText().trim();
        if (ValidacionUtil.excedeLongitud(motivo, 200)) {
            AlertUtil.mostrarAdvertencia("Texto demasiado largo", "El motivo no puede superar 200 caracteres.");
            return;
        }
        try {
            int cant = Integer.parseInt(txtCantidadAjuste.getText().trim());
            if (cant <= 0) {
                AlertUtil.mostrarAdvertencia("Cantidad inválida", "La cantidad del movimiento debe ser mayor a 0.");
                return;
            }
            Producto prod = cmbProductoAjuste.getValue();
            String tipo = cmbTipoMovimiento.getValue();
            if ("SALIDA".equalsIgnoreCase(tipo) && cant > prod.getStockActual()) {
                AlertUtil.mostrarAdvertencia("Stock insuficiente",
                        "No se pueden retirar " + cant + " unidades de \"" + prod.getNombre()
                                + "\" (stock actual: " + prod.getStockActual() + ").");
                return;
            }
            productoDAO.ajustarInventario(
                    prod.getIdProducto(), tipo, cant, motivo, SessionManager.getInstancia().getIdUsuarioActual());
            AlertUtil.mostrarExito("Movimiento registrado",
                    tipo + " de " + cant + " u. en \"" + prod.getNombre() + "\" aplicada correctamente.");
            handleLimpiarAjuste();
            cargarDatos();
            cargarMovimientos();
        } catch (NumberFormatException e) {
            AlertUtil.mostrarAdvertencia("Formato inválido", "La cantidad debe ser un número entero positivo.");
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleLimpiarAjuste() {
        if (cmbProductoAjuste != null) cmbProductoAjuste.setValue(null);
        if (cmbTipoMovimiento != null) cmbTipoMovimiento.setValue("ENTRADA");
        if (txtCantidadAjuste != null) txtCantidadAjuste.clear();
        if (txtMotivoAjuste != null) txtMotivoAjuste.clear();
    }

    @FXML
    private void handleGuardar() {
        try {
            if (txtCodigo.getText().isBlank() || txtNombre.getText().isBlank() || cmbCategoria.getValue() == null
                    || txtPrecio.getText().isBlank() || txtStock.getText().isBlank() || txtStockMin.getText().isBlank()) {
                AlertUtil.mostrarAdvertencia("Validación", "Código, nombre, categoría, precio y stocks son obligatorios.");
                return;
            }
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            if (ValidacionUtil.excedeLongitud(codigo, 50)) {
                AlertUtil.mostrarAdvertencia("Código demasiado largo", "El código del producto no puede superar 50 caracteres.");
                return;
            }
            if (ValidacionUtil.excedeLongitud(nombre, 45) || !ValidacionUtil.contieneLetras(nombre)) {
                AlertUtil.mostrarAdvertencia("Nombre inválido", "El nombre del producto debe contener letras y máximo 45 caracteres.");
                return;
            }
            BigDecimal precio = new BigDecimal(txtPrecio.getText().trim());
            int stockActual = Integer.parseInt(txtStock.getText().trim());
            int stockMinimo = Integer.parseInt(txtStockMin.getText().trim());
            if (!ValidacionUtil.esMontoValido(precio, false)) {
                AlertUtil.mostrarAdvertencia("Precio inválido", "El precio debe ser mayor a $0.00 y no superar $99,999,999.99.");
                return;
            }
            if (stockActual < 0 || stockMinimo < 0) {
                AlertUtil.mostrarAdvertencia("Stock inválido", "El stock actual y el stock mínimo no pueden ser negativos.");
                return;
            }
            Producto p = seleccionado != null ? seleccionado : new Producto();
            p.setCodigo(codigo);
            p.setNombre(nombre);
            p.setIdCategoria(cmbCategoria.getValue().getId());
            p.setPrecio(precio);
            p.setStockActual(stockActual);
            p.setStockMinimo(stockMinimo);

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
