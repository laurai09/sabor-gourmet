package com.saborgourmet.api;

import com.google.gson.Gson;
import com.saborgourmet.modelo.Restaurante;
import com.saborgourmet.service.RestauranteService;
import com.saborgourmet.service.RestauranteServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Servlet de API REST (JSON) que expone el catalogo de restaurantes al
 * cliente movil Android. Se agrega al proyecto web ya existente sin
 * afectar los Servlets/JSP de la capa de presentacion web actual.
 *
 * GET /api/restaurantes            -> lista de restaurantes activos
 * GET /api/restaurantes/{id}/productos -> menu de un restaurante
 *
 * Reutiliza la misma capa de Service (RestauranteService) que ya usa
 * la aplicacion web, respetando la arquitectura por capas: este
 * Servlet solo conoce la interfaz de Service, nunca el DAO directamente.
 */
@WebServlet(urlPatterns = {"/api/restaurantes", "/api/restaurantes/*"})
public class RestauranteApiServlet extends HttpServlet {

    private final RestauranteService restauranteService = new RestauranteServiceImpl();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        String pathInfo = request.getPathInfo(); // ej: /12/productos  o  null

        try (PrintWriter salida = response.getWriter()) {
            if (pathInfo == null || pathInfo.equals("/")) {
                // GET /api/restaurantes
                List<Restaurante> restaurantes = restauranteService.listarActivos();
                salida.write(gson.toJson(restaurantes));
                return;
            }

            String[] partes = pathInfo.split("/");
            // partes: ["", "{id}", "productos"]
            if (partes.length == 3 && "productos".equals(partes[2])) {
                long idRestaurante = Long.parseLong(partes[1]);
                salida.write(gson.toJson(restauranteService.listarProductos(idRestaurante)));
                return;
            }

            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            salida.write("{\"error\":\"Recurso no encontrado\"}");
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\":\"Id de restaurante invalido\"}");
        }
    }
}
