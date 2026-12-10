'use client';

import { useState } from 'react';
import { Aviso, Campo, Seleccion, Tabla, useDatos, useOperacion } from '../../componentes';
import { api, consulta, enviar } from '../../servicio';
import type { Candidato, Competencia, Puesto, Evaluacion } from '../../dominio';

export default function Evaluar() {
    const [nombre, N] = useState('');
    const [apellido, A] = useState('');
    const [nroCandidato, R] = useState('');
    const [candidatos, C] = useState<Candidato[]>([]);
    const [elegidos, S] = useState<Candidato[]>([]);
    const [idFuncion, F] = useState('');
    const [paso, P] = useState(1);
    const [resultado, Z] = useState<Evaluacion | null>(null);

    const puestos = useDatos<Puesto[]>('/puestos', []);
    const comp = useDatos<Competencia[]>('/competencias', []);
    const op = useOperacion();

    const puesto = puestos.datos.find(p => p.idFuncion === idFuncion);

    return (
        <>
            <h1>Evaluar candidatos</h1>
            <p className="paso">Paso {paso} de 4</p>

            <Aviso
                error={op.error || puestos.error || comp.error}
                mensaje={op.mensaje}
            />

            {paso === 1 && (
                <>
                    <section className="panel">
                        <h2>Buscar candidatos</h2>

                        <form onSubmit={async e => {
                            e.preventDefault();

                            if (!nombre && !apellido && !nroCandidato) {
                                op.setError('Ingrese al menos un filtro');
                                return;
                            }

                            const r = await op.ejecutar(
                                () => api<Candidato[]>(
                                    '/candidatos' + consulta({ nombre, apellido, nroCandidato })
                                )
                            );

                            if (r) C(r);
                        }}>
                            <div className="grilla">
                                <Campo
                                    nombre="Apellido"
                                    valor={apellido}
                                    cambiar={A}
                                    requerido={false}
                                />

                                <Campo
                                    nombre="Nombre"
                                    valor={nombre}
                                    cambiar={N}
                                    requerido={false}
                                />

                                <Campo
                                    nombre="Nro. candidato"
                                    valor={nroCandidato}
                                    cambiar={R}
                                    requerido={false}
                                />
                            </div>

                            <button disabled={op.ocupado}>Buscar</button>
                        </form>

                        <Tabla
                            columnas={['Nro.', 'Apellido', 'Nombre', 'Documento', 'Acción']}
                            filas={candidatos.map(c => [
                                c.nroCandidato,
                                c.apellido,
                                c.nombre,
                                c.numeroDocumento,
                                <button
                                    key={c.idCandidato}
                                    disabled={elegidos.some(x => x.idCandidato === c.idCandidato)}
                                    onClick={() => S([...elegidos, c])}
                                >
                                    Agregar
                                </button>
                            ])}
                        />
                    </section>

                    <section className="panel">
                        <h2>Candidatos a evaluar ({elegidos.length})</h2>

                        <Tabla
                            columnas={['Apellido', 'Nombre', 'Acción']}
                            filas={elegidos.map(c => [
                                c.apellido,
                                c.nombre,
                                <button
                                    key={c.idCandidato}
                                    className="sec"
                                    onClick={() => S(
                                        elegidos.filter(x => x.idCandidato !== c.idCandidato)
                                    )}
                                >
                                    Quitar
                                </button>
                            ])}
                        />

                        <button
                            disabled={!elegidos.length}
                            onClick={() => P(2)}
                        >
                            Siguiente
                        </button>
                    </section>
                </>
            )}

            {paso === 2 && (
                <section className="panel">
                    <h2>Seleccionar puesto</h2>

                    <Seleccion
                        nombre="Puesto"
                        valor={idFuncion}
                        cambiar={F}
                        opciones={puestos.datos.map(p => ({
                            id: p.idFuncion,
                            texto: p.nombre + ' · ' + p.empresa
                        }))}
                    />

                    {puesto && (
                        <Tabla
                            columnas={['Competencia', 'Ponderación mínima']}
                            filas={puesto.competencias.map(c => [
                                comp.datos.find(x => x.idCompetencia === c.idCompetencia)?.nombre
                                || c.idCompetencia,
                                c.ponderacion
                            ])}
                        />
                    )}

                    <p>
                        Se generarán {elegidos.length} cuestionarios activos.
                        El sistema validará los factores y la disponibilidad de los candidatos.
                    </p>

                    <div className="acciones">
                        <button className="sec" onClick={() => P(1)}>
                            Anterior
                        </button>

                        <button
                            disabled={op.ocupado || !idFuncion}
                            onClick={async () => {
                                const r = await op.ejecutar(async () => {
                                    await enviar('/evaluaciones/validar', {
                                        idFuncion,
                                        idCandidatos: elegidos.map(c => c.idCandidato)
                                    });

                                    return true;
                                });

                                if (r) P(3);
                            }}
                        >
                            Siguiente
                        </button>
                    </div>
                </section>
            )}

            {paso === 3 && (
                <section className="panel">
                    <h2>Confirmar evaluación</h2>

                    <p>
                        {puesto?.nombre} · {elegidos.length} candidatos
                    </p>

                    <Tabla
                        columnas={['Apellido', 'Nombre', 'Documento']}
                        filas={elegidos.map(c => [
                            c.apellido,
                            c.nombre,
                            c.numeroDocumento
                        ])}
                    />

                    <p>Las claves se generarán y guardarán al confirmar.</p>

                    <div className="acciones">
                        <button className="sec" onClick={() => P(2)}>
                            Anterior
                        </button>

                        <button
                            disabled={op.ocupado}
                            onClick={async () => {
                                const r = await op.ejecutar(
                                    () => enviar<Evaluacion>('/evaluaciones', {
                                        idFuncion,
                                        idCandidatos: elegidos.map(c => c.idCandidato)
                                    }),
                                    'Evaluación guardada correctamente'
                                );

                                if (r) {
                                    Z(r);
                                    P(4);
                                }
                            }}
                        >
                            Finalizar
                        </button>

                        <a className="boton sec" href="/menuprincipal">
                            Cancelar
                        </a>
                    </div>
                </section>
            )}

            {paso === 4 && resultado && (
                <section className="panel">
                    <h2>Evaluación generada</h2>

                    <p>
                        {resultado.nombreFuncion} · {resultado.candidatos.length} candidatos
                    </p>

                    <Tabla
                        columnas={['Apellido', 'Nombre', 'Tipo', 'Documento', 'Clave']}
                        filas={resultado.candidatos.map(c => [
                            c.apellido,
                            c.nombre,
                            c.tipoDocumento,
                            c.numeroDocumento,
                            c.claveIngreso
                        ])}
                    />

                    <div className="acciones">
                        <a
                            className="boton"
                            href={'/api/evaluaciones/' + resultado.idEvaluacion + '/exportar?formato=xls'}
                        >
                            Exportar Excel
                        </a>

                        <a
                            className="boton sec"
                            href={'/api/evaluaciones/' + resultado.idEvaluacion + '/exportar?formato=csv'}
                        >
                            Exportar CSV
                        </a>

                        <a className="boton sec" href="/menuprincipal">
                            Terminar
                        </a>
                    </div>
                </section>
            )}
        </>
    );
}