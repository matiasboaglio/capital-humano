'use client';

import {useState} from 'react';
import {Aviso,Campo,Tabla,useOperacion} from '../../componentes';
import {api,consulta} from '../../servicio';
import type {Puesto,Merito,EvaluacionResumen} from '../../dominio';

export default function OrdenMerito(){
    const [codigo,C]=useState(''),
        [nombre,N]=useState(''),
        [empresa,E]=useState(''),
        [puestos,P]=useState<(Puesto & {candidatos:number;evaluacionesCompletas:number})[]>([]),
        [idFuncion,F]=useState(''),
        [evaluaciones,V]=useState<EvaluacionResumen[]>([]),
        [evaluacionesSeleccionadas,S]=useState<string[]>([]),
        [filas,M]=useState<Merito[]>([]),
        [emitido,X]=useState(false);
    const op=useOperacion();
    const grupos=Array.from(new Set(filas.map(m=>m.grupo)));

    return <>
        <h1>Orden de mérito</h1>

        <section className="panel noimprimir">
            <form onSubmit={async e=>{
                e.preventDefault();

                if(!codigo&&!nombre&&!empresa){
                    op.setError('Ingrese al menos un criterio');
                    return;
                }

                const r=await op.ejecutar(()=>api<(Puesto & {candidatos:number;evaluacionesCompletas:number})[]>('/evaluaciones/puestosmerito'+consulta({codigo,nombre,empresa})));

                if(r){
                    P(r);
                    F('');
                    V([]);
                    S([]);
                    M([]);
                    X(false);
                }
            }}>
                <div className="grilla">
                    <Campo nombre="Código" valor={codigo} cambiar={C} requerido={false}/>
                    <Campo nombre="Nombre del puesto" valor={nombre} cambiar={N} requerido={false}/>
                    <Campo nombre="Empresa" valor={empresa} cambiar={E} requerido={false}/>
                </div>

                <div className="acciones">
                    <button disabled={op.ocupado}>Buscar</button>

                    <a className="boton sec" href="/menuprincipal">
                        Cancelar
                    </a>
                </div>
            </form>

            <Tabla
                columnas={['Código','Puesto','Empresa','Candidatos','Completos','Acción']}
                filas={puestos.map(p=>[
                    p.codigo,
                    p.nombre,
                    p.empresa,
                    p.candidatos,
                    p.evaluacionesCompletas,
                    <button
                        key={p.idFuncion}
                        onClick={async()=>{
                            F(p.idFuncion);
                            S([]);
                            V([]);
                            M([]);
                            X(false);

                            const r=await op.ejecutar(()=>api<EvaluacionResumen[]>(
                                '/evaluaciones'+consulta({idFuncion:p.idFuncion})
                            ));
                        
                            V(r||[]);
                        
                            if(r&&!r.length)
                                op.setError('El puesto no posee evaluaciones');
                        }}
                    >
                        Seleccionar
                    </button>
                ])}
            />

            {idFuncion&&evaluaciones.length>0&&<>
                <h3>Seleccione las evaluaciones</h3>

                <label className="radio">
                    <input
                        type="checkbox"
                        disabled={op.ocupado}
                        checked={evaluacionesSeleccionadas.length===evaluaciones.length}
                        onChange={e=>{
                            S(e.target.checked
                                ? evaluaciones.map(v=>v.idEvaluacion)
                                : []);
                            X(false);
                            op.setError('');
                        }}
                    />
                    Seleccionar todas
                </label>
                    
                <Tabla
                    columnas={[
                        'Seleccionar',
                        'Vencimiento',
                        'Candidatos',
                        'Completos',
                        'Candidato de referencia'
                    ]}
                    filas={evaluaciones.map(v=>[
                        <input
                            key={v.idEvaluacion}
                            type="checkbox"
                            aria-label={'Seleccionar evaluación de '+v.primerCandidato}
                            disabled={op.ocupado}
                            checked={evaluacionesSeleccionadas.includes(v.idEvaluacion)}
                            onChange={e=>{
                                S(actual=>e.target.checked
                                    ? [...actual,v.idEvaluacion]
                                    : actual.filter(id=>id!==v.idEvaluacion));
                                X(false);
                                op.setError('');
                            }}
                        />,
                        v.fechaVencimiento
                            ? v.fechaVencimiento.split('-').reverse().join('/')
                            : '—',
                        v.cantidadCandidatos,
                        v.cantidadCompletos,
                        v.primerCandidato
                    ])}
                />

                <p className="sub">
                    Evaluaciones seleccionadas: {evaluacionesSeleccionadas.length}
                    {' de '}{evaluaciones.length}
                </p>
                
                <div className="acciones">
                    <button
                        disabled={op.ocupado}
                        onClick={async()=>{
                            if(!evaluacionesSeleccionadas.length){
                                op.setError('Debe seleccionar al menos una evaluación');
                                return;
                            }
                        
                            const r=await op.ejecutar(()=>api<Merito[]>(
                                '/evaluaciones/merito'+consulta({
                                    idFuncion,
                                    evaluaciones:evaluacionesSeleccionadas.join(',')
                                })
                            ));
                        
                            if(r){
                                M(r);
                                X(true);
                            }
                        }}
                    >
                        Emitir orden de mérito
                    </button>
                    
                    <a className="boton sec" href="/menuprincipal">
                        Cancelar
                    </a>
                </div>
            </>}

            <Aviso error={op.error}/>
        </section>

        {emitido&&
            <section className="panel">
                <h2>{puestos.find(p=>p.idFuncion===idFuncion)?.nombre}</h2>
                <p>Candidatos: {filas.length} · Completos: {filas.filter(x=>x.estado==='COMPLETO').length}</p>

                {grupos.map(g=>
                    <section key={g}>
                        <h3>{g}</h3>

                        <Tabla
                            columnas={['Orden','Documento','Apellido','Nombre','Puntaje','Inicio','Fin / último ingreso','Accesos']}
                            filas={filas.filter(m=>m.grupo===g).map((m,i)=>[
                                g==='ORDEN DE MÉRITO'?i+1:'—',
                                m.tipoDocumento+' '+m.numeroDocumento,
                                m.apellido,
                                m.nombre,
                                m.puntaje==null?'—':m.puntaje.toFixed(2),
                                m.inicio||'—',
                                m.estado==='COMPLETO'?m.fin?.replace('T',' ')||'—':m.ultimoIngreso||'—',
                                m.accesos
                            ])}
                        />
                    </section>
                )}

                {!filas.length&&<p>No hay candidatos para la selección.</p>}

                <div className="acciones noimprimir">
                    <button onClick={()=>window.print()}>
                        Imprimir
                    </button>
                            
                    <a className="boton sec" href="/menuprincipal">
                        Terminar
                    </a>
                </div>
            </section>
        }
    </>
}