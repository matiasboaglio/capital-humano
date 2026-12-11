package tp_desarrollo.capital_humano.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.math.BigDecimal;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.repository.PreguntaDAO;
import tp_desarrollo.capital_humano.patrones.Observer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;
import tp_desarrollo.capital_humano.patrones.GeneradorPreguntas;
import tp_desarrollo.capital_humano.enums.TipoModificacion;

@ExtendWith(MockitoExtension.class)
class GestorPreguntasTest {
    @Mock PreguntaDAO dao;
    @Mock GestorOpciones opciones;
    @Mock GestorFactores factores;
    @Mock Observer observador;
    @Mock GeneradorPreguntas generadorPreguntas;
    @InjectMocks GestorPreguntas gestor;
    private PreguntaDTO dto() {
        return new PreguntaDTO(null, "NOMBRE", "ENUNCIADO", "", "FA1", Set.of("OP1", "OP2"));
    }

    private OpcionRespuesta opcion(String id, int orden) {
        var o = new OpcionRespuesta();
        o.setIdOpcionRespuesta(id);
        o.setNombre("BINARIA");
        o.setOrden(orden);
        return o;
    }

    private void preparar() {
        var f = new Factor();
        f.setIdFactor("FA1");
        when(factores.buscarPorId("FA1")).thenReturn(f);
        when(opciones.buscarDisponiblePorId("OP1")).thenReturn(opcion("OP1", 1));
        when(opciones.buscarDisponiblePorId("OP2")).thenReturn(opcion("OP2", 2));
    }

    @Test
    void altaPonderacionesYAuditoria() {
        preparar();
        gestor.addObserver(observador);
        when(dao.save(any(Pregunta.class))).thenAnswer(i -> {
            Pregunta p = i.getArgument(0);
            p.setIdPregunta("PR1");
            return p;
        });
        var r = gestor.alta(new PreguntaPonderacionesDTO(dto(), List.of(new OpcionRespuestaIdPuntajeDTO("OP1", BigDecimal.TEN), new OpcionRespuestaIdPuntajeDTO("OP2", BigDecimal.ZERO))), "DEMO");
        assertEquals("PR1", r.idPregunta());
        verify(observador).update(any());
    }

    @Test
    void rechazaTotalIncorrecto() {
        preparar();
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(new PreguntaPonderacionesDTO(dto(), List.of(new OpcionRespuestaIdPuntajeDTO("OP1", BigDecimal.ONE), new OpcionRespuestaIdPuntajeDTO("OP2", BigDecimal.ONE))), "DEMO"));
        verify(dao, never()).save(any());
    }

    @Test
    void bajaAuditoria() {
        Pregunta p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("N");
        when(dao.findByIdPreguntaAndEliminadoFalse("PR1")).thenReturn(Optional.of(p));
        when(dao.eliminarLogicamente("PR1")).thenReturn(1);
        gestor.addObserver(observador);
        gestor.eliminarPregunta("PR1", "DEMO");
        verify(dao).eliminarLogicamente("PR1");
        ArgumentCaptor<EventoAuditoria> captor = ArgumentCaptor.forClass(EventoAuditoria.class);
        verify(observador).update(captor.capture());
        EventoAuditoria evento = captor.getValue();
        assertEquals("PREGUNTA", evento.nombreEntidad());
        assertEquals("PR1", evento.idEntidadAfectada());
        assertEquals(TipoModificacion.ELIMINACION, evento.accion());
        assertEquals("N", evento.descripcion());
        assertEquals("DEMO", evento.idConsultor());
        assertNotNull(evento.fechaHora());
    }

    @Test
    void rechazaEliminarPreguntaInexistente() {
        gestor.addObserver(observador);
        when(dao.findByIdPreguntaAndEliminadoFalse("PR999")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarPregunta("PR999", "DEMO"));
        verify(dao, never()).eliminarLogicamente(anyString());
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarPreguntaSinConsultor() {
        Pregunta p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("N");
        gestor.addObserver(observador);
        when(dao.findByIdPreguntaAndEliminadoFalse("PR1")).thenReturn(Optional.of(p));
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarPregunta("PR1", null));
        verify(dao, never()).eliminarLogicamente(anyString());
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarPreguntaConConsultorVacio() {
        Pregunta p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("N");
        gestor.addObserver(observador);
        when(dao.findByIdPreguntaAndEliminadoFalse("PR1")).thenReturn(Optional.of(p));
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarPregunta("PR1", " "));
        verify(dao, never()).eliminarLogicamente(anyString());
        verifyNoInteractions(observador);
    }

    @Test
    void noAuditaCuandoNoSeEliminaPregunta() {
        Pregunta p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("N");
        gestor.addObserver(observador);
        when(dao.findByIdPreguntaAndEliminadoFalse("PR1")).thenReturn(Optional.of(p));
        when(dao.eliminarLogicamente("PR1")).thenReturn(0);
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarPregunta("PR1", "DEMO"));
        verify(dao).eliminarLogicamente("PR1");
        verifyNoInteractions(observador);
    }

    private Factor factorCompleto() {
        var f = new Factor();
        f.setIdFactor("FA1");
        f.setNombre("JAVA");
        f.setDescripcion("Factor Java");
        var c = new CompetenciaTecnica();
        c.setIdCompetencia("CO1");
        c.setNombre("PROGRAMACION");
        c.setDescripcion("Competencia técnica");
        f.setCompetencia(c);
        return f;
    }

    private Pregunta existente() {
        var p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("NOMBRE");
        p.setEnunciado("ENUNCIADO");
        p.setFactor(factorCompleto());
        p.getOpcionesRespuesta().addAll(List.of(opcion("OP1", 1), opcion("OP2", 2)));
        return p;
    }

    private List<OpcionRespuestaIdPuntajeDTO> puntos() {
        return List.of(new OpcionRespuestaIdPuntajeDTO("OP1", BigDecimal.TEN), new OpcionRespuestaIdPuntajeDTO("OP2", BigDecimal.ZERO));
    }

    @Test
    void modificaYNotifica() {
        var p = existente();
        when(dao.findByIdPreguntaAndEliminadoFalse("PR1")).thenReturn(Optional.of(p));
        when(dao.findByFactor_IdFactorAndEliminadoFalse("FA1")).thenReturn(List.of(p));
        gestor.addObserver(observador);
        var d = new PreguntaDTO("PR1", "nuevo", "nuevo enunciado", "desc", "FA1", Set.of("OP1", "OP2"));
        assertEquals("NUEVO", gestor.modificar("PR1", new PreguntaPonderacionesDTO(d, puntos()), "DEMO").nombre());
        verify(observador).update(argThat(e -> e.accion() == TipoModificacion.MODIFICACION));
    }

    @Test
    void modificaReemplazandoOpcion() {
        var p = existente();
        var anterior = p.getOpcionesRespuesta().stream().filter(o -> o.getIdOpcionRespuesta().equals("OP2")).findFirst().orElseThrow();
        when(dao.findByIdPreguntaAndEliminadoFalse("PR1")).thenReturn(Optional.of(p));
        when(opciones.buscarDisponiblePorId("OP3")).thenReturn(opcion("OP3", 2));
        var d = new PreguntaDTO("PR1", "nuevo", "enunciado", "", "FA1", Set.of("OP1", "OP3"));
        var v = gestor.modificar("PR1", new PreguntaPonderacionesDTO(d, List.of(new OpcionRespuestaIdPuntajeDTO("OP1", BigDecimal.ONE), new OpcionRespuestaIdPuntajeDTO("OP3", BigDecimal.valueOf(9)))), "DEMO");
        assertTrue(anterior.isEliminado());
        assertEquals(Set.of("OP1", "OP3"), v.idOpcionesRespuesta());
    }

    @Test
    void noCambiaFactor() {
        var p = existente();
        when(dao.findByIdPreguntaAndEliminadoFalse("PR1")).thenReturn(Optional.of(p));
        var d = new PreguntaDTO("PR1", "N", "E", "", "FA2", Set.of("OP1", "OP2"));
        assertThrows(IllegalArgumentException.class, () -> gestor.modificar("PR1", new PreguntaPonderacionesDTO(d, puntos()), "DEMO"));
    }

    @Test
    void rechazaLongitudExcesiva() {
        var d = new PreguntaDTO(null, "x".repeat(256), "x".repeat(2001), "x".repeat(2001), "FA1", Set.of("OP1", "OP2"));
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(new PreguntaPonderacionesDTO(d, puntos()), "DEMO"));
    }

    @Test
    void rechazaUnaOpcion() {
        var d = new PreguntaDTO(null, "N", "E", "", "FA1", Set.of("OP1"));
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(new PreguntaPonderacionesDTO(d, puntos()), "DEMO"));
    }

    @Test
    void rechazaNombreYEnunciadoDuplicados() {
        when(dao.findByFactor_IdFactorAndEliminadoFalse("FA1")).thenReturn(List.of(existente()));
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(new PreguntaPonderacionesDTO(dto(), puntos()), "DEMO"));
        var d = new PreguntaDTO(null, "OTRO", "ENUNCIADO", "", "FA1", Set.of("OP1", "OP2"));
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(new PreguntaPonderacionesDTO(d, puntos()), "DEMO"));
    }

    @Test
    void rechazaPonderacionesAusentes() {
        preparar();
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(new PreguntaPonderacionesDTO(dto(), null), "DEMO"));
    }

    @Test
    void rechazaPonderacionesDuplicadas() {
        preparar();
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(new PreguntaPonderacionesDTO(dto(), List.of(new OpcionRespuestaIdPuntajeDTO("OP1", BigDecimal.TEN), new OpcionRespuestaIdPuntajeDTO("OP1", BigDecimal.ZERO))), "DEMO"));
    }

    @Test
    void rechazaOrdenIncorrecto() {
        var f = factorCompleto();
        when(factores.buscarPorId("FA1")).thenReturn(f);
        when(opciones.buscarDisponiblePorId("OP1")).thenReturn(opcion("OP1", 1));
        when(opciones.buscarDisponiblePorId("OP2")).thenReturn(opcion("OP2", 3));
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(new PreguntaPonderacionesDTO(dto(), puntos()), "DEMO"));
    }

    @Test
    void rechazaGruposDistintos() {
        var o = opcion("OP2", 2);
        o.setNombre("OTRO");
        when(factores.buscarPorId("FA1")).thenReturn(factorCompleto());
        when(opciones.buscarDisponiblePorId("OP1")).thenReturn(opcion("OP1", 1));
        when(opciones.buscarDisponiblePorId("OP2")).thenReturn(o);
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(new PreguntaPonderacionesDTO(dto(), puntos()), "DEMO"));
    }

    @Test
    void consultas() {
        var p = existente();
        when(dao.findByEliminadoFalse()).thenReturn(List.of(p));
        when(dao.findByIdPreguntaAndEliminadoFalse("PR1")).thenReturn(Optional.of(p));
        when(dao.findByNombreContainingIgnoreCaseAndEliminadoFalse("N")).thenReturn(List.of(p));
        when(dao.findByFactor_IdFactorAndEliminadoFalse("FA1")).thenReturn(List.of(p));
        when(opciones.toDTO(any(OpcionRespuesta.class))).thenAnswer(i -> {
            OpcionRespuesta o = i.getArgument(0);
            return new OpcionRespuestaDTO(o.getIdOpcionRespuesta(), o.getNombre(), "DESC", BigDecimal.ZERO, o.getOrden());
        });
        assertEquals("PR1", gestor.buscarPreguntaDTO("PR1").idPregunta());
        assertEquals(List.of(p), gestor.buscarPreguntasActivas());
        assertEquals(List.of(p), gestor.buscarPreguntasPorNombre("N"));
        assertEquals(List.of(p), gestor.buscarPreguntasPorFactor("FA1"));
        assertEquals(2, gestor.opciones("PR1").size());
        assertEquals(1, gestor.buscar(new PreguntaNombreFactorCompetenciaDTO("nom", "FA1", "CO1")).size());
        assertTrue(gestor.buscar(new PreguntaNombreFactorCompetenciaDTO(null, "OTRO", null)).isEmpty());
        assertTrue(gestor.buscar(new PreguntaNombreFactorCompetenciaDTO(null, null, "OTRA")).isEmpty());
        p.getFactor().setEliminado(true);
        assertTrue(gestor.buscar(new PreguntaNombreFactorCompetenciaDTO(null, null, null)).isEmpty());
    }

    @Test
    void guardaPregunta() {
        preparar();
        when(dao.save(any(Pregunta.class))).thenAnswer(i -> i.getArgument(0));
        assertEquals("NOMBRE", gestor.guardarPregunta(dto()).getNombre());
    }

    @Test
    void generaIAConGruposValidos() {
        var f = factorCompleto();
        when(factores.buscarPorId("FA1")).thenReturn(f);
        var o = opcion("OP3", 1);
        o.setNombre("INDIVIDUAL");
        when(opciones.buscarOpcionesDisponibles()).thenReturn(List.of(opcion("OP1", 1), opcion("OP2", 2), o));
        var d = new PreguntaGeneradaIADTO("N", "E", "D", "BINARIA");
        when(generadorPreguntas.generar("PROGRAMACION", "Competencia técnica", "JAVA", "Factor Java", List.of("BINARIA"))).thenReturn(d);
        assertSame(d, gestor.generarPreguntaIA(new SolicitudGeneracionIADTO("CO1", "FA1")));
        verifyNoInteractions(dao);
    }

    @Test
    void iaFactorAjeno() {
        when(factores.buscarPorId("FA1")).thenReturn(factorCompleto());
        assertThrows(IllegalArgumentException.class, () -> gestor.generarPreguntaIA(new SolicitudGeneracionIADTO("OTRA", "FA1")));
        verifyNoInteractions(generadorPreguntas);
    }

    @Test
    void iaSinGrupos() {
        when(factores.buscarPorId("FA1")).thenReturn(factorCompleto());
        when(opciones.buscarOpcionesDisponibles()).thenReturn(List.of(opcion("OP1", 1)));
        assertThrows(IllegalStateException.class, () -> gestor.generarPreguntaIA(new SolicitudGeneracionIADTO("CO1", "FA1")));
        verifyNoInteractions(generadorPreguntas);
    }

}
