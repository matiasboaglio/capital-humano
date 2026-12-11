package tp_desarrollo.capital_humano.service;

import java.util.Set;
import tp_desarrollo.capital_humano.domain.Competencia;
import tp_desarrollo.capital_humano.domain.CompetenciaTecnica;
import tp_desarrollo.capital_humano.dto.FactorDTO;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tp_desarrollo.capital_humano.domain.Factor;
import tp_desarrollo.capital_humano.domain.Pregunta;
import tp_desarrollo.capital_humano.repository.FactorDAO;
import tp_desarrollo.capital_humano.patrones.Observer;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;
import tp_desarrollo.capital_humano.enums.TipoModificacion;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorFactoresTest {
    @Mock FactorDAO dao;
    @Mock GestorCompetencias gestorCompetencias;
    @Mock Observer observador;
    @InjectMocks GestorFactores gestor;
    private Factor factor() {
        Factor f = new Factor();
        f.setIdFactor("FA001");
        f.setCodigo("POO01");
        f.setNombre("PROGRAMACION ORIENTADA A OBJETOS");
        f.setDescripcion("Factor de prueba");
        f.setNroOrden(1);
        f.setEliminado(false);
        return f;
    }

    private Pregunta pregunta(String id, boolean eliminado, Factor f) {
        Pregunta p = new Pregunta();
        p.setIdPregunta(id);
        p.setNombre("PREGUNTA " + id);
        p.setEnunciado("Enunciado de prueba");
        p.setEliminado(eliminado);
        p.setFactor(f);
        f.getPreguntas().add(p);
        return p;
    }

    @Test
    void eliminaFactorSinPreguntasYNotificaObservador() {
        Factor f = factor();
        gestor.addObserver(observador);
        when(dao.findByIdFactorAndEliminadoFalse("FA001")).thenReturn(Optional.of(f));
        gestor.eliminarFactor("FA001", "CONSULTOR");
        assertTrue(f.isEliminado());
        verify(dao).save(f);
        ArgumentCaptor<EventoAuditoria> captor = ArgumentCaptor.forClass(EventoAuditoria.class);
        verify(observador).update(captor.capture());
        EventoAuditoria evento = captor.getValue();
        assertEquals("FACTOR", evento.nombreEntidad());
        assertEquals("FA001", evento.idEntidadAfectada());
        assertEquals(TipoModificacion.ELIMINACION, evento.accion());
        assertEquals(f.getNombre(), evento.descripcion());
        assertEquals("CONSULTOR", evento.idConsultor());
        assertNotNull(evento.fechaHora());
    }

    @Test
    void eliminaFactorYSusPreguntas() {
        Factor f = factor();
        Pregunta p1 = pregunta("PR001", false, f);
        Pregunta p2 = pregunta("PR002", false, f);
        gestor.addObserver(observador);
        when(dao.findByIdFactorAndEliminadoFalse("FA001")).thenReturn(Optional.of(f));
        gestor.eliminarFactor("FA001", "CONSULTOR");
        assertTrue(f.isEliminado());
        assertTrue(p1.isEliminado());
        assertTrue(p2.isEliminado());
        verify(dao).save(f);
        ArgumentCaptor<EventoAuditoria> captor = ArgumentCaptor.forClass(EventoAuditoria.class);
        verify(observador, times(3)).update(captor.capture());
        List<EventoAuditoria> eventos = captor.getAllValues();
        assertEquals(2, eventos.stream().filter(e -> e.nombreEntidad().equals("PREGUNTA")).count());
        assertEquals(1, eventos.stream().filter(e -> e.nombreEntidad().equals("FACTOR")).count());
        assertTrue(eventos.stream().anyMatch(e -> e.idEntidadAfectada().equals("PR001")));
        assertTrue(eventos.stream().anyMatch(e -> e.idEntidadAfectada().equals("PR002")));
        assertTrue(eventos.stream().anyMatch(e -> e.idEntidadAfectada().equals("FA001")));
        assertTrue(eventos.stream().allMatch(e -> e.accion() == TipoModificacion.ELIMINACION));
        assertTrue(eventos.stream().allMatch(e -> "CONSULTOR".equals(e.idConsultor())));
        assertTrue(eventos.stream().allMatch(e -> e.fechaHora() != null));
        assertEquals(1, eventos.stream().map(EventoAuditoria::fechaHora).distinct().count());
    }

    @Test
    void noAuditaPreguntasPreviamenteEliminadas() {
        Factor f = factor();
        Pregunta p1 = pregunta("PR001", false, f);
        Pregunta p2 = pregunta("PR002", true, f);
        gestor.addObserver(observador);
        when(dao.findByIdFactorAndEliminadoFalse("FA001")).thenReturn(Optional.of(f));
        gestor.eliminarFactor("FA001", "CONSULTOR");
        assertTrue(f.isEliminado());
        assertTrue(p1.isEliminado());
        assertTrue(p2.isEliminado());
        ArgumentCaptor<EventoAuditoria> captor = ArgumentCaptor.forClass(EventoAuditoria.class);
        verify(observador, times(2)).update(captor.capture());
        assertFalse(captor.getAllValues().stream().anyMatch(e -> e.idEntidadAfectada().equals("PR002")));
    }

    @Test
    void rechazaEliminarFactorSinConsultor() {
        Factor f = factor();
        Pregunta p = pregunta("PR001", false, f);
        gestor.addObserver(observador);
        when(dao.findByIdFactorAndEliminadoFalse("FA001")).thenReturn(Optional.of(f));
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarFactor("FA001", null));
        assertFalse(f.isEliminado());
        assertFalse(p.isEliminado());
        verify(dao, never()).save(any(Factor.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarFactorInexistente() {
        gestor.addObserver(observador);
        when(dao.findByIdFactorAndEliminadoFalse("FA999")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarFactor("FA999", "CONSULTOR"));
        verify(dao, never()).save(any(Factor.class));
        verifyNoInteractions(observador);
    }

    private FactorDTO nuevo(int orden) {
        return new FactorDTO(null, "java", "descripcion", orden, "CO1", null, Set.of(), "COD");
    }

    private Competencia comp() {
        var c = new CompetenciaTecnica();
        c.setIdCompetencia("CO1");
        c.setNombre("PROGRAMACION");
        return c;
    }

    @Test
    void altaFactor() {
        when(gestorCompetencias.buscarPorId("CO1")).thenReturn(comp());
        when(dao.save(any(Factor.class))).thenAnswer(i -> {
            Factor f = i.getArgument(0);
            f.setIdFactor("FA1");
            return f;
        });
        var d = gestor.alta(nuevo(1));
        assertEquals("FA1", d.idFactor());
        assertEquals("JAVA", d.nombre());
        assertEquals("CO1", d.idCompetencia());
    }

    @Test
    void codigoDuplicado() {
        when(dao.existsByCodigoIgnoreCase("COD")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(nuevo(1)));
        verify(dao, never()).save(any());
    }

    @Test
    void nombreDuplicado() {
        when(dao.existsByNombreIgnoreCase("JAVA")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(nuevo(1)));
    }

    @Test
    void ordenInvalido() {
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(nuevo(0)));
    }

    @Test
    void ordenDuplicado() {
        when(dao.findByCompetencia_IdCompetenciaAndEliminadoFalseOrderByNroOrdenAsc("CO1")).thenReturn(List.of(factor()));
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(nuevo(1)));
    }

    @Test
    void rechazaIdYPreguntas() {
        assertThrows(IllegalArgumentException.class, () -> gestor.toEntity(new FactorDTO("FA1", "N", "D", 1, "CO1", null, Set.of(), "C")));
        assertThrows(IllegalArgumentException.class, () -> gestor.toEntity(new FactorDTO(null, "N", "D", 1, "CO1", null, Set.of("PR1"), "C")));
    }

    @Test
    void listarYBuscar() {
        var f = factor();
        f.setCompetencia(comp());
        pregunta("PR1", false, f);
        when(dao.findByEliminadoFalse()).thenReturn(List.of(f));
        when(dao.findByCompetencia_IdCompetenciaAndEliminadoFalseOrderByNroOrdenAsc("CO1")).thenReturn(List.of(f));
        when(dao.findByIdFactorAndEliminadoFalse("FA001")).thenReturn(Optional.of(f));
        assertEquals(Set.of("PR1"), gestor.listar(null).getFirst().idPreguntas());
        assertEquals(1, gestor.listar("CO1").size());
        assertEquals("FA001", gestor.buscarFactorDTO("FA001").idFactor());
    }

}
