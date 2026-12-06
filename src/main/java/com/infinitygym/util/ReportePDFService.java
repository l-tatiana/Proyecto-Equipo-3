package com.infinitygym.util;

import com.infinitygym.MainApp;
import com.infinitygym.dao.AccesoDAO;
import com.infinitygym.dao.BitacoraDAO;
import com.infinitygym.dao.ClaseHorarioDAO;
import com.infinitygym.dao.DashboardDAO;
import com.infinitygym.dao.MembresiaDAO;
import com.infinitygym.dao.ProductoVentaDAO;
import com.infinitygym.dao.SocioDAO;
import com.infinitygym.model.Acceso;
import com.infinitygym.model.BitacoraAuditoria;
import com.infinitygym.model.DashboardResumen;
import com.infinitygym.model.HorarioClase;
import com.infinitygym.model.PagoMembresia;
import com.infinitygym.model.PlanMembresia;
import com.infinitygym.model.Producto;
import com.infinitygym.model.Socio;
import com.infinitygym.model.UsuarioSesion;
import com.infinitygym.model.Venta;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import javafx.stage.FileChooser;

import java.awt.Color;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Servicio corporativo de generación de reportes empresariales en PDF (OpenPDF)
 * con identidad visual Infinity Gym (logo, colores púrpura/dorado, KPIs, tablas y pie de página).
 */
public final class ReportePDFService {

    private static final Color PURPLE_DARK = new Color(17, 11, 34);       // #110B22
    private static final Color PURPLE_HEADER = new Color(42, 28, 84);     // #2A1C54
    private static final Color PURPLE_ACCENT = new Color(147, 51, 234);   // #9333EA
    private static final Color GOLD_ACCENT = new Color(245, 176, 65);     // #F5B041
    private static final Color ROW_ALT = new Color(247, 245, 252);        // #F7F5FC
    private static final Color CARD_BG = new Color(242, 238, 252);        // #F2EEFC
    private static final Color BORDER_LIGHT = new Color(220, 212, 238);   // #DCD4EE
    private static final Color TEXT_DARK = new Color(30, 24, 52);
    private static final Color TEXT_MUTED = new Color(108, 98, 138);
    private static final Color GREEN_OK = new Color(5, 150, 105);
    private static final Color RED_ERR = new Color(220, 38, 38);
    private static final Color AMBER_WARN = new Color(217, 119, 6);

    private static final Font F_TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.WHITE);
    private static final Font F_SUBTITLE = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, new Color(226, 217, 248));
    private static final Font F_SECTION = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11.5f, PURPLE_HEADER);
    private static final Font F_META = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, TEXT_MUTED);
    private static final Font F_TH = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.8f, Color.WHITE);
    private static final Font F_TD = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, TEXT_DARK);
    private static final Font F_TD_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, TEXT_DARK);
    private static final Font F_KPI_LABEL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8f, TEXT_MUTED);
    private static final Font F_KPI_VALUE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14f, PURPLE_DARK);

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_ARCHIVO = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final SocioDAO socioDAO = new SocioDAO();
    private final MembresiaDAO membresiaDAO = new MembresiaDAO();
    private final ProductoVentaDAO productoVentaDAO = new ProductoVentaDAO();
    private final AccesoDAO accesoDAO = new AccesoDAO();
    private final ClaseHorarioDAO claseHorarioDAO = new ClaseHorarioDAO();
    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    @FunctionalInterface
    public interface GeneradorPDF {
        void generar(File destino) throws Exception;
    }

    /**
     * Abre un selector de archivo para guardar el PDF, ejecuta la generación y ofrece abrirlo.
     */
    public static void exportarConDialogo(String prefijoArchivo, String tituloReporte, GeneradorPDF generador) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Guardar " + tituloReporte);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documento PDF (*.pdf)", "*.pdf"));
        fc.setInitialFileName("InfinityGym_" + prefijoArchivo + "_" + LocalDateTime.now().format(FMT_ARCHIVO) + ".pdf");

        File carpetaDocs = new File(System.getProperty("user.home"), "Documentos");
        if (!carpetaDocs.exists()) {
            carpetaDocs = new File(System.getProperty("user.home"), "Documents");
        }
        if (carpetaDocs.exists() && carpetaDocs.isDirectory()) {
            fc.setInitialDirectory(carpetaDocs);
        }

        File destino = fc.showSaveDialog(MainApp.getPrimaryStage());
        if (destino == null) return;
        if (!destino.getName().toLowerCase().endsWith(".pdf")) {
            destino = new File(destino.getAbsolutePath() + ".pdf");
        }

        try {
            generador.generar(destino);
            new BitacoraDAO().registrar("reportes_pdf", "REPORTE_PDF",
                    "Generado PDF: " + tituloReporte + " (" + destino.getName() + ")");

            if (AlertUtil.confirmar("Reporte PDF Generado",
                    "El archivo se guardó correctamente en:\n" + destino.getAbsolutePath() + "\n\n¿Deseas abrir el PDF ahora?")) {
                abrirPDF(destino);
            }
        } catch (Exception e) {
            AlertUtil.mostrarError("Error al generar PDF", "No se pudo crear el documento:\n" + e.getMessage());
        }
    }

    public static void abrirPDF(File archivo) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(archivo);
                return;
            }
        } catch (Exception ignored) {
            // Fallback para escritorios Linux
        }
        try {
            new ProcessBuilder("xdg-open", archivo.getAbsolutePath()).start();
        } catch (IOException e) {
            AlertUtil.mostrarInfo("PDF guardado", "Puedes abrirlo manualmente desde:\n" + archivo.getAbsolutePath());
        }
    }

    // =========================================================================
    // 1. REPORTE EJECUTIVO DEL DASHBOARD (GERENCIAL)
    // =========================================================================
    public void generarReporteEjecutivoDashboard(File destino) throws Exception {
        DashboardResumen kpi = dashboardDAO.obtenerKPIs();
        List<DashboardResumen.PuntoCrecimiento> crecimiento = dashboardDAO.obtenerCrecimientoMensual();
        List<DashboardResumen.IngresoBarra> ingresos = dashboardDAO.obtenerIngresosBarras();
        List<Acceso> accesos = dashboardDAO.obtenerCheckinsRecientes(12);

        Document doc = abrirDocumento(destino, false);
        try {
            agregarEncabezado(doc, "REPORTE EJECUTIVO DE GESTIÓN",
                    "Indicadores clave de rendimiento (KPIs), crecimiento mensual e ingresos por canal");

            // Tarjetas KPI
            PdfPTable kpiGrid = new PdfPTable(4);
            kpiGrid.setWidthPercentage(100);
            kpiGrid.setSpacingAfter(14);
            kpiGrid.addCell(celdaKPI("MIEMBROS ACTIVOS", String.valueOf(kpi.getMiembrosActivos()),
                    "+" + kpi.getNuevosMesActual() + " este mes (Total: " + kpi.getMiembrosTotal() + ")"));
            kpiGrid.addCell(celdaKPI("INGRESOS DEL MES", String.format("$%,.2f", kpi.getIngresosMesActual()),
                    String.format("Mes ant.: $%,.2f", kpi.getIngresosMesAnterior())));
            kpiGrid.addCell(celdaKPI("CHECK-INS HOY", String.valueOf(kpi.getCheckinsHoy()),
                    "Membresías activas: " + kpi.getMembresiasActivas()));
            kpiGrid.addCell(celdaKPI("ALERTAS OPERATIVAS",
                    kpi.getMembresiasExpirando() + " por vencer",
                    kpi.getStockBajo() + " productos con stock bajo"));
            doc.add(kpiGrid);

            // Crecimiento mensual
            doc.add(tituloSeccion("1. Crecimiento de Miembros y Renovaciones (Últimos 7 Meses)"));
            PdfPTable tCrec = crearTabla(new String[]{"Mes", "Nuevos Miembros", "Pagos de Membresía"}, new float[]{2f, 2f, 2f});
            int idx = 0;
            for (DashboardResumen.PuntoCrecimiento p : crecimiento) {
                agregarFila(tCrec, idx++,
                        p.mesEtiqueta(),
                        String.valueOf(p.nuevosMiembros()),
                        String.valueOf(p.pagosMembresias()));
            }
            doc.add(tCrec);

            // Ingresos por canal
            doc.add(tituloSeccion("2. Comparativa Mensual de Ingresos: Membresías vs Tienda"));
            PdfPTable tIng = crearTabla(new String[]{"Mes", "Ingresos Membresías ($)", "Ventas Tienda ($)", "Total Mes ($)"},
                    new float[]{1.5f, 2f, 2f, 2f});
            double totM = 0, totV = 0;
            idx = 0;
            for (DashboardResumen.IngresoBarra b : ingresos) {
                double suma = b.ingresosMembresias() + b.ingresosVentas();
                totM += b.ingresosMembresias();
                totV += b.ingresosVentas();
                agregarFila(tIng, idx++,
                        b.mesEtiqueta(),
                        String.format("$%,.2f", b.ingresosMembresias()),
                        String.format("$%,.2f", b.ingresosVentas()),
                        String.format("$%,.2f", suma));
            }
            agregarFilaTotal(tIng, "TOTAL ACUMULADO (6 MESES)",
                    String.format("$%,.2f", totM),
                    String.format("$%,.2f", totV),
                    String.format("$%,.2f", totM + totV));
            doc.add(tIng);

            // Check-ins recientes
            doc.add(tituloSeccion("3. Últimos Check-ins Registrados"));
            PdfPTable tAcc = crearTabla(new String[]{"Fecha y Hora", "Miembro", "Resultado", "Plan", "Motivo"},
                    new float[]{1.7f, 2.3f, 1.2f, 1.7f, 2.3f});
            idx = 0;
            for (Acceso a : accesos) {
                agregarFilaConEstado(tAcc, idx++, 2,
                        a.getFechaHora() != null ? a.getFechaHora().format(FMT_FECHA) : "—",
                        nvl(a.getNombreSocio()),
                        nvl(a.getResultado()),
                        nvl(a.getTipoMembresia()),
                        nvl(a.getMotivo()));
            }
            doc.add(tAcc);
        } finally {
            doc.close();
        }
    }

    // =========================================================================
    // 2. DIRECTORIO DE MIEMBROS E HISTORIAL MÉDICO
    // =========================================================================
    public void generarReporteMiembros(File destino, boolean incluirInactivos) throws Exception {
        List<Socio> socios = socioDAO.listar("", incluirInactivos);
        Document doc = abrirDocumento(destino, true);
        try {
            agregarEncabezado(doc, "DIRECTORIO DE MIEMBROS E HISTORIAL MÉDICO",
                    incluirInactivos ? "Incluye socios activos e inactivos (eliminado lógico)" : "Listado de socios activos registrados");

            long activos = socios.stream().filter(Socio::isActivo).count();
            doc.add(crearResumenTexto("Total de socios listados: " + socios.size()
                    + "   |   Activos: " + activos + "   |   Inactivos: " + (socios.size() - activos)));

            PdfPTable t = crearTabla(
                    new String[]{"ID", "Identidad", "Nombre Completo", "Teléfono", "Correo", "Sexo", "Sangre", "Alergias / Lesiones", "Estado"},
                    new float[]{0.6f, 1.6f, 2.2f, 1.2f, 2.2f, 1.0f, 0.8f, 2.3f, 1.0f});

            int idx = 0;
            for (Socio s : socios) {
                String medico = "Alerg: " + (esVacio(s.getAlergias()) ? "Ninguna" : s.getAlergias())
                        + " | Les: " + (esVacio(s.getLesiones()) ? "Ninguna" : s.getLesiones());
                agregarFilaConEstado(t, idx++, 8,
                        String.valueOf(s.getIdSocio()),
                        nvl(s.getNumIdentidad()),
                        nvl(s.getNombreCompleto()),
                        nvl(s.getTelefono()),
                        nvl(s.getCorreo()),
                        nvl(s.getSexoDesc()),
                        esVacio(s.getTipoSangre()) ? "—" : s.getTipoSangre(),
                        medico,
                        s.getEstadoTexto());
            }
            doc.add(t);
        } finally {
            doc.close();
        }
    }

    // =========================================================================
    // 3. REPORTE DE MEMBRESÍAS Y VENCIMIENTOS
    // =========================================================================
    public void generarReporteMembresias(File destino, boolean incluirInactivos) throws Exception {
        List<PlanMembresia> planes = membresiaDAO.listarPlanes("", incluirInactivos);
        Document doc = abrirDocumento(destino, true);
        try {
            agregarEncabezado(doc, "REPORTE DE MEMBRESÍAS Y CONTROL DE VENCIMIENTOS",
                    "Seguimiento de planes vigentes, próximos a expirar y membresías vencidas");

            long vigentes = planes.stream().filter(p -> p.isActivo() && p.getDiasRestantes() > 7).count();
            long porVencer = planes.stream().filter(p -> p.isActivo() && p.getDiasRestantes() >= 0 && p.getDiasRestantes() <= 7).count();
            long vencidas = planes.stream().filter(p -> p.isActivo() && p.getDiasRestantes() < 0).count();

            PdfPTable kpi = new PdfPTable(4);
            kpi.setWidthPercentage(100);
            kpi.setSpacingAfter(12);
            kpi.addCell(celdaKPI("TOTAL PLANES", String.valueOf(planes.size()), "Registros consultados"));
            kpi.addCell(celdaKPI("VIGENTES (>7 DÍAS)", String.valueOf(vigentes), "Acceso habilitado"));
            kpi.addCell(celdaKPI("POR VENCER (<=7 DÍAS)", String.valueOf(porVencer), "Requieren seguimiento"));
            kpi.addCell(celdaKPI("VENCIDAS", String.valueOf(vencidas), "Renovación pendiente"));
            doc.add(kpi);

            PdfPTable t = crearTabla(
                    new String[]{"ID", "Identidad", "Socio", "Plan", "Inicio", "Vencimiento", "Vigencia", "Estado"},
                    new float[]{0.6f, 1.5f, 2.3f, 1.8f, 1.2f, 1.2f, 1.6f, 1.0f});
            int idx = 0;
            for (PlanMembresia pm : planes) {
                agregarFilaConEstado(t, idx++, 6,
                        String.valueOf(pm.getIdMembresia()),
                        nvl(pm.getNumIdentidad()),
                        nvl(pm.getNombreSocio()),
                        nvl(pm.getTipoMembresiaDesc()),
                        pm.getFechaInicio() != null ? pm.getFechaInicio().toString() : "—",
                        pm.getFechaFin() != null ? pm.getFechaFin().toString() : "—",
                        pm.getVigenciaTexto(),
                        pm.getEstadoTexto());
            }
            doc.add(t);
        } finally {
            doc.close();
        }
    }

    // =========================================================================
    // 4. REPORTE FINANCIERO (PAGOS DE MEMBRESÍAS + VENTAS DE TIENDA)
    // =========================================================================
    public void generarReporteFinanciero(File destino, boolean incluirInactivos) throws Exception {
        boolean incluirPagos = PermisosRol.puedeAcceder(PermisosRol.Modulo.PAGOS_MEMBRESIA);
        List<PagoMembresia> pagos = incluirPagos ? membresiaDAO.listarPagos("", incluirInactivos) : List.of();
        List<Venta> ventas = productoVentaDAO.listarVentas("", incluirInactivos);

        BigDecimal totalPagos = pagos.stream().filter(PagoMembresia::isActivo)
                .map(PagoMembresia::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalVentas = ventas.stream().filter(Venta::isActivo)
                .map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal granTotal = totalPagos.add(totalVentas);

        Document doc = abrirDocumento(destino, false);
        try {
            agregarEncabezado(doc, "REPORTE FINANCIERO DE INGRESOS",
                    incluirPagos ? "Consolidado de cobros de membresías y ventas de tienda"
                            : "Consolidado de ventas de tienda");

            PdfPTable kpi = new PdfPTable(incluirPagos ? 3 : 2);
            kpi.setWidthPercentage(100);
            kpi.setSpacingAfter(14);
            if (incluirPagos) {
                kpi.addCell(celdaKPI("MEMBRESÍAS ACTIVAS", String.format("$%,.2f", totalPagos),
                        pagos.stream().filter(PagoMembresia::isActivo).count() + " pagos válidos"));
            }
            kpi.addCell(celdaKPI("VENTAS DE TIENDA", String.format("$%,.2f", totalVentas),
                    ventas.stream().filter(Venta::isActivo).count() + " ventas válidas"));
            kpi.addCell(celdaKPI("TOTAL RECAUDADO", String.format("$%,.2f", granTotal),
                    "Excluye registros anulados lógicamente"));
            doc.add(kpi);

            if (incluirPagos) {
                doc.add(tituloSeccion("1. Detalle de Pagos de Membresías"));
                PdfPTable tp = crearTabla(
                        new String[]{"ID", "Fecha", "Socio", "Plan", "Método", "Monto", "Estado"},
                        new float[]{0.6f, 1.5f, 2.2f, 1.8f, 1.2f, 1.1f, 1.0f});
                int idx = 0;
                for (PagoMembresia pg : pagos) {
                    agregarFilaConEstado(tp, idx++, 6,
                            String.valueOf(pg.getIdPagoMembresia()),
                            pg.getFechaPago() != null ? pg.getFechaPago().format(FMT_FECHA) : "—",
                            nvl(pg.getNombreSocio()),
                            nvl(pg.getTipoMembresiaDesc()),
                            nvl(pg.getMetodoPagoDesc()),
                            String.format("$%,.2f", pg.getMonto()),
                            pg.getEstadoTexto());
                }
                doc.add(tp);
            }

            doc.add(tituloSeccion((incluirPagos ? "2. " : "1. ") + "Detalle de Ventas de Tienda"));
            PdfPTable tv = crearTabla(
                    new String[]{"ID", "Fecha", "Cliente / Socio", "Atendido por", "Método", "Total", "Estado"},
                    new float[]{0.6f, 1.5f, 2.0f, 1.9f, 1.2f, 1.1f, 1.0f});
            int idx = 0;
            for (Venta v : ventas) {
                agregarFilaConEstado(tv, idx++, 6,
                        String.valueOf(v.getIdVenta()),
                        v.getFechaHora() != null ? v.getFechaHora().format(FMT_FECHA) : "—",
                        nvl(v.getNombreSocio()),
                        nvl(v.getNombreEmpleado()),
                        nvl(v.getMetodoPagoDesc()),
                        String.format("$%,.2f", v.getTotal()),
                        v.getEstadoTexto());
            }
            doc.add(tv);
        } finally {
            doc.close();
        }
    }

    // =========================================================================
    // 5. RECIBOS / COMPROBANTES INDIVIDUALES (PAGO DE MEMBRESÍA Y VENTA)
    // =========================================================================
    public void generarReciboPagoMembresia(File destino, PagoMembresia pago) throws Exception {
        Document doc = abrirDocumento(destino, false);
        try {
            agregarEncabezado(doc, "COMPROBANTE DE PAGO DE MEMBRESÍA",
                    "Recibo oficial N° PM-" + String.format("%06d", pago.getIdPagoMembresia()));

            PdfPTable ficha = new PdfPTable(2);
            ficha.setWidthPercentage(100);
            ficha.setWidths(new float[]{1.4f, 2.6f});
            ficha.setSpacingBefore(6);
            ficha.setSpacingAfter(14);

            agregarFilaFicha(ficha, "Número de Comprobante:", "PM-" + String.format("%06d", pago.getIdPagoMembresia()));
            agregarFilaFicha(ficha, "Fecha y Hora de Pago:", pago.getFechaPago() != null ? pago.getFechaPago().format(FMT_FECHA) : "—");
            agregarFilaFicha(ficha, "Socio Beneficiario:", nvl(pago.getNombreSocio()));
            agregarFilaFicha(ficha, "Plan de Membresía:", nvl(pago.getTipoMembresiaDesc()) + " (ID Plan #" + pago.getIdMembresia() + ")");
            agregarFilaFicha(ficha, "Período Cubierto:", pago.getPeriodoPago() + " mes(es)");
            agregarFilaFicha(ficha, "Método de Pago:", nvl(pago.getMetodoPagoDesc()));
            agregarFilaFicha(ficha, "Estado del Comprobante:", pago.getEstadoTexto());
            doc.add(ficha);

            PdfPTable totalBox = new PdfPTable(2);
            totalBox.setWidthPercentage(100);
            totalBox.setWidths(new float[]{2.5f, 1.5f});
            PdfPCell lbl = new PdfPCell(new Phrase("MONTO TOTAL PAGADO", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE)));
            lbl.setBackgroundColor(PURPLE_DARK);
            lbl.setPadding(12);
            lbl.setBorderColor(GOLD_ACCENT);
            PdfPCell val = new PdfPCell(new Phrase(String.format("$%,.2f", pago.getMonto()),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, GOLD_ACCENT)));
            val.setBackgroundColor(PURPLE_DARK);
            val.setHorizontalAlignment(Element.ALIGN_RIGHT);
            val.setPadding(12);
            val.setBorderColor(GOLD_ACCENT);
            totalBox.addCell(lbl);
            totalBox.addCell(val);
            doc.add(totalBox);

            Paragraph nota = new Paragraph("\nGracias por entrenar con Infinity Gym. Conserva este comprobante como respaldo de tu pago.", F_META);
            nota.setAlignment(Element.ALIGN_CENTER);
            doc.add(nota);
        } finally {
            doc.close();
        }
    }

    public void generarReciboVenta(File destino, Venta venta) throws Exception {
        Document doc = abrirDocumento(destino, false);
        try {
            agregarEncabezado(doc, "COMPROBANTE DE VENTA — TIENDA",
                    "Factura / Recibo N° VT-" + String.format("%06d", venta.getIdVenta()));

            PdfPTable ficha = new PdfPTable(2);
            ficha.setWidthPercentage(100);
            ficha.setWidths(new float[]{1.4f, 2.6f});
            ficha.setSpacingBefore(6);
            ficha.setSpacingAfter(14);

            agregarFilaFicha(ficha, "Número de Venta:", "VT-" + String.format("%06d", venta.getIdVenta()));
            agregarFilaFicha(ficha, "Fecha y Hora:", venta.getFechaHora() != null ? venta.getFechaHora().format(FMT_FECHA) : "—");
            agregarFilaFicha(ficha, "Cliente / Socio:", nvl(venta.getNombreSocio()));
            agregarFilaFicha(ficha, "Atendido por:", nvl(venta.getNombreEmpleado()));
            agregarFilaFicha(ficha, "Método de Pago:", nvl(venta.getMetodoPagoDesc()));
            agregarFilaFicha(ficha, "Estado:", venta.getEstadoTexto());
            doc.add(ficha);

            PdfPTable totalBox = new PdfPTable(2);
            totalBox.setWidthPercentage(100);
            totalBox.setWidths(new float[]{2.5f, 1.5f});
            PdfPCell lbl = new PdfPCell(new Phrase("TOTAL FACTURADO", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE)));
            lbl.setBackgroundColor(PURPLE_DARK);
            lbl.setPadding(12);
            lbl.setBorderColor(GOLD_ACCENT);
            PdfPCell val = new PdfPCell(new Phrase(String.format("$%,.2f", venta.getTotal()),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, GOLD_ACCENT)));
            val.setBackgroundColor(PURPLE_DARK);
            val.setHorizontalAlignment(Element.ALIGN_RIGHT);
            val.setPadding(12);
            val.setBorderColor(GOLD_ACCENT);
            totalBox.addCell(lbl);
            totalBox.addCell(val);
            doc.add(totalBox);

            Paragraph nota = new Paragraph("\nGracias por tu compra en Infinity Gym Store.", F_META);
            nota.setAlignment(Element.ALIGN_CENTER);
            doc.add(nota);
        } finally {
            doc.close();
        }
    }

    // =========================================================================
    // 6. INVENTARIO Y ALERTAS DE STOCK BAJO
    // =========================================================================
    public void generarReporteInventario(File destino, boolean incluirInactivos) throws Exception {
        List<Producto> productos = productoVentaDAO.listarProductos("", incluirInactivos);
        long stockBajo = productos.stream().filter(p -> p.isActivo() && p.isStockBajo()).count();
        BigDecimal valorInventario = productos.stream().filter(Producto::isActivo)
                .map(p -> p.getPrecio().multiply(BigDecimal.valueOf(p.getStockActual())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Document doc = abrirDocumento(destino, false);
        try {
            agregarEncabezado(doc, "REPORTE DE INVENTARIO Y ALERTAS DE STOCK",
                    "Control de existencias de productos de la tienda y alertas de reposición");

            PdfPTable kpi = new PdfPTable(3);
            kpi.setWidthPercentage(100);
            kpi.setSpacingAfter(12);
            kpi.addCell(celdaKPI("PRODUCTOS LISTADOS", String.valueOf(productos.size()), "Catálogo de tienda"));
            kpi.addCell(celdaKPI("ALERTAS STOCK BAJO", String.valueOf(stockBajo), "Stock actual <= stock mínimo"));
            kpi.addCell(celdaKPI("VALOR EN INVENTARIO", String.format("$%,.2f", valorInventario), "Solo productos activos"));
            doc.add(kpi);

            PdfPTable t = crearTabla(
                    new String[]{"Código", "Producto", "Categoría", "Precio", "Stock", "Mín.", "Alerta", "Estado"},
                    new float[]{1.1f, 2.3f, 1.5f, 1.0f, 0.8f, 0.8f, 1.3f, 0.9f});
            int idx = 0;
            for (Producto p : productos) {
                String alerta = p.isStockBajo() ? "Stock Bajo" : "Normal";
                agregarFilaConEstado(t, idx++, 6,
                        nvl(p.getCodigo()),
                        nvl(p.getNombre()),
                        nvl(p.getCategoriaNombre()),
                        String.format("$%,.2f", p.getPrecio()),
                        String.valueOf(p.getStockActual()),
                        String.valueOf(p.getStockMinimo()),
                        alerta,
                        p.getEstadoTexto());
            }
            doc.add(t);
        } finally {
            doc.close();
        }
    }

    // =========================================================================
    // 7. CONTROL DE ACCESO (CHECK-INS) Y CLASES GRUPALES
    // =========================================================================
    public void generarReporteAccesosYClases(File destino) throws Exception {
        boolean verAcceso = PermisosRol.puedeAcceder(PermisosRol.Modulo.ACCESO);
        List<Acceso> accesos = verAcceso ? accesoDAO.listar("", 120) : List.of();
        List<HorarioClase> horarios = claseHorarioDAO.listarHorarios(false);

        Document doc = abrirDocumento(destino, false);
        try {
            agregarEncabezado(doc, "REPORTE DE ASISTENCIA Y CLASES GRUPALES",
                    verAcceso ? "Control de accesos (check-ins) y programación de horarios con ocupación de cupos"
                            : "Programación de horarios de clases grupales y ocupación de cupos");

            doc.add(tituloSeccion("1. Programación de Clases Grupales y Ocupación"));
            PdfPTable th = crearTabla(
                    new String[]{"ID", "Clase", "Entrenador", "Día(s)", "Horario", "Cupo", "Estado"},
                    new float[]{0.6f, 1.6f, 2.2f, 1.7f, 1.3f, 1.0f, 0.9f});
            int idx = 0;
            for (HorarioClase h : horarios) {
                agregarFilaConEstado(th, idx++, 6,
                        String.valueOf(h.getIdHorarioClase()),
                        nvl(h.getClaseNombre()),
                        nvl(h.getNombreEntrenador()),
                        nvl(h.getDiaSemana()),
                        h.getHoraInicio() + " - " + h.getHoraFin(),
                        h.getCupoResumen(),
                        h.getEstadoTexto());
            }
            doc.add(th);

            if (verAcceso) {
                doc.add(tituloSeccion("2. Historial de Control de Acceso (Check-ins)"));
                PdfPTable ta = crearTabla(
                        new String[]{"Fecha y Hora", "Identidad", "Miembro", "Resultado", "Membresía", "Motivo"},
                        new float[]{1.6f, 1.4f, 2.0f, 1.1f, 1.5f, 2.1f});
                idx = 0;
                for (Acceso a : accesos) {
                    agregarFilaConEstado(ta, idx++, 3,
                            a.getFechaHora() != null ? a.getFechaHora().format(FMT_FECHA) : "—",
                            nvl(a.getNumIdentidad()),
                            nvl(a.getNombreSocio()),
                            nvl(a.getResultado()),
                            nvl(a.getTipoMembresia()),
                            nvl(a.getMotivo()));
                }
                doc.add(ta);
            }
        } finally {
            doc.close();
        }
    }

    // =========================================================================
    // 8. BITÁCORA DE AUDITORÍA
    // =========================================================================
    public void generarReporteBitacora(File destino) throws Exception {
        List<BitacoraAuditoria> logs = bitacoraDAO.listar("", 250);
        Document doc = abrirDocumento(destino, true);
        try {
            agregarEncabezado(doc, "REPORTE DE BITÁCORA DE AUDITORÍA",
                    "Registro cronológico de inicios de sesión, operaciones CRUD, reportes y eliminados lógicos");

            doc.add(crearResumenTexto("Total de eventos auditados mostrados: " + logs.size()));

            PdfPTable t = crearTabla(
                    new String[]{"ID", "Fecha y Hora", "Usuario", "Empleado", "Tabla", "Acción", "Descripción"},
                    new float[]{0.6f, 1.5f, 1.1f, 1.9f, 1.3f, 1.3f, 3.0f});
            int idx = 0;
            for (BitacoraAuditoria b : logs) {
                agregarFilaConEstado(t, idx++, 5,
                        String.valueOf(b.getIdBitacora()),
                        b.getFechaHora() != null ? b.getFechaHora().format(FMT_FECHA) : "—",
                        nvl(b.getUsuarioNombre()),
                        nvl(b.getEmpleadoNombre()),
                        nvl(b.getTablaAfectada()),
                        nvl(b.getAccion()),
                        nvl(b.getDescripcion()));
            }
            doc.add(t);
        } finally {
            doc.close();
        }
    }

    // =========================================================================
    // HELPERS VISUALES CORPORATIVOS (ENCABEZADO, KPIs, TABLAS, PIE DE PÁGINA)
    // =========================================================================

    private Document abrirDocumento(File destino, boolean horizontal) throws Exception {
        Rectangle pageSize = horizontal ? PageSize.LETTER.rotate() : PageSize.LETTER;
        Document doc = new Document(pageSize, 32, 32, 32, 42);
        PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(destino));
        writer.setPageEvent(new FooterPageEvent());
        doc.open();
        return doc;
    }

    private void agregarEncabezado(Document doc, String titulo, String subtitulo) throws DocumentException {
        PdfPTable banner = new PdfPTable(2);
        banner.setWidthPercentage(100);
        banner.setWidths(new float[]{1.25f, 3.75f});

        // Celda Logo
        PdfPCell cLogo = new PdfPCell();
        cLogo.setBackgroundColor(PURPLE_DARK);
        cLogo.setBorder(Rectangle.NO_BORDER);
        cLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cLogo.setHorizontalAlignment(Element.ALIGN_CENTER);
        cLogo.setPadding(10);
        try (InputStream is = getClass().getResourceAsStream("/images/infinity_gym_logo_morado.png")) {
            if (is != null) {
                Image logo = Image.getInstance(is.readAllBytes());
                logo.scaleToFit(95, 68);
                cLogo.addElement(logo);
            } else {
                cLogo.addElement(new Paragraph("INFINITY GYM", F_TITLE));
            }
        } catch (Exception e) {
            cLogo.addElement(new Paragraph("INFINITY GYM", F_TITLE));
        }

        // Celda Títulos
        PdfPCell cText = new PdfPCell();
        cText.setBackgroundColor(PURPLE_DARK);
        cText.setBorder(Rectangle.NO_BORDER);
        cText.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cText.setPadding(12);

        Paragraph pTitulo = new Paragraph(titulo, F_TITLE);
        Paragraph pSub = new Paragraph(subtitulo, F_SUBTITLE);
        pSub.setSpacingBefore(4);
        cText.addElement(pTitulo);
        cText.addElement(pSub);

        banner.addCell(cLogo);
        banner.addCell(cText);
        doc.add(banner);

        // Franja dorada decorativa
        PdfPTable goldLine = new PdfPTable(1);
        goldLine.setWidthPercentage(100);
        PdfPCell gl = new PdfPCell(new Phrase(" "));
        gl.setBackgroundColor(GOLD_ACCENT);
        gl.setBorder(Rectangle.NO_BORDER);
        gl.setFixedHeight(3f);
        goldLine.addCell(gl);
        doc.add(goldLine);

        // Barra de metadatos
        UsuarioSesion u = SessionManager.getInstancia().getUsuarioActual();
        String emisor = u != null ? u.getNombreCompleto() + " (" + u.getRolDesc() + ")" : "Sistema";
        Paragraph meta = new Paragraph(
                "Emitido: " + LocalDateTime.now().format(FMT_FECHA)
                        + "    |    Generado por: " + emisor
                        + "    |    BD: " + ConexionBD.getInstancia().getDbName(),
                F_META);
        meta.setSpacingBefore(6);
        meta.setSpacingAfter(12);
        doc.add(meta);
    }

    private Paragraph tituloSeccion(String texto) {
        Paragraph p = new Paragraph(texto, F_SECTION);
        p.setSpacingBefore(8);
        p.setSpacingAfter(6);
        return p;
    }

    private Paragraph crearResumenTexto(String texto) {
        Paragraph p = new Paragraph(texto, F_TD_BOLD);
        p.setSpacingAfter(8);
        return p;
    }

    private PdfPCell celdaKPI(String titulo, String valor, String detalle) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(CARD_BG);
        cell.setBorderColor(BORDER_LIGHT);
        cell.setBorderWidth(1f);
        cell.setPadding(9);

        Paragraph p1 = new Paragraph(titulo, F_KPI_LABEL);
        Paragraph p2 = new Paragraph(valor, F_KPI_VALUE);
        p2.setSpacingBefore(3);
        Paragraph p3 = new Paragraph(detalle, F_META);
        p3.setSpacingBefore(2);

        cell.addElement(p1);
        cell.addElement(p2);
        cell.addElement(p3);
        return cell;
    }

    private PdfPTable crearTabla(String[] encabezados, float[] anchos) throws DocumentException {
        PdfPTable table = new PdfPTable(encabezados.length);
        table.setWidthPercentage(100);
        table.setWidths(anchos);
        table.setHeaderRows(1);
        table.setSpacingAfter(12);

        for (String h : encabezados) {
            PdfPCell cell = new PdfPCell(new Phrase(h, F_TH));
            cell.setBackgroundColor(PURPLE_HEADER);
            cell.setBorderColor(PURPLE_HEADER);
            cell.setPadding(6.5f);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            table.addCell(cell);
        }
        return table;
    }

    private void agregarFila(PdfPTable table, int rowIndex, String... valores) {
        Color bg = (rowIndex % 2 == 1) ? ROW_ALT : Color.WHITE;
        for (String v : valores) {
            PdfPCell cell = new PdfPCell(new Phrase(v != null ? v : "—", F_TD));
            cell.setBackgroundColor(bg);
            cell.setBorderColor(BORDER_LIGHT);
            cell.setPadding(5.5f);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            table.addCell(cell);
        }
    }

    private void agregarFilaConEstado(PdfPTable table, int rowIndex, int statusColIndex, String... valores) {
        Color bg = (rowIndex % 2 == 1) ? ROW_ALT : Color.WHITE;
        for (int i = 0; i < valores.length; i++) {
            String v = valores[i] != null ? valores[i] : "—";
            Font font = F_TD;
            if (i == statusColIndex) {
                String low = v.toLowerCase();
                if (low.contains("activo") || low.contains("permitido") || low.contains("vigente")
                        || low.contains("normal") || low.contains("insert") || low.contains("reactivar") || low.contains("login")) {
                    font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.4f, GREEN_OK);
                } else if (low.contains("inactivo") || low.contains("denegado") || low.contains("vencida")
                        || low.contains("eliminado")) {
                    font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.4f, RED_ERR);
                } else if (low.contains("por vencer") || low.contains("stock bajo") || low.contains("update")) {
                    font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.4f, AMBER_WARN);
                } else {
                    font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.4f, PURPLE_ACCENT);
                }
            }
            PdfPCell cell = new PdfPCell(new Phrase(v, font));
            cell.setBackgroundColor(bg);
            cell.setBorderColor(BORDER_LIGHT);
            cell.setPadding(5.5f);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            table.addCell(cell);
        }
    }

    private void agregarFilaTotal(PdfPTable table, String... valores) {
        for (String v : valores) {
            PdfPCell cell = new PdfPCell(new Phrase(v, F_TD_BOLD));
            cell.setBackgroundColor(CARD_BG);
            cell.setBorderColor(PURPLE_HEADER);
            cell.setBorderWidthTop(1.2f);
            cell.setPadding(6.5f);
            table.addCell(cell);
        }
    }

    private void agregarFilaFicha(PdfPTable table, String etiqueta, String valor) {
        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, F_TD_BOLD));
        c1.setBackgroundColor(CARD_BG);
        c1.setBorderColor(BORDER_LIGHT);
        c1.setPadding(8);

        PdfPCell c2 = new PdfPCell(new Phrase(valor, F_TD));
        c2.setBackgroundColor(Color.WHITE);
        c2.setBorderColor(BORDER_LIGHT);
        c2.setPadding(8);

        table.addCell(c1);
        table.addCell(c2);
    }

    private static String nvl(String s) {
        return (s == null || s.isBlank()) ? "—" : s;
    }

    private static boolean esVacio(String s) {
        return s == null || s.isBlank();
    }

    private static class FooterPageEvent extends PdfPageEventHelper {
        private static final Font F_FOOTER = FontFactory.getFont(FontFactory.HELVETICA, 8, TEXT_MUTED);

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            var cb = writer.getDirectContent();
            Rectangle page = document.getPageSize();
            float y = document.bottom() - 16;

            cb.setColorStroke(BORDER_LIGHT);
            cb.setLineWidth(0.7f);
            cb.moveTo(document.left(), y + 10);
            cb.lineTo(page.getRight() - document.rightMargin(), y + 10);
            cb.stroke();

            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("Infinity Gym · Sistema de Gestión Integral (Java 25 / JavaFX 25 / MySQL)", F_FOOTER),
                    document.left(), y, 0);

            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                    new Phrase(new Chunk("Página " + writer.getPageNumber(), F_FOOTER)),
                    page.getRight() - document.rightMargin(), y, 0);
        }
    }
}
