package com.infinitygym.controller;

import com.infinitygym.dao.AccesoDAO;
import com.infinitygym.dao.SocioDAO;
import com.infinitygym.model.Acceso;
import com.infinitygym.model.Socio;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.BuscadorComboUtil;
import com.infinitygym.util.FotoPerfilService;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.PermisosRol;
import com.infinitygym.util.ValidacionUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class AccesoController implements Refrescable {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final double AVATAR_SELECTOR_SIZE = 64.0;
    private static final double AVATAR_RESULTADO_SIZE = 40.0;
    private static final double AVATAR_TABLA_SIZE = 28.0;

    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private TextField txtBuscarMiembro, txtMotivo, txtBuscar;
    @FXML private ImageView imgFotoSocioAcceso, imgFotoResultado;
    @FXML private Button btnCambiarFotoAcceso;
    @FXML private HBox boxResultado;
    @FXML private Label lblResultadoBadge, lblResultadoDetalle, lblCoincidencias;

    @FXML private TableView<Acceso> tblAccesos;
    @FXML private TableColumn<Acceso, String> colFecha, colIdentidad, colSocio, colResultado, colMembresia, colMotivo;

    private final AccesoDAO accesoDAO = new AccesoDAO();
    private final SocioDAO socioDAO = new SocioDAO();
    private final FotoPerfilService fotoService = FotoPerfilService.getInstancia();
    private BuscadorComboUtil.BuscadorCombo<Socio> buscadorMiembros;

    @FXML
    public void initialize() {
        MaterialIcons.aplicarIconoBoton(btnCambiarFotoAcceso, MaterialIcons.CAMERA, 14, "#E9D5FF");

        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaHora() != null ? c.getValue().getFechaHora().format(FMT) : "—"));
        colFecha.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.CLOCK, 14, "#93C5FD")));
        colIdentidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumIdentidad()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreSocio()));
        colSocio.setCellFactory(col -> crearCeldaSocioConFoto());
        colMembresia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoMembresia()));
        colMembresia.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoMembresia(desc, 15)));
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getResultado()));
        colResultado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    boolean permitido = "Permitido".equalsIgnoreCase(item);
                    Label pill = new Label(item);
                    pill.setGraphic(MaterialIcons.crearIcono(
                            permitido ? MaterialIcons.CHECK_CIRCLE : MaterialIcons.BLOCK_DENIED,
                            13,
                            permitido ? "#5EEAD4" : "#FCA5A5"
                    ));
                    pill.setGraphicTextGap(5);
                    pill.getStyleClass().add(permitido ? "badge-active" : "badge-inactive");
                    setGraphic(pill);
                    setText(null);
                }
            }
        });

        buscadorMiembros = BuscadorComboUtil.paraMiembros(txtBuscarMiembro, cmbSocio, lblCoincidencias);
        cmbSocio.valueProperty().addListener((obs, oldSocio, newSocio) -> actualizarFotoSeleccion(newSocio));

        if (PermisosRol.esSoloLecturaMiembros() && btnCambiarFotoAcceso != null) {
            btnCambiarFotoAcceso.setVisible(false);
            btnCambiarFotoAcceso.setManaged(false);
        }

        actualizarFotoSeleccion(null);
        cargarSocios();
        cargarDatos();
    }

    @Override
    public void refrescarVista() {
        Socio previo = cmbSocio.getValue();
        cargarSocios();
        if (previo != null) {
            cmbSocio.getItems().stream()
                    .filter(s -> s.getIdSocio() == previo.getIdSocio())
                    .findFirst()
                    .ifPresent(cmbSocio::setValue);
        }
        cargarDatos();
    }

    private void cargarSocios() {
        try {
            buscadorMiembros.actualizarDatos(socioDAO.listar("", true));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", "No se pudieron cargar miembros: " + e.getMessage());
        }
    }

    @FXML
    public void cargarDatos() {
        try {
            tblAccesos.setItems(FXCollections.observableArrayList(accesoDAO.listar(txtBuscar.getText(), 150)));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarFotoSocio() {
        Socio socio = cmbSocio.getValue();
        if (socio == null || socio.getNumIdentidad() == null || socio.getNumIdentidad().isBlank()) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona primero un miembro para cambiar su fotografía.");
            return;
        }
        var ventana = imgFotoSocioAcceso != null && imgFotoSocioAcceso.getScene() != null
                ? imgFotoSocioAcceso.getScene().getWindow() : null;
        var optArchivo = fotoService.seleccionarArchivoImagen(ventana);
        if (optArchivo.isEmpty()) {
            return;
        }

        File elegido = optArchivo.get();
        try {
            String fotoAnterior = socio.getRutaFoto();
            String nuevaRuta = fotoService.guardarFoto(elegido, "socio", socio.getNumIdentidad());
            socioDAO.actualizarFoto(socio.getNumIdentidad(), nuevaRuta);
            fotoService.eliminarSiEsGestionada(fotoAnterior);
            socio.setRutaFoto(nuevaRuta);
            actualizarFotoSeleccion(socio);
            cargarDatos();
            AlertUtil.mostrarExito("Foto actualizada", "Fotografía de " + socio.getNombreCompleto() + " actualizada.");
        } catch (IOException | SQLException ex) {
            AlertUtil.mostrarError("Error al actualizar foto", ex.getMessage());
        }
    }

    @FXML
    private void handleCheckIn() {
        Socio socio = cmbSocio.getValue();
        if (socio == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Busca o selecciona un miembro para registrar el check-in.");
            return;
        }
        String motivo = txtMotivo.getText() != null ? txtMotivo.getText().trim() : "";
        if (ValidacionUtil.excedeLongitud(motivo, 45)) {
            AlertUtil.mostrarAdvertencia("Observación demasiado larga",
                    "La observación / motivo del acceso no puede superar 45 caracteres.");
            return;
        }
        try {
            AccesoDAO.ResultadoAcceso res = accesoDAO.registrarAcceso(socio.getIdSocio(), motivo);
            boolean permitido = "Permitido".equalsIgnoreCase(res.resultado());

            fotoService.mostrarFotoCircular(imgFotoResultado, socio.getRutaFoto(), AVATAR_RESULTADO_SIZE);
            lblResultadoBadge.getStyleClass().removeAll("badge-active", "badge-inactive");
            lblResultadoBadge.getStyleClass().add(permitido ? "badge-active" : "badge-inactive");
            lblResultadoBadge.setGraphic(MaterialIcons.crearIcono(
                    permitido ? MaterialIcons.CHECK_CIRCLE : MaterialIcons.BLOCK_DENIED,
                    14,
                    permitido ? "#5EEAD4" : "#FCA5A5"
            ));
            lblResultadoBadge.setGraphicTextGap(6);
            lblResultadoBadge.setText(res.resultado().toUpperCase());
            lblResultadoDetalle.setText(socio.getNombreCompleto() + " — " + res.motivo());

            boxResultado.setStyle(permitido
                    ? "-fx-background-color: rgba(16,185,129,0.14); -fx-border-color: rgba(16,185,129,0.45); -fx-padding: 12 16; -fx-background-radius: 12; -fx-border-radius: 12;"
                    : "-fx-background-color: rgba(239,68,68,0.14); -fx-border-color: rgba(239,68,68,0.45); -fx-padding: 12 16; -fx-background-radius: 12; -fx-border-radius: 12;");
            boxResultado.setVisible(true);
            boxResultado.setManaged(true);

            txtMotivo.clear();
            if (txtBuscarMiembro != null) {
                txtBuscarMiembro.clear();
            }
            cargarDatos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error al registrar acceso", e.getMessage());
        }
    }

    private void actualizarFotoSeleccion(Socio socio) {
        String ruta = socio != null ? socio.getRutaFoto() : null;
        fotoService.mostrarFotoCircular(imgFotoSocioAcceso, ruta, AVATAR_SELECTOR_SIZE);
        if (btnCambiarFotoAcceso != null) {
            btnCambiarFotoAcceso.setDisable(socio == null);
        }
    }

    private TableCell<Acceso, String> crearCeldaSocioConFoto() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String nombre, boolean empty) {
                super.updateItem(nombre, empty);
                if (empty || nombre == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Acceso fila = getTableRow() != null ? getTableRow().getItem() : null;
                String fotoRuta = fila != null ? fila.getFotoSocio() : null;

                var optImg = fotoService.cargarImagenPersonalizada(fotoRuta);
                HBox box;
                Label lblNombre = new Label(nombre);
                lblNombre.setStyle("-fx-text-fill: #F5F3FF; -fx-font-weight: 600;");

                if (optImg.isPresent()) {
                    ImageView iv = new ImageView();
                    fotoService.aplicarImagenCircular(iv, optImg.get(), AVATAR_TABLA_SIZE);
                    box = new HBox(10, iv, lblNombre);
                } else {
                    Label avatar = new Label(obtenerIniciales(nombre));
                    avatar.setStyle("-fx-background-color: linear-gradient(to bottom right, #7C3AED, #F59E0B);" +
                            "-fx-text-fill: white; -fx-font-weight: 700; -fx-font-size: 10.5px;" +
                            "-fx-min-width: 28; -fx-min-height: 28; -fx-max-width: 28; -fx-max-height: 28;" +
                            "-fx-alignment: center; -fx-background-radius: 50;");
                    box = new HBox(10, avatar, lblNombre);
                }
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
                setText(null);
            }
        };
    }

    private String obtenerIniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) return "IG";
        String[] p = nombre.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, Math.min(2, p[0].length())).toUpperCase();
        return (p[0].substring(0, 1) + p[p.length - 1].substring(0, 1)).toUpperCase();
    }
}
