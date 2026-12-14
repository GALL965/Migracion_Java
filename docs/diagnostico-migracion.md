# Diagnóstico inicial y plan de migración

**Proyecto:** `proyectoUII`  
**Base revisada:** fuentes y configuración del proyecto extraído, PDF de Proyecto 2 (2012) y listado del archivo `Proyecto.rar`  
**Alcance de esta entrega:** diagnóstico; no se modificó código ni configuración.

## 1. Comportamiento que debe preservarse

El PDF describe una aplicación de catálogo con inicio de sesión, consulta pública de productos y operaciones de alta, modificación y baja lógica del producto principal restringidas al administrador autenticado. También se deben conservar las plantillas JSF, el registro y las validaciones de usuario. La versión migrada debe mantener estos flujos antes de incorporar una función nueva.

## 2. Estado y hallazgos

El proyecto es una aplicación web JSF de NetBeans/Ant. No contiene `pom.xml`; la compilación depende de bibliotecas registradas localmente en NetBeans. La configuración de origen todavía declara Java 6 y Java EE Web 1.6, y el servidor configurado es Tomcat, no GlassFish.

| Área | Evidencia observada | Consecuencia |
|---|---|---|
| Java | `javac.source=1.6`, `javac.target=1.6`, plataforma `JDK_1.6` en `nbproject/project.properties` | El build Ant original no satisface `release 17`; se añadió una configuración Maven intermedia para compilar a Java 17. |
| Plataforma | `j2ee.platform=1.6-web`; bibliotecas `javaee-endorsed-api-6.0` y classpath de Tomcat | La configuración de servidor/API debe sustituirse por una plataforma Jakarta EE compatible con Java 17 y GlassFish. |
| JSF | El build usa Jakarta EE Web API 10 con alcance `provided`; el RAR incluía JARs JSF antiguos en sus artefactos generados | Jakarta Faces 4 lo proporciona GlassFish 7; confirmar que no se empaqueten implementaciones viejas en el WAR final. |
| JSTL | Classpath `libs.jstl11`; el RAR incluye `jstl.jar` y `standard.jar` | Versión antigua; migrar a Jakarta Tags/JSTL compatible y revisar expresiones/taglibs en las vistas. |
| JDBC | El RAR contiene `postgresql-9.1-901.jdbc4.jar`; el driver se declara como biblioteca local de NetBeans | Driver muy antiguo; actualizarlo y probar conexión y consultas contra el esquema existente. |
| Beans | `ConsultaArticulos`, `EdicionArticulo`, `Identificado` y `LoginJB` ya usan `@Named` y ámbitos CDI, conservando sus nombres EL | El estado de login se comparte mediante inyección CDI de `Identificado`; `Articulo` y `Usuario` son serializables para soportar los ámbitos de sesión. Falta comprobar el flujo en servidor. |
| Namespaces Java | Fuentes migradas a `jakarta.faces.*`, `jakarta.servlet.*` y CDI; `web.xml` aún conserva referencias `javax.*` | La compilación de fuentes pasó; falta migrar el descriptor y validar el despliegue. |
| Descriptor | `web/WEB-INF/web.xml` ya usa Servlet 6.0 y `jakarta.faces.webapp.FacesServlet`; `beans.xml` declara CDI 4.0 | Se conservaron `/faces/*`, etapa Development, timeout y bienvenida. El filtro propio sigue sin registrarse porque no estaba mapeado originalmente. |
| Faces config | No se encontró `faces-config.xml` en las fuentes ni en el listado relevante del RAR | No hay un descriptor que migrar; validar si la aplicación depende de registro implícito por anotaciones. |
| Facelets | Las 16 vistas/plantillas fuente ahora declaran `jakarta.faces.*` y `jakarta.tags.core` | Falta comprobar renderizado, composición, navegación, validadores y expresiones EL en GlassFish. |
| Pruebas | No se encontró directorio o suite de pruebas automatizadas en el proyecto fuente | Antes de cambiar el runtime hace falta una lista reproducible de pruebas manuales y después añadir pruebas unitarias/de integración donde la arquitectura lo permita. |
| Datos | `AccesoDatos` fija URL/usuario/contraseña JDBC en código, crea conexiones directamente y sobrescribe `finalize()` | Riesgo operativo y de secretos; revisar configuración externa y ciclo de vida de conexión como parte de la migración, sin cambiar consultas ni reglas de negocio. |
| Artefactos | El RAR incluye también `build/web` y bibliotecas empaquetadas, además de fuentes | Distinguir fuentes de artefactos generados; evitar migrar copias compiladas y confirmar qué directorio es la fuente de verdad. |

Las referencias `javax.faces.*` y `javax.servlet.*` del código fuente se migraron a Jakarta. Los paquetes estándar Java como `java.*` no se migran. No se encontró uso visible de `javax.persistence` ni descriptor de persistencia en la revisión inicial.

## 3. Riesgos y puntos por confirmar

- Confirmar qué versión exacta de GlassFish se usará y su matriz oficial de Java 17/Jakarta EE, y fijarla antes de ajustar dependencias.
- Identificar si el servidor proporciona Jakarta Faces y Jakarta Tags; evitar incluir otra implementación dentro del WAR.
- Revisar `nbproject/private` y configuración de despliegue local sin publicar credenciales ni datos personales.
- Confirmar en una base de pruebas que el script SQL, el driver actualizado y los tipos/consultas existentes son compatibles.
- La autenticación actual guarda un objeto en sesión y un filtro propio aplica el control de acceso; se debe probar el comportamiento completo antes de plantear reemplazarlo por Jakarta Security.
- La compilación intermedia ya se validó con Maven y JDK 17; genera WAR correctamente. El entorno no tiene Ant y no se ha probado el despliegue. La compilación muestra avisos de APIs deprecadas en `AccesoDatos`.

## 4. Plan incremental propuesto

Estimaciones preliminares en jornadas de una persona; dependen de la versión final de GlassFish y del acceso a una base de datos de pruebas.

| Parte | Trabajo | Prioridad | Estimación |
|---|---|---:|---:|
| 1. Diagnóstico y línea base | Confirmar fuente de verdad, inventariar configuración/dependencias, acordar versión de GlassFish y registrar flujos de referencia. **Esta es la parte realizada ahora.** | P0 | 0.5–1 día |
| 2. Build reproducible | Incorporar una compilación mantenible con Java 17 (`release 17`), dependencias explícitas y empaquetado WAR; quitar referencias a bibliotecas locales de NetBeans. **Build intermedio implementado y validado; falta alinear dependencias al runtime Jakarta en la siguiente parte.** | P0 | 1–2 días |
| 3. Migración de APIs y CDI | Migrar imports Java, sustituir managed beans, conservar nombres EL y validar ámbitos/inyección. **Fuentes migradas y compiladas con Java 17; se hizo serializable el estado guardado en sesión. Falta validar en servidor.** | P0 | 1–2 días |
| 4. Descriptores y vistas | Actualizar `web.xml`, agregar `beans.xml` y migrar namespaces Facelets/Tags; confirmar que no hace falta `faces-config.xml`. **Completado y validado con parseo XML y build; falta prueba visual en servidor.** | P0 | 0.5–1.5 días |
| 5. Equivalencia funcional | Actualizar JDBC/configuración de datos, desplegar en GlassFish, probar login, catálogo, registro, validaciones y CRUD administrativo; añadir pruebas de regresión. | P0 | 2–4 días |
| 6. Funcionalidad nueva | Implementar filtrado y paginación del catálogo como extensión inicial propuesta; cubrir criterios de orden, filtros y navegación con pruebas. | P1 | 1–2 días |
| 7. Entrega y documentación | Completar README, changelog, instrucciones de despliegue, evidencias de pruebas, informe final en PDF y presentación. | P1 | 1–2 días |

## 5. Criterios de salida de la migración

- La construcción declara explícitamente Java 17 y termina sin errores.
- El WAR se despliega en la versión acordada de GlassFish sin duplicar APIs que proporciona el servidor.
- Las pantallas principales conservan rutas y comportamiento observable: inicio, login/logout, catálogo público, registro/validación y operaciones administrativas.
- Los filtros y permisos no permiten operaciones administrativas sin autenticación y rol adecuado.
- Las pruebas ejercitan tanto reglas de negocio como despliegue y acceso a la base de datos de pruebas.
- README y changelog reflejan la configuración realmente validada; las credenciales se documentan solo si son deliberadamente de prueba y nunca como secretos de producción.

## 6. Resultado de esta primera parte

Queda establecido el punto de partida y el orden sugerido de trabajo. Maven usa Jakarta EE Web 10 con alcance `provided`; las 14 fuentes compilaron con `release 17`. Las APIs Java, beans CDI, `web.xml`, `beans.xml` y las 16 vistas/plantillas ya están migrados. Los dos descriptores pasan parseo XML y el WAR se empaqueta. Aún falta desplegarlo y probar el flujo completo en GlassFish 7 con Java 17; también debe verificarse la intención del filtro de acceso heredado, que no estaba mapeado originalmente.