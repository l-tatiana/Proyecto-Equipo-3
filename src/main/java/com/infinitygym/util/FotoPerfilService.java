package com.infinitygym.util;

import com.infinitygym.MainApp;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;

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

    /**
     * Abre un FileChooser filtrado únicamente a PNG, JPG y JPEG.
     */
    public Optional<File> seleccionarArchivoImagen(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar fotografía de perfil");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imágenes (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg"),
                new FileChooser.ExtensionFilter("PNG (*.png)", "*.png"),
                new FileChooser.ExtensionFilter("JPEG (*.jpg, *.jpeg)", "*.jpg", "*.jpeg")
        );

        Window ventana = owner != null ? owner : MainApp.getPrimaryStage();
        File seleccionado = chooser.showOpenDialog(ventana);
        return Optional.ofNullable(seleccionado);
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
