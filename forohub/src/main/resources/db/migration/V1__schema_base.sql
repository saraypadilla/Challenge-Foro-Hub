-- Tipo ENUM para el estado del tópico
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'topico_status') THEN
        CREATE TYPE topico_status AS ENUM ('ABIERTO', 'CERRADO', 'RESUELTO', 'ELIMINADO');
    END IF;
END$$;

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(100)        NOT NULL,
    email           VARCHAR(255)        NOT NULL UNIQUE,
    password        VARCHAR(255)        NOT NULL,
    creado_en       TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    activo          BOOLEAN             NOT NULL DEFAULT TRUE
);

-- Tabla de roles (para seguridad básica)
CREATE TABLE IF NOT EXISTS roles (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(50)         NOT NULL UNIQUE -- p.ej. ROLE_USER, ROLE_ADMIN
);

-- Relación N a N: usuarios_roles
CREATE TABLE IF NOT EXISTS usuarios_roles (
    usuario_id      BIGINT              NOT NULL,
    rol_id          BIGINT              NOT NULL,
    PRIMARY KEY (usuario_id, rol_id),
    CONSTRAINT fk_ur_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_rol     FOREIGN KEY (rol_id)     REFERENCES roles(id)    ON DELETE CASCADE
);

-- Tabla de cursos
CREATE TABLE IF NOT EXISTS cursos (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(100)        NOT NULL UNIQUE,
    categoria       VARCHAR(100)        NOT NULL
);

-- Tabla de tópicos
CREATE TABLE IF NOT EXISTS topicos (
    id              BIGSERIAL PRIMARY KEY,
    titulo          VARCHAR(200)        NOT NULL,
    mensaje         TEXT                NOT NULL,
    fecha_creacion  TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    status          topico_status       NOT NULL DEFAULT 'ABIERTO',
    autor_id        BIGINT              NOT NULL,
    curso_id        BIGINT              NOT NULL,
    CONSTRAINT fk_topico_autor  FOREIGN KEY (autor_id) REFERENCES usuarios(id) ON DELETE RESTRICT,
    CONSTRAINT fk_topico_curso  FOREIGN KEY (curso_id) REFERENCES cursos(id)   ON DELETE RESTRICT,
    CONSTRAINT uq_topico_titulo_por_curso UNIQUE (titulo, curso_id)
);

-- Tabla de respuestas
CREATE TABLE IF NOT EXISTS respuestas (
    id              BIGSERIAL PRIMARY KEY,
    mensaje         TEXT                NOT NULL,
    fecha_creacion  TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    solucion        BOOLEAN             NOT NULL DEFAULT FALSE,
    autor_id        BIGINT              NOT NULL,
    topico_id       BIGINT              NOT NULL,
    CONSTRAINT fk_respuesta_autor  FOREIGN KEY (autor_id) REFERENCES usuarios(id) ON DELETE RESTRICT,
    CONSTRAINT fk_respuesta_topico FOREIGN KEY (topico_id) REFERENCES topicos(id) ON DELETE CASCADE
);

-- Índices útiles (claves foráneas y búsquedas comunes)
CREATE INDEX IF NOT EXISTS idx_topicos_autor   ON topicos(autor_id);
CREATE INDEX IF NOT EXISTS idx_topicos_curso   ON topicos(curso_id);
CREATE INDEX IF NOT EXISTS idx_respuestas_autor ON respuestas(autor_id);
CREATE INDEX IF NOT EXISTS idx_respuestas_topico ON respuestas(topico_id);

-- (Opcional) índice para búsquedas por título (prefix)
CREATE INDEX IF NOT EXISTS idx_topicos_titulo ON topicos (titulo);
