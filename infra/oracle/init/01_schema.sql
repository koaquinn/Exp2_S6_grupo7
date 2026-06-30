ALTER SESSION SET CONTAINER = XEPDB1;

CREATE TABLE hospital.alertas (
    id              NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    paciente_id     VARCHAR2(50)   NOT NULL,
    tipo_signo      VARCHAR2(50)   NOT NULL,
    valor           NUMBER(10,2)   NOT NULL,
    unidad          VARCHAR2(20),
    umbral_min      NUMBER(10,2),
    umbral_max      NUMBER(10,2),
    severidad       VARCHAR2(20)   DEFAULT 'ALTA',
    mensaje         VARCHAR2(500),
    fecha_hora      TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL
);

CREATE INDEX hospital.idx_alertas_paciente ON hospital.alertas (paciente_id);
CREATE INDEX hospital.idx_alertas_fecha    ON hospital.alertas (fecha_hora);

CREATE TABLE hospital.resumenes (
    id               NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    paciente_id      VARCHAR2(50)   NOT NULL,
    tipo_signo       VARCHAR2(50)   NOT NULL,
    valor_promedio   NUMBER(10,2),
    valor_minimo     NUMBER(10,2),
    valor_maximo     NUMBER(10,2),
    muestras         NUMBER(10),
    periodo_inicio   TIMESTAMP,
    periodo_fin      TIMESTAMP,
    fecha_hora       TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL
);

CREATE INDEX hospital.idx_resumenes_paciente ON hospital.resumenes (paciente_id);
