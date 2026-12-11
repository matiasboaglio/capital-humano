package tp_desarrollo.capital_humano.service;

import java.util.List;
import java.util.Set;
import java.math.BigDecimal;
import tp_desarrollo.capital_humano.dto.*;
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
    private Competencia competencia() {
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
    void eliminaCompetenciaYNotificaObservador() {
        Competencia c = competencia();
        gestor.addObserver(observador);
        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001")).thenReturn(Optional.of(c));
        gestor.eliminarCompetencia("CO001", "CONSULTOR");
        assertTrue(c.isEliminado());
        verify(dao).save(c);
        ArgumentCaptor<EventoAuditoria> captor = ArgumentCaptor.forClass(EventoAuditoria.class);
        verify(observador).update(captor.capture());
        EventoAuditoria evento = captor.getValue();
        assertEquals("COMPETENCIA", evento.nombreEntidad());
        assertEquals("CO001", evento.idEntidadAfectada());
        assertEquals(TipoModificacion.ELIMINACION, evento.accion());
        assertEquals("PROGRAMACION", evento.descripcion());
        assertEquals("CONSULTOR", evento.idConsultor());
        assertNotNull(evento.fechaHora());
    }

    @Test
    void rechazaEliminarCompetenciaConFactores() {
        Competencia c = competencia();
        Factor f = new Factor();
        f.setIdFactor("FA001");
        f.setCompetencia(c);
        c.getFactores().add(f);
        gestor.addObserver(observador);
        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001")).thenReturn(Optional.of(c));
        assertThrows(IllegalStateException.class, () -> gestor.eliminarCompetencia("CO001", "CONSULTOR"));
        assertFalse(c.isEliminado());
        verify(dao, never()).save(any(Competencia.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarCompetenciaAsociadaAFuncion() {
        Competencia c = competencia();
        Funcion f = new Funcion();
        f.setIdFuncion("FU001");
        FuncionCompetencia fc = new FuncionCompetencia();
        fc.setFuncion(f);
        fc.setCompetencia(c);
        c.getFunciones().add(fc);
        gestor.addObserver(observador);
        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001")).thenReturn(Optional.of(c));
        assertThrows(IllegalStateException.class, () -> gestor.eliminarCompetencia("CO001", "CONSULTOR"));
        assertFalse(c.isEliminado());
        verify(dao, never()).save(any(Competencia.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarCompetenciaSinConsultor() {
        Competencia c = competencia();
        gestor.addObserver(observador);
        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001")).thenReturn(Optional.of(c));
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarCompetencia("CO001", null));
        assertFalse(c.isEliminado());
        verify(dao, never()).save(any(Competencia.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarCompetenciaInexistente() {
        gestor.addObserver(observador);
        when(dao.findByIdCompetenciaAndEliminadoFalse("CO999")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> gestor.eliminarCompetencia("CO999", "CONSULTOR"));
        verify(dao, never()).save(any(Competencia.class));
        verifyNoInteractions(observador);
    }

    private CompetenciaDTO nueva(String tipo, Set<FuncionCompetenciaDTO> asociaciones) {
        return new CompetenciaDTO(null, "programacion", "DESC", Set.of(), asociaciones, tipo, "JAVA", false, "COD");
    }

    @Test
    void altaTecnica() {
        when(dao.save(any(Competencia.class))).thenAnswer(i -> {
            Competencia c = i.getArgument(0);
            c.setIdCompetencia("CO1");
            return c;
        });
        var d = gestor.alta(nueva("TECNICA", Set.of()));
        assertEquals("CO1", d.idCompetencia());
        assertEquals("TECNICA", d.tipo());
        assertEquals("PROGRAMACION", d.nombre());
    }

    @Test
    void convierteActitudinal() {
        var c = gestor.toEntity(nueva("ACTITUDINAL", null));
        assertInstanceOf(CompetenciaActitudinal.class, c);
        assertEquals("JAVA", gestor.toDTO(c).detalles());
    }

    @Test
    void tipoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> gestor.toEntity(nueva("OTRA", Set.of())));
        assertThrows(IllegalArgumentException.class, () -> gestor.toEntity(nueva(null, Set.of())));
    }

    @Test
    void codigoDuplicado() {
        when(dao.existsByCodigoIgnoreCase("COD")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(nueva("TECNICA", Set.of())));
        verify(dao, never()).save(any());
    }

    @Test
    void nombreDuplicado() {
        when(dao.existsByNombreIgnoreCase("PROGRAMACION")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> gestor.alta(nueva("TECNICA", Set.of())));
        verify(dao, never()).save(any());
    }

    @Test
    void noAdmiteIdNiFactores() {
        assertThrows(IllegalArgumentException.class, () -> gestor.toEntity(new CompetenciaDTO("CO1", "N", "D", Set.of(), null, "TECNICA", "J", false, "C")));
        assertThrows(IllegalArgumentException.class, () -> gestor.toEntity(new CompetenciaDTO(null, "N", "D", Set.of("FA1"), null, "TECNICA", "J", false, "C")));
    }

    @Test
    void convierteAsociaciones() {
        var f = new Funcion();
        f.setIdFuncion("FU1");
        when(gestorFunciones.buscarPorId("FU1")).thenReturn(f);
        var c = gestor.toEntity(nueva("TECNICA", Set.of(new FuncionCompetenciaDTO("FU1", null, BigDecimal.TEN))));
        c.setIdCompetencia("CO1");
        assertEquals(Set.of(new FuncionCompetenciaDTO("FU1", "CO1", BigDecimal.TEN)), gestor.toDTO(c).funciones());
    }

    @Test
    void guardaAsociacionBidireccional() {
        var c = competencia();
        var f = new Funcion();
        f.setIdFuncion("FU1");
        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001")).thenReturn(Optional.of(c));
        when(gestorFunciones.buscarPorId("FU1")).thenReturn(f);
        when(funcionCompetenciaDAO.save(any(FuncionCompetencia.class))).thenAnswer(i -> i.getArgument(0));
        var fc = gestor.guardaFuncionCompetencia(new FuncionCompetenciaDTO("FU1", "CO001", BigDecimal.ONE));
        assertTrue(c.getFunciones().contains(fc));
        assertTrue(f.getCompetencias().contains(fc));
    }

    @Test
    void asociacionIncorrecta() {
        assertThrows(IllegalArgumentException.class, () -> gestor.toEntityFuncionCompetencia(new FuncionCompetenciaDTO("FU1", "OTRA", BigDecimal.ONE), competencia()));
        assertThrows(IllegalArgumentException.class, () -> gestor.toEntityFuncionCompetencia(new FuncionCompetenciaDTO("FU1", null, BigDecimal.ONE), null));
    }

    @Test
    void listarYBuscar() {
        var c = competencia();
        var f = new Factor();
        f.setIdFactor("FA1");
        c.getFactores().add(f);
        when(dao.findByEliminadoFalse()).thenReturn(List.of(c));
        when(dao.findByIdCompetenciaAndEliminadoFalse("CO001")).thenReturn(Optional.of(c));
        assertEquals(Set.of("FA1"), gestor.listar().getFirst().idFactores());
        assertEquals("CO001", gestor.buscarCompetenciaDTO("CO001").idCompetencia());
    }

}
