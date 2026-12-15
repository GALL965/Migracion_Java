package modelo;

import java.nio.file.Path;

public final class AlmacenImagenes {
    private AlmacenImagenes() {
    }

    public static Path directorioImagenes() {
        return resolverDirectorio(
                System.getProperty("tiendasw.images.dir"),
                System.getenv("TIENDASW_IMAGES_DIR"),
                System.getProperty("user.home"));
    }

    static Path resolverDirectorio(String propiedad, String variableEntorno, String userHome) {
        String path = propiedad;
        if (path == null || path.isBlank()) {
            path = variableEntorno;
        }
        if (path == null || path.isBlank()) {
            path = Path.of(userHome, "tiendasw-images").toString();
        }
        return Path.of(path).toAbsolutePath().normalize();
    }
}
