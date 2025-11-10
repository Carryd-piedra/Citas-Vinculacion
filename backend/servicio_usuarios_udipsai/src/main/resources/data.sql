-- Insert roles
INSERT INTO roles (nombre) VALUES ('SECRETARIA');
INSERT INTO roles (nombre) VALUES ('COORDINADORA');
INSERT INTO roles (nombre) VALUES ('DOCTOR');
INSERT INTO roles (nombre) VALUES ('PASANTES');

-- Insert users
INSERT INTO usuarios (cedula, clave, estado, email, nombres, apellidos, id_rol) VALUES
('1234567890', 'password1', 'A', 'secretaria@example.com', 'Ana', 'Perez', 1),
('2345678901', 'password2', 'A', 'coordinadora@example.com', 'Beatriz', 'Lopez', 2),
('3456789012', 'password3', 'A', 'doctor@example.com', 'Carlos', 'Garcia', 3),
('4567890123', 'password4', 'A', 'pasante@example.com', 'David', 'Martinez', 4);