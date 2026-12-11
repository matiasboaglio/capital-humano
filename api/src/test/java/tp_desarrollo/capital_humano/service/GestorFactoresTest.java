package tp_desarrollo.capital_humano.service;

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

    private Factor factor(){
        Factor f = new Factor();
        f.setIdFactor("FA001");
        f.setCodigo("POO01");
        f.setNombre("PROGRAMACION ORIENTADA A OBJETOS");
        f.setDescripcion("Factor de prueba");
        f.setNroOrden(1);
        f.setEliminado(false);
        return f;
    }

    private Pregunta pregunta(String id, boolean eliminado, Factor f){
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
    void eliminaFactorSinPreguntasYNotificaObservador(){
        Factor f = factor();
        gestor.addObserver(observador);

        when(dao.findByIdFactorAndEliminadoFalse("FA001"))
            .thenReturn(Optional.of(f));

        gestor.eliminarFactor("FA001","CONSULTOR");

        assertTrue(f.isEliminado());
        verify(dao).save(f);

        ArgumentCaptor<EventoAuditoria> captor =
            ArgumentCaptor.forClass(EventoAuditoria.class);

        verify(observador).update(captor.capture());

        EventoAuditoria evento = captor.getValue();

        assertEquals("FACTOR",evento.nombreEntidad());
        assertEquals("FA001",evento.idEntidadAfectada());
        assertEquals(TipoModificacion.ELIMINACION,evento.accion());
        assertEquals(f.getNombre(),evento.descripcion());
        assertEquals("CONSULTOR",evento.idConsultor());
        assertNotNull(evento.fechaHora());
    }

    @Test
    void eliminaFactorYSusPreguntas(){
        Factor f = factor();

        Pregunta p1 = pregunta("PR001",false,f);
        Pregunta p2 = pregunta("PR002",false,f);

        gestor.addObserver(observador);

        when(dao.findByIdFactorAndEliminadoFalse("FA001"))
            .thenReturn(Optional.of(f));

        gestor.eliminarFactor("FA001","CONSULTOR");

        assertTrue(f.isEliminado());
        assertTrue(p1.isEliminado());
        assertTrue(p2.isEliminado());

        verify(dao).save(f);

        ArgumentCaptor<EventoAuditoria> captor =
            ArgumentCaptor.forClass(EventoAuditoria.class);

        verify(observador,times(3)).update(captor.capture());

        List<EventoAuditoria> eventos = captor.getAllValues();

        assertEquals(2,eventos.stream()
            .filter(e->e.nombreEntidad().equals("PREGUNTA"))
            .count());

        assertEquals(1,eventos.stream()
            .filter(e->e.nombreEntidad().equals("FACTOR"))
            .count());

        assertTrue(eventos.stream().anyMatch(e->
            e.idEntidadAfectada().equals("PR001")));

        assertTrue(eventos.stream().anyMatch(e->
            e.idEntidadAfectada().equals("PR002")));

        assertTrue(eventos.stream().anyMatch(e->
            e.idEntidadAfectada().equals("FA001")));

        assertTrue(eventos.stream().allMatch(e->
            e.accion()==TipoModificacion.ELIMINACION));

        assertTrue(eventos.stream().allMatch(e->
            "CONSULTOR".equals(e.idConsultor())));

        assertTrue(eventos.stream().allMatch(e->
            e.fechaHora()!=null));

        assertEquals(1,eventos.stream()
            .map(EventoAuditoria::fechaHora)
            .distinct()
            .count());
    }

    @Test
    void noAuditaPreguntasPreviamenteEliminadas(){
        Factor f = factor();

        Pregunta p1 = pregunta("PR001",false,f);
        Pregunta p2 = pregunta("PR002",true,f);

        gestor.addObserver(observador);

        when(dao.findByIdFactorAndEliminadoFalse("FA001"))
            .thenReturn(Optional.of(f));

        gestor.eliminarFactor("FA001","CONSULTOR");

        assertTrue(f.isEliminado());
        assertTrue(p1.isEliminado());
        assertTrue(p2.isEliminado());

        ArgumentCaptor<EventoAuditoria> captor =
            ArgumentCaptor.forClass(EventoAuditoria.class);

        verify(observador,times(2)).update(captor.capture());

        assertFalse(captor.getAllValues().stream().anyMatch(e->
            e.idEntidadAfectada().equals("PR002")));
    }

    @Test
    void rechazaEliminarFactorSinConsultor(){
        Factor f = factor();
        Pregunta p = pregunta("PR001",false,f);

        gestor.addObserver(observador);

        when(dao.findByIdFactorAndEliminadoFalse("FA001"))
            .thenReturn(Optional.of(f));

        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarFactor("FA001",null));

        assertFalse(f.isEliminado());
        assertFalse(p.isEliminado());

        verify(dao,never()).save(any(Factor.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarFactorInexistente(){
        gestor.addObserver(observador);

        when(dao.findByIdFactorAndEliminadoFalse("FA999"))
            .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarFactor("FA999","CONSULTOR"));

        verify(dao,never()).save(any(Factor.class));
        verifyNoInteractions(observador);
    }
}