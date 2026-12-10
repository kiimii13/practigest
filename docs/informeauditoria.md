      # Informe de auditoría — PractiGest

## Estado actual

PractiGest tiene implementadas las etapas 1 a 6: API REST Spring Boot por capas, persistencia MySQL, seguridad HTTP Basic, roles `STUDENT`/`PROFESSOR`, CRUD de prácticas, validaciones, auditoría transaccional y demostración aislada de MongoDB.

**Estado de entrega:** parcial. El código principal está implementado, pero faltan verificaciones funcionales finales para cerrar la rúbrica.

## Funcionalidades implementadas

- API REST bajo `/api/v1/internships`.
- Estudiante: crea y consulta sus propias prácticas.
- Profesor: crea para estudiantes, consulta, actualiza y elimina prácticas.
- DTOs de entrada/salida; no se exponen entidades JPA ni contraseñas.
- Validación de campos obligatorios y fechas.
- Validación de existencia de estudiante, empresa, jefe directo y supervisor.
- Validación de pertenencia del jefe directo a la empresa.
- HTTP Basic con `ROLE_STUDENT` y `ROLE_PROFESSOR`.
- Auditoría MySQL para `CREATE`, `UPDATE` y `DELETE`.
- `@Transactional` y rollback cuando falla la auditoría.
- Herencia JPA `SINGLE_TABLE` para estudiantes y profesores.
- MongoDB independiente mediante `ActivityEvent`, sin mezclarlo con el dominio.
- Colección Postman y script local de datos de prueba.

## Criterios de la rúbrica

| Criterio | Estado |
|---|---|
| CRUD de estudiante según el enunciado | Implementado en código; falta evidencia HTTP completa. |
| CRUD de profesor | Implementado en código; falta ejecución completa en Postman. |
| Arquitectura por capas y transacciones | Cumplido en código. |
| Comparación y selección de bases de datos | Cumplido documentalmente. |
| MySQL y relaciones JPA | Implementado; requiere repetir/ conservar evidencia local. |
| MongoDB independiente | Implementado; falta ejecutar la demostración real. |
| Validaciones y reglas de negocio | Implementadas; falta probar todos los escenarios negativos. |
| Auditoría y eliminación física | Implementadas; falta verificar filas en MySQL después de cada operación. |
| Documentación y evidencia final | Parcial; faltan resultados de Postman, DBeaver y MongoDB. |

La comparación usa la matriz de rúbrica de `docs/PLAN.md` y la matriz requisito–endpoint–prueba de `docs/ARCHITECTURE.md`.

## Pruebas realizadas y resultados

La última ejecución registrada fue:

```text
mvnw.cmd test
BUILD SUCCESS
Tests run: 17, Failures: 0, Errors: 0, Skipped: 4
```

Las pruebas unitarias, MVC y de contexto pasaron. Las cuatro pruebas omitidas correspondieron a integraciones condicionadas por variables locales de MySQL/MongoDB. **No se ejecutaron nuevas pruebas para generar este informe.**

También existe evidencia histórica documentada de pruebas dirigidas de persistencia JPA y rollback contra MySQL, pero el cierre actual todavía depende de repetir las verificaciones con el entorno local disponible.

## Pendientes

- Ejecutar el CRUD completo de estudiante y profesor mediante Postman.
- Verificar `401`, `403`, `400` y `404` en los escenarios negativos.
- Probar un jefe directo perteneciente a otra empresa.
- Consultar `internships` y `audit_records` después de `CREATE`, `UPDATE` y `DELETE`.
- Confirmar que `DELETE` elimina la práctica y conserva la auditoría.
- Ejecutar MongoDB con `MONGODB_URI`.
- Actualizar la evidencia y los conteos finales en `docs/PLAN.md`.

## Configuración local y ejecución

1. Instalar Java 21, MySQL y, opcionalmente, MongoDB.
2. Clonar el repositorio y usar `.env.example` como referencia. El proyecto no carga `.env` automáticamente: exportar las variables en el shell o configurarlas en el IDE:

   ```text
   DB_URL=jdbc:mysql://localhost:3306/practigest
   DB_USERNAME=<usuario-local>
   DB_PASSWORD=<contraseña-local>
   TEST_PASSWORD_HASH=<hash-bcrypt-local>
   MONGODB_URI=mongodb://localhost:27017/practigest-demo
   ```

3. Crear la base:

   ```sql
   CREATE DATABASE practigest CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

4. Desde la raíz iniciar Spring Boot una vez para que `ddl-auto=update` cree las tablas y luego detenerlo:

   ```bat
   mvnw.cmd spring-boot:run
   ```

5. En una sesión MySQL, definir hashes BCrypt generados localmente y cargar el seed compartible:

   ```sql
   SET @student_password_hash = '<hash-bcrypt-local>';
   SET @professor_password_hash = '<hash-bcrypt-local>';
   SOURCE scripts/seed-crud-data.sql;
   ```

   El script incluye dos estudiantes, un profesor, dos empresas, dos jefes directos y dos prácticas ficticias. No contiene contraseñas ni hashes.

6. Iniciar nuevamente la API, importar `postman/PractiGest.postman_collection.json` y completar sus variables con las contraseñas locales y los IDs devueltos por el seed.
7. Ejecutar en Postman los grupos `Profesor`, `Estudiante` y `Validaciones`; revisar `internships` y `audit_records` en MySQL/DBeaver.
8. No publicar contraseñas, hashes, tokens, URLs con credenciales, archivos `.env` ni la carpeta `local/`.

## Verificación para compartir en GitHub

- `.gitignore` excluye `local/`, `target/`, archivos `.env*` y artefactos `*classpath.txt`; `.env.example` sí está permitido.
- `scripts/seed-crud-data.sql` usa datos ficticios y variables de sesión para hashes locales.
- No fue posible verificar archivos ya versionados porque esta carpeta no contiene un repositorio Git inicializado; antes de publicar se debe revisar `git status` y el historial.

## Veredicto

El proyecto está cerca del cierre técnico, pero no debe declararse completo hasta obtener evidencia real de Postman, auditoría MySQL y MongoDB. No se implementaron funcionalidades nuevas; `README.md` documenta la configuración y ejecución del proyecto.
