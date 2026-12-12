import type { Metadata } from 'next';
import './global.css';
export const metadata: Metadata = {
    title: 'Capit@l Humano', description: 'Gestión de evaluaciones de perfiles'
};

export default function Layout({children}: Readonly<{children: React.ReactNode}>) {
    return (
        <html lang="es">
        <body>
        <header className="marca">
            <a href="/menuprincipal">
                Capit<span>@</span>l Humano
            </a>
            <small>Gestión de evaluaciones</small>
        </header>
        {children}
        <footer>Capit@l Humano · DESO 2026 · UTN FRSF · Boaglio, Galetti, Holman, Szczyrba</footer>
        </body>
        </html>
    );
}