package tp_desarrollo.capital_humano.service;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.time.LocalDate;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.repository.FuncionDAO;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import tp_desarrollo.capital_humano.patrones.Observer;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;
import tp_desarrollo.capital_humano.enums.TipoModificacion;

@ExtendWith(MockitoExtension.class)
class GestorFuncionesTest {

    @Mock FuncionDAO dao;
    @InjectMocks GestorFunciones gestor;
    @Mock Observer observador;

    private FuncionDTO datos(){
        return new FuncionDTO(null,"analista","empresa",LocalDate.now(),"perfil",List.of(),false,"P1");
    }

    private Funcion funcion(){
        Funcion f = new Funcion();

        f.setIdFuncion("FU001");
        f.setCodigo("P1");
        f.setNombre("ANALISTA");
        f.setEmpresa("EMPRESA");
        f.setDescripcion("PERFIL");

        return f;
    }

    @Test void convierteADTO(){
        var f = funcion();
        var r = gestor.toDTO(f);

        assertEquals("FU001",r.idFuncion());
        assertEquals("P1",r.codigo());
        assertEquals("ANALISTA",r.nombre());
        assertEquals("EMPRESA",r.empresa());
        assertEquals("PERFIL",r.descripcion());
        assertFalse(r.eliminado());
    }

    @Test void buscaPorId(){
        var f = funcion();

        when(dao.findByIdFuncionAndEliminadoFalse("FU001")).thenReturn(Optional.of(f));

        var r = gestor.buscarPorId("FU001");

        assertEquals("FU001",r.getIdFuncion());
        assertEquals("ANALISTA",r.getNombre());

        verify(dao).findByIdFuncionAndEliminadoFalse("FU001");
    }

    @Test void rechazaFuncionInexistente(){
        when(dao.findByIdFuncionAndEliminadoFalse("FU999")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,()->gestor.buscarPorId("FU999"));
    }

    @Test void guardaFuncion(){
        var dto = datos();

        when(dao.existsByCodigoIgnoreCase("P1")).thenReturn(false);
        when(dao.existsByNombreIgnoreCase("ANALISTA")).thenReturn(false);

        when(dao.save(any(Funcion.class))).thenAnswer(i -> {
            Funcion f = i.getArgument(0);
            f.setIdFuncion("FU001");
            return f;
        });

        var r = gestor.guardar(dto);

        assertEquals("FU001",r.getIdFuncion());
        assertEquals("P1",r.getCodigo());
        assertEquals("ANALISTA",r.getNombre());
        assertEquals("EMPRESA",r.getEmpresa());
        assertEquals("PERFIL",r.getDescripcion());
        assertEquals(dto.fechaFinalizacion(),r.getFechaFinalizacion());
        assertFalse(r.isEliminado());

        verify(dao).save(any(Funcion.class));
    }

    @Test void rechazaCodigoRepetido(){
        when(dao.existsByCodigoIgnoreCase("P1")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,()->gestor.guardar(datos()));

        verify(dao,never()).save(any(Funcion.class));
    }

    @Test void rechazaNombreRepetido(){
        when(dao.existsByCodigoIgnoreCase("P1")).thenReturn(false);
        when(dao.existsByNombreIgnoreCase("ANALISTA")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,()->gestor.guardar(datos()));

        verify(dao,never()).save(any(Funcion.class));
    }

    @Test void rechazaCamposObligatorios(){
        var dto = new FuncionDTO(null,"","empresa",LocalDate.now(),"perfil",List.of(),false,"P1");

        assertThrows(IllegalArgumentException.class,()->gestor.guardar(dto));

        verify(dao,never()).save(any(Funcion.class));
    }

    @Test void buscaPorCodigo(){
        when(dao.findByEliminadoFalse()).thenReturn(List.of(funcion()));

        var r = gestor.buscar(new FuncionCodigoNombreEmpresaDTO("P1","",""));

        assertEquals(1,r.size());
        assertEquals("FU001",r.get(0).idFuncion());
    }

    @Test void buscaPorNombre(){
        when(dao.findByEliminadoFalse()).thenReturn(List.of(funcion()));

        var r = gestor.buscar(new FuncionCodigoNombreEmpresaDTO("","analista",""));

        assertEquals(1,r.size());
        assertEquals("FU001",r.get(0).idFuncion());
    }

    @Test void buscaPorEmpresa(){
        when(dao.findByEliminadoFalse()).thenReturn(List.of(funcion()));

        var r = gestor.buscar(new FuncionCodigoNombreEmpresaDTO("","","empresa"));

        assertEquals(1,r.size());
        assertEquals("FU001",r.get(0).idFuncion());
    }

    @Test void busquedaSinResultados(){
        when(dao.findByEliminadoFalse()).thenReturn(List.of(funcion()));

        var r = gestor.buscar(new FuncionCodigoNombreEmpresaDTO("","programador",""));

        assertTrue(r.isEmpty());
    }

    @Test
    void eliminaFuncionYNotificaObservador(){
        Funcion f = funcion();

        gestor.addObserver(observador);

        when(dao.findByIdFuncionAndEliminadoFalse("FU001"))
            .thenReturn(Optional.of(f));

        when(dao.tieneEvaluaciones("FU001"))
            .thenReturn(false);

        gestor.eliminarFuncion("FU001","CONSULTOR");

        assertTrue(f.isEliminado());

        verify(dao).save(f);

        ArgumentCaptor<EventoAuditoria> captor =
            ArgumentCaptor.forClass(EventoAuditoria.class);

        verify(observador).update(captor.capture());

        EventoAuditoria evento = captor.getValue();

        assertEquals("FUNCION",evento.nombreEntidad());
        assertEquals("FU001",evento.idEntidadAfectada());
        assertEquals(TipoModificacion.ELIMINACION,evento.accion());
        assertEquals("ANALISTA",evento.descripcion());
        assertEquals("CONSULTOR",evento.idConsultor());
        assertNotNull(evento.fechaHora());
    }

    @Test
    void rechazaEliminarFuncionConEvaluaciones(){
        Funcion f = funcion();

        gestor.addObserver(observador);

        when(dao.findByIdFuncionAndEliminadoFalse("FU001"))
            .thenReturn(Optional.of(f));

        when(dao.tieneEvaluaciones("FU001"))
            .thenReturn(true);

        assertThrows(IllegalStateException.class,
            ()->gestor.eliminarFuncion("FU001","CONSULTOR"));

        assertFalse(f.isEliminado());

        verify(dao,never()).save(any(Funcion.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarFuncionSinConsultor(){
        Funcion f = funcion();

        gestor.addObserver(observador);

        when(dao.findByIdFuncionAndEliminadoFalse("FU001"))
            .thenReturn(Optional.of(f));

        when(dao.tieneEvaluaciones("FU001"))
            .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarFuncion("FU001",null));

        assertFalse(f.isEliminado());

        verify(dao,never()).save(any(Funcion.class));
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarFuncionInexistente(){
        gestor.addObserver(observador);
    
        when(dao.findByIdFuncionAndEliminadoFalse("FU999"))
            .thenReturn(Optional.empty());
    
        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarFuncion("FU999","CONSULTOR"));
        
        verify(dao,never()).save(any(Funcion.class));
        verifyNoInteractions(observador);
    }
}