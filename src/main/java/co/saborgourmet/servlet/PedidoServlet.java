package co.saborgourmet.servlet;

import co.saborgourmet.modelo.Pedido;
import co.saborgourmet.service.NegocioException;
import co.saborgourmet.service.PedidoService;
import co.saborgourmet.service.impl.PedidoServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controlador del módulo de pedidos. Convierte el carrito de la
 * sesión en un pedido persistente a través de {@link PedidoService},
 * y también expone el historial de compras del cliente autenticado.
 *
 * Protegido por {@link co.saborgourmet.filtro.AuthFiltro}: requiere
 * sesión activa (patrón de seguridad - control de acceso).
 */
@SuppressWarnings("unchecked")
@WebServlet("/pedido/*")
public class PedidoServlet extends HttpServlet {

    private final PedidoService pedidoService = new PedidoServiceImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession();
        int idCliente = (int) sesion.getAttribute("idUsuario");
        int idRestaurante = Integer.parseInt(request.getParameter("idRestaurante"));

        Map<Integer, Integer> carrito = (Map<Integer, Integer>) sesion.getAttribute("carrito");

        try {
            Pedido pedido = pedidoService.registrarPedido(idCliente, idRestaurante, carrito);
            sesion.removeAttribute("carrito"); // se vacía el carrito tras confirmar la compra
            request.setAttribute("pedido", pedido);
            request.getRequestDispatcher("confirmacion.jsp").forward(request, response);
        } catch (NegocioException e) {
            request.setAttribute("mensajeError", e.getMessage());
            request.getRequestDispatcher("carrito.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession();
        int idCliente = (int) sesion.getAttribute("idUsuario");

        List<Pedido> historial = pedidoService.historialCliente(idCliente);
        request.setAttribute("pedidos", historial);
        request.getRequestDispatcher("historial.jsp").forward(request, response);
    }
}
