# Migracion_Java

## Construcción Java 17

Requisitos para esta etapa: JDK 17 y Maven 3.6.3 o posterior.

Desde la raíz del repositorio, ejecutar:

```sh
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 PATH=/usr/lib/jvm/java-17-openjdk-amd64/bin:$PATH mvn -f Proyecto/proyectoUII/pom.xml clean package
```

El WAR se genera en `Proyecto/proyectoUII/target/proyectoUII-1.0-SNAPSHOT.war`.

Esta compilación es un paso intermedio: aún utiliza APIs `javax` para preservar la compilación heredada. No desplegar este WAR en GlassFish Jakarta; la migración de APIs, beans y descriptores todavía está pendiente.
