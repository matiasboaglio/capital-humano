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
    
    private PreguntaDTO dto(){
        return new PreguntaDTO(null,"NOMBRE","ENUNCIADO","","FA1",Set.of("OP1","OP2"));
    }

    private OpcionRespuesta opcion(String id,int orden){
        var o = new OpcionRespuesta();
        o.setIdOpcionRespuesta(id);
        o.setNombre("BINARIA");
        o.setOrden(orden);
        return o;
    }

    private void preparar(){
        var f = new Factor();
        f.setIdFactor("FA1");

        when(factores.buscarPorId("FA1")).thenReturn(f);
        when(opciones.buscarDisponiblePorId("OP1")).thenReturn(opcion("OP1",1));
        when(opciones.buscarDisponiblePorId("OP2")).thenReturn(opcion("OP2",2));
    }

    @Test void altaPonderacionesYAuditoria(){
        preparar();
        gestor.addObserver(observador);

        when(dao.save(any(Pregunta.class))).thenAnswer(i -> {
            Pregunta p = i.getArgument(0);
            p.setIdPregunta("PR1");
            return p;
        });

        var r = gestor.alta(new PreguntaPonderacionesDTO(dto(),List.of(
            new OpcionRespuestaIdPuntajeDTO("OP1",BigDecimal.TEN),
            new OpcionRespuestaIdPuntajeDTO("OP2",BigDecimal.ZERO)
        )),"DEMO");

        assertEquals("PR1",r.idPregunta());
        verify(observador).update(any());
    }

    @Test void rechazaTotalIncorrecto(){
        preparar();

        assertThrows(IllegalArgumentException.class,()->gestor.alta(
            new PreguntaPonderacionesDTO(dto(),List.of(
                new OpcionRespuestaIdPuntajeDTO("OP1",BigDecimal.ONE),
                new OpcionRespuestaIdPuntajeDTO("OP2",BigDecimal.ONE)
            )),"DEMO"));

        verify(dao,never()).save(any());
    }

    @Test
    void bajaAuditoria(){
        Pregunta p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("N");

        when(dao.findByIdPreguntaAndEliminadoFalse("PR1"))
            .thenReturn(Optional.of(p));

        when(dao.eliminarLogicamente("PR1"))
            .thenReturn(1);

        gestor.addObserver(observador);

        gestor.eliminarPregunta("PR1","DEMO");

        verify(dao).eliminarLogicamente("PR1");

        ArgumentCaptor<EventoAuditoria> captor =
            ArgumentCaptor.forClass(EventoAuditoria.class);

        verify(observador).update(captor.capture());

        EventoAuditoria evento = captor.getValue();

        assertEquals("PREGUNTA",evento.nombreEntidad());
        assertEquals("PR1",evento.idEntidadAfectada());
        assertEquals(TipoModificacion.ELIMINACION,evento.accion());
        assertEquals("N",evento.descripcion());
        assertEquals("DEMO",evento.idConsultor());
        assertNotNull(evento.fechaHora());
    }

    @Test
    void rechazaEliminarPreguntaInexistente(){
        gestor.addObserver(observador);

        when(dao.findByIdPreguntaAndEliminadoFalse("PR999"))
            .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarPregunta("PR999","DEMO"));

        verify(dao,never()).eliminarLogicamente(anyString());
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarPreguntaSinConsultor(){
        Pregunta p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("N");

        gestor.addObserver(observador);

        when(dao.findByIdPreguntaAndEliminadoFalse("PR1"))
            .thenReturn(Optional.of(p));

        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarPregunta("PR1",null));

        verify(dao,never()).eliminarLogicamente(anyString());
        verifyNoInteractions(observador);
    }

    @Test
    void rechazaEliminarPreguntaConConsultorVacio(){
        Pregunta p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("N");

        gestor.addObserver(observador);

        when(dao.findByIdPreguntaAndEliminadoFalse("PR1"))
            .thenReturn(Optional.of(p));

        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarPregunta("PR1"," "));

        verify(dao,never()).eliminarLogicamente(anyString());
        verifyNoInteractions(observador);
    }

    @Test
    void noAuditaCuandoNoSeEliminaPregunta(){
        Pregunta p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("N");

        gestor.addObserver(observador);

        when(dao.findByIdPreguntaAndEliminadoFalse("PR1"))
            .thenReturn(Optional.of(p));

        when(dao.eliminarLogicamente("PR1"))
            .thenReturn(0);

        assertThrows(IllegalArgumentException.class,
            ()->gestor.eliminarPregunta("PR1","DEMO"));

        verify(dao).eliminarLogicamente("PR1");
        verifyNoInteractions(observador);
    }


}