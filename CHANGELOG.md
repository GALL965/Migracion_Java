# Changelog

Los cambios se registran en orden de implementación. No se han creado commits en esta actividad.

## [Unreleased]

### Diagnóstico
- Se inventariaron las dependencias, APIs, beans, descriptores y vistas de la aplicación de 2012.
- Se documentaron riesgos de JDBC, bibliotecas antiguas, scripts de datos y ausencia de pruebas automatizadas.

### Build y runtime
- Se añadió Maven para compilar las fuentes existentes desde `src/java` y empaquetar el contenido de `web` como WAR.
- Se fijó Java 17 con `maven.compiler.release=17`, Jakarta EE Web API 10 y PostgreSQL JDBC 42.7.7.
- Se añadió `.gitignore` para los artefactos `target/`.
- Se desplegó el WAR en GlassFish 7.1.1 con JRE 17.0.21.

### Migración Jakarta/CDI
- Se migraron las referencias Java de Faces y Servlet de `javax.*` a `jakarta.*`.
- Se reemplazaron los managed beans JSF por beans CDI conservando los nombres EL.
- Se habilitó CDI y se migraron `web.xml` y los namespaces Facelets/Tags.
- Se hizo serializable el estado de sesión y se excluyeron las referencias JDBC de la serialización.

### Comportamiento y seguridad
- Se corrigieron las URLs de imágenes que se resolvían bajo `/faces` y se retiró una referencia CSS a una imagen inexistente.
- Se corrigieron validadores JSF con atributos no admitidos y el formato/zona de conversión de fechas.
- Se conectó el formulario de registro con CDI, validaciones de servidor e inserción parametrizada de usuario y cliente.
- Se añadió confirmación del registro y navegación desde el menú público.
- Se protegieron las acciones de alta, modificación y baja de artículos con una comprobación de administrador en servidor.
- Se añadió búsqueda por clave, nombre, marca y categoría, más paginación de dos artículos por página en el catálogo.
- Se corrigió la clave del cliente seed para alinearla con el usuario `opp026`; se normalizó `llenado.sql` a ISO-8859-1 y se validó la carga completa en PostgreSQL.

### Verificación
- El build Maven compila 15 fuentes con `release 17` y genera el WAR.
- Se probaron en GlassFish 7.1.1/JDK 17 las pantallas, registro/login cliente, login/logout administrador, catálogo, CRUD, permisos y filtro/paginación.
- Se confirmó el login del cliente seed `opp026` / `123456` tras corregir y cargar el seed.
- Las pruebas de datos se hicieron con PostgreSQL 16 temporal y loopback; los registros creados para verificar operaciones se limpiaron al finalizar.

### Pendientes conocidos
- Los artículos nuevos usan la clave como nombre de imagen; no hay carga de imágenes en el formulario.
- El filtro Servlet heredado no estaba registrado originalmente y permanece sin mapear; la escritura se protege desde la acción CDI.
- No hay suite automatizada; la verificación descrita fue manual.
- `AccesoDatos` aún contiene credenciales JDBC en código y APIs obsoletas/deprecadas que requieren una etapa posterior.
