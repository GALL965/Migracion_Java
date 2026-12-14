package modelo;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@WebServlet("/producto-imagen/*")
public class ImagenProductoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String IMAGEN_RESPALDO = "/images/img51.jpg";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        String nombre = path == null ? "" : path.replaceFirst("^/", "");
        if (!nombre.matches("[A-Za-z0-9_-]{1,20}\\.jpg")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        response.setContentType("image/jpeg");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "public, max-age=3600");
        Path directory = AlmacenImagenes.directorioImagenes();
        Path file = directory.resolve(nombre).normalize();
        if (file.startsWith(directory) && Files.isRegularFile(file)) {
            try (InputStream input = Files.newInputStream(file)) {
                copiar(input, response.getOutputStream());
            }
            return;
        }

        try (InputStream input = getServletContext().getResourceAsStream("/imagenes/" + nombre)) {
            if (input != null) {
                copiar(input, response.getOutputStream());
                return;
            }
        }

        try (InputStream input = getServletContext().getResourceAsStream(IMAGEN_RESPALDO)) {
            if (input == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            copiar(input, response.getOutputStream());
        }
    }

    private void copiar(InputStream input, OutputStream output) throws IOException {
        input.transferTo(output);
    }
}
