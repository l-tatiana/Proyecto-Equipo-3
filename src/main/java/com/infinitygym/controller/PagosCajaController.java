package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.dao.MembresiaDAO;
import com.infinitygym.dao.ProductoVentaDAO;
import com.infinitygym.dao.SocioDAO;
import com.infinitygym.model.CatalogoItem;
import com.infinitygym.model.PagoMembresia;
import com.infinitygym.model.PlanMembresia;
import com.infinitygym.model.Producto;
import com.infinitygym.model.Socio;
import com.infinitygym.model.Venta;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.PermisosRol;
import com.infinitygym.util.PermisosRol.Modulo;
import com.infinitygym.util.ReportePDFService;
import com.infinitygym.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class PagosCajaController implements Refrescable {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TabPane tabPaneCaja;
    @FXML private Tab tabPagosMembresia;
    @FXML private Tab tabVentasTienda;

    // Tab 1: Pagos Membresía
    @FXML private CheckBox chkPagosInactivos;
    @FXML private ComboBox<PlanMembresia> cmbMembresia;
    @FXML private ComboBox<CatalogoItem> cmbMetodoPagoMemb;
    @FXML private TextField txtMontoPago, txtPeriodoPago;
    @FXML private Button btnEstadoPago;
    @FXML private TableView<PagoMembresia> tblPagos;
    @FXML private TableColumn<PagoMembresia, Number> colPagoId;
    @FXML private TableColumn<PagoMembresia, String> colPagoFecha, colPagoSocio, colPagoPlan, colPagoMetodo, colPagoMonto, colPagoEstado;

    // Tab 2: Ventas
    @FXML private CheckBox chkVentasInactivas;
    @FXML private ComboBox<Producto> cmbProductoVenta;
    @FXML private TextField txtCantidadVenta;
    @FXML private ComboBox<CatalogoItem> cmbMetodoPagoVenta;
    @FXML private ComboBox<Socio> cmbSocioVenta;
    @FXML private Button btnEstadoVenta;
    @FXML private TableView<Venta> tblVentas;
    @FXML private TableColumn<Venta, Number> colVentaId;
    @FXML private TableColumn<Venta, String> colVentaFecha, colVentaCliente, colVentaEmpleado, colVentaMetodo, colVentaTotal, colVentaEstado;

    private final MembresiaDAO membresiaDAO = new MembresiaDAO();
    private final ProductoVentaDAO productoVentaDAO = new ProductoVentaDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private final SocioDAO socioDAO = new SocioDAO();

    @FXML
    public void initialize() {
        if (tabPagosMembresia != null) {
            tabPagosMembresia.setGraphic(MaterialIcons.crearIcono(MaterialIcons.CARD_MEMBERSHIP, 16, "#F5B041"));
        }
        if (tabVentasTienda != null) {
            tabVentasTienda.setGraphic(MaterialIcons.crearIcono(MaterialIcons.STORE_SELLER, 16, "#C084FC"));
        }
        MaterialIcons.configurarComboConIcono(cmbMetodoPagoMemb, desc -> MaterialIcons.crearIconoMetodoPago(desc, 16));
        MaterialIcons.configurarComboConIcono(cmbMetodoPagoVenta, desc -> MaterialIcons.crearIconoMetodoPago(desc, 16));

        configurarTablas();
        cargarCombos();

        boolean verPagos = PermisosRol.puedeAcceder(Modulo.PAGOS_MEMBRESIA);
        boolean verVentas = PermisosRol.puedeAcceder(Modulo.VENTAS_TIENDA);

        if (!verPagos && tabPaneCaja != null && tabPagosMembresia != null) {
            tabPaneCaja.getTabs().remove(tabPagosMembresia);
        } else {
            cargarPagos();
        }

        if (!verVentas && tabPaneCaja != null && tabVentasTienda != null) {
            tabPaneCaja.getTabs().remove(tabVentasTienda);
        } else {
            cargarVentas();
        }
    }

    private void configurarTablas() {
        colPagoId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdPagoMembresia()));
        colPagoFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaPago() != null ? c.getValue().getFechaPago().format(FMT) : "—"));
        colPagoSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreSocio()));
        colPagoPlan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoMembresiaDesc()));
        colPagoPlan.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoMembresia(desc, 15)));
        colPagoMetodo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodoPagoDesc()));
        colPagoMetodo.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoMetodoPago(desc, 16)));
        colPagoMonto.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getMonto())));
        colPagoEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colPagoEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblPagos.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                btnEstadoPago.getStyleClass().removeAll("btn-danger", "btn-success");
                btnEstadoPago.setText(n.isActivo() ? "Anular Pago (Lógico)" : "Reactivar Pago");
                btnEstadoPago.getStyleClass().add(n.isActivo() ? "btn-danger" : "btn-success");
            }
        });

        colVentaId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdVenta()));
        colVentaFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaHora() != null ? c.getValue().getFechaHora().format(FMT) : "—"));
        colVentaCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreSocio()));
        colVentaEmpleado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEmpleado()));
        colVentaMetodo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodoPagoDesc()));
        colVentaMetodo.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoMetodoPago(desc, 16)));
        colVentaTotal.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getTotal())));
        colVentaEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colVentaEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblVentas.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                btnEstadoVenta.getStyleClass().removeAll("btn-danger", "btn-success");
                btnEstadoVenta.setText(n.isActivo() ? "Anular Venta (Lógico)" : "Reactivar Venta");
                btnEstadoVenta.getStyleClass().add(n.isActivo() ? "btn-danger" : "btn-success");
            }
        });
    }

    @Override
    public void refrescarVista() {
        cargarCombos();
        if (PermisosRol.puedeAcceder(Modulo.PAGOS_MEMBRESIA)) {
            cargarPagos();
        }
        if (PermisosRol.puedeAcceder(Modulo.VENTAS_TIENDA)) {
            cargarVentas();
        }
    }

    private void cargarCombos() {
        try {
            var metodos = FXCollections.observableArrayList(
                    catalogoDAO.listarSimple(CatalogoDAO.TipoCatalogoSimple.METODO_PAGO, false));
            cmbMetodoPagoMemb.setItems(metodos);
            cmbMetodoPagoVenta.setItems(metodos);
            cmbMembresia.setItems(FXCollections.observableArrayList(membresiaDAO.listarPlanes("", false)));
            cmbProductoVenta.setItems(FXCollections.observableArrayList(productoVentaDAO.listarProductos("", false)));
            cmbSocioVenta.setItems(FXCollections.observableArrayList(socioDAO.listar("", false)));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", "Error al cargar listas de caja: " + e.getMessage());
        }
    }

    @FXML
    private void autocompletarMonto() {
        PlanMembresia pm = cmbMembresia.getValue();
        if (pm != null) {
            BigDecimal neto = pm.getPrecio().subtract(pm.getDescuento());
            if (neto.compareTo(BigDecimal.ZERO) < 0) neto = BigDecimal.ZERO;
            txtMontoPago.setText(neto.toPlainString());
        }
    }

    @FXML
    public void cargarPagos() {
        try {
            tblPagos.setItems(FXCollections.observableArrayList(
                    membresiaDAO.listarPagos("", chkPagosInactivos.isSelected())));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleRegistrarPago() {
        if (cmbMembresia.getValue() == null || cmbMetodoPagoMemb.getValue() == null || txtMontoPago.getText().isBlank()) {
            AlertUtil.mostrarAdvertencia("Validación", "Selecciona membresía, método de pago e ingresa el monto.");
            return;
        }
        try {
            BigDecimal monto = new BigDecimal(txtMontoPago.getText().trim());
            int periodo = Integer.parseInt(txtPeriodoPago.getText().trim());
            membresiaDAO.insertarPago(monto, periodo, cmbMetodoPagoMemb.getValue().getId(), cmbMembresia.getValue().getIdMembresia());
            AlertUtil.mostrarExito("Pago Registrado", "Pago de membresía registrado correctamente.");
            txtMontoPago.clear();
            cmbMembresia.setValue(null);
            cargarPagos();
        } catch (NumberFormatException e) {
            AlertUtil.mostrarAdvertencia("Formato inválido", "Verifica monto y período.");
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarEstadoPago() {
        PagoMembresia sel = tblPagos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.mostrarAdvertencia("Selección", "Selecciona un pago de la tabla.");
            return;
        }
        boolean activar = !sel.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar " : "¿Anular lógicamente ") + "el pago #" + sel.getIdPagoMembresia() + "?")) {
            return;
        }
        try {
            membresiaDAO.cambiarEstadoPago(sel.getIdPagoMembresia(), activar);
            cargarPagos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    public void cargarVentas() {
        try {
            tblVentas.setItems(FXCollections.observableArrayList(
                    productoVentaDAO.listarVentas("", chkVentasInactivas.isSelected())));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleRegistrarVenta() {
        if (cmbProductoVenta.getValue() == null || cmbMetodoPagoVenta.getValue() == null) {
            AlertUtil.mostrarAdvertencia("Validación", "Selecciona producto y método de pago.");
            return;
        }
        try {
            int cant = Integer.parseInt(txtCantidadVenta.getText().trim());
            if (cant <= 0) {
                AlertUtil.mostrarAdvertencia("Validación", "La cantidad debe ser mayor a 0.");
                return;
            }
            int idEmp = SessionManager.getInstancia().getIdEmpleadoActual();
            Integer idSocio = cmbSocioVenta.getValue() != null ? cmbSocioVenta.getValue().getIdSocio() : null;
            int idVenta = productoVentaDAO.registrarVentaSimple(
                    idEmp, cmbMetodoPagoVenta.getValue().getId(), idSocio, cmbProductoVenta.getValue().getIdProducto(), cant);
            AlertUtil.mostrarExito("Venta Completada", "Venta #" + idVenta + " registrada e inventario descontado.");
            txtCantidadVenta.setText("1");
            cmbSocioVenta.setValue(null);
            cargarCombos();
            cargarVentas();
        } catch (NumberFormatException e) {
            AlertUtil.mostrarAdvertencia("Formato inválido", "La cantidad debe ser un número entero.");
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error al registrar venta", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarEstadoVenta() {
        Venta sel = tblVentas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.mostrarAdvertencia("Selección", "Selecciona una venta de la tabla.");
            return;
        }
        boolean activar = !sel.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar " : "¿Anular lógicamente ") + "la venta #" + sel.getIdVenta() + "?")) {
            return;
        }
        try {
            productoVentaDAO.cambiarEstadoVenta(sel.getIdVenta(), activar);
            cargarVentas();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleReciboPagoPdf() {
        PagoMembresia sel = tblPagos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona un pago de la tabla para generar su comprobante PDF.");
            return;
        }
        ReportePDFService pdf = new ReportePDFService();
        ReportePDFService.exportarConDialogo("Recibo_Pago_" + sel.getIdPagoMembresia(),
                "Comprobante de Pago #" + sel.getIdPagoMembresia(),
                f -> pdf.generarReciboPagoMembresia(f, sel));
    }

    @FXML
    private void handleReciboVentaPdf() {
        Venta sel = tblVentas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona una venta de la tabla para generar su comprobante PDF.");
            return;
        }
        ReportePDFService pdf = new ReportePDFService();
        ReportePDFService.exportarConDialogo("Recibo_Venta_" + sel.getIdVenta(),
                "Comprobante de Venta #" + sel.getIdVenta(),
                f -> pdf.generarReciboVenta(f, sel));
    }

    @FXML
    private void handleReporteFinancieroPdf() {
        ReportePDFService pdf = new ReportePDFService();
        boolean incluirInactivos = (chkPagosInactivos != null && chkPagosInactivos.isSelected())
                || (chkVentasInactivas != null && chkVentasInactivas.isSelected());
        ReportePDFService.exportarConDialogo("Financiero", "Reporte Financiero de Ingresos",
                f -> pdf.generarReporteFinanciero(f, incluirInactivos));
    }
}
