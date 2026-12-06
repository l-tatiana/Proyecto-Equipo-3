package com.infinitygym.controller;

import com.infinitygym.MainApp;
import com.infinitygym.dao.AuthDAO;
import com.infinitygym.model.UsuarioSesion;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.ConexionBD;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class LoginController {

    @FXML private StackPane loginRoot;
    @FXML private ImageView imgPortada;
    @FXML private VBox loginGlassCard;
    @FXML private StackPane logoContainer;
    @FXML private StackPane icoInputUsuario;
    @FXML private StackPane icoInputPassword;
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
        if (loginRoot == null || imgPortada == null) {
            return;
        }
        var coverStream = getClass().getResourceAsStream("/images/login_cover.jpg");
        if (coverStream != null) {
            imagenPortada = new Image(coverStream);
            if (!imagenPortada.isError() && imagenPortada.getWidth() > 0) {
                imgPortada.setManaged(false);
                imgPortada.setLayoutX(0);
                imgPortada.setLayoutY(0);
                imgPortada.setImage(imagenPortada);
                loginRoot.widthProperty().addListener((o, a, b) -> ajustarFondoCover());
                loginRoot.heightProperty().addListener((o, a, b) -> ajustarFondoCover());
                ajustarFondoCover();
            }
        }
    }

    private void ajustarFondoCover() {
        if (imagenPortada == null || loginRoot == null || imgPortada == null) return;
        double rootW = loginRoot.getWidth();
        double rootH = loginRoot.getHeight();
        if (rootW <= 1 || rootH <= 1) return;

        double imgW = imagenPortada.getWidth();
        double imgH = imagenPortada.getHeight();
        double rootRatio = rootW / rootH;
        double imgRatio = imgW / imgH;

        double viewW, viewH, x, y;
        if (rootRatio > imgRatio) {
            // Ventana más ancha que la imagen: ajustar ancho y encuadrar hacia arriba
            viewW = imgW;
            viewH = imgW / rootRatio;
            x = 0;
            y = (imgH - viewH) * 0.22;
        } else {
            // Ventana más alta que la imagen: ajustar alto y anclar ligeramente a la izquierda (donde están las personas)
            viewH = imgH;
            viewW = imgH * rootRatio;
            x = (imgW - viewW) * 0.28;
            y = 0;
        }
        imgPortada.setViewport(new Rectangle2D(x, y, viewW, viewH));
        imgPortada.setFitWidth(rootW);
        imgPortada.setFitHeight(rootH);
    }

    private void configurarLogo() {
        var logoStream = getClass().getResourceAsStream("/images/infinity_gym_logo.png");
        if (logoStream != null) {
            ImageView logoView = new ImageView(new Image(logoStream));
            logoView.setFitWidth(164);
            logoView.setPreserveRatio(true);
            logoView.setSmooth(true);
            DropShadow glow = new DropShadow(BlurType.ONE_PASS_BOX, Color.web("#A855F7", 0.45), 8, 0.0, 0, 0);
            logoView.setEffect(glow);
            logoContainer.getChildren().setAll(logoView);
        } else {
            var logoIcon = MaterialIcons.crearIcono(MaterialIcons.INFINITY_LOGO, 52, "#F5B041");
            logoContainer.getChildren().add(logoIcon);
        }
    }

    private void configurarIconosYPassword() {
        if (icoInputUsuario != null) {
            icoInputUsuario.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.STAFF, 18, "#38BDF8"));
        }
        if (icoInputPassword != null) {
            icoInputPassword.getChildren().setAll(MaterialIcons.crearIcono(MaterialIcons.LOCK_ACCESS, 18, "#C084FC"));
        }
        if (txtPasswordVisible != null && txtPassword != null) {
            txtPasswordVisible.textProperty().bindBidirectional(txtPassword.textProperty());
        }
        actualizarBotonMostrarPass();
        MaterialIcons.aplicarIconoBoton(btnIngresar, MaterialIcons.LOGIN_KEY, 16, "#140B24");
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
        btnMostrarPass.setText(passwordMostrada ? "ocultar" : "mostrar");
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

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Configurar Conexión MySQL");
        dialog.setHeaderText("Ajusta los parámetros de conexión a MySQL");
        var css = getClass().getResource("/css/material-dark.css");
        if (css != null) {
            dialog.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
        dialog.getDialogPane().getStyleClass().add("material-dialog");

        ButtonType btnGuardar = new ButtonType("Guardar y Probar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField tfHost = new TextField(db.getHost());
        TextField tfPort = new TextField(db.getPort());
        TextField tfDb = new TextField(db.getDbName());
        TextField tfUser = new TextField(db.getUser());
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Contraseña de MySQL");

        grid.add(new Label("Host:"), 0, 0);
        grid.add(tfHost, 1, 0);
        grid.add(new Label("Puerto:"), 0, 1);
        grid.add(tfPort, 1, 1);
        grid.add(new Label("Base de Datos:"), 0, 2);
        grid.add(tfDb, 1, 2);
        grid.add(new Label("Usuario MySQL:"), 0, 3);
        grid.add(tfUser, 1, 3);
        grid.add(new Label("Contraseña:"), 0, 4);
        grid.add(pfPass, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == btnGuardar) {
            db.actualizarCredenciales(tfHost.getText(), tfPort.getText(), tfDb.getText(), tfUser.getText(), pfPass.getText());
            actualizarIndicadorConexion();
            if (db.probarConexion()) {
                AlertUtil.mostrarExito("Conexión Exitosa", "Se estableció conexión con MySQL (" + db.getDbName() + ").");
            } else {
                AlertUtil.mostrarError("Error de Conexión", "No fue posible conectar con los parámetros ingresados.");
            }
        }
    }

    private void mostrarErrorInline(String msg) {
        lblMensaje.setText(msg);
        lblMensaje.setVisible(true);
        lblMensaje.setManaged(true);
    }
}
