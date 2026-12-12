'use client';
import {useState} from 'react';
import {Aviso,Campo,Seleccion,Tabla,useDatos,useOperacion} from '../../componentes';
import {api,consulta} from '../../servicio';
import type {Competencia,Factor,Pregunta} from '../../dominio';

export default function Preguntas(){

    const comp = useDatos<Competencia[]>('/competencias',[]);
    const factores = useDatos<Factor[]>('/factores',[]);

    const [nombre,N] = useState('');
    const [idCompetencia,C] = useState('');
    const [idFactor,F] = useState('');
    const [preguntas,P] = useState<Pregunta[]>([]);
    const op = useOperacion();

    async function buscar(){
        if(!nombre&&!idCompetencia&&!idFactor){
            op.setError('Ingrese al menos un filtro');
            return;
        }

        const r = await op.ejecutar(()=>api<Pregunta[]>(
            '/preguntas'+consulta({nombre,idCompetencia,idFactor})
        ));

        if(r) P(r);
    }

    return (
        <>
            <h1>Gestionar preguntas</h1>

            <a className="boton" href="/menuprincipal/gestionarpreguntas/altapregunta">
                Nueva pregunta
            </a>

            <section className="panel">
                <form onSubmit={e=>{
                    e.preventDefault();
                    void buscar();
                }}>
                    <div className="grilla">
                        <Seleccion
                            nombre="Competencia"
                            valor={idCompetencia}
                            cambiar={v=>{
                                C(v);
                                F('');
                            }}
                            requerido={false}
                            opciones={comp.datos.map(c=>({
                                id:c.idCompetencia,
                                texto:c.nombre
                            }))}
                        />

                        <Seleccion
                            nombre="Factor"
                            valor={idFactor}
                            cambiar={F}
                            requerido={false}
                            opciones={factores.datos
                                .filter(f=>!idCompetencia||f.idCompetencia===idCompetencia)
                                .map(f=>({
                                    id:f.idFactor,
                                    texto:f.nombre
                                }))}
                        />

                        <Campo
                            nombre="Nombre de pregunta"
                            valor={nombre}
                            cambiar={N}
                            requerido={false}
                        />
                    </div>

                    <Aviso
                        error={op.error||comp.error||factores.error}
                        mensaje={op.mensaje}
                    />

                    <button disabled={op.ocupado}>Buscar</button>
                </form>

                <Tabla
                    columnas={['Competencia','Factor','Pregunta','Acciones']}
                    filas={preguntas.map(p=>{
                        const f = factores.datos.find(f=>f.idFactor===p.idFactor);

                        return [
                            f?.nombreCompetencia||'',
                            f?.nombre||p.idFactor,
                            p.nombre,

                            <div className="fila" key={p.idPregunta}>
                                <a
                                    className="boton"
                                    href={'/menuprincipal/gestionarpreguntas/modificar/'+encodeURIComponent(p.idPregunta)}
                                >
                                    Modificar
                                </a>

                                <button
                                    className="peligro"
                                    disabled={op.ocupado}
                                    onClick={async()=>{
                                        if(!window.confirm(`Los datos de la pregunta ${p.nombre} serán eliminados. ¿Confirma?`)){
                                            return;
                                        }

                                        const r = await op.ejecutar(async()=>{
                                            await api('/preguntas/'+p.idPregunta,{method:'DELETE'});
                                            return true;
                                        },'Pregunta eliminada correctamente');

                                        if(r){
                                            P(preguntas.filter(x=>x.idPregunta!==p.idPregunta));
                                        }
                                    }}>
                                    Eliminar
                                </button>
                            </div>
                        ];
                    })}
                />
            </section>
        </>
    );
}