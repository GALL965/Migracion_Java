package modelo.jbs;
import modelo.Articulo;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named("oConsArticulos")
@ViewScoped
public class ConsultaArticulos implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int TAMANO_PAGINA = 2;
    private Articulo[] arrArticulo = null;
    private String filtro;
    private int paginaActual;

    public Articulo[] getLista() {
        List<Articulo> filtrados = obtenerArticulosFiltrados();
        int paginas = Math.max(1, (filtrados.size() + TAMANO_PAGINA - 1) / TAMANO_PAGINA);
        paginaActual = Math.min(paginaActual, paginas - 1);
        int inicio = paginaActual * TAMANO_PAGINA;
        int fin = Math.min(inicio + TAMANO_PAGINA, filtrados.size());
        return filtrados.subList(inicio, fin).toArray(new Articulo[0]);
    }

    public String buscar() {
        paginaActual = 0;
        return null;
    }

    public String limpiarFiltro() {
        filtro = null;
        paginaActual = 0;
        return null;
    }

    public String paginaAnterior() {
        if (paginaActual > 0) {
            paginaActual--;
        }
        return null;
    }

    public String paginaSiguiente() {
        if (isHaySiguiente()) {
            paginaActual++;
        }
        return null;
    }

    public int getPaginaVisible() {
        return paginaActual + 1;
    }

    public int getNumeroPaginas() {
        int total = obtenerArticulosFiltrados().size();
        return Math.max(1, (total + TAMANO_PAGINA - 1) / TAMANO_PAGINA);
    }

    public int getTotalArticulos() {
        return obtenerArticulosFiltrados().size();
    }

    public boolean isHayAnterior() {
        return paginaActual > 0;
    }

    public boolean isHaySiguiente() {
        return paginaActual + 1 < getNumeroPaginas();
    }

    protected Articulo[] cargarArticulos() throws Exception {
        return new Articulo().buscarTodos();
    }

    private List<Articulo> obtenerArticulosFiltrados() {
        if (arrArticulo == null) {
            try {
                arrArticulo = cargarArticulos();
            } catch (Exception e) {
                arrArticulo = new Articulo[0];
                e.printStackTrace();
            }
        }

        String termino = filtro == null ? "" : filtro.trim().toLowerCase(Locale.ROOT);
        List<Articulo> filtrados = new ArrayList<>();
        Arrays.stream(arrArticulo).filter(articulo -> coincide(articulo, termino)).forEach(filtrados::add);
        return filtrados;
    }

    private boolean coincide(Articulo articulo, String termino) {
        if (termino.isEmpty()) {
            return true;
        }
        return contiene(articulo.getClave(), termino)
                || contiene(articulo.getNombre(), termino)
                || contiene(articulo.getMarca(), termino)
                || contiene(articulo.getTipo(), termino);
    }

    private boolean contiene(String valor, String termino) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(termino);
    }

    public String getFiltro() {
        return filtro;
    }

    public void setFiltro(String filtro) {
        this.filtro = filtro;
    }
}
