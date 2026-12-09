package com.infinitygym.util;

import com.infinitygym.MainApp;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Servicio centralizado para gestionar fotografías de perfil en Infinity Gym:
 * selección con FileChooser, almacenamiento en carpeta externa gestionada,
 * recorte circular centrado y fallback seguro a una imagen por defecto.
 */
public final class FotoPerfilService {

    private static final long TAMANO_MAX_BYTES = 5L * 1024L * 1024L; // 5 MB
    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of("png", "jpg", "jpeg");
    private static final String RECURSO_AVATAR_DEFECTO = "/images/default_avatar.png";

    private static FotoPerfilService instancia;

    private final Path directorioFotos;
    private Image imagenPorDefectoCache;

    private FotoPerfilService() {
        this.directorioFotos = resolverDirectorioConfigurado();
        asegurarDirectorio();
    }

    public static synchronized FotoPerfilService getInstancia() {
        if (instancia == null) {
            instancia = new FotoPerfilService();
        }
        return instancia;
    }

    private Path resolverDirectorioConfigurado() {
        String propSistema = System.getProperty("infinitygym.fotos.dir");
        if (propSistema != null && !propSistema.isBlank()) {
            return Paths.get(propSistema.trim()).toAbsolutePath().normalize();
        }

        Properties props = new Properties();
        try (InputStream is = getClass().getResourceAsStream("/config/db.properties")) {
            if (is != null) {
                props.load(is);
                String propArchivo = props.getProperty("app.fotos.dir");
                if (propArchivo != null && !propArchivo.isBlank()) {
                    return Paths.get(propArchivo.trim()).toAbsolutePath().normalize();
                }
            }
        } catch (IOException ignored) {
            // Se usa directorio por defecto
        }

        return Paths.get(System.getProperty("user.home"), ".infinitygym", "fotos")
                .toAbsolutePath()
                .normalize();
    }

    private void asegurarDirectorio() {
        try {
            Files.createDirectories(directorioFotos);
        } catch (IOException e) {
            System.err.println("No se pudo crear el directorio de fotos (" + directorioFotos + "): " + e.getMessage());
        }
    }

    public Path getDirectorioFotos() {
        return directorioFotos;
    }

    private File ultimoDirectorioElegido;

    /**
     * Abre un selector de imágenes 100% JavaFX (Dark Liquid Glass) filtrado a PNG, JPG y JPEG.
     * Al ser un modal JavaFX en lugar del diálogo nativo bloqueante de GTK, la animación
     * del fondo espacial infinito continúa fluida mientras se elige la fotografía.
     */
    public Optional<File> seleccionarArchivoImagen(Window owner) {
        AtomicReference<File> carpetaActual = new AtomicReference<>(resolverCarpetaInicial());
        AtomicReference<File> archivoElegido = new AtomicReference<>(null);

        // Barra superior: botón subir + ruta actual + filtro rápido
        Button btnSubir = new Button("↑ Subir");
        btnSubir.getStyleClass().add("btn-secondary");

        Label lblRuta = new Label();
        lblRuta.setStyle("-fx-text-fill: #D8D1EE; -fx-font-size: 11.5px; -fx-font-weight: 600;");
        lblRuta.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblRuta, Priority.ALWAYS);

        TextField txtFiltro = new TextField();
        txtFiltro.setPromptText("Buscar imagen o carpeta...");
        txtFiltro.setPrefWidth(190);

        HBox topBar = new HBox(10, btnSubir, lblRuta, txtFiltro);
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Lista central de carpetas e imágenes
        ListView<File> listArchivos = new ListView<>();
        listArchivos.setPrefHeight(330);
        listArchivos.setStyle("-fx-background-color: rgba(10, 7, 24, 0.45); -fx-border-color: rgba(255,255,255,0.16); -fx-border-radius: 12; -fx-background-radius: 12;");
        HBox.setHgrow(listArchivos, Priority.ALWAYS);

        // Panel derecho de vista previa circular en vivo
        ImageView previewImg = new ImageView();
        mostrarFotoCircular(previewImg, null, 118.0);
        StackPane previewWrap = new StackPane(previewImg);
        previewWrap.setMinSize(134, 134);
        previewWrap.setMaxSize(134, 134);
        previewWrap.setStyle("-fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 999; "
                + "-fx-border-color: rgba(216,180,254,0.45); -fx-border-radius: 999; -fx-border-width: 1.5;");

        Label lblPreviewNombre = new Label("Selecciona una imagen");
        lblPreviewNombre.setWrapText(true);
        lblPreviewNombre.setAlignment(Pos.CENTER);
        lblPreviewNombre.setStyle("-fx-text-fill: #F5F3FF; -fx-font-weight: 700; -fx-font-size: 12px;");

        Label lblPreviewMeta = new Label("PNG, JPG o JPEG (máx. 5 MB)");
        lblPreviewMeta.setWrapText(true);
        lblPreviewMeta.setAlignment(Pos.CENTER);
        lblPreviewMeta.setStyle("-fx-text-fill: #A99EC9; -fx-font-size: 11px;");

        VBox previewPane = new VBox(12, previewWrap, lblPreviewNombre, lblPreviewMeta);
        previewPane.setAlignment(Pos.CENTER);
        previewPane.setPrefWidth(185);
        previewPane.setMinWidth(175);
        previewPane.setPadding(new Insets(14));
        previewPane.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 14; "
                + "-fx-border-color: rgba(255,255,255,0.14); -fx-border-radius: 14;");

        // Función para recargar carpeta
        Runnable recargarLista = () -> {
            File dir = carpetaActual.get();
            lblRuta.setText(dir != null ? dir.getAbsolutePath() : "");
            btnSubir.setDisable(dir == null || dir.getParentFile() == null);
            String filtro = txtFiltro.getText() != null ? txtFiltro.getText().trim().toLowerCase(Locale.ROOT) : "";

            List<File> items = new ArrayList<>();
            if (dir != null && dir.isDirectory()) {
                File[] hijos = dir.listFiles();
                if (hijos != null) {
                    List<File> carpetas = new ArrayList<>();
                    List<File> imagenes = new ArrayList<>();
                    for (File f : hijos) {
                        if (f.isHidden()) continue;
                        String nombreLow = f.getName().toLowerCase(Locale.ROOT);
                        if (!filtro.isEmpty() && !nombreLow.contains(filtro)) continue;
                        if (f.isDirectory()) {
                            carpetas.add(f);
                        } else if (f.isFile() && EXTENSIONES_PERMITIDAS.contains(extraerExtension(f.getName()))) {
                            imagenes.add(f);
                        }
                    }
                    Comparator<File> byName = Comparator.comparing(f -> f.getName().toLowerCase(Locale.ROOT));
                    carpetas.sort(byName);
                    imagenes.sort(byName);
                    items.addAll(carpetas);
                    items.addAll(imagenes);
                }
            }
            listArchivos.setItems(FXCollections.observableArrayList(items));
        };

        // Accesos rápidos (izquierda)
        VBox accesosBox = new VBox(6);
        accesosBox.setPrefWidth(135);
        accesosBox.setMinWidth(130);
        Label lblLugares = new Label("UBICACIONES");
        lblLugares.setStyle("-fx-text-fill: #9A8FBC; -fx-font-size: 10px; -fx-font-weight: 700;");
        accesosBox.getChildren().add(lblLugares);

        for (Map.Entry<String, File> entry : obtenerUbicacionesRapidas().entrySet()) {
            Button b = new Button(entry.getKey());
            b.setMaxWidth(Double.MAX_VALUE);
            b.setAlignment(Pos.CENTER_LEFT);
            b.getStyleClass().add("btn-secondary");
            b.setStyle("-fx-padding: 6 10 6 10; -fx-font-size: 11.5px;");
            b.setOnAction(e -> {
                carpetaActual.set(entry.getValue());
                txtFiltro.clear();
                recargarLista.run();
            });
            accesosBox.getChildren().add(b);
        }

        // Celda personalizada con ícono carpeta / imagen y tamaño
        listArchivos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(File item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    boolean esDir = item.isDirectory();
                    String icono = esDir ? MaterialIcons.CATALOGS : MaterialIcons.MEMBERS;
                    String color = esDir ? "#F5B041" : "#C084FC";
                    Label lblNom = new Label(item.getName());
                    lblNom.setStyle("-fx-text-fill: #F5F3FF; -fx-font-size: 12.2px; -fx-font-weight: " + (esDir ? "600;" : "500;"));
                    HBox.setHgrow(lblNom, Priority.ALWAYS);
                    lblNom.setMaxWidth(Double.MAX_VALUE);

                    Label lblInfo = new Label(esDir ? "Carpeta" : formatearTamano(item.length()));
                    lblInfo.setStyle("-fx-text-fill: #9A8FBC; -fx-font-size: 10.5px;");

                    HBox row = new HBox(9, MaterialIcons.crearIcono(icono, 15, color), lblNom, lblInfo);
                    row.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(row);
                    setText(null);
                    setStyle(isSelected()
                            ? "-fx-background-color: rgba(168, 85, 247, 0.30); -fx-background-radius: 8;"
                            : "-fx-background-color: transparent;");
                }
            }
        });

        listArchivos.getSelectionModel().selectedItemProperty().addListener((obs, oldF, newF) -> {
            if (newF != null && newF.isFile()) {
                archivoElegido.set(newF);
                aplicarImagenCircular(previewImg, cargarVistaPreviaArchivo(newF), 118.0);
                lblPreviewNombre.setText(newF.getName());
                lblPreviewMeta.setText(formatearTamano(newF.length()) + " · " + extraerExtension(newF.getName()).toUpperCase(Locale.ROOT));
            } else {
                archivoElegido.set(null);
                mostrarFotoCircular(previewImg, null, 118.0);
                lblPreviewNombre.setText(newF != null ? newF.getName() : "Selecciona una imagen");
                lblPreviewMeta.setText(newF != null ? "Doble clic para abrir carpeta" : "PNG, JPG o JPEG (máx. 5 MB)");
            }
        });

        listArchivos.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                File sel = listArchivos.getSelectionModel().getSelectedItem();
                if (sel != null && sel.isDirectory()) {
                    carpetaActual.set(sel);
                    txtFiltro.clear();
                    recargarLista.run();
                }
            }
        });

        btnSubir.setOnAction(e -> {
            File dir = carpetaActual.get();
            if (dir != null && dir.getParentFile() != null) {
                carpetaActual.set(dir.getParentFile());
                txtFiltro.clear();
                recargarLista.run();
            }
        });
        txtFiltro.textProperty().addListener((obs, o, n) -> recargarLista.run());

        recargarLista.run();

        HBox cuerpo = new HBox(12, accesosBox, listArchivos, previewPane);
        cuerpo.setAlignment(Pos.TOP_LEFT);
        VBox contenedor = new VBox(12, topBar, cuerpo);

        boolean aceptado = AlertUtil.mostrarModalFormulario(
                "FOTOGRAFÍA DE PERFIL",
                "Seleccionar Imagen",
                MaterialIcons.MEMBERS,
                "#C084FC",
                "ig-modal-badge-info",
                contenedor,
                "Usar Imagen",
                760
        );

        if (aceptado && archivoElegido.get() != null && archivoElegido.get().isFile()) {
            ultimoDirectorioElegido = carpetaActual.get();
            return Optional.of(archivoElegido.get());
        }
        return Optional.empty();
    }

    private File resolverCarpetaInicial() {
        if (ultimoDirectorioElegido != null && ultimoDirectorioElegido.isDirectory()) {
            return ultimoDirectorioElegido;
        }
        File home = new File(System.getProperty("user.home"));
        for (String nombre : new String[]{"Imágenes", "Pictures", "Descargas", "Downloads"}) {
            File candidato = new File(home, nombre);
            if (candidato.isDirectory()) return candidato;
        }
        return home;
    }

    private Map<String, File> obtenerUbicacionesRapidas() {
        Map<String, File> mapa = new LinkedHashMap<>();
        File home = new File(System.getProperty("user.home"));
        mapa.put("Inicio", home);
        agregarSiExiste(mapa, "Imágenes", new File(home, "Imágenes"), new File(home, "Pictures"));
        agregarSiExiste(mapa, "Descargas", new File(home, "Descargas"), new File(home, "Downloads"));
        agregarSiExiste(mapa, "Escritorio", new File(home, "Escritorio"), new File(home, "Desktop"));
        agregarSiExiste(mapa, "Documentos", new File(home, "Documentos"), new File(home, "Documents"));
        return mapa;
    }

    private void agregarSiExiste(Map<String, File> mapa, String etiqueta, File... candidatos) {
        for (File c : candidatos) {
            if (c != null && c.isDirectory()) {
                mapa.put(etiqueta, c);
                return;
            }
        }
    }

    private String formatearTamano(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    /**
     * Valida y copia la imagen elegida al directorio gestionado con nombre único.
     * Devuelve el nombre de archivo guardado para persistir en BD.
     */
    public String guardarFoto(File archivoOrigen, String prefijo, String identificador) throws IOException {
        if (archivoOrigen == null || !archivoOrigen.exists() || !archivoOrigen.isFile()) {
            throw new IOException("El archivo de imagen seleccionado no existe.");
        }

        long tamano = Files.size(archivoOrigen.toPath());
        if (tamano <= 0) {
            throw new IOException("El archivo de imagen está vacío.");
        }
        if (tamano > TAMANO_MAX_BYTES) {
            throw new IOException("La imagen excede el tamaño máximo permitido de 5 MB.");
        }

        String ext = extraerExtension(archivoOrigen.getName());
        if (!EXTENSIONES_PERMITIDAS.contains(ext)) {
            throw new IOException("Formato no soportado. Usa únicamente PNG, JPG o JPEG.");
        }

        // Verificar que JavaFX puede decodificar la imagen antes de copiarla
        Image verificacion = new Image(archivoOrigen.toURI().toString(), false);
        if (verificacion.isError() || verificacion.getWidth() <= 0 || verificacion.getHeight() <= 0) {
            throw new IOException("El archivo seleccionado no es una imagen válida o está dañado.");
        }

        Files.createDirectories(directorioFotos);

        String prefLimpio = sanitizarToken(prefijo, "persona");
        String idLimpio = sanitizarToken(identificador, "perfil");
        String nombreUnico = prefLimpio + "_" + idLimpio + "_" + System.currentTimeMillis() + "." + ext;

        Path destino = directorioFotos.resolve(nombreUnico).normalize();
        Files.copy(archivoOrigen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return nombreUnico;
    }

    /**
     * Resuelve una ruta guardada en BD (nombre gestionado o ruta absoluta heredada).
     */
    public Optional<Path> resolverRutaExistente(String fotoPath) {
        if (fotoPath == null || fotoPath.isBlank()) {
            return Optional.empty();
        }
        try {
            Path p = Paths.get(fotoPath.trim());
            if (p.isAbsolute()) {
                return Files.isRegularFile(p) ? Optional.of(p) : Optional.empty();
            }
            Path gestionada = directorioFotos.resolve(p).normalize();
            if (gestionada.startsWith(directorioFotos) && Files.isRegularFile(gestionada)) {
                return Optional.of(gestionada);
            }
        } catch (InvalidPathException ignored) {
            // Ruta inválida en BD: degradar de forma segura
        }
        return Optional.empty();
    }

    /**
     * Carga la imagen de perfil personalizada si existe y es válida; de lo contrario devuelve vacío.
     */
    public Optional<Image> cargarImagenPersonalizada(String fotoPath) {
        Optional<Path> ruta = resolverRutaExistente(fotoPath);
        if (ruta.isEmpty()) {
            return Optional.empty();
        }
        try {
            Image img = new Image(ruta.get().toUri().toString(), false);
            if (!img.isError() && img.getWidth() > 0 && img.getHeight() > 0) {
                return Optional.of(img);
            }
        } catch (Exception ignored) {
            // Evitar excepciones en UI
        }
        return Optional.empty();
    }

    /**
     * Carga la foto del perfil o devuelve la imagen por defecto sin lanzar excepciones.
     */
    public Image cargarImagen(String fotoPath) {
        return cargarImagenPersonalizada(fotoPath).orElseGet(this::obtenerImagenPorDefecto);
    }

    /**
     * Carga vista previa segura desde un archivo recién seleccionado con FileChooser.
     */
    public Image cargarVistaPreviaArchivo(File archivo) {
        if (archivo != null && archivo.isFile()) {
            try {
                Image img = new Image(archivo.toURI().toString(), false);
                if (!img.isError() && img.getWidth() > 0 && img.getHeight() > 0) {
                    return img;
                }
            } catch (Exception ignored) {
                // Fallback seguro
            }
        }
        return obtenerImagenPorDefecto();
    }

    /**
     * Devuelve la imagen por defecto (recurso /images/default_avatar.png o fallback vectorial en memoria).
     */
    public synchronized Image obtenerImagenPorDefecto() {
        if (imagenPorDefectoCache != null) {
            return imagenPorDefectoCache;
        }
        try (InputStream is = getClass().getResourceAsStream(RECURSO_AVATAR_DEFECTO)) {
            if (is != null) {
                Image img = new Image(is);
                if (!img.isError() && img.getWidth() > 0) {
                    imagenPorDefectoCache = img;
                    return imagenPorDefectoCache;
                }
            }
        } catch (Exception ignored) {
            // Usar generador en memoria
        }
        imagenPorDefectoCache = generarAvatarDefectoEnMemoria(160);
        return imagenPorDefectoCache;
    }

    /**
     * Muestra en un ImageView la foto indicada (o la por defecto) recortada en círculo centrado (cover).
     */
    public void mostrarFotoCircular(ImageView imageView, String fotoPath, double diametro) {
        aplicarImagenCircular(imageView, cargarImagen(fotoPath), diametro);
    }

    /**
     * Aplica cualquier Image a un ImageView con recorte cuadrado centrado y clip circular.
     */
    public void aplicarImagenCircular(ImageView imageView, Image imagen, double diametro) {
        if (imageView == null) return;
        Image imgFinal = (imagen != null && !imagen.isError() && imagen.getWidth() > 0 && imagen.getHeight() > 0)
                ? imagen
                : obtenerImagenPorDefecto();

        double w = imgFinal.getWidth();
        double h = imgFinal.getHeight();
        double lado = Math.min(w, h);
        double offsetX = (w - lado) / 2.0;
        double offsetY = (h - lado) / 2.0;

        imageView.setImage(imgFinal);
        imageView.setViewport(new Rectangle2D(offsetX, offsetY, lado, lado));
        imageView.setFitWidth(diametro);
        imageView.setFitHeight(diametro);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        imageView.setClip(new Circle(diametro / 2.0, diametro / 2.0, diametro / 2.0));
    }

    /**
     * Elimina de forma segura un archivo anterior únicamente si reside dentro de la carpeta gestionada.
     */
    public void eliminarSiEsGestionada(String fotoPath) {
        if (fotoPath == null || fotoPath.isBlank()) return;
        try {
            Path p = Paths.get(fotoPath.trim());
            if (p.isAbsolute()) return;
            Path objetivo = directorioFotos.resolve(p).normalize();
            if (objetivo.startsWith(directorioFotos) && Files.isRegularFile(objetivo)) {
                Files.deleteIfExists(objetivo);
            }
        } catch (Exception ignored) {
            // Limpieza best-effort
        }
    }

    public String obtenerNombreVisible(String fotoPath) {
        if (fotoPath == null || fotoPath.isBlank()) {
            return "Sin foto personalizada";
        }
        try {
            Path p = Paths.get(fotoPath.trim());
            return p.getFileName() != null ? p.getFileName().toString() : fotoPath;
        } catch (InvalidPathException e) {
            return fotoPath;
        }
    }

    private String extraerExtension(String nombreArchivo) {
        int idx = nombreArchivo.lastIndexOf('.');
        if (idx < 0 || idx == nombreArchivo.length() - 1) return "";
        return nombreArchivo.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    private String sanitizarToken(String valor, String fallback) {
        if (valor == null || valor.isBlank()) return fallback;
        String limpio = valor.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
        return limpio.isBlank() ? fallback : limpio;
    }

    /**
     * Genera un avatar oscuro elegante (paleta Infinity Gym) en memoria como respaldo total.
     */
    private Image generarAvatarDefectoEnMemoria(int size) {
        WritableImage img = new WritableImage(size, size);
        PixelWriter pw = img.getPixelWriter();

        double cx = size / 2.0;
        double headCy = size * 0.37;
        double headR = size * 0.17;
        double bodyCy = size * 0.88;
        double bodyRx = size * 0.34;
        double bodyRy = size * 0.28;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                double t = (x + y) / (2.0 * size);
                // Gradiente morado oscuro acorde a material-dark.css
                Color bg = Color.color(
                        0.12 + 0.14 * t,
                        0.08 + 0.06 * t,
                        0.26 + 0.18 * (1.0 - t),
                        1.0
                );

                double dxH = x - cx;
                double dyH = y - headCy;
                boolean enCabeza = (dxH * dxH + dyH * dyH) <= (headR * headR);

                double dxB = (x - cx) / bodyRx;
                double dyB = (y - bodyCy) / bodyRy;
                boolean enHombros = (dxB * dxB + dyB * dyB) <= 1.0 && y >= size * 0.56;

                if (enCabeza || enHombros) {
                    pw.setColor(x, y, Color.web("#D8B4FE", 0.88));
                } else {
                    pw.setColor(x, y, bg);
                }
            }
        }
        return img;
    }
}
