package com.infinitygym.controller;

import com.infinitygym.dao.DashboardDAO;
import com.infinitygym.model.Acceso;
import com.infinitygym.model.DashboardResumen;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.CircularProgressKPI;
import com.infinitygym.util.FotoPerfilService;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.PermisosRol;
import com.infinitygym.util.PermisosRol.Modulo;
import com.infinitygym.util.ReportePDFService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardController implements Refrescable {

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private Label lblKpiMiembros, lblKpiMiembrosDelta;
    @FXML private Label lblKpiIngresos, lblKpiIngresosDelta;
    @FXML private Label lblKpiCheckins, lblKpiCheckinsDelta;
    @FXML private Label lblKpiExpirando, lblKpiExpirandoDelta;
    @FXML private Label lblBadgeCrecimiento;

    @FXML private StackPane ringMiembros, ringIngresos, ringCheckins, ringExpirando;
    @FXML private LineChart<String, Number> lineChartCrecimiento;
    @FXML private BarChart<String, Number> barChartIngresos;
    @FXML private Button btnRefrescarDashboard;
    @FXML private Button btnExportarDashboardPdf;

    @FXML private TableView<Acceso> tblCheckinsRecientes;
    @FXML private TableColumn<Acceso, String> colFechaHora;
    @FXML private TableColumn<Acceso, String> colMiembro;
    @FXML private TableColumn<Acceso, String> colStatus;
    @FXML private TableColumn<Acceso, String> colMembresia;
    @FXML private TableColumn<Acceso, String> colMotivo;

    private CircularProgressKPI kpiRingMiembros;
    private CircularProgressKPI kpiRingIngresos;
    private CircularProgressKPI kpiRingCheckins;
    private CircularProgressKPI kpiRingExpirando;

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @FXML
    public void initialize() {
        btnRefrescarDashboard.setGraphic(MaterialIcons.crearIcono(MaterialIcons.REFRESH, 15, "#E6E0F8"));
        if (btnExportarDashboardPdf != null) {
            btnExportarDashboardPdf.setGraphic(MaterialIcons.crearIcono(MaterialIcons.PDF_REPORT, 15, "#130B24"));
        }

        kpiRingMiembros = new CircularProgressKPI(27, "#A855F7", true);
        kpiRingIngresos = new CircularProgressKPI(27, "#F5B041", true);
        kpiRingCheckins = new CircularProgressKPI(27, "#A855F7", true);
        kpiRingExpirando = new CircularProgressKPI(27, "#F5B041", true);

        ringMiembros.getChildren().setAll(kpiRingMiembros);
        ringIngresos.getChildren().setAll(kpiRingIngresos);
        ringCheckins.getChildren().setAll(kpiRingCheckins);
        ringExpirando.getChildren().setAll(kpiRingExpirando);

        configurarTablaCheckins();
        cargarDatosDashboard();
    }

    private void configurarTablaCheckins() {
        colFechaHora.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaHora() != null ? c.getValue().getFechaHora().format(FMT_FECHA) : "—"
        ));

        colMiembro.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreSocio()));
        colMiembro.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String nombre, boolean empty) {
                super.updateItem(nombre, empty);
                if (empty || nombre == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Acceso fila = getTableRow() != null ? getTableRow().getItem() : null;
                    String fotoRuta = fila != null ? fila.getFotoSocio() : null;
                    FotoPerfilService fotoService = FotoPerfilService.getInstancia();
                    var optImg = fotoService.cargarImagenPersonalizada(fotoRuta);

                    Label lbl = new Label(nombre);
                    lbl.setStyle("-fx-text-fill: #F5F3FF; -fx-font-weight: 600;");
                    HBox box;
                    if (optImg.isPresent()) {
                        ImageView iv = new ImageView();
                        fotoService.aplicarImagenCircular(iv, optImg.get(), 28.0);
                        box = new HBox(10, iv, lbl);
                    } else {
                        String ini = obtenerIniciales(nombre);
                        Label avatar = new Label(ini);
                        avatar.setStyle("-fx-background-color: linear-gradient(to bottom right, #7C3AED, #F59E0B);" +
                                "-fx-text-fill: white; -fx-font-weight: 700; -fx-font-size: 10.5px;" +
                                "-fx-min-width: 28; -fx-min-height: 28; -fx-max-width: 28; -fx-max-height: 28;" +
                                "-fx-alignment: center; -fx-background-radius: 50;");
                        box = new HBox(10, avatar, lbl);
                    }
                    box.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(box);
                    setText(null);
                }
            }
        });

        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getResultado()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                if (empty || estado == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label pill = new Label(estado);
                    String lower = estado.toLowerCase();
                    if (lower.contains("permitido") || lower.contains("activo") || lower.contains("exitoso")) {
                        pill.getStyleClass().add("badge-active");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.CHECK_CIRCLE, 13, "#5EEAD4"));
                    } else if (lower.contains("denegado") || lower.contains("inactivo")) {
                        pill.getStyleClass().add("badge-inactive");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.BLOCK_DENIED, 13, "#FCA5A5"));
                    } else {
                        pill.getStyleClass().add("badge-warning");
                        pill.setGraphic(MaterialIcons.crearIcono(MaterialIcons.WARNING, 13, "#FDE047"));
                    }
                    pill.setGraphicTextGap(5);
                    setGraphic(pill);
                    setText(null);
                }
            }
        });

        colMembresia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoMembresia()));
        colMembresia.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoMembresia(desc, 15)));
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
    }

    @Override
    public void refrescarVista() {
        cargarDatosDashboard();
    }

    @FXML
    public void cargarDatosDashboard() {
        try {
            DashboardResumen r = dashboardDAO.obtenerKPIs();
            actualizarKPIs(r);

            List<DashboardResumen.PuntoCrecimiento> crecimiento = dashboardDAO.obtenerCrecimientoMensual();
            poblarGraficoLinea(crecimiento);

            List<DashboardResumen.IngresoBarra> ingresos = dashboardDAO.obtenerIngresosBarras();
            poblarGraficoBarras(ingresos);

            List<Acceso> recientes = dashboardDAO.obtenerCheckinsRecientes(8);
            tblCheckinsRecientes.setItems(FXCollections.observableArrayList(recientes));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de Base de Datos",
                    "No se pudieron cargar las métricas del Dashboard.\nVerifica que ejecutaste '01_procedimientos_almacenados.sql'.\n\nDetalle: " + e.getMessage());
        }
    }

    private void actualizarKPIs(DashboardResumen r) {
        // 1. Miembros Activos
        lblKpiMiembros.setText(String.format("%,d", r.getMiembrosActivos()));
        lblKpiMiembrosDelta.setText("+" + r.getNuevosMesActual() + " este mes");
        double ratioActivos = r.getMiembrosTotal() > 0 ? (double) r.getMiembrosActivos() / r.getMiembrosTotal() : 0.0;
        kpiRingMiembros.setProgress(ratioActivos, Math.round(ratioActivos * 100) + "%");

        // 2. Ingresos Mensuales
        lblKpiIngresos.setText(String.format("$%,.2f", r.getIngresosMesActual()));
        BigDecimal ant = r.getIngresosMesAnterior();
        BigDecimal act = r.getIngresosMesActual();
        double pctIngreso = 100.0;
        if (ant.compareTo(BigDecimal.ZERO) > 0) {
            pctIngreso = act.subtract(ant).divide(ant, 4, RoundingMode.HALF_UP).doubleValue() * 100.0;
            lblKpiIngresosDelta.setText(String.format("%+.1f%% vs mes ant.", pctIngreso));
        } else {
            lblKpiIngresosDelta.setText(act.compareTo(BigDecimal.ZERO) > 0 ? "+100% mes actual" : "Sin ingresos");
        }
        double ringIng = Math.max(0.15, Math.min(1.0, act.doubleValue() / Math.max(100.0, ant.doubleValue() * 1.25)));
        kpiRingIngresos.setProgress(ringIng, Math.round(ringIng * 100) + "%");

        // 3. Check-ins Hoy
        lblKpiCheckins.setText(String.valueOf(r.getCheckinsHoy()));
        double ratioCheckins = r.getMiembrosActivos() > 0
                ? Math.min(1.0, (double) r.getCheckinsHoy() / Math.max(1, r.getMiembrosActivos()))
                : 0.0;
        lblKpiCheckinsDelta.setText("Accesos hoy");
        kpiRingCheckins.setProgress(ratioCheckins, Math.round(ratioCheckins * 100) + "%");

        // 4. Membresías Expirando
        lblKpiExpirando.setText(String.valueOf(r.getMembresiasExpirando()));
        double ratioExp = r.getMembresiasActivas() > 0
                ? Math.min(1.0, (double) r.getMembresiasExpirando() / r.getMembresiasActivas())
                : 0.0;
        lblKpiExpirandoDelta.setText(r.getStockBajo() > 0
                ? "7 días · " + r.getStockBajo() + " stock bajo"
                : "Próximos 7 días");
        kpiRingExpirando.setProgress(ratioExp, Math.round(ratioExp * 100) + "%");
    }

    private void poblarGraficoLinea(List<DashboardResumen.PuntoCrecimiento> puntos) {
        lineChartCrecimiento.getData().clear();

        XYChart.Series<String, Number> serieNuevos = new XYChart.Series<>();
        serieNuevos.setName("Nuevos Miembros");

        XYChart.Series<String, Number> seriePagos = new XYChart.Series<>();
        seriePagos.setName("Pagos de Membresía");

        int totalNuevos = 0;
        for (DashboardResumen.PuntoCrecimiento p : puntos) {
            serieNuevos.getData().add(new XYChart.Data<>(p.mesEtiqueta(), p.nuevosMiembros()));
            seriePagos.getData().add(new XYChart.Data<>(p.mesEtiqueta(), p.pagosMembresias()));
            totalNuevos += p.nuevosMiembros();
        }
        lblBadgeCrecimiento.setText("+" + totalNuevos + " en 7 meses");

        lineChartCrecimiento.getData().add(serieNuevos);
        lineChartCrecimiento.getData().add(seriePagos);
        instalarTooltips(serieNuevos, " nuevos socios");
        instalarTooltips(seriePagos, " pagos");
    }

    private void poblarGraficoBarras(List<DashboardResumen.IngresoBarra> barras) {
        barChartIngresos.getData().clear();

        XYChart.Series<String, Number> serieMembresias = new XYChart.Series<>();
        serieMembresias.setName("Membresías ($)");

        XYChart.Series<String, Number> serieVentas = new XYChart.Series<>();
        serieVentas.setName("Ventas Tienda ($)");

        for (DashboardResumen.IngresoBarra b : barras) {
            serieMembresias.getData().add(new XYChart.Data<>(b.mesEtiqueta(), b.ingresosMembresias()));
            serieVentas.getData().add(new XYChart.Data<>(b.mesEtiqueta(), b.ingresosVentas()));
        }

        barChartIngresos.getData().add(serieMembresias);
        barChartIngresos.getData().add(serieVentas);
        instalarTooltipsMoneda(serieMembresias);
        instalarTooltipsMoneda(serieVentas);
    }

    private void instalarTooltips(XYChart.Series<String, Number> series, String sufijo) {
        for (XYChart.Data<String, Number> d : series.getData()) {
            if (d.getNode() != null) {
                Tooltip.install(d.getNode(), new Tooltip(d.getXValue() + ": " + d.getYValue() + sufijo));
            }
        }
    }

    private void instalarTooltipsMoneda(XYChart.Series<String, Number> series) {
        for (XYChart.Data<String, Number> d : series.getData()) {
            if (d.getNode() != null) {
                Tooltip.install(d.getNode(), new Tooltip(
                        String.format("%s (%s): $%,.2f", d.getXValue(), series.getName(), d.getYValue().doubleValue())));
            }
        }
    }

    @FXML
    private void handleExportarDashboardPdf() {
        ReportePDFService pdf = new ReportePDFService();
        ReportePDFService.exportarConDialogo("Ejecutivo_Dashboard", "Reporte Ejecutivo del Dashboard",
                pdf::generarReporteEjecutivoDashboard);
    }

    @FXML
    private void handleVerTodosCheckins() {
        if (!PermisosRol.puedeAcceder(Modulo.ACCESO)) {
            AlertUtil.mostrarAdvertencia("Acceso restringido", "Tu rol no tiene permiso para ingresar al módulo de Control de Acceso.");
            return;
        }
        MainLayoutController main = MainLayoutController.getInstanciaActiva();
        if (main != null) {
            main.irAcceso();
        }
    }

    private String obtenerIniciales(String nombre) {
        String[] parts = nombre.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
