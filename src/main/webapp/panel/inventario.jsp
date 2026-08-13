<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="co.saborgourmet.modelo.Producto" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Inventario</title>
    <link rel="stylesheet" href="../css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet — Inventario</strong>
    <nav><a href="inicio.jsp">Panel</a><a href="../logout">Salir</a></nav>
</header>
<main>
    <%
        int idRestaurante = (int) request.getAttribute("idRestaurante");
        List<Producto> productos = (List<Producto>) request.getAttribute("productos");
    %>
    <div class="tarjeta">
        <h3>Agregar producto nuevo</h3>
        <form method="post" action="producto">
            <input type="hidden" name="idRestaurante" value="<%= idRestaurante %>">
            <input type="text" name="nombre" placeholder="Nombre del producto" required>
            <textarea name="descripcion" placeholder="Descripción"></textarea>
            <input type="number" step="0.01" name="precio" placeholder="Precio" required>
            <input type="number" name="stock" placeholder="Stock inicial" required>
            <button type="submit">Agregar producto</button>
        </form>
    </div>

    <div class="tarjeta">
        <h3>Productos y stock actual</h3>
        <table>
            <tr><th>Producto</th><th>Precio</th><th>Stock</th><th>Actualizar</th></tr>
            <% for (Producto p : productos) { %>
            <tr>
                <td><%= p.getNombre() %></td>
                <td>$<%= p.getPrecio() %></td>
                <td><%= p.getStock() %></td>
                <td>
                    <form method="post" action="actualizarStock" style="display:flex;gap:6px;margin:0;">
                        <input type="hidden" name="idProducto" value="<%= p.getId() %>">
                        <input type="hidden" name="idRestaurante" value="<%= idRestaurante %>">
                        <input type="number" name="nuevoStock" value="<%= p.getStock() %>" style="width:80px;margin:0;">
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
