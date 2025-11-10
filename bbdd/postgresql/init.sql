ALTER DATABASE "UDIPSAI-CITAS-PROD" SET timezone TO 'America/Guayaquil';

DROP TABLE IF EXISTS roles CASCADE;
DROP TABLE IF EXISTS areas CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;
DROP TABLE IF EXISTS usuarios_roles CASCADE;
DROP TABLE IF EXISTS usuarios_areas CASCADE;
DROP TABLE IF EXISTS admins CASCADE;
DROP TABLE IF EXISTS secretarias CASCADE;
DROP TABLE IF EXISTS coordinadores CASCADE;
DROP TABLE IF EXISTS profesionales CASCADE;
DROP TABLE IF EXISTS pasantes CASCADE;
DROP TABLE IF EXISTS auditoria CASCADE;
DROP TABLE IF EXISTS citas CASCADE;
DROP VIEW IF EXISTS vista_profesionales_areas CASCADE;
DROP VIEW IF EXISTS vista_citas_completa CASCADE;
DROP FUNCTION IF EXISTS fun_auditoria_insert_usuario CASCADE;
DROP FUNCTION IF EXISTS fun_auditoria_update_usuario CASCADE;
DROP FUNCTION IF EXISTS fun_auditoria_update_usuario_contrasenia CASCADE;
DROP FUNCTION IF EXISTS fun_auditoria_update_usuario_estado CASCADE;
DROP FUNCTION IF EXISTS fun_auditoria_delete_usuario CASCADE;
DROP TRIGGER IF EXISTS trg_auditoria_insert_usuario ON usuarios;
DROP TRIGGER IF EXISTS trg_auditoria_update_usuario ON usuarios;
DROP TRIGGER IF EXISTS trg_auditoria_update_usuario_contrasenia ON usuarios;
DROP TRIGGER IF EXISTS trg_auditoria_update_usuario_estado ON usuarios;
DROP TRIGGER IF EXISTS trg_auditoria_delete_usuario ON usuarios;

-- Tabla Roles
CREATE TABLE roles (
    id_rol SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    estado CHAR(1) NOT NULL
);

-- Tabla Areas
CREATE TABLE areas (
    id_area SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    estado CHAR(1) NOT NULL
);

-- Tabla Usuarios
CREATE TABLE usuarios (
    id_usuario SERIAL PRIMARY KEY,
    cedula VARCHAR(12) NOT NULL UNIQUE,
    contrasenia VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE,
    celular VARCHAR(12) UNIQUE,
    estado CHAR(1) NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL,
    fecha_modificacion TIMESTAMP NOT NULL
);

-- Tabla Usuarios_Roles
CREATE TABLE usuarios_roles (
    id_usuario INTEGER NOT NULL,
    id_rol INTEGER NOT NULL,
    fecha_asignacion TIMESTAMP NOT NULL,
    estado CHAR(1) NOT NULL,
    PRIMARY KEY (id_usuario, id_rol),
    FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario),
    FOREIGN KEY (id_rol) REFERENCES roles (id_rol)
);

-- Tabla Usuarios_Areas
CREATE TABLE usuarios_areas (
    id_usuario INTEGER NOT NULL,
    id_area INTEGER NOT NULL,
    fecha_asignacion TIMESTAMP NOT NULL,
    estado CHAR(1) NOT NULL,
    PRIMARY KEY (id_usuario, id_area),
    FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario),
    FOREIGN KEY (id_area) REFERENCES areas (id_area)
);

-- Tabla Admins
CREATE TABLE admins (
    id_admin SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL,
    estado CHAR(1) NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

-- Tabla Secretarias
CREATE TABLE secretarias (
    id_secretaria SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL,
    estado CHAR(1) NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

-- Tabla Coordinadores
CREATE TABLE coordinadores (
    id_coordinador SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL,
    estado CHAR(1) NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

-- Tabla Profesionales
CREATE TABLE profesionales (
    id_profesional SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL,
    especialidad VARCHAR(100) NOT NULL,
    estado CHAR(1) NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

-- Tabla Pasantes
CREATE TABLE pasantes (
    id_pasante SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL,
    carrera VARCHAR(100) NOT NULL,
    estado CHAR(1) NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

-- Tabla Auditoria
CREATE TABLE auditoria(
    id SERIAL PRIMARY KEY,
    tabla VARCHAR(50) NOT NULL,
    fecha_cambio TIMESTAMP NOT NULL,
    accion VARCHAR(50) NOT NULL,
    bbdd_usuario VARCHAR(50) NOT NULL,
    descripcion_cambio VARCHAR(255) NOT NULL
);

-- Tabla Citas
CREATE TABLE citas (
    id_cita SERIAL PRIMARY KEY,
    ficha_paciente INT NOT NULL,
    id_profesional INT NOT NULL,
    id_area INT NOT NULL,
    fecha DATE NOT NULL,
    horaInicio TIME NOT NULL,
    horaFin TIME NOT NULL,
    estado VARCHAR(255) NOT NULL CHECK (estado IN ('PENDIENTE', 'FINALIZADA', 'CANCELADA', 'FALTA_JUSTIFICADA', 'FALTA_INJUSTIFICADA')),
    fecha_creacion DATE NOT NULL DEFAULT CURRENT_DATE,
    fecha_modificacion DATE,
    FOREIGN KEY (id_profesional) REFERENCES profesionales(id_profesional),
    FOREIGN KEY (id_area) REFERENCES areas(id_area)
);

CREATE VIEW vista_profesionales_areas
 AS
 SELECT DISTINCT p.id_profesional,
    u.nombres,
    u.apellidos,
    u.cedula,
    u.celular,
    u.email,
    u.id_usuario,
    u.fecha_creacion,
    u.fecha_modificacion,
    p.especialidad,
    p.estado,
    a.id_area,
    a.nombre AS nombre_area
   FROM profesionales p
     JOIN usuarios u ON p.id_usuario = u.id_usuario
     JOIN usuarios_areas ua ON u.id_usuario = ua.id_usuario AND ua.estado::text = 'A'::text
     JOIN areas a ON ua.id_area = a.id_area;

CREATE VIEW vista_citas_completa AS
SELECT 
    c.id_cita,
    c.ficha_paciente,
    c.id_profesional,
    c.id_area,
    a.nombre AS nombre_area,
    c.fecha,
    c.horainicio,
    c.horafin,
    c.estado AS estado_cita,
    c.fecha_creacion AS fecha_creacion_cita,
    c.fecha_modificacion AS fecha_modificacion_cita,
    p.especialidad,
    p.estado AS estado_profesional,
    u.apellidos,
    u.cedula,
    u.celular,
    u.email,
    u.estado AS estado_usuario,
    u.nombres
FROM 
    citas c
JOIN 
    profesionales p ON c.id_profesional = p.id_profesional
JOIN 
    usuarios u ON p.id_usuario = u.id_usuario
JOIN
    areas a ON c.id_area = a.id_area;
   
-- Triggers

-- Trigger para Insert en Usuarios
CREATE OR REPLACE FUNCTION fun_auditoria_insert_usuario() RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO auditoria (tabla, fecha_cambio, accion, bbdd_usuario, descripcion_cambio)
    VALUES ('usuarios', NOW(), 'Insert', CURRENT_USER, 'Insert de usuario con cedula ' || NEW.cedula);
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_auditoria_insert_usuario
AFTER INSERT ON usuarios
FOR EACH ROW EXECUTE PROCEDURE fun_auditoria_insert_usuario();

-- Trigger para Update en Usuarios
CREATE OR REPLACE FUNCTION fun_auditoria_update_usuario() RETURNS TRIGGER AS $$
begin
	IF OLD.nombres IS DISTINCT FROM NEW.nombres or OLD.apellidos IS DISTINCT FROM NEW.apellidos or OLD.email IS DISTINCT FROM NEW.email THEN
        INSERT INTO auditoria (tabla, fecha_cambio, accion, bbdd_usuario, descripcion_cambio)
        VALUES ('usuarios', NOW(), 'Update', CURRENT_USER, 'Update de datos de usuario con cedula ' || OLD.cedula);
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_auditoria_update_usuario
AFTER UPDATE ON usuarios
FOR EACH ROW EXECUTE PROCEDURE fun_auditoria_update_usuario();

-- Trigger para cambio de Contrasenia
CREATE OR REPLACE FUNCTION fun_auditoria_update_usuario_contrasenia() RETURNS TRIGGER AS $$
BEGIN
    IF OLD.contrasenia IS DISTINCT FROM NEW.contrasenia THEN
        INSERT INTO auditoria (tabla, fecha_cambio, accion, bbdd_usuario, descripcion_cambio)
        VALUES ('usuarios', NOW(), 'Update', CURRENT_USER, 'Update de contrasenia de usuario con cedula ' || OLD.cedula);
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_auditoria_update_usuario_contrasenia
AFTER UPDATE ON usuarios
FOR EACH ROW EXECUTE PROCEDURE fun_auditoria_update_usuario_contrasenia();

-- Trigger para cambio de Estado
CREATE OR REPLACE FUNCTION fun_auditoria_update_usuario_estado() RETURNS TRIGGER AS $$
BEGIN
    IF OLD.estado IS DISTINCT FROM NEW.estado THEN
        INSERT INTO auditoria (tabla, fecha_cambio, accion, bbdd_usuario, descripcion_cambio)
        VALUES ('usuarios', NOW(), 'Update', CURRENT_USER, 'Update de estado de usuario con cedula ' || OLD.cedula);
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_auditoria_update_usuario_estado
AFTER UPDATE ON usuarios
FOR EACH ROW EXECUTE PROCEDURE fun_auditoria_update_usuario_estado();

-- Trigger para Delete en Usuarios
CREATE OR REPLACE FUNCTION fun_auditoria_delete_usuario() RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO auditoria (tabla, fecha_cambio, accion, bbdd_usuario, descripcion_cambio)
    VALUES ('usuarios', NOW(), 'Delete', CURRENT_USER, 'Delete de usuario con cedula ' || OLD.cedula);
    RETURN OLD;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_auditoria_delete_usuario
AFTER DELETE ON usuarios
FOR EACH ROW EXECUTE PROCEDURE fun_auditoria_delete_usuario();

-- Insert roles
insert INTO roles (nombre, estado) VALUES ('ADMIN', 'A');
INSERT INTO roles (nombre, estado) VALUES ('SECRETARIA', 'A');
INSERT INTO roles (nombre, estado) VALUES ('COORDINADOR', 'A');
INSERT INTO roles (nombre, estado) VALUES ('PROFESIONAL', 'A');
INSERT INTO roles (nombre, estado) VALUES ('PASANTE', 'A');

-- Insert areas
INSERT INTO areas (nombre, estado) VALUES ('SECRETARÍA', 'A');
INSERT INTO areas (nombre, estado) VALUES ('COORDINACIÓN', 'A');
INSERT INTO areas (nombre, estado) VALUES ('PSICOLOGÍA EDUCATIVA', 'A');
INSERT INTO areas (nombre, estado) VALUES ('ODONTOLOGÍA', 'A');
INSERT INTO areas (nombre, estado) VALUES ('FONOAUDIOLOGÍA', 'A');
INSERT INTO areas (nombre, estado) VALUES ('PSICOLOGÍA CLÍNICA', 'A');
INSERT INTO areas (nombre, estado) VALUES ('ESTIMULACIÓN TEMPRANA', 'A');
INSERT INTO areas (nombre, estado) VALUES ('RECUPERACIÓN PEDAGÓGICA', 'A');
INSERT INTO areas (nombre, estado) VALUES ('TRABAJO SOCIAL', 'A');
INSERT INTO areas (nombre, estado) VALUES ('NO ESPECIFICADA', 'A');

