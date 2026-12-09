package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.dao.MembresiaDAO;
import com.infinitygym.dao.ProductoVentaDAO;
import com.infinitygym.dao.SocioDAO;
import com.infinitygym.model.CatalogoItem;
import com.infinitygym.model.DetalleVenta;
import com.infinitygym.model.PagoMembresia;
import com.infinitygym.model.PlanMembresia;
import com.infinitygym.model.Producto;
import com.infinitygym.model.Socio;
import com.infinitygym.model.TipoMembresia;
import com.infinitygym.model.Venta;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.BuscadorComboUtil;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.PermisosRol;
import com.infinitygym.util.PermisosRol.Modulo;
import com.infinitygym.util.ReportePDFService;
import com.infinitygym.util.SessionManager;
import com.infinitygym.util.ValidacionUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

public class PagosCajaController implements Refrescable {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TabPane tabPaneCaja;
    @FXML private Tab tabPagosMembresia;
    @FXML private Tab tabVentasTienda;

    // Tab 1: Pagos Membresía
    @FXML private CheckBox chkPagosInactivos, chkSoloPendientesPago;
    @FXML private TextField txtBuscarMembresia;
    @FXML private Label lblCoincidenciasMemb;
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
    @FXML private TextField txtCantidadVenta, txtBuscarSocioVenta;
    @FXML private Label lblCoincidenciasSocioVenta, lblTotalCarrito;
    @FXML private ComboBox<CatalogoItem> cmbMetodoPagoVenta;
    @FXML private ComboBox<Socio> cmbSocioVenta;
    @FXML private Button btnAgregarCarrito, btnEstadoVenta;
    @FXML private TableView<DetalleVenta> tblCarrito;
    @FXML private TableColumn<DetalleVenta, String> colCarProducto, colCarPrecio, colCarSubtotal;
    @FXML private TableColumn<DetalleVenta, Number> colCarCantidad;
    @FXML private TableView<Venta> tblVentas;
    @FXML private TableColumn<Venta, Number> colVentaId;
    @FXML private TableColumn<Venta, String> colVentaFecha, colVentaCliente, colVentaEmpleado, colVentaMetodo, colVentaTotal, colVentaEstado;

    private final MembresiaDAO membresiaDAO = new MembresiaDAO();
    private final ProductoVentaDAO productoVentaDAO = new ProductoVentaDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private final SocioDAO socioDAO = new SocioDAO();
    private final ObservableList<DetalleVenta> carritoItems = FXCollections.observableArrayList();
    private final Map<Integer, Integer> duracionDiasPorTipo = new HashMap<>();
    private BuscadorComboUtil.BuscadorCombo<PlanMembresia> buscadorMembresias;
    private BuscadorComboUtil.BuscadorCombo<Socio> buscadorSociosVenta;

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
        buscadorMembresias = BuscadorComboUtil.paraMembresias(txtBuscarMembresia, cmbMembresia, lblCoincidenciasMemb);
        buscadorSociosVenta = BuscadorComboUtil.paraMiembros(txtBuscarSocioVenta, cmbSocioVenta, lblCoincidenciasSocioVenta);
        cmbMembresia.valueProperty().addListener((obs, o, n) -> {
            if (n != null) {
                autocompletarMonto();
            } else {
                txtMontoPago.clear();
                txtPeriodoPago.setText("1");
            }
        });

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

        if (tblCarrito != null) {
            colCarProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductoNombre()));
            colCarCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()));
            colCarPrecio.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getPrecioUnitario())));
            colCarSubtotal.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getSubtotal())));
            tblCarrito.setItems(carritoItems);
            actualizarTotalCarrito();
        }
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

    @FXML
    private void cargarCombos() {
        try {
            var metodos = FXCollections.observableArrayList(
                    catalogoDAO.listarSimple(CatalogoDAO.TipoCatalogoSimple.METODO_PAGO, false));
            cmbMetodoPagoMemb.setItems(metodos);
            cmbMetodoPagoVenta.setItems(metodos);
            duracionDiasPorTipo.clear();
            for (TipoMembresia tm : catalogoDAO.listarTiposMembresia(true)) {
                duracionDiasPorTipo.put(tm.getIdTipoMembresia(), tm.getDuracionDias());
            }
            var planes = membresiaDAO.listarPlanes("", false);
            long totalPendientes = planes.stream().filter(pm -> !pm.isPagada()).count();
            if (chkSoloPendientesPago != null) {
                chkSoloPendientesPago.setText("Solo pendientes (" + totalPendientes + ")");
            }
            boolean soloPendientes = chkSoloPendientesPago != null && chkSoloPendientesPago.isSelected();
            var planesFiltrados = planes.stream()
                    .filter(pm -> !soloPendientes || !pm.isPagada())
                    .sorted(java.util.Comparator.comparing(PlanMembresia::isPagada)
                            .thenComparingInt(PlanMembresia::getIdMembresia))
                    .toList();
            buscadorMembresias.actualizarDatos(planesFiltrados);
            if (cmbMembresia.getValue() == null) {
                txtMontoPago.clear();
                txtPeriodoPago.setText("1");
            }
            cmbProductoVenta.setItems(FXCollections.observableArrayList(productoVentaDAO.listarProductos("", false)));
            buscadorSociosVenta.actualizarDatos(socioDAO.listar("", false));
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

            Integer dias = duracionDiasPorTipo.get(pm.getIdTipoMembresia());
            if (dias == null && pm.getFechaInicio() != null && pm.getFechaFin() != null) {
                dias = (int) ChronoUnit.DAYS.between(pm.getFechaInicio(), pm.getFechaFin());
            }
            int meses = (dias != null && dias > 0) ? Math.max(1, (int) Math.round(dias / 30.0)) : 1;
            txtPeriodoPago.setText(String.valueOf(meses));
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
        if (cmbMembresia.getValue() == null || cmbMetodoPagoMemb.getValue() == null
                || txtMontoPago.getText().isBlank() || txtPeriodoPago.getText().isBlank()) {
            AlertUtil.mostrarAdvertencia("Validación", "Selecciona membresía, método de pago e ingresa monto y período.");
            return;
        }
        try {
            BigDecimal monto = new BigDecimal(txtMontoPago.getText().trim());
            int periodo = Integer.parseInt(txtPeriodoPago.getText().trim());
            if (!ValidacionUtil.esMontoValido(monto, false)) {
                AlertUtil.mostrarAdvertencia("Monto inválido", "El monto debe ser mayor a $0.00 y no superar $99,999,999.99.");
                return;
            }
            if (periodo <= 0) {
                AlertUtil.mostrarAdvertencia("Período inválido", "El período de pago debe ser un número entero mayor a 0.");
                return;
            }
            membresiaDAO.insertarPago(monto, periodo, cmbMetodoPagoMemb.getValue().getId(), cmbMembresia.getValue().getIdMembresia());
            AlertUtil.mostrarExito("Pago Registrado", "Pago de membresía registrado correctamente.");
            txtMontoPago.clear();
            txtPeriodoPago.setText("1");
            if (buscadorMembresias != null) {
                buscadorMembresias.limpiarFiltro();
            }
            cmbMembresia.setValue(null);
            cargarCombos();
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
            cargarCombos();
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
    private void handleAgregarAlCarrito() {
        Producto productoSel = cmbProductoVenta.getValue();
        if (productoSel == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona un producto para agregar al carrito.");
            return;
        }
        try {
            int cant = Integer.parseInt(txtCantidadVenta.getText().trim());
            if (cant <= 0) {
                AlertUtil.mostrarAdvertencia("Cantidad inválida", "La cantidad debe ser mayor a 0.");
                return;
            }
            DetalleVenta existente = carritoItems.stream()
                    .filter(d -> d.getIdProducto() == productoSel.getIdProducto())
                    .findFirst()
                    .orElse(null);

            int cantidadTotal = cant + (existente != null ? existente.getCantidad() : 0);
            if (cantidadTotal > productoSel.getStockActual()) {
                AlertUtil.mostrarAdvertencia("Stock insuficiente",
                        "Solo hay " + productoSel.getStockActual() + " unidades disponibles de \""
                                + productoSel.getNombre() + "\" (en carrito: "
                                + (existente != null ? existente.getCantidad() : 0) + ").");
                return;
            }

            if (existente != null) {
                existente.setCantidad(cantidadTotal);
                tblCarrito.refresh();
            } else {
                carritoItems.add(new DetalleVenta(
                        productoSel.getIdProducto(),
                        productoSel.getNombre(),
                        cant,
                        productoSel.getPrecio()));
            }
            txtCantidadVenta.setText("1");
            actualizarTotalCarrito();
        } catch (NumberFormatException e) {
            AlertUtil.mostrarAdvertencia("Formato inválido", "La cantidad debe ser un número entero.");
        }
    }

    @FXML
    private void handleQuitarDelCarrito() {
        DetalleVenta sel = tblCarrito.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona un ítem del carrito para quitarlo.");
            return;
        }
        carritoItems.remove(sel);
        actualizarTotalCarrito();
    }

    @FXML
    private void handleVaciarCarrito() {
        carritoItems.clear();
        actualizarTotalCarrito();
    }

    private void actualizarTotalCarrito() {
        BigDecimal total = carritoItems.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (lblTotalCarrito != null) {
            lblTotalCarrito.setText(String.format("$%.2f", total));
        }
    }

    @FXML
    private void handleRegistrarVenta() {
        if (cmbMetodoPagoVenta.getValue() == null) {
            AlertUtil.mostrarAdvertencia("Validación", "Selecciona el método de pago.");
            return;
        }
        try {
            int idEmp = SessionManager.getInstancia().getIdEmpleadoActual();
            int idUsuario = SessionManager.getInstancia().getIdUsuarioActual();
            Integer idSocio = cmbSocioVenta.getValue() != null ? cmbSocioVenta.getValue().getIdSocio() : null;
            int idMetodo = cmbMetodoPagoVenta.getValue().getId();

            // Si el carrito está vacío pero hay un producto seleccionado, procesar venta directa de 1 producto
            if (carritoItems.isEmpty()) {
                Producto productoSel = cmbProductoVenta.getValue();
                if (productoSel == null) {
                    AlertUtil.mostrarAdvertencia("Carrito vacío",
                            "Agrega uno o más productos al carrito (o selecciona un producto) antes de cobrar.");
                    return;
                }
                int cant = Integer.parseInt(txtCantidadVenta.getText().trim());
                if (cant <= 0) {
                    AlertUtil.mostrarAdvertencia("Validación", "La cantidad debe ser mayor a 0.");
                    return;
                }
                if (cant > productoSel.getStockActual()) {
                    AlertUtil.mostrarAdvertencia("Stock insuficiente",
                            "Solo hay " + productoSel.getStockActual() + " unidades disponibles de \""
                                    + productoSel.getNombre() + "\".");
                    return;
                }
                var unico = java.util.List.of(new DetalleVenta(
                        productoSel.getIdProducto(), productoSel.getNombre(), cant, productoSel.getPrecio()));
                int idVenta = productoVentaDAO.registrarVentaConCarrito(idEmp, idMetodo, idSocio, idUsuario, unico);
                AlertUtil.mostrarExito("Venta Completada", "Venta #" + idVenta + " registrada e inventario descontado.");
            } else {
                int cantLineas = carritoItems.size();
                int idVenta = productoVentaDAO.registrarVentaConCarrito(
                        idEmp, idMetodo, idSocio, idUsuario, new java.util.ArrayList<>(carritoItems));
                AlertUtil.mostrarExito("Venta Completada",
                        "Venta #" + idVenta + " registrada (" + cantLineas + " producto(s)) e inventario descontado.");
                carritoItems.clear();
                actualizarTotalCarrito();
            }

            txtCantidadVenta.setText("1");
            if (buscadorSociosVenta != null) {
                buscadorSociosVenta.limpiarFiltro();
            }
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
    private void handleVerDetalleVenta() {
        Venta sel = tblVentas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona una venta de la tabla para ver su detalle.");
            return;
        }
        try {
            var detalles = productoVentaDAO.listarDetalleVenta(sel.getIdVenta());
            if (detalles.isEmpty()) {
                AlertUtil.mostrarInfo("Detalle de Venta #" + sel.getIdVenta(), "Esta venta no tiene líneas de detalle registradas.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Cliente: ").append(sel.getNombreSocio()).append("\n");
            sb.append("Método: ").append(sel.getMetodoPagoDesc()).append("\n\n");
            for (DetalleVenta d : detalles) {
                sb.append(String.format("• %s  ×%d  ($%.2f c/u) = $%.2f%n",
                        d.getProductoNombre(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()));
            }
            sb.append(String.format("%nTOTAL: $%.2f", sel.getTotal()));
            AlertUtil.mostrarInfo("Detalle de Venta #" + sel.getIdVenta(), sb.toString());
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error al consultar detalle", e.getMessage());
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
