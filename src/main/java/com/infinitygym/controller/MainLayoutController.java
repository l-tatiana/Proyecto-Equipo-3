package com.infinitygym.controller;

import com.infinitygym.MainApp;
import com.infinitygym.dao.BitacoraDAO;
import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.dao.DashboardDAO;
import com.infinitygym.dao.PersonaFotoDAO;
import com.infinitygym.model.DashboardResumen;
import com.infinitygym.model.UsuarioSesion;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.AmbientGlowPane;
import com.infinitygym.util.FotoPerfilService;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.PermisosRol;
import com.infinitygym.util.PermisosRol.Modulo;
import com.infinitygym.util.SessionManager;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MainLayoutController {

    private static MainLayoutController instanciaActiva;

    private record VistaCacheada(Node nodo, Object controller) {}

    @FXML private StackPane rootStack;
    @FXML private StackPane sidebarLogoPane;
    @FXML private ScrollPane scrollSidebar;
    @FXML private StackPane contentArea;

    // Labels TopBar
    @FXML private Label lblTituloPagina;
    @FXML private Label lblSubtituloPagina;
    @FXML private StackPane boxAvatarUsuario;
    @FXML private Label lblAvatar;
    @FXML private ImageView imgAvatarUsuario;
    @FXML private Label lblUsuarioNombre;
    @FXML private Label lblUsuarioRol;
    @FXML private StackPane icoSearchTop;
    @FXML private HBox boxBusquedaGlobal;
    @FXML private TextField txtBusquedaGlobal;
    @FXML private Button btnAlertas;

    // Navegación principal
    @FXML private HBox navDashboard, navMiembros, navMembresias, navAcceso, navPagos, navClases, navPersonal, navReportes, navBitacora;
    @FXML private StackPane icoDashboard, icoMiembros, icoMembresias, icoAcceso, icoPagos, icoClases, icoPersonal, icoReportes, icoBitacora, icoLogout;

    // Sección colapsable de Catálogos
    @FXML private VBox boxSeccionCatalogos;
    @FXML private HBox navCatalogosToggle;
    @FXML private StackPane icoCatalogos, icoCatalogosChevron;
    @FXML private VBox boxCatalogosSubmenu;
    @FXML private HBox navCatSexo, navCatRol, navCatTipoMembresia, navCatMetodoPago, navCatCategoriaProd, navCatClases, navCatProductos;
    @FXML private StackPane icoCatSexo, icoCatRol, icoCatTipoMembresia, icoCatMetodoPago, icoCatCategoriaProd, icoCatClases, icoCatProductos;

    private boolean catalogosExpandido = false;
    private Timeline animacionCatalogos;
    private List<HBox> todosLosItems;
    private final Map<String, VistaCacheada> cacheVistas = new HashMap<>();
    private AmbientGlowPane fondoEspacial;
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();
    private final PersonaFotoDAO personaFotoDAO = new PersonaFotoDAO();
    private final FotoPerfilService fotoService = FotoPerfilService.getInstancia();

    @FXML
    public void initialize() {
        instanciaActiva = this;
        if (rootStack != null) {
            fondoEspacial = new AmbientGlowPane();
            rootStack.getChildren().add(0, fondoEspacial);
        }
        configurarIconos();
        configurarPerfilUsuario();

        todosLosItems = List.of(
                navDashboard, navMiembros, navMembresias, navAcceso, navPagos, navClases, navPersonal, navReportes, navBitacora,
                navCatSexo, navCatRol, navCatTipoMembresia, navCatMetodoPago, navCatCategoriaProd, navCatClases, navCatProductos
        );

        aplicarPermisosPorRol();
        configurarClipCatalogos();
        abrirVistaInicialSegunRol();
    }

    private void configurarClipCatalogos() {
        if (boxCatalogosSubmenu != null) {
            Rectangle clip = new Rectangle();
            clip.widthProperty().bind(boxCatalogosSubmenu.widthProperty());
            clip.heightProperty().bind(boxCatalogosSubmenu.heightProperty());
            boxCatalogosSubmenu.setClip(clip);
        }
    }

    private void aplicarPermisosPorRol() {
        setVisibleYManaged(navDashboard, PermisosRol.puedeAcceder(Modulo.DASHBOARD));
        setVisibleYManaged(navMiembros, PermisosRol.puedeAcceder(Modulo.MIEMBROS));
        setVisibleYManaged(navMembresias, PermisosRol.puedeAcceder(Modulo.MEMBRESIAS));
        setVisibleYManaged(navAcceso, PermisosRol.puedeAcceder(Modulo.ACCESO));
        setVisibleYManaged(navPagos, PermisosRol.puedeVerPagosOCaja());
        setVisibleYManaged(navClases, PermisosRol.puedeAcceder(Modulo.CLASES_HORARIOS));
        setVisibleYManaged(navPersonal, PermisosRol.puedeAcceder(Modulo.PERSONAL));
        setVisibleYManaged(navReportes, PermisosRol.puedeAcceder(Modulo.REPORTES));
        setVisibleYManaged(navBitacora, PermisosRol.puedeAcceder(Modulo.BITACORA));

        // Catálogos colapsables
        boolean catAdmin = PermisosRol.puedeAcceder(Modulo.CATALOGOS_ADMIN);
        boolean catProd = PermisosRol.puedeAcceder(Modulo.PRODUCTOS_INVENTARIO);
        setVisibleYManaged(boxSeccionCatalogos, PermisosRol.puedeVerAlgunCatalogo());
        setVisibleYManaged(navCatSexo, catAdmin);
        setVisibleYManaged(navCatRol, catAdmin);
        setVisibleYManaged(navCatTipoMembresia, catAdmin);
        setVisibleYManaged(navCatMetodoPago, catAdmin);
        setVisibleYManaged(navCatCategoriaProd, catAdmin);
        setVisibleYManaged(navCatClases, catAdmin);
        setVisibleYManaged(navCatProductos, catProd);

        // Barra superior
        setVisibleYManaged(boxBusquedaGlobal, PermisosRol.puedeAcceder(Modulo.MIEMBROS));
        setVisibleYManaged(btnAlertas, PermisosRol.puedeAcceder(Modulo.DASHBOARD));
    }

    private void abrirVistaInicialSegunRol() {
        if (PermisosRol.puedeAcceder(Modulo.DASHBOARD)) {
            irDashboard();
        } else if (PermisosRol.puedeAcceder(Modulo.CLASES_HORARIOS)) {
            irClasesHorarios();
        } else if (PermisosRol.puedeVerPagosOCaja()) {
            irPagosCaja();
        } else if (PermisosRol.puedeAcceder(Modulo.MIEMBROS)) {
            irMiembros();
        }
    }

    private void setVisibleYManaged(Node nodo, boolean visible) {
        if (nodo != null) {
            nodo.setVisible(visible);
            nodo.setManaged(visible);
        }
    }

    public static MainLayoutController getInstanciaActiva() {
        return instanciaActiva;
    }

    private void configurarIconos() {
        var logoStream = getClass().getResourceAsStream("/images/infinity_gym_logo.png");
        if (logoStream != null) {
            ImageView logoView = new ImageView(new Image(logoStream));
            logoView.setFitWidth(192);
            logoView.setPreserveRatio(true);
            logoView.setSmooth(true);
            DropShadow glow = new DropShadow(BlurType.ONE_PASS_BOX, Color.web("#A855F7", 0.36), 6, 0.0, 0, 0);
            logoView.setEffect(glow);
            sidebarLogoPane.getChildren().setAll(logoView);
        } else {
            Node logo = MaterialIcons.crearIcono(MaterialIcons.INFINITY_LOGO, 48, "#F5B041");
            sidebarLogoPane.getChildren().setAll(logo);
        }

        // Iconos principales del panel izquierdo
        icoDashboard.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.HOME, 19, "#C084FC"));
        icoMiembros.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.MEMBERS, 19, "#B8AED6"));
        icoMembresias.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.CARD_MEMBERSHIP, 19, "#B8AED6"));
        icoAcceso.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.LOCK_ACCESS, 19, "#B8AED6"));
        icoPagos.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.PAYMENTS, 19, "#B8AED6"));
        icoClases.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.FITNESS_CLASSES, 19, "#B8AED6"));
        icoPersonal.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.STAFF, 19, "#B8AED6"));
        icoReportes.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.PDF_REPORT, 19, "#F5B041"));
        icoBitacora.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.AUDIT, 19, "#B8AED6"));
        icoLogout.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.LOGOUT, 18, "#FCA5A5"));

        // Categoría colapsable Catálogos + Sub-ítems
        icoCatalogos.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.CATALOGS, 19, "#F5B041"));
        icoCatalogosChevron.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.CHEVRON_RIGHT, 18, "#F5B041"));

        icoCatSexo.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.GENDER, 16, "#A855F7"));
        icoCatRol.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.ROLE, 16, "#A855F7"));
        icoCatTipoMembresia.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.PLAN_TYPE, 16, "#F5B041"));
        icoCatMetodoPago.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.PAYMENT_METHOD, 16, "#A855F7"));
        icoCatCategoriaProd.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.CATEGORY, 16, "#A855F7"));
        icoCatClases.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.FITNESS_CLASSES, 16, "#F5B041"));
        icoCatProductos.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.INVENTORY, 16, "#F5B041"));

        // Top bar
        icoSearchTop.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.SEARCH, 16, "#9A8FBC"));
        btnAlertas.setGraphic(MaterialIcons.crearIcono(MaterialIcons.NOTIFICATIONS, 18, "#E9D5FF"));
    }

    private void configurarPerfilUsuario() {
        if (boxAvatarUsuario != null) {
            Tooltip.install(boxAvatarUsuario, new Tooltip("Clic para cambiar tu foto de perfil"));
        }
        refrescarPerfilUsuario();
    }

    public void refrescarPerfilUsuario() {
        UsuarioSesion u = SessionManager.getInstancia().getUsuarioActual();
        if (u != null) {
            lblAvatar.setText(u.getIniciales());
            lblUsuarioNombre.setText(u.getNombreCompleto());
            lblUsuarioRol.setText(u.getRolDesc());
            lblUsuarioRol.setGraphic(MaterialIcons.crearIconoRol(u.getRolDesc(), 12));
            lblUsuarioRol.setGraphicTextGap(5);

            var optImg = fotoService.cargarImagenPersonalizada(u.getRutaFoto());
            if (optImg.isPresent() && imgAvatarUsuario != null) {
                fotoService.aplicarImagenCircular(imgAvatarUsuario, optImg.get(), 34.0);
                imgAvatarUsuario.setVisible(true);
                imgAvatarUsuario.setManaged(true);
                lblAvatar.setVisible(false);
                lblAvatar.setManaged(false);
            } else if (imgAvatarUsuario != null) {
                imgAvatarUsuario.setImage(null);
                imgAvatarUsuario.setVisible(false);
                imgAvatarUsuario.setManaged(false);
                lblAvatar.setVisible(true);
                lblAvatar.setManaged(true);
            }
        }
    }

    @FXML
    private void handleCambiarFotoPropia() {
        UsuarioSesion u = SessionManager.getInstancia().getUsuarioActual();
        if (u == null) {
            return;
        }
        String identidad = u.getNumIdentidad();
        if (identidad == null || identidad.isBlank()) {
            var optDatos = personaFotoDAO.obtenerDatosFotoEmpleado(u.getIdEmpleado());
            if (optDatos.isPresent()) {
                identidad = optDatos.get().numIdentidad();
                u.setNumIdentidad(identidad);
            }
        }
        if (identidad == null || identidad.isBlank()) {
            AlertUtil.mostrarAdvertencia("Migración pendiente",
                    "No se pudo identificar tu registro en BD. Asegúrate de ejecutar sql/03_foto_perfil.sql en MySQL.");
            return;
        }

        var ventana = boxAvatarUsuario != null && boxAvatarUsuario.getScene() != null
                ? boxAvatarUsuario.getScene().getWindow() : null;
        var optArchivo = fotoService.seleccionarArchivoImagen(ventana);
        if (optArchivo.isEmpty()) {
            return;
        }

        try {
            String fotoAnterior = u.getRutaFoto();
            String nuevaRuta = fotoService.guardarFoto(optArchivo.get(), "usuario", identidad);
            personaFotoDAO.actualizarFoto(identidad, nuevaRuta);
            fotoService.eliminarSiEsGestionada(fotoAnterior);
            u.setRutaFoto(nuevaRuta);
            refrescarPerfilUsuario();
            AlertUtil.mostrarExito("Foto actualizada", "Tu fotografía de perfil se actualizó correctamente.");
        } catch (IOException | SQLException ex) {
            AlertUtil.mostrarError("Error al actualizar foto", ex.getMessage());
        }
    }

    @FXML
    public void toggleCatalogos() {
        if (animacionCatalogos != null) {
            animacionCatalogos.stop();
        }
        catalogosExpandido = !catalogosExpandido;

        RotateTransition rt = new RotateTransition(Duration.millis(240), icoCatalogosChevron);
        rt.setToAngle(catalogosExpandido ? 90 : 0);
        rt.setInterpolator(Interpolator.SPLINE(0.22, 1.0, 0.36, 1.0));
        rt.play();

        if (catalogosExpandido) {
            if (!boxSeccionCatalogos.getStyleClass().contains("catalog-liquid-bubble-open")) {
                boxSeccionCatalogos.getStyleClass().add("catalog-liquid-bubble-open");
            }
            boxCatalogosSubmenu.setVisible(true);
            boxCatalogosSubmenu.setManaged(true);

            long visibles = boxCatalogosSubmenu.getChildren().stream().filter(Node::isManaged).count();
            double targetHeight = 16.0 + (visibles * 33.0) + Math.max(0, visibles - 1) * 3.0;
            double startH = Math.max(0.0, boxCatalogosSubmenu.getHeight());

            Interpolator easeOut = Interpolator.SPLINE(0.22, 0.96, 0.36, 1.0);
            Interpolator settle = Interpolator.EASE_BOTH;
            animacionCatalogos = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(boxCatalogosSubmenu.prefHeightProperty(), startH),
                            new KeyValue(boxCatalogosSubmenu.maxHeightProperty(), startH),
                            new KeyValue(boxSeccionCatalogos.scaleXProperty(), 1.0)),
                    new KeyFrame(Duration.millis(190),
                            new KeyValue(boxCatalogosSubmenu.prefHeightProperty(), targetHeight + 6.0, easeOut),
                            new KeyValue(boxCatalogosSubmenu.maxHeightProperty(), targetHeight + 6.0, easeOut),
                            new KeyValue(boxSeccionCatalogos.scaleXProperty(), 1.022, easeOut)),
                    new KeyFrame(Duration.millis(290),
                            new KeyValue(boxCatalogosSubmenu.prefHeightProperty(), targetHeight, settle),
                            new KeyValue(boxCatalogosSubmenu.maxHeightProperty(), targetHeight, settle),
                            new KeyValue(boxSeccionCatalogos.scaleXProperty(), 1.0, settle))
            );
            animacionCatalogos.setOnFinished(e -> {
                boxCatalogosSubmenu.setPrefHeight(VBox.USE_COMPUTED_SIZE);
                boxCatalogosSubmenu.setMaxHeight(VBox.USE_COMPUTED_SIZE);
                Platform.runLater(this::centrarCatalogosEnSidebar);
            });
            animacionCatalogos.play();
        } else {
            double startH = boxCatalogosSubmenu.getHeight();
            boxCatalogosSubmenu.setPrefHeight(startH);
            boxCatalogosSubmenu.setMaxHeight(startH);

            Interpolator smoothClose = Interpolator.SPLINE(0.40, 0.0, 0.20, 1.0);
            animacionCatalogos = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(boxCatalogosSubmenu.prefHeightProperty(), startH),
                            new KeyValue(boxCatalogosSubmenu.maxHeightProperty(), startH),
                            new KeyValue(boxSeccionCatalogos.scaleXProperty(), 1.0)),
                    new KeyFrame(Duration.millis(110),
                            new KeyValue(boxSeccionCatalogos.scaleXProperty(), 0.985, Interpolator.EASE_IN)),
                    new KeyFrame(Duration.millis(220),
                            new KeyValue(boxCatalogosSubmenu.prefHeightProperty(), 0.0, smoothClose),
                            new KeyValue(boxCatalogosSubmenu.maxHeightProperty(), 0.0, smoothClose),
                            new KeyValue(boxSeccionCatalogos.scaleXProperty(), 1.0, smoothClose))
            );
            animacionCatalogos.setOnFinished(e -> {
                boxCatalogosSubmenu.setVisible(false);
                boxCatalogosSubmenu.setManaged(false);
                boxSeccionCatalogos.getStyleClass().remove("catalog-liquid-bubble-open");
            });
            animacionCatalogos.play();
        }
    }

    private void centrarCatalogosEnSidebar() {
        if (scrollSidebar == null || scrollSidebar.getContent() == null || boxSeccionCatalogos == null) {
            return;
        }
        scrollSidebar.layout();
        double contentH = scrollSidebar.getContent().getBoundsInLocal().getHeight();
        double viewportH = scrollSidebar.getViewportBounds().getHeight();
        double maxScroll = contentH - viewportH;
        if (maxScroll <= 1.0) {
            return;
        }

        var bounds = boxSeccionCatalogos.getBoundsInParent();
        double bubbleCenterY = bounds.getMinY() + bounds.getHeight() * 0.5;
        double desiredTop = bubbleCenterY - viewportH * 0.5;
        double targetV = Math.max(0.0, Math.min(1.0, desiredTop / maxScroll));

        Timeline scrollAnim = new Timeline(
                new KeyFrame(Duration.millis(260),
                        new KeyValue(scrollSidebar.vvalueProperty(), targetV, Interpolator.EASE_BOTH))
        );
        scrollAnim.play();
    }

    private void marcarActivo(HBox activo) {
        for (HBox item : todosLosItems) {
            item.getStyleClass().remove("nav-item-active");
        }
        if (activo != null && !activo.getStyleClass().contains("nav-item-active")) {
            activo.getStyleClass().add("nav-item-active");
        }
    }

    private void aplicarIconoTituloPagina(HBox navItem) {
        if (lblTituloPagina == null || navItem == null) return;
        String path = MaterialIcons.HOME;
        String color = "#C084FC";
        if (navItem == navDashboard) { path = MaterialIcons.HOME; color = "#C084FC"; }
        else if (navItem == navMiembros) { path = MaterialIcons.MEMBERS; color = "#C084FC"; }
        else if (navItem == navMembresias) { path = MaterialIcons.CARD_MEMBERSHIP; color = "#F5B041"; }
        else if (navItem == navAcceso) { path = MaterialIcons.LOCK_ACCESS; color = "#2DD4BF"; }
        else if (navItem == navPagos) { path = MaterialIcons.PAYMENTS; color = "#34D399"; }
        else if (navItem == navClases) { path = MaterialIcons.FITNESS_CLASSES; color = "#F5B041"; }
        else if (navItem == navPersonal) { path = MaterialIcons.STAFF; color = "#C084FC"; }
        else if (navItem == navReportes) { path = MaterialIcons.PDF_REPORT; color = "#F5B041"; }
        else if (navItem == navBitacora) { path = MaterialIcons.AUDIT; color = "#C084FC"; }
        else if (navItem == navCatSexo) { path = MaterialIcons.GENDER; color = "#F472B6"; }
        else if (navItem == navCatRol) { path = MaterialIcons.ROLE; color = "#F5B041"; }
        else if (navItem == navCatTipoMembresia) { path = MaterialIcons.STAR_VIP; color = "#FDE047"; }
        else if (navItem == navCatMetodoPago) { path = MaterialIcons.CASH; color = "#34D399"; }
        else if (navItem == navCatCategoriaProd) { path = MaterialIcons.CATEGORY; color = "#38BDF8"; }
        else if (navItem == navCatClases) { path = MaterialIcons.FITNESS_CLASSES; color = "#F5B041"; }
        else if (navItem == navCatProductos) { path = MaterialIcons.INVENTORY; color = "#F5B041"; }
        MaterialIcons.aplicarIconoLabel(lblTituloPagina, path, 22, color);
    }

    private <T> T cargarVista(String fxmlPath, String titulo, String subtitulo, HBox navItem) {
        return cargarVistaConClave(fxmlPath, fxmlPath, titulo, subtitulo, navItem, true);
    }

    @SuppressWarnings("unchecked")
    private <T> T cargarVistaConClave(String cacheKey, String fxmlPath, String titulo,
                                      String subtitulo, HBox navItem, boolean refrescarSiCacheada) {
        try {
            VistaCacheada cacheada = cacheVistas.get(cacheKey);
            boolean yaExistia = (cacheada != null);
            if (!yaExistia) {
                FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                        getClass().getResource(fxmlPath), "No se encontró " + fxmlPath));
                Node vista = loader.load();
                cacheada = new VistaCacheada(vista, loader.getController());
                cacheVistas.put(cacheKey, cacheada);
            }

            contentArea.getChildren().setAll(cacheada.nodo());
            lblTituloPagina.setText(titulo);
            aplicarIconoTituloPagina(navItem);
            lblSubtituloPagina.setText(subtitulo);
            marcarActivo(navItem);

            if (yaExistia && refrescarSiCacheada && cacheada.controller() instanceof Refrescable ref) {
                ref.refrescarVista();
            }
            return (T) cacheada.controller();
        } catch (IOException e) {
            AlertUtil.mostrarError("Error al cargar vista", "No se pudo abrir " + titulo + ": " + e.getMessage());
            return null;
        }
    }

    @FXML
    public void irDashboard() {
        cargarVista("/fxml/DashboardView.fxml", "Dashboard de Gimnasio",
                "KPIs en tiempo real, gráficos de crecimiento e ingresos y accesos recientes", navDashboard);
    }

    @FXML
    public void irMiembros() {
        cargarVista("/fxml/SociosView.fxml", "Gestión de Miembros",
                "CRUD seguro mediante procedimientos almacenados, historial médico y eliminado lógico", navMiembros);
    }

    @FXML
    public void irMembresias() {
        cargarVista("/fxml/MembresiasView.fxml", "Planes de Membresía",
                "Asignación, vigencia y control de membresías activas", navMembresias);
    }

    @FXML
    public void irAcceso() {
        cargarVista("/fxml/AccesoView.fxml", "Control de Acceso",
                "Registro de check-in con validación automática de membresía vigente", navAcceso);
    }

    @FXML
    public void irPagosCaja() {
        cargarVista("/fxml/PagosCajaView.fxml", "Pagos y Caja",
                "Cobro de membresías y ventas de tienda con descuento automático de inventario", navPagos);
    }

    @FXML
    public void irClasesHorarios() {
        cargarVista("/fxml/ClasesHorariosView.fxml", "Clases y Horarios",
                "Programación semanal de clases grupales e inscripciones de socios", navClases);
    }

    @FXML
    public void irPersonal() {
        cargarVista("/fxml/PersonalView.fxml", "Personal, Entrenadores y Usuarios",
                "Administración de empleados, entrenadores y cuentas de acceso", navPersonal);
    }

    @FXML
    public void irReportes() {
        cargarVista("/fxml/ReportesView.fxml", "Centro de Reportes PDF",
                "Exportación de reportes gerenciales, operativos, financieros y de auditoría", navReportes);
    }

    @FXML
    public void irBitacora() {
        cargarVista("/fxml/BitacoraView.fxml", "Bitácora de Auditoría",
                "Trazabilidad completa de inicios de sesión y operaciones CRUD", navBitacora);
    }

    // ==================== VISTAS DE CATÁLOGOS ====================

    private void abrirCatalogoSimple(CatalogoDAO.TipoCatalogoSimple tipo, String titulo, String subtitulo, HBox navItem) {
        String key = "CATALOGO_" + tipo.name();
        boolean yaCacheado = cacheVistas.containsKey(key);
        CatalogoSimpleController ctrl = cargarVistaConClave(key, "/fxml/CatalogoSimpleView.fxml",
                titulo, subtitulo, navItem, true);
        if (ctrl != null && !yaCacheado) {
            ctrl.configurarCatalogo(tipo, titulo);
        }
    }

    @FXML public void irCatSexo() {
        abrirCatalogoSimple(CatalogoDAO.TipoCatalogoSimple.SEXO, "Catálogo de Sexos",
                "Administración del catálogo 'sexo' con eliminado lógico", navCatSexo);
    }

    @FXML public void irCatRol() {
        abrirCatalogoSimple(CatalogoDAO.TipoCatalogoSimple.ROL, "Catálogo de Roles",
                "Administración de roles de empleados con eliminado lógico", navCatRol);
    }

    @FXML public void irCatMetodoPago() {
        abrirCatalogoSimple(CatalogoDAO.TipoCatalogoSimple.METODO_PAGO, "Catálogo de Métodos de Pago",
                "Formas de pago habilitadas para caja y membresías", navCatMetodoPago);
    }

    @FXML public void irCatCategoriaProd() {
        abrirCatalogoSimple(CatalogoDAO.TipoCatalogoSimple.CATEGORIA_PRODUCTO, "Categorías de Producto",
                "Clasificación de artículos de la tienda del gimnasio", navCatCategoriaProd);
    }

    @FXML public void irCatTipoMembresia() {
        cargarVista("/fxml/TipoMembresiaView.fxml", "Catálogo: Tipos de Membresía",
                "Duración en días, precios y descuentos por plan", navCatTipoMembresia);
    }

    @FXML public void irCatClases() {
        cargarVista("/fxml/CatalogoClaseView.fxml", "Catálogo de Clases",
                "Disciplinas deportivas, descripción y duración en minutos", navCatClases);
    }

    @FXML public void irCatProductos() {
        cargarVista("/fxml/ProductosView.fxml", "Catálogo: Productos e Inventario",
                "Gestión de artículos, existencias, stock mínimo y movimientos", navCatProductos);
    }

    @FXML
    private void handleBusquedaGlobal() {
        if (!PermisosRol.puedeAcceder(Modulo.MIEMBROS)) {
            AlertUtil.mostrarAdvertencia("Acceso restringido", "Tu rol no tiene permiso para consultar el módulo de Miembros.");
            return;
        }
        String termino = txtBusquedaGlobal.getText() != null ? txtBusquedaGlobal.getText().trim() : "";
        SociosController ctrl = cargarVistaConClave("/fxml/SociosView.fxml", "/fxml/SociosView.fxml",
                "Gestión de Miembros", "Resultados de búsqueda para: " + termino, navMiembros, false);
        if (ctrl != null) {
            ctrl.aplicarFiltroExterno(termino);
        }
    }

    @FXML
    private void handleVerAlertas() {
        try {
            DashboardResumen r = dashboardDAO.obtenerKPIs();
            String msg = String.format(
                    "• Membresías por expirar (próximos 7 días): %d\n" +
                    "• Productos con stock bajo o agotado: %d\n" +
                    "• Check-ins exitosos hoy: %d\n" +
                    "• Miembros activos totales: %d",
                    r.getMembresiasExpirando(), r.getStockBajo(), r.getCheckinsHoy(), r.getMiembrosActivos()
            );
            AlertUtil.mostrarInfo("Centro de Alertas — Infinity Gym", msg);
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", "No se pudieron consultar las alertas: " + e.getMessage());
        }
    }

    @FXML
    private void handleCerrarSesion() {
        if (AlertUtil.confirmar("Cerrar Sesión", "¿Deseas cerrar tu sesión actual?")) {
            UsuarioSesion u = SessionManager.getInstancia().getUsuarioActual();
            if (u != null) {
                bitacoraDAO.registrar("usuario", "LOGOUT", "Cierre de sesión de " + u.getUsuarioNombre(), u.getIdUsuario());
            }
            if (fondoEspacial != null) {
                fondoEspacial.detener();
            }
            cacheVistas.clear();
            contentArea.getChildren().clear();
            instanciaActiva = null;
            SessionManager.getInstancia().cerrarSesion();
            try {
                MainApp.mostrarLogin();
            } catch (IOException e) {
                AlertUtil.mostrarError("Error", "No se pudo volver al inicio de sesión: " + e.getMessage());
            }
        }
    }
}
