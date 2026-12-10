import FormularioPregunta from '../../FormularioPregunta';

export default async function Modificar({params}:{params:Promise<{id:string}>}){
    const {id} = await params;

    return <FormularioPregunta id={id}/>;
}