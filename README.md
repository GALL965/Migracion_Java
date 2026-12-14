# Migracion_Java

## Construcción Java 17

Requisitos para esta etapa: JDK 17 y Maven 3.6.3 o posterior.

Desde la raíz del repositorio, ejecutar:

```sh
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 PATH=/usr/lib/jvm/java-17-openjdk-amd64/bin:$PATH mvn -f Proyecto/proyectoUII/pom.xml clean package
```

El WAR se genera en `Proyecto/proyectoUII/target/proyectoUII-1.0-SNAPSHOT.war`.

## Despliegue

Usar GlassFish 7.1.1 con Java 17. Desde la instalación de GlassFish, iniciar el dominio y desplegar el WAR:

```sh
asadmin start-domain domain1
asadmin deploy /ruta/al/proyectoUII-1.0-SNAPSHOT.war
```

La URL base depende del nombre/contexto del WAR y del puerto HTTP configurado en el dominio. Para las pruebas locales de esta migración, la URL fue `http://localhost:9080/proyectoUII-1.0-SNAPSHOT/`.

## Estado de verificación

El WAR se desplegó en GlassFish 7.1.1 con JRE 17.0.21. En una base PostgreSQL 16 temporal se probaron el catálogo, login/logout, registro e inicio de sesión de cliente, operaciones CRUD administrativas y restricciones de acceso. El catálogo mostró cuatro artículos con acentos correctos; la fecha ingresada `2030-01-15` se guardó sin desplazamiento. Los recursos de las pantallas base respondieron sin errores.

Credenciales seed de demostración: administrador `admin` / `123456` y cliente `opp026` / `123456`. Ambas se probaron localmente y no deben reutilizarse en producción. PostgreSQL de prueba usa la base `tiendasw` y los valores definidos por `AccesoDatos`; el contenedor temporal está disponible en `localhost:5432` mientras continúe esta sesión.

El registro cliente ya está enlazado a CDI, valida los datos en servidor e inserta usuario y perfil en una transacción con SQL parametrizado. Se corrigió `llenado.sql` para que el perfil de cliente use `opp026`, la misma clave creada en `usuario`; la carga completa se validó en una base LATIN1 limpia. Al crear un artículo nuevo, el sistema usa su clave como nombre de imagen, pero el formulario no permite cargar el archivo, por lo que la imagen dará 404 hasta que se agregue el recurso correspondiente.

Las escrituras de alta, modificación y baja de artículos comprueban en servidor que la sesión corresponde a un administrador; clientes pueden consultar el catálogo, pero no ven acciones administrativas y la pantalla directa muestra sección restringida. El filtro servlet heredado sigue sin registrarse porque no estaba mapeado originalmente. No hay suite automatizada todavía; los resultados anteriores son pruebas manuales.

El catálogo incluye búsqueda por clave, nombre, marca y categoría, más paginación de dos artículos por página. Se verificaron en navegador las dos páginas del catálogo, el filtro `AutoCAD` y la limpieza del filtro.

## Entregables

- [Changelog](CHANGELOG.md)
- [Informe de migración (PDF)](docs/informe-migracion.pdf)
- [Fuente editable del informe](docs/informe-migracion.fodt)
- [Presentación (PPTX)](docs/presentacion-migracion.pptx)
- [Presentación (PDF)](docs/presentacion-migracion.pdf)
- [Fuente editable de diapositivas](docs/presentacion-migracion.fodp)

La presentación contiene siete diapositivas: línea base, migración, flujos y controles, extensión, verificación y pendientes.
