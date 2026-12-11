'use client';

import {useState} from 'react';
import {Aviso,Campo,Seleccion,Tabla,useDatos,useOperacion} from '../../componentes';
import {enviar,api} from '../../servicio';
import type {Competencia,Factor} from '../../dominio';

export default function Factores(){
    const comp=useDatos<Competencia[]>('/competencias',[]),
        d=useDatos<Factor[]>('/factores',[]),
        op=useOperacion();
    const [codigo,C]=useState(''),
        [nombre,N]=useState(''),
        [descripcion,D]=useState(''),
        [idCompetencia,I]=useState(''),
        [orden,O]=useState('1');

    return <>
        <h1>Factores</h1>

        <section className="panel">
            <h2>Alta de factor · CU17</h2>

            <form onSubmit={async e=>{
                e.preventDefault();

                const r=await op.ejecutar(
                ()=>enviar<Factor>('/factores',{
                    idFactor:null,
                    codigo,
                    nombre,
                    descripcion,
                    idCompetencia,
                    nombreCompetencia:null,
                    nroOrden:Number(orden),
                    idPreguntas:[],
                    eliminado:false
                }),
                'Factor creado correctamente'
            );

                if(r){
                    C('');
                    N('');
                    D('');
                    O(String(Number(orden)+1));
                    d.setDatos([...d.datos,r]);
                }
            }}>
                <div className="grilla">
                    <Campo nombre="Código" valor={codigo} cambiar={C}/>
                    <Campo nombre="Nombre" valor={nombre} cambiar={N}/>
                    <Campo nombre="Descripción" valor={descripcion} cambiar={D} max={2000}/>
                    <Seleccion
                        nombre="Competencia"
                        valor={idCompetencia}
                        cambiar={v=>{
                            I(v);
                            O(String(Math.max(0,...d.datos.filter(f=>f.idCompetencia===v).map(f=>f.nroOrden))+1));
                        }}
                        opciones={comp.datos.map(c=>({id:c.idCompetencia,texto:c.nombre}))}
                    />
                    <label>
                        Orden *
                        <input required type="number" min="1" value={orden} onChange={e=>O(e.target.value)}/>
                    </label>
                </div>

                <Aviso error={op.error||comp.error||d.error} mensaje={op.mensaje}/>

                <button disabled={op.ocupado}>Aceptar</button>
            </form>
        </section>

        <Tabla
            columnas={['Competencia','Código','Nombre','Orden','Acciones']}
            filas={d.datos
                .filter(f=>!idCompetencia||f.idCompetencia===idCompetencia)
                .sort((a,b)=>a.nroOrden-b.nroOrden)
                .map(f=>[
                    f.nombreCompetencia,
                    f.codigo,
                    f.nombre,
                    f.nroOrden,
                    <button
                        key={f.idFactor}
                        type="button"
                        className="peligro"
                        disabled={op.ocupado}
                        onClick={async()=>{
                            if(!window.confirm(
                                '¿Desea eliminar el factor '+f.nombre+'?\n\n'+
                                'También se eliminarán todas sus preguntas asociadas.'
                            )) return;
                        
                            await op.ejecutar(async()=>{
                                await api<void>('/factores/'+f.idFactor,{
                                    method:'DELETE'
                                });
                            
                                d.setDatos(actual=>actual.filter(
                                    x=>x.idFactor!==f.idFactor
                                ));
                            },'Factor y preguntas asociadas eliminados correctamente');
                        }}
                    >
                        Eliminar
                    </button>
                ])}
        />
    </>
}