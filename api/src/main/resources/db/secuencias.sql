BEGIN;

CREATE SEQUENCE seq_cuestionario AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;
CREATE SEQUENCE seq_pregunta AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;
CREATE SEQUENCE seq_factor AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;
CREATE SEQUENCE seq_competencia AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;
CREATE SEQUENCE seq_funcion AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;
CREATE SEQUENCE seq_candidato AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;
CREATE SEQUENCE seq_consultor AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;
CREATE SEQUENCE seq_opcion_respuesta AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;
CREATE SEQUENCE seq_registro_auditoria AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;

-- Vincular cada secuencia con la columna que utiliza IdPrefijadoGenerator.
ALTER SEQUENCE seq_cuestionario OWNED BY cuestionario.id_cuestionario;
ALTER SEQUENCE seq_pregunta OWNED BY pregunta.id_pregunta;
ALTER SEQUENCE seq_factor OWNED BY factor.id_factor;
ALTER SEQUENCE seq_competencia OWNED BY competencia.id_competencia;
ALTER SEQUENCE seq_funcion OWNED BY funcion.id_funcion;
ALTER SEQUENCE seq_candidato OWNED BY candidato.id_candidato;
ALTER SEQUENCE seq_consultor OWNED BY consultor.id_consultor;
ALTER SEQUENCE seq_opcion_respuesta OWNED BY opcion_respuesta.id_opcion_respuesta;
ALTER SEQUENCE seq_registro_auditoria OWNED BY registro_auditoria.id_registro;

COMMIT;