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
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class GestorPreguntasTest {

    @Mock PreguntaDAO dao;
    @Mock GestorOpciones opciones;
    @Mock GestorFactores factores;
    @Mock Observer observador;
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

    @Test void bajaAuditoria(){
        var p = new Pregunta();
        p.setIdPregunta("PR1");
        p.setNombre("N");

        when(dao.findByIdPreguntaAndEliminadoFalse("PR1")).thenReturn(Optional.of(p));
        when(dao.eliminarLogicamente("PR1")).thenReturn(1);

        gestor.addObserver(observador);
        gestor.eliminarPregunta("PR1","DEMO");

        verify(observador).update(argThat(e->e.idEntidadAfectada().equals("PR1")));
    }
}