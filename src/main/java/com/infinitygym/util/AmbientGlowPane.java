package com.infinitygym.util;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.Random;

/**
 * Fondo animado del espacio infinito optimizado para ultra-bajo consumo de GPU 3D.
 *
 * Características de rendimiento:
 * - Un único Canvas renderizado a escala interna reducida (~0.5x, tope 960x540 para 3K/4K),
 *   escalado suavemente al 100% del viewport (~75% menos fill-rate).
 * - Nebulosa galáctica pre-renderizada una sola vez en WritableImage (sin GaussianBlur ni DropShadow).
 * - Campo estelar 3D (~120 estrellas con proyección Z) con avance calmo hacia el observador.
 * - AnimationTimer limitado a ~26 FPS (~38 ms por frame), con pausa automática al perder foco
 *   o minimizar la ventana y detención limpia al salir de la Scene.
 */
public class AmbientGlowPane extends Pane {

    private static final double INTERNAL_SCALE = 0.50;
    private static final int MAX_INTERNAL_WIDTH = 960;
    private static final int MAX_INTERNAL_HEIGHT = 540;
    private static final int MIN_INTERNAL_WIDTH = 320;
    private static final int MIN_INTERNAL_HEIGHT = 200;
    private static final int RESIZE_THRESHOLD_PX = 24;

    private static final int STAR_COUNT = 120;
    private static final long FRAME_INTERVAL_NS = 38_000_000L; // ~26 FPS (rango 24-30 FPS)
    private static final double STAR_SPEED_PER_SEC = 0.055;    // Avance calmo y elegante

    private final Canvas canvas;
    private final GraphicsContext gc;
    private final Star[] stars = new Star[STAR_COUNT];
    private final Random random = new Random(2026L);

    private WritableImage nebulaImage;
    private int currentCanvasW = 0;
    private int currentCanvasH = 0;

    private AnimationTimer timer;
    private long lastFrameNs = 0L;
    private boolean timerRunning = false;

    private Window observedWindow;
    private final ChangeListener<Boolean> windowStateListener = (obs, o, n) -> actualizarEstadoTimer();

    private static final class Star {
        double x; // [-1, 1] espacio normalizado
        double y; // [-1, 1]
        double z; // (0.08, 1.0] profundidad
        double baseSize;
        int colorKind; // 0 = blanco frío, 1 = lavanda, 2 = dorado discreto
    }

    public AmbientGlowPane() {
        setMouseTransparent(true);
        setPickOnBounds(false);

        canvas = new Canvas(640, 360);
        canvas.setMouseTransparent(true);
        gc = canvas.getGraphicsContext2D();
        getChildren().add(canvas);

        inicializarEstrellas();
        crearTimer();

        // Observar cambios de tamaño y de ciclo de vida en Scene / Window
        widthProperty().addListener((obs, o, n) -> ajustarTamanioYEscala());
        heightProperty().addListener((obs, o, n) -> ajustarTamanioYEscala());

        sceneProperty().addListener((obs, oldScene, newScene) -> {
            desvincularVentana();
            if (newScene == null) {
                detener();
            } else {
                vincularVentana(newScene);
                newScene.windowProperty().addListener((wObs, oldW, newW) -> {
                    desvincularVentana();
                    if (newW != null) {
                        observarVentana(newW);
                    }
                    actualizarEstadoTimer();
                });
                ajustarTamanioYEscala();
                actualizarEstadoTimer();
            }
        });
    }

    private void inicializarEstrellas() {
        for (int i = 0; i < STAR_COUNT; i++) {
            stars[i] = new Star();
            reiniciarEstrella(stars[i], true);
        }
    }

    private void reiniciarEstrella(Star s, boolean profundidadAleatoria) {
        // Evita que aparezcan justo en el centro absoluto (0,0) para un túnel estelar armónico
        double angle = random.nextDouble() * Math.PI * 2.0;
        double radius = 0.08 + Math.sqrt(random.nextDouble()) * 0.95;
        s.x = Math.cos(angle) * radius;
        s.y = Math.sin(angle) * radius;
        s.z = profundidadAleatoria ? (0.12 + random.nextDouble() * 0.88) : (0.92 + random.nextDouble() * 0.08);
        s.baseSize = 0.75 + random.nextDouble() * 1.15;

        double r = random.nextDouble();
        if (r < 0.62) {
            s.colorKind = 0; // Blanco frío
        } else if (r < 0.88) {
            s.colorKind = 1; // Lavanda suave
        } else {
            s.colorKind = 2; // Destello dorado discreto
        }
    }

    private void crearTimer() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastFrameNs == 0L) {
                    lastFrameNs = now;
                    dibujarFrame(0.0);
                    return;
                }
                long elapsedNs = now - lastFrameNs;
                if (elapsedNs < FRAME_INTERVAL_NS) {
                    return;
                }
                // Limita delta máximo por si la ventana estuvo pausada
                double dtSec = Math.min(elapsedNs / 1_000_000_000.0, 0.12);
                lastFrameNs = now;
                dibujarFrame(dtSec);
            }
        };
    }

    private void ajustarTamanioYEscala() {
        double paneW = getWidth();
        double paneH = getHeight();
        if (paneW < 20 || paneH < 20) {
            return;
        }

        int targetW = (int) Math.max(MIN_INTERNAL_WIDTH, Math.min(MAX_INTERNAL_WIDTH, Math.round(paneW * INTERNAL_SCALE)));
        int targetH = (int) Math.max(MIN_INTERNAL_HEIGHT, Math.min(MAX_INTERNAL_HEIGHT, Math.round(paneH * INTERNAL_SCALE)));

        // Regenera la nebulosa solo si el tamaño interno cambió significativamente
        if (nebulaImage == null
                || Math.abs(targetW - currentCanvasW) >= RESIZE_THRESHOLD_PX
                || Math.abs(targetH - currentCanvasH) >= RESIZE_THRESHOLD_PX) {
            currentCanvasW = targetW;
            currentCanvasH = targetH;
            canvas.setWidth(currentCanvasW);
            canvas.setHeight(currentCanvasH);
            nebulaImage = preRenderizarNebulosa(currentCanvasW, currentCanvasH);
        }

        // Escala suavemente el Canvas de resolución reducida al 100% del contenedor
        double sx = paneW / currentCanvasW;
        double sy = paneH / currentCanvasH;
        canvas.setScaleX(sx);
        canvas.setScaleY(sy);
        canvas.setLayoutX((paneW - currentCanvasW) * 0.5);
        canvas.setLayoutY((paneH - currentCanvasH) * 0.5);

        dibujarFrame(0.0);
    }

    private WritableImage preRenderizarNebulosa(int w, int h) {
        Canvas offscreen = new Canvas(w, h);
        GraphicsContext og = offscreen.getGraphicsContext2D();

        // 1. Fondo espacial profundo (#070512 -> #0D0820 -> #090616)
        LinearGradient baseSpace = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#070512")),
                new Stop(0.50, Color.web("#0D0820")),
                new Stop(1.0, Color.web("#080515"))
        );
        og.setFill(baseSpace);
        og.fillRect(0, 0, w, h);

        // 2. Nebulosa púrpura superior izquierda/centro (identidad Infinity Gym)
        pintarNebulosaRadial(og, w * 0.28, h * 0.18, Math.max(w, h) * 0.44,
                Color.web("#9333EA", 0.34), Color.web("#6D28D9", 0.12), Color.web("#9333EA", 0.0));

        // 3. Nebulosa azul cósmico sutil (profundidad espacial izquierda/baja)
        pintarNebulosaRadial(og, w * 0.14, h * 0.72, Math.max(w, h) * 0.40,
                Color.web("#1E3A8A", 0.24), Color.web("#312E81", 0.10), Color.web("#1E3A8A", 0.0));

        // 4. Nebulosa dorada cálida a la derecha (reflejo detrás de tarjetas KPI / gráficos)
        pintarNebulosaRadial(og, w * 0.80, h * 0.36, Math.max(w, h) * 0.38,
                Color.web("#F59E0B", 0.23), Color.web("#D97706", 0.08), Color.web("#F59E0B", 0.0));

        // 5. Nebulosa violeta inferior centro-derecha (detrás de tablas)
        pintarNebulosaRadial(og, w * 0.56, h * 0.84, Math.max(w, h) * 0.46,
                Color.web("#7C3AED", 0.28), Color.web("#5B21B6", 0.10), Color.web("#7C3AED", 0.0));

        // 6. Polvo estelar lejano estático (micro-estrellas de fondo, costo 0 por frame)
        Random bgRand = new Random(991L);
        for (int i = 0; i < 90; i++) {
            double sx = bgRand.nextDouble() * w;
            double sy = bgRand.nextDouble() * h;
            double alpha = 0.08 + bgRand.nextDouble() * 0.18;
            double size = 0.6 + bgRand.nextDouble() * 0.8;
            og.setFill(Color.rgb(225, 220, 255, alpha));
            og.fillOval(sx, sy, size, size);
        }

        WritableImage img = new WritableImage(w, h);
        SnapshotParameters sp = new SnapshotParameters();
        sp.setFill(Color.TRANSPARENT);
        offscreen.snapshot(sp, img);
        return img;
    }

    private void pintarNebulosaRadial(GraphicsContext og, double cx, double cy, double radius,
                                      Color inner, Color mid, Color outer) {
        RadialGradient rg = new RadialGradient(
                0, 0, cx, cy, radius, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, inner),
                new Stop(0.48, mid),
                new Stop(1.0, outer)
        );
        og.setFill(rg);
        og.fillOval(cx - radius, cy - radius, radius * 2.0, radius * 2.0);
    }

    private void dibujarFrame(double dtSec) {
        if (nebulaImage == null || currentCanvasW <= 0 || currentCanvasH <= 0) {
            return;
        }

        // Copia directa de la nebulosa pre-renderizada (1 drawImage, sin blur)
        gc.drawImage(nebulaImage, 0, 0);

        double halfW = currentCanvasW * 0.5;
        double halfH = currentCanvasH * 0.5;
        double focal = Math.min(halfW, halfH) * 0.92;

        for (Star s : stars) {
            if (dtSec > 0.0) {
                s.z -= STAR_SPEED_PER_SEC * dtSec;
                if (s.z <= 0.08) {
                    reiniciarEstrella(s, false);
                }
            }

            double invZ = 1.0 / s.z;
            double px = halfW + (s.x * focal) * invZ;
            double py = halfH + (s.y * focal) * invZ;

            if (px < -4 || px > currentCanvasW + 4 || py < -4 || py > currentCanvasH + 4) {
                if (dtSec > 0.0) {
                    reiniciarEstrella(s, false);
                }
                continue;
            }

            // Proximidad [0 = lejano, 1 = cercano]
            double prox = Math.max(0.0, Math.min(1.0, 1.0 - s.z));
            double size = s.baseSize * (0.45 + prox * 1.45);
            // Fade-in suave al nacer lejos y brillo elegante al acercarse
            double fadeIn = Math.min(1.0, (1.0 - s.z) * 5.0);
            double alpha = Math.min(0.88, fadeIn * (0.18 + prox * 0.68));

            switch (s.colorKind) {
                case 1 -> gc.setFill(Color.rgb(216, 180, 254, alpha)); // Lavanda suave
                case 2 -> gc.setFill(Color.rgb(253, 224, 130, alpha)); // Dorado discreto
                default -> gc.setFill(Color.rgb(240, 244, 255, alpha)); // Blanco frío
            }
            gc.fillOval(px - size * 0.5, py - size * 0.5, size, size);

            // Halo muy discreto solo para las estrellas más cercanas (sin blur)
            if (prox > 0.72) {
                double haloSize = size * 2.4;
                double haloAlpha = alpha * 0.20;
                if (s.colorKind == 2) {
                    gc.setFill(Color.rgb(245, 176, 65, haloAlpha));
                } else {
                    gc.setFill(Color.rgb(192, 132, 252, haloAlpha));
                }
                gc.fillOval(px - haloSize * 0.5, py - haloSize * 0.5, haloSize, haloSize);
            }
        }
    }

    private void vincularVentana(Scene scene) {
        Window w = scene.getWindow();
        if (w != null) {
            observarVentana(w);
        }
    }

    private void observarVentana(Window w) {
        observedWindow = w;
        w.focusedProperty().addListener(windowStateListener);
        w.showingProperty().addListener(windowStateListener);
        if (w instanceof Stage st) {
            st.iconifiedProperty().addListener(windowStateListener);
        }
    }

    private void desvincularVentana() {
        if (observedWindow != null) {
            observedWindow.focusedProperty().removeListener(windowStateListener);
            observedWindow.showingProperty().removeListener(windowStateListener);
            if (observedWindow instanceof Stage st) {
                st.iconifiedProperty().removeListener(windowStateListener);
            }
            observedWindow = null;
        }
    }

    private void actualizarEstadoTimer() {
        boolean debeCorrer = getScene() != null && observedWindow != null
                && observedWindow.isShowing()
                && observedWindow.isFocused();

        if (debeCorrer && observedWindow instanceof Stage st && st.isIconified()) {
            debeCorrer = false;
        }

        if (debeCorrer && !timerRunning) {
            lastFrameNs = 0L;
            timer.start();
            timerRunning = true;
        } else if (!debeCorrer && timerRunning) {
            timer.stop();
            timerRunning = false;
        }
    }

    /**
     * Detiene explícitamente la animación y libera listeners (invocar al cerrar sesión).
     */
    public void detener() {
        if (timerRunning && timer != null) {
            timer.stop();
            timerRunning = false;
        }
        desvincularVentana();
    }
}
