'use client';
import {useEffect,useState} from 'react';
import {Aviso,Campo,Seleccion,useDatos,useOperacion} from '../../componentes';
import {api,enviar} from '../../servicio';
import type {Competencia,Factor,Opcion,Pregunta} from '../../dominio';

export default function FormularioPregunta({id}:{id?:string}){

    const comp = useDatos<Competencia[]>('/competencias',[]);
    const factores = useDatos<Factor[]>('/factores',[]);
    const disponibles = useDatos<Opcion[]>('/opciones?disponibles=true',[]);

    const [nombre,N] = useState('');
    const [enunciado,E] = useState('');
    const [descripcion,D] = useState('');
    const [idCompetencia,C] = useState('');
    const [idFactor,F] = useState('');
    const [grupo,G] = useState('');
    const [actuales,A] = useState<Opcion[]>([]);
    const [puntos,P] = useState<Record<string,string>>({});
    const [cargado,L] = useState(!id);
    const op = useOperacion();

    useEffect(()=>{
        if(id){
            Promise.all([
                api<Pregunta>('/preguntas/'+id),
                api<Opcion[]>('/preguntas/'+id+'/opciones')
            ]).then(([p,o])=>{
                N(p.nombre);
                E(p.enunciado);
                D(p.descripcion||'');
                F(p.idFactor);
                A(o);
                G(o[0]?.nombre||'');
                P(Object.fromEntries(o.map(x=>[
                    x.idOpcionRespuesta,String(x.puntaje)
                ])));
                L(true);
            }).catch(e=>op.setError(String(e)));
        }
    },[id]);

    useEffect(()=>{
        if(id&&idFactor&&factores.datos.length){
            C(factores.datos.find(f=>f.idFactor===idFactor)?.idCompetencia||'');
        }
    },[id,idFactor,factores.datos]);

    const todas = [...disponibles.datos,...actuales];
    const grupos = Array.from(new Set(todas.map(o=>o.nombre))).sort();

    const seleccion = todas
        .filter(o=>o.nombre===grupo)
        .sort((a,b)=>a.orden-b.orden);

    const suma = seleccion.reduce((a,o)=>
        a+Number(puntos[o.idOpcionRespuesta]||0),0);

    return (
        <>
            <h1>{id?'Modificar pregunta':'Dar de alta pregunta'}</h1>

            <section className="panel">
                <form onSubmit={async e=>{
                    e.preventDefault();

                    if(seleccion.length<2||Math.abs(suma-10)>1e-8){
                        op.setError('Seleccione un grupo de opciones y distribuya exactamente 10 puntos');
                        return;
                    }

                    const r = await op.ejecutar(()=>enviar<Pregunta>(
                        '/preguntas'+(id?'/'+id:''),
                        {
                            pregunta:{
                                idPregunta:id??null,
                                nombre,
                                enunciado,
                                descripcion,
                                idFactor,
                                idOpcionesRespuesta:seleccion.map(o=>o.idOpcionRespuesta),
                                eliminado:false
                            },
                            ponderaciones:seleccion.map(o=>({
                                idOpcionRespuesta:o.idOpcionRespuesta,
                                puntaje:Number(puntos[o.idOpcionRespuesta]||0)
                            }))
                        },
                        id?'PUT':'POST'
                    ),id?'La operación ha culminado con éxito':'Pregunta creada correctamente');

                    if(r){
                        if(id||!window.confirm('Pregunta guardada. ¿Desea cargar otra?')){
                            window.location.assign('/menuprincipal/gestionarpreguntas');
                        }else{
                            window.location.reload();
                        }
                    }
                }}>

                    <div className="grilla">
                        <Seleccion
                            nombre="Competencia"
                            valor={idCompetencia}
                            cambiar={v=>{
                                C(v);
                                F('');
                            }}
                            deshabilitado={!!id}
                            opciones={comp.datos.map(c=>({
                                id:c.idCompetencia,
                                texto:c.nombre
                            }))}
                        />

                        <Seleccion
                            nombre="Factor"
                            valor={idFactor}
                            cambiar={F}
                            deshabilitado={!!id}
                            opciones={factores.datos
                                .filter(f=>f.idCompetencia===idCompetencia)
                                .map(f=>({
                                    id:f.idFactor,
                                    texto:f.nombre
                                }))}
                        />

                        <Campo
                            nombre="Nombre de pregunta"
                            valor={nombre}
                            cambiar={N}
                        />
                    </div>

                    <label>
                        Pregunta *
                        <textarea
                            required
                            maxLength={2000}
                            value={enunciado}
                            onChange={e=>E(e.target.value.toUpperCase())}
                        />
                    </label>

                    <label>
                        Descripción (opcional)
                        <textarea
                            maxLength={2000}
                            value={descripcion}
                            onChange={e=>D(e.target.value.toUpperCase())}
                        />
                    </label>

                    {!id&&(
                        <button
                            type="button"
                            className="sec"
                            disabled={op.ocupado||!idFactor}
                            onClick={async()=>{
                                const r = await op.ejecutar(()=>
                                    enviar<{enunciado:string}>('/preguntas/generar',{
                                        competencia:comp.datos.find(c=>c.idCompetencia===idCompetencia)?.nombre,
                                        factor:factores.datos.find(f=>f.idFactor===idFactor)?.nombre
                                    })
                                );

                                if(r) E(r.enunciado.toUpperCase());
                            }}>
                            Generar con IA (opcional)
                        </button>
                    )}

                    <Seleccion
                        nombre="Opción de respuesta previamente cargada"
                        valor={grupo}
                        cambiar={v=>{
                            G(v);
                            P(Object.fromEntries(todas
                                .filter(o=>o.nombre===v)
                                .map(o=>[
                                    o.idOpcionRespuesta,
                                    String(o.puntaje||0)
                                ])
                            ));
                        }}
                        opciones={grupos.map(id=>({id,texto:id}))}
                    />

                    <div className="tabla">
                        <table>
                            <thead>
                                <tr>
                                    <th>Orden</th>
                                    <th>Descripción</th>
                                    <th>Ponderación</th>
                                </tr>
                            </thead>
                            <tbody>
                                {seleccion.map(o=>(
                                    <tr key={o.idOpcionRespuesta}>
                                        <td>{o.orden}</td>
                                        <td>{o.descripcion}</td>
                                        <td>
                                            <input
                                                aria-label={'Ponderación '+o.descripcion}
                                                type="number"
                                                min="0"
                                                max="10"
                                                step="0.01"
                                                required
                                                value={puntos[o.idOpcionRespuesta]??'0'}
                                                onChange={e=>P({
                                                    ...puntos,
                                                    [o.idOpcionRespuesta]:e.target.value
                                                })}
                                            />
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    <p>Total: <strong>{suma.toFixed(2)} / 10</strong></p>

                    <Aviso
                        error={op.error||comp.error||factores.error||disponibles.error}
                        mensaje={op.mensaje}
                    />

                    <div className="acciones">
                        <button disabled={op.ocupado||!cargado}>
                            Aceptar
                        </button>

                        <a className="boton sec" href="/menuprincipal/gestionarpreguntas">
                            Cancelar
                        </a>
                    </div>
                </form>
            </section>
        </>
    );
}