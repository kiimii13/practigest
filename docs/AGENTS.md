# AGENTS.md — PractiGest

## 1. Fuente de verdad

Antes de modificar el proyecto, leer:

1. [`docs/BRIEF.md`](docs/BRIEF.md): alcance, requisitos y reglas de negocio.
2. [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md): arquitectura, modelo, endpoints y decisiones técnicas.
3. [`docs/PLAN.md`](docs/PLAN.md): orden de implementación, verificaciones y criterios de entrega.

No duplicar esos documentos aquí. Si existe una contradicción, detener la implementación afectada, registrar la decisión y conservar el alcance más específico del enunciado. La ambigüedad sobre el “CRUD del estudiante” requiere confirmación docente; mientras tanto, el estudiante solo crea y consulta sus propias prácticas.

## 2. Alcance obligatorio

- API REST Spring Boot, sin frontend ni vistas.
- Monolito por capas: `Controller`, `Service`, `Repository`, `Entity` y `DTO`.
- MySQL como única base principal del dominio y de la auditoría.
- MongoDB únicamente como demostración independiente de conexión no relacional.
- Docker y Docker Compose opcionales.
- No incorporar microservicios, colas, transacciones distribuidas, sincronización entre bases, reportes, notificaciones ni funcionalidades no aprobadas.

## 3. Convenciones de código

- Código, nombres de clases, métodos, variables, paquetes y endpoints en inglés.
- Documentación, comentarios técnicos y mensajes dirigidos al equipo en español.
- Usar nombres claros: `Internship`, `Student`, `Professor`, `DirectBoss`, `InternshipService`.
- Mantener la separación de capas definida en `ARCHITECTURE.md`.
- Los `Controller` reciben y devuelven DTOs; no exponer entidades JPA directamente.
- Los `Service` contienen casos de uso, reglas de negocio, autorización por propiedad y límites transaccionales.
- Los `Repository` solo encapsulan persistencia y consultas necesarias.
- Preferir inyección de dependencias y clases pequeñas; evitar abstracciones sin uso concreto.
- No introducir patrones, módulos o dependencias adicionales por anticipación.

## 4. Seguridad y permisos

- Usar Spring Security con el mecanismo aprobado; HTTP Basic es la alternativa inicial preferida.
- Aplicar `ROLE_STUDENT` y `ROLE_PROFESSOR`.
- El estudiante solo puede crear y consultar registros propios.
- El profesor puede crear en nombre de estudiantes, consultar todos, actualizar y eliminar.
- Verificar la propiedad de la práctica en `Service`, no solo en las rutas HTTP.
- Almacenar únicamente contraseñas codificadas.
- No incluir credenciales, hashes, tokens ni datos sensibles en código, logs, pruebas o documentación versionada.

## 5. Persistencia, validación y auditoría

- Mantener las entidades y relaciones del modelo aprobado en MySQL.
- Validar DTOs con Jakarta Bean Validation y aplicar en `Service` las reglas que requieren consultar entidades.
- Cumplir especialmente las reglas de fechas, existencia de relaciones y pertenencia de `DirectBoss` a `Company`.
- Usar `@Transactional` en escrituras que modifiquen la práctica y su `AuditRecord` en MySQL.
- Registrar como mínimo `actorId`, `occurredAt`, `action`, entidad afectada y cambios con `field`, `before` y `after`.
- Mantener MongoDB fuera del flujo de prácticas, auditoría y autorización.

## 6. Flujo de trabajo

- Seguir las etapas y dependencias de `docs/PLAN.md`; no saltar una verificación para avanzar.
- Antes de cambios de modelo, permisos o contrato HTTP, resolver las decisiones pendientes de la Etapa 0.
- Mantener cada cambio pequeño, compilable y verificable.
- Actualizar las pruebas de todos los comportamientos afectados.
- No modificar dependencias o herramientas sin justificar la necesidad y verificar compatibilidad con el `pom.xml`.
- No crear archivos o endpoints fuera del alcance sin una decisión documentada.

## 7. Verificación mínima

Antes de entregar un cambio:

- Ejecutar `mvnw test`.
- Probar el flujo modificado, incluidos permisos rechazados y validaciones inválidas.
- Verificar que la auditoría se genera en `CREATE`, `UPDATE` y `DELETE` y permanece consistente con MySQL.
- Ejecutar los escenarios correspondientes de Postman cuando cambie la API.
- Confirmar que no se exponen secretos ni entidades persistentes directamente.
- Revisar que el cambio mantiene coherencia con `BRIEF.md`, `ARCHITECTURE.md` y `PLAN.md`.

## 8. Definición de terminado

Un cambio está terminado solo cuando:

- Cumple el requisito o etapa que lo motivó.
- Respeta roles, reglas de negocio y límites de persistencia.
- Tiene pruebas o evidencia funcional proporcional al riesgo.
- Mantiene el proyecto compilable y organizado.
- No agrega complejidad ni funcionalidades ajenas al proyecto académico.
