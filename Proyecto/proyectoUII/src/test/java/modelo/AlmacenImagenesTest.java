package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class AlmacenImagenesTest {
    private static final String DIR_PROPERTY = "tiendasw.images.dir";

    @AfterEach
    void clearProperty() {
        System.clearProperty(DIR_PROPERTY);
    }

    @Test
    void usesConfiguredSystemPropertyDirectory() {
        System.setProperty(DIR_PROPERTY, "/tmp/tiendasw-test-images");

        Path directory = AlmacenImagenes.directorioImagenes();

        assertEquals(Path.of("/tmp/tiendasw-test-images").toAbsolutePath().normalize(), directory);
    }

    @Test
    void fallsBackToDefaultDirectoryWhenPropertyIsBlank() {
        System.setProperty(DIR_PROPERTY, "   ");

        Path directory = AlmacenImagenes.directorioImagenes();

        assertEquals(Path.of(System.getProperty("user.home"), "tiendasw-images").toAbsolutePath().normalize(), directory);
    }
}
