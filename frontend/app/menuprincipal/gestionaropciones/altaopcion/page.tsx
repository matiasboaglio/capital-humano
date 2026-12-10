'use client';
import {useState} from 'react';
import {Aviso,Campo,useOperacion} from '../../../componentes';
import {enviar} from '../../../servicio';
export default function AltaOpcion(){
    const [nombre,N]=useState(''),
        [descripcion,D]=useState(''),
        [opciones,O]=useState([{orden:1,descripcion:''},{orden:2,descripcion:''}]);
    const op=useOperacion();
    return (
        <>
            <h1>Dar de alta opción de respuesta</h1>
            <section className="panel">
                <form onSubmit={async e=>{
                    e.preventDefault();
                    const r=await op.ejecutar(()=>enviar('/opciones',{nombre,descripcion,opciones}),'Opciones creadas correctamente');
                    if(r){
                        N('');
                        D('');
                        O([{orden:1,descripcion:''},{orden:2,descripcion:''}]);
                    }
                }}>
                    <div className="grilla">
                        <Campo nombre="Nombre" valor={nombre} cambiar={N}/>
                        <Campo nombre="Descripción" valor={descripcion} cambiar={D}/>
                    </div>
                    <h2>Lista de opciones</h2>
                    {opciones.map((o,i)=>
                        <div className="fila" key={i}>
                            <label>Orden
                                <input
                                    type="number"
                                    min="1"
                                    required
                                    value={o.orden}
                                    onChange={e=>O(opciones.map((x,j)=>j===i?{...x,orden:Number(e.target.value)}:x))}
                                />
                            </label>
                            <div style={{flex:1}}>
                                <Campo
                                    nombre="Descripción de opción"
                                    valor={o.descripcion}
                                    cambiar={v=>O(opciones.map((x,j)=>i===j?{...x,descripcion:v}:x))}
                                />
                            </div>
                            <button
                                type="button"
                                className="sec"
                                disabled={opciones.length<=2}
                                onClick={()=>O(opciones.filter((_,j)=>j!==i).map((x,j)=>({...x,orden:j+1})))}
                            >Quitar</button>
                        </div>
                    )}
                    <button
                        type="button"
                        className="sec"
                        onClick={()=>O([...opciones,{orden:opciones.length+1,descripcion:''}])}
                    >Agregar opción</button>
                    <Aviso error={op.error} mensaje={op.mensaje}/>
                    <div className="acciones">
                        <button disabled={op.ocupado}>Aceptar</button>
                        <a className="boton sec" href="/menuprincipal/gestionaropciones">Cancelar</a>
                    </div>
                </form>
            </section>
        </>
    )
}