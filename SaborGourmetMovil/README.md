# Sabor Gourmet Móvil (Android)

Cliente móvil nativo de la plataforma Sabor Gourmet, evidencia
**GA8-220501096-AA2-EV02**. Permite a un cliente iniciar sesión, ver los
restaurantes disponibles, consultar su menú, armar un carrito y confirmar
un pedido contra el backend real del proyecto (`sabor-gourmet`).

## Requisitos

- Android Studio (Koala/Ladybug o superior)
- JDK 17 (el que trae incluido Android Studio es suficiente)
- El backend `sabor-gourmet` corriendo (Tomcat + MySQL) — ver más abajo
  cómo agregarle la capa de API REST que este cliente consume.

## Cómo abrir el proyecto

1. Abrir Android Studio → **Open** → seleccionar esta carpeta
   (`SaborGourmetMovil`).
2. Esperar a que Gradle descargue las dependencias (Retrofit, Glide,
   Material Components, etc.). Necesita conexión a internet la primera vez.
3. Conectar un emulador (AVD) o un dispositivo físico con depuración USB.
4. Presionar ▶ **Run**.

## Conectar con el backend real

El backend `sabor-gourmet` (Java web, Servlets/JSP/MySQL) no expone JSON
por defecto. Para que esta app pueda consumirlo, hay que agregarle la
carpeta `backend-api-rest/` de este paquete al proyecto web:

1. Copia las clases de `backend-api-rest/com/saborgourmet/api/` dentro de
   `src/main/java/com/saborgourmet/api/` en el proyecto `sabor-gourmet`.
2. Agrega la dependencia de Gson al `pom.xml` del backend:
   ```xml
   <dependency>
       <groupId>com.google.code.gson</groupId>
       <artifactId>gson</artifactId>
       <version>2.10.1</version>
   </dependency>
   ```
3. Ajusta los nombres de los métodos de `RestauranteService`,
   `PedidoService` y `AutenticacionService` que se invocan en los
   Servlets (`listarActivos`, `listarProductos`, `registrarPedido`,
   `consultarPorId`, `autenticar`) para que coincidan exactamente con los
   nombres que ya tienes en tu proyecto — ahí sí pueden variar un poco de
   nombre según cómo los llamaste.
4. Reconstruye y despliega el `.war` en Tomcat como siempre.
5. Verifica en el navegador que `http://localhost:8080/sabor-gourmet/api/restaurantes`
   devuelva JSON.

Con eso, la app Android (apuntando por defecto a
`http://10.0.2.2:8080/sabor-gourmet/api/` en el emulador) ya puede
autenticarse, listar restaurantes, mostrar el menú y crear pedidos reales.

Si vas a probar en un **celular físico** en vez del emulador, cambia
`BASE_URL` en `app/build.gradle` por la IP de tu computador en la red
Wi-Fi, por ejemplo `http://192.168.1.10:8080/sabor-gourmet/api/`.

## Generar el archivo APK

**Build → Build Bundle(s) / APK(s) → Build APK(s)**

El archivo queda en `app/build/outputs/apk/debug/app-debug.apk`. Ese es
el archivo `.apk` que debes adjuntar en la entrega de la evidencia.

## Ejecutar las pruebas unitarias

```bash
./gradlew testDebugUnitTest
```

o desde Android Studio: clic derecho sobre `app/src/test` → **Run Tests**.

## Estructura del proyecto

```
SaborGourmetMovil/
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/
│       │   ├── java/com/saborgourmet/movil/
│       │   │   ├── modelo/        (entidades: Usuario, Restaurante, Producto, Pedido...)
│       │   │   ├── red/           (Retrofit: ApiService, ApiClient)
│       │   │   ├── repositorio/   (patrón Repository)
│       │   │   ├── ui/            (Activities y Adapters por módulo)
│       │   │   └── util/          (SesionManager, CarritoManager, Constantes)
│       │   ├── res/               (layouts, strings, colores, tema)
│       │   └── AndroidManifest.xml
│       └── test/                  (pruebas unitarias JUnit)
├── backend-api-rest/              (Servlets JSON para agregar al backend existente)
└── docs/
    ├── evidencia_GA8-220501096-AA2-EV02.docx
    ├── evidencia_GA8-220501096-AA2-EV02.pdf
    └── diagramas/ (paquetes, clases, componentes, mapa de navegación)
```

## Enlace del repositorio

Repositorio del proyecto Sabor Gourmet:
https://github.com/laurai09/sabor-gourmet

(Sube esta carpeta `SaborGourmetMovil/` dentro del mismo repositorio, en
una rama `feature/app-movil-android`, tal como se documenta en la sección
"Control de versiones" del PDF de la evidencia.)
