package co.saborgourmet.servlet;

import co.saborgourmet.modelo.Producto;
import co.saborgourmet.modelo.Restaurante;
import co.saborgourmet.service.CatalogoService;
import co.saborgourmet.service.NegocioException;
import co.saborgourmet.service.impl.CatalogoServiceImpl;
import co.saborgourmet.util.ValidacionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controlador del módulo de catálogo. Si recibe el parámetro
 * "idRestaurante" muestra los productos de ese restaurante; en caso
 * contrario lista los restaurantes disponibles (mapa de navegación:
 * catalogo -> catalogo?idRestaurante=N).
 */
@WebServlet("/catalogo")
public class CatalogoServlet extends HttpServlet {

    private final CatalogoService catalogoService = new CatalogoServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("idRestaurante");

        if (idParam != null && ValidacionUtil.esEnteroPositivo(idParam)) {
            try {
                int idRestaurante = Integer.parseInt(idParam);
                List<Producto> productos = catalogoService.listarProductosDeRestaurante(idRestaurante);
                request.setAttribute("productos", productos);
                request.setAttribute("idRestaurante", idRestaurante);
                request.getRequestDispatcher("productos.jsp").forward(request, response);
            } catch (NegocioException e) {
                request.setAttribute("mensajeError", e.getMessage());
                request.getRequestDispatcher("catalogo.jsp").forward(request, response);
            }
        } else {
            List<Restaurante> restaurantes = catalogoService.listarRestaurantesActivos();
            request.setAttribute("restaurantes", restaurantes);
            request.getRequestDispatcher("catalogo.jsp").forward(request, response);
        }
    }
}
