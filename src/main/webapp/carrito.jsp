<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.Map" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Carrito</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet</strong>
    <nav><a href="catalogo">Restaurantes</a><a href="logout">Salir</a></nav>
</header>
<main>
    <h2>Tu carrito</h2>
    <% if (request.getAttribute("mensajeError") != null) { %>
        <div class="error"><%= request.getAttribute("mensajeError") %></div>
    <% } %>
    <div class="tarjeta">
        <%
            Map<Integer, Integer> carrito = (Map<Integer, Integer>) request.getAttribute("carrito");
            if (carrito == null || carrito.isEmpty()) {
        %>
            <p>Tu carrito está vacío.</p>
        <% } else { %>
            <table>
                <tr><th>Producto (ID)</th><th>Cantidad</th><th></th></tr>
                <% for (Map.Entry<Integer, Integer> item : carrito.entrySet()) { %>
                <tr>
                    <td>#<%= item.getKey() %></td>
                    <td><%= item.getValue() %></td>
                    <td>
                        <form method="post" action="carrito/quitar" style="margin:0;">
                            <input type="hidden" name="idProducto" value="<%= item.getKey() %>">
                            <button type="submit">Quitar</button>
                        </form>
                    </td>
                </tr>
                <% } %>
            </table>
            <form method="post" action="pedido/" style="margin-top:16px;">
                <input type="hidden" name="idRestaurante" value="<%= request.getParameter("idRestaurante") %>">
                <button type="submit">Confirmar pedido</button>
            </form>
        <% } %>
    </div>
</main>
</body>
</html>
