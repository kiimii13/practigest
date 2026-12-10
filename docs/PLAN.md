# PLAN — PractiGest

## 1. Propósito y punto de partida

Este plan organiza la implementación incremental de PractiGest. El detalle de requisitos y la arquitectura se mantienen en [`BRIEF.md`](BRIEF.md) y [`ARCHITECTURE.md`](ARCHITECTURE.md); este documento solo define orden, dependencias, verificaciones y criterios de avance.

- Proyecto Spring Boot con clase de arranque, API REST por capas, seguridad HTTP Basic y pruebas unitarias/MVC.
- Spring Boot `4.0.10`, Java `21` y Maven declarados en `pom.xml`.
- Etapa 1 cerrada: MySQL se configura mediante variables de entorno y MongoDB queda excluido del perfil por defecto.
- Etapa 2 implementada: entidades JPA, relaciones, repositorios y pruebas de persistencia con integridad referencial condicionadas a MySQL.
- Etapa 3 implementada en código: HTTP Basic, usuarios desde MySQL, roles, respuestas de seguridad uniformes y pruebas MVC de `401`/`403`.
- Etapa 4 implementada: DTOs, servicio, controlador, CRUD, autorización por propiedad y errores uniformes.
- Etapa 5 implementada en código: Bean Validation, reglas de servicio, auditoría MySQL, transacciones y rollback condicional.
- Etapa 6 implementada en código: documento, repositorio y prueba MongoDB aislados bajo el perfil `mongodb`.
- Etapas 7 y 8 quedan abiertas por las verificaciones dependientes de instalaciones locales y por la ejecución manual final de Postman y DBeaver.
- No se utilizarán Docker ni Docker Compose.

## 2. Reglas de ejecución del plan

- Avanzar una etapa solo cuando su checklist y sus verificaciones estén completos.
- Mantener cambios pequeños y compilables; evitar implementar varias capas a la vez sin una prueba intermedia.
- No crear funcionalidades fuera de `BRIEF.md`.
- MySQL es la fuente única del dominio y de la auditoría.
- MongoDB se implementa únicamente como demostración independiente.
- La regla operativa definitiva para estudiantes es crear y leer sus propias prácticas; actualizar y eliminar corresponde al profesor.
- Cada integrante debe poder clonar el repositorio y usar su propia instalación local de MySQL mediante variables de entorno.
- Cada etapa termina con evidencia: prueba automatizada, ejecución de la aplicación, consulta verificable o escenario de Postman.

## 3. Dependencias entre etapas

```mermaid
flowchart LR
    E0[0. Decisiones y contrato] --> E1[1. Base y configuración]
    E1 --> E2[2. Modelo y persistencia]
    E2 --> E3[3. Seguridad y usuarios de prueba]
    E2 --> E4[4. API y casos de uso]
    E3 --> E4
    E4 --> E5[5. Validación, auditoría y transacciones]
    E1 --> E6[6. Demostración MongoDB]
    E5 --> E7[7. Pruebas y Postman]
    E6 --> E7
    E7 --> E8[8. Cierre y evidencia]
```

Todas las decisiones que afecten datos, permisos o contrato están cerradas en la Etapa 0; una dependencia técnica posterior solo bloquea las etapas que realmente requieran resolverla.

## 4. Etapa 0 — Decisiones cerradas

**Objetivo:** eliminar ambigüedades antes de crear el modelo o el contrato HTTP.

### Decisiones definitivas

- [x] Mantener la interpretación del enunciado: estudiante `POST` y `GET` propios; profesor `POST`, `GET`, `PUT` y `DELETE`.
- [x] Usar HTTP Basic y cargar usuarios de prueba localmente en MySQL, sin credenciales versionadas.
- [x] Usar `SINGLE_TABLE` con un único perfil por usuario: `STUDENT` o `PROFESSOR`.
- [x] Definir campos, tipos, nulabilidad y cardinalidades en `docs/ARCHITECTURE.md`.
- [x] Usar `/api/v1/internships` con DTOs, códigos HTTP estándar y errores uniformes.
- [x] Guardar `AuditRecord.changes` en una columna JSON de MySQL.
- [x] Ejecutar eliminación física de prácticas y conservar sus auditorías.
- [x] Limitar MongoDB a una demostración independiente de conexión, escritura y lectura, sin endpoints ni sincronización.
- [x] Definir pruebas esenciales de CRUD, permisos, validaciones, persistencia, auditoría y rollback.
- [x] Usar MySQL local con base `practigest`, variables de entorno y sin Docker ni Docker Compose.

### Verificación y aceptación

- Las decisiones están registradas en `BRIEF.md`, `ARCHITECTURE.md` y este plan.
- No existe contradicción entre permisos, endpoints, entidades, auditoría y pruebas planificadas.
- No se introduce una funcionalidad por interpretar de forma expansiva la rúbrica.

**Dependencias:** ninguna. **Salida:** contrato de decisiones listo para implementación. **Estado:** completada.

## 5. Etapa 1 — Preparar la base del proyecto y la configuración

**Objetivo:** dejar una aplicación ejecutable con configuración externalizada, sin lógica de negocio todavía.

### Tareas

- [x] Mantener la versión de Java, Spring Boot y Maven declarada en `pom.xml`.
- [x] Configurar la conexión al MySQL local mediante variables de entorno, sin credenciales en el repositorio.
- [x] Usar `practigest` como nombre de la base y documentar `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.
- [x] Dejar documentado que cada integrante puede clonar el repositorio y usar sus propios valores locales.
- [x] Definir `spring.jpa.hibernate.ddl-auto=update` como estrategia local simple; no agregar migraciones ni herramientas adicionales.
- [x] Incorporar `spring-boot-starter-data-mongodb` solo para la demostración independiente.
- [x] Aislar la configuración de MongoDB en el perfil `mongodb`, activable mediante `spring.profiles.active=mongodb`, sin conexión durante el arranque MySQL por defecto.

### Verificación y aceptación

- [x] `mvnw.cmd test` ejecuta la prueba de contexto existente sin requerir una base local.
- [x] La aplicación inicia con una configuración local válida de MySQL.
- [x] MySQL local recibe una conexión desde Spring Boot usando la base `practigest`.
- [x] Las credenciales no aparecen en código, commits ni mensajes de error.
- [x] La configuración MongoDB no se mezcla con la configuración de la operación MySQL.

**Estado:** la verificación manual confirmó el 2026-12-07 que Hikari agregó la conexión y completó el arranque, con JDBC `jdbc:mysql://localhost:3306/practigest`, MySQL `8.4.13`, JPA inicializado, Tomcat en el puerto `8080` y `PractigestApplication` iniciada. Después se aisló MongoDB: el perfil por defecto excluye sus auto-configuraciones y `application-mongodb.properties` concentra su URI; el perfil `mongodb` debe activarse explícitamente. `mvnw.cmd test` y `mvnw.cmd test -Dspring.profiles.active=mongodb` pasan con 1 prueba cada uno. La Etapa 1 queda cerrada.

## 6. Etapa 2 — Construir el modelo JPA y los repositorios

**Objetivo:** implementar primero el modelo persistente y sus relaciones, antes de exponer HTTP.

### Tareas

- [x] Crear las entidades `User`, `Student`, `Professor`, `Company`, `DirectBoss`, `Internship` y `AuditRecord` según `ARCHITECTURE.md`.
- [x] Aplicar la estrategia de herencia aprobada y su discriminador.
- [x] Definir claves primarias, claves foráneas, nulabilidad y relaciones.
- [x] Implementar la relación que garantice que `DirectBoss` pertenece a `Company`.
- [x] Definir los campos exactos acordados para datos personales, empresa y profesor.
- [x] Crear repositorios Spring Data JPA solo para las consultas necesarias.
- [x] Crear datos mínimos de prueba para un estudiante, un profesor, una empresa, un jefe y un supervisor mediante un fixture de integración con valores no versionados.

### Verificación y aceptación

- [x] El contexto JPA inicia sin errores de mapeo.
- [x] Se pueden guardar y recuperar las entidades relacionadas en MySQL.
- [x] Las claves foráneas impiden referencias inexistentes.
- [x] La jerarquía `User`/`Student`/`Professor` se persiste y recupera correctamente.
- [ ] Los repositorios cubren las operaciones que utilizarán los servicios; no existen repositorios duplicados o sin uso.

### Evidencia para la rúbrica

- Repositorios de persistencia funcionando sobre entidades reales.
- Modelo con relaciones, integridad referencial y herencia JPA.
- Código organizado en la capa `Entity` y `Repository`.

**Dependencias:** Etapa 1. **Salida:** persistencia relacional funcional.

**Estado:** `InternshipPersistenceIntegrationTest` y `InternshipRollbackIntegrationTest` se ejecutaron contra MySQL con `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `TEST_PASSWORD_HASH` disponibles. Las tres pruebas pasaron: persistencia/recuperación de relaciones, herencia `SINGLE_TABLE`, rechazo de compañía inexistente y rollback cuando falla la auditoría. Los fixtures usan identificadores únicos de 43 a 46 caracteres para respetar `loginIdentifier VARCHAR(50)`. La Etapa 2 queda verificada en persistencia y rollback.

## 7. Etapa 3 — Implementar seguridad y usuarios de prueba

**Objetivo:** proteger la API antes de publicar operaciones de prácticas.

### Tareas

- [x] Configurar Spring Security con el mecanismo aprobado, preferentemente HTTP Basic.
- [x] Implementar carga de usuarios desde MySQL o desde el mecanismo de prueba definido en la Etapa 0.
- [x] Almacenar únicamente contraseñas codificadas.
- [x] Mapear los perfiles a `ROLE_STUDENT` y `ROLE_PROFESSOR`.
- [x] Configurar acceso autenticado por defecto para las rutas de prácticas.
- [x] Definir respuestas controladas para solicitudes no autenticadas o no autorizadas.
- [x] Mantener la comprobación de propietario en el `Service`, no solo en las reglas de ruta.

### Verificación y aceptación

- [x] Una solicitud sin credenciales recibe rechazo de autenticación mediante prueba MVC.
- [x] Un estudiante no puede consultar la práctica de otro estudiante mediante prueba de servicio.
- [x] Un estudiante no puede actualizar ni eliminar mediante prueba de servicio y prueba MVC de `PUT`.
- [ ] Un profesor puede acceder a todas las prácticas.
- [x] Las contraseñas no se almacenan en texto plano.
- [x] Las pruebas MVC cubren `401` y `403`; la autorización contra usuarios reales de MySQL queda pendiente.

### Evidencia para la rúbrica

- Diferenciación verificable de perfiles.
- Seguridad aplicada a operaciones CRUD.
- Casos negativos documentados en Postman y pruebas automatizadas.

**Estado:** Etapa 3 implementada. `SecurityConfig` usa HTTP Basic sin sesiones, exige autenticación para `/api/v1/internships/**`, mapea los subtipos JPA a `ROLE_STUDENT` y `ROLE_PROFESSOR`, y devuelve errores JSON uniformes `401`/`403`. `UserDetailsService` carga por `loginIdentifier` desde `UserRepository`; `PasswordEncoder` usa hashes delegating. Las pruebas unitarias y MVC de codificación, roles, usuario inexistente, `401` y `403` pasan. La comprobación del flujo completo contra usuarios reales de MySQL queda pendiente.

## 8. Etapa 4 — Implementar servicios, DTOs y endpoints de prácticas

**Objetivo:** exponer el mínimo API REST necesario para el enunciado.

### Tareas

- [x] Crear DTOs de request y response; no exponer entidades JPA directamente.
- [x] Crear mapeos simples entre DTOs y entidades.
- [x] Implementar `InternshipService` para los casos de uso.
- [x] Implementar `InternshipController` con el contrato de `ARCHITECTURE.md`:
  - [x] `POST /api/v1/internships`.
  - [x] `GET /api/v1/internships`.
  - [x] `GET /api/v1/internships/{id}`.
  - [x] `PUT /api/v1/internships/{id}` solo para profesor.
  - [x] `DELETE /api/v1/internships/{id}` solo para profesor.
- [x] Filtrar las consultas de estudiante por su identidad autenticada.
- [x] Permitir al profesor indicar el estudiante destino al crear.
- [x] No crear endpoints de usuarios, auditoría, reportes, notificaciones ni MongoDB.

### Verificación y aceptación

- [ ] El estudiante puede crear una práctica propia y leerla.
- [ ] El profesor puede crear para un estudiante, leer todas, actualizar y eliminar.
- [ ] El estudiante no puede acceder a otro registro ni ejecutar `PUT` o `DELETE`.
- [x] Las respuestas HTTP y DTOs no exponen contraseñas, hashes ni detalles internos.
- [x] Los casos de uso usan repositorios; el controlador no contiene lógica de negocio.

### Evidencia para la rúbrica

- CRUD completo del profesor.
- Operaciones permitidas de estudiante según el detalle funcional del enunciado.
- Separación efectiva Controller–Service–Repository–Entity–DTO.

**Estado:** Etapa 4 implementada a nivel de código. Se crearon DTOs, `InternshipService`, `InternshipController`, reglas de propiedad, validaciones, errores uniformes y las cinco operaciones REST. `InternshipResponse` devuelve `student`, `company`, `directBoss` y `supervisor` como objetos anidados con datos públicos; no se exponen hashes. Las pruebas unitarias cubren creación propia, proyección, propiedad y operaciones no permitidas. La ejecución CRUD HTTP contra MySQL queda pendiente para el cierre manual.

## 9. Etapa 5 — Validación, excepciones, auditoría y transacciones

**Objetivo:** proteger la integridad y demostrar trazabilidad sin añadir infraestructura compleja.

### Tareas

- [x] Aplicar Jakarta Bean Validation a los DTOs.
- [x] Validar en el servicio fechas, existencia de relaciones, propiedad del estudiante y pertenencia del jefe a la empresa.
- [x] Implementar un manejador centralizado de excepciones.
- [x] Crear el `AuditRecord` en cada `CREATE`, `UPDATE` y `DELETE`.
- [x] Registrar como mínimo actor, fecha, acción, entidad, identificador y cambios con `field`, `before` y `after`.
- [x] Usar `@Transactional` en los servicios de escritura que modifican la práctica y la auditoría MySQL.
- [x] Comprobar mediante prueba condicional que un fallo de auditoría impide confirmar la operación principal.
- [x] Mantener MongoDB fuera de estas transacciones.

### Verificación y aceptación

- [x] Se rechaza una fecha de término igual o anterior a la de inicio mediante prueba unitaria.
- [x] Se rechazan campos obligatorios ausentes mediante prueba de Bean Validation.
- [x] Se rechazan referencias de entidades inexistentes; la prueba de compañía requiere MySQL local.
- [ ] Se rechaza un jefe que no pertenece a la empresa de la práctica; falta ejecutar el escenario HTTP/MySQL.
- [ ] Cada escritura genera auditoría verificable en MySQL.
- [x] Una operación fallida no deja una práctica confirmada sin auditoría; la prueba condicional pasó contra MySQL.
- [x] Los errores de autenticación y autorización tienen formato JSON uniforme y no exponen secretos.

### Evidencia para la rúbrica

- Validaciones de entrada y reglas de negocio.
- Auditoría detallada de cambios.
- Consistencia transaccional mediante Spring.
- Manejo de errores mantenible.

**Dependencias:** Etapa 4. **Salida:** dominio protegido y trazable.

**Estado:** Etapa 5 implementada en código. `InternshipCreateRequest` y `InternshipUpdateRequest` tienen validaciones declarativas; `InternshipService` valida fechas, relaciones, propiedad y pertenencia del jefe; `ApiExceptionHandler` centraliza errores; `AuditService` registra cambios JSON en la misma transacción de cada escritura. Las pruebas unitarias de fechas, DTOs y serialización de auditoría pasan. La prueba real de rollback pasó contra MySQL; la auditoría completa de `CREATE`, `UPDATE` y `DELETE` y el escenario de jefe de otra empresa permanecen pendientes.

## 10. Etapa 6 — Completar la demostración independiente de MongoDB

**Objetivo:** cumplir el indicador no relacional sin contaminar el dominio principal.

### Tareas

- [x] Mantener la dependencia MongoDB necesaria y compatible con el parent del proyecto.
- [x] Configurar la conexión mediante propiedades/variables de entorno.
- [x] Crear el documento mínimo `ActivityEvent`.
- [x] Crear el repositorio y la prueba mínima que demuestra guardar y leer un documento.
- [x] Mantener la demostración MongoDB aislada y sin Docker, separada de `InternshipService`, `AuditRecord` y los endpoints REST.

### Verificación y aceptación

- [ ] La conexión MongoDB puede probarse de forma independiente; `MongoDemoIntegrationTest` quedó omitida porque `MONGODB_URI` no está definida.
- [x] La demostración no requiere modificar una práctica ni una auditoría MySQL.
- [x] No existen transacciones distribuidas, sincronización, outbox, colas ni reintentos.
- [x] La configuración no contiene credenciales fijas.

### Evidencia para la rúbrica

- Conexión funcional a una base no relacional.
- Configuración mediante propiedades y variables de entorno.
- Justificación documental coherente con la comparación de bases de datos.

**Dependencias:** Etapa 1 y decisión de Etapa 0. **Salida:** demostración MongoDB aislada.

**Estado:** Etapa 6 implementada en código. Se agregaron `ActivityEvent`, `ActivityEventRepository`, el perfil `mongodb` con repositorios habilitados y `MongoDemoIntegrationTest`. La prueba de conexión/escritura/lectura no se ejecutó porque `MONGODB_URI` no está disponible; no se marca como exitosa.

## 11. Etapa 7 — Pruebas automatizadas y Postman

**Objetivo:** convertir cada requisito crítico en evidencia reproducible.

### Pruebas automatizadas mínimas

- [x] Contexto de Spring Boot.
- [x] Persistencia JPA: guardar y recuperar entidades y relaciones; rechazar referencias inexistentes. Las pruebas contra MySQL pasaron.
- [ ] CRUD de estudiante: crear propia, leer propia y rechazar acceso ajeno, `PUT` y `DELETE` de extremo a extremo.
- [ ] CRUD de profesor: crear para estudiante, listar, consultar, actualizar y eliminar físicamente de extremo a extremo.
- [x] Permisos: `401` sin credenciales y `403` por operación no permitida cubiertos por pruebas MVC; falta el acceso permitido contra MySQL.
- [x] Validaciones: campos obligatorios y `endDate <= startDate` cubiertos por pruebas unitarias.
- [x] Referencias de compañía inexistentes se rechazan contra MySQL.
- [ ] Se rechaza un jefe de otra empresa contra MySQL.
- [ ] Auditoría completa de `CREATE`, `UPDATE` y `DELETE` con actor, fecha, entidad, identificador y `changes` JSON en MySQL.
- [ ] Eliminación física: la práctica desaparece y su auditoría permanece.
- [x] Rollback: provocar fallo al guardar la auditoría y comprobar que la práctica tampoco queda persistida; prueba contra MySQL exitosa.
- [x] Contraseñas codificadas y ausencia de secretos en las respuestas verificadas en pruebas unitarias y DTOs.
- [ ] Demostración MongoDB: conectar, escribir y leer un documento independiente; prueba omitida por falta de `MONGODB_URI`.

### Pruebas funcionales Postman

- [x] Colección `postman/PractiGest.postman_collection.json` con variables para URL, credenciales e identificadores.
- [ ] Escenarios positivos de estudiante y profesor para `POST` y `GET`.
- [ ] Escenarios positivos del profesor para `PUT` y `DELETE`, verificando `204` y ausencia posterior.
- [ ] Escenarios negativos de `401`, `403`, propiedad, `400` de validación y `404` de referencias inexistentes.
- [ ] Verificación de respuestas HTTP, datos persistidos y auditoría después de `POST`, `PUT` y `DELETE`.
- [ ] Evidencia separada de la demostración MongoDB, sin mezclarla con el CRUD.

### Criterio de aceptación

Todos los requisitos de la matriz de trazabilidad de `ARCHITECTURE.md` tienen una prueba automatizada o un escenario Postman asociado. Un fallo bloquea la etapa de cierre hasta ser corregido o registrado como decisión explícita.

**Dependencias:** Etapas 3, 4, 5 y 6. **Salida:** evidencia reproducible de cumplimiento.

**Estado:** Etapa 7 tiene pruebas automatizadas unitarias y MVC ejecutadas. La última ejecución registrada fue `mvnw.cmd test` con `BUILD SUCCESS`, 17 pruebas, 0 errores y 4 omitidas; las omitidas corresponden a integraciones condicionadas por variables locales ausentes (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `TEST_PASSWORD_HASH` y `MONGODB_URI`). No se ejecutaron nuevas pruebas para esta actualización. La colección Postman está preparada, pero Postman, DBeaver, CRUD HTTP real y MongoDB real siguen pendientes.

## 12. Etapa 8 — Revisión final y entrega

**Objetivo:** asegurar que el resultado sea evaluable, mantenible y coherente con los documentos rectores.

### Checklist de cierre

- [x] Ejecutar `mvnw.cmd test`: la ejecución histórica con MySQL registró 16 pruebas exitosas, 0 errores y 1 omitida por falta de `MONGODB_URI`; la última ejecución registrada sin variables locales terminó con 17 pruebas, 0 errores y 4 omitidas. Se requiere una ejecución local completa para cerrar las integraciones.
- [ ] Verificar que la aplicación inicia con la configuración documentada.
- [ ] Ejecutar la colección Postman completa.
- [ ] Revisar que estudiante y profesor respetan exactamente la matriz de permisos mediante API real.
- [ ] Revisar que la instalación local de MySQL contiene el dominio y la auditoría en `practigest`.
- [ ] Revisar que MongoDB solo se usa para la demostración independiente.
- [x] Verificar en código que no existen endpoints de auditoría, reportes, usuarios ni MongoDB dentro del CRUD.
- [x] Revisar nombres de paquetes, DTOs, servicios, repositorios y entidades.
- [x] Eliminar dependencias, archivos y configuraciones que no son necesarias para el alcance.
- [x] Actualizar la documentación técnica necesaria en `PLAN.md` y `MEMORY.md`.
- [ ] Preparar evidencia final de pruebas, Postman y criterios de la rúbrica después de ejecutar las verificaciones manuales.

**Estado:** Las verificaciones dirigidas de persistencia JPA, integridad referencial, herencia y rollback contra MySQL están completas. Etapa 8 queda abierta por la verificación de arranque documentada, la ejecución manual de Postman y DBeaver, la comprobación CRUD HTTP/auditoría completa y la demostración MongoDB. `README.md` documenta la instalación, ejecución, configuración y uso básico del proyecto.

### Criterio de entrega

El proyecto es entregable cuando:

- La API cumple RF-001 a RF-014 y RN-001 a RN-009.
- El profesor dispone del CRUD completo de prácticas.
- El estudiante puede crear y consultar solo sus prácticas.
- Las validaciones, auditoría y transacciones funcionan sobre MySQL.
- La demostración MongoDB es independiente y reproducible.
- El código respeta las capas y los repositorios son utilizados por los servicios.
- Las pruebas automatizadas y Postman cubren los flujos permitidos y rechazados.
- La documentación no promete capacidades no implementadas.

## 13. Correspondencia con la rúbrica

| Indicador de la rúbrica | Etapas principales | Evidencia esperada |
|---|---|---|
| CRUD de estudiantes según el enunciado | 3, 4 y 7 | Crear/leer propio y rechazos de actualizar/eliminar o de acceso ajeno. |
| CRUD de profesores | 2, 3, 4 y 7 | Repositorios, servicio y endpoints `POST`, `GET`, `PUT`, `DELETE`. |
| Código organizado y transacciones | 2, 4, 5 y 8 | Capas claras, `@Transactional`, pruebas y revisión final. |
| Comparación de bases de datos | Etapa 0 y documentos rectores | Tabla MySQL/PostgreSQL/MongoDB y decisión justificada. |
| Conexión relacional y no relacional | 1 y 6 | MySQL operativo y demostración MongoDB independiente con configuración externa. |
| Entidades, relaciones y herencia | 0 y 2 | Modelo JPA, cardinalidades, integridad referencial y estrategia aprobada. |
| Validaciones y auditoría | 5 y 7 | Casos inválidos rechazados y `AuditRecord` con cambios verificables. |
| Calidad del informe y documentación | 0 y 8 | BRIEF, ARCHITECTURE, PLAN y evidencia coherentes y sin duplicación innecesaria. |

## 14. Riesgos de implementación

| Riesgo | Impacto | Tratamiento en el plan |
|---|---|---|
| Falta la dependencia o un entorno disponible para MongoDB. | No se puede demostrar el indicador no relacional. | Incorporarla y verificarla únicamente en Etapa 6, de forma independiente. |
| No demostrar ambos perfiles con restricciones reales. | Incumplimiento de RF-001 a RF-006 y RN-001/RN-002. | Preparar usuarios locales y casos permitidos/rechazados en Etapas 3 y 7. |
| Auditoría incompleta o transacción inconsistente. | Incumplimiento de RF-014 y RNF-009. | Verificar `changes JSON`, eliminación física con auditoría conservada y rollback en Etapas 5 y 7. |

### Fuera del plan

No se implementarán frontend, microservicios, JWT obligatorio, reportes, notificaciones, administración avanzada de usuarios, sincronización entre bases, transacciones distribuidas, mensajería ni optimizaciones empresariales no exigidas.
