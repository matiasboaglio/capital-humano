'use client';

import {useState} from 'react';
import {Aviso,Campo,Tabla,useOperacion} from '../../componentes';
import {api,consulta} from '../../servicio';
import type {Puesto} from '../../dominio';

export default function Puestos(){
    const [codigo,C]=useState(''),
        [nombre,N]=useState(''),
        [empresa,E]=useState(''),
        [puestos,P]=useState<Puesto[]>([]);
    const op=useOperacion();

    return <>
        <h1>Gestionar puestos</h1>

        <a className="boton" href="/menuprincipal/puestos/altapuesto">Nuevo puesto</a>

        <section className="panel">
            <form onSubmit={async e=>{
                e.preventDefault();

                if(!codigo&&!nombre&&!empresa){
                    op.setError('Ingrese al menos un criterio');
                    return;
                }

                const r=await op.ejecutar(()=>api<Puesto[]>('/puestos'+consulta({codigo,nombre,empresa})));

                if(r)P(r);
            }}>
                <div className="grilla">
                    <Campo nombre="Código" valor={codigo} cambiar={C} requerido={false}/>
                    <Campo nombre="Nombre" valor={nombre} cambiar={N} requerido={false}/>
                    <Campo nombre="Empresa" valor={empresa} cambiar={E} requerido={false}/>
                </div>

                <Aviso error={op.error} mensaje={op.mensaje}/>

                <button disabled={op.ocupado}>Buscar</button>
            </form>

            <Tabla
                columnas={['Código','Puesto','Empresa','Competencias','Acciones']}
                filas={puestos.map(p=>[
                    p.codigo,
                    p.nombre,
                    p.empresa,
                    p.competencias.length,
                    <button
                        key={p.idFuncion}
                        type="button"
                        className="peligro"
                        disabled={op.ocupado}
                        onClick={async()=>{
                            if(!window.confirm(
                                '¿Desea eliminar el puesto '+p.nombre+'?'
                            )) return;
                        
                            await op.ejecutar(async()=>{
                                await api<void>('/puestos/'+p.idFuncion,{
                                    method:'DELETE'
                                });
                            
                                P(actual=>actual.filter(
                                    x=>x.idFuncion!==p.idFuncion
                                ));
                            },'Puesto eliminado correctamente');
                        }}
                    >
                        Eliminar
                    </button>
                ])}
            />
        </section>
    </>
}