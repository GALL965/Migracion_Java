# Migracion_Java

Aplicación web JSF de catálogo de software (`proyectoUII`, originalmente de 2012 sobre Java 6 / Java EE 6) migrada a **Java 17**, **Jakarta EE 10 (Jakarta Faces 4.0, CDI 4.0, Servlet 6.0)** y **GlassFish 7.1.1**, con extensión de búsqueda y paginación en el catálogo, carga de imágenes JPEG, seguridad reforzada con `PreparedStatement` y suite de pruebas JUnit 5.

## Requisitos

- **JDK 17** (compilación declarada con `maven.compiler.release=17`).
- **Maven 3.6.3** o posterior (verificado con Maven 3.9.12).
- **Eclipse GlassFish 7.1.1** ejecutándose sobre Java 17 (GlassFish 8 requiere JDK 21).
- **PostgreSQL** (verificado en sesión previa contra PostgreSQL 16).

## Construcción Java 17 y pruebas

Desde la raíz del repositorio:

```sh
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 PATH=/usr/lib/jvm/java-17-openjdk-amd64/bin:$PATH mvn -f Proyecto/proyectoUII/pom.xml clean verify
```

- Compila `17` archivos fuente Java principales con `release 17` y `9` archivos de prueba.
- Ejecuta **20 pruebas unitarias JUnit 5** (`AccesoDatosTest`, `AlmacenImagenesTest`, `ArticuloTest`, `ImagenProductoServletTest`, `FiltroAccesoTest`, `ConsultaArticulosTest`, `IdentificadoAndRegistroTest` y `ValidadoresTest`).
- Incluye **1 prueba de integración PostgreSQL** (`ArticuloRepositoryIntegrationTest`, `21` pruebas en total), que se omite automáticamente si no se definen `TIENDASW_TEST_DB_URL`, `TIENDASW_TEST_DB_USER` y `TIENDASW_TEST_DB_PASSWORD`.
- Genera el WAR en `Proyecto/proyectoUII/target/proyectoUII-1.0-SNAPSHOT.war` (sin empaquetar implementaciones duplicadas de Jakarta Faces/Tags).

Para ejecutar también la prueba de integración contra una base PostgreSQL preparada:

```sh
TIENDASW_TEST_DB_URL='jdbc:postgresql://localhost:5432/tiendasw' \
TIENDASW_TEST_DB_USER='usrtiendasw' \
TIENDASW_TEST_DB_PASSWORD='tu-password' \
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 \
PATH=/usr/lib/jvm/java-17-openjdk-amd64/bin:$PATH \
mvn -f Proyecto/proyectoUII/pom.xml clean verify
```

## Preparación de base de datos

Crear la base `tiendasw` con codificación UTF-8 y cargar el esquema y datos semilla:

```sh
createdb -E UTF8 tiendasw
psql -d tiendasw -f Proyecto/script/creacion.sql
psql -d tiendasw -f Proyecto/script/llenado.sql
```

Para instalaciones nuevas se recomienda UTF-8 (`Proyecto/script/creacion.sql` y `Proyecto/script/llenado.sql`). Las bases existentes `LATIN1` requieren un plan de conversión explícito antes de cambiar su encoding.

## Despliegue en GlassFish 7.1.1

Configurar las variables de entorno (o propiedades JVM equivalentes `-Dtiendasw.jdbc.url`, `-Dtiendasw.jdbc.user`, `-Dtiendasw.jdbc.password`, `-Dtiendasw.images.dir`) antes de iniciar el dominio:

```sh
export TIENDASW_JDBC_URL='jdbc:postgresql://localhost:5432/tiendasw'
export TIENDASW_JDBC_USER='usrtiendasw'
export TIENDASW_JDBC_PASSWORD='secreto-local'
export TIENDASW_IMAGES_DIR='/var/lib/tiendasw/images'
asadmin start-domain domain1
asadmin deploy Proyecto/proyectoUII/target/proyectoUII-1.0-SNAPSHOT.war
```

El proceso del dominio debe heredar esas variables; al modificar una configuración existente, detener y volver a iniciar GlassFish desde el entorno configurado. `.env.example` contiene únicamente placeholders de ejemplo.

La URL base depende del contexto del WAR y del puerto HTTP del dominio, por ejemplo: `http://localhost:8080/proyectoUII-1.0-SNAPSHOT/` (o `:9080` según la configuración del dominio).

## Credenciales seed de demostración

- **Administrador:** `admin` / `123456`
- **Cliente:** `opp026` / `123456`

Estas credenciales son únicamente para demostración/pruebas y deben cambiarse antes de cualquier despliegue productivo.

## Estado de verificación

- **Verificado en este entorno:** compilación completa con JDK 17 (`release 17`), empaquetado del WAR sin dependencias Jakarta duplicadas y ejecución en verde de las 20 pruebas unitarias JUnit 5 (con la prueba de integración PostgreSQL omitida cuando no hay base configurada).
- **Verificado en sesión previa sobre GlassFish 7.1.1 (JRE 17.0.21) y PostgreSQL 16 temporal:** despliegue del WAR, catálogo público con cuatro artículos y acentos UTF-8, búsqueda (`AutoCAD`) y paginación de 2 artículos por página, login/logout de administrador y cliente, registro de cliente con validación en servidor, operaciones CRUD administrativas con conservación de fecha (`2030-01-15`), carga/respaldo de imágenes por `/producto-imagen/{clave}.jpg` y bloqueo HTTP 403 en acceso directo de cliente a `/faces/articuloEdicion.xhtml`.

## Entregables

- [Diagnóstico y plan de migración](docs/diagnostico-migracion.md)
- [Registro de cambios (Changelog)](CHANGELOG.md)
- [Informe de migración (PDF)](docs/informe-migracion.pdf) y [fuente editable](docs/informe-migracion.fodt)
- [Presentación (PPTX)](docs/presentacion-migracion.pptx), [Presentación (PDF)](docs/presentacion-migracion.pdf) y [fuente editable](docs/presentacion-migracion.fodp)
