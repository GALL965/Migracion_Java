package modelo;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImagenProductoServletTest {
    @TempDir
    Path tempDir;

    @AfterEach
    void clearProperty() {
        System.clearProperty("tiendasw.images.dir");
    }

    private HttpServletRequest requestWithPathInfo(String pathInfo) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> "getPathInfo".equals(method.getName()) ? pathInfo : null);
    }

    private HttpServletResponse responseCapturing(AtomicInteger errorCode, Map<String, String> headers,
            ByteArrayOutputStream body) {
        ServletOutputStream servletOut = new ServletOutputStream() {
            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setWriteListener(WriteListener writeListener) {
            }

            @Override
            public void write(int b) throws IOException {
                body.write(b);
            }
        };
        return (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "sendError":
                            errorCode.set((Integer) args[0]);
                            return null;
                        case "setContentType":
                            headers.put("Content-Type", (String) args[0]);
                            return null;
                        case "setHeader":
                            headers.put((String) args[0], (String) args[1]);
                            return null;
                        case "getOutputStream":
                            return servletOut;
                        default:
                            return null;
                    }
                });
    }

    @Test
    void rejectsInvalidImageNamesAndPathTraversal() throws Exception {
        ImagenProductoServlet servlet = new ImagenProductoServlet();
        AtomicInteger errorCode = new AtomicInteger();
        Map<String, String> headers = new HashMap<>();
        ByteArrayOutputStream body = new ByteArrayOutputStream();

        servlet.doGet(requestWithPathInfo("/../secreto.jpg"), responseCapturing(errorCode, headers, body));
        assertEquals(HttpServletResponse.SC_BAD_REQUEST, errorCode.get());

        errorCode.set(0);
        servlet.doGet(requestWithPathInfo("/sinextension.png"), responseCapturing(errorCode, headers, body));
        assertEquals(HttpServletResponse.SC_BAD_REQUEST, errorCode.get());
    }

    @Test
    void servesImageFromConfiguredExternalDirectory() throws Exception {
        System.setProperty("tiendasw.images.dir", tempDir.toString());
        byte[] expected = new byte[]{(byte) 0xff, (byte) 0xd8, 0x01, 0x02};
        Files.write(tempDir.resolve("SW99999.jpg"), expected);

        ImagenProductoServlet servlet = new ImagenProductoServlet();
        AtomicInteger errorCode = new AtomicInteger();
        Map<String, String> headers = new HashMap<>();
        ByteArrayOutputStream body = new ByteArrayOutputStream();

        servlet.doGet(requestWithPathInfo("/SW99999.jpg"), responseCapturing(errorCode, headers, body));

        assertEquals(0, errorCode.get());
        assertEquals("image/jpeg", headers.get("Content-Type"));
        assertEquals("nosniff", headers.get("X-Content-Type-Options"));
        assertArrayEquals(expected, body.toByteArray());
    }
}
