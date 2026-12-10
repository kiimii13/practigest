# PractiGest

API REST para gestionar prácticas profesionales de estudiantes de enseñanza media técnico-profesional.

El proyecto es académico y está implementado como un monolito Spring Boot por capas. No incluye frontend ni vistas web.

## Alcance

- Estudiantes: crean y consultan únicamente sus propias prácticas.
- Profesores: crean prácticas para estudiantes, consultan todas, actualizan y eliminan.
- MySQL: base principal del dominio y de la auditoría.
- MongoDB: demostración independiente de conexión, escritura y lectura; no participa en el CRUD ni en la auditoría.
- Seguridad HTTP Basic con roles `STUDENT` y `PROFESSOR`.
- Validación de entradas, reglas de negocio, auditoría transaccional y manejo centralizado de errores.

Las verificaciones manuales finales con Postman, DBeaver y MongoDB dependen de las instalaciones locales de cada integrante.

## Tecnologías

- Java 21
- Spring Boot 4.0.10
- Maven
- Spring MVC
- Spring Data JPA e Hibernate
- Spring Security
- Jakarta Bean Validation
- MySQL
- MongoDB, solo para la demostración independiente

## Requisitos previos

- Java 21.
- MySQL local.
- Maven Wrapper incluido (`mvnw` o `mvnw.cmd`).
- MongoDB local o remoto únicamente si se ejecutará la demostración MongoDB.
- Postman para las pruebas funcionales.

Docker y Docker Compose no forman parte del entorno soportado.

## Configuración local

### 1. Crear la base de datos

La base principal debe llamarse `practigest`:

```sql
CREATE DATABASE practigest CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

La aplicación usa `spring.jpa.hibernate.ddl-auto=update` para crear o actualizar las tablas durante el desarrollo local.

### 2. Definir variables de entorno

La aplicación requiere estas variables:

```text
DB_URL=jdbc:mysql://localhost:3306/practigest
DB_USERNAME=<usuario-local-de-mysql>
DB_PASSWORD=<contraseña-local-de-mysql>
```

PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/practigest"
$env:DB_USERNAME="<usuario-local-de-mysql>"
$env:DB_PASSWORD="<contraseña-local-de-mysql>"
```

No guardar contraseñas, hashes, tokens ni URLs con credenciales en el repositorio.

### 3. Cargar datos locales de demostración

Después de iniciar la aplicación una vez para crear el esquema, generar localmente hashes BCrypt para los usuarios de prueba y ejecutar `scripts/seed-crud-data.sql` en MySQL.

El script requiere definir en la misma sesión:

```sql
SET @student_password_hash = '<hash-bcrypt-local-del-estudiante>';
SET @professor_password_hash = '<hash-bcrypt-local-del-profesor>';
SOURCE scripts/seed-crud-data.sql;
```

Usuarios preparados por el script:

| Usuario | Rol |
|---|---|
| `student.one` | `STUDENT` |
| `student.two` | `STUDENT` |
| `professor.one` | `PROFESSOR` |

Las contraseñas se definen localmente. No están incluidas en el proyecto. Para más detalles, consultar [`docs/USUARIOS-LOCALES.md`](docs/USUARIOS-LOCALES.md).

## Ejecutar la aplicación

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

## API REST

Ruta base: `/api/v1/internships`

| Método | Ruta | Estudiante | Profesor |
|---|---|---:|---:|
| `POST` | `/api/v1/internships` | Crear propia | Crear para un estudiante |
| `GET` | `/api/v1/internships` | Consultar propias | Consultar todas |
| `GET` | `/api/v1/internships/{id}` | Consultar si le pertenece | Consultar cualquiera |
| `PUT` | `/api/v1/internships/{id}` | No permitido | Actualizar |
| `DELETE` | `/api/v1/internships/{id}` | No permitido | Eliminar físicamente |

Todas las rutas requieren autenticación HTTP Basic.

El cuerpo de `POST` incluye `companyId`, `directBossId`, `supervisorId`, `startDate`, `endDate` y `activitiesDescription`. El profesor también debe enviar `studentId`; el estudiante no lo envía porque se toma de su identidad autenticada. `PUT` no permite cambiar el estudiante propietario.

Respuestas de error principales:

- `400`: datos inválidos o fechas incorrectas.
- `401`: falta autenticación.
- `403`: rol insuficiente o acceso a una práctica ajena.
- `404`: práctica o entidad relacionada inexistente.
- `409`: conflicto de persistencia.

Las respuestas usan DTOs y no exponen entidades JPA, contraseñas ni hashes.

## Pruebas

Ejecutar la suite automatizada:

Windows:

```powershell
.\mvnw.cmd test
```

Linux/macOS:

```bash
./mvnw test
```

Las pruebas de persistencia MySQL, rollback y MongoDB requieren las variables locales correspondientes. La demostración MongoDB utiliza el perfil `mongodb` y `MONGODB_URI`:

```text
MONGODB_URI=mongodb://localhost:27017/practigest-demo
```

La cobertura funcional manual está preparada en [`postman/PractiGest.postman_collection.json`](postman/PractiGest.postman_collection.json). Completar allí las contraseñas e identificadores locales antes de ejecutar la colección.

## Arquitectura

El código se organiza en las capas `Controller`, `Service`, `Repository`, `Entity` y `DTO`. La autorización por propiedad se verifica en el servicio, y la práctica junto con su auditoría se persisten en una transacción MySQL.

```text
src/main/java/com/practigest/
├── config/       Configuración de seguridad
├── controller/   Endpoints REST
├── dto/          Objetos de entrada y salida
├── entity/       Entidades JPA del dominio
├── exception/    Errores y manejador centralizado
├── mongodb/      Demostración MongoDB aislada
├── repository/   Persistencia
└── service/      Casos de uso, reglas y auditoría
```

## Documentación

- [`docs/BRIEF.md`](docs/BRIEF.md): alcance, requisitos y reglas de negocio.
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md): arquitectura, modelo de datos y contrato HTTP.
- [`docs/PLAN.md`](docs/PLAN.md): etapas, verificaciones y criterios de entrega.
- [`docs/USUARIOS-LOCALES.md`](docs/USUARIOS-LOCALES.md): usuarios de demostración sin credenciales.
- [`docs/informeauditoria.md`](docs/informeauditoria.md): guía de configuración y revisión técnica.

## Fuera del alcance

No se incluyen frontend, microservicios, JWT obligatorio, reportes, notificaciones, administración avanzada de usuarios, sincronización entre MySQL y MongoDB, transacciones distribuidas, colas ni Docker.
