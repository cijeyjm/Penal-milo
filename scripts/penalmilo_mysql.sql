
DROP DATABASE IF EXISTS penal_milo;
CREATE DATABASE penal_milo CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE penal_milo;

-- Catalogo tipos de recluso
CREATE TABLE tipo_recluso (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_recluso PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_recluso_descripcion UNIQUE (descripcion)
);

-- Pabellones. Un pabellon tiene varios reclusos.
CREATE TABLE pabellon (
    codigo           VARCHAR(5)   NOT NULL,
    nombre           VARCHAR(60)  NOT NULL,
    nivel_seguridad  VARCHAR(10)  NOT NULL,
    CONSTRAINT pk_pabellon PRIMARY KEY (codigo),
    CONSTRAINT ck_pabellon_nivel CHECK (nivel_seguridad IN ('Mínima', 'Media', 'Máxima'))
);

-- Reclusos.
-- dias_audiencia y nivel_custodia solo se usan en preventivos;
-- anios_condena y conducta solo en condenados;
-- ingresos_previos y peligrosidad solo en reincidentes.
CREATE TABLE recluso (
    codigo            VARCHAR(7)   NOT NULL,  -- formato PRE0001, CON0001, REI0001 (C5)
    id_tipo           INT          NOT NULL,
    nombre            VARCHAR(80)  NOT NULL,
    edad              INT          NOT NULL,
    delito            VARCHAR(20)  NOT NULL,
    estado            VARCHAR(20)  NOT NULL,  -- C6
    codigo_pabellon   VARCHAR(5)   NOT NULL,
    dias_audiencia    INT          NULL,
    nivel_custodia    VARCHAR(10)  NULL,
    anios_condena     INT          NULL,
    conducta          VARCHAR(10)  NULL,
    ingresos_previos  INT          NULL,
    peligrosidad      VARCHAR(10)  NULL,
    CONSTRAINT pk_recluso PRIMARY KEY (codigo),
    CONSTRAINT fk_recluso_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_recluso (id_tipo),
    CONSTRAINT fk_recluso_pabellon FOREIGN KEY (codigo_pabellon) REFERENCES pabellon (codigo),
    CONSTRAINT ck_recluso_edad CHECK (edad BETWEEN 18 AND 90),
    CONSTRAINT ck_recluso_delito CHECK (delito IN ('Robo', 'Fraude', 'Contrabando', 'Agresión', 'Evasión')),
    CONSTRAINT ck_recluso_estado CHECK (estado IN ('Ingresado', 'En evaluación', 'En custodia', 'Liberado')),
    CONSTRAINT ck_recluso_dias CHECK (dias_audiencia BETWEEN 1 AND 180),
    CONSTRAINT ck_recluso_custodia CHECK (nivel_custodia IN ('Baja', 'Media', 'Alta')),
    CONSTRAINT ck_recluso_anios CHECK (anios_condena BETWEEN 1 AND 40),
    CONSTRAINT ck_recluso_conducta CHECK (conducta IN ('Buena', 'Regular', 'Mala')),
    CONSTRAINT ck_recluso_ingresos CHECK (ingresos_previos BETWEEN 1 AND 10),
    CONSTRAINT ck_recluso_peligrosidad CHECK (peligrosidad IN ('Media', 'Alta', 'Extrema'))
);

-- Datos iniciales ficticios
INSERT INTO tipo_recluso (id_tipo, descripcion) VALUES (1, 'Preventivo');
INSERT INTO tipo_recluso (id_tipo, descripcion) VALUES (2, 'Condenado');
INSERT INTO tipo_recluso (id_tipo, descripcion) VALUES (3, 'Reincidente');

INSERT INTO pabellon (codigo, nombre, nivel_seguridad) VALUES ('PAB01', 'Módulo Norte', 'Mínima');
INSERT INTO pabellon (codigo, nombre, nivel_seguridad) VALUES ('PAB02', 'Módulo Centro', 'Media');
INSERT INTO pabellon (codigo, nombre, nivel_seguridad) VALUES ('PAB03', 'Módulo Sur', 'Media');
INSERT INTO pabellon (codigo, nombre, nivel_seguridad) VALUES ('PAB04', 'Módulo Alta Seguridad', 'Máxima');

INSERT INTO recluso (codigo, id_tipo, nombre, edad, delito, estado, codigo_pabellon,
                     dias_audiencia, nivel_custodia, anios_condena, conducta, ingresos_previos, peligrosidad)
VALUES ('PRE0001', 1, 'Rocco Ferrante', 34, 'Robo', 'Ingresado', 'PAB01', 45, 'Baja', NULL, NULL, NULL, NULL);
INSERT INTO recluso (codigo, id_tipo, nombre, edad, delito, estado, codigo_pabellon,
                     dias_audiencia, nivel_custodia, anios_condena, conducta, ingresos_previos, peligrosidad)
VALUES ('PRE0002', 1, 'Tomas Brigante', 29, 'Contrabando', 'En evaluación', 'PAB02', 120, 'Alta', NULL, NULL, NULL, NULL);
INSERT INTO recluso (codigo, id_tipo, nombre, edad, delito, estado, codigo_pabellon,
                     dias_audiencia, nivel_custodia, anios_condena, conducta, ingresos_previos, peligrosidad)
VALUES ('CON0001', 2, 'Nora Quintral', 41, 'Fraude', 'En custodia', 'PAB03', NULL, NULL, 12, 'Buena', NULL, NULL);
INSERT INTO recluso (codigo, id_tipo, nombre, edad, delito, estado, codigo_pabellon,
                     dias_audiencia, nivel_custodia, anios_condena, conducta, ingresos_previos, peligrosidad)
VALUES ('CON0002', 2, 'Hugo Maldonado', 52, 'Agresión', 'En custodia', 'PAB03', NULL, NULL, 6, 'Regular', NULL, NULL);
INSERT INTO recluso (codigo, id_tipo, nombre, edad, delito, estado, codigo_pabellon,
                     dias_audiencia, nivel_custodia, anios_condena, conducta, ingresos_previos, peligrosidad)
VALUES ('REI0001', 3, 'Bruno Calderon', 38, 'Evasión', 'En custodia', 'PAB04', NULL, NULL, NULL, NULL, 3, 'Alta');
INSERT INTO recluso (codigo, id_tipo, nombre, edad, delito, estado, codigo_pabellon,
                     dias_audiencia, nivel_custodia, anios_condena, conducta, ingresos_previos, peligrosidad)
VALUES ('REI0002', 3, 'Lia Montecinos', 45, 'Robo', 'Ingresado', 'PAB04', NULL, NULL, NULL, NULL, 1, 'Media');
