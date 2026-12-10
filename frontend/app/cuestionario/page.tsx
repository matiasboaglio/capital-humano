'use client';

import {useEffect,useState} from 'react';
import {Aviso,useOperacion,salir} from '../componentes';
import {api,enviar} from '../servicio';
import type {Cuestionario} from '../dominio';

export default function Completar(){
    const [q,Q]=useState<Cuestionario|null>(null),
        [respuestas,R]=useState<Record<string,string>>({});
    const op=useOperacion();

    useEffect(()=>{
        api<Cuestionario>('/micuestionario').then(Q).catch(e=>op.setError(String(e)));
    },[]);

    return <main>
        <div className="fila">
            <h1>Completar cuestionario</h1>
            <button className="sec" onClick={()=>void salir()}>Salir</button>
        </div>

        <Aviso error={op.error} mensaje={op.mensaje}/>

        {!q
            ?<p>Cargando cuestionario…</p>
            :q.estado==='ACTIVO'
                ?<section className="panel">
                    <h2>Cuestionario – Instrucciones</h2>
                    <p>{q.mensaje}</p>
                    <p>El tiempo comienza al aceptar. Puede salir y continuar dentro del plazo y cantidad de accesos permitidos.</p>

                    <div className="acciones">
                        <button
                            disabled={op.ocupado}
                            onClick={async()=>{
                                const r=await op.ejecutar(()=>enviar<Cuestionario>('/micuestionario/comenzar',{}));
                                if(r)Q(r);
                            }}
                        >
                            Aceptar
                        </button>
                        <button className="sec" onClick={()=>void salir()}>Cancelar</button>
                    </div>
                </section>
                :q.estado==='EN_PROCESO'
                    ?<section className="panel">
                        <p className="paso">Bloque {q.nroBloque} de {q.totalBloques}</p>
                        <progress value={(q.nroBloque||1)-1} max={q.totalBloques}/>

                        <form onSubmit={async e=>{
                            e.preventDefault();

                            if(q.preguntas.some(p=>!respuestas[p.idPregunta])){
                                op.setError('Debe contestar todas las preguntas para avanzar');
                                return;
                            }
                        
                            const r=await op.ejecutar(()=>enviar<Cuestionario>('/micuestionario/responder',{nroBloque:q.nroBloque,respuestas}));
                        
                            if(r){
                                Q(r);
                                R({});
                            }
                        }}>
                            {q.preguntas.map((p,i)=>
                                <fieldset key={p.idPregunta} className="panel">
                                    <legend>{i+1}. {p.enunciado}</legend>

                                    {p.opciones.map(o=>
                                        <label className="radio" key={o.idOpcionRespuesta}>
                                            <input
                                                type="radio"
                                                name={p.idPregunta}
                                                value={o.idOpcionRespuesta}
                                                checked={respuestas[p.idPregunta]===o.idOpcionRespuesta}
                                                onChange={()=>R({...respuestas,[p.idPregunta]:o.idOpcionRespuesta})}
                                            />
                                            {o.descripcion}
                                        </label>
                                    )}
                                </fieldset>
                            )}

                            <button disabled={op.ocupado}>{q.nroBloque===q.totalBloques?'Finalizar':'Siguiente'}</button>
                        </form>
                    </section>
                    :<section className="panel">
                        <h2>{q.estado==='FINALIZADO'?'Cuestionario completo':q.estado.replaceAll('_',' ')}</h2>
                        <p>{q.mensaje}</p>
                        <button onClick={()=>void salir()}>Terminar</button>
                    </section>
        }
    </main>
}