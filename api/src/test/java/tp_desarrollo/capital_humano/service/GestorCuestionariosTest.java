package tp_desarrollo.capital_humano.service;

import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.repository.*;
import tp_desarrollo.capital_humano.enums.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorCuestionariosTest {
    @Mock CuestionarioDAO dao;
    @Mock BloqueCuestionarioDAO bloques;
    @Mock RespuestaCandidatoDAO respuestas;
    @Mock GestorResultadosCuestionario resultados;
    @Mock GestorCandidatos candidatos;
    @Mock GestorFunciones funciones;
    @Mock GestorOpciones opciones;
    @InjectMocks GestorCuestionarios gestor;
    private Cuestionario q() {
        Candidato c = new Candidato();
        c.setIdCandidato("CA1");
        c.setNombre("ANA");
        c.setApellido("PEREZ");
        c.setTipoDocumento(TipoDocumento.DNI);
        c.setNumeroDocumento("12345678");
        Cuestionario q = new Cuestionario();
        q.setIdCuestionario("CU1");
        q.setCandidato(c);
        q.setEstado(new EstadoActivo());
        q.setCantidadAccesos(0);
        q.setFechaFin(LocalDate.now().plusDays(7));
        q.setTiempoLimite(60);
        q.setIdEvaluacion("EV1");
        return q;
    }

    private void lock(Cuestionario q) {
        when(dao.bloquearPorId(q.getIdCuestionario())).thenReturn(Optional.of(q));
    }

    private void cred(Cuestionario q) {
        when(dao.idPorCredenciales("DNI", "12345678", "ABC12345")).thenReturn(Optional.of("CU1"));
        lock(q);
    }

    private Optional<String> autenticar() {
        return gestor.autenticar(TipoDocumento.DNI, "12345678", "ABC12345");
    }

    private void enProceso(Cuestionario q) {
        q.setEstado(new EstadoEnProceso());
        q.setFechaInicio(LocalDate.now());
        q.setHoraInicio(LocalTime.now());
    }

    @Test
    void autentica() {
        var q = q();
        cred(q);
        assertEquals(Optional.of("CU1"), autenticar());
        assertEquals(1, q.getCantidadAccesos());
        assertEquals(LocalDate.now(), q.getUltimoIngreso());
    }

    @Test
    void credencialesInvalidas() {
        assertTrue(autenticar().isEmpty());
        verify(dao, never()).bloquearPorId(anyString());
    }

    @Test
    void candidatoEliminado() {
        var q = q();
        q.getCandidato().setEliminado(true);
        cred(q);
        assertTrue(autenticar().isEmpty());
        assertEquals(0, q.getCantidadAccesos());
    }

    @Test
    void limiteAccesos() {
        var q = q();
        q.setCantidadAccesos(5);
        cred(q);
        assertThrows(IllegalStateException.class, this::autenticar);
        assertInstanceOf(EstadoIncompleto.class, q.getEstado());
    }

    @Test
    void limiteIncompleto() {
        var q = q();
        var e = new EstadoIncompleto();
        q.setEstado(e);
        q.setCantidadAccesos(5);
        cred(q);
        assertThrows(IllegalStateException.class, this::autenticar);
        assertSame(e, q.getEstado());
    }

    @Test
    void finalizadoNoAccede() {
        var q = q();
        q.setEstado(new EstadoFinalizado());
        cred(q);
        assertTrue(autenticar().isEmpty());
    }

    @Test
    void vencido() {
        var q = q();
        q.setFechaFin(LocalDate.now().minusDays(1));
        cred(q);
        assertTrue(autenticar().isEmpty());
        assertInstanceOf(EstadoSinContestar.class, q.getEstado());
    }

    @Test
    void tiempoAgotado() {
        var q = q();
        enProceso(q);
        var t = LocalDateTime.now().minusHours(2);
        q.setFechaInicio(t.toLocalDate());
        q.setHoraInicio(t.toLocalTime());
        cred(q);
        assertTrue(autenticar().isEmpty());
        assertInstanceOf(EstadoIncompleto.class, q.getEstado());
    }

    @Test
    void continuaEnProceso() {
        var q = q();
        enProceso(q);
        cred(q);
        assertEquals(Optional.of("CU1"), autenticar());
    }

    @Test
    void inexistente() {
        assertThrows(IllegalArgumentException.class, () -> gestor.actual("CU9", false));
    }

    @Test
    void actualizaVencidos() {
        var q = q();
        q.setFechaFin(LocalDate.now().minusDays(1));
        lock(q);
        when(dao.idsAbiertos()).thenReturn(List.of("CU1"));
        gestor.actualizarEstados();
        assertInstanceOf(EstadoSinContestar.class, q.getEstado());
    }

    private BloqueCuestionario bloque(Cuestionario q, int n) {
        var b = new BloqueCuestionario();
        b.setCuestionario(q);
        b.setNroBloque(n);
        q.getBloques().add(b);
        return b;
    }

    private RespuestaCandidato respuesta(String id, int orden) {
        var p = new Pregunta();
        p.setIdPregunta(id);
        var r = new RespuestaCandidato();
        r.setPregunta(p);
        r.setOrdenPregunta(orden);
        r.setEnunciadoModelo("Enunciado " + id);
        r.setOpcionesModelo("OP1;1;10;U0k=\nOP2;2;0;Tk8=");
        return r;
    }

    @Test
    void actualSinModelo() {
        var q = q();
        lock(q);
        assertThrows(IllegalStateException.class, () -> gestor.actual("CU1", true));
    }

    @Test
    void actualModeloInvalido() {
        var q = q();
        lock(q);
        bloque(q, 1);
        var r = respuesta("PR1", 0);
        r.setOpcionesModelo(null);
        when(respuestas.findByIdCuestionario("CU1")).thenReturn(List.of(r));
        assertThrows(IllegalStateException.class, () -> gestor.actual("CU1", true));
    }

    @Test
    void actualFinalizado() {
        var q = q();
        q.setEstado(new EstadoFinalizado());
        lock(q);
        assertEquals("Cuestionario completado con éxito", gestor.actual("CU1", false).mensaje());
    }

    @Test
    void actualEliminado() {
        var q = q();
        q.setEstado(new EstadoEliminado());
        lock(q);
        assertEquals("El cuestionario no está disponible", gestor.actual("CU1", true).mensaje());
    }

    @Test
    void instruccionesAntesDeComenzar() {
        var q = q();
        bloque(q, 1);
        lock(q);
        assertEquals("ACTIVO", gestor.actual("CU1", false).estado());
        assertNull(q.getFechaInicio());
    }

    @Test
    void comienzaYOrdenaPreguntas() {
        var q = q();
        bloque(q, 2);
        bloque(q, 1);
        lock(q);
        when(respuestas.findByIdCuestionarioAndNroBloque("CU1", 1)).thenReturn(List.of(respuesta("PR2", 2), respuesta("PR1", 1)));
        var v = gestor.actual("CU1", true);
        assertEquals("EN_PROCESO", v.estado());
        assertEquals(1, v.nroBloque());
        assertEquals("PR1", v.preguntas().getFirst().idPregunta());
        assertEquals(2, v.preguntas().getFirst().opciones().size());
    }

    @Test
    void responderCerrado() {
        var q = q();
        q.setEstado(new EstadoFinalizado());
        lock(q);
        assertEquals("El cuestionario no está disponible", gestor.responder("CU1", new RespuestaBloqueDTO(1, Map.of())).mensaje());
    }

    @Test
    void bloqueIncorrecto() {
        var q = q();
        enProceso(q);
        bloque(q, 1);
        lock(q);
        assertThrows(IllegalArgumentException.class, () -> gestor.responder("CU1", new RespuestaBloqueDTO(2, Map.of())));
    }

    @Test
    void respuestasIncompletas() {
        var q = q();
        enProceso(q);
        bloque(q, 1);
        lock(q);
        when(respuestas.findByIdCuestionarioAndNroBloque("CU1", 1)).thenReturn(List.of(respuesta("PR1", 1)));
        assertThrows(IllegalArgumentException.class, () -> gestor.responder("CU1", new RespuestaBloqueDTO(1, Map.of())));
    }

    @Test
    void opcionAjena() {
        var q = q();
        enProceso(q);
        var b = bloque(q, 1);
        lock(q);
        when(respuestas.findByIdCuestionarioAndNroBloque("CU1", 1)).thenReturn(List.of(respuesta("PR1", 1)));
        assertThrows(IllegalArgumentException.class, () -> gestor.responder("CU1", new RespuestaBloqueDTO(1, Map.of("PR1", "OTRA"))));
        assertFalse(b.isCompletado());
    }

    @Test
    void guardaBloqueYAvanza() {
        var q = q();
        enProceso(q);
        var b = bloque(q, 1);
        bloque(q, 2);
        lock(q);
        var r = respuesta("PR1", 1);
        when(respuestas.findByIdCuestionarioAndNroBloque("CU1", 1)).thenReturn(List.of(r));
        var o = new OpcionRespuesta();
        when(opciones.buscarHistorica("OP1")).thenReturn(o);
        var v = gestor.responder("CU1", new RespuestaBloqueDTO(1, Map.of("PR1", "OP1")));
        assertTrue(b.isCompletado());
        assertSame(o, r.getRespuesta());
        assertNotNull(r.getFechaHoraRespuesta());
        assertEquals(2, v.nroBloque());
        verifyNoInteractions(resultados);
    }

    @Test
    void finalizaUltimoBloque() {
        var q = q();
        enProceso(q);
        var b = bloque(q, 1);
        lock(q);
        var r = respuesta("PR1", 1);
        var lista = List.of(r);
        when(respuestas.findByIdCuestionarioAndNroBloque("CU1", 1)).thenReturn(lista);
        when(respuestas.findByIdCuestionario("CU1")).thenReturn(lista);
        when(opciones.buscarHistorica("OP1")).thenReturn(new OpcionRespuesta());
        var resultado = new ResultadoCuestionario();
        when(resultados.calcular(q, lista)).thenReturn(resultado);
        when(resultados.guardar(resultado)).thenReturn(resultado);
        var v = gestor.responder("CU1", new RespuestaBloqueDTO(1, Map.of("PR1", "OP1")));
        assertEquals("FINALIZADO", v.estado());
        assertTrue(b.isCompletado());
        assertSame(resultado, q.getResultadoCuestionario());
    }

    private Funcion funcion() {
        var f = new Funcion();
        f.setIdFuncion("FU1");
        f.setNombre("ANALISTA");
        return f;
    }

    private Funcion modelo() {
        var f = funcion();
        var c = new CompetenciaTecnica();
        c.setIdCompetencia("CO1");
        c.setNombre("JAVA");
        var fc = new FuncionCompetencia();
        fc.setFuncion(f);
        fc.setCompetencia(c);
        fc.setPonderacion(BigDecimal.TEN);
        f.getCompetencias().add(fc);
        var factor = new Factor();
        factor.setIdFactor("FA1");
        factor.setCompetencia(c);
        c.getFactores().add(factor);
        for (int i = 1; i <= 2; i++) {
            var p = new Pregunta();
            p.setIdPregunta("PR" + i);
            p.setEnunciado("Pregunta " + i);
            p.setFactor(factor);
            for (int j = 1; j <= 2; j++) {
                var o = new OpcionRespuesta();
                o.setIdOpcionRespuesta("OP" + i + j);
                o.setOrden(j);
                o.setDescripcion("Opción " + j);
                o.setPuntaje(j == 1?BigDecimal.TEN:BigDecimal.ZERO);
                p.getOpcionesRespuesta().add(o);
            }
            factor.getPreguntas().add(p);
        }
        return f;
    }

    private EvaluacionFuncionCandidatosDTO solicitud() {
        return new EvaluacionFuncionCandidatosDTO("FU1", Set.of("CA1"));
    }

    @Test
    void exigeCandidatos() {
        var d = new EvaluacionFuncionCandidatosDTO("FU1", Set.of());
        assertThrows(IllegalArgumentException.class, () -> gestor.evaluar(d));
        assertThrows(IllegalArgumentException.class, () -> gestor.validarEvaluacion(d));
    }

    @Test
    void exigeCompetencias() {
        when(funciones.buscarPorId("FU1")).thenReturn(funcion());
        assertThrows(IllegalArgumentException.class, () -> gestor.evaluar(solicitud()));
    }

    @Test
    void competenciaNoEvaluable() {
        var f = modelo();
        f.getCompetencias().iterator().next().getCompetencia().getFactores().clear();
        when(funciones.buscarPorId("FU1")).thenReturn(f);
        assertThrows(IllegalArgumentException.class, () -> gestor.validarEvaluacion(solicitud()));
    }

    @Test
    void rechazaCandidatoOcupado() {
        var q = q();
        when(funciones.buscarPorId("FU1")).thenReturn(modelo());
        when(candidatos.buscarEntidad("CA1")).thenReturn(q.getCandidato());
        when(dao.findByCandidato_IdCandidato("CA1")).thenReturn(List.of(q));
        assertThrows(IllegalArgumentException.class, () -> gestor.validarEvaluacion(solicitud()));
        assertThrows(IllegalArgumentException.class, () -> gestor.evaluar(solicitud()));
        verify(dao, never()).saveAndFlush(any());
    }

    @Test
    void validaEvaluacionDisponible() {
        when(funciones.buscarPorId("FU1")).thenReturn(modelo());
        when(candidatos.buscarEntidad("CA1")).thenReturn(q().getCandidato());
        assertDoesNotThrow(() -> gestor.validarEvaluacion(solicitud()));
    }

    @Test
    void generaEvaluacionYBloques() {
        var c = q().getCandidato();
        var f = modelo();
        when(funciones.buscarPorId("FU1")).thenReturn(f);
        when(candidatos.buscarEntidad("CA1")).thenReturn(c);
        when(dao.saveAndFlush(any(Cuestionario.class))).thenAnswer(i -> {
            Cuestionario q = i.getArgument(0);
            q.setIdCuestionario("CU1");
            return q;
        });
        when(bloques.saveAndFlush(any(BloqueCuestionario.class))).thenAnswer(i -> i.getArgument(0));
        when(respuestas.save(any(RespuestaCandidato.class))).thenAnswer(i -> i.getArgument(0));
        when(candidatos.toCandidatoClaveDTO(eq(c), any(Cuestionario.class))).thenAnswer(i -> {
            Cuestionario q = i.getArgument(1);
            return new CandidatoClaveDTO("CA1", "PEREZ", "ANA", TipoDocumento.DNI, "12345678", q.getClaveCuestionario());
        });
        var v = gestor.evaluar(solicitud());
        assertNotNull(v.idEvaluacion());
        assertEquals("ANALISTA", v.nombreFuncion());
        assertEquals(1, v.candidatos().size());
        assertTrue(v.candidatos().getFirst().claveIngreso().matches("[A-Z0-9]{8}"));
        var captor = ArgumentCaptor.forClass(RespuestaCandidato.class);
        verify(respuestas, times(2)).save(captor.capture());
        assertEquals(Set.of("PR1", "PR2"), captor.getAllValues().stream().map(r -> r.getPregunta().getIdPregunta()).collect(java.util.stream.Collectors.toSet()));
        verify(bloques).saveAndFlush(any());
    }

    @Test
    void resumenAgrupaYExcluyeEliminados() {
        var a = q();
        var b = q();
        b.setEstado(new EstadoFinalizado());
        var c = q();
        c.setEstado(new EstadoEliminado());
        var d = q();
        d.setIdEvaluacion(null);
        when(dao.findByFuncion_IdFuncion("FU1")).thenReturn(List.of(a, b, c, d));
        var lista = gestor.evaluaciones("FU1");
        assertEquals(1, lista.size());
        assertEquals(2, lista.getFirst().cantidadCandidatos());
        assertEquals(1, lista.getFirst().cantidadCompletos());
    }

    @Test
    void datosEvaluacionInexistente() {
        assertThrows(IllegalArgumentException.class, () -> gestor.datosEvaluacion("EV9"));
    }

    @Test
    void datosEvaluacion() {
        var q = q();
        q.setFuncion(funcion());
        when(dao.findByIdEvaluacion("EV1")).thenReturn(List.of(q));
        var dto = new CandidatoClaveDTO("CA1", "PEREZ", "ANA", TipoDocumento.DNI, "12345678", "ABC12345");
        when(candidatos.toCandidatoClaveDTO(q.getCandidato(), q)).thenReturn(dto);
        assertEquals(List.of(dto), gestor.datosEvaluacion("EV1").candidatos());
    }

    @Test
    void meritoExigeEvaluaciones() {
        assertThrows(IllegalArgumentException.class, () -> gestor.merito("FU1", List.of()));
    }

    @Test
    void meritoOrdenaYFiltra() {
        var a = q();
        var b = q();
        var c = q();
        var d = q();
        d.setEstado(new EstadoEliminado());
        var e = q();
        e.setIdEvaluacion("EV2");
        a.setEstado(new EstadoFinalizado());
        b.setEstado(new EstadoFinalizado());
        var ra = new ResultadoCuestionario();
        ra.setCumpleMinimos(true);
        ra.setPuntajeObtenido(BigDecimal.TEN);
        a.setResultadoCuestionario(ra);
        var rb = new ResultadoCuestionario();
        rb.setPuntajeObtenido(BigDecimal.ONE);
        b.setResultadoCuestionario(rb);
        when(dao.findByFuncion_IdFuncion("FU1")).thenReturn(List.of(c, b, a, d, e));
        var lista = gestor.merito("FU1", List.of("EV1"));
        assertEquals(3, lista.size());
        assertEquals("ORDEN DE MÉRITO", lista.getFirst().grupo());
        assertEquals(BigDecimal.TEN, lista.getFirst().puntaje());
        assertTrue(lista.stream().anyMatch(x -> x.grupo().equals("COMPLETO SIN MÍNIMOS")));
    }

    @Test
    void puestosMeritoCuentaCandidatos() {
        var filtro = new FuncionCodigoNombreEmpresaDTO(null, null, null);
        var dto = new FuncionDTO("FU1", "ANALISTA", "EMP", null, "DESC", List.of(), false, "COD");
        when(funciones.buscar(filtro)).thenReturn(List.of(dto));
        var a = q();
        var b = q();
        b.setEstado(new EstadoFinalizado());
        when(dao.findByFuncion_IdFuncion("FU1")).thenReturn(List.of(a, b));
        var v = gestor.puestosMerito(filtro).getFirst();
        assertEquals(1, v.candidatos());
        assertEquals(1, v.evaluacionesCompletas());
    }

}
