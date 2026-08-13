<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="co.saborgourmet.modelo.Pedido" %>
<%@ page import="co.saborgourmet.modelo.DetallePedido" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Pedido confirmado</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet</strong>
    <nav><a href="catalogo">Restaurantes</a><a href="logout">Salir</a></nav>
</header>
<main>
    <div class="tarjeta">
        <h2>¡Pedido registrado con éxito!</h2>
        <%
            Pedido pedido = (Pedido) request.getAttribute("pedido");
        %>
        <p>Pedido N.° <%= pedido.getId() %> — Estado: <%= pedido.getEstado() %></p>
        <table>
            <tr><th>Producto</th><th>Cantidad</th><th>Subtotal</th></tr>
            <% for (DetallePedido d : pedido.getDetalles()) { %>
            <tr>
                <td><%= d.getNombreProducto() %></td>
                <td><%= d.getCantidad() %></td>
                <td>$<%= d.getSubtotal() %></td>
            </tr>
            <% } %>
        </table>
        <h3>Total: $<%= pedido.getTotal() %></h3>
        <a class="btn" href="catalogo">Seguir comprando</a>
    </div>
</main>
</body>
</html>
