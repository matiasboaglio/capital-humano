package tp_desarrollo.capital_humano.service;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.repository.CompetenciaDAO;
import tp_desarrollo.capital_humano.repository.FuncionCompetenciaDAO;
import tp_desarrollo.capital_humano.patrones.Observer;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;
import tp_desarrollo.capital_humano.enums.TipoModificacion;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorCompetenciasTest {

    @Mock CompetenciaDAO dao;
    @Mock FuncionCompetenciaDAO funcionCompetenciaDAO;
    @Mock GestorFunciones gestorFunciones;
    @Mock Observer observador;

    @InjectMocks GestorCompetencias gestor;

    private Competencia competencia(){
        CompetenciaTecnica c = new CompetenciaTecnica();
        c.setIdCompetencia("CO001");
        c.setCodigo("PROG01");
        c.setNombre("PROGRAMACION");
        c.setDescripcion("Competencia de programación");
        c.setTecnologia("JAVA");
        c.setEliminado(false);
        return c;
    }

    @Test
    void eliminaCompetenciaYNotificaObservador(){
        Competencia c = competencia();
        gestor.addObserver(observador);

        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001"))
            .thenReturn(Optional.of(c));

        gestor.eliminarCompetencia("CO001","CONSULTOR");

        assertTrue(c.isEliminado());
        verify(dao).save(c);

        ArgumentCaptor<EventoAuditoria> captor =
            ArgumentCaptor.forClass(EventoAuditoria.class);

        verify(observador).update(captor.capture());

        EventoAuditoria evento = captor.getValue();

        assertEquals("COMPETENCIA",evento.nombreEntidad());
        assertEquals("CO001",evento.idEntidadAfectada());
        assertEquals(TipoModificacion.ELIMINACION,evento.accion());
        assertEquals("PROGRAMACION",evento.descripcion());
        assertEquals("CONSULTOR",evento.idConsultor());
        assertNotNull(evento.fechaHora());
    }

    @Test
    void rechazaEliminarCompetenciaConFactores(){
        Competencia c = competencia();
        Factor f = new Factor();
        f.setIdFactor("FA001");
        f.setCompetencia(c);
        c.getFactores().add(f);

        gestor.addObserver(observador);

        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001"))
            .thenReturn(Optional.of(c));

        assertThrows(IllegalStateException.class,
            ()->gestor.eliminarCompetencia("CO001","CONSULTOR"));

        assertFalse(c.isEliminado());

        verify(dao,never()).save(any(Competencia.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarCompetenciaAsociadaAFuncion(){
        Competencia c = competencia();

        Funcion f = new Funcion();
        f.setIdFuncion("FU001");

        FuncionCompetencia fc = new FuncionCompetencia();
        fc.setFuncion(f);
        fc.setCompetencia(c);

        c.getFunciones().add(fc);

        gestor.addObserver(observador);

        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001"))
            .thenReturn(Optional.of(c));

        assertThrows(IllegalStateException.class,
            ()->gestor.eliminarCompetencia("CO001","CONSULTOR"));

        assertFalse(c.isEliminado());

        verify(dao,never()).save(any(Competencia.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarCompetenciaSinConsultor(){
        Competencia c = competencia();
        gestor.addObserver(observador);

        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001"))
            .thenReturn(Optional.of(c));

        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarCompetencia("CO001",null));

        assertFalse(c.isEliminado());

        verify(dao,never()).save(any(Competencia.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarCompetenciaInexistente(){
        gestor.addObserver(observador);

        when(dao.findByIdCompetenciaAndEliminadoFalse("CO999"))
            .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarCompetencia("CO999","CONSULTOR"));

        verify(dao,never()).save(any(Competencia.class));
        verifyNoInteractions(observador);
    }
}