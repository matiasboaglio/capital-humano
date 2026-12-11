export type Competencia={
    idCompetencia:string;
    codigo:string;
    nombre:string;
    descripcion:string;
    tipo:string;
    detalles:string
};

export type Factor={
    idFactor:string;
    codigo:string;
    nombre:string;
    idCompetencia:string;
    nombreCompetencia:string;
    nroOrden:number
};

export type Opcion={
    idOpcionRespuesta:string;
    nombre:string;
    descripcion:string;
    orden:number;
    puntaje:number
};

export type Grupo={
    nombre:string;
    descripcion:string;
    opciones:{orden:number;descripcion:string}[]
};

export type Pregunta={
    idPregunta:string;
    nombre:string;
    enunciado:string;
    descripcion:string;
    idFactor:string;
    idOpcionesRespuesta:string[]
};

export type Puesto={
    idFuncion:string;
    codigo:string;
    nombre:string;
    empresa:string;
    descripcion:string;
    competencias:{idCompetencia:string;ponderacion:number}[]
};

export type Candidato={
    idCandidato:string;
    nroCandidato:string;
    nombre:string;
    apellido:string;
    numeroDocumento:string;
    tipoDocumento:string
};

export type Evaluacion={
    idEvaluacion:string;
    nombreFuncion:string;
    candidatos:{
        idCandidato:string;
        apellido:string;
        nombre:string;
        tipoDocumento:string;
        numeroDocumento:string;
        claveIngreso:string}[]
};

export type Cuestionario={
    idCuestionario:string;
    estado:string;
    nroBloque:number|null;
    totalBloques:number;
    mensaje:string;
    preguntas:{
        idPregunta:string;
        enunciado:string;
        opciones:{
            idOpcionRespuesta:string;
            descripcion:string;
            orden:number}[] }[]
};

export type Merito={
    idEvaluacion:string;
    idCandidato:string;
    tipoDocumento:string;
    numeroDocumento:string;
    apellido:string;
    nombre:string;
    estado:string;
    puntaje:number|null;
    grupo:string;
    inicio:string|null;
    fin:string|null;
    ultimoIngreso:string|null;
    accesos:number
};

export type EvaluacionResumen = {
    idEvaluacion: string;
    fechaVencimiento: string | null;
    cantidadCandidatos: number;
    cantidadCompletos: number;
    primerCandidato: string;
};

export type PreguntaGeneradaIA = {
    nombre: string;
    enunciado: string;
    descripcion: string;
    grupoOpcionesRespuesta: string;
};