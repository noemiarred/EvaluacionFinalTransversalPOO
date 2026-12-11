DROP DATABASE IF EXISTS petstyle;
CREATE DATABASE petstyle CHARACTER SET utf8mb4;
USE petstyle;

CREATE TABLE dueno (
                       rut VARCHAR(12) PRIMARY KEY,
                       nombre_completo VARCHAR(100) NOT NULL,
                       telefono INT NOT NULL,
                       segundo_telefono INT
);

CREATE TABLE tipo_servicio (
                               id_tipo_servicio INT PRIMARY KEY,
                               nombre VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE estado (
                        id_estado INT PRIMARY KEY,
                        nombre VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE tipo_corte (
                            id_tipo_corte INT PRIMARY KEY,
                            nombre VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE servicio (
                          codigo CHAR(7) PRIMARY KEY,
                          id_tipo_servicio INT NOT NULL,
                          id_estado INT NOT NULL DEFAULT 1,
                          rut_dueno VARCHAR(12) NOT NULL,
                          nombre_mascota VARCHAR(100) NOT NULL,
                          raza VARCHAR(50) NOT NULL,
                          peso DECIMAL(3,1) NOT NULL,
                          edad INT NOT NULL,
                          fecha_reserva DATE NOT NULL,
                          hora_reserva VARCHAR(5) NOT NULL,
                          con_pulgas BOOLEAN,
                          limpieza_dental BOOLEAN,
                          id_tipo_corte INT,
                          con_nudos BOOLEAN,

                          FOREIGN KEY (id_tipo_servicio)
                              REFERENCES tipo_servicio(id_tipo_servicio),
                          FOREIGN KEY (id_estado)
                              REFERENCES estado(id_estado),
                          FOREIGN KEY (rut_dueno)
                              REFERENCES dueno(rut),
                          FOREIGN KEY (id_tipo_corte)
                              REFERENCES tipo_corte(id_tipo_corte)
);

INSERT INTO tipo_servicio (id_tipo_servicio, nombre) VALUES
                                                         (1, 'Baño'),
                                                         (2, 'Corte de pelo');

INSERT INTO estado (id_estado, nombre) VALUES
                                           (1, 'Reservado'),
                                           (2, 'En proceso'),
                                           (3, 'Listo para entrega'),
                                           (4, 'Entregado');

INSERT INTO tipo_corte (id_tipo_corte, nombre) VALUES
                                                   (1, 'Rapado'),
                                                   (2, 'Corto'),
                                                   (3, 'Mediano'),
                                                   (4, 'Tijera'),
                                                   (5, 'Mixto'),
                                                   (6, 'De raza');

INSERT INTO dueno (rut, nombre_completo, telefono, segundo_telefono) VALUES
                                                                         ('11.111.111-1', 'Camila Ejemplo', 900000001, NULL),
                                                                         ('22.222.222-2', 'Diego Ejemplo', 900000002, 900000003),
                                                                         ('33.333.333-3', 'Sofía Ejemplo', 900000004, NULL);

INSERT INTO servicio (
    codigo, id_tipo_servicio, id_estado, rut_dueno,
    nombre_mascota, raza, peso, edad, fecha_reserva, hora_reserva,
    con_pulgas, limpieza_dental, id_tipo_corte, con_nudos
) VALUES
      ('BA-0001', 1, 1, '11.111.111-1',
       'Luna', 'Mestiza', 11.0, 4, CURRENT_DATE, '09:00',
       TRUE, TRUE, NULL, NULL),

      ('BA-0002', 1, 3, '22.222.222-2',
       'Max', 'Labrador', 12.5, 5, CURRENT_DATE, '10:00',
       FALSE, FALSE, NULL, NULL),

      ('CP-0001', 2, 4, '33.333.333-3',
       'Toby', 'Poodle', 10.0, 3, CURRENT_DATE, '10:30',
       NULL, NULL, 4, TRUE);