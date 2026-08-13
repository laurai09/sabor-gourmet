<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="co.saborgourmet.modelo.Pedido" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Pedidos recibidos</title>
    <link rel="stylesheet" href="../css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet — Pedidos</strong>
    <nav><a href="inicio.jsp">Panel</a><a href="../logout">Salir</a></nav>
</header>
<main>
    <%
        List<Pedido> pedidos = (List<Pedido>) request.getAttribute("pedidos");
    %>
    <div class="tarjeta">
        <table>
            <tr><th>N.°</th><th>Fecha</th><th>Estado</th><th>Total</th><th>Actualizar estado</th></tr>
            <% for (Pedido p : pedidos) { %>
            <tr>
                <td><%= p.getId() %></td>
                <td><%= p.getFecha() %></td>
                <td><%= p.getEstado() %></td>
                <td>$<%= p.getTotal() %></td>
                <td>
                    <form method="post" action="estadoPedido" style="display:flex;gap:6px;margin:0;">
                        <input type="hidden" name="idPedido" value="<%= p.getId() %>">
                        <input type="hidden" name="idRestaurante" value="<%= p.getIdRestaurante() %>">
                        <select name="nuevoEstado">
                            <option value="PENDIENTE">PENDIENTE</option>
                            <option value="CONFIRMADO">CONFIRMADO</option>
                            <option value="EN_PREPARACION">EN_PREPARACION</option>
                            <option value="ENTREGADO">ENTREGADO</option>
                            <option value="CANCELADO">CANCELADO</option>
                        </select>
                        <button type="submit">Guardar</button>
                    </form>
                </td>
            </tr>
            <% } %>
        </table>
    </div>
</main>
</body>
</html>
