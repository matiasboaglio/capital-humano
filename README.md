# Capit@l Humano — Gestión de Evaluaciones de Perfiles

Trabajo práctico de Ingeniería en Sistemas de Información — UTN, Facultad Regional Santa Fe (2026).

El sistema permite gestionar candidatos, puestos, competencias, factores, preguntas y opciones de respuesta, generar evaluaciones, completar cuestionarios y emitir órdenes de mérito. Se implementa mediante una arquitectura cliente-servidor, con un frontend web, una API REST y una base de datos relacional.

## Tecnologías empleadas

### Frontend

| Tecnología | Utilización en el proyecto |
|---|---|
| **Next.js 15.5.29** | Framework que organiza las pantallas mediante App Router, administra la navegación y redirige las solicitudes `/api` al backend. |
| **React 19.2.7 / React DOM** | Construcción de componentes visuales, formularios, tablas y ventanas modales. Los hooks administran el estado de la interfaz y las operaciones asíncronas. |
| **TypeScript 5.8.x** | Lenguaje utilizado para implementar la lógica de las pantallas y definir los tipos de los datos intercambiados con el backend. |
| **HTML / JSX / TSX** | Definición de la estructura de las páginas y los componentes de la interfaz. |
| **CSS** | Diseño visual de las pantallas, botones, tablas, formularios y disposición de los elementos. |
| **Fetch API** | Envío de solicitudes HTTP al backend y procesamiento de las respuestas JSON. Se centraliza en `frontend/app/servicio.ts`. |
| **Node.js y npm** | Entorno de ejecución de Next.js y administración de las dependencias del frontend mediante `package.json` y `package-lock.json`. |

### Backend

| Tecnología | Utilización en el proyecto |
|---|---|
| **Java 21** | Lenguaje de implementación de las entidades, servicios, controladores y reglas de negocio. El proyecto compila con destino Java 21. |
| **Spring Boot 4.2.0** | Configuración y puesta en marcha de la aplicación; administración de componentes e inyección de dependencias. |
| **Spring Web MVC** | Implementación de los endpoints REST, recepción de solicitudes HTTP, manejo de respuestas y sesiones de usuarios. |
| **Apache Tomcat embebido** | Servidor web que ejecuta la aplicación Spring Boot y atiende las solicitudes HTTP, sin requerir una instalación externa de Tomcat. |
| **Spring Data JPA** | Implementación de los DAO mediante interfaces de repositorio y consultas derivadas o JPQL. |
| **Jakarta Persistence (JPA) e Hibernate ORM** | Mapeo de las entidades Java a tablas relacionales y administración de sus asociaciones y persistencia. |
| **Spring Transactions** | Delimitación de operaciones transaccionales mediante `@Transactional`, para preservar la consistencia de los datos. |
| **Jakarta Validation** | Infraestructura de validación disponible para las entradas de la aplicación; se complementa con las validaciones de negocio de los gestores. |
| **PostgreSQL** | Base de datos relacional que almacena los datos del sistema, incluidos cuestionarios, respuestas, resultados y auditorías. |
| **Neon** | Servicio de PostgreSQL en la nube utilizado para alojar la base de datos compartida. |
| **PostgreSQL JDBC Driver** | Comunicación entre Java y PostgreSQL. |
| **Jackson** | Serialización y deserialización de los objetos Java y los mensajes JSON intercambiados con el frontend y el servicio de IA. |
| **Lombok** | Generación de constructores, getters, setters y otros métodos mediante anotaciones, reduciendo código repetitivo. |
| **Springdoc OpenAPI 3.2.1 / Swagger UI** | Documentación de la API REST y ejecución interactiva de sus endpoints. |
| **Apache POI 5.4.1** | Generación de archivos Excel en formato `.xls`. |
| **FastExcel 0.18.4** | Generación de archivos Excel en formato `.xlsx`. |
| **Google Gemini API** | Generación asistida de preguntas mediante inteligencia artificial (CU33), integrada mediante un adaptador y solicitudes HTTP con `RestClient`. |
| **Maven y Maven Wrapper** | Administración de dependencias, compilación, ejecución del backend y ejecución de pruebas. |
| **JUnit y Mockito** | Implementación de pruebas unitarias y simulación de dependencias para verificar la lógica de negocio de manera aislada. |
| **JaCoCo 0.8.13** | Medición de la cobertura de código de las pruebas, especialmente en la capa de servicios. |
| **Spring Boot DevTools** | Herramientas de apoyo al desarrollo local, como el reinicio automático ante cambios en el código compilado. |

### Herramientas y control de versiones

- **Git:** seguimiento de cambios del código fuente y trabajo colaborativo mediante ramas y commits.
- **GitHub:** alojamiento del repositorio y colaboración del equipo.

## Arquitectura del proyecto

```text
capital-humano/
├── api/          # Backend Java / Spring Boot
│   ├── src/main/ # Código productivo y recursos
│   ├── src/test/ # Pruebas unitarias
│   └── pom.xml   # Dependencias y configuración Maven
└── frontend/    # Frontend Next.js / React / TypeScript
    ├── app/     # Pantallas, componentes y comunicación con la API
    └── package.json
```

El navegador accede al frontend en el puerto 3000. Next.js reenvía las solicitudes `/api` al backend en el puerto 8080. Los controladores delegan las operaciones en los gestores, que aplican las reglas de negocio y acceden a PostgreSQL mediante los DAO.

## Endpoints REST por caso de uso

La API REST se ejecuta en `http://localhost:8080`. Desde el frontend, Next.js reenvía las rutas `/api` al backend. La siguiente tabla relaciona los casos de uso del enunciado con los endpoints declarados en los controladores del proyecto. Los endpoints compartidos pueden intervenir en más de un CU.

Los parámetros de ruta se indican entre llaves (`{id}`); los filtros y otros parámetros de consulta se indican después de `?`. Las operaciones de alta, modificación y autenticación reciben datos JSON en el cuerpo de la solicitud. La importación de candidatos utiliza `multipart/form-data`, que permite enviar archivos (el `.csv` de importación) y otros datos en una misma petición.

| CU | Caso de uso | Método y endpoint | Utilización |
|---|---|---|---|
| CU01 | Autenticar usuario | `POST /api/acceso/consultor` | Autenticar al consultor y crear su sesión. |
| CU01 | Autenticar usuario | `POST /api/acceso/candidato` | Autenticar al candidato mediante documento y clave de ingreso. |
| CU06 | Importar Candidatos | `POST /api/candidatos/importar` | Importar el CSV mediante el campo `archivo`. |
| CU08 | Gestionar Puestos o funciones | `GET /api/puestos?codigo=...&nombre=...&empresa=...` | Buscar puestos según filtros opcionales. |
| CU09 | Dar de alta Puesto o función | `GET /api/competencias` | Consultar las competencias disponibles para el puesto. |
| CU09 | Dar de alta Puesto o función | `POST /api/puestos` | Registrar el puesto y sus asociaciones. | 
| CU11 | Dar de baja un Puesto o función | `DELETE /api/puestos/{id}` | Eliminar lógicamente el puesto. |
| CU12 | Gestión de Competencias | `GET /api/competencias` | Listar competencias. |
| CU12 | Gestión de Competencias | `GET /api/competencias/{id}` | Consultar una competencia por identificador. |
| CU13 | Dar de alta Competencia | `POST /api/competencias` | Registrar una competencia. |
| CU15 | Dar de baja Competencia | `DELETE /api/competencias/{id}` | Eliminar lógicamente la competencia. |
| CU16 | Gestión de Factores | `GET /api/competencias` | Consultar competencias. |
| CU16 | Gestión de Factores | `GET /api/factores?idCompetencia=...` | Listar factores, opcionalmente filtrados por competencia. |
| CU17 | Dar de alta Factor | `GET /api/competencias` | Consultar competencias para asociar el factor. |
| CU17 | Dar de alta Factor | `POST /api/factores` | Registrar un factor. |
| CU19 | Dar de baja Factor | `DELETE /api/factores/{id}` | Eliminar lógicamente el factor y sus preguntas asociadas. |
| CU20 | Gestionar Preguntas | `GET /api/competencias` | Cargar competencias para la búsqueda. |
| CU20 | Gestionar Preguntas | `GET /api/factores?idCompetencia=...` | Cargar factores para la búsqueda. |
| CU20 | Gestionar Preguntas | `GET /api/preguntas?nombre=...&idFactor=...&idCompetencia=...` | Buscar preguntas mediante filtros opcionales. |
| CU21 | Dar alta Pregunta | `GET /api/competencias` | Consultar las competencias disponibles. |
| CU21 | Dar alta Pregunta | `GET /api/factores?idCompetencia=...` | Consultar los factores de la competencia. |
| CU21 | Dar alta Pregunta | `GET /api/opciones?disponibles=true` | Consultar opciones de respuesta disponibles. |
| CU21 | Dar alta Pregunta | `POST /api/preguntas` | Registrar una pregunta con sus opciones y ponderaciones. |
| CU22 | Modificar Pregunta | `GET /api/preguntas/{id}` | Recuperar los datos de la pregunta. |
| CU22 | Modificar Pregunta | `GET /api/preguntas/{id}/opciones` | Recuperar las opciones y ponderaciones asociadas. |
| CU22 | Modificar Pregunta | `GET /api/competencias` | Consultar competencias. |
| CU22 | Modificar Pregunta | `GET /api/factores?idCompetencia=...` | Consultar factores. |
| CU22 | Modificar Pregunta | `GET /api/opciones?disponibles=true` | Consultar opciones de respuesta disponibles. |
| CU22 | Modificar Pregunta | `PUT /api/preguntas/{id}` | Actualizar la pregunta. |
| CU23 | Dar de baja una Pregunta | `DELETE /api/preguntas/{id}` | Eliminar lógicamente la pregunta y registrar su auditoría. |
| CU24 | Gestionar Opciones de Respuestas | `GET /api/opciones/grupos?nombre=...` | Buscar grupos de opciones por nombre. |
| CU24 | Gestionar Opciones de Respuestas | `GET /api/opciones?nombre=...&disponibles=...` | Consultar opciones individuales con filtros opcionales. |
| CU25 | Evaluar a Candidato | `GET /api/candidatos?nombre=...&apellido=...&nroCandidato=...` | Buscar candidatos. |
| CU25 | Evaluar a Candidato | `GET /api/puestos?codigo=...&nombre=...&empresa=...` | Buscar puestos. |
| CU25 | Evaluar a Candidato | `POST /api/evaluaciones/validar` | Validar la evaluación antes de generarla. |
| CU25 | Evaluar a Candidato | `POST /api/evaluaciones` | Generar evaluaciones, cuestionarios y claves de ingreso. |
| CU25 | Evaluar a Candidato | `GET /api/evaluaciones/{id}/exportar?formato=xls` | Descargar el archivo de candidatos y claves de ingreso; formatos `csv`, `xls` y `xlsx` (por defecto `xls`). |
| CU26 | Completar Cuestionario | `GET /api/micuestionario` | Recuperar el cuestionario del candidato autenticado. |
| CU26 | Completar Cuestionario | `POST /api/micuestionario/comenzar` | Comenzar o continuar el cuestionario. |
| CU26 | Completar Cuestionario | `POST /api/micuestionario/responder` | Registrar las respuestas de un bloque y finalizar el cuestionario cuando corresponda. |
| CU28 | Emitir Orden de mérito | `GET /api/evaluaciones/puestosmerito?codigo=...&nombre=...&empresa=...` | Buscar puestos para emitir el orden de mérito. |
| CU28 | Emitir Orden de mérito | `GET /api/evaluaciones?idFuncion=...` | Listar las evaluaciones del puesto seleccionado. |
| CU28 | Emitir Orden de mérito | `GET /api/evaluaciones/merito?idFuncion=...&evaluaciones=...` | Obtener el orden de mérito de las evaluaciones seleccionadas. |
| CU29 | Dar de alta Opción de Respuesta | `POST /api/opciones` | Registrar un grupo de opciones de respuesta. |
| CU30 | Modificar Opción de Respuesta | — | No se identifica un endpoint de modificación de opciones. |
| CU31 | Dar de baja una opción de Respuesta | `DELETE /api/opciones/grupos?nombre=...` | Eliminar lógicamente un grupo de opciones, previa validación de sus asociaciones. |
| CU32 | Finalizar cuestionarios | — | Operación automática ejecutada por `CierreProgramado` mediante `@Scheduled`, que invoca `GestorCuestionarios.actualizarEstados()` cada 60 segundos de demora entre ejecuciones. No requiere endpoint REST. |
| CU33 | Generar pregunta con Inteligencia Artificial | `POST /api/preguntas/generar` | Generar una propuesta de pregunta mediante Gemini, sin guardarla automáticamente. |

### Endpoints auxiliares de sesión

| Método y endpoint | Utilización |
|---|---|
| `GET /api/acceso/sesion` | Consultar el perfil y el identificador de la sesión autenticada. |
| `POST /api/acceso/salir` | Cerrar la sesión del usuario. |

### Aclaraciones

- En CU28, el parámetro `evaluaciones` admite múltiples identificadores (por ejemplo, `evaluaciones=EV001&evaluaciones=EV002`, con identificadores ilustrativos). La impresión del reporte se realiza desde el frontend.
- La exportación del CU25 contiene candidatos y claves de ingreso; no debe confundirse con la exportación de resultados del CU07.
- Los endpoints sin implementación identificada se indican expresamente; no se presume que existan por el solo hecho de figurar en el enunciado.
- Para consultar los parámetros, esquemas de solicitud y respuesta y probar las operaciones disponibles, acceder a Swagger UI en `http://localhost:8080/swagger-ui/index.html`. Las operaciones que requieren autenticación deben ejecutarse con la sesión correspondiente.

## Para ejecutar el programa

### Requisitos previos

- JDK 21 o compatible (el proyecto compila con destino Java 21).
- Node.js y npm compatibles con Next.js 15.
- PowerShell y acceso a Internet para descargar dependencias y conectarse a Neon y Gemini.
- Base de datos previamente creada y con el esquema y los datos necesarios. Hibernate está configurado para validar el esquema, no para crearlo automáticamente.
- Credenciales de PostgreSQL y clave de Gemini proporcionadas por el equipo.

Abrir dos terminales de PowerShell desde la carpeta raíz `capital-humano`.

### Terminal 1 — Backend

```powershell
cd api

$env:SPRING_DATASOURCE_URL="jdbc:postgresql://ep-falling-river-b6b0ftxm-pooler.c-2.sa-east-1.aws.neon.tech:5432/neondb?sslmode=require"

$env:SPRING_DATASOURCE_USERNAME="neondb_owner"

$env:SPRING_DATASOURCE_PASSWORD="<CONTRASEÑA_POSTGRESQL>"

$env:GEMINI_API_KEY="<CLAVE_API_GEMINI>"

.\mvnw.cmd clean spring-boot:run
```

Reemplazar los marcadores por las credenciales suministradas por el equipo. Las variables de entorno se definen en la misma terminal donde se ejecuta el backend. Mantener la terminal abierta mientras se utiliza el sistema.

### Terminal 2 — Frontend

```powershell
cd frontend

# Ejecutar si es la primera instalación o si se eliminó node_modules:
npm.cmd ci

npm.cmd run dev -- --hostname 0.0.0.0
```

Mantener la terminal abierta. El parámetro `--hostname 0.0.0.0` permite que el frontend escuche en todas las interfaces de red; utilizarlo solamente en una red de confianza.

### Acceso al sistema

- **Aplicación:** http://localhost:3000
- **Swagger UI:** http://localhost:8080/swagger-ui/index.html

#### Usuario consultor

| Campo | Valor |
|---|---|
| Username | `CONSULTOR` |
| Password | CONTRASEÑA_CONSULTOR |

Para acceder como candidato se deben utilizar el tipo y número de documento y la clave de ingreso generada al crear su evaluación.

## Pruebas unitarias y cobertura

Desde la carpeta `api`:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd jacoco:report
Start-Process .\target\site\jacoco\index.html
```

En la última ejecución completa informada (27/12/2026) se superaron las 159 pruebas unitarias sin fallos ni errores. La cobertura de la capa `service` fue del 95,24 % de instrucciones, 81,61 % de ramas y 97,24 % de líneas, respetando el mínimo requerido del 80 %. Estos resultados corresponden a esa ejecución y deben verificarse nuevamente después de modificar el código.

Este archivo README.md fue generado por el grupo con ayuda de un agente de IA para corroborar tecnologías y garantizar de mejor forma su comprensión.
