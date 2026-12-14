package modelo.jbs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import modelo.Articulo;
import org.junit.jupiter.api.Test;

class ConsultaArticulosTest {
    private ConsultaArticulos crearConsultaConArticulos(Articulo... datos) {
        return new ConsultaArticulos() {
            @Override
            protected Articulo[] cargarArticulos() {
                return datos;
            }
        };
    }

    private Articulo articulo(String clave, String nombre, String marca, String tipo) {
        Articulo item = new Articulo();
        item.setClave(clave);
        item.setNombre(nombre);
        item.setMarca(marca);
        item.setTipo(tipo);
        return item;
    }

    @Test
    void paginatesTwoItemsPerPageAndNavigatesBounds() {
        ConsultaArticulos consulta = crearConsultaConArticulos(
                articulo("SW00001", "Office 2010", "Microsoft", "Ofimática"),
                articulo("SW00002", "Windows 7", "Microsoft", "Operativo"),
                articulo("SW00003", "AutoCAD", "AutoDesk", "Desarrollo"),
                articulo("SW00004", "Rosetta Stone", "Rosetta Stone Ltd", "Educativo"),
                articulo("SW00005", "Visio", "Microsoft", "Diagramas")
        );

        assertEquals(5, consulta.getTotalArticulos());
        assertEquals(3, consulta.getNumeroPaginas());
        assertEquals(1, consulta.getPaginaVisible());
        assertFalse(consulta.isHayAnterior());
        assertTrue(consulta.isHaySiguiente());
        assertEquals(2, consulta.getLista().length);
        assertEquals("SW00001", consulta.getLista()[0].getClave());

        consulta.paginaSiguiente();
        assertEquals(2, consulta.getPaginaVisible());
        assertTrue(consulta.isHayAnterior());
        assertTrue(consulta.isHaySiguiente());
        assertEquals("SW00003", consulta.getLista()[0].getClave());

        consulta.paginaSiguiente();
        assertEquals(3, consulta.getPaginaVisible());
        assertFalse(consulta.isHaySiguiente());
        assertEquals(1, consulta.getLista().length);
        assertEquals("SW00005", consulta.getLista()[0].getClave());

        consulta.paginaAnterior();
        assertEquals(2, consulta.getPaginaVisible());
    }

    @Test
    void filtersByTextAcrossFieldsAndResetsPage() {
        ConsultaArticulos consulta = crearConsultaConArticulos(
                articulo("SW00001", "Office 2010", "Microsoft", "Ofimática"),
                articulo("SW00002", "Windows 7", "Microsoft", "Operativo"),
                articulo("SW00003", "AutoCAD", "AutoDesk", "Desarrollo"),
                articulo("SW00004", "Rosetta Stone", "Rosetta Stone Ltd", "Educativo")
        );

        consulta.paginaSiguiente();
        assertEquals(2, consulta.getPaginaVisible());

        consulta.setFiltro("autocad");
        consulta.buscar();
        assertEquals(1, consulta.getPaginaVisible());
        assertEquals(1, consulta.getTotalArticulos());
        assertEquals("SW00003", consulta.getLista()[0].getClave());

        consulta.setFiltro("Microsoft");
        consulta.buscar();
        assertEquals(2, consulta.getTotalArticulos());

        consulta.limpiarFiltro();
        assertEquals(4, consulta.getTotalArticulos());
        assertEquals(1, consulta.getPaginaVisible());
    }
}
