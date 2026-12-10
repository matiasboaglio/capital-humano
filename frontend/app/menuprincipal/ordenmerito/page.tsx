'use client';

import {useState} from 'react';
import {Aviso,Campo,Seleccion,Tabla,useOperacion} from '../../componentes';
import {api,consulta} from '../../servicio';
import type {Puesto,Merito} from '../../dominio';

export default function OrdenMerito(){
    const [codigo,C]=useState(''),
        [nombre,N]=useState(''),
        [empresa,E]=useState(''),
        [puestos,P]=useState<(Puesto & {candidatos:number;evaluacionesCompletas:number})[]>([]),
        [idFuncion,F]=useState(''),
        [evaluaciones,V]=useState<string[]>([]),
        [evaluacion,S]=useState('TODAS'),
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
                    X(false);
                }
            }}>
                <div className="grilla">
                    <Campo nombre="Código" valor={codigo} cambiar={C} requerido={false}/>
                    <Campo nombre="Nombre del puesto" valor={nombre} cambiar={N} requerido={false}/>
                    <Campo nombre="Empresa" valor={empresa} cambiar={E} requerido={false}/>
                </div>

                <button disabled={op.ocupado}>Buscar</button>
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
                            S('TODAS');
                            X(false);

                            const r=await op.ejecutar(()=>api<string[]>('/evaluaciones'+consulta({idFuncion:p.idFuncion})));

                            V(r||[]);
                            if(r&&!r.length)op.setError('El puesto no posee evaluaciones');
                        }}
                    >
                        Seleccionar
                    </button>
                ])}
            />

            {idFuncion&&evaluaciones.length>0&&<>
                <Seleccion
                    nombre="Evaluación"
                    valor={evaluacion}
                    cambiar={S}
                    opciones={[{id:'TODAS',texto:'TODAS'},...evaluaciones.map(id=>({id,texto:id}))]}
                />

                <button
                    disabled={op.ocupado}
                    onClick={async()=>{
                        const r=await op.ejecutar(()=>api<Merito[]>('/evaluaciones/merito'+consulta({idFuncion,evaluacion})));

                        if(r){
                            M(r);
                            X(true);
                        }
                    }}
                >
                    Emitir orden de mérito
                </button>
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

                <button className="noimprimir" onClick={()=>window.print()}>Imprimir</button>
            </section>
        }
    </>
}