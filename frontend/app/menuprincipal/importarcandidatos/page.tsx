
'use client';

import { useState } from 'react';
import { api } from '../../servicio';
import { Aviso, useOperacion } from '../../componentes';

type Resultado = {
    cantidadCreados: number;
    cantidadActualizados: number;
    cantidadEliminados: number;
};

export default function Importar() {
    const [archivo, setArchivo] = useState<File | null>(null);
    const [resultado, setResultado] = useState<Resultado | null>(null);

    const op = useOperacion();

    return (
        <>
            <h1>Importar candidatos</h1>

            <p className="sub">
                CU06 · CSV con separador punto y coma, cabecera y 11 columnas.
            </p>

            <section className="panel">
                <form
                    onSubmit={async e => {
                        e.preventDefault();

                        if (!archivo) return;

                        setResultado(null);

                        const datos = new FormData();
                        datos.append('archivo', archivo);

                        const r = await op.ejecutar(
                            () => api<Resultado>('/candidatos/importar', {
                                method: 'POST',
                                body: datos
                            }),
                            'Importación realizada con éxito'
                        );

                        if (r) setResultado(r);
                    }}
                >
                    <label>
                        Archivo CSV

                        <input
                            type="file"
                            accept=".csv,text/csv"
                            required
                            onChange={e => setArchivo(e.target.files?.[0] || null)}
                        />
                    </label>

                    <Aviso
                        error={op.error}
                        mensaje={op.mensaje}
                    />

                    <button disabled={op.ocupado || !archivo}>
                        {op.ocupado ? 'Importando…' : 'Importar'}
                    </button>
                </form>

                {op.ocupado && (
                    <progress aria-label="Importación en curso" />
                )}
            </section>

            {resultado && (
                <section className="grilla">
                    {[
                        ['Creados', resultado.cantidadCreados],
                        ['Actualizados', resultado.cantidadActualizados],
                        ['Eliminados', resultado.cantidadEliminados]
                    ].map(([t, n]) => (
                        <div className="panel" key={t}>
                            <span>{t}</span>
                            <div className="numero">{n}</div>
                        </div>
                    ))}
                </section>
            )}
        </>
    );
}
