package modelo.validadores;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.faces.validator.ValidatorException;
import java.util.Date;
import org.junit.jupiter.api.Test;

class ValidadoresTest {
    @Test
    void validatesUserNamePattern() {
        ValidarUsuarioNombre validator = new ValidarUsuarioNombre();
        assertDoesNotThrow(() -> validator.validate(null, null, "admin"));
        assertDoesNotThrow(() -> validator.validate(null, null, "opp026"));
        assertThrows(ValidatorException.class, () -> validator.validate(null, null, "ab"));
        assertThrows(ValidatorException.class, () -> validator.validate(null, null, "user$1"));
    }

    @Test
    void validatesPasswordPattern() {
        ValidarUsuarioPsswd validator = new ValidarUsuarioPsswd();
        assertDoesNotThrow(() -> validator.validate(null, null, "123456"));
        assertDoesNotThrow(() -> validator.validate(null, null, "Clave123"));
        assertThrows(ValidatorException.class, () -> validator.validate(null, null, "12345"));
        assertThrows(ValidatorException.class, () -> validator.validate(null, null, "clave_12"));
    }

    @Test
    void validatesReleaseDateType() {
        ValidarFechaSalida validator = new ValidarFechaSalida();
        assertDoesNotThrow(() -> validator.validate(null, null, new Date()));
        assertThrows(ValidatorException.class, () -> validator.validate(null, null, "2030-01-15"));
    }
}
