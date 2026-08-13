<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="co.saborgourmet.modelo.Producto" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Menú</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet</strong>
    <nav><a href="catalogo">Restaurantes</a><a href="carrito/ver">Carrito</a><a href="logout">Salir</a></nav>
</header>
<main>
    <h2>Menú</h2>
    <div class="grid">
        <%
            List<Producto> productos = (List<Producto>) request.getAttribute("productos");
            int idRestaurante = (int) request.getAttribute("idRestaurante");
            if (productos != null) {
                for (Producto p : productos) {
        %>
        <div class="tarjeta">
            <h3><%= p.getNombre() %></h3>
            <p><%= p.getDescripcion() %></p>
            <p><strong>$<%= p.getPrecio() %></strong></p>
            <p><small><%= p.isDisponible() && p.getStock() > 0 ? "Disponible (" + p.getStock() + " und.)" : "Agotado" %></small></p>
            <% if (p.isDisponible() && p.getStock() > 0) { %>
            <form method="post" action="carrito/agregar">
                <input type="hidden" name="idProducto" value="<%= p.getId() %>">
                <input type="number" name="cantidad" value="1" min="1" max="<%= p.getStock() %>">
                <input type="hidden" name="idRestaurante" value="<%= idRestaurante %>">
                <button type="submit">Agregar al carrito</button>
            </form>
            <% } %>
        </div>
        <% } } %>
    </div>
</main>
</body>
</html>
