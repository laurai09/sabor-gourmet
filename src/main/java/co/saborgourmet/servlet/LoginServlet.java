package co.saborgourmet.servlet;

import co.saborgourmet.modelo.Usuario;
import co.saborgourmet.service.NegocioException;
import co.saborgourmet.service.UsuarioService;
import co.saborgourmet.service.impl.UsuarioServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Controlador del módulo de autenticación (login).
 *
 * Mecanismo de seguridad: al autenticar, se invalida cualquier sesión
 * previa y se crea una nueva (mitiga ataques de fijación de sesión -
 * session fixation) y se guardan solo los datos mínimos necesarios en
 * sesión (id, nombre, rol) — nunca la contraseña ni su hash.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UsuarioService usuarioService = new UsuarioServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String correo = request.getParameter("correo");
        String password = request.getParameter("password");

        try {
            Usuario usuario = usuarioService.autenticar(correo, password);

            // Prevención de session fixation: invalidar sesión anterior y crear una nueva
            HttpSession sesionAnterior = request.getSession(false);
            if (sesionAnterior != null) {
                sesionAnterior.invalidate();
            }
            HttpSession sesion = request.getSession(true);
            sesion.setAttribute("usuario", usuario.getNombre());
            sesion.setAttribute("idUsuario", usuario.getId());
            sesion.setAttribute("rol", usuario.getRol());
            sesion.setMaxInactiveInterval(30 * 60); // expira en 30 minutos de inactividad

            if (usuario.esAdministrador()) {
                response.sendRedirect(request.getContextPath() + "/panel/inicio.jsp");
            } else {
                response.sendRedirect(request.getContextPath() + "/catalogo");
            }

        } catch (NegocioException e) {
            request.setAttribute("mensajeError", e.getMessage());
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}
