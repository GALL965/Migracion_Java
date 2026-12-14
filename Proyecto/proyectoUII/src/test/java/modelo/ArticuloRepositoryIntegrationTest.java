package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ArticuloRepositoryIntegrationTest {
    private String clave;
    private boolean inserted;
    private String databaseUrl;
    private String databaseUser;
    private String databasePassword;

    @BeforeEach
    void configureDatabase() {
        databaseUrl = System.getenv("TIENDASW_TEST_DB_URL");
        databaseUser = System.getenv("TIENDASW_TEST_DB_USER");
        databasePassword = System.getenv("TIENDASW_TEST_DB_PASSWORD");
        assumeTrue(databaseUrl != null && databaseUser != null && databasePassword != null,
                "Set TIENDASW_TEST_DB_URL, TIENDASW_TEST_DB_USER and TIENDASW_TEST_DB_PASSWORD to run PostgreSQL integration tests");
        System.setProperty("tiendasw.jdbc.url", databaseUrl);
        System.setProperty("tiendasw.jdbc.user", databaseUser);
        System.setProperty("tiendasw.jdbc.password", databasePassword);
        clave = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
        inserted = false;
    }

    @AfterEach
    void cleanUp() throws Exception {
        try {
            if (inserted) {
                try (var connection = DriverManager.getConnection(databaseUrl, databaseUser, databasePassword);
                     PreparedStatement statement = connection.prepareStatement("delete from articulo where clave = ?")) {
                    statement.setString(1, clave);
                    statement.executeUpdate();
                }
            }
        } finally {
            System.clearProperty("tiendasw.jdbc.url");
            System.clearProperty("tiendasw.jdbc.user");
            System.clearProperty("tiendasw.jdbc.password");
        }
    }

    @Test
    void preparedCrudPreservesQuotesAndCalendarDate() throws Exception {
        Articulo articulo = new Articulo();
        articulo.setClave(clave);
        articulo.setNombre("Test O'Brien");
        articulo.setMarca("QA");
        articulo.setFechaSalida(new SimpleDateFormat("yyyy-MM-dd").parse("2030-01-15"));
        articulo.setTipo("Prueba");
        articulo.setPrecio(12.5f);
        articulo.setExistencia(3);
        articulo.setRequisitosHW("CPU");
        articulo.setRequisitosSW("Sistema");
        articulo.setDescripcion("Texto con 'comillas' y acento: revisión");
        articulo.setImagen(clave);

        assertEquals(1, articulo.insertar());
        inserted = true;

        Articulo encontrado = new Articulo();
        encontrado.setClave(clave);
        assertTrue(encontrado.buscar());
        assertEquals("Test O'Brien", encontrado.getNombre());
        assertEquals("Texto con 'comillas' y acento: revisión", encontrado.getDescripcion());
        assertEquals("2030-01-15", new SimpleDateFormat("yyyy-MM-dd").format(encontrado.getFechaSalida()));

        encontrado.setNombre("Actualizado O'Brien");
        assertEquals(1, encontrado.modificar());
        Articulo actualizado = new Articulo();
        actualizado.setClave(clave);
        assertTrue(actualizado.buscar());
        assertEquals("Actualizado O'Brien", actualizado.getNombre());

        assertEquals(1, actualizado.eliminar());
        Articulo eliminado = new Articulo();
        eliminado.setClave(clave);
        assertFalse(eliminado.buscar());
    }
}
