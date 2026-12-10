# Memory — PractiGest

## Contexto

PractiGest es un proyecto académico de Desarrollo Web II. El producto es una API REST Spring Boot para gestionar prácticas profesionales; no incluye frontend ni vistas.

Documentos de referencia:

- [`AGENTS.md`](AGENTS.md): reglas operativas del repositorio.
- [`docs/BRIEF.md`](docs/BRIEF.md): alcance, requisitos y reglas de negocio.
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md): arquitectura, modelo, endpoints y decisiones técnicas.
- [`docs/PLAN.md`](docs/PLAN.md): etapas, dependencias, verificaciones y evidencia de evaluación.

## Estado inicial registrado

- Spring Boot `4.0.10`, Java `21` y Maven.
- JPA, Security, Validation, MVC, MySQL y dependencias de prueba declaradas.
- Modelo JPA inicial y repositorios base creados; todavía no existen servicios, controladores ni seguridad implementada.
- Etapa 1 cerrada: MySQL usa `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`; MongoDB queda excluido por defecto y solo se configura en `application-mongodb.properties` con el perfil `mongodb`.
- `spring.jpa.hibernate.ddl-auto=update` permanece activo para el entorno local.

## Decisiones definitivas de la Etapa 0

- Arquitectura monolítica por capas: `Controller`, `Service`, `Repository`, `Entity` y `DTO`.
- MySQL local es la única base principal del dominio y de la auditoría.
- La base de datos se llama `practigest`.
- La conexión MySQL usa variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`); cada integrante usa sus propios valores locales.
- El repositorio debe poder clonarse desde GitHub y funcionar con la instalación local de MySQL de cada integrante.
- No se incluyen credenciales, contraseñas ni URLs con credenciales en GitHub.
- No se utilizarán Docker ni Docker Compose.
- MongoDB solo demuestra conexión, escritura y lectura de un documento independiente; no tiene endpoints, sincronización ni participación en prácticas o auditoría.
- HTTP Basic; usuarios de prueba en MySQL mediante carga local no versionada.
- El estudiante solo crea y consulta sus propias prácticas; el profesor crea, consulta, actualiza y elimina cualquier práctica.
- `User` usa `SINGLE_TABLE` con un perfil mutuamente excluyente: `STUDENT` o `PROFESSOR`.
- Los campos, tipos, nulabilidad y cardinalidades definitivos están en `docs/ARCHITECTURE.md`.
- El contrato es `/api/v1/internships` con DTOs, métodos REST estándar, códigos `200/201/204`, errores `400/401/403/404/409/500` y sin endpoints adicionales.
- `AuditRecord` permanece en MySQL; `changes` es una columna JSON con `field`, `before` y `after`.
- `CREATE`, `UPDATE` y `DELETE` de prácticas y auditoría usan la misma transacción MySQL.
- `DELETE` elimina físicamente la práctica; la auditoría permanece y no usa FK al registro eliminado.
- Las pruebas esenciales cubren CRUD, permisos, validaciones, persistencia, auditoría, eliminación física y rollback.
- Código y nombres técnicos en inglés; documentación y comunicación del equipo en español.

## Estado

La Etapa 0 está completada. La Etapa 1 quedó cerrada el 2026-12-07 con evidencia manual de Hikari conectado a MySQL local, JPA inicializado y `PractigestApplication` iniciada correctamente. MongoDB quedó aislado en `application-mongodb.properties` y el perfil `mongodb`; el perfil por defecto no intenta conectarse a MongoDB.

La implementación de las Etapas 2 a 6 quedó completada en código: entidades y repositorios JPA, seguridad HTTP Basic, DTOs, CRUD, validaciones, excepciones, auditoría transaccional y demostración MongoDB independiente. La ejecución histórica con MySQL y `TEST_PASSWORD_HASH` disponible registró 16 pruebas exitosas, 0 errores y 1 omitida por falta de `MONGODB_URI`, además de 3 pruebas dirigidas de persistencia y rollback exitosas. La última ejecución registrada, sin variables locales disponibles, terminó con `BUILD SUCCESS`, 17 pruebas, 0 errores y 4 omitidas. No se ejecutaron nuevas pruebas para esta actualización. No se versionaron credenciales.

## Próximo paso

Ejecutar las verificaciones manuales finales con instalaciones locales: cargar `scripts/seed-crud-data.sql` en MySQL, iniciar la API con `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`, ejecutar `postman/PractiGest.postman_collection.json`, revisar en DBeaver las filas de `internships` y `audit_records`, y ejecutar la prueba MongoDB con `MONGODB_URI`. La guía breve está en `docs/informeauditoria.md`, el seed público en `scripts/seed-crud-data.sql`, la guía de inicio en `README.md` y los usernames locales, sin contraseñas, en `docs/USUARIOS-LOCALES.md`. Permanecen pendientes el CRUD HTTP completo, la auditoría completa de `CREATE`/`UPDATE`/`DELETE` y MongoDB.

## Límites permanentes

No incorporar frontend, microservicios, JWT obligatorio, reportes, notificaciones, colas, transacciones distribuidas, sincronización entre bases ni optimizaciones empresariales no exigidas. Aplicar KISS y verificar cada cambio con pruebas o evidencia funcional proporcional al riesgo.
