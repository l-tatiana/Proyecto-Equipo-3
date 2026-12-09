package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.dao.SocioDAO;
import com.infinitygym.model.CatalogoItem;
import com.infinitygym.model.Socio;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.FotoPerfilService;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.PermisosRol;
import com.infinitygym.util.ReportePDFService;
import com.infinitygym.util.ValidacionUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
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
import java.time.LocalDate;
import java.time.Period;

public class SociosController implements Refrescable {

    private static final double AVATAR_SIZE = 76.0;

    @FXML private TextField txtBuscar, txtIdentidad, txtNombres, txtApellidos, txtTelefono, txtCorreo, txtAlergias, txtLesiones;
    @FXML private DatePicker dpFechaNac;
    @FXML private ComboBox<CatalogoItem> cmbSexo;
    @FXML private ComboBox<String> cmbTipoSangre;
    @FXML private CheckBox chkMostrarInactivos;
    @FXML private Button btnGuardar, btnEstado, btnCambiarFoto, btnQuitarFoto;
    @FXML private ImageView imgFotoSocio;
    @FXML private Label lblNombreFoto;

    @FXML private TableView<Socio> tblSocios;
    @FXML private TableColumn<Socio, Number> colId;
    @FXML private TableColumn<Socio, String> colIdentidad, colNombre, colTelefono, colCorreo, colSexo, colSangre, colEstado;

    private final SocioDAO socioDAO = new SocioDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private final FotoPerfilService fotoService = FotoPerfilService.getInstancia();
    private Socio seleccionado;
    private File archivoFotoPendiente;
    private String rutaFotoActual;

    @FXML
    public void initialize() {
        ValidacionUtil.aplicarMascaraIdentidad(txtIdentidad);
        ValidacionUtil.aplicarMascaraTelefono(txtTelefono);
        cmbTipoSangre.setItems(FXCollections.observableArrayList("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"));
        MaterialIcons.configurarComboConIcono(cmbSexo, desc -> MaterialIcons.crearIconoSexo(desc, 16));
        MaterialIcons.aplicarIconoBoton(btnCambiarFoto, MaterialIcons.CAMERA, 14, "#E9D5FF");
        if (btnQuitarFoto != null) {
            btnQuitarFoto.setGraphic(MaterialIcons.crearIcono(MaterialIcons.DELETE, 15, "#FCA5A5"));
            btnQuitarFoto.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        }
        MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.SAVE, 15, "#FFFFFF");
        actualizarBtnEstado(true);

        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdSocio()));
        colIdentidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumIdentidad()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colNombre.setCellFactory(col -> crearCeldaNombreConAvatar());
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        colTelefono.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.PHONE, 14, "#93C5FD")));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreo()));
        colCorreo.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.EMAIL, 14, "#C4B5FD")));
        colSexo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSexoDesc()));
        colSexo.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoSexo(desc, 16)));
        colSangre.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTipoSangre() != null ? c.getValue().getTipoSangre() : "—"));
        colSangre.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.BLOOD_DROP, 14, "#F87171")));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblSocios.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            seleccionado = n;
            if (n != null) {
                txtIdentidad.setText(n.getNumIdentidad());
                txtIdentidad.setDisable(true);
                txtNombres.setText(n.getNombres());
                txtApellidos.setText(n.getApellidos());
                dpFechaNac.setValue(n.getFechaNacimiento());
                txtTelefono.setText(n.getTelefono());
                txtCorreo.setText(n.getCorreo());
                cmbTipoSangre.setValue(n.getTipoSangre());
                txtAlergias.setText(n.getAlergias() != null ? n.getAlergias() : "");
                txtLesiones.setText(n.getLesiones() != null ? n.getLesiones() : "");
                cmbSexo.getItems().stream()
                        .filter(sx -> sx.getId() == n.getIdSexo())
                        .findFirst().ifPresent(cmbSexo::setValue);
                archivoFotoPendiente = null;
                rutaFotoActual = n.getRutaFoto();
                actualizarVistaFoto(rutaFotoActual);
                btnGuardar.setText("Actualizar Miembro");
                actualizarBtnEstado(n.isActivo());
            } else {
                handleLimpiar();
            }
        });

        actualizarVistaFoto(null);
        cargarSexos();
        cargarDatos();

        if (PermisosRol.esSoloLecturaMiembros()) {
            aplicarModoSoloConsulta();
        }
    }

    private void aplicarModoSoloConsulta() {
        txtIdentidad.setEditable(false);
        txtNombres.setEditable(false);
        txtApellidos.setEditable(false);
        txtTelefono.setEditable(false);
        txtCorreo.setEditable(false);
        txtAlergias.setEditable(false);
        txtLesiones.setEditable(false);
        dpFechaNac.setDisable(true);
        cmbSexo.setDisable(true);
        cmbTipoSangre.setDisable(true);
        chkMostrarInactivos.setVisible(false);
        chkMostrarInactivos.setManaged(false);
        btnGuardar.setVisible(false);
        btnGuardar.setManaged(false);
        btnEstado.setVisible(false);
        btnEstado.setManaged(false);
        if (btnCambiarFoto != null) {
            btnCambiarFoto.setVisible(false);
            btnCambiarFoto.setManaged(false);
        }
        if (btnQuitarFoto != null) {
            btnQuitarFoto.setVisible(false);
            btnQuitarFoto.setManaged(false);
        }
    }

    @Override
    public void refrescarVista() {
        cargarSexos();
        cargarDatos();
    }

    public void aplicarFiltroExterno(String termino) {
        txtBuscar.setText(termino);
        cargarDatos();
    }

    private void cargarSexos() {
        try {
            cmbSexo.setItems(FXCollections.observableArrayList(
                    catalogoDAO.listarSimple(CatalogoDAO.TipoCatalogoSimple.SEXO, false)));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", "No se pudo cargar el catálogo de sexos: " + e.getMessage());
        }
    }

    @FXML
    public void cargarDatos() {
        try {
            tblSocios.setItems(FXCollections.observableArrayList(
                    socioDAO.listar(txtBuscar.getText(), chkMostrarInactivos.isSelected())));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarFoto() {
        var ventana = imgFotoSocio != null && imgFotoSocio.getScene() != null
                ? imgFotoSocio.getScene().getWindow() : null;
        var optArchivo = fotoService.seleccionarArchivoImagen(ventana);
        if (optArchivo.isEmpty()) {
            return;
        }
        File elegido = optArchivo.get();

        // Si hay un socio existente seleccionado, copiar y persistir inmediatamente en BD
        if (seleccionado != null && seleccionado.getNumIdentidad() != null && !seleccionado.getNumIdentidad().isBlank()) {
            try {
                String fotoAnterior = seleccionado.getRutaFoto();
                String nuevaRuta = fotoService.guardarFoto(elegido, "socio", seleccionado.getNumIdentidad());
                socioDAO.actualizarFoto(seleccionado.getNumIdentidad(), nuevaRuta);
                fotoService.eliminarSiEsGestionada(fotoAnterior);
                seleccionado.setRutaFoto(nuevaRuta);
                rutaFotoActual = nuevaRuta;
                archivoFotoPendiente = null;
                actualizarVistaFoto(nuevaRuta);
                tblSocios.refresh();
                AlertUtil.mostrarExito("Foto actualizada", "Fotografía de perfil guardada correctamente.");
            } catch (IOException | SQLException ex) {
                AlertUtil.mostrarError("Error al guardar foto", ex.getMessage());
            }
        } else {
            // Socio nuevo en creación: previsualizar y copiar al pulsar Registrar Miembro
            archivoFotoPendiente = elegido;
            fotoService.aplicarImagenCircular(imgFotoSocio, fotoService.cargarVistaPreviaArchivo(elegido), AVATAR_SIZE);
            if (lblNombreFoto != null) {
                lblNombreFoto.setText(elegido.getName() + " (pendiente)");
            }
        }
    }

    @FXML
    private void handleQuitarFoto() {
        if (seleccionado != null) {
            if (seleccionado.getRutaFoto() == null || seleccionado.getRutaFoto().isBlank()) {
                return;
            }
            if (!AlertUtil.confirmar("Quitar fotografía", "¿Deseas quitar la foto de perfil de " + seleccionado.getNombreCompleto() + "?")) {
                return;
            }
            try {
                String fotoAnterior = seleccionado.getRutaFoto();
                socioDAO.actualizarFoto(seleccionado.getNumIdentidad(), null);
                fotoService.eliminarSiEsGestionada(fotoAnterior);
                seleccionado.setRutaFoto(null);
                rutaFotoActual = null;
                archivoFotoPendiente = null;
                actualizarVistaFoto(null);
                tblSocios.refresh();
            } catch (SQLException ex) {
                AlertUtil.mostrarError("Error al quitar foto", ex.getMessage());
            }
        } else {
            archivoFotoPendiente = null;
            rutaFotoActual = null;
            actualizarVistaFoto(null);
        }
    }

    @FXML
    private void handleGuardar() {
        if (txtIdentidad.getText().isBlank() || txtNombres.getText().isBlank() || txtApellidos.getText().isBlank()
                || txtTelefono.getText().isBlank() || txtCorreo.getText().isBlank() || cmbSexo.getValue() == null) {
            AlertUtil.mostrarAdvertencia("Campos requeridos", "Completa identidad, nombres, apellidos, teléfono, correo y sexo.");
            return;
        }
        String identidadNormalizada;
        if (seleccionado == null) {
            identidadNormalizada = ValidacionUtil.normalizarIdentidad(txtIdentidad.getText());
            if (identidadNormalizada == null) {
                AlertUtil.mostrarAdvertencia("Identidad inválida",
                        "El número de identidad debe tener exactamente 13 dígitos (formato 0000-0000-00000).");
                return;
            }
            txtIdentidad.setText(identidadNormalizada);
        } else {
            identidadNormalizada = seleccionado.getNumIdentidad();
        }
        if (!ValidacionUtil.contieneLetras(txtNombres.getText()) || !ValidacionUtil.contieneLetras(txtApellidos.getText())) {
            AlertUtil.mostrarAdvertencia("Nombre inválido", "Los nombres y apellidos deben contener letras válidas.");
            return;
        }
        if (ValidacionUtil.excedeLongitud(txtNombres.getText(), 45) || ValidacionUtil.excedeLongitud(txtApellidos.getText(), 45)) {
            AlertUtil.mostrarAdvertencia("Texto demasiado largo", "Nombres y apellidos no pueden superar 45 caracteres.");
            return;
        }
        String telefonoNormalizado = ValidacionUtil.normalizarTelefono(txtTelefono.getText());
        if (telefonoNormalizado == null) {
            AlertUtil.mostrarAdvertencia("Teléfono inválido",
                    "El teléfono debe tener exactamente 8 dígitos (ejemplo: 9999-8888).");
            return;
        }
        txtTelefono.setText(telefonoNormalizado);
        if (!ValidacionUtil.esCorreoValido(txtCorreo.getText())) {
            AlertUtil.mostrarAdvertencia("Correo inválido",
                    "Ingresa un correo electrónico válido (ejemplo: usuario@dominio.com, máximo 100 caracteres).");
            return;
        }
        if (ValidacionUtil.excedeLongitud(txtAlergias.getText(), 100) || ValidacionUtil.excedeLongitud(txtLesiones.getText(), 100)) {
            AlertUtil.mostrarAdvertencia("Texto demasiado largo", "Alergias y lesiones no pueden superar 100 caracteres cada una.");
            return;
        }
        LocalDate fechaNac = dpFechaNac.getValue();
        if (fechaNac != null) {
            LocalDate hoy = LocalDate.now();
            if (fechaNac.isAfter(hoy)) {
                AlertUtil.mostrarAdvertencia("Fecha inválida", "La fecha de nacimiento no puede ser futura.");
                return;
            }
            int edad = Period.between(fechaNac, hoy).getYears();
            if (edad < 10) {
                AlertUtil.mostrarAdvertencia("Edad no permitida",
                        "No se pueden registrar personas menores de 10 años (edad calculada: " + edad + " años).");
                return;
            }
            if (edad > 90) {
                AlertUtil.mostrarAdvertencia("Edad no permitida",
                        "No se pueden registrar personas mayores de 90 años (edad calculada: " + edad + " años).");
                return;
            }
            if (edad <= 18) {
                boolean autorizado = AlertUtil.confirmar("Autorización de adulto requerida",
                        "La persona tiene " + edad + " años (rango 10-18 años) y requiere la autorización de un adulto responsable.\n\n"
                                + "¿Confirmas que cuenta con la autorización de su padre, madre o tutor?");
                if (!autorizado) {
                    return;
                }
            }
        }
        try {
            Socio s = seleccionado != null ? seleccionado : new Socio();
            s.setNumIdentidad(identidadNormalizada);
            s.setNombres(txtNombres.getText().trim());
            s.setApellidos(txtApellidos.getText().trim());
            s.setFechaNacimiento(dpFechaNac.getValue());
            s.setTelefono(telefonoNormalizado);
            s.setCorreo(txtCorreo.getText().trim());
            s.setIdSexo(cmbSexo.getValue().getId());
            s.setTipoSangre(cmbTipoSangre.getValue());
            s.setAlergias(txtAlergias.getText().trim());
            s.setLesiones(txtLesiones.getText().trim());

            if (archivoFotoPendiente != null) {
                String fotoAnterior = s.getRutaFoto();
                String nuevaRuta = fotoService.guardarFoto(archivoFotoPendiente, "socio", s.getNumIdentidad());
                s.setRutaFoto(nuevaRuta);
                fotoService.eliminarSiEsGestionada(fotoAnterior);
            } else {
                s.setRutaFoto(rutaFotoActual);
            }

            if (seleccionado == null) {
                socioDAO.insertar(s);
                AlertUtil.mostrarExito("Registrado", "Miembro registrado exitosamente.");
            } else {
                socioDAO.actualizar(s);
                AlertUtil.mostrarExito("Actualizado", "Datos del miembro actualizados.");
            }
            handleLimpiar();
            cargarDatos();
        } catch (IOException | SQLException e) {
            AlertUtil.mostrarError("Error al guardar", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarEstado() {
        if (seleccionado == null) {
            AlertUtil.mostrarAdvertencia("Selección requerida", "Selecciona un miembro de la tabla.");
            return;
        }
        boolean activar = !seleccionado.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar a " : "¿Eliminar lógicamente a ") + seleccionado.getNombreCompleto() + "?")) {
            return;
        }
        try {
            socioDAO.cambiarEstado(seleccionado.getIdSocio(), activar);
            handleLimpiar();
            cargarDatos();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        seleccionado = null;
        archivoFotoPendiente = null;
        rutaFotoActual = null;
        txtIdentidad.setDisable(false);
        txtIdentidad.clear();
        txtNombres.clear();
        txtApellidos.clear();
        dpFechaNac.setValue(null);
        txtTelefono.clear();
        txtCorreo.clear();
        cmbSexo.setValue(null);
        cmbTipoSangre.setValue(null);
        txtAlergias.clear();
        txtLesiones.clear();
        actualizarVistaFoto(null);
        tblSocios.getSelectionModel().clearSelection();
        btnGuardar.setText("Registrar Miembro");
        actualizarBtnEstado(true);
    }

    private void actualizarVistaFoto(String rutaFoto) {
        fotoService.mostrarFotoCircular(imgFotoSocio, rutaFoto, AVATAR_SIZE);
        if (lblNombreFoto != null) {
            lblNombreFoto.setText(fotoService.obtenerNombreVisible(rutaFoto));
        }
    }

    @FXML
    private void handleExportarPdf() {
        ReportePDFService pdf = new ReportePDFService();
        ReportePDFService.exportarConDialogo("Miembros", "Directorio de Miembros",
                f -> pdf.generarReporteMiembros(f, chkMostrarInactivos.isSelected()));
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

    private TableCell<Socio, String> crearCeldaNombreConAvatar() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String nombre, boolean empty) {
                super.updateItem(nombre, empty);
                if (empty || nombre == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Socio fila = getTableRow() != null ? getTableRow().getItem() : null;
                var optImg = fila != null ? fotoService.cargarImagenPersonalizada(fila.getRutaFoto()) : java.util.Optional.<javafx.scene.image.Image>empty();
                Label lbl = new Label(nombre);
                lbl.setStyle("-fx-text-fill: #F5F3FF; -fx-font-weight: 600;");
                HBox box;
                if (optImg.isPresent()) {
                    ImageView iv = new ImageView();
                    fotoService.aplicarImagenCircular(iv, optImg.get(), 26.0);
                    box = new HBox(8, iv, lbl);
                } else {
                    box = new HBox(8, MaterialIcons.crearIconoSexo(fila != null ? fila.getSexoDesc() : "", 16), lbl);
                }
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
                setText(null);
            }
        };
    }
}
