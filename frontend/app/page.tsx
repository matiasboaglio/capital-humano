'use client';
import {useState} from 'react';
import {enviar} from './servicio';
import {Aviso,Campo,Seleccion,useOperacion} from './componentes';

export default function Acceso(){

    const [perfil,setPerfil] = useState('CONSULTOR');
    const [usuario,setUsuario] = useState('');
    const [clave,setClave] = useState('');
    const [tipo,setTipo] = useState('DNI');
    const [documento,setDocumento] = useState('');
    const op = useOperacion();

    return (
        <main className="login">
            <h1>Ingresar al sistema</h1>
            <p className="sub">Seleccione cómo desea acceder.</p>

            <section className="panel">
                <div className="fila">
                    <button
                        className={perfil==='CONSULTOR'?'':'sec'}
                        onClick={()=>{
                            setPerfil('CONSULTOR');
                            setClave('');
                            op.setError('');
                        }}>
                        Consultor
                    </button>

                    <button
                        className={perfil==='CANDIDATO'?'':'sec'}
                        onClick={()=>{
                            setPerfil('CANDIDATO');
                            setClave('');
                            op.setError('');
                        }}>
                        Realizar cuestionario
                    </button>
                </div>

                <Aviso error={op.error}/>

                <form onSubmit={async e=>{
                    e.preventDefault();

                    const s = await op.ejecutar(()=>
                        enviar<{perfil:string}>(
                            '/acceso/'+(perfil==='CONSULTOR'?'consultor':'candidato'),
                            perfil==='CONSULTOR'
                                ? {nombreUsuario:usuario,contrasena:clave}
                                : {tipoDocumento:tipo,numeroDocumento:documento,clave}
                        )
                    );

                    if(s){
                        window.location.assign(
                            s.perfil==='CONSULTOR'?'/menuprincipal':'/cuestionario'
                        );
                    }else{
                        setUsuario('');
                        setDocumento('');
                        setClave('');
                    }
                }}>

                    {perfil==='CONSULTOR' ? (
                        <Campo
                            nombre="Usuario"
                            valor={usuario}
                            cambiar={setUsuario}
                            max={15}
                        />
                    ) : (
                        <>
                            <Seleccion
                                nombre="Tipo de documento"
                                valor={tipo}
                                cambiar={setTipo}
                                opciones={['DNI','LE','LC','PP'].map(id=>({id,texto:id}))}
                            />

                            <Campo
                                nombre="Número de documento"
                                valor={documento}
                                cambiar={setDocumento}
                            />
                        </>
                    )}

                    <Campo
                        nombre={perfil==='CONSULTOR'?'Contraseña':'Clave'}
                        valor={clave}
                        cambiar={setClave}
                        tipo="password"
                        max={perfil==='CONSULTOR'?20:8}
                    />

                    <button disabled={op.ocupado}>
                        {op.ocupado?'Verificando…':'Ingresar'}
                    </button>
                </form>
            </section>
        </main>
    );
}