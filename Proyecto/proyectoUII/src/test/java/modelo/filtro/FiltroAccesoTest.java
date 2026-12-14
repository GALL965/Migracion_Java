package modelo.filtro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import modelo.Cliente;
import modelo.Usuario;
import modelo.jbs.Identificado;
import org.junit.jupiter.api.Test;

class FiltroAccesoTest {
    private HttpServletRequest requestWithSession(HttpSession session) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> "getSession".equals(method.getName()) ? session : null);
    }

    private HttpSession sessionWithIdentity(Identificado identificado) {
        return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                (proxy, method, args) -> "getAttribute".equals(method.getName()) && "oIdentificado".equals(args[0])
                        ? identificado
                        : null);
    }

    private HttpServletResponse responseCapturingError(AtomicInteger errorCode) {
        return (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    if ("sendError".equals(method.getName())) {
                        errorCode.set((Integer) args[0]);
                    }
                    return null;
                });
    }

    @Test
    void rejectsRequestsWithoutAdministratorSession() throws Exception {
        FiltroAcceso filtro = new FiltroAcceso();
        AtomicInteger errorCode = new AtomicInteger();
        AtomicBoolean chained = new AtomicBoolean(false);
        FilterChain chain = (req, res) -> chained.set(true);

        filtro.doFilter(requestWithSession(null), responseCapturingError(errorCode), chain);
        assertEquals(HttpServletResponse.SC_FORBIDDEN, errorCode.get());
        assertFalse(chained.get());

        Identificado clienteIdentificado = new Identificado();
        clienteIdentificado.setUsuario(new Cliente());
        errorCode.set(0);
        filtro.doFilter(requestWithSession(sessionWithIdentity(clienteIdentificado)),
                responseCapturingError(errorCode), chain);
        assertEquals(HttpServletResponse.SC_FORBIDDEN, errorCode.get());
        assertFalse(chained.get());
    }

    @Test
    void allowsAdministratorSessionThroughFilter() throws Exception {
        FiltroAcceso filtro = new FiltroAcceso();
        AtomicInteger errorCode = new AtomicInteger();
        AtomicBoolean chained = new AtomicBoolean(false);
        FilterChain chain = (req, res) -> chained.set(true);

        Identificado adminIdentificado = new Identificado();
        adminIdentificado.setUsuario(new Usuario());
        filtro.doFilter(requestWithSession(sessionWithIdentity(adminIdentificado)),
                responseCapturingError(errorCode), chain);

        assertEquals(0, errorCode.get());
        assertTrue(chained.get());
    }
}
