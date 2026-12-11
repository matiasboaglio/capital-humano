package tp_desarrollo.capital_humano.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.math.BigDecimal;
import tp_desarrollo.capital_humano.domain.OpcionRespuesta;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.repository.OpcionRespuestaDAO;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import tp_desarrollo.capital_humano.patrones.Observer;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;
import tp_desarrollo.capital_humano.enums.TipoModificacion;

@ExtendWith(MockitoExtension.class)
class GestorOpcionesTest {
    @Mock OpcionRespuestaDAO dao;
    @Mock Observer observador;
    @InjectMocks GestorOpciones gestor;
    private OpcionRespuestaDTO dto(String id) {
        return new OpcionRespuestaDTO(id, "BINARIA", "SI", BigDecimal.TEN, 1);
    }

    private OpcionRespuesta opcion() {
        var o = gestor.toEntity(dto(null));
        o.setIdOpcionRespuesta("OP1");
        o.setDescripcionGrupo("BINARIA");
        return o;
    }

    private OpcionRespuestaGrupoDTO grupo(Integer a, Integer b, String x, String y) {
        return new OpcionRespuestaGrupoDTO("binaria", "opciones", List.of(new OpcionRespuestaOrdenDescripcionDTO(a, x), new OpcionRespuestaOrdenDescripcionDTO(b, y)));
    }

    @Test
    void convierteAEntidad() {
        var o = gestor.toEntity(dto(null));
        assertNull(o.getIdOpcionRespuesta());
        assertEquals("BINARIA", o.getNombre());
        assertEquals("SI", o.getDescripcion());
        assertEquals(BigDecimal.TEN, o.getPuntaje());
        assertEquals(1, o.getOrden());
    }

    @Test
    void convierteADTO() {
        var o = opcion();
        var r = gestor.toDTO(o);
        assertEquals("OP1", r.idOpcionRespuesta());
        assertEquals("BINARIA", r.nombre());
        assertEquals("SI", r.descripcion());
        assertEquals(BigDecimal.TEN, r.puntaje());
        assertEquals(1, r.orden());
    }

    @Test
    void buscaPorId() {
        var o = opcion();
        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP1")).thenReturn(Optional.of(o));
        assertEquals("OP1", gestor.buscarPorId("OP1").getIdOpcionRespuesta());
    }

    @Test
    void rechazaOpcionInexistente() {
        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP1")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> gestor.buscarPorId("OP1"));
    }

    @Test
    void rechazaOrdenRepetido() {
        assertThrows(IllegalArgumentException.class, () -> gestor.altaGrupo(grupo(1, 1, "SI", "NO")));
        verify(dao, never()).save(any());
    }

    @Test
    void rechazaOrdenNoConsecutivo() {
        assertThrows(IllegalArgumentException.class, () -> gestor.altaGrupo(grupo(1, 3, "SI", "NO")));
        verify(dao, never()).save(any());
    }

    @Test
    void rechazaDescripcionRepetida() {
        assertThrows(IllegalArgumentException.class, () -> gestor.altaGrupo(grupo(1, 2, "SI", "SI")));
        verify(dao, never()).save(any());
    }

    @Test
    void eliminaOpcionYNotificaObservador() {
        OpcionRespuesta o = opcion();
        gestor.addObserver(observador);
        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP1")).thenReturn(Optional.of(o));
        when(dao.tienePreguntasAsociadas("OP1")).thenReturn(false);
        gestor.eliminarOpcionRespuesta("OP1", "CONSULTOR");
        assertTrue(o.isEliminado());
        verify(dao).save(o);
        ArgumentCaptor<EventoAuditoria> captor = ArgumentCaptor.forClass(EventoAuditoria.class);
        verify(observador).update(captor.capture());
        EventoAuditoria evento = captor.getValue();
        assertEquals("OPCION_RESPUESTA", evento.nombreEntidad());
        assertEquals("OP1", evento.idEntidadAfectada());
        assertEquals(TipoModificacion.ELIMINACION, evento.accion());
        assertEquals("BINARIA", evento.descripcion());
        assertEquals("CONSULTOR", evento.idConsultor());
        assertNotNull(evento.fechaHora());
    }

    @Test
    void rechazaEliminarOpcionConPreguntas() {
        OpcionRespuesta o = opcion();
        gestor.addObserver(observador);
        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP1")).thenReturn(Optional.of(o));
        when(dao.tienePreguntasAsociadas("OP1")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> gestor.eliminarOpcionRespuesta("OP1", "CONSULTOR"));
        assertFalse(o.isEliminado());
        verify(dao, never()).save(any(OpcionRespuesta.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarOpcionSinConsultor() {
        OpcionRespuesta o = opcion();
        gestor.addObserver(observador);
        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP1")).thenReturn(Optional.of(o));
        when(dao.tienePreguntasAsociadas("OP1")).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarOpcionRespuesta("OP1", null));
        assertFalse(o.isEliminado());
        verify(dao, never()).save(any(OpcionRespuesta.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarOpcionInexistente() {
        gestor.addObserver(observador);
        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP999")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarOpcionRespuesta("OP999", "CONSULTOR"));
        verify(dao, never()).save(any(OpcionRespuesta.class));
        verifyNoInteractions(observador);
    }

    @Test
    void eliminaGrupoYNotificaCadaOpcion() {
        OpcionRespuesta o1 = opcion();
        OpcionRespuesta o2 = opcion();
        o2.setIdOpcionRespuesta("OP2");
        o2.setDescripcion("NO");
        o2.setOrden(2);
        gestor.addObserver(observador);
        when(dao.findByNombreIgnoreCaseAndEliminadoFalse("BINARIA")).thenReturn(List.of(o1, o2));
        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP1")).thenReturn(Optional.of(o1));
        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP2")).thenReturn(Optional.of(o2));
        when(dao.tienePreguntasAsociadas("OP1")).thenReturn(false);
        when(dao.tienePreguntasAsociadas("OP2")).thenReturn(false);
        gestor.eliminarGrupo("BINARIA", "CONSULTOR");
        assertTrue(o1.isEliminado());
        assertTrue(o2.isEliminado());
        verify(dao).save(o1);
        verify(dao).save(o2);
        ArgumentCaptor<EventoAuditoria> captor = ArgumentCaptor.forClass(EventoAuditoria.class);
        verify(observador, times(2)).update(captor.capture());
        List<EventoAuditoria> eventos = captor.getAllValues();
        assertTrue(eventos.stream().anyMatch(e -> e.idEntidadAfectada().equals("OP1")));
        assertTrue(eventos.stream().anyMatch(e -> e.idEntidadAfectada().equals("OP2")));
        assertTrue(eventos.stream().allMatch(e -> e.accion() == TipoModificacion.ELIMINACION));
        assertTrue(eventos.stream().allMatch(e -> "OPCION_RESPUESTA".equals(e.nombreEntidad())));
        assertTrue(eventos.stream().allMatch(e -> "CONSULTOR".equals(e.idConsultor())));
        assertTrue(eventos.stream().allMatch(e -> e.fechaHora() != null));
    }

    @Test
    void rechazaEliminarGrupoConUnaOpcionEnUso() {
        OpcionRespuesta o1 = opcion();
        OpcionRespuesta o2 = opcion();
        o2.setIdOpcionRespuesta("OP2");
        o2.setDescripcion("NO");
        o2.setOrden(2);
        gestor.addObserver(observador);
        when(dao.findByNombreIgnoreCaseAndEliminadoFalse("BINARIA")).thenReturn(List.of(o1, o2));
        when(dao.tienePreguntasAsociadas("OP1")).thenReturn(false);
        when(dao.tienePreguntasAsociadas("OP2")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> gestor.eliminarGrupo("BINARIA", "CONSULTOR"));
        assertFalse(o1.isEliminado());
        assertFalse(o2.isEliminado());
        verify(dao, never()).save(any(OpcionRespuesta.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarGrupoInexistente() {
        gestor.addObserver(observador);
        when(dao.findByNombreIgnoreCaseAndEliminadoFalse("INEXISTENTE")).thenReturn(List.of());
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarGrupo("INEXISTENTE", "CONSULTOR"));
        verify(dao, never()).save(any(OpcionRespuesta.class));
        verifyNoInteractions(observador);
    }

    @Test
    void consultaHistorica() {
        var o = opcion();
        when(dao.findById("OP1")).thenReturn(Optional.of(o));
        assertSame(o, gestor.buscarHistorica("OP1"));
        assertThrows(IllegalArgumentException.class, () -> gestor.buscarHistorica("OP9"));
    }

    @Test
    void disponiblesYBusqueda() {
        var o = opcion();
        when(dao.buscarOpcionesDisponibles()).thenReturn(List.of(o));
        when(dao.findByEliminadoFalse()).thenReturn(List.of(o));
        assertEquals(List.of(o), gestor.buscarOpcionesDisponibles());
        assertEquals(1, gestor.buscar(new OpcionRespuestaNombreDTO("bin"), true).size());
        assertTrue(gestor.buscar(new OpcionRespuestaNombreDTO("otra"), false).isEmpty());
    }

    @Test
    void guardaOpcion() {
        when(dao.save(any(OpcionRespuesta.class))).thenAnswer(i -> i.getArgument(0));
        assertEquals("BINARIA", gestor.guardarOpcionRespuesta(dto(null)).getNombre());
    }

    @Test
    void agrupaOpcionesOrdenadas() {
        var a = opcion();
        var b = opcion();
        b.setIdOpcionRespuesta("OP2");
        b.setOrden(2);
        b.setDescripcion("NO");
        when(dao.findByEliminadoFalse()).thenReturn(List.of(b, a));
        var g = gestor.grupos("bin").getFirst();
        assertEquals("BINARIA", g.nombre());
        assertEquals("SI", g.opciones().getFirst().descripcion());
        assertEquals(2, g.opciones().size());
    }

}
