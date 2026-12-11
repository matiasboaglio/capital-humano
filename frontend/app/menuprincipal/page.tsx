export default function Menu(){

    return (
        <>
            <h1>Menú principal</h1>
            <p className="sub">Seleccione una operación para comenzar.</p>

            <div className="grilla">
                {[
                    ['importarcandidatos','Importar candidatos','CU06 · Actualizar el padrón desde CSV'],
                    ['puestos','Gestionar puestos','CU09 · Crear puestos y requisitos'],
                    ['competencias','Gestionar competencias','CU13 · Definir competencias'],
                    ['factores','Gestionar factores','CU17 · Organizar factores'],
                    ['gestionarpreguntas','Gestionar preguntas','CU20–23 · Buscar, crear, modificar y dar de baja'],
                    ['gestionaropciones','Gestionar opciones de respuesta','CU24 y CU29 · Cargar listas de opciones'],
                    ['evaluarcandidatos','Evaluar candidatos','CU25 · Generar cuestionarios y claves'],
                    ['ordenmerito','Consultar orden de mérito','CU28 · Consultar e imprimir resultados']
                ].map(([r,t,d])=>(
                    <a className="tarjeta" key={r} href={'/menuprincipal/'+r}>
                        <strong>{t}</strong>
                        <p>{d}</p>
                    </a>
                ))}
            </div>
        </>
    );
}