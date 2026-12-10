'use client';

import {useState} from 'react';
import {Aviso,Campo,Seleccion,Tabla,useDatos,useOperacion} from '../../componentes';
import {enviar,api} from '../../servicio';
import type {Competencia} from '../../dominio';

export default function Competencias(){
    const d=useDatos<Competencia[]>('/competencias',[]),
        op=useOperacion();
    const [codigo,C]=useState(''),
        [nombre,N]=useState(''),
        [descripcion,D]=useState(''),
        [tipo,T]=useState('TECNICA'),
        [detalles,E]=useState('');

    return <>
        <h1>Competencias</h1>

        <section className="panel">
            <h2>Alta de competencia · CU13</h2>

            <form onSubmit={async e=>{
                e.preventDefault();

                const r=await op.ejecutar(
                    ()=>enviar<Competencia>('/competencias',{
                        idCompetencia:null,
                        codigo,
                        nombre,
                        descripcion,
                        tipo,
                        detalles,
                        idFactores:[],
                        funciones:[],
                        eliminado:false
                    }),
                    'Competencia creada correctamente'
                );

                if(r){
                    C('');
                    N('');
                    D('');
                    E('');
                    d.setDatos([...d.datos,r]);
                }
            }}>
                <div className="grilla">
                    <Campo nombre="Código" valor={codigo} cambiar={C}/>
                    <Campo nombre="Nombre" valor={nombre} cambiar={N}/>
                    <Campo nombre="Descripción" valor={descripcion} cambiar={D}/>
                    <Seleccion
                        nombre="Tipo"
                        valor={tipo}
                        cambiar={T}
                        opciones={[
                            {id:'TECNICA',texto:'Técnica'},
                            {id:'ACTITUDINAL',texto:'Actitudinal'}
                        ]}
                    />
                    <Campo nombre={tipo==='TECNICA'?'Tecnología':'Comportamiento'} valor={detalles} cambiar={E}/>
                </div>

                <Aviso error={op.error||d.error} mensaje={op.mensaje}/>

                <button disabled={op.ocupado}>Aceptar</button>
            </form>
        </section>

        <Tabla
            columnas={['Código','Nombre','Tipo','Descripción']}
            filas={d.datos.map(c=>[c.codigo,c.nombre,c.tipo,c.descripcion])}
        />
    </>
}