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

El WAR se desplegó en GlassFish 7.1.1 con JRE 17.0.21. En una base PostgreSQL 16 temporal se probaron inicio, catálogo, login/logout de administrador, alta, modificación y baja lógica. El catálogo mostró cuatro artículos con acentos correctos; la fecha ingresada `2030-01-15` se guardó sin desplazamiento. Los recursos de las pantallas base respondieron sin errores.

Para probar el login local se usó la cuenta seed `admin` / `123456`; es una credencial de demostración y no debe reutilizarse en producción. PostgreSQL de prueba usa la base `tiendasw` y los valores definidos por `AccesoDatos`; el contenedor temporal está disponible en `localhost:5432` mientras continúe esta sesión.

Quedan dos limitaciones heredadas: `llenado.sql` no inserta al cliente porque crea el usuario `opp026` pero referencia `opp`, y el formulario de registro no está enlazado a un bean/outcome funcional; además `Cliente.insertar()` genera SQL con columnas/valores incompatibles. Al crear un artículo nuevo, el sistema usa su clave como nombre de imagen, pero el formulario no permite cargar el archivo, por lo que la imagen dará 404 hasta que se agregue el recurso correspondiente.

Las fuentes Java usan Jakarta EE 10, CDI y `release 17`; `web.xml`, `beans.xml` y los namespaces Facelets también están migrados. No se registró el filtro heredado porque no aparecía mapeado en el descriptor original; la protección de acciones administrativas debe revisarse por separado. No hay suite automatizada todavía; los resultados anteriores son pruebas manuales.
