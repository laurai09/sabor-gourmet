package co.saborgourmet.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controlador del módulo de carrito de compras.
 *
 * El carrito se mantiene en la sesión HTTP del usuario como un mapa
 * idProducto -&gt; cantidad. Es un componente reutilizable: cualquier
 * módulo de catálogo puede invocar "agregar" y el módulo de pedidos
 * consume el carrito para generar la compra ({@link PedidoServlet}).
 */
@SuppressWarnings("unchecked")
@WebServlet("/carrito/*")
public class CarritoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getPathInfo(); // /agregar, /quitar, /vaciar
        HttpSession sesion = request.getSession();
        Map<Integer, Integer> carrito = obtenerCarrito(sesion);

        if ("/agregar".equals(accion)) {
            int idProducto = Integer.parseInt(request.getParameter("idProducto"));
            int cantidad = Integer.parseInt(request.getParameter("cantidad"));
            carrito.merge(idProducto, cantidad, Integer::sum);
        } else if ("/quitar".equals(accion)) {
            int idProducto = Integer.parseInt(request.getParameter("idProducto"));
            carrito.remove(idProducto);
        } else if ("/vaciar".equals(accion)) {
            carrito.clear();
        }

        sesion.setAttribute("carrito", carrito);
        response.sendRedirect(request.getContextPath() + "/carrito/ver");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession();
        request.setAttribute("carrito", obtenerCarrito(sesion));
        request.getRequestDispatcher("carrito.jsp").forward(request, response);
    }

    private Map<Integer, Integer> obtenerCarrito(HttpSession sesion) {
        Object obj = sesion.getAttribute("carrito");
        if (obj == null) {
            Map<Integer, Integer> nuevo = new LinkedHashMap<>();
            sesion.setAttribute("carrito", nuevo);
            return nuevo;
        }
        return (Map<Integer, Integer>) obj;
    }
}
