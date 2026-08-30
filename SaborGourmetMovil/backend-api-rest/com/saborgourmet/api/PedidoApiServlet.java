package com.saborgourmet.api;

import com.google.gson.Gson;
import com.saborgourmet.modelo.Pedido;
import com.saborgourmet.service.PedidoService;
import com.saborgourmet.service.PedidoServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * API REST para crear y consultar pedidos desde la app movil.
 *
 * POST /api/pedidos            -> crea un pedido nuevo (requiere token)
 * GET  /api/pedidos/{id}       -> consulta el estado de un pedido
 *
 * La validacion del token (cabecera Authorization) se delega en
 * AuthApiServlet/FiltroAutenticacion, siguiendo el mismo esquema de
 * autenticacion ya usado por el resto del sistema.
 */
@WebServlet(urlPatterns = {"/api/pedidos", "/api/pedidos/*"})
public class PedidoApiServlet extends HttpServlet {

    private final PedidoService pedidoService = new PedidoServiceImpl();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");

        StringBuilder cuerpo = new StringBuilder();
        try (BufferedReader lector = request.getReader()) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                cuerpo.append(linea);
            }
        }

        Pedido pedidoRecibido = gson.fromJson(cuerpo.toString(), Pedido.class);
        Pedido pedidoCreado = pedidoService.registrarPedido(pedidoRecibido);

        try (PrintWriter salida = response.getWriter()) {
            response.setStatus(HttpServletResponse.SC_CREATED);
            salida.write(gson.toJson(pedidoCreado));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        String pathInfo = request.getPathInfo();

        try (PrintWriter salida = response.getWriter()) {
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                salida.write("{\"error\":\"Debe indicar el id del pedido\"}");
                return;
            }
            long idPedido = Long.parseLong(pathInfo.substring(1));
            Pedido pedido = pedidoService.consultarPorId(idPedido);

            if (pedido == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                salida.write("{\"error\":\"Pedido no encontrado\"}");
            } else {
                salida.write(gson.toJson(pedido));
            }
        }
    }
}
