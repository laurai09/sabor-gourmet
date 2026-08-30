package com.saborgourmet.api;

import com.google.gson.Gson;
import com.saborgourmet.modelo.Usuario;
import com.saborgourmet.service.AutenticacionService;
import com.saborgourmet.service.AutenticacionServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * POST /api/auth/login
 * Recibe { "correo": "...", "contrasena": "..." } y devuelve el Usuario
 * autenticado junto con un token, para que la app movil lo use como
 * cabecera Authorization en las siguientes peticiones.
 */
@WebServlet(urlPatterns = {"/api/auth/login"})
public class AuthApiServlet extends HttpServlet {

    private final AutenticacionService autenticacionService = new AutenticacionServiceImpl();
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

        @SuppressWarnings("unchecked")
        Map<String, String> credenciales = gson.fromJson(cuerpo.toString(), Map.class);

        Usuario usuario = autenticacionService.autenticar(
                credenciales.get("correo"), credenciales.get("contrasena"));

        try (PrintWriter salida = response.getWriter()) {
            if (usuario == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                salida.write("{\"error\":\"Correo o contrasena incorrectos\"}");
            } else {
                salida.write(gson.toJson(usuario));
            }
        }
    }
}
