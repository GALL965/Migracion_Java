# Migracion_Java

## Construcción Java 17

Requisitos para esta etapa: JDK 17 y Maven 3.6.3 o posterior.

Desde la raíz del repositorio, ejecutar:

```sh
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 PATH=/usr/lib/jvm/java-17-openjdk-amd64/bin:$PATH mvn -f Proyecto/proyectoUII/pom.xml clean package
```

El WAR se genera en `Proyecto/proyectoUII/target/proyectoUII-1.0-SNAPSHOT.war`.

Esta compilación es un paso intermedio: las fuentes Java ya usan APIs Jakarta EE 10, CDI y `release 17`, pero `web.xml` y las vistas Facelets todavía conservan identificadores Java EE antiguos. No desplegar este WAR en GlassFish hasta completar la siguiente etapa de descriptores y vistas.
