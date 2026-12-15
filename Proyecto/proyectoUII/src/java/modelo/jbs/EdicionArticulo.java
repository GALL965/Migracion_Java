package modelo.jbs;
import modelo.AlmacenImagenes;
import modelo.Articulo;
import java.io.Serializable;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;

@Named("oEdicion")
@SessionScoped
public class EdicionArticulo implements Serializable {
    private static final long serialVersionUID = 1L;
    @Inject
    private Identificado identificado;
    private String sOpe = "";
    private String claveArticulo = "";
    private Articulo oArticulo = new Articulo();
    private transient Part archivoImagen;
    
    public String almacena() {
        if (identificado == null || !identificado.isAdministrador()) {
            agregarError("Se requiere una sesión de administrador.");
            return null;
        }

        String sRet = "consultarCatalogo";
        int nAfec = 0;
        Path imagenTemporal = null;
        
        try {
            if (!"eliminar".equals(sOpe)) {
                imagenTemporal = guardarImagenTemporal();
                if (imagenTemporal != null) {
                    this.oArticulo.setImagen(this.oArticulo.getClave());
                }
            }
            if (this.sOpe.equals("insertar"))
                nAfec = this.oArticulo.insertar();
            else if (this.sOpe.equals("eliminar"))
                nAfec = this.oArticulo.eliminar();
            else
                nAfec = this.oArticulo.modificar();
            if (nAfec < 1) {
                eliminarImagenTemporal(imagenTemporal);
                agregarError("No se pudo completar la operación solicitada sobre el artículo.");
                return null;
            }
            if (imagenTemporal != null) {
                publicarImagen(imagenTemporal);
            }
            sOpe = "";
            claveArticulo = "";
            oArticulo = crearArticulo();
            archivoImagen = null;
        } catch (IllegalArgumentException e) {
            eliminarImagenTemporal(imagenTemporal);
            agregarError(e.getMessage());
            return null;
        } catch (Exception e) {
            eliminarImagenTemporal(imagenTemporal);
            agregarError("Ocurrió un error al guardar el artículo.");
            e.printStackTrace();
            return null;
        }
        return sRet;
    }
    
    protected Articulo crearArticulo() {
        return new Articulo();
    }

    public void setArticulo(Articulo oArticulo) {
        this.oArticulo = oArticulo;
    }
    public Articulo getArticulo() {
        if ((oArticulo.getClave() == null || oArticulo.getClave().isBlank())
                && claveArticulo != null && !claveArticulo.isBlank()) {
            try {
                oArticulo.setClave(claveArticulo);
                if (!oArticulo.buscar()) {
                    oArticulo = crearArticulo();
                }
            } catch(Exception e){
                oArticulo = crearArticulo();
            }
        }
        return oArticulo;
    }
    
    public String getDescOpe() {
    String sRet="Agregar";
        if (this.sOpe.equals("eliminar"))
            sRet = "Eliminar";
        else if (this.sOpe.equals("modificar"))
            sRet = "Modificar";
        return sRet;
    }
    public String getOpe() { return sOpe; }
    public void setOpe(String sOpe) {
        this.sOpe = sOpe;
        if ("insertar".equals(sOpe)) {
            this.claveArticulo = "";
            this.oArticulo = crearArticulo();
            this.archivoImagen = null;
        }
    }
    public String getClaveArticulo(){ return claveArticulo; }
    public void setClaveArticulo(String pclave) {
        this.claveArticulo = pclave;
        if (pclave != null && !pclave.equals(this.oArticulo.getClave())) {
            this.oArticulo = crearArticulo();
            this.archivoImagen = null;
        }
    }
    public Part getArchivoImagen() { return archivoImagen; }
    public void setArchivoImagen(Part archivoImagen) { this.archivoImagen = archivoImagen; }

    private Path guardarImagenTemporal() throws Exception {
        if (archivoImagen == null || archivoImagen.getSize() == 0) {
            return null;
        }
        if (archivoImagen.getSize() > 5 * 1024 * 1024 || oArticulo.getClave() == null
                || !oArticulo.getClave().matches("[A-Za-z0-9_-]{1,20}")) {
            throw new IllegalArgumentException("La imagen excede el tamaño permitido o la clave del producto no es válida.");
        }
        String tipoContenido = archivoImagen.getContentType();
        if (tipoContenido != null && !tipoContenido.equalsIgnoreCase("image/jpeg")
                && !tipoContenido.equalsIgnoreCase("image/pjpeg")
                && !tipoContenido.equalsIgnoreCase("application/octet-stream")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen JPEG.");
        }
        try (InputStream input = archivoImagen.getInputStream()) {
            if (input.read() != 0xff || input.read() != 0xd8) {
                throw new IllegalArgumentException("El archivo debe contener una imagen JPEG.");
            }
        }
        try (InputStream input = archivoImagen.getInputStream()) {
            if (javax.imageio.ImageIO.read(input) == null) {
                throw new IllegalArgumentException("El archivo debe ser una imagen JPEG válida.");
            }
        }
        Path directory = AlmacenImagenes.directorioImagenes();
        Files.createDirectories(directory);
        Path temporary = directory.resolve(oArticulo.getClave() + "." + UUID.randomUUID() + ".tmp");
        try (InputStream input = archivoImagen.getInputStream()) {
            Files.copy(input, temporary);
        }
        return temporary;
    }

    private void publicarImagen(Path temporal) throws Exception {
        Path destino = AlmacenImagenes.directorioImagenes().resolve(oArticulo.getClave() + ".jpg");
        Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
    }

    private void eliminarImagenTemporal(Path temporal) {
        if (temporal != null) {
            try {
                Files.deleteIfExists(temporal);
            } catch (Exception ignored) {
            }
        }
    }

    protected void agregarError(String mensaje) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
        }
    }
}
