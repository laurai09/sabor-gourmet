---
title: "Evidencia GA8-220501096-AA2-EV02. APK: Desarrollo de módulos móviles según requerimientos del proyecto"
author: "Laura [Apellido]"
date: "Agosto de 2026"
---

# Introducción

El presente documento describe la codificación de los módulos móviles del
proyecto formativo **Sabor Gourmet**, plataforma que conecta a clientes con
emprendimientos gastronómicos del municipio de Guaduas, Cundinamarca. Mientras
que el panel administrativo del proyecto se implementó como una aplicación
web en Java (Servlets/JSP), la presente evidencia corresponde al **cliente
móvil nativo bajo la plataforma Android**, dirigido al usuario final que
consulta restaurantes, revisa el menú, arma su pedido y realiza el
seguimiento del mismo.

El desarrollo se basa en los requerimientos, historias de usuario, diagrama
de clases y modelo de datos ya aprobados en las evidencias
GA8-220501096-AA1-EV01 y AA1-EV02, extendidos ahora hacia un cliente móvil
que consume la información del mismo backend a través de una capa de API
REST (JSON).

\newpage

# Requerimientos del sistema considerados para el módulo móvil

De los requerimientos funcionales ya levantados para Sabor Gourmet, el
cliente móvil cubre los siguientes:

| Código | Requerimiento funcional | Historia de usuario relacionada |
|---|---|---|
| RF-01 | El sistema debe permitir a un cliente autenticarse con correo y contraseña. | HU-01 |
| RF-02 | El sistema debe listar los restaurantes/emprendimientos activos. | HU-02 |
| RF-03 | El sistema debe mostrar el menú (productos) de un restaurante seleccionado. | HU-03 |
| RF-04 | El sistema debe permitir agregar y quitar productos de un carrito de compras. | HU-04, HU-05 |
| RF-05 | El sistema debe permitir confirmar un pedido con dirección de entrega. | HU-06 |
| RF-06 | El sistema debe permitir consultar el estado de un pedido ya realizado. | HU-07 |

Estos requerimientos ya contaban con acta de aprobación como parte del
documento de requerimientos entregado en AA1-EV01.

\newpage

# Herramientas de desarrollo (IDE) y SDK

- **IDE:** Android Studio (Koala/Ladybug o superior), basado en IntelliJ IDEA.
- **Lenguaje:** Java 8.
- **Android SDK:** `compileSdk 34`, `minSdk 24` (Android 7.0), `targetSdk 34`.
- **Sistema de construcción:** Gradle (Android Gradle Plugin 8.4.0).
- **Emulador/dispositivo:** AVD Pixel con Android 13/14, o dispositivo físico
  con depuración USB habilitada.
- **Backend consumido:** el mismo proyecto Java web `sabor-gourmet`
  (Servlets + JSP + MySQL) de las evidencias anteriores, extendido con una
  capa de API REST en formato JSON (ver sección "Configuración de servidor
  y acceso a datos").

# Metodología de desarrollo de software

El proyecto Sabor Gourmet se desarrolla bajo una metodología ágil tipo
**Scrum simplificado**, organizada en sprints cortos por módulo funcional:

1. Sprint 0 — Requerimientos, historias de usuario y diagramas (AA1-EV01).
2. Sprint 1 — Integración de módulos del backend web (AA1-EV02).
3. Sprint 2 — Codificación de los módulos móviles Android (esta evidencia,
   AA2-EV02): autenticación, catálogo de restaurantes, menú, carrito y
   pedidos.

Cada módulo del sprint 2 se desarrolló en una rama `feature/` independiente,
se probó de forma unitaria y luego se integró a la rama `desarrollo` antes
de fusionarse a `main`.

\newpage

# Diagrama de paquetes

El proyecto móvil organiza su código fuente en paquetes con nombres de
fácil entendimiento, agrupados por responsabilidad (capa de presentación,
acceso a datos remoto, reglas de negocio livianas y utilidades):

![Diagrama de paquetes de la app móvil](diagramas/paquetes.png)

- **`ui`**: Activities y Adapters de cada pantalla (login, restaurantes,
  menú, carrito, pedido). Es la capa de presentación.
- **`repositorio`**: implementa el patrón *Repository*, aislando a la capa
  `ui` de los detalles de Retrofit.
- **`red`**: contiene el contrato `ApiService` (Retrofit) y el cliente
  `ApiClient` (Singleton) que habla con el backend real.
- **`modelo`**: entidades de dominio compartidas con el backend
  (Usuario, Restaurante, Producto, Pedido, DetallePedido, EstadoPedido).
- **`util`**: utilidades transversales (sesión del usuario, carrito de
  compras en memoria, constantes).

\newpage

# Diagrama de clases

![Diagrama de clases (simplificado) de la app móvil](diagramas/clases.png)

**Lectura del diagrama:** `Restaurante` agrega múltiples `Producto`
(su menú), y `Pedido` agrega múltiples `DetallePedido`, replicando la misma
relación de composición ya definida en el diagrama de clases del backend
web. La clase `Pedido` encapsula la regla de negocio `recalcularTotal()`,
que suma el subtotal (`getSubtotal()`) de cada `DetallePedido`.

En la capa de red, `ApiClient` (patrón Singleton) crea, mediante Retrofit,
una implementación en tiempo de ejecución de la interfaz `ApiService`
(patrón Proxy). Los repositorios (`RestauranteRepositorio`,
`PedidoRepositorio`) dependen únicamente de `ApiClient`, nunca invocan a
Retrofit directamente desde la capa de presentación.

\newpage

# Diagrama de componentes

![Diagrama de componentes: integración app móvil con el backend](diagramas/componentes.png)

El APK Android se compone de cuatro componentes internos (presentación,
repositorio, red y almacenamiento local), que se comunican por HTTPS/JSON
con la nueva capa de API REST agregada al backend Sabor Gourmet. Esa capa
reutiliza la capa de Service y DAO ya existentes del proyecto web, sin
duplicar lógica de negocio ni acceso a datos.

# Identificación de capas y ubicación de componentes

| Capa | Ubicación (paquete) | Responsabilidad |
|---|---|---|
| Presentación | `ui.*` | Activities, Adapters, layouts XML |
| Repositorio (fachada de datos) | `repositorio` | Orquesta llamadas de red y expone callbacks simples a la UI |
| Acceso a datos remoto | `red` | Retrofit/OkHttp, serialización JSON con Gson |
| Dominio / modelo | `modelo` | Entidades compartidas con el backend |
| Persistencia local | `util.SesionManager` | SharedPreferences (token y datos de sesión) |
| Utilidades / lógica en memoria | `util.CarritoManager` | Reglas del carrito de compras antes de enviar el pedido |

\newpage

# Mapa de navegación de la aplicación

![Mapa de navegación de la app móvil](diagramas/navegacion.png)

El flujo de navegación es lineal y cíclico: **Login → Restaurantes → Menú →
Carrito → Confirmación**, con la posibilidad de volver de Carrito a Menú
para seguir agregando productos, y de Confirmación de vuelta al listado de
restaurantes para iniciar un nuevo pedido.

# Librerías y frameworks utilizados en la capa de presentación

| Librería / framework | Uso |
|---|---|
| AndroidX AppCompat | Compatibilidad de componentes en versiones antiguas de Android |
| Material Components | Botones, campos de texto y tema visual de la app |
| RecyclerView + CardView | Listas de restaurantes, productos y carrito |
| SwipeRefreshLayout | Actualizar el listado de restaurantes deslizando hacia abajo |
| Retrofit 2 + Gson Converter | Consumo de la API REST del backend y mapeo automático JSON ↔ objetos Java |
| OkHttp Logging Interceptor | Depuración de las peticiones/respuestas HTTP durante el desarrollo |
| Glide | Carga y caché de imágenes de restaurantes y productos |
| View Binding | Acceso seguro a las vistas de cada layout, sin `findViewById` |

\newpage

# Codificación de los módulos

A continuación se resumen los módulos codificados. El código fuente
completo, comentado, se entrega en la carpeta `app/src/main/java` del
proyecto adjunto.

## Módulo de autenticación (`ui.login`)

`LoginActivity` valida las credenciales contra el endpoint
`POST /auth/login` del backend a través de `SesionRepositorio`. Si el
login es exitoso, guarda el token recibido con `SesionManager` y navega a
`RestaurantesActivity`.

## Módulo de catálogo de restaurantes (`ui.restaurantes`)

`RestaurantesActivity` obtiene la lista de restaurantes activos mediante
`RestauranteRepositorio.listarRestaurantes()` y la muestra en un
`RecyclerView` a través de `RestauranteAdapter` (patrón Adapter,
componente reutilizable para cualquier lista de restaurantes).

## Módulo de menú (`ui.menu`)

`MenuActivity` recibe el id del restaurante seleccionado, consulta su
menú con `RestauranteRepositorio.obtenerMenu()` y permite agregar
productos al carrito compartido (`CarritoManager`).

## Módulo de carrito y pedido (`ui.carrito`, `ui.pedido`)

`CarritoActivity` muestra el resumen del carrito, calcula el total con
`Pedido.recalcularTotal()` y envía el pedido al backend mediante
`PedidoRepositorio.crearPedido()`. `ConfirmacionPedidoActivity` consulta
el estado final del pedido ya persistido en el servidor.

# Patrones de diseño aplicados

| Patrón | Dónde se aplica | Justificación |
|---|---|---|
| **Singleton** | `ApiClient`, `SesionManager`, `CarritoManager` | Una única instancia compartida evita crear conexiones de red o sesiones duplicadas |
| **Repository** | `RestauranteRepositorio`, `PedidoRepositorio`, `SesionRepositorio` | Aísla la capa de presentación de los detalles de Retrofit/HTTP |
| **Adapter** | `RestauranteAdapter`, `ProductoAdapter`, `CarritoItemAdapter` | Conectan listas de datos con `RecyclerView`, son reutilizables entre pantallas |
| **Proxy** (generado por Retrofit) | `ApiService` | Retrofit genera en tiempo de ejecución la implementación de la interfaz, delegando cada llamada a una petición HTTP real |
| **Callback / Observer simplificado** | `CallbackRepositorio<T>` | Desacopla la respuesta asíncrona de red de la lógica de la Activity que la solicitó |

\newpage

# Pruebas unitarias

Se implementaron pruebas unitarias con JUnit 4 sobre la lógica de negocio
que no depende de componentes de Android (por lo que no requieren
emulador), ubicadas en `app/src/test/java`:

| Clase de prueba | Casos cubiertos |
|---|---|
| `CarritoManagerTest` | Agregar producto, sumar cantidades repetidas, calcular total, quitar producto, vaciar carrito |
| `PedidoTest` | `recalcularTotal()` con varios detalles y con lista vacía |
| `DetallePedidoTest` | Cálculo del subtotal (`precioUnitario * cantidad`) |

Estas pruebas se ejecutan desde Android Studio con clic derecho sobre la
carpeta `test` → **Run Tests**, o desde consola con:

```bash
./gradlew testDebugUnitTest
```

# Configuración de servidor y acceso a datos

La app móvil no accede directamente a la base de datos: consume una capa
de **API REST en formato JSON**, agregada al backend Java web existente,
que reutiliza la capa de Service/DAO ya implementada.

| Endpoint | Método | Descripción |
|---|---|---|
| `/api/auth/login` | POST | Autentica al usuario y devuelve sus datos + token |
| `/api/restaurantes` | GET | Lista los restaurantes activos |
| `/api/restaurantes/{id}/productos` | GET | Menú de un restaurante |
| `/api/pedidos` | POST | Registra un pedido nuevo |
| `/api/pedidos/{id}` | GET | Consulta el estado de un pedido |

**Ambiente de desarrollo:** la app apunta a
`http://10.0.2.2:8080/sabor-gourmet/api/`, dirección especial con la que el
emulador de Android accede al `localhost` de la máquina donde corre
Android Studio y el servidor Tomcat.

**Ambiente de producción:** al generar la compilación `release`, la URL
base cambia a `https://saborgourmet.example.com/api/` (variable
`BASE_URL` definida en `app/build.gradle`), apuntando al servidor donde
quede desplegado el backend.

# Ambientes de desarrollo y pruebas

| Ambiente | Backend | Base de datos | Cliente móvil |
|---|---|---|---|
| Desarrollo | Apache Tomcat local (`localhost:8080`) | MySQL local | Emulador Android (AVD) apuntando a `10.0.2.2` |
| Pruebas | Mismo Tomcat local, datos de prueba | MySQL local, esquema de pruebas | APK de depuración (`debug`) instalado en dispositivo físico en la misma red Wi-Fi, cambiando `BASE_URL` a la IP del computador |
| Producción (opcional) | Servidor remoto desplegado | MySQL remoto | APK firmado (`release`) apuntando a la URL pública |

# Control de versiones (Git)

El código del módulo móvil se agrega al mismo repositorio del proyecto:

**URL del repositorio:** `https://github.com/laurai09/sabor-gourmet`

```bash
git checkout -b feature/app-movil-android
git add SaborGourmetMovil/
git commit -m "feat: modulos moviles Android - login, restaurantes, menu, carrito, pedido"
git push origin feature/app-movil-android
```

Se conserva la misma convención de ramas (`main`, `desarrollo`,
`feature/nombre-modulo`) y de mensajes de commit (`feat:`, `fix:`,
`refactor:`, `test:`, `docs:`) definida en la evidencia AA1-EV01.

\newpage

# Generación del archivo APK

Para obtener el archivo `.apk` a partir del código fuente entregado:

1. Abrir Android Studio → **Open** → seleccionar la carpeta
   `SaborGourmetMovil`.
2. Esperar a que Gradle sincronice las dependencias.
3. Verificar que el backend `sabor-gourmet` esté corriendo en
   `localhost:8080` (o ajustar `BASE_URL` en `app/build.gradle` a la IP
   correspondiente).
4. Ir a **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. El archivo resultante queda en
   `app/build/outputs/apk/debug/app-debug.apk`, listo para instalar en un
   emulador o dispositivo físico, y para adjuntar en la entrega de esta
   evidencia.

# Conclusiones

El módulo móvil de Sabor Gourmet se codificó siguiendo la arquitectura en
capas ya definida para el proyecto, aplicando los patrones Singleton,
Repository, Adapter y Proxy, y conectándose al backend real a través de
una nueva capa de API REST que reutiliza la lógica de negocio existente.
El código quedó organizado en paquetes de fácil comprensión, comentado, y
acompañado de pruebas unitarias para la lógica de carrito y cálculo de
totales, cumpliendo los elementos solicitados en la guía de la evidencia
GA8-220501096-AA2-EV02.
