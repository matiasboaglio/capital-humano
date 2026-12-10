'use client';

import {useState} from 'react';
import {Aviso,Campo,useDatos,useOperacion} from '../../../componentes';
import {enviar} from '../../../servicio';
import type {Competencia,Puesto} from '../../../dominio';

export default function AltaPuesto(){
    const comp=useDatos<Competencia[]>('/competencias',[]),
        op=useOperacion();
    const [codigo,C]=useState(''),
        [nombre,N]=useState(''),
        [empresa,E]=useState(''),
        [descripcion,D]=useState(''),
        [valores,V]=useState<Record<string,string>>({});

    return <>
        <h1>Dar de alta puesto</h1>

        <section className="panel">
            <form onSubmit={async e=>{
                e.preventDefault();

                if(!Object.keys(valores).length){
                    op.setError('Seleccione competencias');
                    return;
                }

                const r=await op.ejecutar(
                    ()=>enviar<Puesto>('/puestos',{
                        idFuncion:null,
                        codigo,
                        nombre,
                        empresa,
                        descripcion,
                        fechaFinalizacion:null,
                        eliminado:false,
                        competencias:Object.entries(valores).map(([idCompetencia,p])=>({
                            idFuncion:null,
                            idCompetencia,
                            ponderacion:Number(p)
                        }))
                    }),
                    'Puesto creado correctamente'
                );

                if(r){
                    C('');
                    N('');
                    E('');
                    D('');
                    V({});
                }
            }}>
                <div className="grilla">
                    <Campo nombre="Código" valor={codigo} cambiar={C}/>
                    <Campo nombre="Nombre" valor={nombre} cambiar={N}/>
                    <Campo nombre="Empresa" valor={empresa} cambiar={E}/>
                    <Campo nombre="Descripción" valor={descripcion} cambiar={D}/>
                </div>

                <h2>Competencias y ponderación mínima</h2>

                {comp.datos.map(c=>
                    <div className="fila" key={c.idCompetencia}>
                        <label>
                            <input
                                type="checkbox"
                                checked={c.idCompetencia in valores}
                                onChange={e=>{
                                    const copia={...valores};
                                    if(e.target.checked)copia[c.idCompetencia]='5';
                                    else delete copia[c.idCompetencia];
                                    V(copia);
                                }}
                            />
                            {c.nombre}
                        </label>

                        {c.idCompetencia in valores&&
                            <label>
                                Mínimo (0–10)
                                <input
                                    type="number"
                                    min="0"
                                    max="10"
                                    step="0.01"
                                    required
                                    value={valores[c.idCompetencia]}
                                    onChange={e=>V({...valores,[c.idCompetencia]:e.target.value})}
                                />
                            </label>
                        }
                    </div>
                )}

                <Aviso error={op.error||comp.error} mensaje={op.mensaje}/>

                <div className="acciones">
                    <button disabled={op.ocupado}>Aceptar</button>
                    <a className="boton sec" href="/menuprincipal/puestos">Cancelar</a>
                </div>
            </form>
        </section>
    </>
}