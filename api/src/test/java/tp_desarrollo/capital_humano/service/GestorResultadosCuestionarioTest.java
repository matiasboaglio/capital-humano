package tp_desarrollo.capital_humano.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.*;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.repository.ResultadoCuestionarioDAO;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GestorResultadosCuestionarioTest {

    @Mock ResultadoCuestionarioDAO dao;
    @InjectMocks GestorResultadosCuestionario gestor;

    private RespuestaCandidato r(String factor,String competencia,int puntos,int minimo){
        var r = new RespuestaCandidato();
        r.setIdFactorModelo(factor);
        r.setIdCompetenciaModelo(competencia);
        r.setMinimoModelo(BigDecimal.valueOf(minimo));
        r.setOpcionesModelo("OP1;1;"+puntos+";U0k=");

        var o = new OpcionRespuesta();
        o.setIdOpcionRespuesta("OP1");
        r.setRespuesta(o);

        return r;
    }

    @Test void promediosYMinimos(){
        var q = new Cuestionario();

        var r = gestor.calcular(q,List.of(
            r("F1","C1",10,6),
            r("F1","C1",6,6),
            r("F2","C1",4,6),
            r("F2","C1",4,6),
            r("F3","C2",10,5),
            r("F3","C2",0,5)
        ));

        assertEquals(0,r.getPuntajeObtenido().compareTo(BigDecimal.valueOf(11)));
        assertTrue(r.isCumpleMinimos());
        assertTrue(r.getDetallePuntajes().contains("FACTOR;F1;8"));
    }

    @Test void noCompensaMinimos(){
        var r = gestor.calcular(new Cuestionario(),List.of(
            r("F1","C1",10,6),
            r("F1","C1",10,6),
            r("F2","C2",4,5),
            r("F2","C2",4,5)
        ));

        assertFalse(r.isCumpleMinimos());
    }

    @Test void exigeDosPreguntas(){
        assertThrows(IllegalStateException.class,()->gestor.calcular(
            new Cuestionario(),List.of(r("F1","C1",10,6))));
    }
}