package co.saborgourmet.servlet;

import co.saborgourmet.modelo.Usuario;
import co.saborgourmet.service.NegocioException;
import co.saborgourmet.service.UsuarioService;
import co.saborgourmet.service.impl.UsuarioServiceImpl;
import co.saborgourmet.util.ValidacionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Controlador (capa Presentación) del módulo de registro de usuarios.
 * Recibe la petición HTTP, delega la lógica de negocio en
 * {@link UsuarioService} y decide la vista (JSP) de respuesta.
 * Aplica el patrón MVC: Servlet = Controlador, JSP = Vista,
 * Usuario/Service = Modelo/Negocio.
 */
@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

    private final UsuarioService usuarioService = new UsuarioServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("registro.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        String password = request.getParameter("password");
        String tipoCuenta = request.getParameter("tipoCuenta"); // CLIENTE | ADMIN

        try {
            Usuario creado = usuarioService.registrar(nombre, correo, password, tipoCuenta);
            request.setAttribute("mensajeExito",
                    "Cuenta creada exitosamente para " + ValidacionUtil.escaparHtml(creado.getNombre()) + ". Ya puedes iniciar sesión.");
            request.getRequestDispatcher("login.jsp").forward(request, response);

        } catch (NegocioException e) {
            request.setAttribute("mensajeError", e.getMessage());
            request.getRequestDispatcher("registro.jsp").forward(request, response);
        }
    }
}
