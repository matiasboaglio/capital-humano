'use client';
import {useState} from 'react';
import {Aviso,Campo,Tabla,useOperacion,useDatos} from '../../componentes';
import {api,consulta} from '../../servicio';
import type {Grupo} from '../../dominio';
export default function Opciones(){
    const [nombre,N]=useState(''),
        d=useDatos<Grupo[]>('/opciones/grupos',[]),
        op=useOperacion();
    return (
        <>
            <h1>Gestionar opciones de respuesta</h1>
            <a className="boton" href="/menuprincipal/gestionaropciones/altaopcion">Nueva opción de respuesta</a>
            <section className="panel">
                <form onSubmit={async e=>{
                    e.preventDefault();
                    const r=await op.ejecutar(()=>api<Grupo[]>('/opciones/grupos'+consulta({nombre})));
                    if(r)d.setDatos(r);
                }}>
                    <Campo nombre="Nombre" valor={nombre} cambiar={N} requerido={false}/>
                    <button disabled={op.ocupado}>Buscar</button>
                </form>
                <Aviso error={op.error||d.error} mensaje={op.mensaje}/>
                <Tabla
                    columnas={['Nombre','Descripción','Opciones','Acciones']}
                    filas={d.datos.map(g=>[
                        g.nombre,
                        g.descripcion,
                        g.opciones.map(o=>`${o.orden}. ${o.descripcion}`).join(' · '),
                        <button
                            key={g.nombre}
                            type="button"
                            className="peligro"
                            disabled={op.ocupado}
                            onClick={async()=>{
                                if(!window.confirm(
                                    '¿Desea eliminar el grupo de opciones '+g.nombre+'?'
                                )) return;
                            
                                await op.ejecutar(async()=>{
                                    await api<void>(
                                        '/opciones/grupos'+consulta({nombre:g.nombre}),
                                        {method:'DELETE'}
                                    );
                                
                                    d.setDatos(actual=>actual.filter(
                                        x=>x.nombre!==g.nombre
                                    ));
                                },'Grupo de opciones eliminado correctamente');
                            }}
                        >
                            Eliminar
                        </button>
                    ])}
                />
            </section>
        </>
    )
}
