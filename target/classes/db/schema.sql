-- ============================================================
-- SCHEMA: PRUEBA
-- ============================================================

-- 1. Crear usuario / schema
CREATE USER PRUEBA IDENTIFIED BY "Pru3b42026$**"
    DEFAULT TABLESPACE USERS
    TEMPORARY TABLESPACE TEMP
    QUOTA UNLIMITED ON USERS;

-- Permisos básicos
GRANT CONNECT, RESOURCE TO PRUEBA;
GRANT CREATE SESSION TO PRUEBA;
GRANT CREATE TABLE TO PRUEBA;
GRANT CREATE SEQUENCE TO PRUEBA;
GRANT CREATE TRIGGER TO PRUEBA;

-- ============================================================
-- Conectar como PRUEBA antes de ejecutar lo siguiente
-- ============================================================

-- ============================================================
-- TABLE: TARJETA
-- ============================================================
CREATE TABLE PRUEBA.TARJETA (
    ID                  VARCHAR2(64)    NOT NULL,
    PAN                 VARCHAR2(19)    NOT NULL,
    TITULAR             VARCHAR2(100)   NOT NULL,
    CEDULA              VARCHAR2(15)    NOT NULL,
    TIPO                VARCHAR2(10)    NOT NULL,
    TELEFONO            VARCHAR2(10)    NOT NULL,
    ESTADO              VARCHAR2(10)    DEFAULT 'CREADA' NOT NULL,
    NUMERO_VALIDACION   NUMBER(3)       NOT NULL,
    FECHA_CREACION      TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT PK_TARJETA       PRIMARY KEY (ID),
    CONSTRAINT CK_TIPO_TARJETA  CHECK (TIPO IN ('CREDITO', 'DEBITO')),
    CONSTRAINT CK_ESTADO_TARJETA CHECK (ESTADO IN ('CREADA', 'ACTIVADA', 'INACTIVA')),
    CONSTRAINT CK_VALIDACION    CHECK (NUMERO_VALIDACION BETWEEN 1 AND 100)
);

COMMENT ON TABLE  PRUEBA.TARJETA                  IS 'Almacena las tarjetas registradas en el sistema';
COMMENT ON COLUMN PRUEBA.TARJETA.ID               IS 'Hash generado a partir del PAN y la fecha del día (SHA-256)';
COMMENT ON COLUMN PRUEBA.TARJETA.PAN              IS 'Número de tarjeta (16 a 19 dígitos)';
COMMENT ON COLUMN PRUEBA.TARJETA.ESTADO           IS 'CREADA | ACTIVADA | INACTIVA';
COMMENT ON COLUMN PRUEBA.TARJETA.NUMERO_VALIDACION IS 'Número aleatorio 1-100 generado al crear la tarjeta';

-- ============================================================
-- TABLE: TRANSACCION
-- ============================================================
CREATE SEQUENCE PRUEBA.SEQ_TRANSACCION
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

CREATE TABLE PRUEBA.TRANSACCION (
    ID                  NUMBER          NOT NULL,
    ID_TARJETA          VARCHAR2(64)    NOT NULL,
    NUMERO_REFERENCIA   VARCHAR2(6)     NOT NULL,
    TOTAL_COMPRA        NUMBER(15, 2)   NOT NULL,
    DIRECCION_COMPRA    VARCHAR2(200)   NOT NULL,
    ESTADO              VARCHAR2(10)    DEFAULT 'APROBADA' NOT NULL,
    FECHA_TRANSACCION   TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT PK_TRANSACCION           PRIMARY KEY (ID),
    CONSTRAINT FK_TRANSACCION_TARJETA   FOREIGN KEY (ID_TARJETA) REFERENCES PRUEBA.TARJETA(ID),
    CONSTRAINT CK_ESTADO_TRANSACCION    CHECK (ESTADO IN ('APROBADA', 'RECHAZADA', 'ANULADA')),
    CONSTRAINT CK_TOTAL_COMPRA          CHECK (TOTAL_COMPRA > 0)
);

CREATE OR REPLACE TRIGGER PRUEBA.TRG_TRANSACCION_ID
    BEFORE INSERT ON PRUEBA.TRANSACCION
    FOR EACH ROW
BEGIN
    IF :NEW.ID IS NULL THEN
        :NEW.ID := PRUEBA.SEQ_TRANSACCION.NEXTVAL;
    END IF;
END;
/

COMMENT ON TABLE  PRUEBA.TRANSACCION                    IS 'Almacena las transacciones de compra';
COMMENT ON COLUMN PRUEBA.TRANSACCION.ID_TARJETA         IS 'Referencia al identificador hash de la tarjeta';
COMMENT ON COLUMN PRUEBA.TRANSACCION.NUMERO_REFERENCIA  IS '6 dígitos que identifican la transacción';
COMMENT ON COLUMN PRUEBA.TRANSACCION.FECHA_TRANSACCION  IS 'Usado para validar la ventana de 5 minutos para anulación';

-- ============================================================
-- TABLE: AUDITORIA
-- ============================================================
CREATE SEQUENCE PRUEBA.SEQ_AUDITORIA
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

CREATE TABLE PRUEBA.AUDITORIA (
    ID              NUMBER          NOT NULL,
    TABLA           VARCHAR2(50)    NOT NULL,
    OPERACION       VARCHAR2(10)    NOT NULL,
    ID_REGISTRO     VARCHAR2(64)    NOT NULL,
    DETALLE         VARCHAR2(500),
    FECHA           TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    USUARIO_BD      VARCHAR2(50)    DEFAULT USER NOT NULL,
    CONSTRAINT PK_AUDITORIA         PRIMARY KEY (ID),
    CONSTRAINT CK_OPERACION_AUDIT   CHECK (OPERACION IN ('INSERT', 'UPDATE', 'DELETE'))
);

CREATE OR REPLACE TRIGGER PRUEBA.TRG_AUDITORIA_ID
    BEFORE INSERT ON PRUEBA.AUDITORIA
    FOR EACH ROW
BEGIN
    IF :NEW.ID IS NULL THEN
        :NEW.ID := PRUEBA.SEQ_AUDITORIA.NEXTVAL;
    END IF;
END;
/

COMMENT ON TABLE  PRUEBA.AUDITORIA              IS 'Registro de auditoría de operaciones que modifican datos';
COMMENT ON COLUMN PRUEBA.AUDITORIA.TABLA        IS 'Nombre de la tabla afectada';
COMMENT ON COLUMN PRUEBA.AUDITORIA.OPERACION    IS 'INSERT | UPDATE | DELETE';
COMMENT ON COLUMN PRUEBA.AUDITORIA.ID_REGISTRO  IS 'PK del registro afectado';

-- ============================================================
-- TRIGGERS DE AUDITORIA: TARJETA
-- ============================================================
CREATE OR REPLACE TRIGGER PRUEBA.TRG_AUDIT_TARJETA
    AFTER INSERT OR UPDATE ON PRUEBA.TARJETA
    FOR EACH ROW
DECLARE
    v_operacion VARCHAR2(10);
    v_detalle   VARCHAR2(500);
BEGIN
    IF INSERTING THEN
        v_operacion := 'INSERT';
        v_detalle   := 'Tarjeta creada con estado: ' || :NEW.ESTADO;
    ELSIF UPDATING THEN
        v_operacion := 'UPDATE';
        v_detalle   := 'Estado cambiado de ' || :OLD.ESTADO || ' a ' || :NEW.ESTADO;
    END IF;

    INSERT INTO PRUEBA.AUDITORIA (TABLA, OPERACION, ID_REGISTRO, DETALLE)
    VALUES ('TARJETA', v_operacion, :NEW.ID, v_detalle);
END;
/

-- ============================================================
-- TRIGGERS DE AUDITORIA: TRANSACCION
-- ============================================================
CREATE OR REPLACE TRIGGER PRUEBA.TRG_AUDIT_TRANSACCION
    AFTER INSERT OR UPDATE ON PRUEBA.TRANSACCION
    FOR EACH ROW
DECLARE
    v_operacion VARCHAR2(10);
    v_detalle   VARCHAR2(500);
BEGIN
    IF INSERTING THEN
        v_operacion := 'INSERT';
        v_detalle   := 'Transaccion creada. Ref: ' || :NEW.NUMERO_REFERENCIA || ' Estado: ' || :NEW.ESTADO;
    ELSIF UPDATING THEN
        v_operacion := 'UPDATE';
        v_detalle   := 'Estado cambiado de ' || :OLD.ESTADO || ' a ' || :NEW.ESTADO || '. Ref: ' || :NEW.NUMERO_REFERENCIA;
    END IF;

    INSERT INTO PRUEBA.AUDITORIA (TABLA, OPERACION, ID_REGISTRO, DETALLE)
    VALUES ('TRANSACCION', v_operacion, TO_CHAR(:NEW.ID), v_detalle);
END;
/
