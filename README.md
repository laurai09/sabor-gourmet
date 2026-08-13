# Sabor Gourmet — Aplicación Web de Venta de Comidas

Evidencia **GA8-220501096-AA1-EV01** — *Desarrollar software a partir de la
integración de sus módulos y componentes.*

Aplicación web (Java Servlets + JSP + MySQL) que permite a emprendimientos
gastronómicos de Guaduas, Cundinamarca gestionar su catálogo de productos,
inventario, pedidos y reportes de ventas, y a los clientes explorar
restaurantes y realizar pedidos en línea.

## 1. Tecnologías y frameworks por capa

| Capa | Tecnología / Framework | Librerías |
|---|---|---|
| Presentación | Jakarta/Java Servlets 4.0, JSP, JSTL, HTML5, CSS3 | `jakarta.servlet-api`, `jakarta.servlet.jsp.jstl` |
| Seguridad transversal | Servlet Filter (`AuthFiltro`) | API estándar de Servlets |
| Negocio | Java SE 17 (POJOs de servicio) | — |
| Persistencia | JDBC | `mysql-connector-j` |
| Base de datos | MySQL 8.x | — |
| Pruebas unitarias | JUnit 5, Mockito | `junit-jupiter`, `mockito-core` |
| Build / gestión de dependencias | Apache Maven | `pom.xml` |
| Servidor de aplicaciones | Apache Tomcat 9 o 10 | — |

## 2. Estructura del proyecto (paquetes)

```
src/main/java/co/saborgourmet/
├── modelo/       Entidades de dominio (Usuario, Restaurante, Producto, Pedido, DetallePedido)
├── dao/          Interfaces de acceso a datos (patrón DAO)
├── dao/impl/     Implementación JDBC de los DAO (MySQL)
├── service/      Interfaces de negocio + NegocioException
├── service/impl/ Reglas de negocio (validaciones, orquestación)
├── servlet/      Controladores web (patrón MVC)
├── filtro/       AuthFiltro (seguridad transversal)
├── conexion/     ConexionBD (patrón Singleton)
└── util/         PasswordUtil, ValidacionUtil (mecanismos de seguridad)

src/main/webapp/  Vistas JSP, CSS, WEB-INF/web.xml
src/test/java/    Pruebas unitarias (JUnit 5 + Mockito)
db/schema.sql     Script de creación de la base de datos MySQL
docs/diagramas/   Diagramas de clases, paquetes, componentes, capas y navegación
```

## 3. Ambiente de desarrollo

| Herramienta | Versión recomendada |
|---|---|
| JDK | 17 |
| IDE | IntelliJ IDEA / Eclipse IDE for Enterprise Java / VS Code + Extension Pack for Java |
| Servidor de aplicaciones | Apache Tomcat 9.0.x o 10.1.x |
| Gestor de dependencias | Maven 3.9+ |
| Base de datos | MySQL Server 8.x + MySQL Workbench (opcional, administración visual) |
| Control de versiones | Git 2.x + cuenta en GitHub/GitLab |

### 3.1 Configuración paso a paso (ambiente local de desarrollo)

1. Instalar JDK 17, Maven y MySQL Server.
2. Crear la base de datos ejecutando el script `db/schema.sql`:
   ```
   mysql -u root -p < db/schema.sql
   ```
3. Copiar `src/main/resources/db.properties.example` a
   `src/main/resources/db.properties` y ajustar usuario/contraseña reales
   del ambiente local.
4. Importar el proyecto en el IDE como *proyecto Maven existente*.
5. Compilar y generar el `.war`:
   ```
   mvn clean package
   ```
6. Copiar `target/SaborGourmet.war` a la carpeta `webapps` de Tomcat, o
   configurar el despliegue directo desde el IDE (Run on Server).
7. Iniciar Tomcat y acceder a: `http://localhost:8080/SaborGourmet/`

### 3.2 Ambiente de pruebas

- Las pruebas unitarias se ejecutan de forma aislada (con Mockito) y **no
  requieren conexión real a MySQL**, por lo que corren igual en local, en
  un pipeline de integración continua o en cualquier máquina del equipo.
- Ejecutar todas las pruebas:
  ```
  mvn test
  ```
- Se recomienda mantener una base de datos `sabor_gourmet_test` separada
  de la de desarrollo para pruebas de integración manuales end-to-end.

### 3.3 Ambiente de producción (recomendaciones)

- Servidor con Tomcat detrás de un proxy inverso (Nginx/Apache) con
  **HTTPS/TLS** habilitado (las cookies de sesión deben marcarse
  `secure=true` en `web.xml` en este ambiente).
- Usuario de base de datos con privilegios mínimos (ver `schema.sql`:
  `saborgourmet_app` solo tiene `SELECT/INSERT/UPDATE/DELETE`, nunca `root`).
- Variables sensibles (`db.properties`) fuera del control de versiones.
- Copias de seguridad periódicas de la base de datos (`mysqldump`).

## 4. Metodología de desarrollo

El proyecto se desarrolló bajo una metodología **ágil (Scrum adaptado a
proyecto formativo individual)**, dividiendo el trabajo en sprints cortos
alineados a las evidencias del programa de formación:

1. Análisis y levantamiento de requerimientos (historias de usuario).
2. Diseño (diagramas de clases, paquetes, componentes, navegación).
3. Codificación incremental por módulo (autenticación → catálogo →
   carrito/pedidos → panel administrativo).
4. Pruebas unitarias por módulo antes de integrar el siguiente.
5. Integración final de todos los módulos y componentes (esta evidencia).

## 5. Control de versiones (Git)

```bash
# Inicializar el repositorio (una sola vez)
git init
git add .
git commit -m "feat: integración de módulos - autenticación, catálogo, pedidos y panel admin"

# Conectar con un repositorio remoto (GitHub/GitLab)
git remote add origin https://github.com/TU_USUARIO/sabor-gourmet.git
git branch -M main
git push -u origin main
```

Convención de ramas sugerida:
- `main`: versión estable.
- `desarrollo`: integración de nuevas funcionalidades.
- `feature/nombre-modulo`: una rama por módulo (ej. `feature/carrito`).

Convención de mensajes de commit (buenas prácticas):
`feat:`, `fix:`, `refactor:`, `test:`, `docs:` seguidos de una descripción breve.

**Nota:** el archivo `enlace_repositorio.txt` en la raíz del entregable
debe contener la URL pública del repositorio una vez creado.

## 6. Mecanismos de seguridad implementados

- Contraseñas con **hash + salt (SHA-256)**, nunca texto plano (`PasswordUtil`).
- Todas las consultas SQL usan **PreparedStatement** (previene inyección SQL).
- **AuthFiltro**: control de sesión y control de acceso basado en roles (RBAC).
- Prevención de **fijación de sesión** (se invalida la sesión anterior al iniciar sesión).
- Expiración de sesión por inactividad (30 minutos).
- Cookies de sesión `HttpOnly` (mitiga robo de cookie vía XSS).
- Validación de entradas en el servidor (`ValidacionUtil`), no solo en el cliente.
- Escape de HTML al reflejar datos de usuario en las vistas (mitiga XSS).
- Mensajes de error genéricos en login (no se revela si el correo existe).
- Usuario de base de datos con privilegios mínimos (no root).
- Transacciones (`commit`/`rollback`) al registrar pedidos, evitando
  inconsistencias de inventario ante fallos.

## 7. Patrones de diseño aplicados

| Patrón | Dónde se aplica | Propósito |
|---|---|---|
| MVC | Servlet (controlador) / JSP (vista) / Modelo+Service (modelo) | Separar responsabilidades de presentación y negocio |
| DAO | Paquetes `dao` y `dao.impl` | Aislar el acceso a datos de la lógica de negocio |
| Singleton | `ConexionBD` | Única fuente de configuración de conexión a BD |
| Service Layer / Facade | Paquete `service.impl` | Punto único de entrada a las reglas de negocio por módulo |
| Inyección de dependencias (por constructor) | Services reciben sus DAO por constructor | Facilita pruebas unitarias con mocks |

## 8. Pruebas unitarias

Ubicadas en `src/test/java/co/saborgourmet/`, cubren:
- Registro y autenticación de usuarios (`UsuarioServiceImplTest`).
- Reglas de negocio de pedidos: stock, cálculo de totales, restricciones (`PedidoServiceImplTest`).
- Reglas de negocio de catálogo/inventario (`CatalogoServiceImplTest`).
- Mecanismos de seguridad: hashing de contraseñas y validación de entradas (`PasswordUtilTest`, `ValidacionUtilTest`).
- Lógica del modelo de dominio: cálculo de subtotales/total (`PedidoModeloTest`).

Ejecutar con: `mvn test`

## 9. Mapa de navegación (resumen)

```
login.jsp ── (cliente) ──> catalogo.jsp ──> productos.jsp ──> carrito.jsp ──> confirmacion.jsp
   │                              └──> historial.jsp
   └── (admin) ──> panel/inicio.jsp ──> panel/inventario.jsp
                                    ├──> panel/pedidos.jsp
                                    └──> panel/reporte.jsp
```
Ver diagrama completo en `docs/diagramas/mapa_navegacion.png`.
