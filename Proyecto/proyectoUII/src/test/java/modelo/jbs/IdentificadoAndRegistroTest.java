package modelo.jbs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import modelo.Articulo;
import modelo.Cliente;
import modelo.Usuario;
import org.junit.jupiter.api.Test;

class IdentificadoAndRegistroTest {
    @Test
    void identifiesAnonymousClientAndAdministratorRoles() throws Exception {
        Identificado identificado = new Identificado();
        assertFalse(identificado.isIdentificado());
        assertFalse(identificado.isCliente());
        assertFalse(identificado.isAdministrador());

        Cliente cliente = new Cliente();
        cliente.setClave("opp026");
        identificado.setUsuario(cliente);
        assertTrue(identificado.isIdentificado());
        assertTrue(identificado.isCliente());
        assertFalse(identificado.isAdministrador());

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(identificado);
        }
        assertNotNull(bytes.toByteArray());

        Usuario admin = new Usuario();
        admin.setClave("admin");
        identificado.setUsuario(admin);
        assertTrue(identificado.isIdentificado());
        assertFalse(identificado.isCliente());
        assertTrue(identificado.isAdministrador());
    }

    @Test
    void rejectsInvalidClientRegistrationBeforeDatabaseCall() {
        List<String> errores = new ArrayList<>();
        RegistroCliente registro = new RegistroCliente() {
            @Override
            protected void agregarError(String texto) {
                errores.add(texto);
            }
        };
        registro.setClave("user123");
        registro.setPsswd("abc");
        registro.setConfirmarPsswd("xyz");
        registro.setNombreUsuario("Ana1");
        registro.setApellidoP("Lopez");
        registro.setApellidoM("Perez");
        registro.setTelefonoF("12345");
        registro.setCorreoE("invalido");

        assertNull(registro.registrar());
        assertEquals(6, errores.size());
    }

    @Test
    void resetsEdicionStateOnInsertAndKeyChange() {
        List<String> errores = new ArrayList<>();
        EdicionArticulo edicion = new EdicionArticulo() {
            @Override
            protected void agregarError(String mensaje) {
                errores.add(mensaje);
            }

            @Override
            protected Articulo crearArticulo() {
                return new Articulo() {
                    @Override
                    public boolean buscar() {
                        return false;
                    }
                };
            }
        };
        Articulo articulo = new Articulo();
        articulo.setClave("SW00001");
        articulo.setNombre("Previo");
        edicion.setArticulo(articulo);
        edicion.setOpe("modificar");
        assertEquals("Modificar", edicion.getDescOpe());

        edicion.setClaveArticulo("SW00002");
        assertNull(edicion.getArticulo().getNombre());
        assertNull(edicion.getArticulo().getClave());

        edicion.setOpe("eliminar");
        assertEquals("Eliminar", edicion.getDescOpe());

        edicion.setOpe("insertar");
        assertEquals("Agregar", edicion.getDescOpe());
        assertEquals("", edicion.getClaveArticulo());
        assertNull(edicion.almacena());
        assertEquals(List.of("Se requiere una sesión de administrador."), errores);
    }
}
