package com.infinitygym.controller;

import com.infinitygym.MainApp;
import com.infinitygym.dao.AuthDAO;
import com.infinitygym.model.UsuarioSesion;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.ConexionBD;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class LoginController {

    @FXML private StackPane loginRoot;
    @FXML private StackPane heroCard;
    @FXML private ImageView imgPortada;
    @FXML private VBox loginGlassCard;
    @FXML private StackPane logoContainer;
    @FXML private Label lblUsuario;
    @FXML private Label lblPassword;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtPasswordVisible;
    @FXML private Button btnMostrarPass;
    @FXML private Label lblMensaje;
    @FXML private Label lblEstadoConexion;
    @FXML private Button btnIngresar;
    @FXML private Button btnConfigurarBD;

    private final AuthDAO authDAO = new AuthDAO();
    private Image imagenPortada;
    private boolean passwordMostrada = false;

    @FXML
    public void initialize() {
        configurarFondoPortada();
        configurarLogo();
        configurarIconosYPassword();
        actualizarIndicadorConexion();
    }

    private void configurarFondoPortada() {
        if (heroCard == null || imgPortada == null) {
            return;
        }
        Rectangle clip = new Rectangle();
        clip.setArcWidth(48);
        clip.setArcHeight(48);
        clip.widthProperty().bind(heroCard.widthProperty());
        clip.heightProperty().bind(heroCard.heightProperty());
        imgPortada.setClip(clip);

        var coverStream = getClass().getResourceAsStream("/images/login_cover.jpg");
        if (coverStream != null) {
            imagenPortada = new Image(coverStream);
            if (!imagenPortada.isError() && imagenPortada.getWidth() > 0) {
                imgPortada.setManaged(false);
                imgPortada.setLayoutX(0);
                imgPortada.setLayoutY(0);
                imgPortada.setImage(imagenPortada);
                heroCard.widthProperty().addListener((o, a, b) -> ajustarFondoCover());
                heroCard.heightProperty().addListener((o, a, b) -> ajustarFondoCover());
                ajustarFondoCover();
            }
        }
    }

    private void ajustarFondoCover() {
        if (imagenPortada == null || heroCard == null || imgPortada == null) return;
        double cardW = heroCard.getWidth();
        double cardH = heroCard.getHeight();
        if (cardW <= 1 || cardH <= 1) return;

        double imgW = imagenPortada.getWidth();
        double imgH = imagenPortada.getHeight();
        double cardRatio = cardW / cardH;
        double imgRatio = imgW / imgH;

        double viewW, viewH, x, y;
        if (cardRatio > imgRatio) {
            viewW = imgW;
            viewH = imgW / cardRatio;
            x = 0;
            y = (imgH - viewH) * 0.20;
        } else {
            viewH = imgH;
            viewW = imgH * cardRatio;
            // Centrar el encuadre sobre las dos personas (su centro visual está en ~31.5% del ancho)
            double focalX = imgW * 0.315;
            x = Math.max(0, Math.min(imgW - viewW, focalX - (viewW / 2.0)));
            y = 0;
        }
        imgPortada.setViewport(new Rectangle2D(x, y, viewW, viewH));
        imgPortada.setFitWidth(cardW);
        imgPortada.setFitHeight(cardH);
    }

    private void configurarLogo() {
        var logoStream = getClass().getResourceAsStream("/images/infinity_gym_logo.png");
        if (logoStream != null) {
            ImageView logoView = new ImageView(new Image(logoStream));
            logoView.setFitWidth(164);
            logoView.setPreserveRatio(true);
            logoView.setSmooth(true);
            logoContainer.getChildren().setAll(logoView);
        } else {
            var logoIcon = MaterialIcons.crearIcono(MaterialIcons.INFINITY_LOGO, 52, "#F5B041");
            logoContainer.getChildren().setAll(logoIcon);
        }
    }

    private void configurarIconosYPassword() {
        if (lblUsuario != null) {
            lblUsuario.setGraphic(MaterialIcons.crearIcono(MaterialIcons.STAFF, 14, "#C8BFE6"));
            lblUsuario.setGraphicTextGap(6);
        }
        if (lblPassword != null) {
            lblPassword.setGraphic(MaterialIcons.crearIcono(MaterialIcons.LOCK_ACCESS, 14, "#C8BFE6"));
            lblPassword.setGraphicTextGap(6);
        }
        if (txtPasswordVisible != null && txtPassword != null) {
            txtPasswordVisible.textProperty().bindBidirectional(txtPassword.textProperty());
        }
        actualizarBotonMostrarPass();
        MaterialIcons.aplicarIconoBoton(btnIngresar, MaterialIcons.LOGIN_KEY, 16, "#FFFFFF");
        MaterialIcons.aplicarIconoBoton(btnConfigurarBD, MaterialIcons.SETTINGS, 14, "#D8B4FE");
    }

    @FXML
    private void handleTogglePassword() {
        passwordMostrada = !passwordMostrada;
        txtPasswordVisible.setVisible(passwordMostrada);
        txtPasswordVisible.setManaged(passwordMostrada);
        txtPassword.setVisible(!passwordMostrada);
        txtPassword.setManaged(!passwordMostrada);
        actualizarBotonMostrarPass();
        if (passwordMostrada) {
            txtPasswordVisible.requestFocus();
            txtPasswordVisible.positionCaret(txtPasswordVisible.getText().length());
        } else {
            txtPassword.requestFocus();
            txtPassword.positionCaret(txtPassword.getText().length());
        }
    }

    private void actualizarBotonMostrarPass() {
        if (btnMostrarPass == null) return;
        btnMostrarPass.setText(passwordMostrada ? "Ocultar" : "Mostrar");
        btnMostrarPass.setGraphic(MaterialIcons.crearIcono(
                passwordMostrada ? MaterialIcons.VISIBILITY_OFF : MaterialIcons.VISIBILITY,
                15, "#D8B4FE"));
        btnMostrarPass.setContentDisplay(ContentDisplay.RIGHT);
        btnMostrarPass.setGraphicTextGap(5);
    }

    private void actualizarIndicadorConexion() {
        ConexionBD db = ConexionBD.getInstancia();
        boolean ok = db.probarConexion();
        if (ok) {
            lblEstadoConexion.setText("Conectado · " + db.getDbName() + ":" + db.getPort());
            lblEstadoConexion.setStyle("-fx-text-fill: #6EE7B7; -fx-font-size: 11px; -fx-font-weight: 600;");
        } else {
            lblEstadoConexion.setText("Sin conexión · " + db.getDbName() + ":" + db.getPort());
            lblEstadoConexion.setStyle("-fx-text-fill: #FCD34D; -fx-font-size: 11px; -fx-font-weight: 600;");
        }
    }

    @FXML
    private void handleLogin() {
        String usuario = txtUsuario.getText() != null ? txtUsuario.getText().trim() : "";
        String password = txtPassword.getText() != null ? txtPassword.getText() : "";

        if (usuario.isEmpty() || password.isEmpty()) {
            mostrarErrorInline("Ingresa tu nombre de usuario y contraseña.");
            return;
        }

        try {
            Optional<UsuarioSesion> opt = authDAO.autenticar(usuario, password);
            if (opt.isPresent()) {
                SessionManager.getInstancia().iniciarSesion(opt.get());
                MainApp.mostrarLayoutPrincipal();
            } else {
                mostrarErrorInline("Credenciales incorrectas o usuario inactivo.");
            }
        } catch (SQLException e) {
            mostrarErrorInline("Error al conectar con MySQL: " + e.getMessage());
        } catch (IOException e) {
            AlertUtil.mostrarError("Error de interfaz", "No se pudo cargar el panel principal: " + e.getMessage());
        }
    }

    @FXML
    private void handleConfigurarBD() {
        ConexionBD db = ConexionBD.getInstancia();

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        ColumnConstraints colLabel = new ColumnConstraints();
        colLabel.setMinWidth(110);
        ColumnConstraints colField = new ColumnConstraints();
        colField.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(colLabel, colField);

        TextField tfHost = crearCampoModal(db.getHost(), "localhost");
        TextField tfPort = crearCampoModal(db.getPort(), "3306");
        TextField tfDb = crearCampoModal(db.getDbName(), "proyecto_gimnasio_bd");
        TextField tfUser = crearCampoModal(db.getUser(), "root");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Contraseña de MySQL");
        pfPass.getStyleClass().add("login-liquid-input");
        pfPass.setMaxWidth(Double.MAX_VALUE);

        grid.add(crearEtiquetaModal("Host:"), 0, 0);
        grid.add(tfHost, 1, 0);
        grid.add(crearEtiquetaModal("Puerto:"), 0, 1);
        grid.add(tfPort, 1, 1);
        grid.add(crearEtiquetaModal("Base de Datos:"), 0, 2);
        grid.add(tfDb, 1, 2);
        grid.add(crearEtiquetaModal("Usuario MySQL:"), 0, 3);
        grid.add(tfUser, 1, 3);
        grid.add(crearEtiquetaModal("Contraseña:"), 0, 4);
        grid.add(pfPass, 1, 4);

        boolean guardar = AlertUtil.mostrarModalFormulario(
                "CONFIGURACIÓN",
                "Conexión MySQL",
                MaterialIcons.SETTINGS,
                "#C084FC",
                "ig-modal-badge-info",
                grid,
                "Guardar y Probar",
                440
        );
        if (guardar) {
            db.actualizarCredenciales(tfHost.getText(), tfPort.getText(), tfDb.getText(), tfUser.getText(), pfPass.getText());
            actualizarIndicadorConexion();
            if (db.probarConexion()) {
                AlertUtil.mostrarExito("Conexión Exitosa", "Se estableció conexión con MySQL (" + db.getDbName() + ").");
            } else {
                AlertUtil.mostrarError("Error de Conexión", "No fue posible conectar con los parámetros ingresados.");
            }
        }
    }

    private Label crearEtiquetaModal(String texto) {
        Label lbl = new Label(texto);
        lbl.getStyleClass().add("login-field-label");
        return lbl;
    }

    private TextField crearCampoModal(String valor, String prompt) {
        TextField tf = new TextField(valor);
        tf.setPromptText(prompt);
        tf.getStyleClass().add("login-liquid-input");
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    private void mostrarErrorInline(String msg) {
        lblMensaje.setText(msg);
        lblMensaje.setVisible(true);
        lblMensaje.setManaged(true);
    }
}
