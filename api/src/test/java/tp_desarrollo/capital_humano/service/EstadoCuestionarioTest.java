package tp_desarrollo.capital_humano.service;

import org.junit.jupiter.api.Test;
import java.util.List;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.converter.EstadoCuestionarioConverter;
import static org.junit.jupiter.api.Assertions.*;

class EstadoCuestionarioTest {

    @Test void transiciones(){
        var q = new Cuestionario();
        q.setEstado(new EstadoActivo());

        q.getEstado().ingresar(q);
        assertInstanceOf(EstadoEnProceso.class,q.getEstado());
        assertNotNull(q.getFechaInicio());

        q.getEstado().responder(q);
        q.getEstado().finalizar(q);

        assertInstanceOf(EstadoFinalizado.class,q.getEstado());
        assertThrows(IllegalStateException.class,()->q.getEstado().responder(q));
    }

    @Test void vencimiento(){
        var q = new Cuestionario();
        q.setEstado(new EstadoActivo());

        q.getEstado().expirar(q);
        assertInstanceOf(EstadoSinContestar.class,q.getEstado());

        q.setEstado(new EstadoEnProceso());
        q.getEstado().expirar(q);
        assertInstanceOf(EstadoIncompleto.class,q.getEstado());
    }

    @Test void converter(){
        var c = new EstadoCuestionarioConverter();

        for (String e : List.of("ACTIVO","EN_PROCESO","FINALIZADO",
                "INCOMPLETO","SIN_CONTESTAR","ELIMINADO")){
            assertEquals(e,c.convertToDatabaseColumn(c.convertToEntityAttribute(e)));
        }

        assertThrows(IllegalArgumentException.class,()->c.convertToEntityAttribute("X"));
    }
}