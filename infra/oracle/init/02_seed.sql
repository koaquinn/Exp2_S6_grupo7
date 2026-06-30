-- ============================================================================
-- Datos de ejemplo (opcional) para validar consultas y la demo en Postman.
-- ============================================================================

ALTER SESSION SET CONTAINER = XEPDB1;

INSERT INTO hospital.alertas (paciente_id, tipo_signo, valor, unidad, umbral_min, umbral_max, severidad, mensaje)
VALUES ('PAC-001', 'FRECUENCIA_CARDIACA', 145, 'lpm', 60, 100, 'CRITICA', 'Taquicardia detectada');

INSERT INTO hospital.alertas (paciente_id, tipo_signo, valor, unidad, umbral_min, umbral_max, severidad, mensaje)
VALUES ('PAC-002', 'SPO2', 86, '%', 90, 100, 'ALTA', 'Saturacion de oxigeno baja');

COMMIT;
