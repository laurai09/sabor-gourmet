<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="co.saborgourmet.modelo.Restaurante" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Restaurantes</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet</strong>
    <nav>
        <a href="pedido/">Mis pedidos</a>
        <a href="carrito/ver">Carrito</a>
        <a href="logout">Salir</a>
    </nav>
</header>
<main>
    <h2>Restaurantes disponibles</h2>
    <% if (request.getAttribute("mensajeError") != null) { %>
        <div class="error"><%= request.getAttribute("mensajeError") %></div>
    <% } %>
    <div class="grid">
        <%
            List<Restaurante> restaurantes = (List<Restaurante>) request.getAttribute("restaurantes");
            if (restaurantes != null) {
                for (Restaurante r : restaurantes) {
        %>
        <div class="tarjeta">
            <h3><%= r.getNombre() %></h3>
            <p><%= r.getCategoria() %></p>
            <p><%= r.getDireccion() %></p>
            <a class="btn" href="catalogo?idRestaurante=<%= r.getId() %>">Ver menú</a>
        </div>
        <% } } %>
    </div>
</main>
</body>
</html>
