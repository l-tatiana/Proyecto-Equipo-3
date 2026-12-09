package com.infinitygym.util;

import com.infinitygym.MainApp;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Utilidad para mostrar alertas, confirmaciones y diálogos emergentes
 * con el diseño Dark Liquid Glass de Infinity Gym (sin barra nativa del SO).
 */
public final class AlertUtil {

    private AlertUtil() {}

    public static void mostrarInfo(String titulo, String mensaje) {
        mostrarAviso("INFORMACIÓN", titulo, mensaje,
                MaterialIcons.INFINITY_LOGO, "#C084FC", "ig-modal-badge-info", "Aceptar");
    }

    public static void mostrarExito(String titulo, String mensaje) {
        mostrarAviso("OPERACIÓN EXITOSA", titulo, mensaje,
                MaterialIcons.CHECK_CIRCLE, "#5EEAD4", "ig-modal-badge-success", "Aceptar");
    }

    public static void mostrarAdvertencia(String titulo, String mensaje) {
        mostrarAviso("ATENCIÓN", titulo, mensaje,
                MaterialIcons.WARNING, "#FDE047", "ig-modal-badge-warning", "Aceptar");
    }

    public static void mostrarError(String titulo, String mensaje) {
        mostrarAviso("ERROR", titulo, mensaje,
                MaterialIcons.BLOCK_DENIED, "#FCA5A5", "ig-modal-badge-error", "Entendido");
    }

    public static boolean confirmar(String titulo, String mensaje) {
        Label lblMensaje = crearEtiquetaMensaje(mensaje);
        return mostrarModal(
                "CONFIRMACIÓN",
                titulo,
                MaterialIcons.WARNING,
                "#F5B041",
                "ig-modal-badge-confirm",
                lblMensaje,
                "Confirmar",
                "Cancelar",
                430
        );
    }

    /**
     * Muestra un diálogo modal con contenido personalizado (formularios) usando
     * la misma tarjeta Dark Liquid Glass de Infinity Gym.
     */
    public static boolean mostrarModalFormulario(String etiqueta, String titulo,
                                                 String iconoSvg, String colorIcono,
                                                 String claseBadge, Node contenido,
                                                 String textoConfirmar, double anchoPref) {
        return mostrarModal(etiqueta, titulo, iconoSvg, colorIcono, claseBadge,
                contenido, textoConfirmar, "Cancelar", anchoPref);
    }

    private static void mostrarAviso(String etiqueta, String titulo, String mensaje,
                                     String iconoSvg, String colorIcono,
                                     String claseBadge, String textoBoton) {
        Label lblMensaje = crearEtiquetaMensaje(mensaje);
        mostrarModal(etiqueta, titulo, iconoSvg, colorIcono, claseBadge,
                lblMensaje, textoBoton, null, 430);
    }

    private static Label crearEtiquetaMensaje(String mensaje) {
        Label lbl = new Label(mensaje != null ? mensaje : "");
        lbl.setWrapText(true);
        lbl.getStyleClass().add("ig-modal-message");
        lbl.setMaxWidth(Double.MAX_VALUE);
        return lbl;
    }

    private static boolean mostrarModal(String etiqueta, String titulo,
                                        String iconoSvg, String colorIcono,
                                        String claseBadge, Node contenido,
                                        String textoPrimario, String textoSecundario,
                                        double anchoPref) {
        AtomicBoolean confirmado = new AtomicBoolean(false);

        Stage stage = new Stage(StageStyle.TRANSPARENT);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(titulo != null ? titulo : "Infinity Gym");

        Stage owner = MainApp.getPrimaryStage();
        if (owner != null && owner.isShowing()) {
            stage.initOwner(owner);
        }
        var iconStream = AlertUtil.class.getResourceAsStream("/images/infinity_gym_icon.png");
        if (iconStream != null) {
            stage.getIcons().add(new Image(iconStream));
        }

        // Badge con ícono vectorial
        StackPane badge = new StackPane(MaterialIcons.crearIcono(iconoSvg, 20, colorIcono));
        badge.getStyleClass().addAll("ig-modal-badge", claseBadge);

        // Títulos en cabecera
        Label lblKicker = new Label("INFINITY GYM · " + etiqueta);
        lblKicker.getStyleClass().add("ig-modal-kicker");

        Label lblTitulo = new Label(titulo != null ? titulo : "Aviso");
        lblTitulo.getStyleClass().add("ig-modal-title");
        lblTitulo.setWrapText(true);

        VBox titulosBox = new VBox(2, lblKicker, lblTitulo);
        titulosBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titulosBox, Priority.ALWAYS);

        Button btnCerrar = new Button("✕");
        btnCerrar.getStyleClass().add("ig-modal-close-btn");
        btnCerrar.setFocusTraversable(false);
        btnCerrar.setOnAction(e -> {
            confirmado.set(false);
            stage.close();
        });

        HBox header = new HBox(12, badge, titulosBox, btnCerrar);
        header.setAlignment(Pos.CENTER_LEFT);

        // Permitir arrastrar la ventana desde la cabecera
        final double[] dragOffset = new double[2];
        header.setOnMousePressed(e -> {
            dragOffset[0] = e.getSceneX();
            dragOffset[1] = e.getSceneY();
        });
        header.setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - dragOffset[0]);
            stage.setY(e.getScreenY() - dragOffset[1]);
        });

        Separator sep = new Separator();
        sep.setOpacity(0.20);

        VBox body = new VBox(contenido);
        body.setPadding(new Insets(4, 0, 6, 0));

        // Barra de botones
        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_RIGHT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        footer.getChildren().add(spacer);

        if (textoSecundario != null) {
            Button btnCancelar = new Button(textoSecundario);
            btnCancelar.getStyleClass().add("ig-modal-btn-secondary");
            btnCancelar.setCancelButton(true);
            btnCancelar.setOnAction(e -> {
                confirmado.set(false);
                stage.close();
            });
            footer.getChildren().add(btnCancelar);
        }

        Button btnAceptar = new Button(textoPrimario != null ? textoPrimario : "Aceptar");
        btnAceptar.getStyleClass().add("ig-modal-btn-primary");
        btnAceptar.setDefaultButton(true);
        btnAceptar.setOnAction(e -> {
            confirmado.set(true);
            stage.close();
        });
        footer.getChildren().add(btnAceptar);

        VBox card = new VBox(14, header, sep, body, footer);
        card.getStyleClass().add("ig-modal-card");
        card.setMinWidth(Math.min(anchoPref, 380));
        card.setPrefWidth(anchoPref);
        card.setMaxWidth(Math.max(anchoPref + 50, 480));

        // Margen transparente para que la sombra proyectada no se recorte
        StackPane root = new StackPane(card);
        root.setPadding(new Insets(22));
        root.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        var css = AlertUtil.class.getResource("/css/material-dark.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                confirmado.set(false);
                stage.close();
            }
        });

        stage.setScene(scene);

        // Centrar sobre la ventana principal y animar entrada suave
        stage.setOnShown(e -> {
            if (owner != null && owner.isShowing()) {
                stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2.0);
                stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2.0);
            } else {
                stage.centerOnScreen();
            }

            card.setOpacity(0);
            card.setScaleX(0.95);
            card.setScaleY(0.95);
            FadeTransition ft = new FadeTransition(Duration.millis(140), card);
            ft.setFromValue(0);
            ft.setToValue(1);
            ScaleTransition st = new ScaleTransition(Duration.millis(140), card);
            st.setFromX(0.95);
            st.setFromY(0.95);
            st.setToX(1.0);
            st.setToY(1.0);
            new ParallelTransition(ft, st).play();
        });

        stage.showAndWait();
        return confirmado.get();
    }
}
