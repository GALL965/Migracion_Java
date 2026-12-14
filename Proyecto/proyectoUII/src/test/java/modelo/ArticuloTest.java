package modelo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.util.Date;
import org.junit.jupiter.api.Test;

class ArticuloTest {
    @Test
    void availabilityDependsOnPublicationDateAndStock() {
        Articulo articulo = new Articulo();
        articulo.setFechaSalida(new Date(System.currentTimeMillis() - 86_400_000L));
        articulo.setExistencia(3);

        assertTrue(articulo.isPublicado());
        assertTrue(articulo.isDisponible());

        articulo.setExistencia(0);
        assertTrue(articulo.isPublicado());
        assertFalse(articulo.isDisponible());
    }

    @Test
    void futurePublicationIsNotAvailable() {
        Articulo articulo = new Articulo();
        articulo.setFechaSalida(new Date(System.currentTimeMillis() + 86_400_000L));
        articulo.setExistencia(5);

        assertFalse(articulo.isPublicado());
        assertFalse(articulo.isDisponible());
    }

    @Test
    void incompleteArticleIsRejectedBeforeDatabaseAccess() {
        Articulo articulo = new Articulo();

        assertThrows(Exception.class, articulo::insertar);
    }

    @Test
    void sessionModelCanBeSerializedWithoutDatabaseConnection() throws Exception {
        Articulo articulo = new Articulo();
        articulo.setClave("QA00001");
        articulo.setNombre("Test item");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(articulo);
        }

        assertNotNull(bytes.toByteArray());
    }
}
