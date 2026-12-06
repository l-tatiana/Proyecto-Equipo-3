package com.infinitygym.controller;

import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.PermisosRol;
import com.infinitygym.util.PermisosRol.Modulo;
import com.infinitygym.util.ReportePDFService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class ReportesController {

    @FXML private CheckBox chkIncluirInactivos;
    @FXML private GridPane gridReportes;

    private final ReportePDFService pdfService = new ReportePDFService();

    private record TarjetaReporte(
            String titulo,
            String descripcion,
            String etiquetaRol,
            String iconoSvg,
            String colorIcono,
            boolean botonDorado,
            Runnable accion
    ) {}

    @FXML
    public void initialize() {
        construirTarjetasPermitidas();
    }

    private void construirTarjetasPermitidas() {
        gridReportes.getChildren().clear();
        List<TarjetaReporte> tarjetas = new ArrayList<>();

        if (PermisosRol.puedeAcceder(Modulo.DASHBOARD)) {
            tarjetas.add(new TarjetaReporte(
                    "1. Reporte Ejecutivo del Dashboard",
                    "Resumen gerencial con los 4 KPIs, crecimiento mensual de socios, comparativa de ingresos y últimos check-ins.",
                    "Gerencial",
                    MaterialIcons.DASHBOARD, "#F5B041", true,
                    () -> ReportePDFService.exportarConDialogo("Ejecutivo_Dashboard", "Reporte Ejecutivo",
                            pdfService::generarReporteEjecutivoDashboard)
            ));
        }

        if (PermisosRol.puedeAcceder(Modulo.MIEMBROS)) {
            tarjetas.add(new TarjetaReporte(
                    "2. Directorio de Miembros e Historial Médico",
                    "Listado de socios con datos de contacto, tipo de sangre, alergias y lesiones registradas.",
                    "Miembros",
                    MaterialIcons.MEMBERS, "#C084FC", false,
                    () -> ReportePDFService.exportarConDialogo("Miembros", "Directorio de Miembros",
                            f -> pdfService.generarReporteMiembros(f, chkIncluirInactivos.isSelected()))
            ));
        }

        if (PermisosRol.puedeAcceder(Modulo.MEMBRESIAS)) {
            tarjetas.add(new TarjetaReporte(
                    "3. Membresías y Control de Vencimientos",
                    "Detalle de planes vigentes, membresías próximas a expirar (<= 7 días) y vencidas para renovaciones.",
                    "Membresías",
                    MaterialIcons.CARD_MEMBERSHIP, "#F5B041", false,
                    () -> ReportePDFService.exportarConDialogo("Membresias", "Reporte de Membresías",
                            f -> pdfService.generarReporteMembresias(f, chkIncluirInactivos.isSelected()))
            ));
        }

        if (PermisosRol.puedeVerPagosOCaja()) {
            tarjetas.add(new TarjetaReporte(
                    "4. Reporte Financiero de Ingresos",
                    "Consolidado de ingresos recaudados por pagos de membresías y ventas de tienda, excluyendo anulaciones lógicas.",
                    "Finanzas",
                    MaterialIcons.PAYMENTS, "#F5B041", true,
                    () -> ReportePDFService.exportarConDialogo("Financiero", "Reporte Financiero",
                            f -> pdfService.generarReporteFinanciero(f, chkIncluirInactivos.isSelected()))
            ));
        }

        if (PermisosRol.puedeAcceder(Modulo.PRODUCTOS_INVENTARIO)) {
            tarjetas.add(new TarjetaReporte(
                    "5. Inventario y Alertas de Stock Bajo",
                    "Catálogo de artículos de la tienda con precio, stock actual vs mínimo, valor total y alertas de reposición.",
                    "Tienda",
                    MaterialIcons.INVENTORY, "#C084FC", false,
                    () -> ReportePDFService.exportarConDialogo("Inventario", "Reporte de Inventario",
                            f -> pdfService.generarReporteInventario(f, chkIncluirInactivos.isSelected()))
            ));
        }

        if (PermisosRol.puedeAcceder(Modulo.ACCESO) || PermisosRol.puedeAcceder(Modulo.CLASES_HORARIOS)) {
            tarjetas.add(new TarjetaReporte(
                    "6. Control de Acceso y Clases Grupales",
                    "Ocupación de cupos en horarios de clases grupales junto con el historial de check-ins permitidos y denegados.",
                    "Operaciones",
                    MaterialIcons.FITNESS_CLASSES, "#C084FC", false,
                    () -> ReportePDFService.exportarConDialogo("Accesos_Clases", "Reporte de Accesos y Clases",
                            pdfService::generarReporteAccesosYClases)
            ));
        }

        if (PermisosRol.puedeAcceder(Modulo.BITACORA)) {
            tarjetas.add(new TarjetaReporte(
                    "7. Bitácora de Auditoría del Sistema",
                    "Trazabilidad cronológica completa de inicios de sesión, operaciones CRUD, reportes y eliminados lógicos.",
                    "Solo Admin",
                    MaterialIcons.AUDIT, "#F5B041", false,
                    () -> ReportePDFService.exportarConDialogo("Bitacora_Auditoria", "Bitácora de Auditoría",
                            pdfService::generarReporteBitacora)
            ));
        }

        for (int i = 0; i < tarjetas.size(); i++) {
            int col = i % 2;
            int row = i / 2;
            gridReportes.add(crearCardUI(tarjetas.get(i)), col, row);
        }
    }

    private VBox crearCardUI(TarjetaReporte tr) {
        VBox card = new VBox(12);
        card.getStyleClass().add("surface-card");
        if (tr.botonDorado()) {
            card.getStyleClass().add("kpi-card-gold");
        }

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane iconWrap = new StackPane(MaterialIcons.crearIcono(tr.iconoSvg(), 22, tr.colorIcono()));
        iconWrap.setStyle("-fx-background-color: rgba(168, 85, 247, 0.16); -fx-background-radius: 10; "
                + "-fx-min-width: 42; -fx-min-height: 42; -fx-max-width: 42; -fx-max-height: 42;");

        VBox titleBox = new VBox(2);
        Label lblTitle = new Label(tr.titulo());
        lblTitle.getStyleClass().add("section-title");
        lblTitle.setStyle("-fx-font-size: 14.5px;");
        lblTitle.setWrapText(true);
        Label lblTag = new Label(tr.etiquetaRol());
        lblTag.getStyleClass().add(tr.botonDorado() ? "kpi-delta-gold" : "kpi-delta-purple");
        titleBox.getChildren().addAll(lblTitle, lblTag);
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        header.getChildren().addAll(iconWrap, titleBox);

        Label lblDesc = new Label(tr.descripcion());
        lblDesc.getStyleClass().add("section-subtitle");
        lblDesc.setWrapText(true);
        lblDesc.setMinHeight(38);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnGenerar = new Button("Generar PDF");
        Node pdfIco = MaterialIcons.crearIcono(MaterialIcons.PDF_REPORT, 16, tr.botonDorado() ? "#130B24" : "#FFFFFF");
        btnGenerar.setGraphic(pdfIco);
        btnGenerar.setGraphicTextGap(8);
        btnGenerar.getStyleClass().add(tr.botonDorado() ? "btn-gold" : "btn-primary");
        btnGenerar.setOnAction(e -> tr.accion().run());

        HBox footer = new HBox(btnGenerar);
        footer.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(header, lblDesc, spacer, footer);
        return card;
    }
}
