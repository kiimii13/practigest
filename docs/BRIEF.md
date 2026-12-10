# BRIEF — PractiGest

## 1. Identificación del proyecto

- **Nombre:** PractiGest.
- **Tipo:** proyecto académico de la Evaluación III de Desarrollo Web II, Ingeniería en Informática.
- **Propósito:** gestionar y realizar el seguimiento de las prácticas profesionales de estudiantes egresados de enseñanza media de un colegio técnico profesional.
- **Producto:** API REST demostrable mediante Postman, sin frontend ni vistas web.
- **Línea base verificada:** Spring Boot `4.0.10`, Java `21`, Maven, JPA, Security, Validation, MVC, conector MySQL y dependencias de prueba. El proyecto aún no contiene una implementación funcional del dominio ni una dependencia MongoDB.

## 2. Contexto y problemática

El colegio necesita centralizar la información de las prácticas profesionales y diferenciar las capacidades de estudiantes y profesores. La solución debe relacionar estudiante, práctica, empresa, jefe directo y profesor supervisor, con controles de acceso, validaciones y trazabilidad.

## 3. Objetivo general

Desarrollar una API REST monolítica por capas que permita gestionar prácticas profesionales mediante MySQL, aplicando control de acceso por roles, validaciones, reglas de negocio, auditoría y transacciones.

MongoDB se considerará únicamente como una demostración académica independiente de conexión no relacional. No participará en la operación del dominio ni se sincronizará con MySQL.

## 4. Objetivos específicos

1. Permitir que un estudiante registre y consulte exclusivamente sus propias prácticas.
2. Permitir que un profesor registre, consulte, actualice y elimine prácticas.
3. Gestionar la información del estudiante, la práctica, la empresa, el jefe directo y el profesor supervisor.
4. Mantener la información principal en MySQL mediante Spring Data JPA e Hibernate.
5. Demostrar de forma independiente una conexión no relacional con MongoDB para cumplir el indicador académico.
6. Aplicar autenticación, autorización por roles, Jakarta Bean Validation, reglas de negocio y manejo centralizado de excepciones.
7. Conservar auditoría de las operaciones de creación, modificación y eliminación.
8. Utilizar `@Transactional` donde corresponda para proteger la consistencia de MySQL y su auditoría.
9. Probar la API mediante pruebas automatizadas esenciales y demostraciones funcionales en Postman.

## 5. Alcance y exclusiones

### Incluido

- API REST para la gestión de prácticas profesionales.
- Perfiles de estudiante y profesor.
- CRUD de prácticas según los permisos de cada perfil.
- Datos relacionados de estudiante, empresa, jefe directo y profesor supervisor.
- MySQL como única base de datos principal del sistema.
- Demostración académica independiente de conexión con MongoDB.
- Spring Security, validaciones, reglas de negocio, auditoría, transacciones y excepciones centralizadas.
- Documentación técnica, pruebas automatizadas esenciales y pruebas funcionales en Postman.

### Excluido

- Frontend, vistas web y aplicaciones cliente propias.
- Microservicios, colas, transacciones distribuidas e integración entre MySQL y MongoDB.
- Reportes, notificaciones, administración avanzada de usuarios y funcionalidades no descritas en este documento.
- No se utilizarán Docker ni Docker Compose; el desarrollo usará la instalación local de MySQL de cada integrante.

## 6. Actores y perfiles de usuario

| Actor | Capacidades dentro del alcance |
|---|---|
| **Estudiante** | Registrar sus propias prácticas y consultar exclusivamente sus propios registros. No puede actualizar ni eliminar registros. |
| **Profesor** | Registrar prácticas en nombre de estudiantes, consultar todos los registros, actualizar información y eliminar registros incorrectos u obsoletos. |
| **Sistema** | Autenticar, autorizar, validar, persistir en MySQL, auditar y gestionar errores. |

La administración de cuentas y el alta inicial de usuarios no forman parte de las operaciones funcionales de la API. Deben existir usuarios de prueba para demostrar la autenticación.

## 7. Requerimientos funcionales

Los siguientes requerimientos son obligatorios según el enunciado y el alcance aprobado.

| ID | Requerimiento | Actor principal |
|---|---|---|
| **RF-001** | El sistema debe permitir a un estudiante registrar sus propias prácticas profesionales. | Estudiante |
| **RF-002** | El sistema debe permitir a un estudiante consultar exclusivamente sus propias prácticas. | Estudiante |
| **RF-003** | El sistema debe permitir a un profesor registrar prácticas en nombre de los estudiantes. | Profesor |
| **RF-004** | El sistema debe permitir a un profesor consultar todos los registros de prácticas. | Profesor |
| **RF-005** | El sistema debe permitir a un profesor actualizar la información de las prácticas. | Profesor |
| **RF-006** | El sistema debe permitir a un profesor eliminar registros incorrectos u obsoletos. | Profesor |
| **RF-007** | El sistema debe gestionar la información requerida del estudiante: nombre completo, carrera y datos personales. | Estudiante / Profesor |
| **RF-008** | El sistema debe gestionar la información requerida de la práctica: fecha de inicio, fecha de término y descripción de actividades. | Estudiante / Profesor |
| **RF-009** | El sistema debe gestionar la información requerida de la empresa: nombre, dirección, teléfono y datos relevantes. | Estudiante / Profesor |
| **RF-010** | El sistema debe gestionar la información del jefe directo, incluidos su nombre y datos de contacto, asociado a la empresa correspondiente. | Estudiante / Profesor |
| **RF-011** | El sistema debe gestionar la información del profesor supervisor responsable. | Profesor |
| **RF-012** | El sistema debe autenticar y autorizar las operaciones según los perfiles de estudiante y profesor. | Sistema |
| **RF-013** | El sistema debe validar los datos de entrada y aplicar las reglas de negocio definidas en este documento. | Sistema |
| **RF-014** | El sistema debe conservar trazabilidad de las operaciones de creación, modificación y eliminación, incluyendo usuario, fecha y cambios realizados. | Sistema |

### Nota de interpretación frente a la rúbrica

La situación problema detalla que el estudiante solo puede **agregar y leer** sus propias prácticas; la actualización y eliminación corresponden al profesor. La expresión “CRUD del perfil estudiante” en la rúbrica es ambigua y no modifica esta regla de negocio sin confirmación explícita del docente. La implementación y las pruebas deben demostrar esta separación de permisos.

## 8. Requerimientos no funcionales

La clasificación distingue obligaciones académicas de decisiones técnicas propuestas para implementarlas.

| ID | Requerimiento | Clasificación |
|---|---|---|
| **RNF-001** | La solución debe exponerse como API REST implementada con Spring Boot y no debe incluir frontend ni vistas web. | Obligatorio académico |
| **RNF-002** | La aplicación debe utilizar una arquitectura monolítica por capas con Controller, Service, Repository, Entity y DTO. | Obligatorio académico |
| **RNF-003** | La información principal debe persistirse en MySQL mediante Spring Data JPA e Hibernate. | Obligatorio académico |
| **RNF-004** | MongoDB debe utilizarse exclusivamente como demostración independiente de conexión y persistencia no relacional para el indicador académico. No debe integrarse ni sincronizarse con MySQL. | Obligatorio académico |
| **RNF-005** | La aplicación debe aplicar autenticación y autorización basada en roles mediante Spring Security. | Obligatorio académico |
| **RNF-006** | Las contraseñas no deben almacenarse en texto plano. | Obligatorio académico |
| **RNF-007** | Las entradas deben validarse mediante Jakarta Bean Validation y las reglas que requieren consultas deben validarse en el servicio. | Obligatorio académico |
| **RNF-008** | Las operaciones de escritura que correspondan deben utilizar límites transaccionales para preservar la consistencia de MySQL. | Obligatorio académico |
| **RNF-009** | Las operaciones de creación, modificación y eliminación deben generar una auditoría con usuario, fecha y cambios realizados. | Obligatorio académico |
| **RNF-010** | La conexión con MySQL y la demostración MongoDB deben configurarse mediante propiedades y variables de entorno, sin credenciales en el código. | Obligatorio académico |
| **RNF-011** | La solución debe incluir pruebas automatizadas esenciales y pruebas funcionales de la API mediante Postman. | Obligatorio académico |
| **RNF-012** | El código y la documentación técnica deben mantenerse organizados, legibles y mantenibles. | Obligatorio académico |

No se agregan requisitos de disponibilidad, escalabilidad, rendimiento empresarial, notificaciones, reportes o integración externa.

## 9. Reglas de negocio

### 9.1 Reglas exigidas por el enunciado

| ID | Regla |
|---|---|
| **RN-001** | Un estudiante solamente puede registrar y consultar sus propias prácticas. |
| **RN-002** | Un profesor puede administrar todas las prácticas. |
| **RN-003** | La fecha de término debe ser posterior a la fecha de inicio. |
| **RN-004** | El jefe directo debe pertenecer a la empresa asociada. |
| **RN-005** | Las entidades relacionadas deben existir antes de asociarse a una práctica. |
| **RN-006** | Los campos obligatorios deben validarse antes de persistir la información. |
| **RN-007** | Las contraseñas no pueden almacenarse en texto plano. |
| **RN-008** | Las operaciones de creación, modificación y eliminación deben conservar trazabilidad con usuario, fecha y cambios. |
| **RN-009** | La información principal y su auditoría crítica deben mantener consistencia transaccional dentro de MySQL. |

### 9.2 Reglas operativas cerradas

No se agregan reglas de negocio fuera del enunciado. Como decisiones operativas mínimas:

- `loginIdentifier` es único; no se define unicidad para prácticas, empresas o jefes porque el enunciado no la exige.
- `DELETE` elimina físicamente la práctica; sus `AuditRecord` permanecen en MySQL.
- La auditoría se conserva sin plazo de retención definido para no perder trazabilidad durante la evaluación.

Las reglas de fechas, existencia de relaciones, pertenencia de `DirectBoss` a `Company` y permisos de estudiante/profesor son obligatorias y se detallan en las secciones anteriores.

## 10. Requerimientos técnicos

### 10.1 Obligatorios por el encargo

- Java, Maven y Spring Boot como base de la API REST.
- Arquitectura monolítica por capas: Controller, Service, Repository, Entity y DTO.
- Spring Data JPA e Hibernate para la persistencia relacional.
- MySQL como única base de datos principal.
- MongoDB como demostración independiente de conexión no relacional.
- Entidades, relaciones, integridad referencial y una estrategia de herencia JPA documentada.
- Repositorios y operaciones CRUD de prácticas.
- Spring Security para autenticación y autorización basada en roles.
- Jakarta Bean Validation y reglas de negocio.
- Auditoría sencilla de creación, modificación y eliminación con usuario, fecha y cambios.
- `@Transactional` en los casos de uso de escritura que lo requieran.
- Manejo centralizado de excepciones.
- Pruebas automatizadas esenciales y pruebas funcionales con Postman.
- Configuración mediante propiedades y variables de entorno.

### 10.2 Línea base verificada

- Spring Boot `4.0.10`, declarado como parent de Maven.
- Java `21`.
- Dependencias declaradas: `spring-boot-starter-data-jpa`, `spring-boot-starter-data-mongodb`, `spring-boot-starter-security`, `spring-boot-starter-validation`, `spring-boot-starter-webmvc`, conector MySQL, Lombok, DevTools y starters de prueba.
- Plugins declarados: `spring-boot-maven-plugin` y `maven-compiler-plugin` con procesador de anotaciones Lombok.
- `application.properties` configura MySQL mediante `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`, usa `spring.jpa.hibernate.ddl-auto=update` y mantiene MongoDB aislado mediante `MONGODB_URI`.
- El proyecto contiene entidades, repositorios, servicios, controladores, DTOs, seguridad HTTP Basic, auditoría transaccional y una demostración MongoDB independiente. Las pruebas que requieren instalaciones locales permanecen condicionadas a sus variables de entorno.

### 10.3 Decisiones técnicas de la Etapa 0

- Usar HTTP Basic por simplicidad y facilidad de demostración en Postman.
- Cargar usuarios de prueba desde MySQL mediante datos locales de desarrollo; sus credenciales se entregan por variables o archivos no versionados.
- Usar herencia JPA `SINGLE_TABLE` con perfiles mutuamente excluyentes: cada usuario es estudiante o profesor.
- Mantener la auditoría crítica en MySQL dentro de la transacción de la operación.
- Representar `AuditRecord.changes` en una columna JSON de MySQL.
- Ejecutar eliminación física de `Internship`, conservando sus registros de auditoría.
- Mantener MongoDB aislado en una demostración de conexión, escritura y lectura, sin endpoints ni relación con el dominio.
- Usar MySQL local, con la base `practigest`, y configurar la conexión exclusivamente mediante variables de entorno.
- No incluir Docker ni Docker Compose. Cada integrante debe poder clonar el repositorio y utilizar su propia instalación local de MySQL sin modificar el código.

Estas decisiones cierran la Etapa 0 y no agregan funcionalidades al alcance.

## 11. Criterios generales de aceptación

- La API puede iniciarse y exponer operaciones REST sin frontend.
- Un estudiante autenticado puede crear una práctica propia y consultar únicamente sus registros; sus operaciones no permitidas son rechazadas.
- Un profesor autenticado puede crear en nombre de un estudiante, consultar todos los registros, actualizar y eliminar prácticas.
- Las solicitudes con campos obligatorios ausentes o fechas inválidas son rechazadas con errores controlados.
- No puede asociarse un jefe directo a una empresa distinta de la empresa de la práctica.
- No puede guardarse una práctica con entidades relacionadas inexistentes.
- Las credenciales no quedan almacenadas en texto plano.
- Las operaciones de creación, modificación y eliminación dejan auditoría con usuario, fecha y cambios.
- La práctica y su auditoría crítica mantienen consistencia transaccional en MySQL.
- La conexión MongoDB puede demostrarse de forma independiente, sin depender de MySQL ni modificar datos de prácticas.
- Las pruebas automatizadas esenciales y las pruebas de Postman cubren flujos permitidos y rechazados.

## 12. Restricciones y supuestos

### Restricciones

- El producto es una API REST; no se desarrollarán vistas web.
- MySQL local es la única base de datos principal del dominio.
- La base de datos debe llamarse `practigest`.
- La conexión se configura mediante variables de entorno; no se versionan usuarios, contraseñas ni URLs con credenciales.
- MongoDB no se integra ni sincroniza con MySQL y queda limitado a la demostración académica independiente.
- No se incorporarán microservicios, transacciones distribuidas ni funcionalidades fuera del alcance.
- Docker y Docker Compose no forman parte del entorno soportado.
- Las dependencias no se modifican como parte de esta actualización documental.

### Supuestos cerrados

- Cada integrante dispone de una instalación local de MySQL y crea/utiliza la base `practigest`.
- La configuración local se completa con variables como `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`; los valores concretos son propios de cada instalación y no se versionan.
- Existirán usuarios de prueba con perfiles `STUDENT` y `PROFESSOR`, cargados localmente sin credenciales versionadas.
- Los campos, tipos, cardinalidades, endpoints, códigos HTTP y pruebas mínimas quedan definidos en `docs/ARCHITECTURE.md` y `docs/PLAN.md`.
- La auditoría crítica se almacenará en MySQL dentro de la misma transacción que la operación de práctica.
- `DELETE` será físico y no eliminará la auditoría asociada.
- La demostración MongoDB será aislada y mínima: conectar, escribir un documento de ejemplo y leerlo.

## 13. Entregables esperados

- Aplicación Spring Boot con API REST funcional.
- Modelo JPA con entidades, relaciones, integridad referencial y herencia documentada.
- Persistencia principal en MySQL.
- Demostración independiente de conexión no relacional con MongoDB.
- Capas Controller, Service, Repository, Entity y DTO.
- Seguridad con autenticación y autorización por roles.
- Validaciones, reglas de negocio, transacciones, auditoría y manejo centralizado de excepciones.
- Pruebas automatizadas esenciales y pruebas funcionales en Postman.
- Documentación técnica y código organizado.

## 14. Decisiones de la Etapa 0

1. **Autenticación:** HTTP Basic; usuarios de prueba en MySQL mediante carga local no versionada.
2. **Permisos:** el estudiante solo crea y consulta sus propias prácticas; el profesor crea, consulta, actualiza y elimina cualquier práctica.
3. **Contrato HTTP:** `/api/v1/internships`, con `POST`, `GET`, `PUT` y `DELETE`, DTOs y códigos HTTP estándar definidos en `docs/ARCHITECTURE.md`.
4. **Modelo:** `User` usa `SINGLE_TABLE`; cada usuario tiene un único perfil, estudiante o profesor. Los campos, tipos y cardinalidades definitivos están en `docs/ARCHITECTURE.md`.
5. **Auditoría:** `AuditRecord` se almacena en MySQL; `changes` usa JSON con elementos `field`, `before` y `after`; la auditoría participa en la misma transacción.
6. **Eliminación:** la práctica se elimina físicamente; la auditoría permanece y no depende de una FK física a la práctica eliminada.
7. **Persistencia principal:** MySQL se ejecuta localmente, la base se llama `practigest` y la conexión usa variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).
8. **Portabilidad del equipo:** cada integrante clona el repositorio, usa su propia instalación local de MySQL y configura sus propias variables; no se incluyen credenciales en GitHub.
9. **MongoDB:** solo demostración independiente de conexión, escritura y lectura; sin endpoints, sincronización ni participación en el dominio.
10. **Entorno:** Docker y Docker Compose no se utilizarán.
11. **Pruebas:** se cubrirán CRUD, permisos, validaciones, persistencia, auditoría, rollback y la demostración MongoDB según la matriz de `docs/PLAN.md`.

La Etapa 0 queda cerrada. No quedan decisiones de alcance, modelo, permisos, contrato, persistencia, auditoría, eliminación, MongoDB o pruebas que bloqueen la Etapa 1.
