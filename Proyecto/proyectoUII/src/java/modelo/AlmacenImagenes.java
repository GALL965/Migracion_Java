package modelo;

import java.nio.file.Path;

public final class AlmacenImagenes {
    private AlmacenImagenes() {
    }

    public static Path directorioImagenes() {
        String path = System.getProperty("tiendasw.images.dir");
        if (path == null || path.isBlank()) {
            path = System.getenv("TIENDASW_IMAGES_DIR");
        }
        if (path == null || path.isBlank()) {
            path = Path.of(System.getProperty("user.home"), "tiendasw-images").toString();
        }
        return Path.of(path).toAbsolutePath().normalize();
    }
}
