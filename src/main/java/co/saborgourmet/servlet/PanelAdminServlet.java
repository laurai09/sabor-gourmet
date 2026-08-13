package co.saborgourmet.servlet;

import co.saborgourmet.modelo.Pedido;
import co.saborgourmet.modelo.Producto;
import co.saborgourmet.service.CatalogoService;
import co.saborgourmet.service.NegocioException;
import co.saborgourmet.service.PedidoService;
import co.saborgourmet.service.impl.CatalogoServiceImpl;
import co.saborgourmet.service.impl.PedidoServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Controlador del módulo de panel administrativo: gestión de
 * inventario y reporte de ventas de un restaurante. Reutiliza
 * {@link CatalogoService} y {@link PedidoService}, mostrando cómo un
 * mismo servicio se comparte entre módulos (cliente y administrador),
 * evitando duplicación de lógica de negocio.
 *
 * Rutas: /panel/inventario, /panel/reporte, /panel/producto
 * Protegido por {@link co.saborgourmet.filtro.AuthFiltro} con
 * control de acceso por rol ADMIN.
 */
@WebServlet("/panel/*")
public class PanelAdminServlet extends HttpServlet {

    private final CatalogoService catalogoService = new CatalogoServiceImpl();
    private final PedidoService pedidoService = new PedidoServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getPathInfo();
        HttpSession sesion = request.getSession();
        int idUsuario = (int) sesion.getAttribute("idUsuario");

        try {
            if ("/inventario".equals(accion)) {
                int idRestaurante = Integer.parseInt(request.getParameter("idRestaurante"));
                List<Producto> productos = catalogoService.listarProductosDeRestaurante(idRestaurante);
                request.setAttribute("productos", productos);
                request.setAttribute("idRestaurante", idRestaurante);
                request.getRequestDispatcher("panel/inventario.jsp").forward(request, response);

            } else if ("/pedidos".equals(accion)) {
                int idRestaurante = Integer.parseInt(request.getParameter("idRestaurante"));
                List<Pedido> pedidos = pedidoService.pedidosDelRestaurante(idRestaurante);
                request.setAttribute("pedidos", pedidos);
                request.getRequestDispatcher("panel/pedidos.jsp").forward(request, response);

            } else if ("/reporte".equals(accion)) {
                int idRestaurante = Integer.parseInt(request.getParameter("idRestaurante"));
                String desde = request.getParameter("desde");
                String hasta = request.getParameter("hasta");
                double totalVentas = pedidoService.reporteVentas(idRestaurante, desde, hasta);
                request.setAttribute("totalVentas", totalVentas);
                request.getRequestDispatcher("panel/reporte.jsp").forward(request, response);

            } else {
                request.getRequestDispatcher("panel/inicio.jsp").forward(request, response);
            }
        } catch (NegocioException e) {
            request.setAttribute("mensajeError", e.getMessage());
            request.getRequestDispatcher("panel/inicio.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getPathInfo();

        try {
            if ("/producto".equals(accion)) {
                int idRestaurante = Integer.parseInt(request.getParameter("idRestaurante"));
                String nombre = request.getParameter("nombre");
                String descripcion = request.getParameter("descripcion");
                BigDecimal precio = new BigDecimal(request.getParameter("precio"));
                int stock = Integer.parseInt(request.getParameter("stock"));

                catalogoService.registrarProducto(idRestaurante, nombre, descripcion, precio, stock);
                response.sendRedirect(request.getContextPath() + "/panel/inventario?idRestaurante=" + idRestaurante);

            } else if ("/actualizarStock".equals(accion)) {
                int idProducto = Integer.parseInt(request.getParameter("idProducto"));
                int nuevoStock = Integer.parseInt(request.getParameter("nuevoStock"));
                int idRestaurante = Integer.parseInt(request.getParameter("idRestaurante"));

                catalogoService.actualizarInventario(idProducto, nuevoStock);
                response.sendRedirect(request.getContextPath() + "/panel/inventario?idRestaurante=" + idRestaurante);

            } else if ("/estadoPedido".equals(accion)) {
                int idPedido = Integer.parseInt(request.getParameter("idPedido"));
                String nuevoEstado = request.getParameter("nuevoEstado");
                int idRestaurante = Integer.parseInt(request.getParameter("idRestaurante"));

                pedidoService.cambiarEstado(idPedido, nuevoEstado);
                response.sendRedirect(request.getContextPath() + "/panel/pedidos?idRestaurante=" + idRestaurante);
            }
        } catch (NegocioException e) {
            request.setAttribute("mensajeError", e.getMessage());
            request.getRequestDispatcher("panel/inicio.jsp").forward(request, response);
        }
    }
}
