-- ================================================================
-- SCRIPT DE BASE DE DATOS - Pluvio
-- Motor: PostgreSQL
-- Ejecutar ANTES de iniciar Spring Boot por primera vez
-- ================================================================

-- 1. Crear la base de datos (desde psql como superusuario)
-- CREATE DATABASE mi_pluviometro;
-- \c mi_pluviometro

-- ================================================================
-- NOTA: Con spring.jpa.hibernate.ddl-auto=update
-- Hibernate crea y actualiza las tablas automáticamente al iniciar.
-- Este script es de referencia o para crear las tablas manualmente.
-- ================================================================

-- 2. Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id                  BIGSERIAL        PRIMARY KEY,
    nombre              VARCHAR(100)     NOT NULL,
    email               VARCHAR(150)     NOT NULL UNIQUE,
    password            VARCHAR(255)     NOT NULL,
    rol                 VARCHAR(20)      NOT NULL DEFAULT 'USER'
                            CHECK (rol IN ('USER', 'ADMIN')),
    fecha_creacion      TIMESTAMP        NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP        NOT NULL DEFAULT NOW()
);

-- 3. Tabla de puntos de monitoreo (pluviometros)
CREATE TABLE IF NOT EXISTS punto_monitoreo (
    id                  BIGSERIAL        PRIMARY KEY,
    nombre              VARCHAR(100)     NOT NULL,
    tipo                VARCHAR(50)      NOT NULL,
    key                 VARCHAR(100)     NOT NULL UNIQUE,
    latitud             DOUBLE PRECISION NOT NULL,
    longitud            DOUBLE PRECISION NOT NULL,
    fecha_creacion      TIMESTAMP        NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP        NOT NULL DEFAULT NOW(),
    usuario_id          BIGINT           NOT NULL
                            REFERENCES usuarios(id) ON DELETE CASCADE
);

-- 4. Tabla de datos climáticos (lecturas)
CREATE TABLE IF NOT EXISTS datos_clima (
    id               BIGSERIAL        PRIMARY KEY,
    valor            DOUBLE PRECISION NOT NULL,
    fecha_registro   TIMESTAMP        NOT NULL DEFAULT NOW(),
    pluviometro_id   BIGINT           NOT NULL
                         REFERENCES punto_monitoreo(id) ON DELETE CASCADE
);

-- 5. Índices
CREATE INDEX IF NOT EXISTS idx_punto_monitoreo_usuario ON punto_monitoreo(usuario_id);
CREATE INDEX IF NOT EXISTS idx_punto_monitoreo_key     ON punto_monitoreo(key);
CREATE INDEX IF NOT EXISTS idx_datos_clima_pluvio      ON datos_clima(pluviometro_id);
CREATE INDEX IF NOT EXISTS idx_datos_clima_fecha       ON datos_clima(fecha_registro);
CREATE INDEX IF NOT EXISTS idx_usuarios_email          ON usuarios(email);

-- ================================================================
-- VERIFICACIÓN: ejecutar para confirmar que las tablas existen
-- ================================================================
-- SELECT table_name FROM information_schema.tables
-- WHERE table_schema = 'public'
-- ORDER BY table_name;
