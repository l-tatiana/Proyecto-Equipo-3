package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.dao.PersonalDAO;
import com.infinitygym.model.CatalogoItem;
import com.infinitygym.model.Empleado;
import com.infinitygym.model.UsuarioSesion;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.FotoPerfilService;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.PasswordUtil;
import com.infinitygym.util.SessionManager;
import com.infinitygym.util.ValidacionUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class PersonalController implements Refrescable {

    private static final double AVATAR_SIZE = 76.0;

    @FXML private TextField txtBuscar, txtIdentidad, txtNombres, txtApellidos, txtTelefono, txtCorreo, txtEspecialidad, txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<CatalogoItem> cmbSexo, cmbRol;
    @FXML private CheckBox chkMostrarInactivos;
    @FXML private Button btnGuardar, btnEstado, btnCambiarFoto, btnQuitarFoto;
    @FXML private ImageView imgFoto;
    @FXML private Label lblNombreFoto;

    @FXML private TableView<Empleado> tblEmpleados;
    @FXML private TableColumn<Empleado, Number> colId;
    @FXML private TableColumn<Empleado, String> colIdentidad, colNombre, colRol, colEspecialidad, colUsuario, colEstado;

    private final PersonalDAO personalDAO = new PersonalDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private final FotoPerfilService fotoService = FotoPerfilService.getInstancia();
    private Empleado seleccionado;
    private File archivoFotoPendiente;
    private String rutaFotoActual;

    @FXML
    public void initialize() {
        ValidacionUtil.aplicarMascaraIdentidad(txtIdentidad);
        ValidacionUtil.aplicarMascaraTelefono(txtTelefono);
        MaterialIcons.configurarComboConIcono(cmbSexo, desc -> MaterialIcons.crearIconoSexo(desc, 16));
        MaterialIcons.configurarComboConIcono(cmbRol, desc -> MaterialIcons.crearIconoRol(desc, 16));
        MaterialIcons.aplicarIconoBoton(btnCambiarFoto, MaterialIcons.CAMERA, 14, "#E9D5FF");
        if (btnQuitarFoto != null) {
            btnQuitarFoto.setGraphic(MaterialIcons.crearIcono(MaterialIcons.DELETE, 15, "#FCA5A5"));
            btnQuitarFoto.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        }
        MaterialIcons.aplicarIconoBoton(btnGuardar, MaterialIcons.SAVE, 15, "#FFFFFF");
        actualizarBtnEstado(true);

        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdEmpleado()));
        colIdentidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumIdentidad()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colNombre.setCellFactory(col -> crearCeldaNombreConAvatar());
        colRol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRolDesc()));
        colRol.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                desc -> MaterialIcons.crearIconoRol(desc, 16)));
        colEspecialidad.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEspecialidad() != null ? c.getValue().getEspecialidad() : "—"));
        colEspecialidad.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.FITNESS_CLASSES, 15, "#C084FC")));
        colUsuario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getUsuarioNombre() != null ? c.getValue().getUsuarioNombre() : "Sin cuenta"));
        colUsuario.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                u -> "Sin cuenta".equalsIgnoreCase(u)
                        ? MaterialIcons.crearIcono(MaterialIcons.LOCK_ACCESS, 14, "#94A3B8")
                        : MaterialIcons.crearIcono(MaterialIcons.LOGIN_KEY, 15, "#5EEAD4")));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblEmpleados.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            seleccionado = n;
            if (n != null) {
                txtIdentidad.setText(n.getNumIdentidad());
                txtIdentidad.setDisable(true);
                txtNombres.setText(n.getNombres());
                txtApellidos.setText(n.getApellidos());
                txtTelefono.setText(n.getTelefono());
                txtCorreo.setText(n.getCorreo());
                txtEspecialidad.setText(n.getEspecialidad() != null ? n.getEspecialidad() : "");
                txtUsuario.setText(n.getUsuarioNombre() != null ? n.getUsuarioNombre() : "");
                txtPassword.clear();

                archivoFotoPendiente = null;
                rutaFotoActual = n.getRutaFoto();
                actualizarVistaFoto(rutaFotoActual);

                cmbSexo.getItems().stream().filter(s -> s.getId() == n.getIdSexo()).findFirst().ifPresent(cmbSexo::setValue);
                cmbRol.getItems().stream().filter(r -> r.getId() == n.getIdRol()).findFirst().ifPresent(cmbRol::setValue);
                btnGuardar.setText("Actualizar Empleado");
                actualizarBtnEstado(n.isActivo());
            } else {
                handleLimpiar();
            }
        });

        actualizarVistaFoto(null);
        cargarCombos();
        cargarDatos();
    }

    @Override
    public void refrescarVista() {
        cargarCombos();
        cargarDatos();
    }

    private void cargarCombos() {
        try {
            cmbSexo.setItems(FXCollections.observableArrayList(
                    catalogoDAO.listarSimple(CatalogoDAO.TipoCatalogoSimple.SEXO, false)));
            cmbRol.setItems(FXCollections.observableArrayList(
                    catalogoDAO.listarSimple(CatalogoDAO.TipoCatalogoSimple.ROL, false)));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", "No se pudieron cargar sexos/roles: " + e.getMessage());
        }
    }

    @FXML
    public void cargarDatos() {
        try {
            tblEmpleados.setItems(FXCollections.observableArrayList(
                    personalDAO.listarEmpleados(txtBuscar.getText(), chkMostrarInactivos.isSelected())));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleCambiarFoto() {
        var ventana = imgFoto != null && imgFoto.getScene() != null
                ? imgFoto.getScene().getWindow() : null;
        var optArchivo = fotoService.seleccionarArchivoImagen(ventana);
        if (optArchivo.isEmpty()) {
            return;
        }
        File elegido = optArchivo.get();

        // Si el empleado ya existe en BD, copiar y persistir inmediatamente
        if (seleccionado != null && seleccionado.getNumIdentidad() != null && !seleccionado.getNumIdentidad().isBlank()) {
            try {
                String fotoAnterior = seleccionado.getRutaFoto();
                String nuevaRuta = fotoService.guardarFoto(elegido, "empleado", seleccionado.getNumIdentidad());
                personalDAO.actualizarFoto(seleccionado.getNumIdentidad(), nuevaRuta);
                fotoService.eliminarSiEsGestionada(fotoAnterior);
                seleccionado.setRutaFoto(nuevaRuta);
                rutaFotoActual = nuevaRuta;
                archivoFotoPendiente = null;
                actualizarVistaFoto(nuevaRuta);
                tblEmpleados.refresh();
                sincronizarSesionSiEsUsuarioActual(seleccionado.getIdEmpleado(), nuevaRuta);
                AlertUtil.mostrarExito("Foto actualizada", "Fotografía de perfil actualizada correctamente.");
            } catch (IOException | SQLException ex) {
                AlertUtil.mostrarError("Error al guardar foto", ex.getMessage());
            }
        } else {
            // Empleado nuevo: previsualizar y copiar cuando se registre
            archivoFotoPendiente = elegido;
            fotoService.aplicarImagenCircular(imgFoto, fotoService.cargarVistaPreviaArchivo(elegido), AVATAR_SIZE);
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
                personalDAO.actualizarFoto(seleccionado.getNumIdentidad(), null);
                fotoService.eliminarSiEsGestionada(fotoAnterior);
                seleccionado.setRutaFoto(null);
                rutaFotoActual = null;
                archivoFotoPendiente = null;
                actualizarVistaFoto(null);
                tblEmpleados.refresh();
                sincronizarSesionSiEsUsuarioActual(seleccionado.getIdEmpleado(), null);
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
                || txtTelefono.getText().isBlank() || txtCorreo.getText().isBlank()
                || cmbSexo.getValue() == null || cmbRol.getValue() == null) {
            AlertUtil.mostrarAdvertencia("Validación", "Completa identidad, nombres, apellidos, teléfono, correo, sexo y rol.");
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
                    "Ingresa un correo electrónico válido (ejemplo: empleado@infinitygym.com, máximo 100 caracteres).");
            return;
        }
        if (ValidacionUtil.excedeLongitud(txtEspecialidad.getText(), 45)) {
            AlertUtil.mostrarAdvertencia("Texto demasiado largo", "La especialidad no puede superar 45 caracteres.");
            return;
        }
        String usuarioTexto = txtUsuario.getText() != null ? txtUsuario.getText().trim() : "";
        String passPlano = txtPassword.getText() != null ? txtPassword.getText().trim() : "";
        if (!usuarioTexto.isEmpty()) {
            if (usuarioTexto.length() > 50 || usuarioTexto.contains(" ")) {
                AlertUtil.mostrarAdvertencia("Usuario inválido",
                        "El nombre de usuario no puede contener espacios ni superar 50 caracteres.");
                return;
            }
            boolean esCuentaNueva = seleccionado == null
                    || seleccionado.getUsuarioNombre() == null
                    || seleccionado.getUsuarioNombre().isBlank();
            if (esCuentaNueva && passPlano.isEmpty()) {
                AlertUtil.mostrarAdvertencia("Contraseña requerida",
                        "Para crear una cuenta de acceso debes ingresar una contraseña (mínimo 4 caracteres).");
                return;
            }
        } else if (!passPlano.isEmpty()) {
            AlertUtil.mostrarAdvertencia("Usuario requerido",
                    "Ingresaste una contraseña pero dejaste el nombre de usuario vacío.");
            return;
        }
        if (!passPlano.isEmpty() && passPlano.length() < 4) {
            AlertUtil.mostrarAdvertencia("Contraseña demasiado corta",
                    "La contraseña debe tener al menos 4 caracteres.");
            return;
        }
        try {
            Empleado e = seleccionado != null ? seleccionado : new Empleado();
            e.setNumIdentidad(identidadNormalizada);
            e.setNombres(txtNombres.getText().trim());
            e.setApellidos(txtApellidos.getText().trim());
            e.setTelefono(telefonoNormalizado);
            e.setCorreo(txtCorreo.getText().trim());
            e.setIdSexo(cmbSexo.getValue().getId());
            e.setIdRol(cmbRol.getValue().getId());
            e.setEspecialidad(txtEspecialidad.getText().trim());
            e.setUsuarioNombre(usuarioTexto);

            if (archivoFotoPendiente != null) {
                String fotoAnterior = e.getRutaFoto();
                String nuevaRuta = fotoService.guardarFoto(archivoFotoPendiente, "empleado", e.getNumIdentidad());
                e.setRutaFoto(nuevaRuta);
                fotoService.eliminarSiEsGestionada(fotoAnterior);
            } else {
                e.setRutaFoto(rutaFotoActual);
            }

            String hash = passPlano.isEmpty() ? "" : PasswordUtil.hashPassword(passPlano);

            if (seleccionado == null) {
                personalDAO.insertarEmpleado(e, hash);
                AlertUtil.mostrarExito("Registrado", "Empleado registrado correctamente.");
            } else {
                personalDAO.actualizarEmpleado(e, hash);
                sincronizarSesionSiEsUsuarioActual(e.getIdEmpleado(), e.getRutaFoto());
                AlertUtil.mostrarExito("Actualizado", "Empleado actualizado correctamente.");
            }
            handleLimpiar();
            cargarDatos();
        } catch (IOException | SQLException ex) {
            AlertUtil.mostrarError("Error al guardar", ex.getMessage());
        }
    }

    @FXML
    private void handleCambiarEstado() {
        if (seleccionado == null) {
            AlertUtil.mostrarAdvertencia("Selección", "Selecciona un empleado.");
            return;
        }
        boolean activar = !seleccionado.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar a " : "¿Eliminar lógicamente a ") + seleccionado.getNombreCompleto() + "?")) {
            return;
        }
        try {
            personalDAO.cambiarEstadoEmpleado(seleccionado.getIdEmpleado(), activar);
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
        txtTelefono.clear();
        txtCorreo.clear();
        txtEspecialidad.clear();
        txtUsuario.clear();
        txtPassword.clear();
        cmbSexo.setValue(null);
        cmbRol.setValue(null);
        actualizarVistaFoto(null);
        tblEmpleados.getSelectionModel().clearSelection();
        btnGuardar.setText("Registrar Empleado");
        actualizarBtnEstado(true);
    }

    private void actualizarVistaFoto(String rutaFoto) {
        fotoService.mostrarFotoCircular(imgFoto, rutaFoto, AVATAR_SIZE);
        if (lblNombreFoto != null) {
            lblNombreFoto.setText(fotoService.obtenerNombreVisible(rutaFoto));
        }
    }

    private void sincronizarSesionSiEsUsuarioActual(int idEmpleado, String nuevaRuta) {
        UsuarioSesion actual = SessionManager.getInstancia().getUsuarioActual();
        if (actual != null && actual.getIdEmpleado() == idEmpleado) {
            actual.setRutaFoto(nuevaRuta);
            MainLayoutController layout = MainLayoutController.getInstanciaActiva();
            if (layout != null) {
                layout.refrescarPerfilUsuario();
            }
        }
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

    private TableCell<Empleado, String> crearCeldaNombreConAvatar() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String nombre, boolean empty) {
                super.updateItem(nombre, empty);
                if (empty || nombre == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Empleado fila = getTableRow() != null ? getTableRow().getItem() : null;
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
