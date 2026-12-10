export async function api<T>(ruta: string, opciones: RequestInit = {}): Promise<T> {
    const encabezados = new Headers(opciones.headers);
    if (opciones.body && !(opciones.body instanceof FormData)) encabezados.set('Content-Type', 'application/json');
    const r = await fetch('/api' + ruta, {
        ...opciones,
        headers: encabezados,
        credentials: 'same-origin',
        cache: 'no-store'
    });
    if (!r.ok) {
        let mensaje = r.status === 500
            ? 'Error 500: Ocurrió un error interno del servidor. Intente nuevamente.'
            : `Error ${r.status}`;
        try {
            const e = await r.json();
            mensaje = e.mensaje || e.detail || mensaje;
        } catch { }
        if (r.status === 401 && !ruta.startsWith('/acceso/')) {
            window.location.assign('/');
        }
        throw new Error(mensaje);
    }
    const texto = await r.text();
    return (texto ? JSON.parse(texto) : undefined) as T;
}
export const enviar = <T>(ruta: string, datos: unknown, metodo = 'POST') =>
    api<T>(ruta, {
        method: metodo,
        body: JSON.stringify(datos)
    });
export const consulta = (campos: Record<string,string>) =>
    '?' + new URLSearchParams(
        Object.entries(campos).filter(([,v]) => v.trim())
    ).toString();
export const errorTexto = (e: unknown) =>
    e instanceof Error ? e.message : 'No se pudo completar la operación';