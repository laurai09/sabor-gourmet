<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Sabor Gourmet - Crear cuenta</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>
<header>
    <strong>Sabor Gourmet</strong>
    <nav><a href="catalogo">Catálogo</a><a href="login">Iniciar sesión</a></nav>
</header>
<main>
    <div class="tarjeta" style="max-width:420px;margin:40px auto;">
        <h2>Crear cuenta</h2>

        <% if (request.getAttribute("mensajeError") != null) { %>
            <div class="error"><%= request.getAttribute("mensajeError") %></div>
        <% } %>

        <form method="post" action="registro">
            <label>Nombre completo</label>
            <input type="text" name="nombre" required>
            <label>Correo electrónico</label>
            <input type="email" name="correo" required>
            <label>Contraseña (mínimo 6 caracteres)</label>
            <input type="password" name="password" minlength="6" required>
            <label>Tipo de cuenta</label>
            <select name="tipoCuenta">
                <option value="CLIENTE">Cliente (quiero pedir comida)</option>
                <option value="ADMIN">Emprendimiento (quiero vender)</option>
            </select>
            <button type="submit">Registrarme</button>
        </form>
    </div>
</main>
</body>
</html>
