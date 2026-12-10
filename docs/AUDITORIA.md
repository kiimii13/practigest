# Auditoría rápida — PractiGest

## Qué hace este repositorio

PractiGest es una API REST Spring Boot para gestionar prácticas profesionales con MySQL, seguridad HTTP Basic, roles de estudiante/profesor, validaciones, auditoría transaccional y una demostración independiente de MongoDB. El alcance evaluado es académico: ejecución local con MySQL/MongoDB y demostración mediante Postman; no se evaluó carga de producción.

## Dictamen ejecutivo

**Estado: implementado en código, pero todavía no cerrado para la rúbrica.** Las etapas 1 a 6 están representadas en el código y la colección Postman existe. La evidencia final que falta es principalmente de ejecución real: CRUD HTTP con ambos roles, permisos, auditoría en MySQL, eliminación física, escenario de jefe de otra empresa, MongoDB y comprobación final en DBeaver.

La ejecución realizada durante esta auditoría fue:

```text
cmd.exe /c mvnw.cmd test
BUILD SUCCESS
Tests run: 17, Failures: 0, Errors: 0, Skipped: 4
```

Los cuatro casos omitidos son integraciones condicionadas por variables de entorno. En este entorno no estaban definidas `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `TEST_PASSWORD_HASH` ni `MONGODB_URI`. Por tanto, el resultado demuestra que las pruebas unitarias, MVC y de contexto pasan, pero **no demuestra la persistencia real ni MongoDB en esta ejecución**.

## Alcance revisado

- `docs/BRIEF.md`: requisitos, reglas de negocio y criterios de aceptación.
- `docs/ARCHITECTURE.md`: modelo, endpoints, permisos, auditoría y matriz de trazabilidad.
- `docs/PLAN.md`: estados de las etapas, pruebas mínimas y criterios de cierre.
- `src/main/java`: entidades, servicios, controlador, seguridad, excepciones y MongoDB.
- `src/test/java`: pruebas unitarias, MVC e integraciones condicionadas.
- `postman/PractiGest.postman_collection.json` y `scripts/seed-crud-data.sql`.

## Hallazgos prioritarios

### Debe corregirse antes de declarar completa la rúbrica

1. **Las pruebas de integración reales están omitidas en la ejecución actual** (`src/test/java/com/practigest/integration/*`)
   - **Qué es:** persistencia JPA, rollback y MongoDB dependen de variables de entorno y no se ejecutaron en esta auditoría.
   - **Problema:** `BUILD SUCCESS` con cuatro omitidas no equivale a verificar MySQL, auditoría ni MongoDB.
   - **Acción mínima:** definir las variables locales sin versionarlas, ejecutar nuevamente `mvnw.cmd test` y conservar el resultado; la prueba MongoDB requiere además `MONGODB_URI`.
   - **Si se omite:** la entrega puede fallar al demostrar las conexiones y la consistencia transaccional exigidas.

2. **La colección Postman no tiene aserciones de resultado** (`postman/PractiGest.postman_collection.json:122-132,273-283`)
   - **Qué es:** los scripts existentes solo guardan IDs después de un `201`; no hay `pm.test` que compruebe `201`, `200`, `204`, `400`, `401`, `403`, `404`, cuerpos ni ausencia posterior al `DELETE`.
   - **Problema:** los nombres de las solicitudes describen el resultado esperado, pero no generan evidencia reproducible por sí solos.
   - **Acción mínima:** ejecutar cada solicitud y registrar sus resultados; preferiblemente agregar aserciones de estado y de campos críticos a la colección, sin incluir credenciales.
   - **Si se omite:** Postman queda como guía manual, no como evidencia verificable de los escenarios de la rúbrica.

3. **No está demostrada por API la matriz completa de permisos y CRUD** (`docs/PLAN.md:267-285`)
   - **Qué es:** el código implementa `POST`, `GET`, `PUT` y `DELETE` en `InternshipController`, y las pruebas unitarias/MVC cubren partes del comportamiento.
   - **Problema:** falta ejecutar contra MySQL el flujo completo: estudiante crea y lee lo propio; estudiante no lee lo ajeno ni actualiza/elimina; profesor crea para otro estudiante, lista, consulta, actualiza y elimina.
   - **Acción mínima:** ejecutar la colección en el orden indicado y guardar evidencia de cada código HTTP y respuesta.
   - **Si se omite:** no queda probado el requisito central RF-001 a RF-006 mediante el canal evaluado, que es Postman.

4. **La auditoría `CREATE`/`UPDATE`/`DELETE` no tiene evidencia final en MySQL** (`src/main/java/com/practigest/service/InternshipService.java:52-132`, `docs/PLAN.md:273-275`)
   - **Qué es:** `InternshipService` llama a `AuditService` dentro de métodos `@Transactional` y registra cambios con `field`, `before` y `after`.
   - **Problema:** falta comprobar en `audit_records` el actor, fecha, acción, entidad, ID y JSON de cambios después de las tres operaciones; también falta comprobar que la práctica desaparece y su auditoría permanece después de `DELETE`.
   - **Acción mínima:** después de cada operación consultar `internships` y `audit_records` en DBeaver/MySQL, documentando las filas resultantes.
   - **Si se omite:** RF-014, RNF-009 y la aceptación de eliminación física quedan sin evidencia funcional.

5. **MongoDB está implementado, pero no demostrado** (`src/test/java/com/practigest/integration/MongoDemoIntegrationTest.java:18-38`, `docs/PLAN.md:244-257`)
   - **Qué es:** existe `ActivityEvent`, repositorio y prueba aislada bajo el perfil `mongodb`.
   - **Problema:** la prueba fue omitida por falta de `MONGODB_URI`; no hay evidencia de conectar, guardar, leer y eliminar el documento.
   - **Acción mínima:** definir `MONGODB_URI`, ejecutar `mvnw.cmd test -Dspring.profiles.active=mongodb` o la prueba dirigida y conservar el resultado separado del CRUD MySQL.
   - **Si se omite:** queda incompleto el indicador de conexión no relacional.

### Debe completarse para que la evidencia cubra todos los casos

6. **El escenario de jefe de otra empresa ya está preparado, pero no verificado** (`scripts/seed-crud-data.sql:75-169`)
   - **Qué es:** el seed público crea dos empresas y un jefe directo asociado a cada una.
   - **Problema:** todavía falta ejecutar una solicitud con una empresa y el jefe de la otra para demostrar el rechazo HTTP.
   - **Acción mínima:** cargar el seed, usar `companyOneId`, `companyTwoId`, `directBossOneId` y `directBossTwoId`, y ejecutar el `POST`/`PUT` inválido esperando `400`.
   - **Si se omite:** RN-004 y `DIRECT_BOSS_COMPANY_VALIDATION` quedan preparados en datos y código, pero sin evidencia funcional.

7. **La cobertura negativa de Postman es incompleta** (`postman/PractiGest.postman_collection.json:415-480`)
   - **Qué es:** actualmente hay escenarios para `401`, `403`, fecha inválida y empresa inexistente.
   - **Problema:** no se ve un escenario dedicado a campos obligatorios ausentes, jefe de otra empresa, supervisor inexistente, estudiante inexistente ni verificación posterior al borrado.
   - **Acción mínima:** añadir o ejecutar esos casos con respuestas `400`/`404` según corresponda y asociarlos a los IDs de la matriz de trazabilidad.
   - **Si se omite:** la cobertura Postman no representa todos los casos inválidos definidos en `BRIEF.md` y `ARCHITECTURE.md`.

8. **La evidencia automatizada de extremo a extremo es menor que la cobertura declarada** (`src/test/java/com/practigest/controller/InternshipControllerSecurityTest.java:44-72`, `src/test/java/com/practigest/service/InternshipServiceTest.java:47-120`)
   - **Qué es:** hay pruebas de contexto, servicio, validación, serialización de auditoría, `401` y un `403` de `PUT`.
   - **Problema:** no hay una prueba HTTP con persistencia real que cubra los cinco endpoints y ambos perfiles; la propia `docs/PLAN.md:267-274` mantiene esos casos pendientes.
   - **Acción mínima:** la colección Postman puede ser la evidencia funcional principal, pero debe ejecutarse completa y quedar acompañada por consultas MySQL; no es necesario agregar capas nuevas.
   - **Si se omite:** un cambio en el mapeo HTTP, autenticación o transacción podría pasar las pruebas unitarias sin detectarse.

### Documentación que debe actualizarse al cerrar la ejecución

9. **Hay afirmaciones históricas que pueden confundirse con el estado actual** (`docs/BRIEF.md:9`, `docs/ARCHITECTURE.md:78`, `docs/PLAN.md:294,302-314`)
   - **Qué es:** `BRIEF.md` conserva la línea base inicial que decía que no había dominio funcional ni MongoDB; `ARCHITECTURE.md` aún describe la demo MongoDB como algo que se implementará después; `PLAN.md` conserva resultados anteriores de 16 pruebas y una omitida.
   - **Problema:** el lector puede interpretar que la documentación contradice el código o que los conteos antiguos son la verificación actual.
   - **Acción mínima:** al terminar las pruebas manuales, marcar esas frases como línea base histórica o actualizarlas y registrar los conteos realmente obtenidos, sin prometer pruebas no ejecutadas.
   - **Si se omite:** baja la calidad del informe y se debilita la trazabilidad ante la evaluación.

## Comparación con la rúbrica
La comparación usa la correspondencia con la rúbrica de `docs/PLAN.md:329-340` y la matriz requisito–endpoint–prueba de `docs/ARCHITECTURE.md:344-365`.


| Indicador | Estado actual | Evidencia disponible | Falta para cerrarlo |
|---|---|---|---|
| CRUD de estudiantes según el enunciado | Parcial | Controller, service, DTOs, pruebas de propiedad y colección Postman | Ejecutar `POST`/`GET` propios y rechazos de acceso ajeno, `PUT` y `DELETE` en API real. |
| CRUD de profesores | Parcial | Endpoints, service, repositorios y solicitudes Postman | Ejecutar `POST`, `GET`, `PUT`, `DELETE`; comprobar `204` y ausencia posterior. |
| Código organizado y transacciones | Parcial alto | Capas separadas y `@Transactional`; rollback condicional documentado | Repetir la verificación con entorno disponible y dejar evidencia final. |
| Comparación de bases de datos | Cumplido documentalmente | Tabla y decisión en `ARCHITECTURE.md` | No falta código; mantener la documentación consistente. |
| Conexión relacional y no relacional | Parcial | Configuración MySQL/Mongo y pruebas condicionadas | Ejecutar MySQL y MongoDB sin omisiones. |
| Entidades, relaciones y herencia | Implementado; evidencia actual incompleta | Entidades JPA, FKs y `SINGLE_TABLE`; pruebas de integración condicionadas | Ejecutar las pruebas contra MySQL en este estado del repositorio. |
| Validaciones y auditoría | Parcial | Bean Validation, reglas de servicio, auditoría y rollback implementados | Probar jefe de otra empresa y verificar filas de auditoría para las tres operaciones. |
| Calidad del informe y documentación | Parcial | `BRIEF.md`, `ARCHITECTURE.md`, `PLAN.md` | Corregir estados históricos y agregar evidencia final de Postman/DBeaver/MongoDB. |

## Lista de pendientes para completar la rúbrica

### Prioridad 0 — bloqueadores de cierre

- [ ] Preparar MySQL local con base `practigest` y cargar `scripts/seed-crud-data.sql`.
- [ ] Definir `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `TEST_PASSWORD_HASH` fuera del repositorio.
- [ ] Iniciar la API con esa configuración y comprobar que arranca.
- [ ] Completar en Postman las contraseñas reales y los IDs de la base local.
- [ ] Ejecutar el flujo positivo del profesor: crear, listar, consultar, actualizar y eliminar.
- [ ] Ejecutar el flujo positivo del estudiante: crear y consultar solo sus prácticas.
- [ ] Ejecutar los rechazos: sin credenciales, rol insuficiente, práctica ajena, validación inválida y referencias inexistentes.
- [ ] Usar las dos empresas y jefes del seed para probar el jefe incompatible.
- [ ] Consultar `internships` y `audit_records` en MySQL después de `CREATE`, `UPDATE` y `DELETE`.
- [ ] Comprobar que `DELETE` elimina la práctica y conserva sus auditorías.
- [ ] Ejecutar `mvnw.cmd test` con las variables MySQL disponibles y sin pruebas omitidas por falta de configuración.
- [ ] Definir `MONGODB_URI` y ejecutar la demostración independiente de conexión, escritura y lectura.

### Prioridad 1 — evidencia y trazabilidad

- [ ] Agregar aserciones `pm.test` a los casos Postman o conservar un registro equivalente de cada resultado HTTP.
- [ ] Añadir/verificar en Postman campos obligatorios ausentes, supervisor inexistente, estudiante inexistente, jefe de otra empresa y consulta posterior al `DELETE`.
- [ ] Actualizar `docs/PLAN.md` con los conteos reales y marcar las etapas 7 y 8 como cerradas solo después de las verificaciones.
- [ ] Aclarar en `docs/BRIEF.md` y `docs/ARCHITECTURE.md` qué texto corresponde a la línea base inicial y qué está implementado actualmente.
- [ ] Incorporar al informe final la evidencia de Postman, DBeaver/MySQL y MongoDB, sin incluir credenciales ni hashes.

## Verificaciones positivas observadas

- La aplicación mantiene separación Controller–Service–Repository–Entity–DTO.
- El controlador devuelve DTOs y no expone entidades JPA directamente.
- `InternshipService` aplica autorización por propiedad y rol en el servicio.
- Las operaciones de escritura están anotadas con `@Transactional`.
- La respuesta de práctica no contiene `passwordHash`.
- MongoDB está separado del flujo de prácticas y auditoría.
- El `.gitignore` excluye `local/` y archivos de configuración local.

## Veredicto

El proyecto está **cerca del cierre técnico**, pero **no debe presentarse como rúbrica completa todavía**. La primera acción es ejecutar el entorno local completo: MySQL + API + Postman + consultas de auditoría; después ejecutar MongoDB y actualizar los documentos con resultados reales.

## No verificado

No se ejecutaron Postman, la API contra MySQL, consultas DBeaver ni la prueba real de MongoDB porque las variables de entorno locales no estaban disponibles. No se auditó rendimiento de producción, Docker ni frontend porque están fuera del alcance aprobado.
