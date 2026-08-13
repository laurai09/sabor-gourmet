<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Iniciar sesión</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet</strong>
    <nav><a href="catalogo">Catálogo</a><a href="registro">Crear cuenta</a></nav>
</header>
<main>
    <div class="tarjeta" style="max-width:400px;margin:40px auto;">
        <h2>Iniciar sesión</h2>

        <% if (request.getAttribute("mensajeError") != null) { %>
            <div class="error"><%= request.getAttribute("mensajeError") %></div>
        <% } %>
        <% if ("sesion".equals(request.getParameter("error"))) { %>
            <div class="error">Debe iniciar sesión para continuar.</div>
        <% } %>
        <% if (request.getAttribute("mensajeExito") != null) { %>
            <div class="exito"><%= request.getAttribute("mensajeExito") %></div>
        <% } %>

        <form method="post" action="login">
            <label>Correo electrónico</label>
            <input type="email" name="correo" required>
            <label>Contraseña</label>
            <input type="password" name="password" required>
            <button type="submit">Ingresar</button>
        </form>
        <p>¿No tienes cuenta? <a href="registro">Regístrate aquí</a></p>
    </div>
</main>
</body>
</html>
