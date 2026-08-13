package co.saborgourmet.filtro;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Mecanismo de seguridad: filtro que intercepta TODAS las peticiones
 * a rutas protegidas (/panel/*, /pedido/*) y valida que exista una
 * sesión activa. Es el punto único de control de autenticación,
 * evitando repetir la validación en cada Servlet (principio DRY).
 *
 * También aplica un control de acceso basado en roles (RBAC) básico
 * para las rutas exclusivas del administrador (/panel/*).
 *
 * Capa: Presentación / Seguridad transversal
 */
@WebFilter(urlPatterns = {"/panel/*", "/pedido/*", "/carrito/*"})
public class AuthFiltro implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        boolean autenticado = (session != null && session.getAttribute("usuario") != null);

        if (!autenticado) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?error=sesion");
            return;
        }

        String uri = request.getRequestURI();
        if (uri.contains("/panel/")) {
            String rol = (String) session.getAttribute("rol");
            if (!"ADMIN".equalsIgnoreCase(rol)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso restringido a administradores.");
                return;
            }
        }

        chain.doFilter(req, res);
    }
}
