# Architecture — PractiGest

## 1. Propósito y decisiones base

Este documento define la arquitectura objetivo de PractiGest a partir de `docs/BRIEF.md` y de la configuración real del proyecto. Está orientado a un proyecto académico: prioriza KISS, aprendizaje, trazabilidad y cumplimiento de la evaluación sobre capacidades empresariales.

La solución será una **aplicación monolítica por capas** que expone una API REST. MySQL será la única base de datos principal del dominio. MongoDB se utilizará solamente en una demostración independiente de conexión no relacional; no participará en las operaciones de prácticas, auditoría ni sincronización con MySQL.

### Línea base verificada

- Spring Boot `4.0.10` como parent Maven.
- Java `21`.
- Maven Wrapper y `pom.xml` existentes.
- Starters de JPA, Security, Validation, MVC y pruebas.
- Conector MySQL en alcance `runtime`.
- Lombok opcional, DevTools opcional y plugins de Spring Boot/compiler.
- Clase de arranque, entidades JPA, repositorios, servicios, controladores, DTOs, seguridad, auditoría y demostración MongoDB independiente.
- Docker y Docker Compose no forman parte del entorno soportado.

## 2. Arquitectura por capas

```mermaid
flowchart LR
    CLIENT[Postman / cliente HTTP] --> SECURITY[Spring Security]
    SECURITY --> CONTROLLER[Controller]
    CONTROLLER --> DTO[DTO + Jakarta Validation]
    DTO --> SERVICE[Service]
    SERVICE --> ENTITY[Entity + business rules]
    SERVICE --> REPOSITORY[Repository]
    REPOSITORY --> MYSQL[(MySQL)]
    SERVICE --> AUDIT[Audit service]
    AUDIT --> AUDIT_REPOSITORY[Audit repository]
    AUDIT_REPOSITORY --> MYSQL
    DEMO[Independent Mongo demo] --> MONGO[(MongoDB)]
    CONTROLLER --> ERROR[Central exception handler]
```

La demostración MongoDB está separada del flujo de prácticas. No existe una flecha entre MySQL y MongoDB porque no hay integración, sincronización ni transacción compartida.

### Responsabilidades

| Capa/componente | Responsabilidad | Límite |
|---|---|---|
| `Controller` | Recibir HTTP, invocar servicios, devolver DTOs y códigos de respuesta. | No contiene reglas de negocio ni accede directamente a repositorios. |
| `DTO` | Definir los datos de entrada/salida y aplicar Jakarta Bean Validation. | No reemplaza las validaciones que requieren consultar la base. |
| `Service` | Coordinar casos de uso, reglas de negocio, autorización por propiedad y transacciones. | No conoce detalles de serialización HTTP. |
| `Repository` | Persistir y consultar entidades MySQL mediante Spring Data JPA. | No autoriza actores ni construye respuestas HTTP. |
| `Entity` | Representar identidad, atributos, relaciones y restricciones del dominio. | No contiene lógica de transporte. |
| `Security` | Autenticar y autorizar por perfil. | No sustituye la verificación de propietario en el servicio. |
| `Audit service` | Registrar usuario, fecha y cambios de cada escritura del dominio. | No es un recurso público independiente. |
| `Exception handler` | Convertir errores de validación, negocio, seguridad y persistencia en respuestas controladas. | No oculta fallos inesperados. |
| `Mongo demo` | Probar de forma aislada una conexión y persistencia no relacional. | No recibe cambios de prácticas ni alimenta el dominio. |

## 3. Flujo de una operación de práctica

1. Spring Security autentica la solicitud y obtiene el perfil.
2. El `Controller` recibe el DTO y ejecuta validaciones de estructura.
3. El `Service` carga las entidades relacionadas desde MySQL.
4. El `Service` verifica permisos, fechas, existencia de relaciones y pertenencia del jefe a la empresa.
5. El `Service` persiste la práctica y su auditoría en una transacción MySQL.
6. El `Controller` devuelve un DTO o el error centralizado.

La demostración MongoDB se ejecuta por separado y no forma parte de este flujo.

## 4. Stack tecnológico y justificación

| Tecnología | Uso | Estado |
|---|---|---|
| Java `21` | Lenguaje y runtime objetivo. | Declarado en `pom.xml`. |
| Maven | Gestión del proyecto, dependencias y ciclo de construcción. | Maven Wrapper y `pom.xml` existentes. |
| Spring Boot `4.0.10` | Arranque y composición de la aplicación. | Declarado como parent. |
| `spring-boot-starter-webmvc` | API REST y serialización HTTP. | Declarado. |
| `spring-boot-starter-data-jpa` | Repositorios y acceso al modelo relacional. | Declarado. |
| Hibernate | Implementación ORM de JPA. | Incluido por JPA. |
| MySQL Connector/J | Conexión con MySQL. | Declarado en `runtime`. |
| `spring-boot-starter-security` | Autenticación y autorización. | Declarado. |
| `spring-boot-starter-validation` | Jakarta Bean Validation para entradas. | Declarado. |
| MongoDB | Demostración independiente no relacional. | Starter declarado y auto-configuración aislada en el perfil `mongodb`; la demostración se implementará después. |
| Lombok | Reducción opcional de código repetitivo. | Declarado como opcional. |
| DevTools | Apoyo opcional durante desarrollo. | Declarado como `runtime` opcional. |
| Starters de prueba | Pruebas esenciales de aplicación, JPA, Security, Validation y MVC. | Declarados en `test`. |
| `spring-boot-maven-plugin` | Empaquetado y ejecución Spring Boot. | Declarado sin versión propia. |
| `maven-compiler-plugin` | Compilación y procesamiento de Lombok. | Declarado sin versión propia. |

### Justificación

- Spring Boot cumple el requerimiento académico y permite mantener una sola aplicación.
- JPA/Hibernate y MySQL son adecuados para relaciones, claves foráneas e integridad referencial.
- Spring Security cubre la autenticación y autorización requerida sin agregar un sistema propio.
- Jakarta Bean Validation centraliza validaciones declarativas de entrada.
- MongoDB se limita a mostrar el uso de una base no relacional, sin introducir complejidad en el dominio.
- Maven mantiene el ciclo de construcción y las dependencias en el formato ya adoptado por el proyecto.

### Comparación de sistemas de bases de datos

| Sistema | Adecuación al problema | Limitaciones para este proyecto | Decisión |
|---|---|---|---|
| **MySQL** | Relacional, con claves foráneas, cardinalidades e integridad transaccional para prácticas y auditoría. | Requiere definir el esquema y las relaciones. | **Seleccionada como única base principal.** |
| **PostgreSQL** | También ofrece un modelo relacional robusto y capacidades similares para este dominio. | No es la base solicitada para la implementación y agregarla no aporta valor académico en este alcance. | No seleccionada. |
| **MongoDB** | Permite demostrar una conexión y persistencia documental no relacional. | No es la fuente adecuada para las relaciones principales ni debe integrarse con MySQL en este proyecto. | **Seleccionada solo para la demostración independiente.** |

La selección prioriza el requerimiento académico, la integridad del modelo y la menor complejidad operativa. No se incorporan más motores ni una estrategia de sincronización.

### Verificaciones dependientes del entorno

1. La base `practigest` y las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` deben existir en cada instalación local antes de ejecutar la aplicación.
2. Las pruebas de persistencia JPA, rollback y MongoDB están condicionadas a `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `TEST_PASSWORD_HASH` y `MONGODB_URI`.
3. La colección Postman y las consultas DBeaver deben ejecutarse contra las instalaciones locales al cierre.

## 5. Estructura de directorios y paquetes

Estructura objetivo; la implementación se completa por etapas según `docs/PLAN.md`.

```text
src/
├── main/
│   ├── java/com/practigest/
│   │   ├── PractigestApplication.java
│   │   ├── config/
│   │   │   └── SecurityConfig.java
│   │   ├── controller/
│   │   ├── dto/
│   │   │   ├── request/
│   │   │   └── response/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── entity/
│   │   ├── security/
│   │   ├── audit/
│   │   └── exception/
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/practigest/
        ├── controller/
        ├── service/
        ├── security/
        └── integration/
```

Nomenclatura de código en inglés: `Internship`, `Student`, `Professor`, `DirectBoss`, `InternshipService`, `InternshipRepository`.

No se agregan módulos, capas o paquetes sin una responsabilidad concreta.

## 6. Modelo de datos MySQL

MySQL contiene el dominio y la auditoría. Los tipos indicados son tipos conceptuales que se mapearán a columnas JPA/MySQL equivalentes. Todos los campos son obligatorios salvo donde se indique lo contrario.

| Entidad | Campos y tipos | Claves/relaciones |
|---|---|---|
| `User` | `id BIGINT`, `loginIdentifier VARCHAR(50)`, `passwordHash VARCHAR(255)`, `fullName VARCHAR(120)`, `email VARCHAR(150)`, `phone VARCHAR(30)`, `address VARCHAR(255)`, `enabled BOOLEAN`, `userType ENUM(STUDENT, PROFESSOR)`. | PK `id`; `loginIdentifier` único; base de `Student` y `Professor`. |
| `Student` | `career VARCHAR(100)`. | Hereda `User`; `career` es obligatorio para `STUDENT`. |
| `Professor` | Sin campos adicionales. | Hereda `User`; los datos del supervisor provienen de `User`. |
| `Company` | `id BIGINT`, `name VARCHAR(150)`, `address VARCHAR(255)`, `phone VARCHAR(30)`, `email VARCHAR(150)`. | PK `id`. |
| `DirectBoss` | `id BIGINT`, `fullName VARCHAR(120)`, `email VARCHAR(150)`, `phone VARCHAR(30)`, `companyId BIGINT`. | PK `id`; FK obligatoria a `Company`. |
| `Internship` | `id BIGINT`, `startDate DATE`, `endDate DATE`, `activitiesDescription TEXT`, `studentId BIGINT`, `companyId BIGINT`, `directBossId BIGINT`, `supervisorId BIGINT`, `createdAt DATETIME`, `updatedAt DATETIME`. | PK `id`; FKs obligatorias a `Student`, `Company`, `DirectBoss` y `Professor`. |
| `AuditRecord` | `id BIGINT`, `action ENUM(CREATE, UPDATE, DELETE)`, `entityName VARCHAR(50)`, `entityId BIGINT`, `actorId BIGINT`, `occurredAt DATETIME`, `changes JSON`. | PK `id`; FK de `actorId` a `User`; `entityId` no tiene FK a `Internship` para conservar auditoría tras el borrado físico. |

`User` usa `SINGLE_TABLE`: `Student` y `Professor` son subtipos conceptuales de la misma tabla y el discriminador `userType` obliga a un único perfil por usuario. No se agregan campos JSON ni columnas de datos agrupados; los atributos son explícitos para mantener KISS.

### Cardinalidades y reglas estructurales

| Relación | Cardinalidad | Regla |
|---|---:|---|
| `User` — `Student` | `1` a `0..1` | Cada usuario puede ser estudiante; el discriminador impide que también sea profesor. |
| `User` — `Professor` | `1` a `0..1` | Cada usuario puede ser profesor; el discriminador impide que también sea estudiante. |
| `Student` — `Internship` | `1` a `0..N` | Cada práctica pertenece exactamente a un estudiante. |
| `Company` — `Internship` | `1` a `0..N` | Cada práctica usa exactamente una empresa existente. |
| `Company` — `DirectBoss` | `1` a `0..N` | Cada jefe directo pertenece exactamente a una empresa. |
| `DirectBoss` — `Internship` | `1` a `0..N` | Cada práctica tiene exactamente un jefe directo y debe pertenecer a la empresa de esa práctica. |
| `Professor` — `Internship` | `1` a `0..N` | Cada práctica tiene exactamente un profesor supervisor. |
| `User` — `AuditRecord` | `1` a `0..N` | Un usuario puede ejecutar varias operaciones auditadas. |

Las FKs exigen que las entidades relacionadas existan. La pertenencia de `DirectBoss` a la empresa de la práctica se valida en `Service`; `endDate` debe ser posterior a `startDate`. No se define unicidad adicional para prácticas, empresas o jefes.

### Diagrama entidad-relación

```mermaid
erDiagram
    USER ||--o| STUDENT : "profile"
    USER ||--o| PROFESSOR : "profile"
    STUDENT ||--o{ INTERNSHIP : "owns"
    COMPANY ||--o{ INTERNSHIP : "hosts"
    COMPANY ||--o{ DIRECT_BOSS : "employs"
    DIRECT_BOSS ||--o{ INTERNSHIP : "assigned"
    PROFESSOR ||--o{ INTERNSHIP : "supervises"
    USER ||--o{ AUDIT_RECORD : "performs"

    USER {
        bigint id PK
        varchar loginIdentifier UK
        varchar passwordHash
        varchar fullName
        varchar email
        varchar phone
        varchar address
        boolean enabled
        enum userType
        varchar career "STUDENT only"
    }
    COMPANY {
        bigint id PK
        varchar name
        varchar address
        varchar phone
        varchar email
    }
    DIRECT_BOSS {
        bigint id PK
        varchar fullName
        varchar email
        varchar phone
        bigint companyId FK
    }
    INTERNSHIP {
        bigint id PK
        date startDate
        date endDate
        text activitiesDescription
        bigint studentId FK
        bigint companyId FK
        bigint directBossId FK
        bigint supervisorId FK
        datetime createdAt
        datetime updatedAt
    }
    AUDIT_RECORD {
        bigint id PK
        enum action
        varchar entityName
        bigint entityId
        bigint actorId FK
        datetime occurredAt
        json changes
    }
```

## 7. Herencia JPA

### Decisión: `SINGLE_TABLE`

`User` es la entidad base y `Student` y `Professor` sus subtipos conceptuales. Una columna discriminadora `user_type` distingue `STUDENT` y `PROFESSOR`.

Cada usuario tiene exactamente un perfil principal. Se selecciona `SINGLE_TABLE` porque la jerarquía es pequeña, requiere una identidad común y no justifica joins adicionales. No se implementan múltiples roles por usuario.

## 8. Persistencia y auditoría

### MySQL

MySQL es la única base principal para:

- Usuarios, estudiantes y profesores.
- Empresas y jefes directos.
- Prácticas y relaciones del dominio.
- Auditoría de creación, modificación y eliminación.

Los repositorios serán interfaces Spring Data JPA. Los servicios definirán las unidades de trabajo y usarán `@Transactional` en las escrituras que modifiquen la práctica y su auditoría.

### MongoDB independiente

MongoDB se utilizará únicamente para una demostración académica mínima que:

1. establezca la conexión con MongoDB;
2. escriba un documento de ejemplo `ActivityEvent`;
3. lea ese documento y compruebe el resultado.

La demostración se ejecutará como prueba o rutina técnica aislada, sin endpoint REST. El documento:

- No representa una auditoría oficial de la práctica.
- No se genera automáticamente desde las operaciones de MySQL.
- No contiene claves de sincronización ni relaciones con MySQL.
- No participa en autorización, validaciones ni transacciones del dominio.

No habrá transacciones distribuidas, outbox, reintentos, colas ni mecanismos de sincronización entre ambas bases.

## 9. Entorno local y configuración

MySQL se ejecutará localmente y será la única base principal del dominio y de la auditoría. La base de datos se llamará `practigest`.

La conexión se configurará exclusivamente mediante variables de entorno. El contrato de configuración será:

```text
DB_URL=jdbc:mysql://localhost:3306/practigest
DB_USERNAME=<usuario-local-de-mysql>
DB_PASSWORD=<contraseña-local-de-mysql>
```

`DB_URL` puede adaptarse al host o puerto de la instalación local, pero debe apuntar a la base `practigest`. Cada integrante creará sus propias variables después de clonar el repositorio; ningún valor con credenciales se incluirá en GitHub, `application.properties`, pruebas o documentación versionada.

MongoDB tendrá configuración separada en `application-mongodb.properties`, activable con el perfil `mongodb` y mediante `MONGODB_URI`. El perfil por defecto excluye las auto-configuraciones MongoDB, por lo que el arranque de MySQL no intenta conectarse a MongoDB. La demostración seguirá siendo independiente, sin propiedades mezcladas con MySQL ni participación en el flujo de prácticas.

No se utilizarán Docker ni Docker Compose. No se crea ni se documenta ningún archivo de orquestación.

## 10. Diseño de endpoints REST

El recurso principal es `internships`. No se agregan endpoints de reportes, notificaciones, administración de usuarios, auditoría ni MongoDB.

Base definitiva: `/api/v1/internships`.

| Método | Ruta | Estudiante | Profesor | Respuesta exitosa |
|---|---|---:|---:|---|
| `POST` | `/api/v1/internships` | Sí, propia | Sí, para un estudiante | `201 Created` con DTO creado. |
| `GET` | `/api/v1/internships` | Solo propias | Todas | `200 OK` con lista de DTOs. |
| `GET` | `/api/v1/internships/{id}` | Si le pertenece | Cualquier registro | `200 OK` con DTO. |
| `PUT` | `/api/v1/internships/{id}` | No | Sí | `200 OK` con DTO actualizado. |
| `DELETE` | `/api/v1/internships/{id}` | No | Sí | `204 No Content`; eliminación física. |

El cuerpo de `POST` contiene `companyId`, `directBossId`, `supervisorId`, `startDate`, `endDate` y `activitiesDescription`. El profesor debe enviar también `studentId`; el estudiante no lo envía y su identidad autenticada determina el propietario. `PUT` acepta los mismos campos salvo `studentId`, que no puede cambiarse.

Las respuestas de éxito usan DTOs y nunca exponen entidades JPA, contraseñas, hashes ni detalles de persistencia. `GET` no incorpora paginación ni filtros porque no son necesarios para el alcance académico.

`InternshipResponse` presenta `student`, `company`, `directBoss` y `supervisor` como objetos anidados con sus datos públicos del modelo. Se incluyen identificadores dentro de cada objeto para referencia, pero no se exponen `passwordHash` ni otras credenciales.

### Códigos HTTP y errores

| Situación | Código |
|---|---:|
| Solicitud válida | `200 OK`, `201 Created` o `204 No Content`, según la operación. |
| JSON, tipo o campo obligatorio inválido; fecha inválida | `400 Bad Request`. |
| Falta de autenticación | `401 Unauthorized`. |
| Rol insuficiente o acceso a práctica ajena | `403 Forbidden`. |
| Práctica o entidad relacionada inexistente | `404 Not Found`. |
| Conflicto con una restricción de persistencia | `409 Conflict`. |
| Error inesperado | `500 Internal Server Error`, sin detalles internos. |

Los errores usan un DTO uniforme con `timestamp`, `status`, `error`, `message` y `path`. No se publica información sensible ni excepciones de infraestructura.

## 11. Matriz de permisos

| Operación | Estudiante | Profesor |
|---|---:|---:|
| Crear práctica propia | ✅ | — |
| Crear práctica para un estudiante | — | ✅ |
| Listar prácticas propias | ✅ | — |
| Listar todas las prácticas | — | ✅ |
| Consultar detalle propio | ✅ | — |
| Consultar cualquier detalle | — | ✅ |
| Actualizar | ❌ | ✅ |
| Eliminar | ❌ | ✅ |
| Consultar auditoría | ❌ | ❌ |

Los permisos se comprueban por rol en Security y por propiedad del registro en Service. La matriz no se implementa confiando únicamente en el cliente.

### Matriz de trazabilidad requisito–endpoint–prueba

Los identificadores de prueba son propuestas para la implementación y la colección de Postman; no representan pruebas existentes todavía.

| Requisito | Endpoint/operación | Rol | Regla relacionada | Prueba propuesta |
|---|---|---|---|---|
| RF-001 | `POST /api/v1/internships` | `STUDENT` | RN-001 | `STUDENT_CREATE_OWN` |
| RF-002 | `GET /api/v1/internships` y `GET /{id}` | `STUDENT` | RN-001 | `STUDENT_READ_OWN` |
| RF-003 | `POST /api/v1/internships` | `PROFESSOR` | RN-002 | `PROFESSOR_CREATE_FOR_STUDENT` |
| RF-004 | `GET /api/v1/internships` y `GET /{id}` | `PROFESSOR` | RN-002 | `PROFESSOR_READ_ALL` |
| RF-005 | `PUT /api/v1/internships/{id}` | `PROFESSOR` | RN-002 | `PROFESSOR_UPDATE` |
| RF-006 | `DELETE /api/v1/internships/{id}` | `PROFESSOR` | RN-002 | `PROFESSOR_DELETE` |
| RF-007 | Campos de estudiante en `POST`; `PUT` por `PROFESSOR` | `STUDENT` / `PROFESSOR` | RN-006 | `STUDENT_DATA_VALIDATION` |
| RF-008 | Campos de práctica en `POST`; `PUT` por `PROFESSOR` | `STUDENT` / `PROFESSOR` | RN-003 / RN-006 | `INTERNSHIP_DATE_VALIDATION` |
| RF-009 | Referencia de empresa en `POST`; `PUT` por `PROFESSOR` | `STUDENT` / `PROFESSOR` | RN-005 / RN-006 | `COMPANY_REFERENCE_VALIDATION` |
| RF-010 | Referencia de `DirectBoss` en `POST`; `PUT` por `PROFESSOR` | `STUDENT` / `PROFESSOR` | RN-004 / RN-005 | `DIRECT_BOSS_COMPANY_VALIDATION` |
| RF-011 | Referencia de supervisor en `POST`; `PUT` por `PROFESSOR` | `STUDENT` / `PROFESSOR` | RN-005 / RN-006 | `SUPERVISOR_REFERENCE_VALIDATION` |
| RF-012 | Todas las rutas protegidas | `STUDENT` / `PROFESSOR` | RN-001 / RN-002 | `ROLE_AUTHORIZATION` |
| RF-013 | Validación de `POST`/`PUT` | `STUDENT` / `PROFESSOR` | RN-003 a RN-006 | `BUSINESS_RULE_VALIDATION` |
| RF-014 | `POST` por `STUDENT`/`PROFESSOR`; `PUT`/`DELETE` por `PROFESSOR` | `STUDENT` / `PROFESSOR` | RN-008 / RN-009 | `AUDIT_CREATE_UPDATE_DELETE` |

La matriz conecta el requisito con el punto de entrada, el permiso, la regla y la evidencia esperada sin crear endpoints adicionales.

## 12. Autenticación, autorización y seguridad

- Spring Security protegerá las rutas de prácticas mediante HTTP Basic.
- Los usuarios de prueba se cargarán en MySQL durante la preparación local; las credenciales se proporcionarán por variables o archivos no versionados.
- Los perfiles serán mutuamente excluyentes y se representarán como `ROLE_STUDENT` y `ROLE_PROFESSOR`.
- El estudiante solo puede crear y consultar prácticas cuyo propietario sea su identidad autenticada.
- El profesor puede crear en nombre de un estudiante, consultar todas, actualizar y eliminar físicamente cualquier práctica.
- Las reglas de propiedad se verifican en `Service`, incluso si la ruta ya exige un rol.
- Las contraseñas se almacenan únicamente como hash.
- Las credenciales de bases de datos se obtienen de propiedades o variables de entorno.
- No se crean endpoints de registro, emisión de JWT ni administración de cuentas.
- Las solicitudes sin credenciales responden `401`; las autenticadas sin permiso responden `403`.

## 13. Validaciones, auditoría y transacciones

### Validaciones

1. **DTO:** campos obligatorios, tipos, fechas ISO `YYYY-MM-DD`, longitudes del modelo y referencias numéricas mediante Jakarta Bean Validation.
2. **Service:** `endDate > startDate`, existencia de relaciones, `DirectBoss.companyId == Internship.companyId`, supervisor de tipo profesor y propiedad del estudiante.
3. **MySQL:** claves foráneas, nulabilidad y unicidad de `loginIdentifier`.

### Auditoría

Cada creación, modificación y eliminación debe guardar en MySQL un `AuditRecord` con:

- `actorId`: usuario que realizó la operación.
- `occurredAt`: fecha y hora UTC.
- `action`: `CREATE`, `UPDATE` o `DELETE`.
- `entityName` y `entityId`: entidad y registro afectados.
- `changes`: columna MySQL `JSON` con una lista de objetos `{ "field": "...", "before": ..., "after": ... }`.

En `CREATE`, `before` es `null`; en `DELETE`, `after` es `null`; en `UPDATE` solo se registran los campos modificados. Los valores conservan su tipo JSON cuando es posible y las fechas se serializan en ISO.

Ejemplo:

```json
[
  {"field": "endDate", "before": "2026-01-31", "after": "2026-02-15"},
  {"field": "activitiesDescription", "before": "A", "after": "B"}
]
```

La auditoría es interna y no tiene endpoint público. La práctica se elimina físicamente en `DELETE`, pero sus `AuditRecord` permanecen porque `entityId` no depende de una FK a la práctica.

### Transacciones

- `@Transactional` se aplicará en cada servicio de `CREATE`, `UPDATE` y `DELETE` que modifique la práctica y su auditoría.
- La transacción cubre únicamente MySQL.
- Si falla la auditoría, la operación principal debe revertirse.
- Las consultas pueden marcarse como solo lectura cuando corresponda.
- MongoDB queda fuera de estas transacciones y de todo caso de uso de prácticas.

## 14. Patrones y buenas prácticas

- **Arquitectura por capas:** mantiene responsabilidades claras.
- **Repository:** encapsula acceso a MySQL.
- **DTO:** evita exponer entidades JPA directamente.
- **Service:** coordina casos de uso, reglas y transacciones.
- **Inyección de dependencias:** favorece pruebas y bajo acoplamiento.
- **Manejo centralizado de excepciones:** unifica respuestas de error.
- **SOLID:** se aplica sin crear abstracciones que no resuelvan una necesidad real.
- **KISS:** no se incorporan CQRS, event sourcing, microservicios, mensajería, outbox ni un framework adicional de mapeo.

## 15. Decisiones de la Etapa 0

| ID | Decisión definitiva | Motivo |
|---|---|---|
| **AD-001** | Monolito por capas. | Cumple el encargo y reduce complejidad. |
| **AD-002** | MySQL como única base principal del dominio y la auditoría. | Asegura relaciones, claves e integridad referencial. |
| **AD-003** | HTTP Basic, perfiles mutuamente excluyentes y usuarios de prueba cargados localmente. | Es suficiente para Postman y evita crear administración de cuentas. |
| **AD-004** | `SINGLE_TABLE` para `User`, `Student` y `Professor`. | La jerarquía es pequeña y necesita una identidad común. |
| **AD-005** | Auditoría en MySQL con `changes JSON`, dentro de la misma transacción. | Mantiene trazabilidad y consistencia sin infraestructura adicional. |
| **AD-006** | Eliminación física de `Internship`; `AuditRecord` permanece. | Cumple la directriz y conserva la evidencia histórica. |
| **AD-007** | MongoDB solo conecta, escribe y lee un documento de demostración aislado. | Cumple el indicador no relacional sin contaminar el dominio. |
| **AD-008** | MySQL local con base `practigest` y variables de entorno; sin Docker ni Docker Compose. | Permite que cada integrante use su propia instalación al clonar el repositorio, sin credenciales versionadas. |
| **AD-009** | Pruebas mínimas de CRUD, permisos, validaciones, persistencia, auditoría y rollback. | Cubre el riesgo real y los criterios de aceptación sin probar infraestructura innecesaria. |

La Etapa 0 queda cerrada. No hay decisiones pendientes que bloqueen la Etapa 1.

### Riesgos académicos

| Riesgo | Consecuencia | Mitigación |
|---|---|---|
| No agregar la dependencia MongoDB requerida para la demostración. | Incumplimiento del indicador no relacional. | Resolver la dependencia antes de implementar la demo, sin mezclarla con el dominio. |
| No demostrar ambos perfiles con restricciones reales. | Incumplimiento de RF-001 a RF-006 y RN-001/RN-002. | Preparar usuarios de prueba y casos permitidos/rechazados en Postman. |
| Auditoría incompleta o sin usuario, fecha y cambios. | Incumplimiento de RF-014 y RNF-009. | Implementar `AuditRecord` en MySQL dentro de la transacción. |
| Omitir validaciones de relación o fechas. | Incumplimiento de RN-003 a RN-006. | Validar en DTO, Service y restricciones de MySQL. |

La arquitectura queda deliberadamente acotada al alcance del BRIEF. Cualquier funcionalidad adicional requiere actualizar primero ambos documentos.
