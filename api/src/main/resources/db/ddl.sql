BEGIN;

CREATE TABLE candidato (
    id_candidato VARCHAR(255) PRIMARY KEY,
    nro_candidato VARCHAR(255) NOT NULL UNIQUE,
    nombre VARCHAR(255),
    apellido VARCHAR(255),
    fecha_nacimiento DATE,
    genero VARCHAR(255) CHECK (genero IN ('H', 'M')),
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
    codigo VARCHAR(255) NOT NULL UNIQUE,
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
    codigo VARCHAR(255) NOT NULL UNIQUE,
    nombre VARCHAR(255) NOT NULL,
    empresa VARCHAR(255) NOT NULL,
    -- El formulario de alta no envía esta fecha; debe admitir NULL.
    fecha_finalizacion DATE,
    descripcion VARCHAR(255) NOT NULL,
    eliminado BOOLEAN NOT NULL
);

CREATE TABLE factor (
    id_factor VARCHAR(255) PRIMARY KEY,
    codigo VARCHAR(255) NOT NULL UNIQUE,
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
    descripcion_grupo VARCHAR(255),
    puntaje NUMERIC,
    orden INTEGER,
    eliminado BOOLEAN NOT NULL,
    id_pregunta VARCHAR(255) REFERENCES pregunta(id_pregunta)
);

CREATE TABLE funcion_competencia (
    id_funcion VARCHAR(255) NOT NULL REFERENCES funcion(id_funcion),
    id_competencia VARCHAR(255) NOT NULL REFERENCES competencia(id_competencia),
    ponderacion NUMERIC NOT NULL CHECK (ponderacion BETWEEN 0 AND 10),
    PRIMARY KEY (id_funcion, id_competencia)
);

CREATE TABLE cuestionario (
    id_cuestionario VARCHAR(255) PRIMARY KEY,
    clave_cuestionario VARCHAR(255) UNIQUE,
    preguntas_por_bloque INTEGER,