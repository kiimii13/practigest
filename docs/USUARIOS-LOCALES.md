# Usuarios locales de demostración

Este archivo documenta únicamente los usernames necesarios para la ejecución local. **Las contraseñas no se versionan**: cada integrante debe definirlas localmente y colocarlas solo en su entorno de Postman o en su instalación de MySQL.

| Username | Perfil | Contraseña |
|---|---|---|
| `student.one` | `STUDENT` | Definir localmente; no versionar |
| `student.two` | `STUDENT` | Definir localmente; no versionar |
| `professor.one` | `PROFESSOR` | Definir localmente; no versionar |

## Preparación

1. Ejecutar `scripts/seed-crud-data.sql` en la base local `practigest` después de definir los hashes BCrypt en la misma sesión MySQL; el script es público y no contiene credenciales.
2. Si se requieren contraseñas nuevas, generar sus hashes localmente con el `PasswordEncoder` de la aplicación y mantenerlos solo en MySQL/Postman local. No guardar el texto plano ni el hash en este archivo.
3. Completar `studentPassword` y `professorPassword` en un entorno local de Postman, sin exportarlo al repositorio.

La ausencia de contraseñas en este archivo es intencional y necesaria para que el proyecto pueda compartirse en GitHub sin exponer credenciales.
