DROP DATABASE IF EXISTS tecnofix;
CREATE DATABASE tecnofix CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE tecnofix;

CREATE TABLE tipo_equipo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_equipo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_equipo_descripcion UNIQUE (descripcion)
);

CREATE TABLE estado_equipo (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado_equipo PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_equipo_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    id_cliente       INT           NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(10)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_rut UNIQUE (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE equipo (
    id                 INT          NOT NULL AUTO_INCREMENT,
    id_tipo            INT          NOT NULL,
    numero_serie       VARCHAR(6)   NOT NULL,
    marca              VARCHAR(50)  NOT NULL,
    modelo             VARCHAR(50)  NOT NULL,
    anio_lanzamiento   INT          NOT NULL,
    enciende           BOOLEAN      NOT NULL,
    id_estado          INT          NOT NULL DEFAULT 1,
    id_cliente         INT          NOT NULL,
    almacenamiento_gb  INT          NULL,
    pantalla_rota      BOOLEAN      NULL,
    ram_gb             INT          NULL,
    tipo_disco         VARCHAR(3)   NULL,
    generacion         VARCHAR(10)  NULL,
    incluye_controles  BOOLEAN      NULL,
    CONSTRAINT pk_equipo PRIMARY KEY (id),
    CONSTRAINT uq_equipo_numero_serie UNIQUE (numero_serie),
    CONSTRAINT fk_equipo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_equipo (id_tipo),
    CONSTRAINT fk_equipo_estado FOREIGN KEY (id_estado) REFERENCES estado_equipo (id_estado),
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
    CONSTRAINT ck_equipo_anio CHECK (anio_lanzamiento >= 2010),
    CONSTRAINT ck_equipo_almacenamiento CHECK (almacenamiento_gb BETWEEN 32 AND 1024),
    CONSTRAINT ck_equipo_ram CHECK (ram_gb BETWEEN 4 AND 64),
    CONSTRAINT ck_equipo_tipo_disco CHECK (tipo_disco IN ('HDD', 'SSD')),
    CONSTRAINT ck_equipo_generacion CHECK (generacion IN ('Anterior', 'Actual')),
    -- Formato del número de serie: Smartphone y Consola = 4 letras + 2 dígitos; Notebook = 2 letras + 4 dígitos
    CONSTRAINT ck_equipo_formato_serie CHECK (
        (id_tipo IN (1, 3) AND numero_serie REGEXP '^[A-Z]{4}[0-9]{2}$')
        OR (id_tipo = 2 AND numero_serie REGEXP '^[A-Z]{2}[0-9]{4}$')
    ),
    -- Cada tipo guarda solo sus datos propios (1 = Smartphone, 2 = Notebook, 3 = Consola)
    CONSTRAINT ck_equipo_datos_propios CHECK (
        (id_tipo = 1 AND almacenamiento_gb IS NOT NULL AND pantalla_rota IS NOT NULL
            AND ram_gb IS NULL AND tipo_disco IS NULL AND generacion IS NULL AND incluye_controles IS NULL)
        OR (id_tipo = 2 AND ram_gb IS NOT NULL AND tipo_disco IS NOT NULL
            AND almacenamiento_gb IS NULL AND pantalla_rota IS NULL AND generacion IS NULL AND incluye_controles IS NULL)
        OR (id_tipo = 3 AND generacion IS NOT NULL AND incluye_controles IS NOT NULL
            AND almacenamiento_gb IS NULL AND pantalla_rota IS NULL AND ram_gb IS NULL AND tipo_disco IS NULL)
    )
);

INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (1, 'Smartphone');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (2, 'Notebook');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (3, 'Consola');

INSERT INTO estado_equipo (id_estado, descripcion) VALUES (1, 'Ingresado');
INSERT INTO estado_equipo (id_estado, descripcion) VALUES (2, 'En diagnóstico');
INSERT INTO estado_equipo (id_estado, descripcion) VALUES (3, 'Reparado');
INSERT INTO estado_equipo (id_estado, descripcion) VALUES (4, 'Entregado');
