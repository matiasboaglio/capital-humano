package tp_desarrollo.capital_humano.service;

import java.util.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import tp_desarrollo.capital_humano.domain.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModeloPreguntaTest {
    private OpcionRespuesta opcion(String id, int orden, boolean eliminado) {
        var o = new OpcionRespuesta();
        o.setIdOpcionRespuesta(id);
        o.setOrden(orden);
        o.setDescripcion("Sí; opción " + id);
        o.setPuntaje(BigDecimal.valueOf(orden));
        o.setEliminado(eliminado);
        return o;
    }

    @Test
    void conservaModeloOrdenadoYExcluyeEliminadas() {
        var p = new Pregunta();
        p.getOpcionesRespuesta().addAll(List.of(opcion("OP2", 2, false), opcion("OP1", 1, false), opcion("OP3", 3, true)));
        var r = new RespuestaCandidato();
        r.setOpcionesModelo(ModeloPregunta.copiar(p));
        var lista = ModeloPregunta.opciones(r);
        assertEquals(2, lista.size());
        assertEquals("OP1", lista.getFirst().idOpcionRespuesta());
        assertEquals("Sí; opción OP1", lista.getFirst().descripcion());
        assertEquals(BigDecimal.valueOf(2), ModeloPregunta.puntaje(r, "OP2"));
        assertThrows(IllegalArgumentException.class, () -> ModeloPregunta.puntaje(r, "OP3"));
    }

}
