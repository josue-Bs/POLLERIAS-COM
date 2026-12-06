USE pollerias_db;

CREATE TABLE IF NOT EXISTS empresas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    razon_social VARCHAR(150) NOT NULL,
    ruc VARCHAR(20) NOT NULL UNIQUE,
    activa BIT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS locales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    empresa_id BIGINT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    activo BIT(1) NOT NULL DEFAULT 1,

    CONSTRAINT fk_local_empresa
    FOREIGN KEY (empresa_id) REFERENCES empresas(id)
);

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(40) NOT NULL UNIQUE,
    descripcion VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    empresa_id BIGINT NOT NULL,
    local_id BIGINT NULL,
    rol_id BIGINT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL,
    activo BIT(1) NOT NULL DEFAULT 1,

    CONSTRAINT fk_usuario_empresa
    FOREIGN KEY (empresa_id) REFERENCES empresas(id),

    CONSTRAINT fk_usuario_local
    FOREIGN KEY (local_id) REFERENCES locales(id),

    CONSTRAINT fk_usuario_rol
    FOREIGN KEY (rol_id) REFERENCES roles(id)
);