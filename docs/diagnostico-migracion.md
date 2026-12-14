# Diagnóstico inicial y plan de migración

**Proyecto:** `proyectoUII`  
**Base revisada:** fuentes y configuración del proyecto extraído, PDF de Proyecto 2 (2012), historial Git hasta el commit `b06e53a` y cambios locales sin confirmar dejados por Copilot  
**Alcance:** diagnóstico previo de la línea base 2012 y auditoría de continuación del trabajo realizado en este repositorio

## 1. Comportamiento que debe preservarse

El PDF describe una aplicación de catálogo con inicio de sesión, consulta pública de productos y operaciones de alta, modificación y baja lógica del producto principal restringidas al administrador autenticado. También se deben conservar las plantillas JSF, el registro y las validaciones de usuario. La versión migrada debe mantener estos flujos antes de incorporar una función nueva.

## 2. Estado heredado (2012) y avance ya realizado en el repositorio

En la línea base de 2012, el proyecto era una aplicación web JSF de NetBeans/Ant sin `pom.xml`, dependiente de bibliotecas locales; declaraba Java 6 (`javac.source=1.6`, `javac.target=1.6`) y Java EE Web 1.6 sobre Tomcat. Hasta el commit `b06e53a` y los cambios locales posteriores sin confirmar, ya se realizaron las siguientes tareas:

| Área | Evidencia observada en el repositorio | Estado actual |
|---|---|---|
| Build y Java 17 | `Proyecto/proyectoUII/pom.xml` usa `maven.compiler.release=17`, Jakarta EE Web API 10 (`provided`), PostgreSQL JDBC `42.7.7` y `junit-jupiter` `5.11.4` | Compila 16 fuentes principales y 3 de prueba con JDK 17 y genera el WAR (`mvn clean verify` exitoso) |
| Namespaces Jakarta | Fuentes Java migradas de `javax.faces.*` y `javax.servlet.*` a `jakarta.*`; solo permanece `javax.imageio.ImageIO` (API estándar JDK) en `EdicionArticulo` | Migrado |
| Beans CDI | `LoginJB`, `Identificado`, `EdicionArticulo`, `ConsultaArticulos` y `RegistroCliente` usan `@Named` y ámbitos CDI (`@RequestScoped`, `@SessionScoped`, `@ViewScoped`) | Migrado (sin confirmar el ajuste de `LoginJB`) |
| Descriptores | `web.xml` actualizado a Servlet 6.0 con `FacesServlet` en `/faces/*` y filtro `FiltroAcceso` mapeado a `/faces/articuloEdicion.xhtml`; `beans.xml` en CDI 4.0 | Migrado (`web.xml` sin confirmar; falta confirmar si se incluirá `faces-config.xml` explícito) |
| Facelets | Las vistas y plantillas en `web/` declaran `jakarta.faces.*` y `jakarta.tags.core`; rutas de imágenes actualizadas a `/producto-imagen/...` | Migrado (cambios en catálogo y edición sin confirmar) |
| Persistencia y seguridad JDBC | En cambios sin confirmar: `AccesoDatos` externaliza credenciales con `tiendasw.jdbc.*` / `TIENDASW_JDBC_*` (más `.env.example`), elimina `finalize()` y oculta secretos en `toString()`; `Usuario`, `Cliente` y `Articulo` usan `PreparedStatement` | Implementado en árbol de trabajo, pendiente de revisión y commit |
| Extensión funcional | `ConsultaArticulos` y `consultarCatalogo.xhtml` incorporan búsqueda por clave/nombre/marca/categoría y paginación de 2 artículos por página | Implementado y en commit `cca8fce` (ajuste de imagen sin confirmar) |
| Gestión de imágenes | En cambios sin confirmar: `ImagenProductoServlet` (`/producto-imagen/*`) con directorio configurable y respaldo; `EdicionArticulo` y `articuloEdicion.xhtml` aceptan carga JPEG de hasta 5 MB | Implementado en árbol de trabajo, pendiente de corrección de manejo de errores y commit |
| Scripts SQL | En cambios sin confirmar: `creacion.sql` apunta a `UTF8` y `llenado.sql` se normalizó a UTF-8 con `opp026` alineado | Modificado sin confirmar |
| Pruebas automatizadas | `src/test/java/modelo/` contiene `AccesoDatosTest` (2 pruebas), `ArticuloTest` (4 pruebas) y `ArticuloRepositoryIntegrationTest` (1 prueba opt-in para PostgreSQL) | 6 pruebas unitarias pasan, 1 de integración omitida sin variables `TIENDASW_TEST_DB_*`; falta ampliar cobertura unitaria |

## 3. Auditoría de continuación: hallazgos pendientes donde quedó Copilot

Al inspeccionar a profundidad el repositorio tras la interrupción de Copilot, se detectaron los siguientes puntos abiertos antes de dar el proyecto por terminado:

1. **Cambios sin confirmar en Git:** hay 17 archivos modificados y 3 elementos sin seguimiento (`.env.example`, `ImagenProductoServlet.java` y `Proyecto/proyectoUII/src/test/`) fuera del historial de commits; falta revisarlos y consolidarlos en commits incrementales.
2. **Defectos e inconsistencias puntuales en código sin confirmar:**
   - `Cliente.java` declara `AccesoDatos oAD = null;` sin `transient`, ocultando el campo `transient` heredado de `Usuario`.
   - `EdicionArticulo.almacena()` retorna `"error"` ante excepciones (por ejemplo, imagen no JPEG o mayor a 5 MB) y `"failure"` si no hay filas afectadas, y `LoginJB.login()` retorna `"failure"` / `"error"`; sin embargo, no existen vistas `error.xhtml` ni `failure.xhtml` ni reglas de navegación en `faces-config.xml`, y `articuloEdicion.xhtml` y `login.xhtml` no muestran `<h:messages>` para informar al usuario.
   - `EdicionArticulo.java` conserva un campo comentado (`//private String sDescOpe = "";`).
   - `AccesoDatos.java` mantiene `Class.forName("org.postgresql.Driver")` y los validadores almacenan un atributo de instancia `error`.
   - No existe `faces-config.xml` (requerido revisar explícitamente frente a la consigna de la Fase 2).
3. **Cobertura limitada de pruebas automatizadas:** no existen pruebas unitarias para `ConsultaArticulos` (filtrado y paginación), `RegistroCliente` (validaciones de servidor), `Identificado`, `FiltroAcceso`, `ImagenProductoServlet` ni los validadores JSF.
4. **Entregables documentales desactualizados respecto al código sin confirmar:**
   - `CHANGELOG.md` aún indica `"No se han creado commits en esta actividad."` y refiere `15` fuentes en lugar de `16`.
   - `docs/informe-migracion.fodt` / `.pdf` y `docs/presentacion-migracion.fodp` / `.pdf` / `.pptx` siguen describiendo como pendientes tareas que ya están implementadas en el árbol de trabajo (credenciales JDBC fijas en `AccesoDatos`, `finalize()`, ausencia de pruebas automatizadas, ausencia de carga de imágenes y filtro sin registrar).
5. **Verificación de runtime:** en el entorno actual se verificó la compilación Maven con JDK 17 (`release 17`), el empaquetado del WAR y las 6 pruebas unitarias; GlassFish y PostgreSQL no se encuentran activos en este host (el demonio Docker no está en ejecución), por lo que la prueba de integración y el despliegue se validan de forma condicionada o se documentan según evidencia verificable.

## 4. Plan de continuación en 6 partes incrementales (completado)

1. **Parte 1 — Auditoría técnica y diagnóstico de continuación (completada):** inventario del estado heredado de Copilot, compilación/WAR base y brechas detectadas.
2. **Parte 2 — Corrección de defectos y cierre de código (completada):** se retiró la sombra no `transient` de `Cliente.oAD`, se añadieron `AlmacenImagenes`, `WEB-INF/faces-config.xml` (Jakarta Faces 4.0), `<h:messages>` y manejo limpio de errores y estado en `EdicionArticulo`, `LoginJB`, `articuloEdicion.xhtml` y `login.xhtml`, y se limpiaron los validadores y el código comentado residual.
3. **Parte 3 — Ampliación de pruebas automatizadas y verificación de build (completada):** se amplió la suite JUnit 5 a 20 pruebas unitarias en verde más 1 prueba de integración PostgreSQL opt-in (`mvn clean verify` exitoso con JDK 17).
4. **Parte 4 — Consolidación de commits incrementales en Git (completada):** se registraron commits incrementales por área (JDBC/SQL, seguridad/servlets/JSF y suite de pruebas).
5. **Parte 5 — Actualización de `README.md` y `CHANGELOG.md` (completada):** documentación alineada con el conteo real de fuentes/pruebas y pasos de ejecución.
6. **Parte 6 — Actualización y regeneración de informe PDF y presentación (completada):** actualización de `docs/informe-migracion.{fodt,pdf}` y `docs/presentacion-migracion.{fodp,pdf,pptx}`.

## 5. Criterios de salida

- La compilación con `maven.compiler.release=17` termina sin errores y genera el WAR en `Proyecto/proyectoUII/target/`.
- Todas las pruebas unitarias pasan tras el último cambio sin aserciones omitidas ni relajadas, y el código nuevo o modificado no contiene comentarios agregados.
- El historial Git contiene commits incrementales limpios y sin archivos temporales o cambios pendientes.
- `README.md`, `CHANGELOG.md`, `docs/informe-migracion.pdf` y `docs/presentacion-migracion.{pptx,pdf}` reflejan exactamente el estado verificado del proyecto.
