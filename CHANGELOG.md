# Changelog

Registro incremental de los cambios realizados en la migración y extensión de `proyectoUII`.

## [1.0.0-migracion] - 2026-12-14

### Diagnóstico y análisis
- Se inventariaron dependencias, APIs heredadas, managed beans, descriptores XML, plantillas XHTML y scripts SQL del proyecto de 2012.
- Se documentó el plan incremental y la auditoría de continuación en `docs/diagnostico-migracion.md`.

### Build y runtime
- Se incorporó Maven (`Proyecto/proyectoUII/pom.xml`) compilando desde `src/java` y empaquetando `web` como WAR.
- Se fijó `maven.compiler.release=17`, Jakarta EE Web API 10 (`provided`), PostgreSQL JDBC `42.7.7` y JUnit Jupiter `5.11.4`.
- Se añadió `.gitignore` para excluir artefactos `target/` y `.env.example` como plantilla sin secretos.

### Migración Jakarta EE 10 y CDI 4.0
- Se migraron todas las referencias Java de Faces y Servlet de `javax.*` a `jakarta.*`.
- Se reemplazaron los managed beans JSF por beans CDI (`@Named` con `@RequestScoped`, `@SessionScoped` y `@ViewScoped`) conservando los nombres EL.
- Se actualizaron `web.xml` (Servlet 6.0), `beans.xml` (CDI 4.0), `faces-config.xml` (Jakarta Faces 4.0) y las 16 vistas/plantillas Facelets a namespaces `jakarta.faces.*` y `jakarta.tags.core`.
- Se hicieron serializables los modelos de sesión (`Usuario`, `Cliente`, `Articulo`), heredando `transient AccesoDatos oAD` sin exponer referencias JDBC.

### Seguridad, persistencia y corrección de flujos
- Se externalizó la configuración JDBC en `AccesoDatos` mediante propiedades JVM `tiendasw.jdbc.*` o variables `TIENDASW_JDBC_*`; se eliminaron `finalize()`, wrappers numéricos deprecados y la exposición de credenciales en `toString()`.
- Se reemplazaron las consultas y comandos concatenados por `PreparedStatement` en `Usuario`, `Cliente` y `Articulo`.
- Se registró `FiltroAcceso` en `web.xml` sobre `/faces/articuloEdicion.xhtml` junto con la verificación de rol administrador en `EdicionArticulo.almacena()`.
- Se conectó el formulario de registro (`RegistroCliente`) con validación en servidor e inserción parametrizada, y se añadieron `<h:messages>` y manejo limpio de errores en `LoginJB`, `EdicionArticulo`, `login.xhtml` y `articuloEdicion.xhtml`.
- Se normalizaron `Proyecto/script/creacion.sql` y `Proyecto/script/llenado.sql` a UTF-8 alineando el usuario/cliente seed `opp026`.

### Extensión funcional e imágenes
- Se implementó filtrado por clave, nombre, marca y categoría y paginación de 2 artículos por página en `ConsultaArticulos` y `consultarCatalogo.xhtml`.
- Se añadió `ImagenProductoServlet` (`/producto-imagen/*`), `AlmacenImagenes` y carga JPEG (hasta 5 MB) en `EdicionArticulo` con validación de cabecera/tamaño e imagen de respaldo.

### Pruebas y documentación
- Se añadió la suite JUnit 5 en `Proyecto/proyectoUII/src/test/java/` con 20 pruebas unitarias y 1 prueba de integración PostgreSQL opt-in (`ArticuloRepositoryIntegrationTest`).
- Se actualizaron `README.md`, `CHANGELOG.md`, `docs/informe-migracion.{fodt,pdf}` y `docs/presentacion-migracion.{fodp,pdf,pptx}`.
