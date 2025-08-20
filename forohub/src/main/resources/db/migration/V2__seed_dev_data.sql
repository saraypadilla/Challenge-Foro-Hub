-- Roles base
INSERT INTO roles (nombre) VALUES ('ROLE_USER')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO roles (nombre) VALUES ('ROLE_ADMIN')
ON CONFLICT (nombre) DO NOTHING;

-- Usuario demo
INSERT INTO usuarios (nombre, email, password)
VALUES ('Alice', 'alice@forohub.dev', '{noop}123456')   -- {noop} para Spring Security en memoria; cambia luego por hash BCrypt
ON CONFLICT (email) DO NOTHING;

-- Asignar ROLE_USER a Alice
INSERT INTO usuarios_roles (usuario_id, rol_id)
SELECT u.id, r.id
FROM usuarios u, roles r
WHERE u.email = 'alice@forohub.dev' AND r.nombre = 'ROLE_USER'
ON CONFLICT DO NOTHING;

-- Cursos demo
INSERT INTO cursos (nombre, categoria) VALUES
('Java', 'Backend'),
('Spring Boot', 'Backend')
ON CONFLICT (nombre) DO NOTHING;

-- Tópico demo (autor: Alice, curso: Spring Boot)
INSERT INTO topicos (titulo, mensaje, autor_id, curso_id)
SELECT 'Error con dependencia en Spring Boot',
       'Al crear el proyecto con Initializr me falla la compilación por versión de plugin.',
       u.id, c.id
FROM usuarios u, cursos c
WHERE u.email = 'alice@forohub.dev' AND c.nombre = 'Spring Boot'
ON CONFLICT DO NOTHING;

-- Respuesta demo
INSERT INTO respuestas (mensaje, autor_id, topico_id, solucion)
SELECT 'Revisa el plugin de maven-compiler y que Java sea 17 en el pom.',
       u.id, t.id, FALSE
FROM usuarios u, topicos t
WHERE u.email = 'alice@forohub.dev' AND t.titulo = 'Error con dependencia en Spring Boot'
ON CONFLICT DO NOTHING;
