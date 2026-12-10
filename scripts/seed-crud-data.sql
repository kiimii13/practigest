-- Seed compartible de PractiGest.
-- Datos ficticios para demostración local. No contiene contraseñas ni hashes.
--
-- Requisito: ejecutar este archivo en la misma sesión MySQL después de definir:
-- SET @student_password_hash = '<hash bcrypt local para los estudiantes>';
-- SET @professor_password_hash = '<hash bcrypt local para el profesor>';
--
-- El esquema debe existir. Primero inicia la aplicación una vez con ddl-auto=update
-- o crea el esquema mediante tu procedimiento local.

CREATE DATABASE IF NOT EXISTS practigest
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE practigest;

START TRANSACTION;

SET @student_password_hash = NULLIF(@student_password_hash, '');
SET @professor_password_hash = NULLIF(@professor_password_hash, '');

-- Usuarios ficticios. El hash se entrega por la sesión local, nunca por GitHub.
INSERT INTO users (
    user_type,
    login_identifier,
    password_hash,
    full_name,
    email,
    phone,
    address,
    enabled,
    career
) VALUES
(
    'STUDENT',
    'student.one',
    @student_password_hash,
    'Camila Fernanda Soto Morales',
    'camila.soto@example.test',
    '555100001',
    'Pasaje Los Alerces 145, Santiago',
    TRUE,
    'Programacion'
),
(
    'STUDENT',
    'student.two',
    @student_password_hash,
    'Matias Alejandro Rojas Perez',
    'matias.rojas@example.test',
    '555100002',
    'Calle Los Robles 278, Santiago',
    TRUE,
    'Programacion'
),
(
    'PROFESSOR',
    'professor.one',
    @professor_password_hash,
    'Marcela Andrea Gonzalez Fuentes',
    'marcela.gonzalez@example.test',
    '555100003',
    'Av. Los Leones 890, Santiago',
    TRUE,
    NULL
) AS new
ON DUPLICATE KEY UPDATE
    password_hash = new.password_hash,
    full_name = new.full_name,
    email = new.email,
    phone = new.phone,
    address = new.address,
    enabled = new.enabled,
    career = new.career,
    user_type = new.user_type;

-- Empresas ficticias. La segunda permite probar el rechazo de un jefe de otra empresa.
INSERT INTO companies (name, address, phone, email)
SELECT
    'Soluciones Tecnologicas Andinas SpA',
    'Av. Providencia 1234, Santiago',
    '5622345678',
    'contacto@solucionesandinas.example.test'
WHERE NOT EXISTS (
    SELECT 1 FROM companies
    WHERE name = 'Soluciones Tecnologicas Andinas SpA'
);

INSERT INTO companies (name, address, phone, email)
SELECT
    'Servicios Digitales del Pacifico Ltda.',
    'Av. Brasil 456, Valparaiso',
    '5632212345',
    'contacto@digitalespacifico.example.test'
WHERE NOT EXISTS (
    SELECT 1 FROM companies
    WHERE name = 'Servicios Digitales del Pacifico Ltda.'
);

SET @company_one_id := (
    SELECT id FROM companies
    WHERE name = 'Soluciones Tecnologicas Andinas SpA'
    ORDER BY id LIMIT 1
);

SET @company_two_id := (
    SELECT id FROM companies
    WHERE name = 'Servicios Digitales del Pacifico Ltda.'
    ORDER BY id LIMIT 1
);

-- Jefes directos ficticios, cada uno asociado a su empresa.
INSERT INTO direct_bosses (full_name, email, phone, company_id)
SELECT
    'Rodrigo Esteban Munoz Silva',
    'rodrigo.munoz@example.test',
    '555100011',
    @company_one_id
WHERE NOT EXISTS (
    SELECT 1 FROM direct_bosses
    WHERE full_name = 'Rodrigo Esteban Munoz Silva'
      AND company_id = @company_one_id
);

INSERT INTO direct_bosses (full_name, email, phone, company_id)
SELECT
    'Daniela Paz Contreras Rojas',
    'daniela.contreras@example.test',
    '555100012',
    @company_two_id
WHERE NOT EXISTS (
    SELECT 1 FROM direct_bosses
    WHERE full_name = 'Daniela Paz Contreras Rojas'
      AND company_id = @company_two_id
);

SET @direct_boss_one_id := (
    SELECT id FROM direct_bosses
    WHERE full_name = 'Rodrigo Esteban Munoz Silva'
      AND company_id = @company_one_id
    ORDER BY id LIMIT 1
);

SET @direct_boss_two_id := (
    SELECT id FROM direct_bosses
    WHERE full_name = 'Daniela Paz Contreras Rojas'
      AND company_id = @company_two_id
    ORDER BY id LIMIT 1
);

SET @student_one_id := (
    SELECT id FROM users
    WHERE login_identifier = 'student.one'
    LIMIT 1
);

SET @student_two_id := (
    SELECT id FROM users
    WHERE login_identifier = 'student.two'
    LIMIT 1
);

SET @professor_id := (
    SELECT id FROM users
    WHERE login_identifier = 'professor.one'
      AND user_type = 'PROFESSOR'
    LIMIT 1
);

-- Práctica ficticia de demostración para cada estudiante.
-- La carga directa del seed no crea auditorías; las auditorías se generan por la API.
INSERT INTO internships (
    start_date,
    end_date,
    activities_description,
    student_id,
    company_id,
    direct_boss_id,
    supervisor_id,
    created_at,
    updated_at
)
SELECT
    '2026-01-05',
    '2026-02-27',
    'Apoyo en desarrollo y documentación de aplicaciones internas.',
    @student_one_id,
    @company_one_id,
    @direct_boss_one_id,
    @professor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM internships
    WHERE student_id = @student_one_id
      AND company_id = @company_one_id
      AND start_date = '2026-01-05'
      AND end_date = '2026-02-27'
);

INSERT INTO internships (
    start_date,
    end_date,
    activities_description,
    student_id,
    company_id,
    direct_boss_id,
    supervisor_id,
    created_at,
    updated_at
)
SELECT
    '2026-03-01',
    '2026-04-30',
    'Soporte de pruebas, inventario técnico y mejora de procesos digitales.',
    @student_two_id,
    @company_two_id,
    @direct_boss_two_id,
    @professor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM internships
    WHERE student_id = @student_two_id
      AND company_id = @company_two_id
      AND start_date = '2026-03-01'
      AND end_date = '2026-04-30'
);

COMMIT;

SELECT
    (SELECT id FROM users WHERE login_identifier = 'student.one') AS studentOneId,
    (SELECT id FROM users WHERE login_identifier = 'student.two') AS studentTwoId,
    (SELECT id FROM users WHERE login_identifier = 'professor.one') AS professorId,
    @company_one_id AS companyOneId,
    @company_two_id AS companyTwoId,
    @direct_boss_one_id AS directBossOneId,
    @direct_boss_two_id AS directBossTwoId,
    (SELECT id FROM internships
     WHERE student_id = @student_one_id
       AND start_date = '2026-01-05'
     ORDER BY id LIMIT 1) AS studentOneInternshipId,
    (SELECT id FROM internships
     WHERE student_id = @student_two_id
       AND start_date = '2026-03-01'
     ORDER BY id LIMIT 1) AS studentTwoInternshipId;
