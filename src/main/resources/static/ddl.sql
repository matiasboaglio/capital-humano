BEGIN;

CREATE TABLE candidato (
    id_candidato VARCHAR(255) PRIMARY KEY,
    nombre VARCHAR(255),
    apellido VARCHAR(255),
    fecha_nacimiento DATE,
    genero VARCHAR(255) CHECK (genero IN ('M', 'F', 'X')),
    nacionalidad VARCHAR(255),
    email VARCHAR(255),
    escolaridad VARCHAR(255),
    eliminado BOOLEAN NOT NULL,
    tipo_documento VARCHAR(255) CHECK (tipo_documento IN ('DNI', 'LE', 'LC', 'PP')),
    numero_documento VARCHAR(255),
    telefono VARCHAR(255)
);

CREATE TABLE consultor (
    id_consultor VARCHAR(255) PRIMARY KEY,
    contrasena VARCHAR(255) NOT NULL
);

CREATE TABLE competencia (
    id_competencia VARCHAR(255) PRIMARY KEY,
    nombre VARCHAR(255),
    descripcion VARCHAR(255),
    eliminado BOOLEAN NOT NULL
);

CREATE TABLE competencia_actitudinal (
    id_competencia VARCHAR(255) PRIMARY KEY REFERENCES competencia(id_competencia),
    comportamiento VARCHAR(255) NOT NULL
);

CREATE TABLE competencia_tecnica (
    id_competencia VARCHAR(255) PRIMARY KEY REFERENCES competencia(id_competencia),
    tecnologia VARCHAR(255) NOT NULL
);

CREATE TABLE funcion (
    id_funcion VARCHAR(255) PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    empresa VARCHAR(255) NOT NULL,
    fecha_finalizacion DATE NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    eliminado BOOLEAN NOT NULL
);

CREATE TABLE factor (
    id_factor VARCHAR(255) PRIMARY KEY,
    nombre VARCHAR(255),
    descripcion TEXT,
    nro_orden INTEGER NOT NULL,
    eliminado BOOLEAN NOT NULL,
    id_competencia VARCHAR(255) NOT NULL REFERENCES competencia(id_competencia)
);

CREATE TABLE pregunta (
    id_pregunta VARCHAR(255) PRIMARY KEY,
    nombre VARCHAR(255),
    enunciado TEXT,
    descripcion TEXT,
    eliminado BOOLEAN NOT NULL,
    id_factor VARCHAR(255) NOT NULL REFERENCES factor(id_factor)
);

CREATE TABLE opcion_respuesta (
    id_opcion_respuesta VARCHAR(255) PRIMARY KEY,
    nombre VARCHAR(255),
    descripcion VARCHAR(255),
    puntaje NUMERIC,
    orden INTEGER,
    eliminado BOOLEAN NOT NULL,
    id_pregunta VARCHAR(255) NOT NULL REFERENCES pregunta(id_pregunta)
);

CREATE TABLE funcion_competencia (
    id_funcion VARCHAR(255) NOT NULL REFERENCES funcion(id_funcion),
    id_competencia VARCHAR(255) NOT NULL REFERENCES competencia(id_competencia),
    ponderacion NUMERIC,
    puntaje_minimo NUMERIC,
    PRIMARY KEY (id_funcion, id_competencia)
);

CREATE TABLE cuestionario (
    id_cuestionario VARCHAR(255) PRIMARY KEY,
    clave_cuestionario VARCHAR(255),
    preguntas_por_bloque INTEGER,
    preguntas_por_factor INTEGER,
    tiempo_limite INTEGER,
    fecha_inicio DATE,
    hora_inicio TIME(6) WITHOUT TIME ZONE,
    fecha_fin DATE,
    fecha_estado DATE,
    cantidad_accesos INTEGER,
    ultimo_ingreso DATE,
    id_evaluacion VARCHAR(255),
    id_candidato VARCHAR(255) NOT NULL REFERENCES candidato(id_candidato),
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('ACTIVO', 'EN_PROCESO', 'FINALIZADO', 'INCOMPLETO', 'SIN_CONTESTAR', 'ELIMINADO')),
    id_funcion VARCHAR(255) NOT NULL REFERENCES funcion(id_funcion)
);

CREATE TABLE bloque_cuestionario (
    id_cuestionario VARCHAR(255) NOT NULL REFERENCES cuestionario(id_cuestionario),
    nro_bloque INTEGER NOT NULL,
    completado BOOLEAN NOT NULL,
    fecha_completado TIMESTAMP(6) WITHOUT TIME ZONE,
    PRIMARY KEY (id_cuestionario, nro_bloque)
);

CREATE TABLE respuesta_candidato (
    id_cuestionario VARCHAR(255) NOT NULL,
    nro_bloque INTEGER NOT NULL,
    id_pregunta VARCHAR(255) NOT NULL REFERENCES pregunta(id_pregunta),
    fecha_hora_respuesta TIMESTAMP(6) WITHOUT TIME ZONE,
    id_opcion_respuesta VARCHAR(255) REFERENCES opcion_respuesta(id_opcion_respuesta),
    PRIMARY KEY (id_cuestionario, nro_bloque, id_pregunta),
    FOREIGN KEY (id_cuestionario, nro_bloque)
        REFERENCES bloque_cuestionario(id_cuestionario, nro_bloque)
);

CREATE TABLE resultado_cuestionario (
    id_cuestionario VARCHAR(255) PRIMARY KEY REFERENCES cuestionario(id_cuestionario),
    puntaje_obtenido NUMERIC,
    puntaje_requerido NUMERIC,
    fecha_calculo TIMESTAMP(6) WITHOUT TIME ZONE
);

CREATE TABLE registro_auditoria (
    id_registro VARCHAR(255) PRIMARY KEY,
    id_entidad_afectada VARCHAR(255),
    nombre_entidad_afectada VARCHAR(255),
    descripcion VARCHAR(255) CHECK (descripcion IN ('ELIMINACION', 'INICIO_CIERRE_CUESTIONARIO', 'FIN_CIERRE_CUESTIONARIO')),
    fecha_hora TIMESTAMP(6) WITHOUT TIME ZONE,
    id_consultor VARCHAR(255) NOT NULL REFERENCES consultor(id_consultor)
);

COMMIT;
