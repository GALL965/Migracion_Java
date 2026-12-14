# Migracion_Java

## Construcción Java 17

Requisitos para esta etapa: JDK 17 y Maven 3.6.3 o posterior.

Desde la raíz del repositorio, ejecutar:

```sh
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 PATH=/usr/lib/jvm/java-17-openjdk-amd64/bin:$PATH mvn -f Proyecto/proyectoUII/pom.xml clean package
```

El WAR se genera en `Proyecto/proyectoUII/target/proyectoUII-1.0-SNAPSHOT.war`.

Las fuentes Java usan Jakarta EE 10, CDI y `release 17`; `web.xml`, `beans.xml` y los namespaces Facelets también están migrados. El WAR aún no se ha desplegado ni probado en GlassFish. No se ha registrado el filtro heredado porque no aparecía mapeado en el descriptor original; su intención debe aclararse al probar los permisos.
