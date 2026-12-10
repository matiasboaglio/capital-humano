'use client';
import {useEffect,useState} from 'react';
import {api} from '../servicio';
import {salir} from '../componentes';

export default function MenuLayout({children}:{children:React.ReactNode}){

    const [usuario,setUsuario] = useState('');

    useEffect(()=>{
        api<{perfil:string;id:string}>('/acceso/sesion')
            .then(s=>{
                if(s.perfil!=='CONSULTOR'){
                    window.location.assign('/cuestionario');
                }else{
                    setUsuario(s.id);
                }
            })
            .catch(()=>window.location.assign('/'));
    },[]);

    if(!usuario){
        return <main>Verificando sesión…</main>;
    }

    return (
        <main>
            <div className="fila noimprimir">
                <strong>Consultor: {usuario}</strong>
                <a href="/menuprincipal" className="boton sec">Inicio</a>
                <button className="sec" onClick={()=>void salir()}>
                    Salir
                </button>
            </div>

            <nav className="menu noimprimir">
                {[
                    ['importarcandidatos','Candidatos'],
                    ['puestos','Puestos'],
                    ['competencias','Competencias'],
                    ['factores','Factores'],
                    ['gestionarpreguntas','Preguntas'],
                    ['gestionaropciones','Opciones'],
                    ['evaluarcandidatos','Evaluar'],
                    ['ordenmerito','Orden de mérito']
                ].map(([r,t])=>(
                    <a key={r} href={'/menuprincipal/'+r}>
                        {t}
                    </a>
                ))}
            </nav>

            {children}
        </main>
    );
}