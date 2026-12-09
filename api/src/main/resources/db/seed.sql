BEGIN;
INSERT INTO consultor(id_consultor,contrasena) VALUES ('DEMO','pbkdf2$210000$Q0gtZGVtby0yMDI2LXNlZWQ=$R9AQHUQ/zOQJ/teZGK+j/Un+qqvbklvf624hq0IMKIo=');
INSERT INTO candidato(id_candidato,nro_candidato,nombre,apellido,fecha_nacimiento,genero,nacionalidad,email,escolaridad,eliminado,tipo_documento,numero_documento) VALUES ('CA001', 'EXT001', 'ANA', 'PEREZ', '2000-01-01', 'M', 'ARGENTINA', 'demo1@example.invalid', 'UNIVERSITARIO', false,'DNI','40111222');
INSERT INTO candidato(id_candidato,nro_candidato,nombre,apellido,fecha_nacimiento,genero,nacionalidad,email,escolaridad,eliminado,tipo_documento,numero_documento) VALUES ('CA002', 'EXT002', 'JUAN', 'GOMEZ', '2000-01-01', 'H', 'ARGENTINA', 'demo2@example.invalid', 'UNIVERSITARIO', false,'DNI','40222333');
INSERT INTO candidato(id_candidato,nro_candidato,nombre,apellido,fecha_nacimiento,genero,nacionalidad,email,escolaridad,eliminado,tipo_documento,numero_documento) VALUES ('CA003', 'EXT003', 'LUCIA', 'LOPEZ', '2000-01-01', 'M', 'ARGENTINA', 'demo3@example.invalid', 'UNIVERSITARIO', false,'DNI','40333444');
INSERT INTO candidato(id_candidato,nro_candidato,nombre,apellido,fecha_nacimiento,genero,nacionalidad,email,escolaridad,eliminado,tipo_documento,numero_documento) VALUES ('CA004', 'EXT004', 'MARTIN', 'RUIZ', '2000-01-01', 'H', 'ARGENTINA', 'demo4@example.invalid', 'UNIVERSITARIO', false,'DNI','40444555');
INSERT INTO candidato(id_candidato,nro_candidato,nombre,apellido,fecha_nacimiento,genero,nacionalidad,email,escolaridad,eliminado,tipo_documento,numero_documento) VALUES ('CA005', 'EXT005', 'ELENA', 'DIAZ', '2000-01-01', 'M', 'ARGENTINA', 'demo5@example.invalid', 'UNIVERSITARIO', false,'DNI','40555666');
INSERT INTO candidato(id_candidato,nro_candidato,nombre,apellido,fecha_nacimiento,genero,nacionalidad,email,escolaridad,eliminado,tipo_documento,numero_documento) VALUES ('CA006', 'EXT006', 'LEO', 'SOSA', '2000-01-01', 'H', 'ARGENTINA', 'demo6@example.invalid', 'UNIVERSITARIO', false,'DNI','40666777');
INSERT INTO competencia(id_competencia,codigo,nombre,descripcion,eliminado) VALUES ('CO001','TEC-01','JAVA','PROGRAMACIÓN JAVA',false),('CO002','ACT-01','COLABORACIÓN','TRABAJO EN EQUIPO',false);
INSERT INTO competencia_tecnica VALUES ('CO001','JAVA');
INSERT INTO competencia_actitudinal VALUES ('CO002','COLABORACIÓN');
INSERT INTO factor(id_factor,codigo,nombre,descripcion,nro_orden,eliminado,id_competencia) VALUES ('FA001','F-01','POO','OBJETOS',1,false,'CO001'),('FA002','F-02','COMUNICACIÓN','COOPERACIÓN',1,false,'CO002'),('FA003','F-03','COLECCIONES','LISTAS Y CONJUNTOS',2,false,'CO001');
INSERT INTO funcion(id_funcion,codigo,nombre,empresa,descripcion,eliminado) VALUES ('FU001','P-01','DESARROLLADOR JAVA','EMPRESA DEMO','PUESTO DE PRUEBA',false);
INSERT INTO funcion_competencia VALUES ('FU001','CO001',6),('FU001','CO002',5);
INSERT INTO pregunta(id_pregunta,nombre,enunciado,descripcion,eliminado,id_factor) VALUES ('PR001','ENCAPSULAMIENTO','¿ES CORRECTO OCULTAR EL ESTADO INTERNO?','',false,'FA001');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP001','BINARIA 1','SÍ','DOS OPCIONES', 10,1,false,'PR001');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP002','BINARIA 1','NO','DOS OPCIONES', 0,2,false,'PR001');
INSERT INTO pregunta(id_pregunta,nombre,enunciado,descripcion,eliminado,id_factor) VALUES ('PR002','HERENCIA','¿PERMITE REUTILIZAR COMPORTAMIENTO?','',false,'FA001');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP003','BINARIA 2','SÍ','DOS OPCIONES', 10,1,false,'PR002');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP004','BINARIA 2','NO','DOS OPCIONES', 0,2,false,'PR002');
INSERT INTO pregunta(id_pregunta,nombre,enunciado,descripcion,eliminado,id_factor) VALUES ('PR003','POLIMORFISMO','¿PUEDE UNA REFERENCIA BASE CONTENER UN SUBTIPO?','',false,'FA001');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP005','BINARIA 3','SÍ','DOS OPCIONES', 10,1,false,'PR003');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP006','BINARIA 3','NO','DOS OPCIONES', 0,2,false,'PR003');
INSERT INTO pregunta(id_pregunta,nombre,enunciado,descripcion,eliminado,id_factor) VALUES ('PR004','ESCUCHA','¿ES IMPORTANTE ESCUCHAR AL EQUIPO?','',false,'FA002');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP007','BINARIA 4','SÍ','DOS OPCIONES', 10,1,false,'PR004');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP008','BINARIA 4','NO','DOS OPCIONES', 0,2,false,'PR004');
INSERT INTO pregunta(id_pregunta,nombre,enunciado,descripcion,eliminado,id_factor) VALUES ('PR005','AYUDA','¿ES ÚTIL COLABORAR CON LOS COMPAÑEROS?','',false,'FA002');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP009','BINARIA 5','SÍ','DOS OPCIONES', 10,1,false,'PR005');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP010','BINARIA 5','NO','DOS OPCIONES', 0,2,false,'PR005');
INSERT INTO pregunta(id_pregunta,nombre,enunciado,descripcion,eliminado,id_factor) VALUES ('PR006','DIÁLOGO','¿CONVIENE COMUNICAR LOS PROBLEMAS?','',false,'FA002');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP011','BINARIA 6','SÍ','DOS OPCIONES', 10,1,false,'PR006');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP012','BINARIA 6','NO','DOS OPCIONES', 0,2,false,'PR006');
INSERT INTO pregunta(id_pregunta,nombre,enunciado,descripcion,eliminado,id_factor) VALUES ('PR007','SET','¿EVITA DUPLICADOS UN SET?','',false,'FA003');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP013','BINARIA 7','SÍ','DOS OPCIONES', 10,1,false,'PR007');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP014','BINARIA 7','NO','DOS OPCIONES', 0,2,false,'PR007');
INSERT INTO pregunta(id_pregunta,nombre,enunciado,descripcion,eliminado,id_factor) VALUES ('PR008','LIST','¿MANTIENE ORDEN UNA LISTA?','',false,'FA003');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP015','BINARIA 8','SÍ','DOS OPCIONES', 10,1,false,'PR008');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado,id_pregunta) VALUES ('OP016','BINARIA 8','NO','DOS OPCIONES', 0,2,false,'PR008');
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado) VALUES ('OP017','BINARIA LIBRE','SÍ','DISPONIBLE',0,1,false);
INSERT INTO opcion_respuesta(id_opcion_respuesta,nombre,descripcion,descripcion_grupo,puntaje,orden,eliminado) VALUES ('OP018','BINARIA LIBRE','NO','DISPONIBLE',0,2,false);
INSERT INTO cuestionario(id_cuestionario,clave_cuestionario,preguntas_por_bloque,preguntas_por_factor,tiempo_limite,fecha_inicio,hora_inicio,fecha_fin,fecha_estado,fecha_hora_fin,cantidad_accesos,ultimo_ingreso,id_evaluacion,id_candidato,estado,id_funcion) VALUES ('CU001','DEMO2021',3,2,60,CURRENT_DATE - 1,TIME '09:00',CURRENT_DATE+7,CURRENT_DATE,CURRENT_TIMESTAMP - interval '1 day',2,CURRENT_DATE - 1,'EV-DEMO','CA001','FINALIZADO','FU001');
INSERT INTO bloque_cuestionario VALUES ('CU001',1,true,CURRENT_TIMESTAMP);
INSERT INTO bloque_cuestionario VALUES ('CU001',2,true,CURRENT_TIMESTAMP);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU001',1,'PR001',CURRENT_TIMESTAMP,'OP001',0,'¿ES CORRECTO OCULTAR EL ESTADO INTERNO?','OP001;1;10;U8ON
OP002;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU001',1,'PR002',CURRENT_TIMESTAMP,'OP003',1,'¿PERMITE REUTILIZAR COMPORTAMIENTO?','OP003;1;10;U8ON
OP004;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU001',1,'PR004',CURRENT_TIMESTAMP,'OP007',2,'¿ES IMPORTANTE ESCUCHAR AL EQUIPO?','OP007;1;10;U8ON
OP008;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU001',2,'PR005',CURRENT_TIMESTAMP,'OP009',3,'¿ES ÚTIL COLABORAR CON LOS COMPAÑEROS?','OP009;1;10;U8ON
OP010;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU001',2,'PR007',CURRENT_TIMESTAMP,'OP013',4,'¿EVITA DUPLICADOS UN SET?','OP013;1;10;U8ON
OP014;2;0;Tk8=','FA003','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU001',2,'PR008',CURRENT_TIMESTAMP,'OP015',5,'¿MANTIENE ORDEN UNA LISTA?','OP015;1;10;U8ON
OP016;2;0;Tk8=','FA003','CO001',6);
INSERT INTO resultado_cuestionario(id_cuestionario,puntaje_obtenido,puntaje_requerido,cumple_minimos,detalle_puntajes,fecha_calculo) VALUES ('CU001',20,11,true,'RESULTADO DEMO',CURRENT_TIMESTAMP);
INSERT INTO cuestionario(id_cuestionario,clave_cuestionario,preguntas_por_bloque,preguntas_por_factor,tiempo_limite,fecha_inicio,hora_inicio,fecha_fin,fecha_estado,fecha_hora_fin,cantidad_accesos,ultimo_ingreso,id_evaluacion,id_candidato,estado,id_funcion) VALUES ('CU002','DEMO2022',3,2,60,CURRENT_DATE - 1,TIME '09:00',CURRENT_DATE+7,CURRENT_DATE,CURRENT_TIMESTAMP - interval '1 day',2,CURRENT_DATE - 1,'EV-DEMO','CA002','FINALIZADO','FU001');
INSERT INTO bloque_cuestionario VALUES ('CU002',1,true,CURRENT_TIMESTAMP);
INSERT INTO bloque_cuestionario VALUES ('CU002',2,true,CURRENT_TIMESTAMP);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU002',1,'PR001',CURRENT_TIMESTAMP,'OP002',0,'¿ES CORRECTO OCULTAR EL ESTADO INTERNO?','OP001;1;10;U8ON
OP002;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU002',1,'PR002',CURRENT_TIMESTAMP,'OP004',1,'¿PERMITE REUTILIZAR COMPORTAMIENTO?','OP003;1;10;U8ON
OP004;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU002',1,'PR004',CURRENT_TIMESTAMP,'OP008',2,'¿ES IMPORTANTE ESCUCHAR AL EQUIPO?','OP007;1;10;U8ON
OP008;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU002',2,'PR005',CURRENT_TIMESTAMP,'OP010',3,'¿ES ÚTIL COLABORAR CON LOS COMPAÑEROS?','OP009;1;10;U8ON
OP010;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU002',2,'PR007',CURRENT_TIMESTAMP,'OP014',4,'¿EVITA DUPLICADOS UN SET?','OP013;1;10;U8ON
OP014;2;0;Tk8=','FA003','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU002',2,'PR008',CURRENT_TIMESTAMP,'OP016',5,'¿MANTIENE ORDEN UNA LISTA?','OP015;1;10;U8ON
OP016;2;0;Tk8=','FA003','CO001',6);
INSERT INTO resultado_cuestionario(id_cuestionario,puntaje_obtenido,puntaje_requerido,cumple_minimos,detalle_puntajes,fecha_calculo) VALUES ('CU002',0,11,false,'RESULTADO DEMO',CURRENT_TIMESTAMP);
INSERT INTO cuestionario(id_cuestionario,clave_cuestionario,preguntas_por_bloque,preguntas_por_factor,tiempo_limite,fecha_inicio,hora_inicio,fecha_fin,fecha_estado,fecha_hora_fin,cantidad_accesos,ultimo_ingreso,id_evaluacion,id_candidato,estado,id_funcion) VALUES ('CU003','DEMO2023',3,2,60,NULL,NULL,CURRENT_DATE+7,CURRENT_DATE,NULL,0,NULL,'EV-DEMO','CA003','ACTIVO','FU001');
INSERT INTO bloque_cuestionario VALUES ('CU003',1,false,NULL);
INSERT INTO bloque_cuestionario VALUES ('CU003',2,false,NULL);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU003',1,'PR001',NULL,NULL,0,'¿ES CORRECTO OCULTAR EL ESTADO INTERNO?','OP001;1;10;U8ON
OP002;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU003',1,'PR002',NULL,NULL,1,'¿PERMITE REUTILIZAR COMPORTAMIENTO?','OP003;1;10;U8ON
OP004;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU003',1,'PR004',NULL,NULL,2,'¿ES IMPORTANTE ESCUCHAR AL EQUIPO?','OP007;1;10;U8ON
OP008;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU003',2,'PR005',NULL,NULL,3,'¿ES ÚTIL COLABORAR CON LOS COMPAÑEROS?','OP009;1;10;U8ON
OP010;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU003',2,'PR007',NULL,NULL,4,'¿EVITA DUPLICADOS UN SET?','OP013;1;10;U8ON
OP014;2;0;Tk8=','FA003','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU003',2,'PR008',NULL,NULL,5,'¿MANTIENE ORDEN UNA LISTA?','OP015;1;10;U8ON
OP016;2;0;Tk8=','FA003','CO001',6);
INSERT INTO cuestionario(id_cuestionario,clave_cuestionario,preguntas_por_bloque,preguntas_por_factor,tiempo_limite,fecha_inicio,hora_inicio,fecha_fin,fecha_estado,fecha_hora_fin,cantidad_accesos,ultimo_ingreso,id_evaluacion,id_candidato,estado,id_funcion) VALUES ('CU004','DEMO2024',3,2,60,CURRENT_DATE - 1,TIME '09:00',CURRENT_DATE+7,CURRENT_DATE,NULL,2,CURRENT_DATE - 1,'EV-DEMO','CA004','INCOMPLETO','FU001');
INSERT INTO bloque_cuestionario VALUES ('CU004',1,false,NULL);
INSERT INTO bloque_cuestionario VALUES ('CU004',2,false,NULL);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU004',1,'PR001',NULL,NULL,0,'¿ES CORRECTO OCULTAR EL ESTADO INTERNO?','OP001;1;10;U8ON
OP002;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU004',1,'PR002',NULL,NULL,1,'¿PERMITE REUTILIZAR COMPORTAMIENTO?','OP003;1;10;U8ON
OP004;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU004',1,'PR004',NULL,NULL,2,'¿ES IMPORTANTE ESCUCHAR AL EQUIPO?','OP007;1;10;U8ON
OP008;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU004',2,'PR005',NULL,NULL,3,'¿ES ÚTIL COLABORAR CON LOS COMPAÑEROS?','OP009;1;10;U8ON
OP010;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU004',2,'PR007',NULL,NULL,4,'¿EVITA DUPLICADOS UN SET?','OP013;1;10;U8ON
OP014;2;0;Tk8=','FA003','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU004',2,'PR008',NULL,NULL,5,'¿MANTIENE ORDEN UNA LISTA?','OP015;1;10;U8ON
OP016;2;0;Tk8=','FA003','CO001',6);
INSERT INTO cuestionario(id_cuestionario,clave_cuestionario,preguntas_por_bloque,preguntas_por_factor,tiempo_limite,fecha_inicio,hora_inicio,fecha_fin,fecha_estado,fecha_hora_fin,cantidad_accesos,ultimo_ingreso,id_evaluacion,id_candidato,estado,id_funcion) VALUES ('CU005','DEMO2025',3,2,60,NULL,NULL,CURRENT_DATE+7,CURRENT_DATE,NULL,0,NULL,'EV-DEMO','CA005','SIN_CONTESTAR','FU001');
INSERT INTO bloque_cuestionario VALUES ('CU005',1,false,NULL);
INSERT INTO bloque_cuestionario VALUES ('CU005',2,false,NULL);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU005',1,'PR001',NULL,NULL,0,'¿ES CORRECTO OCULTAR EL ESTADO INTERNO?','OP001;1;10;U8ON
OP002;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU005',1,'PR002',NULL,NULL,1,'¿PERMITE REUTILIZAR COMPORTAMIENTO?','OP003;1;10;U8ON
OP004;2;0;Tk8=','FA001','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU005',1,'PR004',NULL,NULL,2,'¿ES IMPORTANTE ESCUCHAR AL EQUIPO?','OP007;1;10;U8ON
OP008;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU005',2,'PR005',NULL,NULL,3,'¿ES ÚTIL COLABORAR CON LOS COMPAÑEROS?','OP009;1;10;U8ON
OP010;2;0;Tk8=','FA002','CO002',5);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU005',2,'PR007',NULL,NULL,4,'¿EVITA DUPLICADOS UN SET?','OP013;1;10;U8ON
OP014;2;0;Tk8=','FA003','CO001',6);
INSERT INTO respuesta_candidato(id_cuestionario,nro_bloque,id_pregunta,fecha_hora_respuesta,id_opcion_respuesta,orden_pregunta,enunciado_modelo,opciones_modelo,id_factor_modelo,id_competencia_modelo,minimo_modelo) VALUES ('CU005',2,'PR008',NULL,NULL,5,'¿MANTIENE ORDEN UNA LISTA?','OP015;1;10;U8ON
OP016;2;0;Tk8=','FA003','CO001',6);
SELECT setval('seq_candidato', 6, true);
SELECT setval('seq_competencia', 2, true);
SELECT setval('seq_factor', 3, true);
SELECT setval('seq_funcion', 1, true);
SELECT setval('seq_pregunta', 8, true);
SELECT setval('seq_opcion_respuesta', 18, true);
SELECT setval('seq_cuestionario', 5, true);
UPDATE cuestionario SET fecha_hora_estado = CURRENT_TIMESTAMP WHERE fecha_hora_estado IS NULL;
COMMIT;
