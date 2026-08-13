<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="co.saborgourmet.modelo.Pedido" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Mis pedidos</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet</strong>
    <nav><a href="catalogo">Restaurantes</a><a href="logout">Salir</a></nav>
</header>
<main>
    <h2>Historial de pedidos</h2>
    <div class="tarjeta">
        <table>
            <tr><th>N.°</th><th>Fecha</th><th>Estado</th><th>Total</th></tr>
            <%
                List<Pedido> pedidos = (List<Pedido>) request.getAttribute("pedidos");
                if (pedidos != null) {
                    for (Pedido p : pedidos) {
            %>
            <tr>
                <td><%= p.getId() %></td>
                <td><%= p.getFecha() %></td>
                <td><%= p.getEstado() %></td>
                <td>$<%= p.getTotal() %></td>
            </tr>
            <% } } %>
        </table>
    </div>
</main>
</body>
</html>
