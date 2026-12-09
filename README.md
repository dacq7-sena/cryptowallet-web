# CryptoWallet Educativa – Módulo web (Servlets y JSP)

Evidencia **GA7-220501096-AA2-EV02. Módulos de software codificados y probados**
Aprendiz: Diego Alejandro Correa Quiroz · Ficha 3336218 · Tecnólogo en Análisis y Desarrollo de Software (SENA)

Versión web del módulo de gestión de CryptoWallet Educativa, la plataforma para aprender a invertir en criptomonedas con saldo simulado. Administra los **usuarios** y el **catálogo de criptomonedas** con formularios HTML que se envían a **servlets**, páginas **JSP** para la presentación y **JDBC** para la base de datos MySQL del proyecto.

Reutiliza las capas de modelo y acceso a datos (DAO) de la evidencia anterior (GA7-AA2-EV01, repositorio `cryptowallet-jdbc`) y les agrega la capa web, siguiendo el patrón MVC del plan de trabajo:

| Capa | Componentes |
|---|---|
| Modelo | `Usuario`, `Criptomoneda` (tablas `usuario` y `criptomoneda`) |
| Acceso a datos | `UsuarioDao`, `CriptomonedaDao` y sus implementaciones JDBC |
| Controlador | `UsuarioServlet` (`/usuarios`), `CriptomonedaServlet` (`/criptomonedas`) |
| Vista | Páginas JSP en `WEB-INF/vistas` y fragmentos comunes en `WEB-INF/fragmentos` |

## Formularios HTML con servlets

| Formulario (JSP) | Método | Servlet | Acción |
|---|---|---|---|
| Buscar usuario por correo (`usuarios/lista.jsp`) | GET | `UsuarioServlet.doGet` | Consulta: `/usuarios?correo=...` |
| Registrar usuario (`usuarios/formulario.jsp`) | POST | `UsuarioServlet.doPost` | `accion=crear` |
| Editar usuario (`usuarios/formulario.jsp`) | POST | `UsuarioServlet.doPost` | `accion=actualizar` |
| Eliminar usuario (`usuarios/lista.jsp`) | POST | `UsuarioServlet.doPost` | `accion=eliminar` |
| Buscar criptomoneda por símbolo (`criptomonedas/lista.jsp`) | GET | `CriptomonedaServlet.doGet` | Consulta: `/criptomonedas?simbolo=BTC` |
| Agregar / editar / eliminar criptomoneda | POST | `CriptomonedaServlet.doPost` | `accion=crear`, `actualizar`, `eliminar` |

### Uso de GET y POST

- **GET** se usa para lo que solo consulta: listar, buscar y abrir los formularios (`?accion=nuevo`, `?accion=editar&id=7`). Los parámetros viajan en la URL, así que una búsqueda se puede guardar o compartir.
- **POST** se usa para lo que cambia datos: crear, actualizar y eliminar. Los parámetros viajan en el cuerpo de la petición y no quedan en la URL ni en el historial (por ejemplo, la contraseña).
- Después de un POST exitoso el servlet redirige con GET (patrón **Post/Redirect/Get**) y muestra el mensaje una sola vez. Así, si el usuario recarga la página, el formulario no se envía de nuevo.
- Si hay un error de validación, el servlet vuelve a mostrar el formulario con el mensaje y los datos que el usuario ya había escrito.

## Elementos de JSP utilizados

| Elemento | Dónde se usa |
|---|---|
| Directiva `page` | Todas las páginas: `<%@ page contentType="text/html;charset=UTF-8" %>`; `isErrorPage="true"` en `error.jsp` |
| Directiva `taglib` | JSTL core (`c:`), formato (`fmt:`) y funciones (`fn:`) |
| Directiva `include` | Encabezado y pie comunes: `<%@ include file="/WEB-INF/fragmentos/encabezado.jspf" %>` |
| Acción `<jsp:include>` | Mensajes de éxito y error: `<jsp:include page="/WEB-INF/fragmentos/mensajes.jsp"/>` |
| Expresión `<%= %>` | Año actual en el pie de página |
| Comentarios JSP `<%-- --%>` | Documentación dentro de las páginas (no se envían al navegador) |
| Lenguaje de expresiones (EL) | `${usuario.nombre}`, `${esEdicion ? 'actualizar' : 'crear'}`, `${pageContext.request.contextPath}` |
| Objetos implícitos | `pageContext`, `sessionScope`, `requestScope` |
| JSTL core | `c:forEach` (tablas), `c:if`, `c:choose`, `c:out`, `c:url` con `c:param`, `c:set`, `c:remove` |
| JSTL fmt y fn | `fmt:formatNumber` (moneda en formato colombiano), `fn:escapeXml`, `fn:length` |

Los datos que escribe el usuario se muestran con `c:out` o `fn:escapeXml`, que escapan el HTML y evitan ataques XSS. En la base de datos se usa `PreparedStatement`, que evita la inyección SQL.

## Pruebas realizadas

Se probó el módulo desplegado en Tomcat 10.1 con la base de datos del proyecto, recorriendo los formularios en el navegador. Las capturas están en `docs/capturas/`.

| # | Caso | Resultado esperado | Resultado |
|---|---|---|---|
| 1 | Abrir la lista de usuarios | Muestra los 3 usuarios de prueba | Correcto |
| 2 | Registrar usuario con datos válidos (POST) | Se crea el usuario y su portafolio; redirige a la lista con mensaje | Correcto |
| 3 | Recargar la página después de registrar | No se reenvía el formulario ni se repite el mensaje | Correcto |
| 4 | Registrar con un correo que ya existe | Mensaje de error y el formulario conserva los datos | Correcto |
| 5 | Buscar usuario por correo (GET) | La URL queda `/usuarios?correo=...` y muestra solo ese usuario | Correcto |
| 6 | Editar nombre y saldo de un usuario (POST) | Se actualizan los datos y el saldo se muestra como 9.500,50 | Correcto |
| 7 | Guardar un saldo negativo | Mensaje "El saldo no puede ser negativo." | Correcto |
| 8 | Eliminar un usuario (POST con confirmación) | Se elimina con su portafolio | Correcto |
| 9 | Agregar criptomoneda con símbolo en minúsculas | Se guarda como DOGE | Correcto |
| 10 | Buscar criptomoneda por símbolo (GET) | `/criptomonedas?simbolo=btc` muestra Bitcoin | Correcto |
| 11 | Editar el precio de una criptomoneda | El precio pasa de 0,41 a 0,39 | Correcto |
| 12 | Eliminar Bitcoin, que está en portafolios | Se bloquea con un mensaje claro | Correcto |
| 13 | Abrir una dirección que no existe | Página de error 404 propia | Correcto |

## Estructura

```
cryptowallet-web/
├── pom.xml                              Proyecto Maven (WAR, Jakarta EE 10, Java 17)
├── sql/                                 Scripts de la base de datos
├── docs/capturas/                       Capturas de las pruebas
└── src/main/
    ├── java/co/edu/sena/cryptowallet/
    │   ├── config/ConexionBD.java       Conexión JDBC
    │   ├── modelo/                      Usuario, Criptomoneda
    │   ├── dao/ y dao/jdbc/             CRUD con JDBC
    │   ├── excepcion/, util/            Errores, validaciones y cifrado de contraseñas
    │   └── web/                         UsuarioServlet, CriptomonedaServlet, UtilidadesWeb
    ├── resources/db.properties          Datos de conexión
    └── webapp/
        ├── index.jsp                    Página de inicio
        ├── css/estilos.css
        └── WEB-INF/
            ├── web.xml                  UTF-8, configuración JSP y páginas de error
            ├── fragmentos/              encabezado.jspf, pie.jspf, mensajes.jsp
            └── vistas/                  usuarios/, criptomonedas/, error.jsp
```

## Estándar de codificación

Igual que en el módulo anterior: Google Java Style Guide y convenciones de Oracle. Paquetes en minúsculas (`co.edu.sena.cryptowallet.web`), clases en PascalCase (`UsuarioServlet`), métodos y variables en camelCase (`mostrarFormulario`, `correoBuscado`), constantes en mayúsculas (`VISTA_FORMULARIO`), sangría de 2 espacios y líneas de máximo 100 caracteres (`.editorconfig`).

## Requisitos y ejecución

Requisitos: JDK 17+, Maven 3.8+ y MySQL 8.

1. Crear la base de datos con los scripts de `sql/`, en orden (01, 02 y 03).
2. Escribir el usuario y la contraseña de MySQL en `src/main/resources/db.properties`.
3. Ejecutar con el servidor de desarrollo Jetty:

   ```bash
   mvn jetty:run
   ```

   y abrir http://localhost:8080

   O generar el WAR con `mvn package` y copiar `target/cryptowallet-web.war` a la carpeta `webapps` de Tomcat 10.1.

## Control de versiones

El proyecto se versiona con Git y se publica en GitHub, con mensajes de commit en formato Conventional Commits.
