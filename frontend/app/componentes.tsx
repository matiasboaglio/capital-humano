'use client';

import { useEffect, useState } from 'react';
import type { ReactNode } from 'react';
import { api, errorTexto } from './servicio';



type AvisoProps = {
    error?: string;
    mensaje?: string;
};

export function Aviso({ error, mensaje }: AvisoProps) {
    return (
        <>
            {error && (
                <div className="aviso error" role="alert">
                    {error}
                </div>
            )}
            {mensaje && (
                <div className="aviso" role="status">
                    {mensaje}
                </div>
            )}
        </>
    );
}


type CampoProps = {
    nombre: string;
    valor: string;
    cambiar: (valor: string) => void;
    tipo?: string;
    requerido?: boolean;
    max?: number;
    lectura?: boolean;
};

export function Campo({
                          nombre,
                          valor,
                          cambiar,
                          tipo = 'text',
                          requerido = true,
                          max = 255,
                          lectura = false,
                      }: CampoProps) {
    return (
        <label>
            {nombre}
            {requerido ? ' *' : ''}
            <input
                type={tipo}
                value={valor}
                onChange={(e) => {
                    const texto = e.target.value;
                    cambiar(tipo === 'text' ? texto.toUpperCase() : texto);
                }}
                required={requerido}
                maxLength={max}
                readOnly={lectura}
            />
        </label>
    );
}

type Opcion = {
    id: string;
    texto: string;
};

type SeleccionProps = {
    nombre: string;
    valor: string;
    cambiar: (valor: string) => void;
    opciones: Opcion[];
    requerido?: boolean;
    deshabilitado?: boolean;
};

export function Seleccion({
                              nombre,
                              valor,
                              cambiar,
                              opciones,
                              requerido = true,
                              deshabilitado = false,
                          }: SeleccionProps) {
    return (
        <label>
            {nombre}
            {requerido ? ' *' : ''}
            <select
                value={valor}
                onChange={(e) => cambiar(e.target.value)}
                required={requerido}
                disabled={deshabilitado}
            >
                <option value="">Seleccione…</option>
                {opciones.map((opcion) => (
                    <option key={opcion.id} value={opcion.id}>
                        {opcion.texto}
                    </option>
                ))}
            </select>
        </label>
    );
}

type TablaProps = {
    columnas: string[];
    filas: ReactNode[][];
};

export function Tabla({ columnas, filas }: TablaProps) {
    return (
        <div className="tabla">
            <table>
                <thead>
                <tr>
                    {columnas.map((columna) => (
                        <th key={columna}>{columna}</th>
                    ))}
                </tr>
                </thead>
                <tbody>
                {filas.length > 0 ? (
                    filas.map((fila, i) => (
                        <tr key={i}>
                            {fila.map((celda, j) => (
                                <td key={j}>{celda}</td>
                            ))}
                        </tr>
                    ))
                ) : (
                    <tr>
                        <td colSpan={columnas.length}>No hay resultados.</td>
                    </tr>
                )}
                </tbody>
            </table>
        </div>
    );
}


export function useDatos<T>(ruta: string, inicial: T) {
    const [datos, setDatos] = useState<T>(inicial);
    const [error, setError] = useState('');
    const [cargando, setCargando] = useState(true);

    useEffect(() => {

        let activo = true;

        setCargando(true);

        api<T>(ruta)
            .then((respuesta) => {
                if (activo) {
                    setDatos(respuesta);
                    setError('');
                }
            })
            .catch((e) => {
                if (activo) {
                    setError(errorTexto(e));
                }
            })
            .finally(() => {
                if (activo) {
                    setCargando(false);
                }
            });

        return () => {
            activo = false;
        };
    }, [ruta]);

    return { datos, error, cargando, setDatos };
}


export function useOperacion() {
    const [error, setError] = useState('');
    const [mensaje, setMensaje] = useState('');
    const [ocupado, setOcupado] = useState(false);

    async function ejecutar<T>(tarea: () => Promise<T>, exito = '') {
        setError('');
        setMensaje('');
        setOcupado(true);

        try {
            const resultado = await tarea();
            setMensaje(exito);
            return resultado;
        } catch (e) {
            setError(errorTexto(e));
            return undefined;
        } finally {
            setOcupado(false);
        }
    }

    return { error, mensaje, ocupado, ejecutar, setError, setMensaje };
}

export async function salir() {
    await api('/acceso/salir', { method: 'POST' });
    window.location.assign('/');
}