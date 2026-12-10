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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorOpcionesTest {

    @Mock OpcionRespuestaDAO dao;
    @InjectMocks GestorOpciones gestor;

    private OpcionRespuestaDTO dto(String id){
        return new OpcionRespuestaDTO(id,"BINARIA","SI",BigDecimal.TEN,1);
    }

    private OpcionRespuesta opcion(){
        var o = gestor.toEntity(dto(null));
        o.setIdOpcionRespuesta("OP1");
        o.setDescripcionGrupo("BINARIA");
        return o;
    }

    private OpcionRespuestaGrupoDTO grupo(Integer a,Integer b,String x,String y){
        return new OpcionRespuestaGrupoDTO("binaria","opciones",List.of(
            new OpcionRespuestaOrdenDescripcionDTO(a,x),
            new OpcionRespuestaOrdenDescripcionDTO(b,y)
        ));
    }

    @Test void convierteAEntidad(){
        var o = gestor.toEntity(dto(null));

        assertNull(o.getIdOpcionRespuesta());
        assertEquals("BINARIA",o.getNombre());
        assertEquals("SI",o.getDescripcion());
        assertEquals(BigDecimal.TEN,o.getPuntaje());
        assertEquals(1,o.getOrden());
    }

    @Test void convierteADTO(){
        var o = opcion();
        var r = gestor.toDTO(o);

        assertEquals("OP1",r.idOpcionRespuesta());
        assertEquals("BINARIA",r.nombre());
        assertEquals("SI",r.descripcion());
        assertEquals(BigDecimal.TEN,r.puntaje());
        assertEquals(1,r.orden());
    }

    @Test void buscaPorId(){
        var o = opcion();

        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP1"))
            .thenReturn(Optional.of(o));

        assertEquals("OP1",gestor.buscarPorId("OP1").getIdOpcionRespuesta());
    }

    @Test void rechazaOpcionInexistente(){
        when(dao.findByIdOpcionRespuestaAndEliminadoFalse("OP1"))
            .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,()->gestor.buscarPorId("OP1"));
    }

    @Test void rechazaOrdenRepetido(){
        assertThrows(IllegalArgumentException.class,
            ()->gestor.altaGrupo(grupo(1,1,"SI","NO")));

        verify(dao,never()).save(any());
    }

    @Test void rechazaOrdenNoConsecutivo(){
        assertThrows(IllegalArgumentException.class,
            ()->gestor.altaGrupo(grupo(1,3,"SI","NO")));

        verify(dao,never()).save(any());
    }

    @Test void rechazaDescripcionRepetida(){
        assertThrows(IllegalArgumentException.class,
            ()->gestor.altaGrupo(grupo(1,2,"SI","SI")));

        verify(dao,never()).save(any());
    }
}