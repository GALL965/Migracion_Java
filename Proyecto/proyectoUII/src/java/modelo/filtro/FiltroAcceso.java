package modelo.filtro;
import java.io.IOException;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import modelo.jbs.Identificado;

public class FiltroAcceso implements Filter {
	FilterConfig config = null;
	ServletContext servletContext = null;

	public void init(FilterConfig filterConfig) throws ServletException{
		config = filterConfig;
		servletContext = config.getServletContext();
	}
	
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
	throws IOException, ServletException{
		HttpServletRequest httpRequest = (HttpServletRequest)request;
		HttpServletResponse httpResponse = (HttpServletResponse)response;
		HttpSession session = httpRequest.getSession(false);
		Identificado identidad = session == null ? null : (Identificado)session.getAttribute("oIdentificado");
		if (identidad == null || !identidad.isAdministrador()) {
			httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}
		chain.doFilter(request, response);
	}

	public void destroy() {
	}


}
