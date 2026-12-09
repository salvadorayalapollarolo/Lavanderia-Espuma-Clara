DROP DATABASE IF EXISTS espumaclara;
CREATE DATABASE espumaclara CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE espumaclara;

CREATE TABLE tipo_pedido (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_pedido PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_pedido_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    id               INT           NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(10)   NOT NULL,
    nombre_completo  VARCHAR(80)   NOT NULL,
    direccion        VARCHAR(120)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uq_cliente_rut UNIQUE (rut)
);

CREATE TABLE pedido (
    id                INT            NOT NULL AUTO_INCREMENT,
    id_tipo           INT            NOT NULL,
    id_cliente        INT            NOT NULL,
    codigo            CHAR(9)        NOT NULL,
    fecha_recepcion   DATE           NOT NULL,
    observaciones     VARCHAR(200)   NULL,
    modalidad         VARCHAR(20)    NOT NULL,
    estado            VARCHAR(20)    NOT NULL,
    kilos             DECIMAL(4,1)   NULL,
    planchado         BOOLEAN        NULL,
    cantidad_prendas  INT            NULL,
    tela              VARCHAR(10)    NULL,
    piezas            INT            NULL,
    tamano            VARCHAR(10)    NULL,
    CONSTRAINT pk_pedido PRIMARY KEY (id),
    CONSTRAINT uq_pedido_codigo UNIQUE (codigo),
    CONSTRAINT fk_pedido_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_pedido (id_tipo),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT ck_pedido_kilos CHECK (kilos BETWEEN 1 AND 50),
    CONSTRAINT ck_pedido_cantidad CHECK (cantidad_prendas BETWEEN 1 AND 20),
    CONSTRAINT ck_pedido_piezas CHECK (piezas BETWEEN 1 AND 10)
);

INSERT INTO tipo_pedido (id_tipo, descripcion) VALUES (1, 'Ropa por kilo');
INSERT INTO tipo_pedido (id_tipo, descripcion) VALUES (2, 'Prenda delicada');
INSERT INTO tipo_pedido (id_tipo, descripcion) VALUES (3, 'Ropa de cama');
