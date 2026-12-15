package modelo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class AccesoDatosTest {
    private static final String URL_PROPERTY = "tiendasw.jdbc.url";
    private static final String USER_PROPERTY = "tiendasw.jdbc.user";
    private static final String PASSWORD_PROPERTY = "tiendasw.jdbc.password";

    @AfterEach
    void clearJdbcProperties() {
        System.clearProperty(URL_PROPERTY);
        System.clearProperty(USER_PROPERTY);
        System.clearProperty(PASSWORD_PROPERTY);
    }

    @Test
    void configurationIsRequired() {
        assertThrows(IllegalStateException.class,
                () -> new AccesoDatos(null, null, "user", null, "pwd", null));
        assertThrows(IllegalStateException.class,
                () -> new AccesoDatos("jdbc:postgresql://localhost/test", null, " ", " ", "pwd", null));
    }

    @Test
    void connectionDetailsAreNotExposedByToString() throws Exception {
        System.setProperty(URL_PROPERTY, "jdbc:postgresql://localhost/test");
        System.setProperty(USER_PROPERTY, "test-user");
        System.setProperty(PASSWORD_PROPERTY, "do-not-print-this");

        String rendered = new AccesoDatos().toString();

        assertTrue(rendered.contains("connected=false"));
        assertFalse(rendered.contains("test-user"));
        assertFalse(rendered.contains("do-not-print-this"));
        assertFalse(rendered.contains("jdbc:postgresql"));
    }
}
