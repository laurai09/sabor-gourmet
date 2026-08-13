<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Panel administrativo</title>
    <link rel="stylesheet" href="../css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet — Panel Administrativo</strong>
    <nav><a href="../logout">Salir</a></nav>
</header>
<main>
    <% if (request.getAttribute("mensajeError") != null) { %>
        <div class="error"><%= request.getAttribute("mensajeError") %></div>
    <% } %>
    <div class="grid">
        <div class="tarjeta">
            <h3>Inventario</h3>
            <p>Gestiona el stock y los productos de tu restaurante.</p>
            <form method="get" action="inventario">
                <input type="number" name="idRestaurante" placeholder="ID de tu restaurante" required>
                <button type="submit">Ver inventario</button>
            </form>
        </div>
        <div class="tarjeta">
            <h3>Pedidos recibidos</h3>
            <p>Consulta y actualiza el estado de los pedidos.</p>
            <form method="get" action="pedidos">
                <input type="number" name="idRestaurante" placeholder="ID de tu restaurante" required>
                <button type="submit">Ver pedidos</button>
            </form>
        </div>
        <div class="tarjeta">
            <h3>Reporte de ventas</h3>
            <p>Total vendido en un rango de fechas.</p>
            <form method="get" action="reporte">
                <input type="number" name="idRestaurante" placeholder="ID de tu restaurante" required>
                <input type="date" name="desde" required>
                <input type="date" name="hasta" required>
                <button type="submit">Generar reporte</button>
            </form>
        </div>
    </div>
</main>
</body>
</html>
