# Diagnóstico inicial y plan de migración

**Proyecto:** `proyectoUII`  
**Base revisada:** fuentes y configuración del proyecto extraído, PDF de Proyecto 2 (2012) y listado del archivo `Proyecto.rar`  
**Alcance original:** diagnóstico previo a los cambios. Este informe se actualizó después con los resultados de migración y pruebas.

## 1. Comportamiento que debe preservarse

El PDF describe una aplicación de catálogo con inicio de sesión, consulta pública de productos y operaciones de alta, modificación y baja lógica del producto principal restringidas al administrador autenticado. También se deben conservar las plantillas JSF, el registro y las validaciones de usuario. La versión migrada debe mantener estos flujos antes de incorporar una función nueva.

## 2. Estado y hallazgos

En la línea base, el proyecto era una aplicación web JSF de NetBeans/Ant sin `pom.xml`, dependiente de bibliotecas locales; declaraba Java 6 y Java EE Web 1.6, y tenía Tomcat configurado. Durante la migración se añadió un build Maven con Java 17 y Jakarta EE 10.

| Área | Evidencia observada | Consecuencia |
|---|---|---|
| Java | `javac.source=1.6`, `javac.target=1.6`, plataforma `JDK_1.6` en `nbproject/project.properties` | El build Ant original no satisface `release 17`; se añadió una configuración Maven intermedia para compilar a Java 17. |
| Plataforma | La configuración original usaba `j2ee.platform=1.6-web`, API Java EE 6 y Tomcat | El build nuevo compila contra Jakarta EE Web 10; el WAR se desplegó en GlassFish 7.1.1 con JRE 17.0.21. |
| JSF | El build usa Jakarta EE Web API 10 con alcance `provided`; el RAR incluía JARs JSF antiguos en sus artefactos generados | Jakarta Faces 4 lo proporciona GlassFish 7; confirmar que no se empaqueten implementaciones viejas en el WAR final. |
| JSTL | La línea base usaba `libs.jstl11`; el RAR incluye `jstl.jar` y `standard.jar` | Las vistas migraron a Jakarta Tags y GlassFish procesó las páginas principales. |
| JDBC | El RAR original contiene `postgresql-9.1-901.jdbc4.jar`; el build nuevo usa PostgreSQL JDBC 42.7.7 | El esquema y catálogo se probaron en PostgreSQL 16 temporal con encoding LATIN1. `llenado.sql` falla al insertar el cliente `opp` porque solo crea `opp026` en `usuario`. |
| Beans | Los cuatro beans migrados usan `@Named` y ámbitos CDI con los nombres EL originales | `Identificado` se inyecta en `LoginJB`; `Articulo` y `Usuario` son serializables. GlassFish habilitó CDI y renderizó las pantallas, pero login con base de datos queda pendiente. |
| Namespaces Java | Fuentes migradas a `jakarta.faces.*`, `jakarta.servlet.*` y CDI | No quedan referencias `javax.faces`/`javax.servlet` en fuentes, descriptor ni vistas. |
| Descriptor | `web/WEB-INF/web.xml` ya usa Servlet 6.0 y `jakarta.faces.webapp.FacesServlet`; `beans.xml` declara CDI 4.0 | Se conservaron `/faces/*`, etapa Development, timeout y bienvenida. El filtro propio sigue sin registrarse porque no estaba mapeado originalmente. |
| Faces config | No se encontró `faces-config.xml` en las fuentes ni en el listado relevante del RAR | No hay un descriptor que migrar; validar si la aplicación depende de registro implícito por anotaciones. |
| Facelets | Las 16 vistas/plantillas fuente declaran `jakarta.faces.*` y `jakarta.tags.core` | Inicio, catálogo, login y edición cargaron en GlassFish 7.1.1/JDK 17. Las imágenes de las pantallas base respondieron; artículos nuevos requieren un archivo con nombre igual a su clave. |
| Registro | El XHTML usa campos sin binding CDI y outcome `clienteRegistrado`; `Cliente.insertar()` tiene SQL de valores incompatible con columnas | El flujo de registro no se puede validar como funcional sin corregir esta implementación heredada. |
| Pruebas | No se encontró suite automatizada en el proyecto fuente | Se probaron manualmente login/logout admin, lectura de catálogo, edición, alta y baja lógica en DB temporal; faltan automatización y pruebas de registro/cliente. |
| Datos | `AccesoDatos` fija URL/usuario/contraseña JDBC en código, crea conexiones directamente y sobrescribe `finalize()` | Riesgo operativo y de secretos; revisar configuración externa y ciclo de vida de conexión como parte de la migración, sin cambiar consultas ni reglas de negocio. |
| Artefactos | El RAR incluye también `build/web` y bibliotecas empaquetadas, además de fuentes | Distinguir fuentes de artefactos generados; evitar migrar copias compiladas y confirmar qué directorio es la fuente de verdad. |

Las referencias `javax.faces.*` y `javax.servlet.*` del código fuente se migraron a Jakarta. Los paquetes estándar Java como `java.*` no se migran. No se encontró uso visible de `javax.persistence` ni descriptor de persistencia en la revisión inicial.

## 3. Riesgos y puntos por confirmar

- GlassFish 7.1.1 (Jakarta EE 10) se desplegó con JDK 17 en un dominio aislado; GlassFish 8.0.5 requiere JDK 21 y no es el runtime objetivo.
- GlassFish 7.1.1 proporciona Jakarta Faces/Tags; el WAR final no incluye implementaciones duplicadas.
- Revisar `nbproject/private` y configuración de despliegue local sin publicar credenciales ni datos personales.
- PostgreSQL 16 temporal permitió validar el catálogo y CRUD; cerrar la brecha de clave foránea en el seed y reparar el registro de clientes antes de considerar esa pantalla operativa.
- La autenticación actual guarda un objeto en sesión y un filtro propio aplica el control de acceso; se debe probar el comportamiento completo antes de plantear reemplazarlo por Jakarta Security.
- Maven genera el WAR con `release 17`; GlassFish 7.1.1/JDK 17 lo despliega. Se validaron manualmente sesión admin, catálogo y CRUD en PostgreSQL temporal. Registro cliente, autorización directa y automatización siguen pendientes. La compilación muestra avisos de APIs deprecadas en `AccesoDatos`.

## 4. Plan incremental propuesto

Estimaciones preliminares en jornadas de una persona; dependen de la versión final de GlassFish y del acceso a una base de datos de pruebas.

| Parte | Trabajo | Prioridad | Estimación |
|---|---|---:|---:|
| 1. Diagnóstico y línea base | Confirmar fuente de verdad, inventariar configuración/dependencias, acordar versión de GlassFish y registrar flujos de referencia. **Esta es la parte realizada ahora.** | P0 | 0.5–1 día |
| 2. Build reproducible | Incorporar una compilación mantenible con Java 17 (`release 17`), dependencias explícitas y empaquetado WAR; quitar referencias a bibliotecas locales de NetBeans. **Completado; el build usa Jakarta EE Web 10 y el driver JDBC actualizado.** | P0 | 1–2 días |
| 3. Migración de APIs y CDI | Migrar imports Java, sustituir managed beans, conservar nombres EL y validar ámbitos/inyección. **Fuentes migradas; los beans y ámbitos CDI se validaron al desplegar en GlassFish.** | P0 | 1–2 días |
| 4. Descriptores y vistas | Actualizar `web.xml`, agregar `beans.xml` y migrar namespaces Facelets/Tags; confirmar que no hace falta `faces-config.xml`. **Completado; XML validado y pantallas renderizadas en GlassFish 7.1.1/JDK 17.** | P0 | 0.5–1.5 días |
| 5. Equivalencia funcional | Actualizar JDBC/configuración de datos, desplegar en GlassFish, probar login, catálogo, registro, validaciones y CRUD administrativo; añadir pruebas de regresión. **GlassFish 7.1.1/JDK 17 y login/logout, catálogo, edición, alta y baja lógica verificados con DB temporal. Registro y autorización directa pendientes por defectos heredados.** | P0 | 2–4 días |
| 6. Funcionalidad nueva | Implementar filtrado y paginación del catálogo como extensión inicial propuesta; cubrir criterios de orden, filtros y navegación con pruebas. | P1 | 1–2 días |
| 7. Entrega y documentación | Completar README, changelog, instrucciones de despliegue, evidencias de pruebas, informe final en PDF y presentación. | P1 | 1–2 días |

## 5. Criterios de salida de la migración

- La construcción declara explícitamente Java 17 y termina sin errores.
- El WAR se despliega en la versión acordada de GlassFish sin duplicar APIs que proporciona el servidor.
- Las pantallas principales conservan rutas y comportamiento observable: inicio, login/logout, catálogo público, registro/validación y operaciones administrativas.
- Los filtros y permisos no permiten operaciones administrativas sin autenticación y rol adecuado.
- Las pruebas ejercitan tanto reglas de negocio como despliegue y acceso a la base de datos de pruebas.
- README y changelog reflejan la configuración realmente validada; las credenciales se documentan solo si son deliberadamente de prueba y nunca como secretos de producción.

## 6. Resultado de la validación en servidor

La aplicación se desplegó en GlassFish 7.1.1 con JDK 17. Login/logout del administrador, catálogo poblado, modificación, alta y baja lógica se ejercitaron con PostgreSQL 16 temporal. Se corrigieron los recursos relativos bajo `/faces`, el preview vacío del alta y el patrón/zona de los convertidores de fecha; la fecha de prueba se conservó correctamente. El registro de cliente sigue bloqueado por defectos preexistentes del XHTML/SQL, el script seed tiene una clave foránea inconsistente y los artículos nuevos no disponen de una imagen si no se agrega el archivo correspondiente. El filtro heredado sigue sin mapearse como en el descriptor original y requiere revisión de autorización directa.