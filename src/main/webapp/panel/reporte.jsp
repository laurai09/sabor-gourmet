<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Reporte de ventas</title>
    <link rel="stylesheet" href="../css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet — Reporte de ventas</strong>
    <nav><a href="inicio.jsp">Panel</a><a href="../logout">Salir</a></nav>
</header>
<main>
    <div class="tarjeta">
        <h2>Total vendido en el rango seleccionado</h2>
        <h1>$<%= request.getAttribute("totalVentas") %></h1>
    </div>
</main>
</body>
</html>
